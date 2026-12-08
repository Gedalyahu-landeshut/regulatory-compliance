import apiClient from "@/shared/lib/api-client"
import type { SpringPageResponse } from "@/shared/types"

// ============================================================================
// Architecture Note
// ============================================================================
// The backend provides GLOBAL impurities at /v1/impurities
// Impurities are reference/master data managed globally
// The ImpuritiesCard component displays this global list for selection
// (Future: If backend adds raw material-specific impurity tracking,
//  extend this with raw material-scoped endpoints)

// ============================================================================
// Types & Interfaces - Aligned with Backend DTOs
// ============================================================================

/**
 * Response DTO for an impurity from the global reference table
 * Matches ImpurityResponse from backend
 */
export interface ImpurityResponse {
  id: string
  name: string
  casNumbers: string[] // Can have multiple CAS numbers
  comment?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// ============================================================================
// Impurity Reference Data API (Global Impurities List)
// ============================================================================

/**
 * Gets all impurities with pagination
 * GET /v1/impurities
 *
 * Used to populate dropdowns/combobox in the Add Impurity dialog
 *
 * @param page - Page number (0-based), default 0
 * @param size - Page size, default 20
 * @returns Paginated response of impurities
 */
export async function getAllImpurities(
  page: number = 0,
  size: number = 100
): Promise<SpringPageResponse<ImpurityResponse>> {
  const response = await apiClient.get<SpringPageResponse<ImpurityResponse>>(
    `/v1/impurities`,
    {
      params: { page, size, sort: "name,asc" },
      suppressToast: true,
    }
  )
  return response.data
}

/**
 * Gets a single impurity by ID
 * GET /v1/impurities/{id}
 *
 * @param impurityId - The ID of the impurity
 * @returns The impurity response
 */
export async function getImpurityById(impurityId: string): Promise<ImpurityResponse> {
  const response = await apiClient.get<ImpurityResponse>(
    `/v1/impurities/${impurityId}`
  )
  return response.data
}

/**
 * Searches for impurities by text across name and CAS numbers
 * GET /v1/impurities/search
 *
 * Searches by name or CAS number (case-insensitive, partial match)
 *
 * @param searchText - Text to search (name or CAS number)
 * @param page - Page number (0-based), default 0
 * @param size - Page size, default 100
 * @returns Paginated search results
 */
export async function searchImpurities(
  searchText: string,
  page: number = 0,
  size: number = 100
): Promise<SpringPageResponse<ImpurityResponse>> {
  const response = await apiClient.get<SpringPageResponse<ImpurityResponse>>(
    `/v1/impurities/search`,
    {
      params: { text: searchText, page, size, sort: "name,asc" },
      suppressToast: true,
    }
  )
  return response.data
}

/**
 * Creates a new impurity
 * POST /v1/impurities
 *
 * Note: This is for admin operations creating new impurity reference data
 * Not typically used in the raw materials composition context
 *
 * @param data - Impurity creation request
 * @returns The created impurity
 */
export async function createImpurity(data: {
  name: string
  casNumbers?: string[]
  comment?: string
}): Promise<ImpurityResponse> {
  const response = await apiClient.post<ImpurityResponse>(
    `/v1/impurities`,
    data
  )
  return response.data
}

/**
 * Updates an existing impurity
 * PUT /v1/impurities/{id}
 *
 * Note: This is for admin operations updating impurity reference data
 * Not typically used in the raw materials composition context
 *
 * @param impurityId - The ID of the impurity to update
 * @param data - Partial update request
 * @returns The updated impurity
 */
export async function updateImpurity(
  impurityId: string,
  data: {
    name?: string
    casNumbers?: string[]
    comment?: string | null
  }
): Promise<ImpurityResponse> {
  const response = await apiClient.put<ImpurityResponse>(
    `/v1/impurities/${impurityId}`,
    data
  )
  return response.data
}

/**
 * Deletes an impurity
 * DELETE /v1/impurities/{id}
 *
 * Note: This is for admin operations deleting impurity reference data
 * Not typically used in the raw materials composition context
 *
 * @param impurityId - The ID of the impurity to delete
 * @returns void (204 No Content)
 */
export async function deleteImpurity(impurityId: string): Promise<void> {
  await apiClient.delete(`/v1/impurities/${impurityId}`)
}
