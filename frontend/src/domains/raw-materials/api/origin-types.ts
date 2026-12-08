import apiClient from "@/shared/lib/api-client"
import type {
  MainOrigin,
  RawMaterialOrigin,
} from "@/shared/types"

// ============================================================================
// Main Origins Reference Data API
// ============================================================================

interface MainOriginsResponse {
  content: MainOrigin[]
  page: {
    size: number
    number: number
    totalElements: number
    totalPages: number
  }
}

/**
 * Get all main origins with optional pagination
 * Endpoint: GET /v1/reference-data/main-origins
 */
export async function getMainOrigins(page: number = 0, size: number = 100): Promise<MainOrigin[]> {
  const response = await apiClient.get<MainOriginsResponse>(
    "/v1/reference-data/main-origins",
    { params: { page, size } }
  )
  return response.data.content
}

/**
 * Get main origin by ID
 * Endpoint: GET /v1/reference-data/main-origins/{id}
 */
export async function getMainOriginById(id: string): Promise<MainOrigin | null> {
  try {
    const response = await apiClient.get<MainOrigin>(
      `/v1/reference-data/main-origins/${id}`
    )
    return response.data
  } catch (error: any) {
    if (error?.response?.status === 404) return null
    throw error
  }
}

/**
 * Create a new main origin
 * Endpoint: POST /v1/reference-data/main-origins
 */
export async function createMainOrigin(name: string): Promise<MainOrigin> {
  const response = await apiClient.post<MainOrigin>(
    "/v1/reference-data/main-origins",
    { name }
  )
  return response.data
}

/**
 * Update main origin
 * Endpoint: PUT /v1/reference-data/main-origins/{id}
 */
export async function updateMainOrigin(id: string, name: string): Promise<MainOrigin> {
  const response = await apiClient.put<MainOrigin>(
    `/v1/reference-data/main-origins/${id}`,
    { name }
  )
  return response.data
}

/**
 * Delete main origin
 * Endpoint: DELETE /v1/reference-data/main-origins/{id}
 */
export async function deleteMainOrigin(id: string): Promise<void> {
  await apiClient.delete(`/v1/reference-data/main-origins/${id}`)
}

// ============================================================================
// Raw Material Origin API (links raw material to main origins)
// Endpoint: /v1/raw-materials/{rawMaterialId}/origins
// ============================================================================

export interface CreateRawMaterialOriginRequest {
  mainOriginId: string
  percentage: number | null
  displayOrder: number
}

export interface UpdateRawMaterialOriginRequest {
  mainOriginId?: string
  percentage?: number | null
  displayOrder?: number
}

/**
 * Get all origins for a raw material
 * Endpoint: GET /v1/raw-materials/{rawMaterialId}/origins
 */
export async function getRawMaterialOrigins(
  rawMaterialId: string
): Promise<RawMaterialOrigin[]> {
  const response = await apiClient.get<RawMaterialOrigin[]>(
    `/v1/raw-materials/${rawMaterialId}/origins`
  )
  return response.data
}

/**
 * Get origin by ID
 * Endpoint: GET /v1/raw-materials/{rawMaterialId}/origins/{originId}
 */
export async function getRawMaterialOriginById(
  rawMaterialId: string,
  originId: string
): Promise<RawMaterialOrigin | null> {
  try {
    const response = await apiClient.get<RawMaterialOrigin>(
      `/v1/raw-materials/${rawMaterialId}/origins/${originId}`
    )
    return response.data
  } catch (error: any) {
    if (error?.response?.status === 404) return null
    throw error
  }
}

/**
 * Create a new origin entry for a raw material
 * Endpoint: POST /v1/raw-materials/{rawMaterialId}/origins
 */
export async function createRawMaterialOrigin(
  rawMaterialId: string,
  data: CreateRawMaterialOriginRequest
): Promise<RawMaterialOrigin> {
  const response = await apiClient.post<RawMaterialOrigin>(
    `/v1/raw-materials/${rawMaterialId}/origins`,
    data
  )
  return response.data
}

/**
 * Update origin entry
 * Endpoint: PUT /v1/raw-materials/{rawMaterialId}/origins/{originId}
 */
export async function updateRawMaterialOrigin(
  rawMaterialId: string,
  originId: string,
  data: UpdateRawMaterialOriginRequest
): Promise<RawMaterialOrigin> {
  const response = await apiClient.put<RawMaterialOrigin>(
    `/v1/raw-materials/${rawMaterialId}/origins/${originId}`,
    data
  )
  return response.data
}

/**
 * Delete origin entry
 * Endpoint: DELETE /v1/raw-materials/{rawMaterialId}/origins/{originId}
 */
export async function deleteRawMaterialOrigin(
  rawMaterialId: string,
  originId: string
): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/origins/${originId}`)
}
