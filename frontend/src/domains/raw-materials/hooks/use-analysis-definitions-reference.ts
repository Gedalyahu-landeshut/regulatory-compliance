"use client"

/**
 * useAnalysisDefinitionsReference — active analysis definitions, for the batch analysis dialog's
 * "+ Add parameter" picker (MP-689).
 *
 * Mirrors `use-units-reference.ts`, with two differences: it is `enabled`-gated so a closed dialog
 * fetches nothing, and it narrows the error with a type guard instead of `any`.
 */

import { useCallback, useEffect, useState } from "react"

import {
  getAllAnalysisDefinitions,
  type AnalysisDefinitionResponse,
} from "@/domains/raw-materials/api/analysis-definitions"

interface UseAnalysisDefinitionsReferenceReturn {
  /** Active definitions only — inactive ones can never be added to a new analysis. */
  definitions: AnalysisDefinitionResponse[]
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
}

function readStatus(err: unknown): number | undefined {
  if (typeof err !== "object" || err === null) return undefined
  const candidate = err as { status?: unknown }
  return typeof candidate.status === "number" ? candidate.status : undefined
}

export function useAnalysisDefinitionsReference(
  enabled = true
): UseAnalysisDefinitionsReferenceReturn {
  const [definitions, setDefinitions] = useState<AnalysisDefinitionResponse[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<Error | null>(null)

  const refetch = useCallback(async () => {
    if (!enabled) return
    try {
      setLoading(true)
      setError(null)
      const data = await getAllAnalysisDefinitions()
      setDefinitions(data.filter((definition) => definition.active !== false))
    } catch (err) {
      // No definitions configured yet is not an error — the picker just has nothing to offer.
      if (readStatus(err) === 404) {
        setDefinitions([])
        setError(null)
      } else {
        setError(err instanceof Error ? err : new Error("Failed to load analysis definitions"))
      }
    } finally {
      setLoading(false)
    }
  }, [enabled])

  useEffect(() => {
    refetch()
  }, [refetch])

  return { definitions, loading, error, refetch }
}
