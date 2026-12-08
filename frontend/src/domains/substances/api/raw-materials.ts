/**
 * Raw Materials API Functions
 *
 * Handles API calls for raw materials containing the substance
 * Uses axios apiClient to call backend API directly (via /v1 endpoints)
 *
 * Backend Endpoints:
 * - GET /v1/substances/{substanceId}/raw-materials - Get raw materials containing substance
 */

import apiClient from "@/shared/lib/api-client"

export interface RawMaterialItem {
  id: string
  commercialName: string
  code: string
  siteCode: string
}

export interface RawMaterialsResponse {
  data: RawMaterialItem[]
  count: number
}

/**
 * Get raw materials that contain this substance
 * Fetches from /v1/substances/{substanceId}/raw-materials
 *
 * @param substanceId - UUID of the substance
 * @returns List of raw materials containing this substance
 */
export async function getRawMaterials(substanceId: string): Promise<RawMaterialItem[]> {
  const response = await apiClient.get<RawMaterialItem[]>(
    `/v1/substances/${substanceId}/raw-materials`,
    {
      suppressToast: true,
    }
  )
  // Backend returns a List directly
  return Array.isArray(response.data) ? response.data : []
}
