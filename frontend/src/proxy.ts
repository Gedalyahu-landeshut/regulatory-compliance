/**
 * Next.js Proxy with Auth.js v5
 *
 * This proxy protects routes and handles authentication:
 * - Intercepts all requests before they reach your pages
 * - Checks authentication status via Auth.js
 * - Automatically refreshes tokens when needed
 * - Redirects unauthenticated users to sign-in
 * - Redirects when token refresh fails
 */

import { auth } from "@/auth"
import { NextResponse } from "next/server"

/**
 * Next.js 16 uses named "proxy" export (replaces "middleware" convention).
 * The auth() wrapper automatically:
 * 1. Checks if user is authenticated
 * 2. Refreshes tokens if needed (via JWT callback)
 * 3. Redirects to sign-in if unauthorized (via authorized() callback)
 */
export const proxy = auth((req) => {
  // Additional check: If token refresh failed, redirect to sign-in
  if (req.auth?.error === "RefreshAccessTokenError") {
    console.log("[Proxy] Token refresh failed, redirecting to sign-in")
    const signInUrl = new URL("/api/auth/signin", req.url)
    // Preserve the callback URL so user returns to intended page after login
    signInUrl.searchParams.set("callbackUrl", req.url)
    return NextResponse.redirect(signInUrl)
  }

  // Continue with the request if no errors
  return NextResponse.next()
})

/**
 * Matcher configuration - which routes this proxy applies to
 *
 * This proxy runs on:
 * - All routes EXCEPT:
 *   - Static files (_next/static)
 *   - Image optimization (_next/image)
 *   - Favicon and other static assets (ico, svg, png, etc.)
 *   - API routes (handled separately by route handlers)
 */
export const config = {
  matcher: [
    /*
     * Match all request paths except:
     * - /api/ (API routes - handled by route handlers)
     * - _next/static (static files)
     * - _next/image (image optimization)
     * - favicon.ico, sitemap.xml, robots.txt (static assets)
     * - Files with extensions (images, fonts, etc.)
     */
    "/((?!api/|_next/static|_next/image|favicon.ico|sitemap.xml|robots.txt|.*\\.(?:svg|png|jpg|jpeg|gif|webp|ico|woff|woff2|ttf|eot)).*)",
  ],
}
