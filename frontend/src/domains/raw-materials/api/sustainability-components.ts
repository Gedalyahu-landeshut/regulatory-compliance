import apiClient from "@/shared/lib/api-client"
import type { RawMaterialSustainabilityComponent } from "@/shared/types"

// ============================================================================
// Raw Material Sustainability Components API
// ============================================================================

export interface CreateRawMaterialSustainabilityComponentRequest {
  component: string
  certification?: string
  certificationNumber?: string
  geographicOriginCode?: string // Country code
  displayOrder: number
}

export interface UpdateRawMaterialSustainabilityComponentRequest {
  component?: string
  certification?: string
  certificationNumber?: string
  geographicOriginCode?: string
  displayOrder?: number
}

/**
 * Get all sustainability components for a raw material
 */
export async function getRawMaterialSustainabilityComponents(
  rawMaterialId: string
): Promise<RawMaterialSustainabilityComponent[]> {
  const response = await apiClient.get<RawMaterialSustainabilityComponent[]>(
    `/v1/raw-materials/${rawMaterialId}/sustainability-components`
  )
  return response.data
}

/**
 * Get sustainability component by ID
 */
export async function getRawMaterialSustainabilityComponentById(
  rawMaterialId: string,
  componentId: string
): Promise<RawMaterialSustainabilityComponent | null> {
  try {
    const response = await apiClient.get<RawMaterialSustainabilityComponent>(
      `/v1/raw-materials/${rawMaterialId}/sustainability-components/${componentId}`
    )
    return response.data
  } catch (error: any) {
    if (error?.response?.status === 404) return null
    throw error
  }
}

/**
 * Create a new sustainability component entry for a raw material
 */
export async function createRawMaterialSustainabilityComponent(
  rawMaterialId: string,
  data: CreateRawMaterialSustainabilityComponentRequest
): Promise<RawMaterialSustainabilityComponent> {
  const response = await apiClient.post<RawMaterialSustainabilityComponent>(
    `/v1/raw-materials/${rawMaterialId}/sustainability-components`,
    data
  )
  return response.data
}

/**
 * Update sustainability component entry
 */
export async function updateRawMaterialSustainabilityComponent(
  rawMaterialId: string,
  componentId: string,
  data: UpdateRawMaterialSustainabilityComponentRequest
): Promise<RawMaterialSustainabilityComponent> {
  const response = await apiClient.put<RawMaterialSustainabilityComponent>(
    `/v1/raw-materials/${rawMaterialId}/sustainability-components/${componentId}`,
    data
  )
  return response.data
}

/**
 * Delete sustainability component entry
 */
export async function deleteRawMaterialSustainabilityComponent(
  rawMaterialId: string,
  componentId: string
): Promise<void> {
  await apiClient.delete(
    `/v1/raw-materials/${rawMaterialId}/sustainability-components/${componentId}`
  )
}
