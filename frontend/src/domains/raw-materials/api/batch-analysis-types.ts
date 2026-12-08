/**
 * Batch analysis types — reference-data API layer (MP-689).
 *
 * `batch_analysis_type` is admin-managed (registered in the admin console under the
 * `batch-analysis-types` slug), so the analysis dialog's type picker reads its options from here
 * rather than from a hardcoded map: a customer-created third type must be selectable and must
 * render its own label.
 *
 * The `RETEST` **code** is load-bearing — `deriveBatchProposal` branches on it to offer a new
 * retest date — while labels, the `active` flag and any admin-added types are free.
 */

import apiClient from "@/shared/lib/api-client"
import type { PaginatedResponse } from "@/shared/types"

export interface BatchAnalysisTypeResponse {
  id: string
  /** Stable identifier stored on the analysis (e.g. "INCOMING_CONTROL"). */
  code: string
  label: string
  active: boolean
  createdDate: string
  modifiedDate: string
  /** Null for system operations — `AuditableEntity` leaves the actor unset. */
  createdBy: string | null
  modifiedBy: string | null
}

/**
 * Every batch analysis type, alphabetically by label. The endpoint is paginated and defaults to
 * newest-first; a large page size fetches the whole (small) list in one call for the dropdown,
 * matching `getAllAnalysisDefinitions`.
 */
export async function getAllBatchAnalysisTypes(): Promise<BatchAnalysisTypeResponse[]> {
  const response = await apiClient.get<PaginatedResponse<BatchAnalysisTypeResponse>>(
    "/v1/reference-data/raw-materials/batch-analysis-types",
    { params: { size: 1000, sort: "label" } }
  )
  return response.data.content
}
