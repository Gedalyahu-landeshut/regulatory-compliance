import apiClient from "@/shared/lib/api-client"
import type { RawMaterialNaturalIndex } from "@/shared/types"

// ============================================================================
// Raw Material Natural Index API (1:1 relationship)
// ============================================================================

export interface CreateRawMaterialNaturalIndexRequest {
  isoNaturalContent?: number
  isoNaturalOriginContent?: number
  isoOrganicContent?: number
  isoOrganicOriginContent?: number
  cosmosSyntheticGraft?: number
  cosmosSynthetic?: number
  cosmosPpai?: number
  cosmosCpai?: number
  cosmosOrganicPpai?: number
  cosmosOrganicCpai?: number
}

export type UpdateRawMaterialNaturalIndexRequest = CreateRawMaterialNaturalIndexRequest

/**
 * Get natural index for a raw material
 */
export async function getRawMaterialNaturalIndex(
  rawMaterialId: string
): Promise<RawMaterialNaturalIndex | null> {
  try {
    const response = await apiClient.get<RawMaterialNaturalIndex>(
      `/v1/raw-materials/${rawMaterialId}/natural-index`,
      {
        suppressToast: true, // Don't show toast for 404 - hook handles gracefully
      }
    )
    return response.data
  } catch (error: any) {
    if (error?.response?.status === 404) return null
    throw error
  }
}

/**
 * Create or update natural index (upsert pattern for 1:1 relationship)
 */
export async function createOrUpdateRawMaterialNaturalIndex(
  rawMaterialId: string,
  data: CreateRawMaterialNaturalIndexRequest
): Promise<RawMaterialNaturalIndex> {
  // Try POST first (create), if exists use PUT (update)
  try {
    const response = await apiClient.post<RawMaterialNaturalIndex>(
      `/v1/raw-materials/${rawMaterialId}/natural-index`,
      data,
      { suppressToast: true } // Suppress toast since 409 is expected and handled below
    )
    return response.data
  } catch (error: any) {
    if (error?.status === 409) {
      // Already exists, use PUT to update (suppress toast here too)
      const response = await apiClient.put<RawMaterialNaturalIndex>(
        `/v1/raw-materials/${rawMaterialId}/natural-index`,
        data,
        { suppressToast: true }
      )
      return response.data
    }
    throw error
  }
}

/**
 * Update natural index
 */
export async function updateRawMaterialNaturalIndex(
  rawMaterialId: string,
  data: UpdateRawMaterialNaturalIndexRequest
): Promise<RawMaterialNaturalIndex> {
  const response = await apiClient.put<RawMaterialNaturalIndex>(
    `/v1/raw-materials/${rawMaterialId}/natural-index`,
    data
  )
  return response.data
}

