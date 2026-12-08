/**
 * Auth.js API Route Handler
 *
 * Handles all authentication-related API routes:
 * - GET /api/auth/signin - Sign in page
 * - POST /api/auth/signin/:provider - Initiate sign in with provider
 * - GET/POST /api/auth/callback/:provider - OAuth callback
 * - GET /api/auth/signout - Sign out page
 * - POST /api/auth/signout - Sign out action
 * - GET /api/auth/session - Get current session
 * - GET /api/auth/csrf - Get CSRF token
 * - GET /api/auth/providers - Get configured providers
 */

import { handlers } from "@/auth"

// Export Auth.js route handlers for GET and POST
export const { GET, POST } = handlers
