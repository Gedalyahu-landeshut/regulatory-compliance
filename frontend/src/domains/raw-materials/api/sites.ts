import apiClient from "@/shared/lib/api-client"
import type { SpringPageResponse } from "@/shared/types"

// ============================================================================
// Types & Interfaces
// ============================================================================

/**
 * Site reference data entity
 * Represents a manufacturing/production site (e.g., Genericorg Italy, COSMEVA, etc.)
 */
export interface Site {
  id: string
  code: string // e.g., "PAR", "COSMEVA", "FCA"
  name: string // e.g., "Genericorg Italy", "COSMEVA"
  active?: boolean
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Raw material site association with site-specific code, price, and unit
 * Junction entity linking raw materials to sites with their site-specific codes and pricing
 *
 * Mirrors `RawmaterialSiteResponse`: every foreign key arrives with its display value already
 * resolved server-side (`siteCode`/`siteName`, `unitCode`/`unitName`, `currencyName`,
 * `supplierCompanyName`), so a row renders without a second lookup. `unitId`, `unitCode` and
 * `unitName` are null together — the same shape `BatchResponse` uses.
 */
export interface RawMaterialSite {
  id: string
  rawmaterialId: string
  siteId: string
  rawmaterialCode: string | null // Site-specific raw material code
  pricePerUnit: number | null // Price per unit
  unitId: string | null // Reference to Unit entity
  unitName: string | null // Unit display name (e.g., "Kilogram", "Liter")
  unitCode: string | null // Unit code (e.g., "kg", "l")
  supplierCompanyId: string | null // Supplier company ID
  supplierCompanyName: string | null // Supplier company name
  currencyCode: string | null // ISO 4217 currency code
  currencyName: string | null // Currency display name
  siteCode: string // From Site reference
  siteName: string // From Site reference
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Request DTO for creating a raw material site association
 */
export interface CreateRawMaterialSiteRequest {
  rawmaterialId: string
  siteId: string
  rawmaterialCode?: string
  pricePerUnit?: number | null
  unitId?: string | null
  supplierCompanyId?: string | null
  currencyCode?: string | null
}

/**
 * Request DTO for updating a raw material site association
 */
export interface UpdateRawMaterialSiteRequest {
  siteId?: string
  rawmaterialCode?: string | null
  pricePerUnit?: number | null
  unitId?: string | null
  supplierCompanyId?: string | null
  currencyCode?: string | null
}

// ============================================================================
// Sites Reference Data API Functions
// ============================================================================

/**
 * Fetches all sites reference data (paginated)
 * @param page - Page number (0-indexed)
 * @param size - Page size (default 100 to get all sites)
 * @param sort - Sort field and direction (default: "name,asc")
 * @returns Array of sites
 */
export async function getSites(
  page = 0,
  size = 100,
  sort = "name,asc"
): Promise<Site[]> {
  const response = await apiClient.get<SpringPageResponse<Site>>(
    "/v1/reference-data/shared/sites",
    {
      params: { page, size, sort },
    }
  )
  return response.data.content
}

/**
 * Fetches a single site by ID
 * @param siteId - The site ID
 * @returns The site data
 */
export async function getSiteById(siteId: string): Promise<Site> {
  const response = await apiClient.get<Site>(
    `/v1/reference-data/shared/sites/${siteId}`
  )
  return response.data
}

// ============================================================================
// Raw Material Sites API Functions
// ============================================================================

/**
 * Fetches all site associations for a raw material
 * @param rawMaterialId - The raw material ID
 * @returns Array of raw material site associations
 *
 * Note: Suppresses toast for 404 errors - the hook handles empty state gracefully
 */
export async function getRawMaterialSites(
  rawMaterialId: string
): Promise<RawMaterialSite[]> {
  const response = await apiClient.get<RawMaterialSite[]>(
    `/v1/raw-materials/${rawMaterialId}/sites`,
    {
      suppressToast: true, // Don't show toast for 404 - hook handles gracefully
    }
  )
  return response.data
}

/**
 * Fetches a specific site association for a raw material
 * @param rawMaterialId - The raw material ID
 * @param siteId - The site ID
 * @returns The raw material site association
 */
export async function getRawMaterialSite(
  rawMaterialId: string,
  siteId: string
): Promise<RawMaterialSite> {
  const response = await apiClient.get<RawMaterialSite>(
    `/v1/raw-materials/${rawMaterialId}/sites/${siteId}`,
    {
      suppressToast: true,
    }
  )
  return response.data
}

/**
 * Creates a new site association for a raw material
 * @param rawMaterialId - The raw material ID
 * @param data - The site association data
 * @returns The created raw material site association
 */
export async function createRawMaterialSite(
  rawMaterialId: string,
  data: Omit<CreateRawMaterialSiteRequest, "rawmaterialId">
): Promise<RawMaterialSite> {
  const response = await apiClient.post<RawMaterialSite>(
    `/v1/raw-materials/${rawMaterialId}/sites`,
    {
      rawmaterialId: rawMaterialId,
      siteId: data.siteId,
      rawmaterialCode: data.rawmaterialCode || null,
      pricePerUnit: data.pricePerUnit ?? null,
      unitId: data.unitId || null,
      supplierCompanyId: data.supplierCompanyId || null,
      currencyCode: data.currencyCode || null,
    }
  )
  return response.data
}

/**
 * Updates an existing site association for a raw material
 * @param rawMaterialId - The raw material ID
 * @param siteId - The site ID
 * @param data - The updated site association data
 * @returns The updated raw material site association
 */
export async function updateRawMaterialSite(
  rawMaterialId: string,
  siteId: string,
  data: UpdateRawMaterialSiteRequest
): Promise<RawMaterialSite> {
  const response = await apiClient.put<RawMaterialSite>(
    `/v1/raw-materials/${rawMaterialId}/sites/${siteId}`,
    data
  )
  return response.data
}

/**
 * Deletes a site association for a raw material
 * @param rawMaterialId - The raw material ID
 * @param associationId - The association ID (RawMaterialSite.id), NOT the siteId
 */
export async function deleteRawMaterialSite(
  rawMaterialId: string,
  associationId: string
): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/sites/${associationId}`)
}

/**
 * Checks if a site association exists for a raw material
 * @param rawMaterialId - The raw material ID
 * @param siteId - The site ID
 * @returns true if association exists, false otherwise
 */
export async function rawMaterialSiteExists(
  rawMaterialId: string,
  siteId: string
): Promise<boolean> {
  try {
    await getRawMaterialSite(rawMaterialId, siteId)
    return true
  } catch (error: any) {
    const status = error?.status ?? error?.response?.status
    if (status === 404) {
      return false
    }
    throw error
  }
}

/**
 * Generate a code preview without persisting it. Reserves nothing and creates no site
 * association — the caller's own save is what records the code. Used both when creating a
 * raw material and when editing a Sites & Suppliers row (MP-708).
 * @returns The suggested code
 */
export async function generateCodePreview(): Promise<string> {
  const response = await apiClient.post<{ code: string }>(
    `/v1/raw-materials/generate-code-preview`,
    {}
  )
  return response.data.code
}
