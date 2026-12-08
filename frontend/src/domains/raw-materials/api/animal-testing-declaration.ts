import apiClient from "@/shared/lib/api-client"

// Response DTO
export interface RawMaterialTestingStatusResponse {
  id: string
  rawMaterialId: string
  noAnimalTestingAfterMarch2009: boolean
  comment: string | null
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// Request DTOs
export interface CreateRawMaterialTestingStatusRequest {
  noAnimalTestingAfterMarch2009: boolean
  comment?: string | null
}

export interface UpdateRawMaterialTestingStatusRequest {
  noAnimalTestingAfterMarch2009?: boolean
  comment?: string | null
}

/**
 * Get animal testing declaration for a raw material
 */
export async function getAnimalTestingDeclaration(
  rawMaterialId: string
): Promise<RawMaterialTestingStatusResponse> {
  const response = await apiClient.get<RawMaterialTestingStatusResponse>(
    `/v1/raw-materials/${rawMaterialId}/animal-testing-status`,
    {
      suppressToast: true, // Don't show toast for 404 - hook handles gracefully
    }
  )
  return response.data
}

/**
 * Create animal testing declaration for a raw material
 */
export async function createAnimalTestingDeclaration(
  rawMaterialId: string,
  data: CreateRawMaterialTestingStatusRequest
): Promise<RawMaterialTestingStatusResponse> {
  const response = await apiClient.post<RawMaterialTestingStatusResponse>(
    `/v1/raw-materials/${rawMaterialId}/animal-testing-status`,
    data
  )
  return response.data
}

/**
 * Update animal testing declaration for a raw material
 */
export async function updateAnimalTestingDeclaration(
  rawMaterialId: string,
  data: UpdateRawMaterialTestingStatusRequest
): Promise<RawMaterialTestingStatusResponse> {
  const response = await apiClient.put<RawMaterialTestingStatusResponse>(
    `/v1/raw-materials/${rawMaterialId}/animal-testing-status`,
    data
  )
  return response.data
}

/**
 * Delete animal testing declaration for a raw material
 */
export async function deleteAnimalTestingDeclaration(
  rawMaterialId: string
): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/animal-testing-status`)
}

/**
 * Check if animal testing declaration exists for a raw material
 */
export async function animalTestingDeclarationExists(
  rawMaterialId: string
): Promise<boolean> {
  try {
    await getAnimalTestingDeclaration(rawMaterialId)
    return true
  } catch (error) {
    return false
  }
}
