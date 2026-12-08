import apiClient from "@/shared/lib/api-client"

// ============================================================================
// Types for Product Type
// ============================================================================

export interface ProductType {
  id: string
  name: string
  active?: boolean
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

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
// API Functions
// ============================================================================

/**
 * Get all product types with optional pagination
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 100 to get all for dropdown)
 * @param sort - Sort parameter (e.g., "name,asc")
 * @returns Array of product types from Spring Page response
 */
export async function getProductTypes(
  page?: number,
  size?: number,
  sort?: string
): Promise<ProductType[]> {
  const params: any = {}
  if (page !== undefined) params.page = page
  if (size !== undefined) params.size = size
  if (sort !== undefined) params.sort = sort

  const response = await apiClient.get<SpringPageResponse<ProductType>>(
    "/v1/reference-data/raw-materials/product-types",
    { params }
  )

  // Extract content from Spring Page response
  return response.data.content
}

/**
 * Get product type by ID
 * @param id - The product type ID
 * @returns The product type or null if not found
 */
export async function getProductTypeById(id: string): Promise<ProductType | null> {
  try {
    const response = await apiClient.get<ProductType>(
      `/v1/reference-data/raw-materials/product-types/${id}`
    )
    return response.data
  } catch (error: any) {
    // Return null for 404, re-throw other errors
    if (error?.response?.status === 404) {
      return null
    }
    throw error
  }
}
