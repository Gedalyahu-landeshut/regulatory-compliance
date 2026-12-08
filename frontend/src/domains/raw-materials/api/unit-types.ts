import apiClient from "@/shared/lib/api-client"
import type { SpringPageResponse } from "@/shared/types"

// ============================================================================
// Types & Interfaces
// ============================================================================

/**
 * Unit type reference data entity (e.g. Weight, Volume).
 *
 * Categorises units (MP-594/MP-650, 4.3). Read in two places, in both cases to narrow a unit
 * dropdown client-side: the specification-row dialog's filter, which persists nothing, and the
 * Sites & Suppliers Price Unit dropdown, which offers only weight/volume units for a field that
 * IS persisted (`rawmaterial_site.unit_id`, MP-656). The type itself is never stored either way.
 */
export interface UnitType {
  id: string
  code: string
  name: string
  active?: boolean
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// ============================================================================
// API Functions - Unit Type Reference Data
// ============================================================================

/**
 * Fetches unit types reference data (paginated).
 *
 * @param options.codes - restrict to these exact unit type codes (case-insensitive). The server
 *   returns only those, so callers that need a known subset — the pricing screens, which price
 *   per weight or volume only — must not fetch every type and filter client-side.
 * @param options.page - Page number (0-indexed)
 * @param options.size - Page size (default 100 to get all unit types)
 * @param options.sort - Sort field and direction (default: "name,asc")
 * @returns Array of unit types
 */
export async function getUnitTypes(options?: {
  codes?: readonly string[]
  page?: number
  size?: number
  sort?: string
}): Promise<UnitType[]> {
  const { codes, page = 0, size = 100, sort = "name,asc" } = options ?? {}
  const response = await apiClient.get<SpringPageResponse<UnitType>>(
    "/v1/reference-data/unit-types",
    {
      params: {
        page,
        size,
        sort,
        // Repeated `codes=` params; axios serialises an array this way by default.
        ...(codes && codes.length > 0 ? { codes: [...codes] } : {}),
      },
    }
  )
  return response.data.content
}
