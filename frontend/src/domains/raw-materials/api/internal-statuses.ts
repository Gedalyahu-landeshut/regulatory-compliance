import apiClient from "@/shared/lib/api-client"

// ============================================================================
// Types for Internal Status
// ============================================================================

export interface InternalStatus {
  id: string
  code: string
  color: string
  active?: boolean
  /** Whether a raw material carrying this status can be added to a formula (MP-706). */
  usableInFormula: boolean
  /** The status new raw materials get; at most one status has it (MP-706). */
  defaultForNewRawMaterial: boolean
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
 * Get all internal statuses with optional pagination
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 100 to get all for dropdown)
 * @param sort - Sort parameter (e.g., "code,asc")
 * @returns Array of internal statuses from Spring Page response
 */
export async function getInternalStatuses(
  page?: number,
  size?: number,
  sort?: string
): Promise<InternalStatus[]> {
  const params: any = {}
  if (page !== undefined) params.page = page
  if (size !== undefined) params.size = size
  if (sort !== undefined) params.sort = sort

  const response = await apiClient.get<SpringPageResponse<InternalStatus>>(
    "/v1/reference-data/raw-materials/internal-statuses",
    { params }
  )

  // Extract content from Spring Page response
  return response.data.content
}

/**
 * Get internal status by ID
 * @param id - The internal status ID
 * @returns The internal status or null if not found
 */
export async function getInternalStatusById(id: string): Promise<InternalStatus | null> {
  try {
    const response = await apiClient.get<InternalStatus>(
      `/v1/reference-data/raw-materials/internal-statuses/${id}`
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
