import apiClient from "@/shared/lib/api-client"
import type { SubstanceAliasType, SpringPageResponse } from "../types"

/**
 * Get all substance alias types (reference data)
 *
 * Fetches the list of available alias types (Trade Name, ECHA Name, etc.)
 * that can be used when creating substance aliases.
 *
 * @param options.suppressToast - pass true when the caller handles a failure
 *   itself (the formula composition grid degrades to its built-in name types)
 * @returns Promise resolving to array of alias types
 */
export async function getAliasTypes(
  options: { suppressToast?: boolean } = {}
): Promise<SubstanceAliasType[]> {
  const response = await apiClient.get<SpringPageResponse<SubstanceAliasType>>(
    "/v1/reference-data/substance/alias-type",
    {
      params: {
        page: 0,
        size: 100, // Fetch all types (there are only 15 predefined types)
      },
      suppressToast: options.suppressToast,
    }
  )
  return response.data.content
}

/**
 * Get a single alias type by ID
 *
 * @param id - The ID of the alias type
 * @returns Promise resolving to the alias type
 */
export async function getAliasTypeById(
  id: string
): Promise<SubstanceAliasType> {
  const response = await apiClient.get<SubstanceAliasType>(
    `/v1/reference-data/substance/alias-type/${id}`
  )
  return response.data
}
