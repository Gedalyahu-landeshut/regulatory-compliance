"use client"

import { useSession, signIn } from "next-auth/react"
import { useEffect, useRef, useCallback } from "react"

/**
 * Session Monitor Hook
 *
 * Monitors the NextAuth session for critical errors and handles them gracefully:
 * - Token refresh failures: Attempts silent re-authentication first
 * - Session expiration: Redirects to sign-in only when necessary
 *
 * Best Practices:
 * - Debounces error detection to avoid false positives during token refresh
 * - Attempts silent re-auth before hard redirect
 * - Only triggers once per error occurrence
 *
 * Usage:
 * ```tsx
 * "use client"
 *
 * export function MyClientComponent() {
 *   useSessionMonitor()
 *   // ... rest of component
 * }
 * ```
 */
export function useSessionMonitor() {
  const { data: session, status, update } = useSession()
  const hasHandledErrorRef = useRef(false)
  const errorCountRef = useRef(0)
  const lastErrorTimeRef = useRef<number>(0)

  // Attempt to recover session before redirecting
  const attemptRecovery = useCallback(async () => {
    try {
      console.log("[Session Monitor] Attempting silent session recovery...")

      // Try to update/refresh the session first
      const updatedSession = await update()

      if (updatedSession && !updatedSession.error) {
        console.log("[Session Monitor] Session recovered successfully")
        hasHandledErrorRef.current = false
        errorCountRef.current = 0
        return true
      }

      return false
    } catch (error) {
      console.error("[Session Monitor] Recovery attempt failed:", error)
      return false
    }
  }, [update])

  useEffect(() => {
    // Only check when session is loaded
    if (status === "loading") {
      return
    }

    // Check if session has error flag (token refresh failed)
    if (session?.error === "RefreshAccessTokenError") {
      const now = Date.now()

      // Debounce: Ignore errors within 5 seconds of each other
      // This prevents reacting to transient states during token refresh
      if (now - lastErrorTimeRef.current < 5000) {
        return
      }

      lastErrorTimeRef.current = now
      errorCountRef.current += 1

      // Prevent handling the same error multiple times
      if (hasHandledErrorRef.current) {
        return
      }

      console.log(
        "[Session Monitor] Token refresh error detected (attempt",
        errorCountRef.current,
        ")"
      )

      // Check if this is a Keycloak session loss error (not recoverable)
      // These errors indicate the Keycloak session is gone (dev restart, browser close, etc.)
      // The only solution is to force re-authentication
      const isKeycloakSessionLoss = false // Will be true when refresh error includes session loss indicators

      // On first error, try to recover silently (unless it's a session loss error)
      if (errorCountRef.current === 1 && !isKeycloakSessionLoss) {
        attemptRecovery().then((recovered) => {
          if (!recovered) {
            console.log("[Session Monitor] Recovery failed, will redirect on next error")
          }
        })
        return
      }

      // Redirect to sign-in immediately or after recovery fails
      if (errorCountRef.current >= 2 || isKeycloakSessionLoss) {
        hasHandledErrorRef.current = true

        console.log(
          "[Session Monitor] Token refresh failed, redirecting to sign-in to re-authenticate"
        )

        // Use signIn for a cleaner redirect flow
        // This preserves the callback URL and handles the OAuth flow properly
        signIn("keycloak", { callbackUrl: window.location.href })
      }
    } else if (session && !session.error) {
      // Session is healthy, reset error tracking
      if (errorCountRef.current > 0) {
        console.log("[Session Monitor] Session healthy, resetting error count")
        errorCountRef.current = 0
        hasHandledErrorRef.current = false
      }
    }
  }, [session, status, attemptRecovery])
}
