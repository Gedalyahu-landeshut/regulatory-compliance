"use client"

/**
 * useBatchAnalysisTypesReference — active batch analysis types, for the analysis dialog's Type
 * picker (MP-689).
 *
 * Mirrors `use-analysis-definitions-reference.ts`: `enabled`-gated so a closed dialog fetches
 * nothing, and the error is narrowed with a type guard rather than `any`.
 */

import { useCallback, useEffect, useState } from "react"

import {
  getAllBatchAnalysisTypes,
  type BatchAnalysisTypeResponse,
} from "@/domains/raw-materials/api/batch-analysis-types"

interface UseBatchAnalysisTypesReferenceReturn {
  /** Active types only — an inactive one is rejected by the server on save. */
  types: BatchAnalysisTypeResponse[]
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
}

function readStatus(err: unknown): number | undefined {
  if (typeof err !== "object" || err === null) return undefined
  const candidate = err as { status?: unknown }
  return typeof candidate.status === "number" ? candidate.status : undefined
}

export function useBatchAnalysisTypesReference(
  enabled = true
): UseBatchAnalysisTypesReferenceReturn {
  const [types, setTypes] = useState<BatchAnalysisTypeResponse[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<Error | null>(null)

  const refetch = useCallback(async () => {
    if (!enabled) return
    try {
      setLoading(true)
      setError(null)
      const data = await getAllBatchAnalysisTypes()
      setTypes(data.filter((type) => type.active !== false))
    } catch (err) {
      // No types configured is not an error — the picker just has nothing to offer.
      if (readStatus(err) === 404) {
        setTypes([])
        setError(null)
      } else {
        setError(err instanceof Error ? err : new Error("Failed to load batch analysis types"))
      }
    } finally {
      setLoading(false)
    }
  }, [enabled])

  useEffect(() => {
    refetch()
  }, [refetch])

  return { types, loading, error, refetch }
}
