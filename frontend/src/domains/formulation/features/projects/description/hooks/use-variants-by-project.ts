// src/domains/formulation/features/projects/description/hooks/use-variants-by-project.ts
"use client"

import * as React from "react"
import { toast } from "sonner"
import { listFormulaStatuses } from "@/domains/formulation/features/formulas/api/formulas"
import type { FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import { createVariant, listVariantsByProject } from "@/domains/formulation/features/variants/api/variants"
import type { CreateVariantInput, Variant } from "@/domains/formulation/features/variants/types"

/**
 * `apiClient`'s interceptor rejects with a plain `ApiError` object
 * (`{ status, message, problemDetail }`), NOT an `Error` instance, so
 * `String(e)` on it renders the literal "[object Object]" wherever the UI
 * prints `error.message`. Reuse the message the interceptor already parsed out
 * of the RFC 9457 ProblemDetail, and fall back to the same neutral wording the
 * sibling formulation list hooks use.
 */
function toLoadError(e: unknown): Error {
  if (e instanceof Error) return e
  if (typeof e === "object" && e !== null) {
    const { message } = e as { message?: unknown }
    if (typeof message === "string" && message.trim() !== "") return new Error(message)
  }
  return new Error("Load failed")
}

export function useVariantsByProject(projectId: string | null) {
  const [variants, setVariants] = React.useState<Variant[]>([])
  // Admin-managed formula-status reference rows (MP-693): the Latest-formula
  // pill resolves its label and colour against them.
  const [statuses, setStatuses] = React.useState<FormulaStatusRef[]>([])
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)

  const load = React.useCallback(() => {
    if (!projectId) {
      setVariants([])
      setStatuses([])
      setLoading(false)
      return () => {}
    }
    let cancelled = false
    setLoading(true)
    setError(null)
    // The status rows are DECORATIVE (pill label + colour) and must not be in
    // the all-or-nothing set: on an empty list `formulaStatusMeta` falls back to
    // a neutral pill carrying the raw code (AC16), whereas a rejection here
    // would replace a fully loaded variants table with an error. Same policy as
    // `useFormulaDescription` fetching its Project breadcrumb.
    Promise.all([listVariantsByProject(projectId), listFormulaStatuses().catch(() => [])])
      .then(([v, st]) => {
        if (cancelled) return
        setVariants(v)
        setStatuses(st)
      })
      .catch((e: unknown) => {
        if (!cancelled) setError(toLoadError(e))
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [projectId])

  React.useEffect(() => load(), [load])

  const create = React.useCallback(async (input: CreateVariantInput) => {
    const created = await createVariant(input)
    setVariants((prev) => [created, ...prev])
    toast.success(`Variant ${created.code} created`)
    return created
  }, [])

  return { variants, statuses, loading, error, refetch: load, create }
}
