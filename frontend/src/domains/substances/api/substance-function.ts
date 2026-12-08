/**
 * Substance Primary Function Assignment API
 *
 * Handles API calls for one-to-one primary function assignments
 * Each substance has exactly ONE primary function (Humectant, Emollient, etc.)
 *
 * Backend Endpoints:
 * - PUT /v1/substances/{substanceId}/function/{functionId} - Assign/update function
 * - GET /v1/substances/{substanceId}/function - Get current function
 * - DELETE /v1/substances/{substanceId}/function - Remove function
 *
 * Note: This is a one-to-one relationship. The function is optional (can be null).
 */

import apiClient from "@/shared/lib/api-client"
import type { SubstanceFunctionAssignment } from "@/shared/types"

/**
 * Assign or update a primary function to a substance
 * Uses PUT for upsert semantics (idempotent)
 *
 * Note: If substance already has a function, it will be replaced (one-to-one)
 *
 * @param substanceId - UUID of the substance
 * @param functionId - UUID of the function to assign
 * @returns The substance's primary function assignment
 */
export async function assignPrimaryFunction(
  substanceId: string,
  functionId: string
): Promise<SubstanceFunctionAssignment> {
  const response = await apiClient.put<SubstanceFunctionAssignment>(
    `/v1/substances/${substanceId}/function/${functionId}`
  )

  return response.data
}

/**
 * Get substance's current primary function
 * Fetches from /v1/substances/{substanceId}/function
 *
 * @param substanceId - UUID of the substance
 * @returns Substance's current function or null if not set
 * @throws Error if substance not found or other errors
 *
 * Note: A 404 response is expected when no function is assigned to the substance.
 * We suppress the toast notification for this specific case.
 */
export async function getPrimaryFunction(
  substanceId: string
): Promise<SubstanceFunctionAssignment | null> {
  const response = await apiClient.get<SubstanceFunctionAssignment>(
    `/v1/substances/${substanceId}/function`,
    {
      // Suppress toast notification - caller will handle 404
      suppressToast: true,
    }
  )

  return response.data || null
}

/**
 * Remove primary function from a substance
 * Deletes the substance-function association via DELETE
 *
 * @param substanceId - UUID of the substance
 */
export async function removePrimaryFunction(substanceId: string): Promise<void> {
  await apiClient.delete(`/v1/substances/${substanceId}/function`)
}

/**
 * Update substance's primary function
 * Replaces the current function with a new one via PUT
 *
 * This is a convenience wrapper around assignPrimaryFunction
 *
 * @param substanceId - UUID of the substance
 * @param functionId - UUID of the new function
 * @returns The updated substance function assignment
 */
export async function updatePrimaryFunction(
  substanceId: string,
  functionId: string
): Promise<SubstanceFunctionAssignment> {
  return assignPrimaryFunction(substanceId, functionId)
}
