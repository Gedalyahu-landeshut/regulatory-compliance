/**
 * Code History API
 *
 * API functions for retrieving raw material code history.
 * Code history tracks previous codes assigned to raw materials per site.
 */

import apiClient from "@/shared/lib/api-client"

// ============================================================================
// Types
// ============================================================================

export interface CodeHistoryResponse {
  id: string
  rawmaterialId: string
  siteId: string
  siteName: string
  previousCode: string
  previousCodeDate: string | null
  createdDate: string
  createdBy: string
}

export interface PagedCodeHistoryResponse {
  content: CodeHistoryResponse[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
  empty: boolean
}

// ============================================================================
// API Functions
// ============================================================================

/**
 * Get code history for a raw material (paginated)
 */
export async function getCodeHistory(
  rawMaterialId: string,
  page: number = 0,
  size: number = 20
): Promise<PagedCodeHistoryResponse> {
  const response = await apiClient.get<PagedCodeHistoryResponse>(
    `/v1/raw-materials/${rawMaterialId}/code-history`,
    {
      params: { page, size },
    }
  )
  return response.data
}
