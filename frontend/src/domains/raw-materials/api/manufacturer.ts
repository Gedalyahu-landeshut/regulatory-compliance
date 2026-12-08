/**
 * Raw Material Manufacturer API
 *
 * Manages the manufacturer assignment for a raw material.
 * Manufacturer is a global property (not site-scoped).
 *
 * Endpoints:
 *   GET    /v1/raw-materials/{id}/manufacturer
 *   POST   /v1/raw-materials/{id}/manufacturer
 *   PUT    /v1/raw-materials/{id}/manufacturer
 *   DELETE /v1/raw-materials/{id}/manufacturer
 */

import apiClient from "@/shared/lib/api-client"
import { getCompaniesEntries, getSitesByCompanyId } from "@/domains/companies/api/companies"
import type { CompaniesResponse, SiteResponse } from "@/domains/companies/types"

// ============================================================================
// Types
// ============================================================================

export interface ManufacturerAssignment {
  id: string
  rawMaterialId: string
  manufacturerId: string | null
  manufacturerName: string | null
  manufacturerSiteId: string | null
  manufacturerSiteName: string | null
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface SaveManufacturerRequest {
  manufacturerId: string | null
  manufacturerSiteId: string | null
}

// ============================================================================
// Backend response type (maps to RawmaterialManufacturerResponse)
// ============================================================================

interface BackendManufacturerResponse {
  id: string
  rawmaterialId: string
  manufacturerCompanyId: string
  manufacturerCompanyName: string | null
  manufacturerSiteId: string | null
  manufacturerSiteName: string | null
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

function toManufacturerAssignment(resp: BackendManufacturerResponse): ManufacturerAssignment {
  return {
    id: resp.id,
    rawMaterialId: resp.rawmaterialId,
    manufacturerId: resp.manufacturerCompanyId,
    manufacturerName: resp.manufacturerCompanyName,
    manufacturerSiteId: resp.manufacturerSiteId,
    manufacturerSiteName: resp.manufacturerSiteName,
    createdDate: resp.createdDate,
    modifiedDate: resp.modifiedDate,
    createdBy: resp.createdBy,
    modifiedBy: resp.modifiedBy,
  }
}

// ============================================================================
// Manufacturer Reference Data
// ============================================================================

/**
 * Fetches all companies of type Manufacturer for dropdown options.
 */
export async function getManufacturers(): Promise<CompaniesResponse[]> {
  const response = await getCompaniesEntries(
    { companyTypes: ["Manufacturer"] },
    0,
    200,
    "name",
    "asc"
  )
  return response.content
}

/**
 * Fetches all sites for a given manufacturer company.
 * @param manufacturerId - The company ID of the manufacturer
 */
export async function getManufacturerSites(
  manufacturerId: string
): Promise<SiteResponse[]> {
  return getSitesByCompanyId(manufacturerId)
}

// ============================================================================
// Raw Material Manufacturer Assignment API
// ============================================================================

/**
 * Fetch manufacturer assignment for a raw material.
 * Returns null if no manufacturer has been assigned yet (404).
 */
export async function getManufacturerAssignment(
  rawMaterialId: string
): Promise<ManufacturerAssignment | null> {
  try {
    const response = await apiClient.get<BackendManufacturerResponse>(
      `/v1/raw-materials/${rawMaterialId}/manufacturer`,
      { suppressToast: true }
    )
    return toManufacturerAssignment(response.data)
  } catch (error: any) {
    const status = error?.status ?? error?.response?.status
    if (status === 404) {
      return null
    }
    throw error
  }
}

/**
 * Save (create or update) manufacturer assignment for a raw material.
 */
export async function saveManufacturerAssignment(
  rawMaterialId: string,
  data: SaveManufacturerRequest
): Promise<ManufacturerAssignment> {
  // Check if assignment already exists
  const existing = await getManufacturerAssignment(rawMaterialId)

  if (existing) {
    // Update existing
    const response = await apiClient.put<BackendManufacturerResponse>(
      `/v1/raw-materials/${rawMaterialId}/manufacturer`,
      {
        manufacturerCompanyId: data.manufacturerId,
        manufacturerSiteId: data.manufacturerSiteId,
      }
    )
    return toManufacturerAssignment(response.data)
  } else {
    // Create new
    const response = await apiClient.post<BackendManufacturerResponse>(
      `/v1/raw-materials/${rawMaterialId}/manufacturer`,
      {
        rawmaterialId: rawMaterialId,
        manufacturerCompanyId: data.manufacturerId,
        manufacturerSiteId: data.manufacturerSiteId,
      }
    )
    return toManufacturerAssignment(response.data)
  }
}

/**
 * Delete manufacturer assignment for a raw material.
 */
export async function deleteManufacturerAssignment(
  rawMaterialId: string
): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/manufacturer`)
}
