/**
 * Token Refresh Logic
 *
 * Implements proactive token refresh strategy:
 * - Checks token expiry 60 seconds before actual expiration
 * - Automatic background refresh without user interaction
 * - Retry with exponential backoff on transient failures
 *
 * Note: Token rotation is disabled in Keycloak (revokeRefreshToken: false)
 * so we don't need mutex locks or reuse detection.
 */

import { JWT } from "next-auth/jwt"

// ============================================
// Configuration
// ============================================

// Refresh 60 seconds before expiry
// Access token lifetime is 10 minutes (600s), so this gives plenty of buffer
const REFRESH_BUFFER_TIME = 60 * 1000 // 60 seconds in milliseconds
const MAX_RETRY_ATTEMPTS = 3
const INITIAL_RETRY_DELAY = 1000 // 1 second

// ============================================
// Token Refresh Types
// ============================================

interface TokenResponse {
  access_token: string
  refresh_token: string
  expires_in: number
  refresh_expires_in: number
  token_type: string
  scope?: string
}

// ============================================
// Token Refresh Logic
// ============================================

/**
 * Refresh access token using refresh token
 *
 * @param token - Current JWT token with refresh token
 * @returns Updated token with new access token, or error flag
 */
export async function refreshAccessToken(token: JWT): Promise<JWT> {
  try {
    console.log("[Token Refresh] Starting token refresh")

    // Build token endpoint URL
    const issuer = process.env.AUTH_KEYCLOAK_ISSUER
    if (!issuer) {
      throw new Error("AUTH_KEYCLOAK_ISSUER environment variable not set")
    }

    const tokenEndpoint = `${issuer}/protocol/openid-connect/token`

    // Prepare refresh request
    const params = new URLSearchParams({
      client_id: process.env.AUTH_KEYCLOAK_ID!,
      client_secret: process.env.AUTH_KEYCLOAK_SECRET!,
      grant_type: "refresh_token",
      refresh_token: token.refreshToken,
    })

    // Attempt refresh with retry logic
    const result = await refreshWithRetry(tokenEndpoint, params)

    if (result.error) {
      console.error("[Token Refresh] Failed after all retry attempts")
      return {
        ...token,
        error: "RefreshAccessTokenError",
      }
    }

    // Calculate expiration timestamps
    const now = Date.now()
    const accessTokenExpires = now + result.expires_in * 1000
    const refreshTokenExpires = result.refresh_expires_in
      ? now + result.refresh_expires_in * 1000
      : undefined

    console.log("[Token Refresh] Success", {
      accessTokenExpiresIn: `${Math.floor(result.expires_in / 60)} minutes`,
      refreshTokenExpiresIn: result.refresh_expires_in
        ? `${Math.floor(result.refresh_expires_in / 60 / 60)} hours`
        : "unknown",
    })

    return {
      ...token,
      accessToken: result.access_token,
      accessTokenExpires,
      refreshToken: result.refresh_token,
      refreshTokenExpires,
      error: undefined,
    }
  } catch (error) {
    console.error("[Token Refresh] Unexpected error:", error)
    return {
      ...token,
      error: "RefreshAccessTokenError",
    }
  }
}

/**
 * Refresh token with exponential backoff retry
 */
async function refreshWithRetry(
  tokenEndpoint: string,
  params: URLSearchParams,
  attempt: number = 1
): Promise<TokenResponse & { error?: string }> {
  try {
    console.log(`[Token Refresh] Attempt ${attempt}/${MAX_RETRY_ATTEMPTS}`)

    const response = await fetch(tokenEndpoint, {
      method: "POST",
      headers: {
        "Content-Type": "application/x-www-form-urlencoded",
      },
      body: params.toString(),
    })

    if (!response.ok) {
      const errorData = await response.json().catch(() => ({}))

      console.error("[Token Refresh] Error:", {
        status: response.status,
        error: errorData.error,
        description: errorData.error_description,
      })

      // Handle invalid_grant errors with specific vs transient distinction
      if (errorData.error === "invalid_grant") {
        const desc: string = errorData.error_description || ""

        // Permanent: refresh token expired or Keycloak session gone — don't retry
        const permanentPatterns = [
          "Session not active",
          "Token is not active",
          "Session doesn't have required client",
          "Refresh token expired",
        ]
        const isPermanent = permanentPatterns.some((p) => desc.includes(p))

        if (isPermanent || attempt >= MAX_RETRY_ATTEMPTS) {
          console.error(
            "[Token Refresh] Permanent invalid_grant:",
            desc || "(no description)"
          )
          return {
            error: "RefreshAccessTokenError",
          } as TokenResponse & { error: string }
        }

        // Transient invalid_grant — retry with backoff
        const delay = INITIAL_RETRY_DELAY * Math.pow(2, attempt - 1)
        console.warn(
          `[Token Refresh] Transient invalid_grant, retrying in ${delay}ms...`
        )
        await sleep(delay)
        return refreshWithRetry(tokenEndpoint, params, attempt + 1)
      }

      // Retry on server errors (5xx)
      if (response.status >= 500 && attempt < MAX_RETRY_ATTEMPTS) {
        const delay = INITIAL_RETRY_DELAY * Math.pow(2, attempt - 1)
        console.warn(`[Token Refresh] Server error, retrying in ${delay}ms...`)
        await sleep(delay)
        return refreshWithRetry(tokenEndpoint, params, attempt + 1)
      }

      return {
        error: "RefreshAccessTokenError",
      } as TokenResponse & { error: string }
    }

    return await response.json()
  } catch (error) {
    // Retry on network errors
    if (attempt < MAX_RETRY_ATTEMPTS) {
      const delay = INITIAL_RETRY_DELAY * Math.pow(2, attempt - 1)
      console.warn(`[Token Refresh] Network error, retrying in ${delay}ms...`)
      await sleep(delay)
      return refreshWithRetry(tokenEndpoint, params, attempt + 1)
    }

    console.error("[Token Refresh] All retries exhausted")
    return { error: "RefreshAccessTokenError" } as TokenResponse & {
      error: string
    }
  }
}

/**
 * Check if token needs refresh (60 seconds before expiry)
 */
export function shouldRefreshToken(accessTokenExpires: number): boolean {
  const now = Date.now()
  const timeUntilExpiry = accessTokenExpires - now
  return timeUntilExpiry < REFRESH_BUFFER_TIME
}

function sleep(ms: number): Promise<void> {
  return new Promise(resolve => setTimeout(resolve, ms))
}

/**
 * Validate environment variables for token refresh
 */
export function validateTokenRefreshConfig(): void {
  const required = [
    "AUTH_KEYCLOAK_ISSUER",
    "AUTH_KEYCLOAK_ID",
    "AUTH_KEYCLOAK_SECRET",
  ]

  const missing = required.filter(key => !process.env[key])

  if (missing.length > 0) {
    throw new Error(
      `Missing required environment variables for token refresh: ${missing.join(", ")}`
    )
  }
}
