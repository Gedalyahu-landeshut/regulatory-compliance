/**
 * CAS/EINECS Number Validation Utilities
 *
 * Validates CAS and EINECS number formats using backend API validation.
 * The backend provides format validation and database existence checks.
 */

import {
  validateCasNumber as apiValidateCasNumber,
  validateEinecsNumber as apiValidateEinecsNumber,
} from "../api/cas-einecs"

/**
 * Validate CAS Number format using backend API
 * Calls GET /v1/reference-data/shared/cas-numbers/validate/{value}
 *
 * Backend validates using a two-step process:
 * 1. Database existence check (priority) - valid if exists in DB (legacy data support)
 * 2. Format validation - valid if matches regex pattern (XXXXX-XX-X)
 *
 * Frontend receives single 'valid' boolean as final verdict.
 *
 * @param value - The CAS number to validate
 * @returns Promise resolving to object with isValid boolean and error message
 */
export async function validateCasNumber(
  value: string
): Promise<{ isValid: boolean; error?: string }> {
  const trimmed = value.trim()

  if (!trimmed) {
    return { isValid: false, error: "CAS number is required" }
  }

  try {
    const response = await apiValidateCasNumber(trimmed)

    // Backend returns final verdict in 'valid' field
    if (!response.valid) {
      return {
        isValid: false,
        error: response.message || "Invalid CAS format",
      }
    }

    return { isValid: true }
  } catch (error) {
    // Fallback error handling for network issues
    console.error("CAS validation error:", error)
    return {
      isValid: false,
      error: "Unable to validate format. Please try again.",
    }
  }
}

/**
 * Validate EINECS Number format using backend API
 * Calls GET /v1/reference-data/shared/einecs-numbers/validate/{value}
 *
 * Backend validates using a two-step process:
 * 1. Database existence check (priority) - valid if exists in DB (legacy data support)
 * 2. Format validation - valid if matches regex pattern (2XX-XXX-X to 5XX-XXX-X)
 *
 * Frontend receives single 'valid' boolean as final verdict.
 *
 * @param value - The EINECS number to validate
 * @returns Promise resolving to object with isValid boolean and error message
 */
export async function validateEinecsNumber(
  value: string
): Promise<{ isValid: boolean; error?: string }> {
  const trimmed = value.trim()

  if (!trimmed) {
    return { isValid: false, error: "EINECS number is required" }
  }

  try {
    const response = await apiValidateEinecsNumber(trimmed)

    // Backend returns final verdict in 'valid' field
    if (!response.valid) {
      return {
        isValid: false,
        error: response.message || "Invalid EINECS format",
      }
    }

    return { isValid: true }
  } catch (error) {
    // Fallback error handling for network issues
    console.error("EINECS validation error:", error)
    return {
      isValid: false,
      error: "Unable to validate format. Please try again.",
    }
  }
}
