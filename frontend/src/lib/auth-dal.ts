/**
 * Authentication Data Access Layer (DAL)
 *
 * Provides server-side authentication utilities following clean architecture principles.
 * Separates authentication logic from business logic.
 *
 * Usage:
 * - Use in Server Components and Server Actions
 * - NOT for use in Client Components (use session from useSession hook instead)
 */

import { redirect } from "next/navigation"
import { auth } from "@/auth"
import type { Session } from "next-auth"

// ============================================
// Role Type (inline - roles extracted from Keycloak)
// ============================================

/**
 * User role type
 * Roles are extracted from Keycloak realm_access.roles
 */
export type Role = string

// ============================================
// Role Checking Utilities (inline)
// ============================================

function checkRole(userRoles: string[], role: string): boolean {
  return userRoles.includes(role)
}

function checkAnyRole(userRoles: string[], roles: string[]): boolean {
  return roles.some(role => userRoles.includes(role))
}

function checkAllRoles(userRoles: string[], roles: string[]): boolean {
  return roles.every(role => userRoles.includes(role))
}

// ============================================
// Session Verification
// ============================================

/**
 * Verify that user has a valid session
 *
 * @returns Session object
 * @throws Redirects to sign-in page if not authenticated
 *
 * @example
 * ```typescript
 * export default async function ProtectedPage() {
 *   const session = await verifySession()
 *   return <div>Welcome {session.user.name}</div>
 * }
 * ```
 */
export async function verifySession(): Promise<Session> {
  // DEV BYPASS: Skip auth when no Keycloak configured
  if (process.env.NODE_ENV === "development" && !process.env.AUTH_KEYCLOAK_ID) {
    console.warn("[Auth DAL] DEV MODE: Bypassing authentication (no AUTH_KEYCLOAK_ID)")
    return {
      user: {
        id: "dev-user",
        name: "Dev User",
        email: "dev@localhost",
        roles: ["admin"],
      },
      expires: new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString(),
      accessToken: "dev-token",
    } as Session
  }

  const session = await auth()

  if (!session || !session.user) {
    redirect("/api/auth/signin")
  }

  // Check if token refresh failed
  if (session.error === "RefreshAccessTokenError") {
    console.error("[Auth DAL] Token refresh failed, forcing re-authentication")
    redirect("/api/auth/signin")
  }

  return session
}

/**
 * Get current session without redirect
 *
 * @returns Session object or null if not authenticated
 *
 * @example
 * ```typescript
 * const session = await getSession()
 * if (session) {
 *   // User is authenticated
 * }
 * ```
 */
export async function getSession(): Promise<Session | null> {
  const session = await auth()

  if (!session || !session.user) {
    return null
  }

  // Check if token refresh failed
  if (session.error === "RefreshAccessTokenError") {
    return null
  }

  return session
}

// ============================================
// Role-Based Access Control
// ============================================

/**
 * Require user to have a specific role
 *
 * @param role - Required role
 * @returns Session object
 * @throws Redirects to unauthorized page if user doesn't have role
 *
 * @example
 * ```typescript
 * export default async function AdminPage() {
 *   const session = await requireRole(Role.SYSTEM_ADMINISTRATOR)
 *   return <AdminDashboard />
 * }
 * ```
 */
export async function requireRole(role: Role): Promise<Session> {
  const session = await verifySession()

  if (!checkRole(session.user.roles, role)) {
    console.warn(`[Auth DAL] User ${session.user.email} denied access - requires role: ${role}`)
    redirect("/unauthorized")
  }

  return session
}

/**
 * Require user to have any of the specified roles
 *
 * @param roles - Array of acceptable roles
 * @returns Session object
 * @throws Redirects to unauthorized page if user doesn't have any role
 *
 * @example
 * ```typescript
 * export default async function ReviewPage() {
 *   const session = await requireAnyRole([
 *     Role.REGULATORY_REVIEWER,
 *     Role.REGULATION_ADMIN,
 *   ])
 *   return <ReviewDashboard />
 * }
 * ```
 */
export async function requireAnyRole(roles: Role[]): Promise<Session> {
  const session = await verifySession()

  if (!checkAnyRole(session.user.roles, roles)) {
    console.warn(
      `[Auth DAL] User ${session.user.email} denied access - requires one of: ${roles.join(", ")}`
    )
    redirect("/unauthorized")
  }

  return session
}

/**
 * Require user to have all of the specified roles
 *
 * @param roles - Array of required roles
 * @returns Session object
 * @throws Redirects to unauthorized page if user doesn't have all roles
 *
 * @example
 * ```typescript
 * export default async function SpecialPage() {
 *   const session = await requireAllRoles([
 *     Role.REGULATION_CREATOR,
 *     Role.REGULATORY_REVIEWER,
 *   ])
 *   return <SpecialFeature />
 * }
 * ```
 */
export async function requireAllRoles(roles: Role[]): Promise<Session> {
  const session = await verifySession()

  if (!checkAllRoles(session.user.roles, roles)) {
    console.warn(
      `[Auth DAL] User ${session.user.email} denied access - requires all of: ${roles.join(", ")}`
    )
    redirect("/unauthorized")
  }

  return session
}

/**
 * Check if current user has a specific role (without redirect)
 *
 * @param role - Role to check
 * @returns true if user has the role, false otherwise
 *
 * @example
 * ```typescript
 * export default async function Page() {
 *   const isAdmin = await hasRole(Role.SYSTEM_ADMINISTRATOR)
 *   return (
 *     <div>
 *       {isAdmin && <AdminPanel />}
 *       <NormalContent />
 *     </div>
 *   )
 * }
 * ```
 */
export async function hasRole(role: Role): Promise<boolean> {
  const session = await getSession()
  if (!session) {
    return false
  }
  return checkRole(session.user.roles, role)
}

/**
 * Check if current user has any of the specified roles (without redirect)
 *
 * @param roles - Array of acceptable roles
 * @returns true if user has at least one role, false otherwise
 */
export async function hasAnyRole(roles: Role[]): Promise<boolean> {
  const session = await getSession()
  if (!session) {
    return false
  }
  return checkAnyRole(session.user.roles, roles)
}

/**
 * Check if current user has all of the specified roles (without redirect)
 *
 * @param roles - Array of required roles
 * @returns true if user has all roles, false otherwise
 */
export async function hasAllRoles(roles: Role[]): Promise<boolean> {
  const session = await getSession()
  if (!session) {
    return false
  }
  return checkAllRoles(session.user.roles, roles)
}

// ============================================
// API Authorization
// ============================================

/**
 * Authorize API request with optional role check
 *
 * @param requiredRole - Optional role requirement
 * @returns Session and access token
 * @throws Returns 401 or 403 JSON response if unauthorized
 *
 * @example
 * ```typescript
 * import { authorizeRequest } from "@/lib/auth-dal"
 * import { Role } from "@/lib/roles"
 * import { NextResponse } from "next/server"
 *
 * export async function GET() {
 *   try {
 *     const { session, accessToken } = await authorizeRequest(Role.REGULATORY_REVIEWER)
 *
 *     // Make authenticated API call to backend
 *     const response = await fetch("http://backend/api/v1/substances", {
 *       headers: {
 *         Authorization: `Bearer ${accessToken}`,
 *       },
 *     })
 *
 *     return NextResponse.json(await response.json())
 *   } catch (error) {
 *     return error // Error is already a NextResponse
 *   }
 * }
 * ```
 */
export async function authorizeRequest(requiredRole?: Role): Promise<{
  session: Session
  accessToken: string
}> {
  const session = await auth()

  // Check authentication
  if (!session || !session.user) {
    throw new Response(
      JSON.stringify({ error: "Unauthorized", message: "Authentication required" }),
      { status: 401, headers: { "Content-Type": "application/json" } }
    )
  }

  // Check token refresh errors
  if (session.error === "RefreshAccessTokenError") {
    throw new Response(
      JSON.stringify({ error: "Unauthorized", message: "Session expired, please sign in again" }),
      { status: 401, headers: { "Content-Type": "application/json" } }
    )
  }

  // Check role if required
  if (requiredRole && !checkRole(session.user.roles, requiredRole)) {
    throw new Response(
      JSON.stringify({
        error: "Forbidden",
        message: `Insufficient permissions - requires role: ${requiredRole}`,
      }),
      { status: 403, headers: { "Content-Type": "application/json" } }
    )
  }

  return {
    session,
    accessToken: session.accessToken,
  }
}

// ============================================
// User Information
// ============================================

/**
 * Get current user ID
 *
 * @returns User ID or null if not authenticated
 */
export async function getCurrentUserId(): Promise<string | null> {
  const session = await getSession()
  return session?.user?.id || null
}

/**
 * Get current user email
 *
 * @returns User email or null if not authenticated
 */
export async function getCurrentUserEmail(): Promise<string | null> {
  const session = await getSession()
  return session?.user?.email || null
}

/**
 * Get current user roles
 *
 * @returns Array of user roles or empty array if not authenticated
 */
export async function getCurrentUserRoles(): Promise<string[]> {
  const session = await getSession()
  return session?.user?.roles || []
}
