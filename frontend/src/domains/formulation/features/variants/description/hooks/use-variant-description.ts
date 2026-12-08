// src/domains/formulation/features/variants/description/hooks/use-variant-description.ts
"use client"

import * as React from "react"
import { useRouter } from "next/navigation"
import { toast } from "sonner"
import {
  getVariantById, listVariantsByProject, updateVariant, deleteVariant,
} from "../../api/variants"
import { getProjectById } from
  "@/domains/formulation/features/projects/api/projects"
import type { Project } from
  "@/domains/formulation/features/projects/types"
import { listFormulaStatuses } from "@/domains/formulation/features/formulas/api/formulas"
import type { FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import type { UpdateVariantInput, Variant } from "../../types"

export function useVariantDescription(variantId: string) {
  const router = useRouter()
  const [variant, setVariant] = React.useState<Variant | null>(null)
  const [project, setProject] = React.useState<Project | null>(null)
  const [siblings, setSiblings] = React.useState<Variant[]>([])
  // No team-member state: the only thing that read it was a `formulator` lookup
  // against the hard-stubbed `Variant.formulatorId`, so it always resolved to
  // null and the header caption it fed never rendered. Both went with the field
  // (MP-693), and `listTeamMembers()` is no longer fetched here.
  // Admin-managed formula-status reference rows (MP-693): the header pill and
  // the Latest formula card resolve label + colour against them.
  const [statuses, setStatuses] = React.useState<FormulaStatusRef[]>([])
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)
  const [notFound, setNotFound] = React.useState(false)

  React.useEffect(() => {
    let cancelled = false
    setLoading(true); setError(null); setNotFound(false)
    getVariantById(variantId)
      .then(async (v) => {
        if (cancelled) return
        if (!v) { setNotFound(true); return }
        setVariant(v)
        const [p, sibs, st] = await Promise.all([
          getProjectById(v.projectId),
          listVariantsByProject(v.projectId),
          // Decorative (pill label + colour): an empty list degrades to the
          // neutral raw-code pill (AC16), while a rejection would blank a
          // loaded page. Never in the all-or-nothing set.
          listFormulaStatuses().catch(() => []),
        ])
        if (cancelled) return
        setProject(p)
        setSiblings(sibs)
        setStatuses(st)
      })
      .catch((e: unknown) => { if (!cancelled) setError(e instanceof Error ? e : new Error("Load failed")) })
      .finally(() => { if (!cancelled) setLoading(false) })
    return () => { cancelled = true }
  }, [variantId])

  const indexInProject = React.useMemo(() => {
    if (!variant) return -1
    return siblings.findIndex((v) => v.id === variant.id)
  }, [variant, siblings])

  const prevHref = indexInProject > 0
    ? `/formulation/projects/${variant!.projectId}/variants/${siblings[indexInProject - 1].id}`
    : null
  const nextHref = indexInProject >= 0 && indexInProject < siblings.length - 1
    ? `/formulation/projects/${variant!.projectId}/variants/${siblings[indexInProject + 1].id}`
    : null

  const save = React.useCallback(async (input: UpdateVariantInput) => {
    if (!variant) return
    const updated = await updateVariant(variant.id, input)
    if (updated) {
      setVariant(updated)
      setSiblings((prev) => prev.map((v) => (v.id === updated.id ? updated : v)))
      toast.success("Variant updated")
    }
  }, [variant])

  const remove = React.useCallback(async () => {
    if (!variant) return
    // apiClient's interceptor already toasts the ProblemDetail-derived
    // message on a real backend error; no manual catch/toast needed here.
    await deleteVariant(variant.id)
    toast.success("Variant deleted")
    router.push(`/formulation/projects/${variant.projectId}`)
  }, [variant, router])

  return {
    variant, project, siblings, statuses,
    indexInProject, prevHref, nextHref,
    loading, error, notFound,
    save, remove,
  }
}
