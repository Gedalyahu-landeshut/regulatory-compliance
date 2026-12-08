/**
 * useApiErrors Hook
 *
 * Hook for handling API error parsing and field-level error display
 * Works with both manual state and React Hook Form
 */

"use client"

import { useState, useCallback } from "react"
import { extractValidationErrors } from "../lib/form-utils"

export interface UseApiErrorsReturn<T> {
  /** Field-level error messages */
  fieldErrors: Partial<Record<keyof T, string>>
  /** Handle an error and extract field errors */
  handleError: (error: unknown) => void
  /** Clear error for specific field */
  clearFieldError: (field: keyof T) => void
  /** Clear all errors */
  clearAllErrors: () => void
  /** Set field errors manually */
  setFieldErrors: React.Dispatch<React.SetStateAction<Partial<Record<keyof T, string>>>>
}

/**
 * Hook for managing API validation errors
 *
 * Automatically parses RFC 9457 ProblemDetail errors from backend
 * and provides field-level error state management
 *
 * @example
 * ```typescript
 * interface MyFormValues {
 *   name: string
 *   email: string
 * }
 *
 * function MyForm() {
 *   const { fieldErrors, handleError, clearFieldError } = useApiErrors<MyFormValues>()
 *
 *   const handleSubmit = async (data: MyFormValues) => {
 *     try {
 *       await saveData(data)
 *     } catch (error) {
 *       handleError(error)  // Auto-parses and sets field errors
 *     }
 *   }
 *
 *   return (
 *     <div>
 *       <input onChange={() => clearFieldError("name")} />
 *       {fieldErrors.name && <span>{fieldErrors.name}</span>}
 *     </div>
 *   )
 * }
 * ```
 */
export function useApiErrors<T extends Record<string, any>>(): UseApiErrorsReturn<T> {
  const [fieldErrors, setFieldErrors] = useState<Partial<Record<keyof T, string>>>({})

  // Handle error and extract validation errors
  const handleError = useCallback((error: unknown) => {
    const errors = extractValidationErrors(error)
    setFieldErrors(errors as Partial<Record<keyof T, string>>)
  }, [])

  // Clear error for specific field
  const clearFieldError = useCallback((field: keyof T) => {
    setFieldErrors((prev) => {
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
    setFieldErrors({})
  }, [])

  return {
    fieldErrors,
    handleError,
    clearFieldError,
    clearAllErrors,
    setFieldErrors,
  }
}
