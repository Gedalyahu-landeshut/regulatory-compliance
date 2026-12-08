import apiClient from "@/shared/lib/api-client"

// ============================================================================
// Types for Spring Page Response
// ============================================================================

interface SpringPageResponse<T> {
  content: T[]
  pageable: {
    pageNumber: number
    pageSize: number
    sort: {
      sorted: boolean
      unsorted: boolean
      ascending: boolean
      descending: boolean
    }
  }
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
  number: number
  size: number
  numberOfElements: number
  empty: boolean
}

// ============================================================================
// Carbon Footprint Unit Response
// ============================================================================

export interface CarbonFootprintUnitResponse {
  id: string
  name: string
  active?: boolean
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// Response DTO
export interface ConditionsOfUseResponse {
  id: string
  rawMaterialId: string
  // Formulation & Compatibility
  incompatibility: string | null
  formulationGuidance: string | null
  // Storage
  storageConditions: string | null
  shelfLifeMonths: number | null
  // Physical Properties
  density: number | null
  solubility: string | null
  // Carbon Footprint
  carbonFootprint: number | null
  carbonFootprintUnitId: string | null
  carbonFootprintUnitName: string | null
  // Usage Percentages
  usagePercentageMin: number | null
  usagePercentageMax: number | null
  // Disposal
  disposalInformation: string | null
  // Change Tracking
  createdDate: string
  createdBy: string
  modifiedDate: string
  modifiedBy: string
}

// Request DTOs
export interface CreateConditionsOfUseRequest {
  incompatibility?: string | null
  formulationGuidance?: string | null
  storageConditions?: string | null
  shelfLifeMonths?: number | null
  density?: number | null
  solubility?: string | null
  carbonFootprint?: number | null
  carbonFootprintUnitId?: string | null
  usagePercentageMin?: number | null
  usagePercentageMax?: number | null
  disposalInformation?: string | null
}

export interface UpdateConditionsOfUseRequest {
  incompatibility?: string | null
  formulationGuidance?: string | null
  storageConditions?: string | null
  shelfLifeMonths?: number | null
  density?: number | null
  solubility?: string | null
  carbonFootprint?: number | null
  carbonFootprintUnitId?: string | null
  usagePercentageMin?: number | null
  usagePercentageMax?: number | null
  disposalInformation?: string | null
}

/**
 * Get conditions of use for a raw material
 */
export async function getConditionsOfUse(
  rawMaterialId: string
): Promise<ConditionsOfUseResponse> {
  const response = await apiClient.get<ConditionsOfUseResponse>(
    `/v1/raw-materials/${rawMaterialId}/usage-storage`,
    {
      suppressToast: true, // Don't show toast for 404 - hook handles gracefully
    }
  )
  return response.data
}

/**
 * Create conditions of use for a raw material
 */
export async function createConditionsOfUse(
  rawMaterialId: string,
  data: CreateConditionsOfUseRequest
): Promise<ConditionsOfUseResponse> {
  const response = await apiClient.post<ConditionsOfUseResponse>(
    `/v1/raw-materials/${rawMaterialId}/usage-storage`,
    data
  )
  return response.data
}

/**
 * Update conditions of use for a raw material
 */
export async function updateConditionsOfUse(
  rawMaterialId: string,
  data: UpdateConditionsOfUseRequest
): Promise<ConditionsOfUseResponse> {
  const response = await apiClient.put<ConditionsOfUseResponse>(
    `/v1/raw-materials/${rawMaterialId}/usage-storage`,
    data
  )
  return response.data
}

/**
 * Delete conditions of use for a raw material
 */
export async function deleteConditionsOfUse(rawMaterialId: string): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/usage-storage`)
}

/**
 * Check if conditions of use exists for a raw material
 */
export async function conditionsOfUseExists(rawMaterialId: string): Promise<boolean> {
  try {
    await getConditionsOfUse(rawMaterialId)
    return true
  } catch (error) {
    return false
  }
}

// ============================================================================
// Carbon Footprint Units API Functions
// ============================================================================

/**
 * Fetches all carbon footprint units from the backend
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 100 to get all units)
 * @param sort - Sort parameter (default: "name,asc")
 * @returns Array of carbon footprint units
 */
export async function getCarbonFootprintUnits(
  page?: number,
  size?: number,
  sort?: string
): Promise<CarbonFootprintUnitResponse[]> {
  const params: Record<string, string | number> = {}
  if (page !== undefined) params.page = page
  if (size !== undefined) params.size = size
  // Default to sorting by name for better UX in dropdowns
  params.sort = sort || "name,asc"

  const response = await apiClient.get<SpringPageResponse<CarbonFootprintUnitResponse>>(
    "/v1/reference-data/raw-materials/carbon-footprint-units",
    { params }
  )

  return response.data.content
}
