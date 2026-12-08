/**
 * Substance Function Reference Data API
 *
 * Handles API calls for primary substance function reference data management
 * (Humectant, Emollient, Solvent, etc.)
 *
 * Backend Endpoints:
 * - GET /v1/reference-data/substance/function - List all functions
 * - POST /v1/reference-data/substance/function - Create new function (admin)
 * - PUT /v1/reference-data/substance/function/{id} - Update function (admin)
 * - DELETE /v1/reference-data/substance/function/{id} - Delete function (admin)
 */

import apiClient from "@/shared/lib/api-client"
import type { SubstanceFunction, PaginatedResponse } from "@/shared/types"

/**
 * Get list of all available substance functions (reference data)
 * Fetches from /v1/reference-data/substance/function with pagination
 *
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 100 for all items)
 * @returns List of available substance functions
 */
export async function getAvailableFunctions(
  page: number = 0,
  size: number = 100
): Promise<SubstanceFunction[]> {
  const response = await apiClient.get<PaginatedResponse<SubstanceFunction>>(
    "/v1/reference-data/substance/function",
    {
      params: { page, size, sort: "name,asc" },
    }
  )

  return response.data.content
}

/**
 * Create a new substance function (admin only)
 *
 * @param data - Function data with name and optional description
 * @returns Created function
 */
export async function createSubstanceFunction(data: {
  name: string
  description?: string
}): Promise<SubstanceFunction> {
  const response = await apiClient.post<SubstanceFunction>(
    "/v1/reference-data/substance/function",
    data
  )

  return response.data
}

/**
 * Update a substance function (admin only)
 *
 * @param id - Function ID
 * @param data - Updated function data
 * @returns Updated function
 */
export async function updateSubstanceFunction(
  id: string,
  data: { name: string; description?: string }
): Promise<SubstanceFunction> {
  const response = await apiClient.put<SubstanceFunction>(
    `/v1/reference-data/substance/function/${id}`,
    data
  )

  return response.data
}

/**
 * Delete a substance function (admin only)
 *
 * @param id - Function ID
 */
export async function deleteSubstanceFunction(id: string): Promise<void> {
  await apiClient.delete(`/v1/reference-data/substance/function/${id}`)
}
