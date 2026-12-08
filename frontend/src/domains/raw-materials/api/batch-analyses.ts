/**
 * Batch analyses — API layer (MP-689, flipped to the real backend).
 *
 * Thin `apiClient` wrappers over the endpoints `BatchAnalysisController` and `BatchController`
 * expose. Every verdict — per row and for the analysis — is derived server-side and read straight
 * off the response: `lib/batch-analysis-verdict.ts` is still the live preview the write dialog
 * computes on every keystroke, but nothing on the read path recomputes what the server stored.
 *
 * Three shapes here are server-owned and deliberately absent from the write requests: the
 * specification snapshot on each row, `specVersionNumber`, and every verdict. See
 * `types/batch-analyses.ts`.
 *
 * Rows come back ordered `specified DESC, analysisDefinitionName` — specified parameters above
 * hand-added ones, alphabetical within each group, stable across reads. Consumers render
 * `analysis.rows` in that order and must not re-sort it.
 */

import apiClient from "@/shared/lib/api-client"

import type {
  BatchAnalysis,
  CancelBatchAnalysisRequest,
  CreateBatchAnalysisRequest,
  ReleaseUnderConcessionRequest,
  UpdateBatchAnalysisRequest,
} from "@/domains/raw-materials/types/batch-analyses"
import type { Batch } from "@/domains/raw-materials/types/batches"

// ---------------------------------------------------------------------------
// Reads
// ---------------------------------------------------------------------------

/**
 * All analyses recorded on any batch of this raw material, across every batch, with full result
 * rows. One call feeds both the list's Analyses column and the detail panel's card stack.
 */
export async function listAnalysesForRawMaterial(
  rawMaterialId: string
): Promise<BatchAnalysis[]> {
  const response = await apiClient.get<BatchAnalysis[]>(
    `/v1/raw-materials/${rawMaterialId}/batch-analyses`
  )
  return response.data
}

// ---------------------------------------------------------------------------
// Writes
// ---------------------------------------------------------------------------

export async function createBatchAnalysis(
  request: CreateBatchAnalysisRequest
): Promise<BatchAnalysis> {
  const { batchId, ...body } = request
  const response = await apiClient.post<BatchAnalysis>(`/v1/batches/${batchId}/analyses`, body)
  return response.data
}

/**
 * Re-record an analysis that is still Incomplete, replacing its rows wholesale.
 *
 * The server refuses the update with a `409` when the analysis is cancelled, frozen (it already
 * carries a settled Conforming / Non-conforming verdict), or has lost its pinned specification
 * version. The caller is expected not to offer Edit in those states — see `isAnalysisFrozen` and
 * `BatchAnalysis.specVersionId`.
 */
export async function updateBatchAnalysis(
  analysisId: string,
  request: UpdateBatchAnalysisRequest
): Promise<BatchAnalysis> {
  const response = await apiClient.put<BatchAnalysis>(
    `/v1/batch-analyses/${analysisId}`,
    request
  )
  return response.data
}

/** Cancel a frozen analysis. It stays listed, struck through, excluded from every verdict. */
export async function cancelBatchAnalysis(
  analysisId: string,
  request: CancelBatchAnalysisRequest
): Promise<BatchAnalysis> {
  const response = await apiClient.patch<BatchAnalysis>(
    `/v1/batch-analyses/${analysisId}/cancellation`,
    request
  )
  return response.data
}

/**
 * Record that a batch was released despite a non-conformity, and return the updated **batch** —
 * `releasedUnderConcession` and `concessionReason` are fields of `BatchResponse`, so there is no
 * separate concession resource to read.
 *
 * **This endpoint performs the release itself**, in the same transaction as the flag: "released
 * under concession while still in quarantine" is not a state the feature means anything in, so no
 * follow-up status change is needed.
 *
 * The returned batch is not a safe source for `statusCode`: the mapper projects it through a
 * read-only association Hibernate does not refresh inside the same persistence context, so it is
 * null on every status-changing response (pre-existing MP-604 behaviour). Refetch the batch list,
 * or use the value already held, rather than reading a status back off this response.
 */
export async function releaseBatchUnderConcession(
  batchId: string,
  request: ReleaseUnderConcessionRequest
): Promise<Batch> {
  const response = await apiClient.patch<Batch>(`/v1/batches/${batchId}/concession`, request)
  return response.data
}
