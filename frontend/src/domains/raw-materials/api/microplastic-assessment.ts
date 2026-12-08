import apiClient from "@/shared/lib/api-client"

// SPM Status Reference Data
export interface SpmStatusResponse {
  id: string
  statusValue: string
  statusJustification: string | null
  assessmentMethod: string | null
  results: string | null
  active?: boolean
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// Raw Material SPM Status (linking entity)
export interface RawMaterialSpmStatusResponse {
  id: string
  rawMaterialId: string
  spmStatusId: string
  spmStatusResponse: SpmStatusResponse
  statusJustification: string | null
  assessmentMethod: string | null
  results: string | null
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// Request DTOs
export interface CreateRawMaterialSpmStatusRequest {
  spmStatusId: string
  statusJustification?: string | null
  assessmentMethod?: string | null
  results?: string | null
}

export interface UpdateRawMaterialSpmStatusRequest {
  statusJustification?: string | null
  assessmentMethod?: string | null
  results?: string | null
}

/**
 * Get SPM status assessment for a raw material
 */
export async function getMicroplasticAssessment(
  rawMaterialId: string
): Promise<RawMaterialSpmStatusResponse> {
  const response = await apiClient.get<RawMaterialSpmStatusResponse>(
    `/v1/raw-materials/${rawMaterialId}/spm-status`,
    {
      suppressToast: true, // Don't show toast for 404 - hook handles gracefully
    }
  )
  return response.data
}

/**
 * Create SPM status assessment for a raw material
 */
export async function createMicroplasticAssessment(
  rawMaterialId: string,
  data: CreateRawMaterialSpmStatusRequest
): Promise<RawMaterialSpmStatusResponse> {
  const response = await apiClient.post<RawMaterialSpmStatusResponse>(
    `/v1/raw-materials/${rawMaterialId}/spm-status`,
    data
  )
  return response.data
}

/**
 * Update SPM status assessment for a raw material
 */
export async function updateMicroplasticAssessment(
  rawMaterialId: string,
  data: UpdateRawMaterialSpmStatusRequest
): Promise<RawMaterialSpmStatusResponse> {
  const response = await apiClient.put<RawMaterialSpmStatusResponse>(
    `/v1/raw-materials/${rawMaterialId}/spm-status`,
    data
  )
  return response.data
}

/**
 * Delete SPM status assessment for a raw material
 */
export async function deleteMicroplasticAssessment(rawMaterialId: string): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/spm-status`)
}

/**
 * Check if SPM status assessment exists for a raw material
 */
export async function microplasticAssessmentExists(rawMaterialId: string): Promise<boolean> {
  try {
    await getMicroplasticAssessment(rawMaterialId)
    return true
  } catch (error) {
    return false
  }
}

// Paginated response type
interface PageResponse<T> {
  content: T[]
  totalPages: number
  totalElements: number
  size: number
  number: number
}

// SPM Status Reference Data API
/**
 * Get all available SPM status values
 */
export async function getAllSpmStatuses(): Promise<SpmStatusResponse[]> {
  const response = await apiClient.get<PageResponse<SpmStatusResponse>>(
    "/v1/reference-data/raw-materials/spm-statuses?size=100&sort=statusValue,asc"
  )
  return response.data.content
}

/**
 * Get SPM status by ID
 */
export async function getSpmStatus(id: string): Promise<SpmStatusResponse> {
  const response = await apiClient.get<SpmStatusResponse>(
    `/v1/reference-data/raw-materials/spm-statuses/${id}`
  )
  return response.data
}
