import apiClient from "@/shared/lib/api-client"
import type { SpringPageResponse } from "@/shared/types"

// ============================================================================
// Types & Interfaces
// ============================================================================

/**
 * Unit reference data entity
 * Represents measurement units (kg, l, ml, etc.) for raw material pricing
 *
 * `unitTypeId`/`unitTypeName` replaced the old hardcoded `type` (WEIGHT/VOLUME) field in 4.3
 * (MP-594/MP-650) — `type` is now an FK to the `unit_type` reference-data entity.
 */
export interface Unit {
  id: string
  name: string // e.g., "Kilogram", "Liter"
  code: string // e.g., "kg", "l", "ml"
  unitTypeId: string
  unitTypeName: string
  isDefault?: boolean
  active?: boolean
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Request DTO for creating a unit
 */
export interface CreateUnitRequest {
  name: string
  code: string
}

/**
 * Request DTO for updating a unit
 */
export interface UpdateUnitRequest {
  name?: string
  code?: string
}

// ============================================================================
// API Functions - Unit Reference Data
// ============================================================================

/**
 * Fetches all units reference data (paginated)
 * @param page - Page number (0-indexed)
 * @param size - Page size (default 100 to get all units)
 * @param sort - Sort field and direction (default: "name,asc")
 * @returns Array of units
 */
export async function getUnits(
  page = 0,
  size = 100,
  sort = "name,asc"
): Promise<Unit[]> {
  const response = await apiClient.get<SpringPageResponse<Unit>>(
    "/v1/reference-data/raw-materials/units",
    {
      params: { page, size, sort },
    }
  )
  return response.data.content
}

/**
 * Fetches a single unit by ID
 * @param unitId - The unit ID
 * @returns The unit data
 */
export async function getUnitById(unitId: string): Promise<Unit> {
  const response = await apiClient.get<Unit>(
    `/v1/reference-data/raw-materials/units/${unitId}`
  )
  return response.data
}

/**
 * Creates a new unit
 * @param data - The unit data
 * @returns The created unit
 */
export async function createUnit(data: CreateUnitRequest): Promise<Unit> {
  const response = await apiClient.post<Unit>(
    "/v1/reference-data/raw-materials/units",
    data
  )
  return response.data
}

/**
 * Updates a unit
 * @param unitId - The unit ID
 * @param data - The data to update (partial updates supported)
 * @returns The updated unit
 */
export async function updateUnit(unitId: string, data: UpdateUnitRequest): Promise<Unit> {
  const response = await apiClient.put<Unit>(
    `/v1/reference-data/raw-materials/units/${unitId}`,
    data
  )
  return response.data
}

/**
 * Deletes a unit
 * @param unitId - The unit ID
 * @returns void
 */
export async function deleteUnit(unitId: string): Promise<void> {
  await apiClient.delete(`/v1/reference-data/raw-materials/units/${unitId}`)
}
