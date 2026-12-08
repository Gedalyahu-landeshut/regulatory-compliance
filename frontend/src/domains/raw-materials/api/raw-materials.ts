import apiClient from "@/shared/lib/api-client"
import type { RawMaterial } from "@/domains/raw-materials/models"

// ============================================================================
// Types for Spring Page Response
// ============================================================================

/**
 * Simplified Spring Page Response
 * Matches the actual API response structure from backend
 *
 * @example
 * {
 *   "content": [...],
 *   "page": {
 *     "size": 20,
 *     "number": 0,
 *     "totalElements": 2,
 *     "totalPages": 1
 *   }
 * }
 */
interface SpringPageResponse<T> {
  content: T[]
  page: {
    size: number        // Items per page
    number: number      // Current page (0-indexed)
    totalElements: number  // Total count of items
    totalPages: number     // Total number of pages
  }
}

// ============================================================================
// API Functions - Following INCI Pattern (Direct Backend Calls)
// ============================================================================

/**
 * Search raw materials with advanced filtering and pagination
 * Uses GET /v1/raw-materials/search for unified search endpoint
 *
 * @param searchTerm - Optional search term for commercial name
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 20)
 * @param sort - Sort parameter (e.g., "commercialName,asc")
 * @param siteCode - Optional filter for site code (partial match)
 * @param supplierCode - Optional filter for supplier code
 * @param rawMaterialCode - Optional filter for raw material code
 * @param internalStatusCode - Optional filter for internal status code
 * @returns Spring Page response with matching raw materials and pagination metadata
 *
 * @example
 * // Fetch with search and pagination
 * const result = await getRawMaterials("jojoba", 0, 20)
 *
 * @example
 * // Fetch all without search filter
 * const result = await getRawMaterials(undefined, 0, 20)
 *
 * @example
 * // Fetch with multiple filters
 * const result = await getRawMaterials("jojoba", 0, 20, undefined, "PAR-001", "SUPPLIER-1")
 */
export async function getRawMaterials(
  searchTerm?: string,
  page: number = 0,
  size: number = 20,
  sort?: string,
  siteCode?: string | null,
  supplierCode?: string | null,
  rawMaterialCode?: string | null,
  internalStatusCode?: string | null
): Promise<SpringPageResponse<RawMaterial>> {
  const params: any = {
    page,
    size,
  }

  // Add optional filter parameters (trim whitespace)
  if (searchTerm) {
    params.commercialName = searchTerm
  }
  if (siteCode && siteCode.trim()) {
    params.siteCode = siteCode.trim()
  }
  if (supplierCode && supplierCode.trim()) {
    params.supplierCode = supplierCode.trim()
  }
  if (rawMaterialCode && rawMaterialCode.trim()) {
    params.rawMaterialCode = rawMaterialCode.trim()
  }
  if (internalStatusCode && internalStatusCode.trim()) {
    params.internalStatusCode = internalStatusCode.trim()
  }
  if (sort) {
    params.sort = sort
  }

  const response = await apiClient.get<SpringPageResponse<RawMaterial>>(
    "/v1/raw-materials/search",
    { params }
  )

  return response.data
}

/**
 * Get raw material by ID
 * @param id - The raw material ID
 * @returns The raw material or null if not found
 */
export async function getRawMaterialById(id: string): Promise<RawMaterial | null> {
  try {
    const response = await apiClient.get<RawMaterial>(`/v1/raw-materials/${id}`)
    return response.data
  } catch (error: any) {
    // Return null for 404, re-throw other errors
    if (error?.response?.status === 404) {
      return null
    }
    throw error
  }
}

/**
 * Search raw materials by commercial name
 * @param commercialName - The commercial name to search for
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 20)
 * @returns Spring Page response with matching raw materials and pagination metadata
 */
export async function searchRawMaterials(
  commercialName: string,
  page?: number,
  size?: number
): Promise<SpringPageResponse<RawMaterial>> {
  const params: any = { commercialName }
  if (page !== undefined) params.page = page
  if (size !== undefined) params.size = size

  const response = await apiClient.get<SpringPageResponse<RawMaterial>>(
    "/v1/raw-materials/search",
    { params }
  )

  return response.data
}

// ============================================================================
// Request/Response Types
// ============================================================================

export interface CreateRawMaterialRequest {
  commercialName: string
  manufacturerId?: string // Optional manufacturer company
  siteId?: string // Optional site assignment
  supplierCompanyId?: string // Optional supplier at site level
  rawMaterialCode?: string // Site-specific code (requires site)
  description?: string
  productTypeId?: string
  launchDate?: string // ISO date string (YYYY-MM-DD)
}

/**
 * Internal API request for initial raw material creation (Step 1)
 * Does NOT include supplierId/siteId - those are handled in separate API calls
 */
export interface CreateRawMaterialApiRequest {
  commercialName: string
  description?: string
  productTypeId?: string
  launchDate?: string // ISO date string (YYYY-MM-DD)
  /**
   * Internal status assigned on create. Absent/null: the server assigns the status flagged
   * "Default for new raw materials" (400 when none is configured). An inactive id is refused
   * with 400 and an unknown id with 404; in every refusal nothing is created.
   */
  internalStatusId?: string | null
}

export interface UpdateRawMaterialRequest {
  commercialName?: string
  chemicalCategoryId?: string | null
  chemicalCategoryComposition?: string | null
  detailsOfOrigins?: string | null
  manufacturingProcess?: string | null
  startingCompound?: string | null
}

/**
 * Create a new raw material (Step 1 of creation workflow)
 *
 * Note: This creates the base raw material entity and assigns its internal status.
 * Manufacturer linking, site association, and composition are handled separately.
 *
 * @param data - The raw material data (no supplierId/siteId)
 * @returns The created raw material
 */
export async function createRawMaterial(
  data: CreateRawMaterialApiRequest
): Promise<RawMaterial> {
  const response = await apiClient.post<any>("/v1/raw-materials", data)
  const rawMaterial = response.data

  // Handle API response format: backend may return 'id' which needs to be mapped to 'rawMaterialId'
  if (rawMaterial && !rawMaterial.rawMaterialId && rawMaterial.id) {
    rawMaterial.rawMaterialId = rawMaterial.id
  }

  return rawMaterial as RawMaterial
}

/**
 * Update raw material
 * @param id - The raw material ID
 * @param data - The data to update (partial updates supported)
 * @returns The updated raw material
 */
export async function updateRawMaterial(
  id: string,
  data: UpdateRawMaterialRequest
): Promise<RawMaterial> {
  const response = await apiClient.put<RawMaterial>(`/v1/raw-materials/${id}`, data)
  return response.data
}

/**
 * Delete raw material
 * @param id - The raw material ID
 * @returns void
 */
export async function deleteRawMaterial(id: string): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${id}`)
}

// ============================================================================
// Favorites Functions (Disabled - Backend endpoints not implemented)
// ============================================================================

// /**
//  * Toggle favorite status of a raw material
//  * @param id - The raw material ID
//  * @returns true if added, false if removed
//  */
// export async function toggleFavorite(id: string): Promise<boolean> {
//   const response = await apiClient.post<boolean>(`/v1/raw-materials/${id}/favorite/toggle`)
//   return response.data
// }

// /**
//  * Check if a raw material is favorited
//  * @param id - The raw material ID
//  * @returns true if favorited, false otherwise
//  */
// export async function isFavorite(id: string): Promise<boolean> {
//   const response = await apiClient.get<boolean>(
//     `/v1/raw-materials/${id}/favorite/status`,
//     {
//       suppressToast: true, // Don't show toast for 404 - treat as "not favorited yet"
//     }
//   )
//   return response.data
// }

// ============================================================================
// View History Functions (Disabled - Backend endpoints not implemented)
// ============================================================================

// /**
//  * Track a view of a raw material
//  * @param id - The raw material ID
//  */
// export async function trackView(id: string): Promise<void> {
//   await apiClient.post(`/v1/raw-materials/${id}/viewed`)
// }
