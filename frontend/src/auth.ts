/**
 * Core Authentication Configuration
 *
 * 
 * Implements Auth.js v5 with:
 * - Keycloak OAuth 2.0 provider with PKCE (S256)
 * - Backend-for-Frontend (BFF) pattern - tokens stay server-side
 * - Automatic token refresh with rotation
 * - Role extraction from Keycloak tokens
 * - Secure session management with httpOnly cookies
 */

import NextAuth from "next-auth"
import KeycloakProvider from "next-auth/providers/keycloak"
import { JWT } from "next-auth/jwt"
import { refreshAccessToken, shouldRefreshToken } from "@/lib/token-refresh"

// ============================================
// Environment Variable Validation
// ============================================

// DEV BYPASS: Skip validation when no Keycloak configured
const isDevBypass = process.env.NODE_ENV === "development" && !process.env.AUTH_KEYCLOAK_ID

if (isDevBypass) {
  // Set a default AUTH_SECRET for dev mode to prevent NextAuth errors
  process.env.AUTH_SECRET = process.env.AUTH_SECRET || "dev-secret-not-for-production-use-only"
  console.warn("[Auth] DEV BYPASS MODE: Running without Keycloak authentication")
} else {
  const requiredEnvVars = [
    "AUTH_KEYCLOAK_ID",
    "AUTH_KEYCLOAK_SECRET",
    "AUTH_KEYCLOAK_ISSUER",
    "AUTH_SECRET",
  ]

  for (const envVar of requiredEnvVars) {
    if (!process.env[envVar]) {
      throw new Error(`Missing required environment variable: ${envVar}`)
    }
  }
}

// ============================================
// Auth.js Configuration
// ============================================

// DEV BYPASS: Use dummy providers when no Keycloak configured
const providers = isDevBypass
  ? [] // No providers in dev bypass mode
  : [
    KeycloakProvider({
      clientId: process.env.AUTH_KEYCLOAK_ID!,
      clientSecret: process.env.AUTH_KEYCLOAK_SECRET!,
      issuer: process.env.AUTH_KEYCLOAK_ISSUER!,
      authorization: {
        params: {
          // PKCE with S256 method (required by OAuth 2.1)
          code_challenge_method: "S256",
          // Standard scopes (refresh tokens work without offline_access)
          scope: "openid email profile",
        },
      },
    }),
  ]


// ============================================
// MOCK SESSION FOR TESTING
// ============================================
export const MOCK_SESSION = {
  user: {
    id: "mock-user-id",
    name: "Mock User",
    email: "mock@example.com",
    image: null,
    roles: ["admin", "user", "FORMULATOR", "SYSTEM_ADMINISTRATOR"], // Add relevant roles
    preferredUsername: "mockuser",
  },
  expires: "9999-12-31T23:59:59.999Z",
  accessToken: "mock-access-token",
  accessTokenExpires: 9999999999999,
  refreshToken: "mock-refresh-token",
}

const nextAuthResult = NextAuth({
  providers,

  // Use JWT strategy for session (server-side token storage)
  session: {
    strategy: "jwt",
    // Session max age: 24 hours (matches Keycloak SSO Session Max)
    maxAge: 24 * 60 * 60, // 24 hours in seconds
    // Update session age on every request to keep it alive
    updateAge: 30 * 60, // Update session age every 30 minutes (matches SSO idle timeout)
  },

  // Secure cookie configuration
  cookies: {
    sessionToken: {
      // __Secure- prefix requires secure: true, so only use it in production
      name: process.env.NODE_ENV === "production"
        ? `__Secure-next-auth.session-token`
        : `next-auth.session-token`,
      options: {
        httpOnly: true,
        sameSite: "lax", // "strict" for production with same-domain
        path: "/",
        secure: process.env.NODE_ENV === "production",
      },
    },
  },

  // Custom pages for authentication flow
  pages: {
    signIn: "/api/auth/signin", // Auto-redirect to Keycloak (no intermediate button page)
    error: "/api/auth/error", // Custom error page with user-friendly messages
  },

  callbacks: {
    /**
     * JWT Callback - Runs on every token creation/update
     *
     * Handles:
     * 1. Initial sign-in: Store tokens and extract roles
     * 2. Token refresh: Check expiry and refresh if needed
     * 3. Session updates: Keep token synchronized
     */
    async jwt({ token, account, profile }): Promise<JWT> {
      // Initial sign-in: Store tokens and user data
      if (account && profile) {
        console.log("[Auth] Initial sign-in, storing tokens", {
          expiresAt: new Date(account.expires_at! * 1000).toISOString(),
          hasRefreshToken: !!account.refresh_token,
        })

        // Extract roles from Keycloak token
        const realmRoles = (profile as any).realm_access?.roles || []
        const resourceRoles = (profile as any).resource_access?.[process.env.AUTH_KEYCLOAK_ID!]?.roles || []
        const roles = [...new Set([...realmRoles, ...resourceRoles])]

        console.log("[Auth] Extracted roles:", roles)

        return {
          ...token,
          accessToken: account.access_token!,
          accessTokenExpires: account.expires_at! * 1000, // Convert to milliseconds
          refreshToken: account.refresh_token!,
          refreshTokenExpires: account.refresh_expires_in
            ? Date.now() + (Number(account.refresh_expires_in) * 1000)
            : undefined,
          user: {
            id: profile.sub!,
            email: profile.email!,
            name: profile.name || null,
            image: (profile as any).picture || null,
            roles,
            preferredUsername: (profile as any).preferred_username,
          },
        }
      }

      // Check if token needs refresh (5 minutes before expiry)
      // Note: Always attempt refresh even if there was a previous error
      // This allows recovery from transient failures
      if (shouldRefreshToken(token.accessTokenExpires)) {
        const timeUntilExpiry = token.accessTokenExpires - Date.now()
        console.log("[Auth] Access token expiring soon, refreshing...", {
          expiresIn: `${Math.floor(timeUntilExpiry / 1000)} seconds`,
          expiresAt: new Date(token.accessTokenExpires).toISOString(),
        })

        const refreshedToken = await refreshAccessToken(token)

        if (refreshedToken.error) {
          console.error("[Auth] Token refresh failed, marking session as expired")
        } else {
          console.log("[Auth] Token refresh successful")
        }

        return refreshedToken
      }

      // Token is still valid
      return token
    },

    /**
     * Session Callback - Runs when session is accessed
     *
     * Exposes necessary data to the client (excluding sensitive tokens)
     * Note: Only include error flag for persistent failures, not transient ones
     */
    async session({ session, token }) {
      // Add user data and roles to session
      session.user = {
        ...session.user,
        id: token.user.id,
        email: token.user.email,
        name: token.user.name,
        image: token.user.image,
        roles: token.user.roles,
        preferredUsername: token.user.preferredUsername,
      }

      // Include access token for API calls (stays server-side)
      session.accessToken = token.accessToken
      session.accessTokenExpires = token.accessTokenExpires
      session.refreshToken = token.refreshToken

      // Only propagate error to client if token is truly expired
      // This prevents UI disruption during normal refresh cycles
      if (token.error) {
        const isTokenExpired = token.accessTokenExpires < Date.now()
        if (isTokenExpired) {
          console.error("[Auth] Session has persistent error, token expired:", token.error)
          session.error = token.error
        } else {
          // Token still valid, don't propagate error to client
          // This allows the next refresh attempt to succeed
          console.warn("[Auth] Refresh error but token still valid, not propagating to client")
        }
      }

      return session
    },

    /**
     * Authorized Callback - Controls access to routes
     *
     * Used by middleware to protect routes
     * Returns false to deny access (redirects to sign-in)
     */
    authorized({ auth, request }) {
      // DEV BYPASS: Allow all routes when no Keycloak configured
      // DEV BYPASS: Allow all routes when no Keycloak configured
      if (isDevBypass) {
        console.log("[Auth.authorized] DEV BYPASS: Allowing all routes")
        return true
      }

      const { pathname } = request.nextUrl
      const isLoggedIn = !!auth?.user

      console.log("[Auth.authorized]", { pathname, isLoggedIn })

      // Public routes that don't require authentication
      const publicRoutes = ["/api/auth"]
      const isPublicRoute = publicRoutes.some(route => pathname.startsWith(route))

      if (isPublicRoute) {
        return true
      }

      // All other routes require authentication
      return isLoggedIn
    },
  },

  // Enable debug logging in development
  debug: process.env.NODE_ENV === "development",

  // Events for logging and monitoring
  events: {
    async signIn({ user, account, profile }) {
      console.log("[Auth Event] User signed in:", {
        userId: user.id,
        email: user.email,
        provider: account?.provider,
      })
    },
    async signOut(params: any) {
      const token = "token" in params ? params.token : null
      console.log("[Auth Event] User signed out:", {
        userId: token?.user?.id,
      })
    },
    async session({ session, token }) {
      // Log session access for monitoring (optional)
      if (process.env.NODE_ENV === "development") {
        console.log("[Auth Event] Session accessed:", {
          userId: session.user.id,
          email: session.user.email,
        })
      }
    },
  },
})

export const { handlers, signIn, signOut, auth } = nextAuthResult

// ============================================
// Helper Functions
// ============================================

/**
 * Get current session (server-side only)
 *
 * @returns Session object or null if not authenticated
 *
 * @example
 * ```typescript
 * import { auth } from "@/auth"
 *
 * export default async function Page() {
 *   const session = await auth()
 *   if (!session) {
 *     redirect("/auth/signin")
 *   }
 *   return <div>Welcome {session.user.name}</div>
 * }
 * ```
 */
export { auth as getSession }

/**
 * Get access token from session (server-side only)
 *
 * Useful for making authenticated API requests to backend
 *
 * @returns Access token or null
 *
 * @example
 * ```typescript
 * import { getAccessToken } from "@/auth"
 *
 * const token = await getAccessToken()
 * const response = await fetch("/api/v1/substances", {
 *   headers: {
 *     Authorization: `Bearer ${token}`,
 *   },
 * })
 * ```
 */
export async function getAccessToken(): Promise<string | null> {
  const session = await auth()
  return session?.accessToken || null
}

/**
 * Check if current user has a specific role (server-side only)
 *
 * @param role - Role to check
 * @returns true if user has the role
 *
 * @example
 * ```typescript
 * import { hasRole } from "@/auth"
 * import { Role } from "@/lib/roles"
 *
 * const isAdmin = await hasRole(Role.SYSTEM_ADMINISTRATOR)
 * ```
 */
export async function hasRole(role: string): Promise<boolean> {
  const session = await auth()
  if (!session?.user?.roles) {
    return false
  }
  return session.user.roles.includes(role)
}
