// src/domains/formulation/features/formulas/hooks/use-create-formula-for-variant.ts
"use client"

import * as React from "react"
import { useSession } from "next-auth/react"
import { toast } from "sonner"
import { listTeamMembers, searchProjects } from
  "@/domains/formulation/features/projects/api/projects"
import { EMPTY_PROJECT_FILTERS } from "@/domains/formulation/features/projects/types"
import type { ProjectSummary, TeamMember } from "@/domains/formulation/features/projects/types"
import {
  createFormula,
  listFormulaStatuses,
  listIndustrialSites,
} from "../api/formulas"
import { resolveCurrentFormulatorId } from "../lib/current-formulator"
import type {
  CreateFormulaInput,
  CreateFormulaResult,
  FormulaStatusRef,
  IndustrialSite,
} from "../types"

/**
 * Catalogs + create action behind `CreateFormulaForVariantDialog` (MP-693).
 *
 * `enabled` is the dialog's `open` prop: a closed dialog fetches nothing.
 *
 * It loads NO formula list. MP-682 moved both things that used to need one
 * server-side: code uniqueness is a debounced `GET /v1/formulas/code-available`
 * check inside the form, and the §3.2 "duplicate from another formula" picker
 * searches the server rather than filtering a loaded array. Re-adding a
 * whole-table read here would reintroduce exactly what that ticket removed.
 */
export function useCreateFormulaForVariant(enabled: boolean) {
  const { data: session } = useSession()
  const [projects, setProjects] = React.useState<ProjectSummary[]>([])
  const [sites, setSites] = React.useState<IndustrialSite[]>([])
  const [teamMembers, setTeamMembers] = React.useState<TeamMember[]>([])
  const [statuses, setStatuses] = React.useState<FormulaStatusRef[]>([])

  React.useEffect(() => {
    if (!enabled) return
    let cancelled = false
    Promise.all([
      searchProjects(EMPTY_PROJECT_FILTERS, 0, 500),
      listIndustrialSites(),
      listTeamMembers(),
      listFormulaStatuses(),
    ])
      .then(([projectSearch, s, tm, st]) => {
        if (cancelled) return
        setProjects(projectSearch.items)
        setSites(s)
        setTeamMembers(tm)
        setStatuses(st)
      })
      .catch(() => {
        // apiClient's interceptor already surfaced the error; the dialog simply
        // opens with empty catalogs and its required fields stay unsatisfiable.
      })
    return () => { cancelled = true }
  }, [enabled])

  /** The connected user as a `TeamMember.id`, pre-filling the Formulator field (§2.1). */
  const currentFormulatorId = React.useMemo(
    () => resolveCurrentFormulatorId(session?.user?.preferredUsername, teamMembers),
    [session?.user?.preferredUsername, teamMembers],
  )

  /**
   * The acting user is resolved from the JWT server-side, so no actor is passed.
   *
   * A duplicate code is RETURNED, not toasted — the dialog renders it on the
   * `code` field where the user can fix it, and only a successful create is
   * announced. Same contract as `useFormulasList#create`; nothing refetches
   * here because the dialog navigates to the new formula on success (§3.3).
   */
  const create = React.useCallback(
    async (input: CreateFormulaInput): Promise<CreateFormulaResult> => {
      const result = await createFormula(input)
      if (result.outcome === "created") {
        toast.success(`Formula ${result.formula.code} created`)
      }
      return result
    },
    [],
  )

  return { projects, sites, teamMembers, statuses, currentFormulatorId, create }
}
