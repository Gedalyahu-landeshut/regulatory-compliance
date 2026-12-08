/**
 * Substance Function Inventory Assignments API
 *
 * Handles API calls for many-to-many regulatory inventory assignments
 * A substance can be registered in MULTIPLE regulatory inventories
 * (EU CosIng, US FDA, Japan METI, Canada, etc.)
 *
 * Backend Endpoints:
 * - PUT /v1/substances/{substanceId}/function-inventory - Update all assignments (replace pattern)
 * - GET /v1/substances/{substanceId}/function-inventory - Get all inventory assignments
 * - DELETE /v1/substances/{substanceId}/function-inventory/{inventoryId} - Remove assignment
 *
 * Note: This is a many-to-many relationship via SubstanceFunctionInventoryAssignment junction table
 */

import apiClient from "@/shared/lib/api-client"
import type { SubstanceFunctionInventoryAssignment } from "@/shared/types"

/**
 * Update all regulatory inventory assignments for a substance (replace pattern)
 * Uses PUT to atomically replace all assignments
 *
 * Backend handles the diff logic:
 * 1. Gets current assignments
 * 2. Removes assignments not in new list
 * 3. Adds new assignments
 * 4. Returns final state in single transaction
 *
 * @param substanceId - UUID of the substance
 * @param inventoryIds - Array of inventory IDs to assign (replaces all)
 * @returns Array of updated inventory assignments
 */
export async function updateAllFunctionInventories(
  substanceId: string,
  inventoryIds: string[]
): Promise<SubstanceFunctionInventoryAssignment[]> {
  const response = await apiClient.put<SubstanceFunctionInventoryAssignment[]>(
    `/v1/substances/${substanceId}/function-inventory`,
    { inventoryIds }
  )

  return response.data
}

/**
 * Get all regulatory inventory assignments for a substance
 * Fetches from /v1/substances/{substanceId}/function-inventory
 *
 * @param substanceId - UUID of the substance
 * @returns Array of inventory assignments (empty array if none assigned)
 */
export async function getFunctionInventoryAssignments(
  substanceId: string
): Promise<SubstanceFunctionInventoryAssignment[]> {
  const response = await apiClient.get<SubstanceFunctionInventoryAssignment[]>(
    `/v1/substances/${substanceId}/function-inventory`,
    {
      suppressToast: true,
    }
  )

  // Backend returns array directly
  return response.data || []
}

/**
 * Remove a regulatory inventory assignment from a substance
 * Deletes the substance-inventory association via DELETE
 *
 * @param substanceId - UUID of the substance
 * @param inventoryId - UUID of the inventory to remove
 */
export async function removeFunctionInventoryAssignment(
  substanceId: string,
  inventoryId: string
): Promise<void> {
  await apiClient.delete(
    `/v1/substances/${substanceId}/function-inventory/${inventoryId}`
  )
}
