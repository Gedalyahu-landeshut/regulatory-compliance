/**
 * Raw Material FTO (Freedom to Operate) API
 *
 * API functions for managing FTO information associated with raw materials.
 * Each raw material can have one FTO entry (singleton pattern).
 *
 * Base URL: /v1/raw-materials/{rawMaterialId}/fto
 */

import apiClient from "@/shared/lib/api-client"

// ============================================================================
// Types & Interfaces
// ============================================================================

/**
 * Response DTO for a raw material FTO
 */
export interface RawMaterialFtoResponse {
  id: string
  rawMaterialId: string
  ftoText: string
  createdDate: string
  modifiedDate?: string
  createdBy: string
  modifiedBy?: string
}

/**
 * Request DTO for creating an FTO
 */
export interface CreateFtoRequest {
  ftoText: string
}

/**
 * Request DTO for updating an FTO
 */
export interface UpdateFtoRequest {
  ftoText?: string
}

// ============================================================================
// API Functions
// ============================================================================

/**
 * Get the FTO for a raw material
 * GET /v1/raw-materials/{rawMaterialId}/fto
 *
 * @param rawMaterialId - The raw material ID
 * @returns The FTO or null if not found
 */
export async function getFto(
  rawMaterialId: string
): Promise<RawMaterialFtoResponse | null> {
  try {
    const response = await apiClient.get<RawMaterialFtoResponse>(
      `/v1/raw-materials/${rawMaterialId}/fto`,
      {
        suppressToast: true,
      }
    )
    return response.data
  } catch (error: unknown) {
    if ((error as { status?: number })?.status === 404) {
      return null
    }
    throw error
  }
}

/**
 * Create or update an FTO for a raw material (upsert)
 * POST /v1/raw-materials/{rawMaterialId}/fto
 *
 * @param rawMaterialId - The raw material ID
 * @param data - The create request
 * @returns The created/updated FTO
 */
export async function createFto(
  rawMaterialId: string,
  data: CreateFtoRequest
): Promise<RawMaterialFtoResponse> {
  const response = await apiClient.post<RawMaterialFtoResponse>(
    `/v1/raw-materials/${rawMaterialId}/fto`,
    data
  )
  return response.data
}

/**
 * Update the FTO for a raw material
 * PUT /v1/raw-materials/{rawMaterialId}/fto
 *
 * @param rawMaterialId - The raw material ID
 * @param data - The update request
 * @returns The updated FTO
 */
export async function updateFto(
  rawMaterialId: string,
  data: UpdateFtoRequest
): Promise<RawMaterialFtoResponse> {
  const response = await apiClient.put<RawMaterialFtoResponse>(
    `/v1/raw-materials/${rawMaterialId}/fto`,
    data
  )
  return response.data
}

/**
 * Delete the FTO for a raw material
 * DELETE /v1/raw-materials/{rawMaterialId}/fto
 *
 * @param rawMaterialId - The raw material ID
 */
export async function deleteFto(rawMaterialId: string): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/fto`)
}
