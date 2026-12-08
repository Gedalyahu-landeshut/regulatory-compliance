/**
 * Raw Material Warnings API
 *
 * API functions for managing warnings associated with raw materials.
 * Warnings link alert labels to raw materials with pictogram status.
 *
 * Base URL: /v1/raw-materials/{rawMaterialId}/warnings
 */

import apiClient from "@/shared/lib/api-client"
import type { SpringPageResponse } from "@/shared/types"
import type { AlertLabelResponse } from "./alert-labels"

// ============================================================================
// Types & Interfaces
// ============================================================================

/**
 * Pictogram enum values
 */
export type Pictogram = "GREEN" | "RED" | "QUESTION" | "NA"

/**
 * Response DTO for a raw material warning
 */
export interface RawMaterialWarningResponse {
  id: string
  rawMaterialId: string
  alertLabel: AlertLabelResponse
  pictogram: Pictogram
  notes?: string
  createdDate: string
  modifiedDate?: string
  createdBy: string
  modifiedBy?: string
}

/**
 * Request DTO for creating a warning
 */
export interface CreateWarningRequest {
  alertLabelId: string
  pictogram: Pictogram
  notes?: string
}

/**
 * Request DTO for updating a warning
 */
export interface UpdateWarningRequest {
  pictogram?: Pictogram
  notes?: string
}

// ============================================================================
// API Functions
// ============================================================================

/**
 * Get all warnings for a raw material (paginated)
 * GET /v1/raw-materials/{rawMaterialId}/warnings
 *
 * @param rawMaterialId - The raw material ID
 * @param page - Page number (0-indexed)
 * @param size - Page size
 * @returns Paginated list of warnings
 */
export async function getWarnings(
  rawMaterialId: string,
  page: number = 0,
  size: number = 20
): Promise<SpringPageResponse<RawMaterialWarningResponse>> {
  const response = await apiClient.get<SpringPageResponse<RawMaterialWarningResponse>>(
    `/v1/raw-materials/${rawMaterialId}/warnings`,
    {
      params: { page, size },
      suppressToast: true,
    }
  )
  return response.data
}

/**
 * Get a single warning by ID
 * GET /v1/raw-materials/{rawMaterialId}/warnings/{warningId}
 *
 * @param rawMaterialId - The raw material ID
 * @param warningId - The warning ID
 * @returns The warning
 */
export async function getWarning(
  rawMaterialId: string,
  warningId: string
): Promise<RawMaterialWarningResponse> {
  const response = await apiClient.get<RawMaterialWarningResponse>(
    `/v1/raw-materials/${rawMaterialId}/warnings/${warningId}`
  )
  return response.data
}

/**
 * Create a new warning for a raw material
 * POST /v1/raw-materials/{rawMaterialId}/warnings
 *
 * @param rawMaterialId - The raw material ID
 * @param data - The create request
 * @returns The created warning
 */
export async function createWarning(
  rawMaterialId: string,
  data: CreateWarningRequest
): Promise<RawMaterialWarningResponse> {
  const response = await apiClient.post<RawMaterialWarningResponse>(
    `/v1/raw-materials/${rawMaterialId}/warnings`,
    data
  )
  return response.data
}

/**
 * Update a warning
 * PUT /v1/raw-materials/{rawMaterialId}/warnings/{warningId}
 *
 * @param rawMaterialId - The raw material ID
 * @param warningId - The warning ID
 * @param data - The update request
 * @returns The updated warning
 */
export async function updateWarning(
  rawMaterialId: string,
  warningId: string,
  data: UpdateWarningRequest
): Promise<RawMaterialWarningResponse> {
  const response = await apiClient.put<RawMaterialWarningResponse>(
    `/v1/raw-materials/${rawMaterialId}/warnings/${warningId}`,
    data
  )
  return response.data
}

/**
 * Delete a warning
 * DELETE /v1/raw-materials/{rawMaterialId}/warnings/{warningId}
 *
 * @param rawMaterialId - The raw material ID
 * @param warningId - The warning ID
 */
export async function deleteWarning(
  rawMaterialId: string,
  warningId: string
): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/warnings/${warningId}`)
}
