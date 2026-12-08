"use client"

/**
 * Dashboard Error Boundary
 *
 * Catches errors in the raw materials dashboard and displays a user-friendly error UI.
 * Prevents the entire page from crashing due to errors in:
 * - Table rendering
 * - Filter operations
 * - Dialog interactions
 * - Data fetching
 *
 * @see React Error Boundaries: https://react.dev/reference/react/Component#catching-rendering-errors-with-an-error-boundary
 */

import * as React from "react"
import { AlertCircle, RefreshCw } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"

interface DashboardErrorBoundaryProps {
  /**
   * Child components to render
   */
  children: React.ReactNode
}

interface DashboardErrorBoundaryState {
  /**
   * Error that was caught
   */
  error: Error | null

  /**
   * Whether an error boundary has caught an error
   */
  hasError: boolean
}

/**
 * DashboardErrorBoundary Component
 *
 * React Error Boundary for catching and displaying errors in the dashboard.
 * Displays a user-friendly error message with a recovery action.
 *
 * Error scenarios handled:
 * - Table component failures
 * - Filter processing errors
 * - Dialog rendering errors
 * - Event handler errors
 * - Async operation failures (if re-thrown)
 */
export class DashboardErrorBoundary extends React.Component<
  DashboardErrorBoundaryProps,
  DashboardErrorBoundaryState
> {
  constructor(props: DashboardErrorBoundaryProps) {
    super(props)
    this.state = {
      error: null,
      hasError: false,
    }
  }

  /**
   * Update state when an error is caught
   */
  static getDerivedStateFromError(error: Error): DashboardErrorBoundaryState {
    return {
      error,
      hasError: true,
    }
  }

  /**
   * Log error details for debugging
   */
  componentDidCatch(error: Error, errorInfo: React.ErrorInfo) {
    console.error("Dashboard Error Boundary caught an error:", error)
    console.error("Error Info:", errorInfo)
  }

  /**
   * Reset error state
   */
  handleReset = () => {
    this.setState({
      error: null,
      hasError: false,
    })

    // Optionally reload the page to fully reset state
    window.location.reload()
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="flex h-screen items-center justify-center bg-slate-50 p-4">
          <Card className="w-full max-w-md border-red-200 bg-white shadow-lg">
            <CardHeader className="space-y-2">
              <div className="flex items-center gap-3">
                <AlertCircle className="h-6 w-6 text-red-600" />
                <CardTitle className="text-lg text-red-800">Something went wrong</CardTitle>
              </div>
              <CardDescription className="text-sm text-slate-600">
                An error occurred in the raw materials dashboard. Please try refreshing the page.
              </CardDescription>
            </CardHeader>

            <CardContent className="space-y-4">
              {/* Error Details (Development Only) */}
              {process.env.NODE_ENV === "development" && this.state.error && (
                <div className="rounded-md bg-red-50 p-3 text-xs font-mono text-red-700">
                  <div className="font-semibold mb-1">Error:</div>
                  <div className="break-words whitespace-pre-wrap line-clamp-4">
                    {this.state.error.message}
                  </div>
                </div>
              )}

              {/* Recovery Actions */}
              <div className="flex flex-col gap-2 sm:flex-row">
                <Button
                  onClick={this.handleReset}
                  variant="default"
                  className="gap-2 flex-1"
                  size="sm"
                >
                  <RefreshCw className="h-4 w-4" />
                  Reload Page
                </Button>

                <Button
                  onClick={() => window.location.href = "/raw-materials"}
                  variant="outline"
                  className="flex-1"
                  size="sm"
                >
                  Go to Dashboard
                </Button>
              </div>

              {/* Help Text */}
              <div className="rounded-md bg-blue-50 p-2 text-xs text-blue-700">
                <p>
                  If this error persists, please contact support or{" "}
                  <a
                    href="https://github.com/issues"
                    target="_blank"
                    rel="noopener noreferrer"
                    className="font-semibold underline hover:text-blue-900"
                  >
                    report it
                  </a>
                  .
                </p>
              </div>
            </CardContent>
          </Card>
        </div>
      )
    }

    return this.props.children
  }
}
