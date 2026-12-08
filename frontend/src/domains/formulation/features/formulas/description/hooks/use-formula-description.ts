// src/domains/formulation/features/formulas/description/hooks/use-formula-description.ts
"use client"

import * as React from "react"
import { useSession } from "next-auth/react"
import { toast } from "sonner"
import { getProjectById, listTeamMembers, searchProjects } from
  "@/domains/formulation/features/projects/api/projects"
import { EMPTY_PROJECT_FILTERS } from "@/domains/formulation/features/projects/types"
import type {
  Project,
  ProjectSummary,
  TeamMember,
} from "@/domains/formulation/features/projects/types"
import { listVariants } from "@/domains/formulation/features/variants/api/variants"
import type { Variant } from "@/domains/formulation/features/variants/types"
import {
  changeFormulaStatus,
  createFormula,
  getFormulaById,
  listDaughterFormulas,
  listFormulaAuditEvents,
  listFormulaStatuses,
  listIndustrialSites,
  unlockFormulaComposition,
  updateFormula,
} from "../../api/formulas"
import { useFormulaSearch } from "../../hooks/use-formula-search"
import { resolveCurrentFormulatorId } from "../../lib/current-formulator"
import { allowedTransitions, isCompositionLocked } from "../../lib/formula-status"
import { FORMULA_STATUS_CODES } from "../../types"
import type {
  CreateFormulaInput,
  CreateFormulaResult,
  Formula,
  FormulaAuditEvent,
  FormulaStatus,
  FormulaStatusRef,
  IndustrialSite,
  UpdateFormulaInput,
  UpdateFormulaResult,
} from "../../types"

/**
 * How many Validated - Active siblings to ask for when naming the one the
 * `VALIDATED_ACTIVE` transition will archive (§4.3). The backend keeps at most
 * one per Variant, so two is enough to hold the current formula plus the real
 * sibling when the current formula is itself the active one.
 */
const ACTIVE_SIBLING_PAGE_SIZE = 2

/**
 * Formula detail page hook. Loads the formula, its ancestry, its reference
 * catalogs, its audit trail and its daughter formulas, and owns every mutation
 * the detail page can perform.
 *
 * It reads NO whole-formula table (MP-682). The two things that needed one are
 * both scoped now: the Variant's active sibling is a two-row
 * `?variantId=…&status=VALIDATED_ACTIVE` query, and code uniqueness is answered
 * by `GET /v1/formulas/code-available` from the edit form itself.
 */
export function useFormulaDescription(formulaId: string) {
  const { data: session } = useSession()
  const [formula, setFormula] = React.useState<Formula | null>(null)
  const [variants, setVariants] = React.useState<Variant[]>([])
  const [project, setProject] = React.useState<Project | null>(null)
  const [sites, setSites] = React.useState<IndustrialSite[]>([])
  const [teamMembers, setTeamMembers] = React.useState<TeamMember[]>([])
  const [statuses, setStatuses] = React.useState<FormulaStatusRef[]>([])
  const [auditEvents, setAuditEvents] = React.useState<FormulaAuditEvent[]>([])
  /** Total audit entries server-side, for the History tab's pagination controls. */
  const [auditTotal, setAuditTotal] = React.useState(0)
  const [auditPage, setAuditPage] = React.useState(0)
  const [auditPageSize, setAuditPageSize] = React.useState(20)
  /** Bumped after a mutation to re-pull the current audit page. */
  const [auditNonce, setAuditNonce] = React.useState(0)
  /**
   * The formulas recorded as using this pre-mix as an ingredient (§4.5) — the
   * list whose LENGTH is the count `PremixImpactAlert` prints (AC10).
   *
   * Its own state rather than a member of the page load's result, so
   * `refreshPremixUsage` can re-read it after a composition write without
   * reloading the whole page.
   */
  const [daughters, setDaughters] = React.useState<Formula[]>([])
  const [projects, setProjects] = React.useState<ProjectSummary[]>([])
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)
  /** Guards the lazy project load below against a second request. */
  const projectsRequested = React.useRef(false)

  const load = React.useCallback(async () => {
    const [found, everyVariant, tm, s, st, daughterList] =
      await Promise.all([
        getFormulaById(formulaId),
        listVariants(),
        listTeamMembers(),
        listIndustrialSites(),
        listFormulaStatuses(),
        listDaughterFormulas(formulaId),
      ])
    const parentVariant = found ? everyVariant.find((v) => v.id === found.variantId) ?? null : null
    // The project is a breadcrumb decoration, not part of the formula: a failing
    // /v1/projects/{id} must not turn a fully loaded page into "Couldn't load
    // formula". The header already renders a null project.
    const parentProject = parentVariant
      ? await getProjectById(parentVariant.projectId).catch(() => null)
      : null
    return { found, everyVariant, tm, s, st, daughterList, parentProject }
  }, [formulaId])

  const apply = React.useCallback((result: Awaited<ReturnType<typeof load>>) => {
    setFormula(result.found)
    setVariants(result.everyVariant)
    setTeamMembers(result.tm)
    setSites(result.s)
    setStatuses(result.st)
    setDaughters(result.daughterList)
    setProject(result.parentProject)
  }, [])

  /**
   * AC10's second half: re-reads the pre-mix usage record, whose count moves
   * when a pre-mix line is added to or removed from a composition — every line
   * write reconciles `formula_premix_use` server-side, so this is a plain
   * re-read of the same `GET /v1/formulas/{id}/daughters` the page load uses.
   *
   * It is NOT a `refetch`: nothing else on the page can have changed, and the
   * page calls it when the set of pre-mix references in the grid changes, which
   * is the only thing that can change this number. Only meaningful on a formula
   * that IS a pre-mix, which is the only case the alert renders — the caller
   * gates on that, so this callback stays stable across renders.
   */
  const refreshPremixUsage = React.useCallback(async () => {
    try {
      setDaughters(await listDaughterFormulas(formulaId))
    } catch {
      // `apiClient` has already toasted. The alert is one block of the page, so
      // a failed re-read keeps the count it last had rather than emptying it —
      // the same reasoning the audit-trail effect below applies, and the caller
      // fires this from an effect where an escaping rejection would surface as
      // an unhandled one.
    }
  }, [formulaId])

  React.useEffect(() => {
    let cancelled = false
    setLoading(true)
    load()
      .then((result) => {
        if (cancelled) return
        apply(result)
        setError(null)
      })
      .catch((e: unknown) => {
        if (!cancelled) setError(e instanceof Error ? e : new Error("Load failed"))
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => { cancelled = true }
  }, [load, apply])

  /**
   * The audit trail is fetched SEPARATELY from the rest of the page, and paged
   * server-side. Folding it into the main `load()` would tie `auditPage` /
   * `auditPageSize` to that callback's identity, so paging the History table
   * would re-enter the page-level loading state and unmount the tabs mid-click.
   * `auditNonce` lets a mutation refresh the trail without disturbing the page.
   */
  React.useEffect(() => {
    let cancelled = false
    listFormulaAuditEvents(formulaId, auditPage, auditPageSize)
      .then((result) => {
        if (cancelled) return
        setAuditEvents(result.content)
        setAuditTotal(result.page.totalElements)
      })
      .catch(() => {
        // apiClient already toasted. The trail is one tab of the page, so a
        // failure here leaves the rest of the detail page usable.
      })
    return () => { cancelled = true }
  }, [formulaId, auditPage, auditPageSize, auditNonce])

  const refetch = React.useCallback(async () => {
    apply(await load())
    // Every mutation appends to the trail, so pull the current page again.
    setAuditNonce((n) => n + 1)
  }, [load, apply])

  /**
   * Loads the project catalog the creation dialog's inline "+ Create new
   * variant" needs. Lazy on purpose — the detail page renders one formula, so an
   * unconditional 500-row project search on every mount would be pure waste. The
   * page triggers it when it opens the dialog; repeat opens reuse the result.
   */
  const loadProjects = React.useCallback(async () => {
    if (projectsRequested.current) return
    projectsRequested.current = true
    try {
      const result = await searchProjects(EMPTY_PROJECT_FILTERS, 0, 500)
      setProjects(result.items)
    } catch {
      // apiClient already toasted; allow a retry on the next open. Until then the
      // inline variant dialog simply shows no projects.
      projectsRequested.current = false
    }
  }, [])

  /** Adds a Variant created inline from the formula creation modal (§3.4). */
  const addVariant = React.useCallback((variant: Variant) => {
    setVariants((prev) => (prev.some((v) => v.id === variant.id) ? prev : [variant, ...prev]))
  }, [])

  const variant = React.useMemo(
    () => (formula ? variants.find((v) => v.id === formula.variantId) ?? null : null),
    [formula, variants],
  )
  const formulator = React.useMemo(
    () => (formula ? teamMembers.find((m) => m.id === formula.formulatorId) ?? null : null),
    [formula, teamMembers],
  )
  const site = React.useMemo(
    () => (formula ? sites.find((s) => s.id === formula.industrialSiteId) ?? null : null),
    [formula, sites],
  )
  /**
   * §4.4 composition lock, read from the flag the backend serves on the formula
   * (populated from its status's `locksComposition` reference column). Never
   * inferred from the status code, so an admin-defined custom status behaves
   * correctly.
   */
  const locked = React.useMemo(
    () => (formula ? isCompositionLocked(formula) : false),
    [formula],
  )
  /**
   * The statuses the Change-status dialog offers (MP-709): every other active
   * status, minus the unlocked ones while this formula's composition is locked.
   * Derived from the loaded status rows, so an admin-created status is offered
   * too.
   */
  const transitions = React.useMemo(
    () => (formula ? allowedTransitions(formula, statuses) : []),
    [formula, statuses],
  )
  /**
   * The Variant's current active formula, if it is not this one — names the
   * formula that a move to Validated - Active will archive (§4.3).
   *
   * A SCOPED server query (`?variantId=…&status=VALIDATED_ACTIVE`), not a scan
   * of every formula: the two criteria are exactly the ones the endpoint filters
   * on. The result is then narrowed to exclude the current formula itself, which
   * is why two rows are requested rather than one — when this formula is the
   * active one, its sibling (if any) is the second row.
   */
  const { formulas: activeSiblingCandidates } = useFormulaSearch({
    variantId: formula?.variantId ?? null,
    status: FORMULA_STATUS_CODES.VALIDATED_ACTIVE,
    size: ACTIVE_SIBLING_PAGE_SIZE,
    enabled: !!formula,
  })
  const activeSibling = React.useMemo(() => {
    if (!formula) return null
    return activeSiblingCandidates.find((f) => f.id !== formula.id) ?? null
  }, [formula, activeSiblingCandidates])

  /** The connected user as a `TeamMember.id`, pre-filling the Formulator field (§2.1). */
  const currentFormulatorId = React.useMemo(
    () => resolveCurrentFormulatorId(session?.user?.preferredUsername, teamMembers),
    [session?.user?.preferredUsername, teamMembers],
  )

  const notFound = !loading && error === null && formula === null

  /**
   * Saves the §6.2 attributes and returns the write's OUTCOME, so a caller can
   * both keep its dialog open on a refusal and choose where to put the message.
   *
   * A refusal on `code` (the duplicate-code 409 backing up the availability
   * check) is NOT toasted here — the edit dialog renders it on that field, where
   * the user can fix it. Every other refusal is toasted, because the field it
   * names is either disabled (§2.1's locked Industrial Site) or not in the
   * dialog at all (the pre-mix-with-daughters rule).
   */
  const save = React.useCallback(
    async (input: UpdateFormulaInput): Promise<UpdateFormulaResult> => {
      if (!formula) return { outcome: "not-found" }
      const result = await updateFormula(formula.id, input, formula.industrialSiteId)
      if (result.outcome === "refused") {
        if (result.field !== "code") toast.error(result.message)
        return result
      }
      if (result.outcome === "not-found") return result
      await refetch()
      toast.success(`Formula ${result.formula.code} updated`)
      return result
    },
    [formula, refetch],
  )

  /**
   * Saves ONLY the lab notebook, for the detail page's inline Notes card. The
   * update endpoint takes the whole attribute set, so the other seven fields are
   * resent from the loaded formula unchanged; the backend writes an
   * ATTRIBUTE_MODIFIED entry per field that actually changed, so an unchanged
   * field produces no audit noise.
   *
   * Returns false when the write was refused or the formula was gone, which the
   * card uses to keep the user's typed draft.
   *
   * The card edits no field `save` can attribute a refusal to, so it toasts the
   * refusal itself rather than leaving one silent: `save` deliberately stays
   * quiet on a `code` refusal for the edit dialog's benefit, and this caller has
   * no `code` field to hang that message under.
   */
  const saveNotes = React.useCallback(
    async (notes: string): Promise<boolean> => {
      if (!formula) return false
      const result = await save({
        code: formula.code,
        externalCode: formula.externalCode,
        name: formula.name,
        industrialSiteId: formula.industrialSiteId,
        formulatorId: formula.formulatorId,
        versionReason: formula.versionReason,
        notes,
        isPremix: formula.isPremix,
      })
      if (result.outcome === "refused" && result.field === "code") toast.error(result.message)
      return result.outcome === "updated"
    },
    [formula, save],
  )

  const changeStatus = React.useCallback(
    async (to: FormulaStatus, reason: string | null) => {
      if (!formula) return
      const updated = await changeFormulaStatus(formula.id, to, reason)
      if (updated) {
        await refetch()
        toast.success("Status updated")
      }
    },
    [formula, refetch],
  )

  const unlock = React.useCallback(
    async (reason: string) => {
      if (!formula) return
      const updated = await unlockFormulaComposition(formula.id, reason)
      if (updated) {
        await refetch()
        toast.success("Composition unlocked — status reverted to Development")
      }
    },
    [formula, refetch],
  )

  /**
   * The acting user is resolved from the JWT server-side, so no actor is passed.
   * A duplicate code is returned rather than toasted, so the creation dialog can
   * render it on the `code` field.
   */
  const create = React.useCallback(
    async (input: CreateFormulaInput): Promise<CreateFormulaResult> => {
      const result = await createFormula(input)
      if (result.outcome === "created") toast.success(`Formula ${result.formula.code} created`)
      return result
    },
    [],
  )

  return {
    formula,
    variant,
    project,
    formulator,
    site,
    variants,
    sites,
    teamMembers,
    statuses,
    auditEvents,
    auditTotal,
    auditPage,
    auditPageSize,
    setAuditPage,
    setAuditPageSize,
    daughters,
    projects,
    currentFormulatorId,
    locked,
    transitions,
    activeSibling,
    loading,
    error,
    notFound,
    save,
    saveNotes,
    changeStatus,
    unlock,
    create,
    loadProjects,
    addVariant,
    refetch,
    refreshPremixUsage,
  }
}
