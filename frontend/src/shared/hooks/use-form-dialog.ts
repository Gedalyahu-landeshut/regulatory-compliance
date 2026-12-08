/**
 * useFormDialog Hook
 *
 * Generic hook for managing form dialog state with manual validation
 * Handles form values, errors, submission state, and common operations
 *
 * Best for simple forms that don't need React Hook Form complexity
 */

"use client"

import { useState, useCallback, useRef, useEffect } from "react"

export interface UseFormDialogOptions<T> {
  /** Initial/empty form values */
  defaultValues: T
  /** Entry being edited (null for add mode) */
  editingEntry?: T | null
  /** Whether dialog is open */
  open: boolean
}

export interface UseFormDialogReturn<T> {
  /** Current form values */
  formValues: T
  /** Field-level error messages */
  formErrors: Partial<Record<keyof T, string>>
  /** Whether form is currently submitting */
  isSubmitting: boolean
  /** Whether in edit mode (vs add mode) */
  isEdit: boolean
  /** Update form values */
  setFormValues: React.Dispatch<React.SetStateAction<T>>
  /** Update form errors */
  setFormErrors: React.Dispatch<React.SetStateAction<Partial<Record<keyof T, string>>>>
  /** Update submission state */
  setIsSubmitting: React.Dispatch<React.SetStateAction<boolean>>
  /** Handle input change and clear field error */
  handleInputChange: (field: keyof T, value: any) => void
  /** Reset form to default or editing values */
  resetForm: () => void
  /** Clear error for specific field */
  clearFieldError: (field: keyof T) => void
  /** Clear all errors */
  clearAllErrors: () => void
}

/**
 * Hook for managing form dialog state
 *
 * @example
 * ```typescript
 * interface MyFormValues {
 *   name: string
 *   email: string
 * }
 *
 * const EMPTY_FORM: MyFormValues = { name: "", email: "" }
 *
 * function MyDialog({ open, editingEntry }) {
 *   const {
 *     formValues,
 *     formErrors,
 *     isSubmitting,
 *     isEdit,
 *     handleInputChange,
 *     setFormErrors,
 *     setIsSubmitting,
 *   } = useFormDialog({
 *     defaultValues: EMPTY_FORM,
 *     editingEntry,
 *     open,
 *   })
 *
 *   const handleSubmit = async () => {
 *     setIsSubmitting(true)
 *     try {
 *       await saveData(formValues)
 *     } catch (error) {
 *       const fieldErrors = extractValidationErrors(error)
 *       setFormErrors(fieldErrors)
 *     } finally {
 *       setIsSubmitting(false)
 *     }
 *   }
 *
 *   return (
 *     <div>
 *       <input
 *         value={formValues.name}
 *         onChange={(e) => handleInputChange("name", e.target.value)}
 *       />
 *       {formErrors.name && <span>{formErrors.name}</span>}
 *     </div>
 *   )
 * }
 * ```
 */
export function useFormDialog<T extends Record<string, any>>({
  defaultValues,
  editingEntry,
  open,
}: UseFormDialogOptions<T>): UseFormDialogReturn<T> {
  // Track the previous open state to detect when dialog opens
  const prevOpenRef = useRef(open)

  // Compute initial values based on editingEntry (Pattern 1: Initialize directly)
  const getInitialValues = useCallback(() => {
    return editingEntry || defaultValues
  }, [editingEntry, defaultValues])

  const [formValues, setFormValues] = useState<T>(getInitialValues)
  const [formErrors, setFormErrors] = useState<Partial<Record<keyof T, string>>>({})
  const [isSubmitting, setIsSubmitting] = useState(false)

  const isEdit = !!editingEntry

  // Reset form to default or editing values (for manual resets)
  const resetForm = useCallback(() => {
    setFormValues(editingEntry || defaultValues)
    setFormErrors({})
    setIsSubmitting(false)
  }, [editingEntry, defaultValues])

  // Reset form when dialog opens (detect open transition)
  // Using ref to detect the transition from closed to open
  useEffect(() => {
    const wasOpen = prevOpenRef.current
    prevOpenRef.current = open

    // Only reset when transitioning from closed to open
    if (open && !wasOpen) {
      // eslint-disable-next-line react-hooks/set-state-in-effect -- Intentional: Resetting form state when dialog opens is a valid use case for syncing with external dialog state
      resetForm()
    }
  }, [open, resetForm])

  // Handle input change and clear field error
  const handleInputChange = useCallback((field: keyof T, value: any) => {
    setFormValues((prev) => ({ ...prev, [field]: value }))
    // Clear error for this field when user starts typing
    setFormErrors((prev) => {
      if (prev[field]) {
        const newErrors = { ...prev }
        delete newErrors[field]
        return newErrors
      }
      return prev
    })
  }, [])

  // Clear error for specific field
  const clearFieldError = useCallback((field: keyof T) => {
    setFormErrors((prev) => {
      if (prev[field]) {
        const newErrors = { ...prev }
        delete newErrors[field]
        return newErrors
      }
      return prev
    })
  }, [])

  // Clear all errors
  const clearAllErrors = useCallback(() => {
    setFormErrors({})
  }, [])

  return {
    formValues,
    formErrors,
    isSubmitting,
    isEdit,
    setFormValues,
    setFormErrors,
    setIsSubmitting,
    handleInputChange,
    resetForm,
    clearFieldError,
    clearAllErrors,
  }
}
