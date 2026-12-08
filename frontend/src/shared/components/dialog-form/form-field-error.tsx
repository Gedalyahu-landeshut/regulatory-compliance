/**
 * FormFieldError Component
 *
 * Displays field-level validation error messages
 * Consistent error styling across all forms
 */

import { cn } from "@/shared/lib/utils"

export interface FormFieldErrorProps {
  /** Error message to display */
  error?: string
  /** Additional CSS classes */
  className?: string
}

/**
 * Component for displaying form field errors
 *
 * @example
 * ```typescript
 * <Input value={name} onChange={...} />
 * <FormFieldError error={formErrors.name} />
 * ```
 */
export function FormFieldError({ error, className }: FormFieldErrorProps) {
  if (!error) return null

  return (
    <p className={cn("text-xs text-destructive", className)}>
      {error}
    </p>
  )
}
