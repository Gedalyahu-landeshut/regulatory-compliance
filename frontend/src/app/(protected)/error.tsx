"use client"

import { useEffect } from "react"
import { AlertCircle, Home, RefreshCw } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "@/shared/ui/card"

interface ErrorProps {
  error: Error & { digest?: string }
  reset: () => void
}

/**
 * Global Error Boundary for Protected Routes
 *
 * Catches and displays errors that occur within protected pages
 * with professional styling matching the Regplatform design system.
 */
export default function Error({ error, reset }: ErrorProps) {
  useEffect(() => {
    // Log error to console for debugging (in production, send to error tracking service)
    console.error("Application error:", error)
  }, [error])

  // Determine user-friendly error message
  const getErrorMessage = (error: Error) => {
    // Check for common error types
    if (error.message.includes("fetch")) {
      return "Unable to connect to the server. Please check your internet connection."
    }
    if (error.message.includes("timeout")) {
      return "The request took too long to complete. Please try again."
    }
    if (error.message.includes("authentication") || error.message.includes("auth")) {
      return "There was a problem with your authentication. Please sign in again."
    }

    // Default message
    return "An unexpected error occurred. Our team has been notified."
  }

  return (
    <div className="flex min-h-[calc(100vh-4rem)] items-center justify-center p-4">
      <Card className="w-full max-w-md border-destructive/50 shadow-lg">
        <CardHeader className="space-y-3 text-center">
          <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-full bg-destructive/10">
            <AlertCircle className="h-8 w-8 text-destructive" />
          </div>
          <CardTitle className="text-2xl">Something went wrong</CardTitle>
          <CardDescription className="text-base">
            {getErrorMessage(error)}
          </CardDescription>
        </CardHeader>

        <CardContent className="space-y-4">
          {/* Technical details (collapsed by default in production) */}
          {process.env.NODE_ENV === "development" && (
            <details className="rounded-md border border-border bg-muted/50 p-4">
              <summary className="cursor-pointer text-sm font-medium text-muted-foreground hover:text-foreground">
                Technical Details
              </summary>
              <div className="mt-3 space-y-2">
                <div className="text-xs">
                  <div className="font-semibold text-foreground">Error Message:</div>
                  <code className="block mt-1 rounded bg-background p-2 text-destructive">
                    {error.message}
                  </code>
                </div>
                {error.digest && (
                  <div className="text-xs">
                    <div className="font-semibold text-foreground">Error ID:</div>
                    <code className="block mt-1 rounded bg-background p-2 font-mono text-muted-foreground">
                      {error.digest}
                    </code>
                  </div>
                )}
              </div>
            </details>
          )}
        </CardContent>

        <CardFooter className="flex flex-col gap-3 sm:flex-row">
          <Button
            onClick={reset}
            className="w-full sm:w-auto"
            variant="default"
          >
            <RefreshCw className="mr-2 h-4 w-4" />
            Try Again
          </Button>
          <Button
            onClick={() => window.location.href = "/substances"}
            variant="outline"
            className="w-full sm:w-auto"
          >
            <Home className="mr-2 h-4 w-4" />
            Go to Home
          </Button>
        </CardFooter>
      </Card>
    </div>
  )
}
