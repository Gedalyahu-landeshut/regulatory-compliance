import apiClient from "@/shared/lib/api-client"

// ============================================================================
// Types
// ============================================================================

export interface PackagingTypeResponse {
  id: string
  code: string
  label: string
  active: boolean
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// ============================================================================
// API Functions
// ============================================================================

/**
 * Returns all active packaging types ordered by label — for use in dropdowns.
 */
export async function getActivePackagingTypes(): Promise<PackagingTypeResponse[]> {
  const response = await apiClient.get<PackagingTypeResponse[]>(
    "/v1/reference-data/packaging-types/active"
  )
  return response.data
}
