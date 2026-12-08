import apiClient from "@/shared/lib/api-client"
import type { SpringPageResponse } from "@/shared/types"

// ============================================================================
// Types & Interfaces
// ============================================================================

/**
 * Alternative Supplier status enum
 */
export type AlternativeSupplierStatus = "ACTIVE" | "INACTIVE" | "PENDING"

/**
 * Alternative Supplier response DTO
 * Contains all fields of an alternative supplier including resolved relationships
 */
export interface AlternativeSupplierResponse {
  id: string
  rawMaterialId: string
  siteId: string
  siteName: string
  supplierId: string
  supplierName: string
  manufacturerId?: string
  manufacturerName?: string
  distributorId?: string
  distributorName?: string
  tradeName: string
  supplierCode?: string
  reachStatusId?: string
  reachStatusCode?: string
  packSize?: number
  moq?: number
  unitId?: string
  unitCode?: string
  averagePrice?: number
  priceUpdateDate?: string
  dossierUpdated?: string
  leadTimeDays?: number
  status: AlternativeSupplierStatus
  csarCode?: string
  chinaManufacturer?: boolean
  chinaRmName?: string
  createdDate: string
  createdBy: string
  modifiedDate: string
  modifiedBy: string
}

/**
 * Request DTO for creating a new alternative supplier
 */
export interface CreateAlternativeSupplierRequest {
  siteId: string
  supplierId: string
  manufacturerId?: string
  distributorId?: string
  tradeName: string
  supplierCode?: string
  reachStatusId?: string
  packSize?: number
  moq?: number
  unitId?: string
  averagePrice?: number
  priceUpdateDate?: string
  dossierUpdated?: string
  leadTimeDays?: number
  status?: AlternativeSupplierStatus
  csarCode?: string
  chinaManufacturer?: boolean
  chinaRmName?: string
}

/**
 * Request DTO for updating an alternative supplier
 * All fields optional for partial updates
 */
export interface UpdateAlternativeSupplierRequest {
  supplierId?: string
  manufacturerId?: string | null
  distributorId?: string | null
  tradeName?: string
  supplierCode?: string | null
  reachStatusId?: string | null
  packSize?: number | null
  moq?: number | null
  unitId?: string | null
  averagePrice?: number | null
  priceUpdateDate?: string | null
  dossierUpdated?: string | null
  leadTimeDays?: number | null
  status?: AlternativeSupplierStatus
  csarCode?: string | null
  chinaManufacturer?: boolean | null
  chinaRmName?: string | null
}

// ============================================================================
// API Functions
// ============================================================================

/**
 * Get all alternative suppliers for a raw material (paginated)
 * GET /v1/raw-materials/{rawMaterialId}/alternative-suppliers
 *
 * @param rawMaterialId - The raw material ID
 * @param page - Page number (0-indexed)
 * @param size - Page size
 * @returns Paginated list of alternative suppliers
 */
export async function getAlternativeSuppliers(
  rawMaterialId: string,
  page: number = 0,
  size: number = 20
): Promise<SpringPageResponse<AlternativeSupplierResponse>> {
  const response = await apiClient.get<SpringPageResponse<AlternativeSupplierResponse>>(
    `/v1/raw-materials/${rawMaterialId}/alternative-suppliers`,
    {
      params: { page, size, sort: "createdDate,desc" },
      suppressToast: true,
    }
  )
  return response.data
}

/**
 * Get a specific alternative supplier by ID
 * GET /v1/raw-materials/{rawMaterialId}/alternative-suppliers/{supplierId}
 *
 * @param rawMaterialId - The raw material ID
 * @param supplierId - The alternative supplier ID
 * @returns The alternative supplier
 */
export async function getAlternativeSupplier(
  rawMaterialId: string,
  supplierId: string
): Promise<AlternativeSupplierResponse> {
  const response = await apiClient.get<AlternativeSupplierResponse>(
    `/v1/raw-materials/${rawMaterialId}/alternative-suppliers/${supplierId}`
  )
  return response.data
}

/**
 * Create a new alternative supplier
 * POST /v1/raw-materials/{rawMaterialId}/alternative-suppliers
 *
 * @param rawMaterialId - The raw material ID
 * @param data - The create request
 * @returns The created alternative supplier
 */
export async function createAlternativeSupplier(
  rawMaterialId: string,
  data: CreateAlternativeSupplierRequest
): Promise<AlternativeSupplierResponse> {
  const response = await apiClient.post<AlternativeSupplierResponse>(
    `/v1/raw-materials/${rawMaterialId}/alternative-suppliers`,
    data
  )
  return response.data
}

/**
 * Update an alternative supplier
 * PUT /v1/raw-materials/{rawMaterialId}/alternative-suppliers/{supplierId}
 *
 * @param rawMaterialId - The raw material ID
 * @param supplierId - The alternative supplier ID
 * @param data - The update request
 * @returns The updated alternative supplier
 */
export async function updateAlternativeSupplier(
  rawMaterialId: string,
  supplierId: string,
  data: UpdateAlternativeSupplierRequest
): Promise<AlternativeSupplierResponse> {
  const response = await apiClient.put<AlternativeSupplierResponse>(
    `/v1/raw-materials/${rawMaterialId}/alternative-suppliers/${supplierId}`,
    data
  )
  return response.data
}

/**
 * Delete an alternative supplier
 * DELETE /v1/raw-materials/{rawMaterialId}/alternative-suppliers/{supplierId}
 *
 * @param rawMaterialId - The raw material ID
 * @param supplierId - The alternative supplier ID
 */
export async function deleteAlternativeSupplier(
  rawMaterialId: string,
  supplierId: string
): Promise<void> {
  await apiClient.delete(
    `/v1/raw-materials/${rawMaterialId}/alternative-suppliers/${supplierId}`
  )
}
