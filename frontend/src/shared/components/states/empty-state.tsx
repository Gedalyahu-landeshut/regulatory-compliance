import { FileQuestion, Plus } from "lucide-react"
import { Button } from "@/shared/ui/button"

interface EmptyStateProps {
  /**
   * Icon to display (defaults to FileQuestion)
   */
  icon?: React.ComponentType<{ className?: string }>

  /**
   * Title text
   */
  title?: string

  /**
   * Description text
   */
  description?: string

  /**
   * Action button text
   */
  actionText?: string

  /**
   * Action button callback
   */
  onAction?: () => void

  /**
   * Whether to show the action button
   */
  showAction?: boolean

  /**
   * Custom icon for action button
   */
  actionIcon?: React.ComponentType<{ className?: string }>
}

/**
 * Shared component for displaying empty states.
 * Shows a centered message when no data is available.
 *
 * @example
 * // Simple empty state
 * {!exists && (
 *   <EmptyState
 *     title="No data available"
 *     description="Click Edit to add information"
 *   />
 * )}
 *
 * @example
 * // Empty state with action
 * <EmptyState
 *   title="No documents found"
 *   description="Upload your first document to get started"
 *   actionText="Upload Document"
 *   onAction={() => setUploadDialogOpen(true)}
 * />
 */
export function EmptyState({
  icon: Icon = FileQuestion,
  title = "No data available",
  description = "There is no information to display yet.",
  actionText,
  onAction,
  showAction = true,
  actionIcon: ActionIcon = Plus,
}: EmptyStateProps) {
  return (
    <div className="flex flex-col items-center justify-center min-h-[300px] p-8 text-center">
      <Icon className="h-12 w-12 text-slate-300 mb-4" />
      <h3 className="text-lg font-medium text-slate-900 mb-2">{title}</h3>
      <p className="text-sm text-slate-500 max-w-sm mb-6">{description}</p>
      {showAction && actionText && onAction && (
        <Button onClick={onAction} size="sm">
          <ActionIcon className="h-4 w-4 mr-2" />
          {actionText}
        </Button>
      )}
    </div>
  )
}

/**
 * Inline empty state (smaller, for use within cards)
 */
export function EmptyStateInline({
  icon: Icon = FileQuestion,
  title = "No data available",
  description,
}: Pick<EmptyStateProps, "icon" | "title" | "description">) {
  return (
    <div className="flex flex-col items-center py-8 px-4 text-center">
      <Icon className="h-8 w-8 text-slate-300 mb-2" />
      <p className="text-sm font-medium text-slate-600">{title}</p>
      {description && (
        <p className="text-xs text-slate-500 mt-1">{description}</p>
      )}
    </div>
  )
}

/**
 * Simple text-only empty state
 */
export function EmptyStateSimple({ message }: { message: string }) {
  return (
    <div className="text-sm text-slate-500 italic text-center py-4">
      {message}
    </div>
  )
}
