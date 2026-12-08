import Link from "next/link"
import { AlertTriangle, Shield, Home, KeyRound } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "@/shared/ui/card"
import { Alert, AlertDescription } from "@/shared/ui/alert"

/**
 * Auth.js Error Page
 *
 * Handles authentication errors from NextAuth.js with user-friendly messages
 * matching the Regplatform design system.
 *
 * Error types from NextAuth.js:
 * - Configuration: Server configuration error
 * - AccessDenied: User or admin denied access
 * - Verification: Verification token expired or already used
 * - OAuthSignin: Error constructing OAuth authorization URL
 * - OAuthCallback: Error handling OAuth callback
 * - OAuthCreateAccount: Could not create OAuth provider user
 * - EmailCreateAccount: Could not create email provider user
 * - Callback: Error in OAuth callback handler route
 * - OAuthAccountNotLinked: Email already associated with another account
 * - EmailSignin: Sending verification email failed
 * - CredentialsSignin: Credentials sign in failed
 * - SessionRequired: Page content requires user to be signed in
 * - Default: Catch-all for other errors
 */

interface AuthErrorPageProps {
  searchParams: Promise<{
    error?: string
  }>
}

const errorConfig = {
  Configuration: {
    title: "Configuration Error",
    description: "There is a problem with the server authentication configuration.",
    userAction: "Please contact your system administrator or try again later.",
  },
  AccessDenied: {
    title: "Access Denied",
    description: "You do not have permission to access this resource.",
    userAction: "If you believe this is an error, please contact your system administrator.",
  },
  Verification: {
    title: "Verification Failed",
    description: "The verification link is invalid or has expired.",
    userAction: "Please request a new verification email or sign in again.",
  },
  OAuthSignin: {
    title: "OAuth Sign-In Error",
    description: "Could not initiate the sign-in process.",
    userAction: "Please try signing in again. If the problem persists, contact support.",
  },
  OAuthCallback: {
    title: "OAuth Callback Error",
    description: "An error occurred during the authentication process.",
    userAction: "Please try signing in again. If the problem persists, contact support.",
  },
  OAuthCreateAccount: {
    title: "Account Creation Failed",
    description: "Could not create your account.",
    userAction: "Please try signing in again or contact support for assistance.",
  },
  OAuthAccountNotLinked: {
    title: "Account Already Exists",
    description: "This email is already associated with another account.",
    userAction: "Please sign in using your original authentication method, or contact support to link accounts.",
  },
  SessionRequired: {
    title: "Sign In Required",
    description: "You must be signed in to access this page.",
    userAction: "Please sign in to continue.",
  },
  Default: {
    title: "Authentication Error",
    description: "An unexpected error occurred during authentication.",
    userAction: "Please try signing in again. If the problem persists, contact support.",
  },
} as const

type ErrorType = keyof typeof errorConfig

export default async function AuthErrorPage({ searchParams }: AuthErrorPageProps) {
  const params = await searchParams
  const errorType = (params.error || "Default") as ErrorType
  const config = errorConfig[errorType] || errorConfig.Default

  return (
    <div className="flex min-h-screen items-center justify-center p-4 bg-gradient-to-br from-slate-50 via-red-50 to-slate-100">
      {/* Background Pattern */}
      <div className="absolute inset-0 bg-grid-slate-200/50 [mask-image:radial-gradient(ellipse_at_center,transparent_20%,black)]" />

      <div className="relative w-full max-w-lg">
        {/* Logo/Brand Area */}
        <div className="mb-8 text-center">
          <div className="mx-auto mb-4 flex h-20 w-20 items-center justify-center rounded-2xl bg-gradient-to-br from-blue-600 to-blue-700 shadow-lg shadow-blue-500/30">
            <Shield className="h-10 w-10 text-white" />
          </div>
          <h1 className="text-3xl font-bold text-slate-900">Regulatory Compliance Platform</h1>
          <p className="mt-2 text-sm text-slate-600">Cosmetic Product Lifecycle Management</p>
        </div>

        {/* Error Card */}
        <Card className="border-red-200 bg-white/80 shadow-xl backdrop-blur-sm">
          <CardHeader className="space-y-4 text-center pb-4">
            <div className="mx-auto flex h-20 w-20 items-center justify-center rounded-full bg-red-100 ring-8 ring-red-50">
              <AlertTriangle className="h-10 w-10 text-red-600" />
            </div>
            <div className="space-y-2">
              <CardTitle className="text-2xl font-bold text-slate-900">
                {config.title}
              </CardTitle>
              <CardDescription className="text-base text-slate-600">
                {config.description}
              </CardDescription>
            </div>
          </CardHeader>

          <CardContent className="space-y-4">
            {/* User-friendly action message */}
            <Alert className="border-blue-200 bg-blue-50">
              <Shield className="h-4 w-4 text-blue-600" />
              <AlertDescription className="text-sm text-slate-700">
                {config.userAction}
              </AlertDescription>
            </Alert>

            {/* Support information */}
            <div className="rounded-lg border border-slate-200 bg-slate-50 p-4 text-center">
              <p className="text-sm text-slate-600">
                Need help?{" "}
                <a
                  href="mailto:support@regulatory platform.com"
                  className="font-medium text-blue-600 hover:text-blue-700 hover:underline"
                >
                  support@regulatory platform.com
                </a>
              </p>
            </div>
          </CardContent>

          <CardFooter className="flex flex-col gap-3 sm:flex-row">
            <Button
              asChild
              className="w-full sm:w-auto bg-blue-600 hover:bg-blue-700"
              size="lg"
            >
              <Link href="/api/auth/signin">
                <KeyRound className="mr-2 h-4 w-4" />
                Try Signing In Again
              </Link>
            </Button>
            <Button
              asChild
              variant="outline"
              className="w-full sm:w-auto border-slate-300 hover:bg-slate-100"
              size="lg"
            >
              <Link href="/">
                <Home className="mr-2 h-4 w-4" />
                Go to Home
              </Link>
            </Button>
          </CardFooter>
        </Card>

        {/* Footer */}
        <div className="mt-6 text-center text-xs text-slate-500">
          <p>Protected by Keycloak OAuth 2.0 with PKCE</p>
        </div>
      </div>
    </div>
  )
}
