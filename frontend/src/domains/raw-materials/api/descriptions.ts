import apiClient from "@/shared/lib/api-client"
import type { SpringPageResponse, RawMaterialDescription } from "@/shared/types"

// ============================================================================
// Types & Interfaces
// ============================================================================

// Re-export from shared types for convenience
export type { RawMaterialDescription } from "@/shared/types"

/**
 * Request DTO for creating a raw material description
 * Matches CreateRawMaterialDescriptionRequest from backend
 */
export interface CreateDescriptionRequest {
  description?: string
  productTypeId?: string
  launchDate?: string // LocalDate format: YYYY-MM-DD
}

/**
 * Request DTO for updating a raw material description
 * Matches UpdateRawMaterialDescriptionRequest from backend
 * All fields are optional for partial updates
 */
export interface UpdateDescriptionRequest {
  description?: string | null
  productTypeId?: string | null
  launchDate?: string | null
}

// ============================================================================
// API Functions - Following INCI Pattern (Direct Backend Calls)
// ============================================================================

/**
 * Fetches the description for a specific raw material
 * @param rawMaterialId - The ID of the raw material
 * @returns The raw material description
 * @throws Error if the request fails or description not found
 *
 * Note: Suppresses toast for 404 errors - the hook handles missing descriptions gracefully
 */
export async function getDescription(
  rawMaterialId: string
): Promise<RawMaterialDescription> {
  const response = await apiClient.get<RawMaterialDescription>(
    `/v1/raw-materials/${rawMaterialId}/descriptions`,
    {
      suppressToast: true, // Don't show toast for 404 - hook handles gracefully
    }
  )
  return response.data
}

/**
 * Creates a new description for a raw material
 * @param rawMaterialId - The ID of the raw material
 * @param data - The description data to create
 * @returns The created description
 * @throws Error if the request fails or validation errors occur
 */
export async function createDescription(
  rawMaterialId: string,
  data: CreateDescriptionRequest
): Promise<RawMaterialDescription> {
  const response = await apiClient.post<RawMaterialDescription>(
    `/v1/raw-materials/${rawMaterialId}/descriptions`,
    data
  )
  return response.data
}

/**
 * Updates an existing description for a raw material
 * @param rawMaterialId - The ID of the raw material
 * @param data - The description data to update (partial updates supported)
 * @returns The updated description
 * @throws Error if the request fails, description not found, or validation errors occur
 */
export async function updateDescription(
  rawMaterialId: string,
  data: UpdateDescriptionRequest
): Promise<RawMaterialDescription> {
  const response = await apiClient.put<RawMaterialDescription>(
    `/v1/raw-materials/${rawMaterialId}/descriptions`,
    data
  )
  return response.data
}

/**
 * Deletes the description for a raw material
 * @param rawMaterialId - The ID of the raw material
 * @returns void
 * @throws Error if the request fails or description not found
 */
export async function deleteDescription(
  rawMaterialId: string
): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/descriptions`)
}

/**
 * Checks if a description exists for a raw material
 * @param rawMaterialId - The ID of the raw material
 * @returns true if description exists, false otherwise
 */
export async function descriptionExists(
  rawMaterialId: string
): Promise<boolean> {
  try {
    await getDescription(rawMaterialId)
    return true
  } catch (error: any) {
    // If we get a 404, the description doesn't exist
    if (error?.response?.status === 404) {
      return false
    }
    // Re-throw other errors
    throw error
  }
}