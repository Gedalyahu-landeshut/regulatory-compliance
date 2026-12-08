"use client"

import { Suspense, useEffect } from "react"
import { signIn } from "next-auth/react"
import { useSearchParams } from "next/navigation"
import { Loader2, Shield } from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"

/**
 * Auto-Redirect Sign-In Page
 *
 * Automatically redirects unauthenticated users to Keycloak without showing
 * an intermediate sign-in page with buttons. Provides seamless SSO experience.
 * Preserves callbackUrl so users return to the page they were on.
 */
function SignInContent() {
  const searchParams = useSearchParams()
  const callbackUrl = searchParams.get("callbackUrl") || "/"

  useEffect(() => {
    // Automatically initiate Keycloak sign-in flow after a brief delay
    const timer = setTimeout(() => {
      signIn("keycloak", { callbackUrl })
    }, 500)

    return () => clearTimeout(timer)
  }, [callbackUrl])

  return (
    <div className="flex min-h-screen items-center justify-center p-4 bg-gradient-to-br from-slate-50 via-blue-50 to-slate-100">
      {/* Background Pattern */}
      <div className="absolute inset-0 bg-grid-slate-200/50 [mask-image:radial-gradient(ellipse_at_center,transparent_20%,black)]" />

      <div className="relative w-full max-w-md">
        {/* Logo/Brand Area */}
        <div className="mb-8 text-center">
          <div className="mx-auto mb-4 flex h-20 w-20 items-center justify-center rounded-2xl bg-gradient-to-br from-blue-600 to-blue-700 shadow-lg shadow-blue-500/30">
            <Shield className="h-10 w-10 text-white" />
          </div>
          <h1 className="text-3xl font-bold text-slate-900">Regulatory Compliance Platform</h1>
          <p className="mt-2 text-sm text-slate-600">Cosmetic Product Lifecycle Management</p>
        </div>

        {/* Sign-in Card */}
        <Card className="border-slate-200 bg-white/80 shadow-xl backdrop-blur-sm">
          <CardHeader className="space-y-4 text-center pb-4">
            <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-full bg-blue-100 ring-8 ring-blue-50">
              <Loader2 className="h-8 w-8 animate-spin text-blue-600" />
            </div>
            <div className="space-y-2">
              <CardTitle className="text-2xl font-bold text-slate-900">
                Authenticating...
              </CardTitle>
              <CardDescription className="text-base text-slate-600">
                Redirecting you to secure sign-in
              </CardDescription>
            </div>
          </CardHeader>

          <CardContent className="space-y-6 pt-2">
            {/* Manual Trigger */}
            <div className="rounded-lg border border-slate-200 bg-slate-50 p-4 text-center">
              <p className="mb-3 text-sm text-slate-600">
                Not redirected automatically?
              </p>
              <Button
                onClick={() => signIn("keycloak", { callbackUrl })}
                className="w-full bg-blue-600 hover:bg-blue-700"
                size="lg"
              >
                Sign In with Keycloak
              </Button>
            </div>

            {/* Security Notice */}
            <div className="flex items-start gap-2 rounded-lg bg-blue-50 p-3 text-xs text-slate-600">
              <Shield className="h-4 w-4 shrink-0 text-blue-600 mt-0.5" />
              <p>
                Your credentials are secured with enterprise-grade encryption.
                You&apos;ll be redirected to Keycloak for authentication.
              </p>
            </div>
          </CardContent>
        </Card>

        {/* Footer */}
        <div className="mt-6 text-center text-xs text-slate-500">
          <p>Protected by Keycloak OAuth 2.0 with PKCE</p>
        </div>
      </div>
    </div>
  )
}

export default function SignInPage() {
  return (
    <Suspense
      fallback={
        <div className="flex min-h-screen items-center justify-center">
          <Loader2 className="h-8 w-8 animate-spin text-blue-600" />
        </div>
      }
    >
      <SignInContent />
    </Suspense>
  )
}
