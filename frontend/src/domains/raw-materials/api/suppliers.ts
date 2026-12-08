import apiClient from "@/shared/lib/api-client"
import type { SpringPageResponse } from "@/shared/types"

// ============================================================================
// Types & Interfaces
// ============================================================================

/**
 * Company/Supplier Reference Data
 * Represents a supplier or manufacturing company
 */
export interface Company {
  id: string
  name: string
  type: "supplier" | "manufacturer" | "both"
  logo?: string
  contact?: string
  email?: string
  country?: string
  createdDate?: string
  modifiedDate?: string
  createdBy?: string
  modifiedBy?: string
}

/**
 * Auto-generated raw material code response
 * Generated based on site code pattern and incremented counter
 */
export interface GeneratedRawMaterialCodeResponse {
  generatedCode: string // e.g., "SAMP-8156"
  siteId: string
  siteName: string
}

// ============================================================================
// Suppliers/Companies API Functions
// ============================================================================

/**
 * Fetches all suppliers from the reference data
 * Filters to only companies with "supplier" or "both" type
 *
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 100 to get most suppliers)
 * @param sort - Sort parameter (default: "name,asc")
 * @returns Array of companies with supplier type
 */
export async function getSuppliers(
  page = 0,
  size = 100,
  sort = "name,asc"
): Promise<Company[]> {
  const response = await apiClient.get<SpringPageResponse<Company>>(
    "/v1/reference-data/raw-materials/suppliers",
    {
      params: { page, size, sort },
    }
  )
  return response.data.content
}

/**
 * Fetches a single supplier/company by ID
 * @param supplierId - The supplier/company ID
 * @returns The supplier data
 */
export async function getSupplierById(supplierId: string): Promise<Company> {
  const response = await apiClient.get<Company>(
    `/v1/reference-data/raw-materials/suppliers/${supplierId}`
  )
  return response.data
}

// ============================================================================
// Raw Material Code Generation API Functions
// ============================================================================

/**
 * Auto-generates a raw material code for a given site
 * Generates code based on site pattern (e.g., SAMP-{incrementing number})
 *
 * @param siteId - The site ID for which to generate the code
 * @returns Generated code with site information
 */
export async function generateRawMaterialCode(
  siteId: string
): Promise<GeneratedRawMaterialCodeResponse> {
  const response = await apiClient.post<GeneratedRawMaterialCodeResponse>(
    `/v1/reference-data/raw-materials/generate-code/${siteId}`
  )
  return response.data
}

// ============================================================================
// Raw Material Supplier Association API Functions
// ============================================================================

/**
 * Links a supplier to a raw material
 * POST /v1/raw-materials/{rawMaterialId}/supplier
 *
 * Note: The endpoint is singular (/supplier) not plural (/suppliers)
 * This enforces a one-to-one relationship between raw material and supplier
 *
 * @param rawMaterialId - The ID of the raw material
 * @param supplierId - The ID of the supplier to link
 * @returns The created supplier association response
 */
export interface RawMaterialSupplierResponse {
  id: string
  rawmaterialId: string
  supplierId: string
  supplierCode: string
  supplierName: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export async function linkRawMaterialSupplier(
  rawMaterialId: string,
  supplierId: string
): Promise<RawMaterialSupplierResponse> {
  const response = await apiClient.post<RawMaterialSupplierResponse>(
    `/v1/raw-materials/${rawMaterialId}/supplier`,
    { rawmaterialId: rawMaterialId, supplierId }
  )
  return response.data
}
