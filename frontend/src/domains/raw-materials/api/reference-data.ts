import apiClient from "@/shared/lib/api-client"
import type { ProductType, DocumentType, Language } from "@/shared/types"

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
// Product Type API Functions
// ============================================================================

/**
 * Fetches all product types from the backend
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 20)
 * @param sort - Sort parameter (default: "name,asc")
 * @returns Array of product types
 */
export async function getProductTypes(
  page?: number,
  size?: number,
  sort?: string
): Promise<ProductType[]> {
  const params: any = {}
  if (page !== undefined) params.page = page
  if (size !== undefined) params.size = size
  // Default to sorting by name for better UX in dropdowns
  params.sort = sort || "name,asc"

  const response = await apiClient.get<SpringPageResponse<ProductType>>(
    "/v1/reference-data/raw-materials/product-types",
    { params }
  )

  return response.data.content
}

/**
 * Fetches a single product type by ID
 * @param id - The product type ID
 * @returns The product type
 */
export async function getProductTypeById(id: string): Promise<ProductType> {
  const response = await apiClient.get<ProductType>(
    `/v1/reference-data/raw-materials/product-types/${id}`
  )
  return response.data
}

/**
 * Creates a new product type
 * @param data - The product type data
 * @returns The created product type
 */
export async function createProductType(data: {
  name: string
  description?: string
  active?: boolean
}): Promise<ProductType> {
  const response = await apiClient.post<ProductType>(
    "/v1/reference-data/raw-materials/product-types",
    data
  )
  return response.data
}

/**
 * Updates an existing product type
 * @param id - The product type ID
 * @param data - The data to update
 * @returns The updated product type
 */
export async function updateProductType(
  id: string,
  data: {
    name?: string
    description?: string | null
    active?: boolean | null
  }
): Promise<ProductType> {
  const response = await apiClient.put<ProductType>(
    `/v1/reference-data/raw-materials/product-types/${id}`,
    data
  )
  return response.data
}

/**
 * Deletes a product type
 * @param id - The product type ID
 * @returns void
 */
export async function deleteProductType(id: string): Promise<void> {
  await apiClient.delete(`/v1/reference-data/raw-materials/product-types/${id}`)
}

// ============================================================================
// Helper Hooks for Reference Data
// ============================================================================

/**
 * Custom hook to fetch and cache product types
 * Can be used in components that need product type dropdowns
 */
export function useProductTypes() {
  // This is a placeholder - in a real implementation, you might use:
  // - React Query / TanStack Query for caching
  // - SWR for data fetching
  // - Or a custom implementation with useState/useEffect

  // For now, components will call getProductTypes directly
  // This hook structure is here for future enhancement
}

// ============================================================================
// Document Type API Functions
// ============================================================================

/**
 * Fetches all document types from the backend
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 20)
 * @param sort - Sort parameter (default: "displayOrder,asc" for proper ordering)
 * @returns Array of document types
 */
export async function getDocumentTypes(
  page?: number,
  size?: number,
  sort?: string
): Promise<DocumentType[]> {
  const params: any = {}
  if (page !== undefined) params.page = page
  if (size !== undefined) params.size = size
  // Sort by displayOrder for proper ordering in UI
  params.sort = sort || "displayOrder,asc"

  const response = await apiClient.get<SpringPageResponse<DocumentType>>(
    "/v1/reference-data/raw-materials/document-types",
    { params }
  )

  return response.data.content
}

/**
 * Fetches a single document type by ID
 * @param id - The document type ID
 * @returns The document type
 */
export async function getDocumentTypeById(id: string): Promise<DocumentType> {
  const response = await apiClient.get<DocumentType>(
    `/v1/reference-data/raw-materials/document-types/${id}`
  )
  return response.data
}

// ============================================================================
// Languages API Functions
// ============================================================================

/**
 * Fetches all available languages
 * @returns Array of languages (ISO 639-1 codes with names)
 */
export async function getLanguages(): Promise<Language[]> {
  const response = await apiClient.get<Language[]>("/v1/reference-data/shared/languages")
  return response.data
}

// ============================================================================
// Raw Material Properties API Functions
// ============================================================================

// TODO: Add API functions for raw material properties when backend endpoints are ready
// These will follow the same pattern as product types:
// - getProperties()
// - getPropertyById()
// - createProperty()
// - updateProperty()
// - deleteProperty()