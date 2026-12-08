import { AlertCircle, RefreshCw } from "lucide-react"
import { Alert, AlertDescription, AlertTitle } from "@/shared/ui/alert"
import { Button } from "@/shared/ui/button"

interface ErrorStateProps {
  /**
   * The error object or message
   */
  error: Error | string | null

  /**
   * Callback to retry the failed operation
   */
  onRetry?: () => void

  /**
   * Custom error title
   */
  title?: string

  /**
   * Custom error message
   */
  message?: string

  /**
   * Whether the retry button should show loading state
   */
  isRetrying?: boolean

  /**
   * Custom retry button text
   */
  retryText?: string

  /**
   * Variant of the alert (default: "destructive")
   */
  variant?: "default" | "destructive"
}

/**
 * Shared component for displaying error states with retry functionality.
 * Provides consistent error UX across all components.
 *
 * @example
 * // Simple error display
 * {error && <ErrorState error={error} onRetry={refetch} />}
 *
 * @example
 * // Custom error message
 * <ErrorState
 *   error={error}
 *   title="Failed to Load Data"
 *   message="We couldn't fetch the information. Please try again."
 *   onRetry={refetch}
 *   isRetrying={isLoading}
 * />
 */
export function ErrorState({
  error,
  onRetry,
  title = "Error",
  message,
  isRetrying = false,
  retryText = "Try Again",
  variant = "destructive",
}: ErrorStateProps) {
  if (!error) {
    return null
  }

  const errorMessage =
    message || (typeof error === "string" ? error : error.message) || "An unexpected error occurred"

  return (
    <Alert variant={variant} className="my-4">
      <AlertCircle className="h-4 w-4" />
      <AlertTitle>{title}</AlertTitle>
      <AlertDescription className="mt-2">
        <div className="flex items-center justify-between gap-4">
          <p className="text-sm">{errorMessage}</p>
          {onRetry && (
            <Button
              variant="outline"
              size="sm"
              onClick={onRetry}
              disabled={isRetrying}
              className="shrink-0"
            >
              <RefreshCw
                className={`h-4 w-4 mr-2 ${isRetrying ? "animate-spin" : ""}`}
              />
              {retryText}
            </Button>
          )}
        </div>
      </AlertDescription>
    </Alert>
  )
}

/**
 * Full-page error state with centered content
 */
export function ErrorStatePage({
  error,
  onRetry,
  title = "Something went wrong",
  message,
  isRetrying = false,
}: ErrorStateProps) {
  const errorMessage =
    message ||
    (typeof error === "string" ? error : error?.message) ||
    "An unexpected error occurred"

  return (
    <div className="flex flex-col items-center justify-center min-h-[400px] p-8">
      <div className="text-center max-w-md">
        <AlertCircle className="h-12 w-12 text-destructive mx-auto mb-4" />
        <h3 className="text-lg font-semibold mb-2">{title}</h3>
        <p className="text-sm text-muted-foreground mb-6">{errorMessage}</p>
        {onRetry && (
          <Button onClick={onRetry} disabled={isRetrying}>
            <RefreshCw
              className={`h-4 w-4 mr-2 ${isRetrying ? "animate-spin" : ""}`}
            />
            Try Again
          </Button>
        )}
      </div>
    </div>
  )
}
