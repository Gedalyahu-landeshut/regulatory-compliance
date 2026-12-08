/**
 * Session Provider Wrapper
 *
 * Wraps the application with NextAuth SessionProvider configured for:
 * - Silent background token refresh (no UI disruption)
 * - Optimized polling interval to reduce network traffic
 * - Window focus synchronization for multi-tab support
 *
 * Best Practices (Auth.js v5 + Next.js):
 * - refetchInterval: Poll every 4 minutes (before 5-minute refresh buffer)
 * - refetchOnWindowFocus: true for multi-tab session sync
 * - basePath: Explicitly set for Auth.js v5 compatibility
 */

"use client"

import { SessionProvider as NextAuthSessionProvider } from "next-auth/react"
import { ReactNode } from "react"
import { useSessionMonitor } from "@/hooks/use-session-monitor"

interface SessionProviderProps {
  children: ReactNode
}

/**
 * Session Monitor Wrapper
 * Monitors for session errors and redirects to sign-in when detected
 * Only triggers redirect on actual refresh failures, not during normal refresh
 */
function SessionMonitorWrapper({ children }: { children: ReactNode }) {
  useSessionMonitor()
  return <>{children}</>
}

export function SessionProvider({ children }: SessionProviderProps) {
  return (
    <NextAuthSessionProvider
      // Poll session every 4 minutes to keep it fresh
      // With Keycloak's 5-minute access token lifetime and 60-second refresh buffer,
      // polling at 4 minutes ensures we catch the refreshed token after server-side refresh
      // but don't poll too frequently (which wastes resources)
      refetchInterval={4 * 60}
      // Sync session when user switches tabs/windows
      // This ensures multi-tab session consistency
      refetchOnWindowFocus={true}
      // Base path for Auth.js API routes
      basePath="/api/auth"
    >
      <SessionMonitorWrapper>{children}</SessionMonitorWrapper>
    </NextAuthSessionProvider>
  )
}
