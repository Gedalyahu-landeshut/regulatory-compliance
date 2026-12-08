import { Edit, Loader2, Save, X } from "lucide-react"
import { Button } from "@/shared/ui/button"

interface FormActionsProps {
  /**
   * Whether the form is in edit mode
   */
  isEditing: boolean

  /**
   * Whether the form is currently submitting
   */
  isSubmitting?: boolean

  /**
   * Whether the entity exists (for showing "Update" vs "Create")
   */
  exists?: boolean

  /**
   * Callback when Edit button is clicked
   */
  onEdit: () => void

  /**
   * Callback when Cancel button is clicked
   */
  onCancel: () => void

  /**
   * Custom submit handler (optional - can use form onSubmit instead)
   */
  onSubmit?: () => void

  /**
   * Custom edit button text
   */
  editText?: string

  /**
   * Custom save button text
   */
  saveText?: string

  /**
   * Custom cancel button text
   */
  cancelText?: string

  /**
   * Whether the form is disabled
   */
  disabled?: boolean
}

/**
 * Shared component for form action buttons (Edit/Save/Cancel).
 * Provides consistent UX across all editable forms.
 *
 * @example
 * // In view mode - shows Edit button
 * <FormActions
 *   isEditing={false}
 *   exists={true}
 *   onEdit={() => setIsEditing(true)}
 *   onCancel={() => setIsEditing(false)}
 * />
 *
 * @example
 * // In edit mode - shows Save and Cancel
 * <FormActions
 *   isEditing={true}
 *   isSubmitting={isSubmitting}
 *   exists={true}
 *   onEdit={() => setIsEditing(true)}
 *   onCancel={handleCancel}
 * />
 */
export function FormActions({
  isEditing,
  isSubmitting = false,
  exists = false,
  onEdit,
  onCancel,
  onSubmit,
  editText = "Edit",
  saveText,
  cancelText = "Cancel",
  disabled = false,
}: FormActionsProps) {
  // In view mode, show Edit button
  if (!isEditing) {
    return (
      <Button
        variant="outline"
        size="sm"
        onClick={onEdit}
        disabled={disabled}
      >
        <Edit className="h-4 w-4 mr-2" />
        {editText}
      </Button>
    )
  }

  // In edit mode, show Save and Cancel
  const buttonText = saveText || (exists ? "Save Changes" : "Create")

  return (
    <div className="flex gap-2">
      <Button
        type={onSubmit ? "button" : "submit"}
        onClick={onSubmit}
        disabled={isSubmitting || disabled}
      >
        {isSubmitting && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
        {!isSubmitting && <Save className="h-4 w-4 mr-2" />}
        {buttonText}
      </Button>
      <Button
        type="button"
        variant="outline"
        onClick={onCancel}
        disabled={isSubmitting}
      >
        <X className="h-4 w-4 mr-2" />
        {cancelText}
      </Button>
    </div>
  )
}
