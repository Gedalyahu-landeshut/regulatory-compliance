/**
 * Shared Form Utilities
 *
 * Utilities for handling form validation, sanitization, and error parsing
 * Used across all form dialogs in the application
 */

import type { ApiError } from "./api-client"

/**
 * Extract field-level validation errors from RFC 9457 ProblemDetail response
 *
 * Parses the ProblemDetail structure from backend API errors and converts
 * JSON Pointer format (#/fieldName) to field names for form error display
 *
 * @param error - Error object from API call (should contain problemDetail)
 * @returns Record mapping field names to error messages, or empty object if no errors
 *
 * @example
 * ```typescript
 * try {
 *   await createEntry(data)
 * } catch (error) {
 *   const fieldErrors = extractValidationErrors(error)
 *   // { name: "Name is required", casNumber: "Invalid CAS format" }
 *   setFormErrors(fieldErrors)
 * }
 * ```
 */
export function extractValidationErrors(error: unknown): Record<string, string> {
  if (error && typeof error === "object" && "problemDetail" in error) {
    const apiError = error as ApiError
    const validationErrors = apiError.problemDetail?.errors

    if (validationErrors && validationErrors.length > 0) {
      const fieldErrors: Record<string, string> = {}

      validationErrors.forEach((validationError) => {
        // Convert JSON Pointer (#/fieldName or #/field/subfield) to field name
        const fieldPath = validationError.pointer.replace("#/", "")

        // Handle nested fields (e.g., maxConcentration/value -> maxConcentration)
        // For now, we map to the root field
        const rootField = fieldPath.split("/")[0]

        fieldErrors[rootField] = validationError.detail
      })

      return fieldErrors
    }
  }

  return {}
}

/**
 * Sanitize form data by trimming strings and converting empty strings to null
 *
 * Common preprocessing step before submitting form data to backend
 * - Trims whitespace from string values
 * - Converts empty strings to null for optional fields
 * - Preserves other data types unchanged
 *
 * @param data - Form data object to sanitize
 * @returns Sanitized copy of the data
 *
 * @example
 * ```typescript
 * const formData = { name: "  Test  ", comment: "", id: 123 }
 * const cleaned = sanitizeFormData(formData)
 * // { name: "Test", comment: null, id: 123 }
 * ```
 */
export function sanitizeFormData<T extends Record<string, any>>(data: T): T {
  const sanitized = { ...data } as any

  Object.keys(sanitized).forEach((key) => {
    const value = sanitized[key]

    if (typeof value === "string") {
      const trimmed = value.trim()
      // Convert empty strings to null for optional fields
      sanitized[key] = trimmed === "" ? null : trimmed
    }
  })

  return sanitized as T
}

/**
 * Check if an error is an API validation error (400 Bad Request with field errors)
 *
 * @param error - Error object to check
 * @returns true if error contains validation errors
 */
export function isValidationError(error: unknown): boolean {
  if (error && typeof error === "object" && "problemDetail" in error) {
    const apiError = error as ApiError
    return (
      apiError.status === 400 &&
      !!apiError.problemDetail?.errors &&
      apiError.problemDetail.errors.length > 0
    )
  }
  return false
}
