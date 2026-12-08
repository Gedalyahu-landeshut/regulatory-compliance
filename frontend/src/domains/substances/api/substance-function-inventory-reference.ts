/**
 * Substance Function Inventory Reference Data API
 *
 * Handles API calls for regulatory inventory reference data management
 * (EU CosIng, US FDA, Japan METI, etc.)
 *
 * Backend Endpoints:
 * - GET /v1/reference-data/substance/function-inventory - List all inventories
 * - POST /v1/reference-data/substance/function-inventory - Create new inventory (admin)
 * - PUT /v1/reference-data/substance/function-inventory/{id} - Update inventory (admin)
 * - DELETE /v1/reference-data/substance/function-inventory/{id} - Delete inventory (admin)
 */

import apiClient from "@/shared/lib/api-client"
import type { SubstanceFunctionInventory, PaginatedResponse } from "@/shared/types"

/**
 * Get list of all available regulatory inventories (reference data)
 * Fetches from /v1/reference-data/substance/function-inventory with pagination
 *
 * Examples:
 * - EU Cosmetic Ingredient Database (CosIng)
 * - US FDA Cosmetic Ingredient Dictionary
 * - Japan METI Fragrance & Cosmetics Inventory
 * - Canada Cosmetic Ingredient Hotlist
 * - etc.
 *
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 100 for all items)
 * @returns List of available regulatory inventories
 */
export async function getAvailableInventories(
  page: number = 0,
  size: number = 100
): Promise<SubstanceFunctionInventory[]> {
  const response = await apiClient.get<PaginatedResponse<SubstanceFunctionInventory>>(
    "/v1/reference-data/substance/function-inventory",
    {
      params: { page, size, sort: "name,asc" },
    }
  )

  return response.data.content
}

/**
 * Create a new regulatory inventory (admin only)
 *
 * @param data - Inventory data with name
 * @returns Created inventory
 */
export async function createSubstanceFunctionInventory(data: {
  name: string
}): Promise<SubstanceFunctionInventory> {
  const response = await apiClient.post<SubstanceFunctionInventory>(
    "/v1/reference-data/substance/function-inventory",
    data
  )

  return response.data
}

/**
 * Update a regulatory inventory (admin only)
 *
 * @param id - Inventory ID
 * @param data - Updated inventory data
 * @returns Updated inventory
 */
export async function updateSubstanceFunctionInventory(
  id: string,
  data: { name: string }
): Promise<SubstanceFunctionInventory> {
  const response = await apiClient.put<SubstanceFunctionInventory>(
    `/v1/reference-data/substance/function-inventory/${id}`,
    data
  )

  return response.data
}

/**
 * Delete a regulatory inventory (admin only)
 *
 * @param id - Inventory ID
 */
export async function deleteSubstanceFunctionInventory(id: string): Promise<void> {
  await apiClient.delete(`/v1/reference-data/substance/function-inventory/${id}`)
}
