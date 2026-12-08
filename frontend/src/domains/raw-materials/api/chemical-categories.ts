import apiClient from "@/shared/lib/api-client"
import type { ChemicalCategory } from "@/shared/types"

// Re-export for convenience
export type { ChemicalCategory }

// ============================================================================
// Types
// ============================================================================

interface SpringPageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
}

// ============================================================================
// API Functions
// ============================================================================

/**
 * Get all chemical categories
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 100)
 * @param sort - Sort parameter (e.g., "name,asc")
 * @returns Array of chemical categories
 */
export async function getChemicalCategories(
  page = 0,
  size = 100,
  sort = "name,asc"
): Promise<ChemicalCategory[]> {
  const params = { page, size, sort }

  const response = await apiClient.get<SpringPageResponse<ChemicalCategory>>(
    "/v1/reference-data/raw-materials/chemical-categories",
    { params }
  )

  return response.data.content
}
