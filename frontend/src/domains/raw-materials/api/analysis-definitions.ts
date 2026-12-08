import apiClient from "@/shared/lib/api-client"

import type { AnalysisResultType } from "@/domains/raw-materials/types/batch-analyses"

/**
 * Response shape for an analysis definition from the backend.
 *
 * `controlledValues` was removed in 4.3 (MP-594/MP-650): vocabulary is now defined per
 * specification row, not on the definition (see `spec_row_controlled_value` /
 * `SpecRowResponse.controlledValues`). `hasUnit` is new — it tells the spec-row dialog whether
 * that row must carry a unit.
 */
export interface AnalysisDefinitionResponse {
  id: string
  name: string
  /** Declared once in `types/batch-analyses.ts`; this enum already lost a constant in 4.3. */
  resultType: AnalysisResultType
  hasUnit: boolean
  active: boolean
  createdDate: string
  modifiedDate: string
  createdBy: string | null
  modifiedBy: string | null
}

/**
 * Fetches all analysis definitions (all pages, up to 1000 items).
 *
 * The backend returns a paginated response; we request a large page size to retrieve all
 * definitions in a single call for use in dropdowns.
 */
export async function getAllAnalysisDefinitions(): Promise<AnalysisDefinitionResponse[]> {
  const response = await apiClient.get<{
    content: AnalysisDefinitionResponse[]
    page: { totalElements: number }
  }>("/v1/reference-data/shared/analysis-definitions?size=1000&sort=name")

  return response.data.content
}
