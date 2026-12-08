import apiClient from "@/shared/lib/api-client"
import type { SubstanceAlias, SubstanceAliasTypeWithValues } from "../types"
import type { SpringPageResponse } from "@/shared/types"

/**
 * Get all aliases for a substance, grouped by alias type
 * Returns all alias types with their assigned INCI values
 *
 * @param substanceId - The ID of the substance
 * @param page - Page number (default: 0)
 * @param size - Page size (default: 50 to get all types)
 * @returns Promise resolving to paginated list of alias types with values
 */
export async function getSubstanceAliases(
  substanceId: string,
  page: number = 0,
  size: number = 50
): Promise<SpringPageResponse<SubstanceAliasTypeWithValues>> {
  const response = await apiClient.get<SpringPageResponse<SubstanceAliasTypeWithValues>>(
    `/v1/substances/${substanceId}/aliases`,
    {
      params: { page, size },
    }
  )
  return response.data
}

/**
 * Create a new alias for a substance
 *
 * @param substanceId - The ID of the substance
 * @param data - Alias creation data (aliasTypeId + inciId)
 * @param suppressToast - Optional flag to suppress success toast
 * @returns Promise resolving to the created alias
 */
export async function createSubstanceAlias(
  substanceId: string,
  data: {
    aliasTypeId: string
    inciId: string
  },
  suppressToast?: boolean
): Promise<SubstanceAlias> {
  const response = await apiClient.post<SubstanceAlias>(
    `/v1/substances/${substanceId}/aliases`,
    {
      substanceId,
      aliasTypeId: data.aliasTypeId,
      inciId: data.inciId,
    },
    { suppressToast }
  )
  return response.data
}

/**
 * Delete an alias from a substance
 *
 * @param substanceId - The ID of the substance
 * @param aliasId - The ID of the alias to delete
 * @param suppressToast - Optional flag to suppress success toast
 * @returns Promise resolving when deletion completes
 */
export async function deleteSubstanceAlias(
  substanceId: string,
  aliasId: string,
  suppressToast?: boolean
): Promise<void> {
  await apiClient.delete(
    `/v1/substances/${substanceId}/aliases/${aliasId}`,
    { suppressToast }
  )
}

/**
 * Update all aliases for a substance (bulk declarative update)
 *
 * Replaces the complete set of alias assignments in a single transaction.
 * Each alias type can have at most one INCI assigned. Pass null to remove an assignment.
 *
 * @param substanceId - The ID of the substance
 * @param assignments - Array of alias type + INCI assignments
 * @param suppressToast - Optional flag to suppress success toast
 * @returns Promise resolving to paginated response with final state
 *
 * @example
 * ```typescript
 * await updateSubstanceAliases(substanceId, [
 *   { aliasTypeId: "id1", inciId: "inci-uuid" },  // Set INCI for type
 *   { aliasTypeId: "id2", inciId: null }          // Remove INCI for type
 * ])
 * ```
 */
export async function updateSubstanceAliases(
  substanceId: string,
  assignments: Array<{
    aliasTypeId: string
    inciId: string | null
  }>,
  suppressToast?: boolean
): Promise<SpringPageResponse<SubstanceAliasTypeWithValues>> {
  const response = await apiClient.put<SpringPageResponse<SubstanceAliasTypeWithValues>>(
    `/v1/substances/${substanceId}/aliases`,
    { assignments },
    { suppressToast }
  )
  return response.data
}
