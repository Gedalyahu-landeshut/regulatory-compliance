/**
 * Impurity Composition API
 *
 * API functions for managing impurities associated with a composition version.
 * These are raw material-specific impurity entries linked to a composition.
 *
 * Base URL: /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities
 */

import apiClient from "@/shared/lib/api-client"
import type { SpringPageResponse } from "@/shared/types"

// ============================================================================
// Types & Interfaces
// ============================================================================

/**
 * Concentration unit enum
 */
export type ConcentrationUnit = "PPM" | "PPB" | "PERCENT"

/**
 * Response DTO for an impurity composition entry
 */
export interface ImpurityCompositionResponse {
  id: string
  impurityId: string
  impurityName: string
  casNumbers: string[]
  minConcentration?: string
  maxConcentration?: string
  concentrationUnit: ConcentrationUnit
  comment?: string
  restrictionTags: string[]
  createdBy: string
  createdDate: string
  modifiedBy: string
  modifiedDate: string
}

/**
 * Request DTO for creating an impurity composition entry
 */
export interface CreateImpurityCompositionRequest {
  impurityId: string
  minConcentration?: string
  maxConcentration?: string
  concentrationUnit: ConcentrationUnit
  comment?: string
}

/**
 * Request DTO for updating an impurity composition entry
 */
export interface UpdateImpurityCompositionRequest {
  minConcentration?: string | null
  maxConcentration?: string | null
  concentrationUnit?: ConcentrationUnit
  comment?: string | null
}

// ============================================================================
// API Functions
// ============================================================================

/**
 * Get all impurities for a composition version (paginated)
 * GET /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities
 *
 * @param rawMaterialId - The raw material ID
 * @param compositionId - The composition version ID
 * @param page - Page number (0-indexed)
 * @param size - Page size
 * @returns Paginated list of impurity composition entries
 */
export async function getImpurityCompositions(
  rawMaterialId: string,
  compositionId: string,
  page: number = 0,
  size: number = 20
): Promise<SpringPageResponse<ImpurityCompositionResponse>> {
  const response = await apiClient.get<SpringPageResponse<ImpurityCompositionResponse>>(
    `/v1/raw-materials/${rawMaterialId}/composition/versions/${compositionId}/impurities`,
    {
      params: { page, size, sort: "createdDate,desc" },
      suppressToast: true,
    }
  )
  return response.data
}

/**
 * Get a single impurity composition entry by ID
 * GET /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities/{id}
 *
 * @param rawMaterialId - The raw material ID
 * @param compositionId - The composition version ID
 * @param id - The impurity composition entry ID
 * @returns The impurity composition entry
 */
export async function getImpurityComposition(
  rawMaterialId: string,
  compositionId: string,
  id: string
): Promise<ImpurityCompositionResponse> {
  const response = await apiClient.get<ImpurityCompositionResponse>(
    `/v1/raw-materials/${rawMaterialId}/composition/versions/${compositionId}/impurities/${id}`
  )
  return response.data
}

/**
 * Create a new impurity composition entry
 * POST /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities
 *
 * @param rawMaterialId - The raw material ID
 * @param compositionId - The composition version ID
 * @param data - The create request
 * @returns The created impurity composition entry
 */
export async function createImpurityComposition(
  rawMaterialId: string,
  compositionId: string,
  data: CreateImpurityCompositionRequest
): Promise<ImpurityCompositionResponse> {
  const response = await apiClient.post<ImpurityCompositionResponse>(
    `/v1/raw-materials/${rawMaterialId}/composition/versions/${compositionId}/impurities`,
    data
  )
  return response.data
}

/**
 * Update an impurity composition entry
 * PUT /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities/{id}
 *
 * @param rawMaterialId - The raw material ID
 * @param compositionId - The composition version ID
 * @param id - The impurity composition entry ID
 * @param data - The update request
 * @returns The updated impurity composition entry
 */
export async function updateImpurityComposition(
  rawMaterialId: string,
  compositionId: string,
  id: string,
  data: UpdateImpurityCompositionRequest
): Promise<ImpurityCompositionResponse> {
  const response = await apiClient.put<ImpurityCompositionResponse>(
    `/v1/raw-materials/${rawMaterialId}/composition/versions/${compositionId}/impurities/${id}`,
    data
  )
  return response.data
}

/**
 * Delete an impurity composition entry
 * DELETE /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities/{id}
 *
 * @param rawMaterialId - The raw material ID
 * @param compositionId - The composition version ID
 * @param id - The impurity composition entry ID
 */
export async function deleteImpurityComposition(
  rawMaterialId: string,
  compositionId: string,
  id: string
): Promise<void> {
  await apiClient.delete(
    `/v1/raw-materials/${rawMaterialId}/composition/versions/${compositionId}/impurities/${id}`
  )
}
