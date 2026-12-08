"use client"

/**
 * useBatchAnalyses — data hook for batch analyses (MP-689).
 *
 * Owns the analyses for every batch of one raw material, plus all mutations. Calls only
 * `api/batch-analyses.ts` and stays UI-agnostic, mirroring `use-batches.ts`.
 *
 * Concession state is deliberately **not** here: `releasedUnderConcession` and `concessionReason`
 * are fields of `BatchResponse`, so they arrive with the batches `use-batches.ts` already fetches.
 *
 * Raw-material-scoped rather than batch-scoped on purpose: the batch list needs a verdict badge on
 * every row and the detail panel needs the full stack for one row, so one fetch serves both. A
 * batch-scoped hook would mean one request per listed batch.
 */

import { useCallback, useEffect, useState } from "react"
import { toast } from "sonner"

import type {
  BatchAnalysis,
  CreateBatchAnalysisRequest,
  UpdateBatchAnalysisRequest,
} from "@/domains/raw-materials/types/batch-analyses"
import {
  cancelBatchAnalysis,
  createBatchAnalysis,
  listAnalysesForRawMaterial,
  releaseBatchUnderConcession,
  updateBatchAnalysis,
} from "@/domains/raw-materials/api/batch-analyses"

export interface UseBatchAnalysesResult {
  analyses: BatchAnalysis[]
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
  createAnalysis: (data: CreateBatchAnalysisRequest) => Promise<BatchAnalysis>
  updateAnalysis: (id: string, data: UpdateBatchAnalysisRequest) => Promise<BatchAnalysis>
  cancelAnalysis: (id: string, reason: string) => Promise<BatchAnalysis>
  releaseUnderConcession: (batchId: string, reason: string) => Promise<void>
}

export function useBatchAnalyses(rawMaterialId: string): UseBatchAnalysesResult {
  const [analyses, setAnalyses] = useState<BatchAnalysis[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const refetch = useCallback(async () => {
    if (!rawMaterialId || rawMaterialId === "new") {
      setAnalyses([])
      setLoading(false)
      return
    }
    try {
      setLoading(true)
      setError(null)
      setAnalyses(await listAnalysesForRawMaterial(rawMaterialId))
    } catch (err) {
      setError(err instanceof Error ? err : new Error("Failed to load analyses"))
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  useEffect(() => {
    refetch()
  }, [refetch])

  const createAnalysis = useCallback(
    async (data: CreateBatchAnalysisRequest): Promise<BatchAnalysis> => {
      try {
        const created = await createBatchAnalysis(data)
        await refetch()
        toast.success("Analysis recorded")
        return created
      } catch (err) {
        toast.error(err instanceof Error ? err.message : "Failed to record analysis")
        throw err
      }
    },
    [refetch]
  )

  const updateAnalysis = useCallback(
    async (id: string, data: UpdateBatchAnalysisRequest): Promise<BatchAnalysis> => {
      try {
        const updated = await updateBatchAnalysis(id, data)
        await refetch()
        toast.success("Analysis updated")
        return updated
      } catch (err) {
        toast.error(err instanceof Error ? err.message : "Failed to update analysis")
        throw err
      }
    },
    [refetch]
  )

  const cancelAnalysis = useCallback(
    async (id: string, reason: string): Promise<BatchAnalysis> => {
      try {
        const cancelled = await cancelBatchAnalysis(id, { reason })
        await refetch()
        toast.success("Analysis cancelled")
        return cancelled
      } catch (err) {
        toast.error(err instanceof Error ? err.message : "Failed to cancel analysis")
        throw err
      }
    },
    [refetch]
  )

  /**
   * Records the concession, which also moves the batch to RELEASED in the same transaction.
   *
   * The analyses are untouched by it, so this deliberately does **not** refetch them — the batch
   * is what changed, and it lives in `use-batches.ts`. The caller refreshes the batches and
   * announces the success; the error toast stays here, since this write's own failure is this
   * hook's to report.
   */
  const releaseUnderConcession = useCallback(
    async (batchId: string, reason: string): Promise<void> => {
      try {
        await releaseBatchUnderConcession(batchId, { reason })
      } catch (err) {
        toast.error(err instanceof Error ? err.message : "Failed to record the concession")
        throw err
      }
    },
    []
  )

  return {
    analyses,
    loading,
    error,
    refetch,
    createAnalysis,
    updateAnalysis,
    cancelAnalysis,
    releaseUnderConcession,
  }
}
