// src/domains/formulation/features/formulas/description/hooks/use-formula-procedures.ts
"use client"

import * as React from "react"
import { toast } from "sonner"
import {
  getFormulaProcedures,
  renameFormulaPhase,
  saveGeneralProcedure,
  saveLineInstruction,
  savePhaseProcedure,
} from "../../api/formula-procedures"
import type { FormulaComposition, FormulaProcedures } from "../../types"

const EMPTY_PROCEDURES: FormulaProcedures = {
  formulaId: "",
  general: "",
  byPhaseId: {},
  byLineId: {},
}

export interface UseFormulaProceduresResult {
  /**
   * AC1's general procedure. The per-phase and per-line texts are read through
   * the four readers below rather than exposed as maps: every surface wants ONE
   * phase's or ONE line's text, and a reader keeps the `""` default in one
   * place.
   */
  general: string
  loading: boolean
  error: Error | null
  /**
   * Resolves FALSE when the write was refused or failed — the inline editor then
   * keeps the typed draft and stays in edit mode, the `useFormulaNotesEdit`
   * contract the Notes card already relies on.
   */
  saveGeneral: (text: string) => Promise<boolean>
  savePhase: (phaseId: string, text: string) => Promise<boolean>
  saveLine: (lineId: string, text: string) => Promise<boolean>
  /**
   * Resolves the refusal's message (AC7), or null when the phase was renamed.
   *
   * On a rename it hands the composition the PATCH answered with to
   * `onPhaseRenamed` before resolving, so the new label is on the grid's lines
   * by the time the header's input closes. There is no local label state here:
   * see `onPhaseRenamed` on the hook itself.
   */
  renamePhase: (phaseId: string, label: string) => Promise<string | null>
  phaseProcedure: (phaseId: string) => string
  lineInstruction: (lineId: string) => string
  hasPhaseProcedure: (phaseId: string) => boolean
  hasLineInstruction: (lineId: string) => boolean
  openGeneral: boolean
  setOpenGeneral: (open: boolean) => void
  isPhaseOpen: (phaseId: string) => boolean
  togglePhaseOpen: (phaseId: string) => void
  isLineOpen: (lineId: string) => boolean
  toggleLineOpen: (lineId: string) => void
  isPhaseCollapsed: (phaseId: string) => boolean
  togglePhaseCollapsed: (phaseId: string) => void
  /** AC5 — the general procedure, every phase procedure WITH text, and every phase. */
  expandAll: () => void
  /** AC5 — the general procedure and every phase procedure area. */
  collapseAll: () => void
}

/**
 * Owns MP-723's three operating procedures and the AC6 phase rename for one
 * formula: the data, the writes, the readers the Composition surfaces render
 * from, and the open / collapsed view state.
 *
 * A SIBLING of `useFormulaComposition`, deliberately NOT an extension of it: the
 * procedures are keyed on the phase id and the line id, and nothing about them
 * belongs in the grid's state owner.
 *
 * THE RENAME IS THE ONE PLACE THE TWO MEET, through `onPhaseRenamed`. A rename
 * answers with the composition, because it rewrites `FormulaLine.phase` on every
 * line of the phase, and the page passes `useFormulaComposition.adoptComposition`
 * here so that answer lands in the hook that owns the lines. This hook holds NO
 * label state of its own: it did while the api was mocked (a `renamedLabels`
 * overlay the surfaces rendered through a `phaseLabel` reader), and against the
 * real backend that overlay was a stale label waiting to be resent by the next
 * full-replacement line write — which recreated the old phase and deleted the
 * renamed one together with its operating procedure.
 *
 * IT IS CALLED BY THE DETAIL PAGE, like the composition controller and for the
 * same reason: Radix unmounts an inactive tab's content, so a hook inside the
 * Composition tab would reload on every return from History and throw away every
 * open area and collapsed phase. Its whole return value travels down as ONE prop.
 *
 * IT IS THE SINGLE TOAST SURFACE for procedure failures, exactly as the
 * composition hook is for the composition, so the components stay dumb about
 * errors. `locked` only words a refusal: the refusal itself is the api layer's
 * today (it reads the formula's served `locksComposition`) and the server's after
 * the flip.
 *
 * NOTHING HERE IS PERSISTED — no `localStorage`, no URL param. The open areas
 * and the collapsed phases are plain React state, so a reload resets them (AC4,
 * AC10), the same product decision as the grid's read/edit mode.
 *
 * `onPhaseRenamed` receives the composition a successful rename answered with.
 * It is required rather than optional: a caller that drops it would leave the
 * grid holding the pre-rename label, which is the data-loss path above.
 */
export function useFormulaProcedures(
  formulaId: string,
  locked: boolean,
  onPhaseRenamed: (composition: FormulaComposition) => void | Promise<void>,
): UseFormulaProceduresResult {
  const [procedures, setProcedures] = React.useState<FormulaProcedures>(EMPTY_PROCEDURES)
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)

  const [openGeneral, setOpenGeneral] = React.useState(false)
  const [openPhaseIds, setOpenPhaseIds] = React.useState<ReadonlySet<string>>(new Set())
  const [openLineIds, setOpenLineIds] = React.useState<ReadonlySet<string>>(new Set())
  const [collapsedPhaseIds, setCollapsedPhaseIds] = React.useState<ReadonlySet<string>>(
    new Set(),
  )

  /** Identifies the newest load, so a superseded read never writes to state. */
  const loadIdRef = React.useRef(0)

  const refetch = React.useCallback(async () => {
    const runId = (loadIdRef.current += 1)
    if (formulaId.length === 0) {
      setLoading(false)
      return
    }
    setLoading(true)
    try {
      const loaded = await getFormulaProcedures(formulaId)
      if (loadIdRef.current !== runId) return
      setProcedures(loaded)
      setError(null)
    } catch (e: unknown) {
      if (loadIdRef.current !== runId) return
      // A procedures read that failed must not break the grid: every surface
      // renders "Not set" and the composition stays fully usable.
      setError(e instanceof Error ? e : new Error("Could not load the operating procedures"))
    } finally {
      if (loadIdRef.current === runId) setLoading(false)
    }
  }, [formulaId])

  React.useEffect(() => {
    void refetch()
    // Superseding the run id on cleanup is the same guard the composition hook
    // uses: a read started by an unmounted or re-run effect never writes state.
    return () => {
      loadIdRef.current += 1
    }
  }, [refetch])

  /**
   * What a refused write says. The RULE is the api's (and the server's after the
   * flip); only the WORDING is here, because the hook is the toast surface and
   * the lock is the one refusal a formulator can act on.
   */
  const refusalMessage = locked
    ? "The composition is locked, so its operating procedures cannot be modified."
    : "Could not save the operating procedure."

  const saveGeneral = React.useCallback(
    async (text: string): Promise<boolean> => {
      try {
        if (!(await saveGeneralProcedure(formulaId, text))) {
          toast.error(refusalMessage)
          return false
        }
        setProcedures((current) => ({ ...current, general: text }))
        toast.success("Operating procedure saved")
        return true
      } catch {
        toast.error(refusalMessage)
        return false
      }
    },
    [formulaId, refusalMessage],
  )

  const savePhase = React.useCallback(
    async (phaseId: string, text: string): Promise<boolean> => {
      try {
        if (!(await savePhaseProcedure(formulaId, phaseId, text))) {
          toast.error(refusalMessage)
          return false
        }
        setProcedures((current) => ({
          ...current,
          byPhaseId: { ...current.byPhaseId, [phaseId]: text },
        }))
        toast.success("Phase procedure saved")
        return true
      } catch {
        toast.error(refusalMessage)
        return false
      }
    },
    [formulaId, refusalMessage],
  )

  const saveLine = React.useCallback(
    async (lineId: string, text: string): Promise<boolean> => {
      try {
        if (!(await saveLineInstruction(formulaId, lineId, text))) {
          toast.error(refusalMessage)
          return false
        }
        setProcedures((current) => ({
          ...current,
          byLineId: { ...current.byLineId, [lineId]: text },
        }))
        toast.success("Line instruction saved")
        return true
      } catch {
        toast.error(refusalMessage)
        return false
      }
    },
    [formulaId, refusalMessage],
  )

  const renamePhase = React.useCallback(
    async (phaseId: string, label: string): Promise<string | null> => {
      try {
        const result = await renameFormulaPhase(formulaId, phaseId, label)
        // AC7: a refusal is reported back to the header row, which keeps its
        // input open with the reason beside it. Nothing was written.
        if (result.outcome === "refused") return result.message
        // The SERVER's labels, not the typed ones: it trims, and it is the one
        // that decides what every line of this phase now reads. Awaited before
        // resolving, so the header's input never closes over a grid that still
        // shows the old name.
        await onPhaseRenamed(result.composition)
        return null
      } catch {
        return "Could not rename the phase."
      }
    },
    [formulaId, onPhaseRenamed],
  )

  const phaseProcedure = React.useCallback(
    (phaseId: string) => procedures.byPhaseId[phaseId] ?? "",
    [procedures],
  )
  const lineInstruction = React.useCallback(
    (lineId: string) => procedures.byLineId[lineId] ?? "",
    [procedures],
  )
  const hasPhaseProcedure = React.useCallback(
    (phaseId: string) => phaseProcedure(phaseId).trim().length > 0,
    [phaseProcedure],
  )
  const hasLineInstruction = React.useCallback(
    (lineId: string) => lineInstruction(lineId).trim().length > 0,
    [lineInstruction],
  )

  const isPhaseOpen = React.useCallback((id: string) => openPhaseIds.has(id), [openPhaseIds])
  const isLineOpen = React.useCallback((id: string) => openLineIds.has(id), [openLineIds])
  const isPhaseCollapsed = React.useCallback(
    (id: string) => collapsedPhaseIds.has(id),
    [collapsedPhaseIds],
  )

  const togglePhaseOpen = React.useCallback((id: string) => {
    setOpenPhaseIds((current) => toggled(current, id))
  }, [])
  const toggleLineOpen = React.useCallback((id: string) => {
    setOpenLineIds((current) => toggled(current, id))
  }, [])
  const togglePhaseCollapsed = React.useCallback((id: string) => {
    setCollapsedPhaseIds((current) => toggled(current, id))
  }, [])

  const expandAll = React.useCallback(() => {
    setOpenGeneral(true)
    // Only the phases that HAVE something to show: opening an empty area would
    // add a row of chrome per phase and say nothing (AC5).
    setOpenPhaseIds(
      new Set(
        Object.entries(procedures.byPhaseId)
          .filter(([, text]) => text.trim().length > 0)
          .map(([phaseId]) => phaseId),
      ),
    )
    // "and every phase" (AC5): no phase stays collapsed.
    setCollapsedPhaseIds(new Set())
  }, [procedures])

  const collapseAll = React.useCallback(() => {
    setOpenGeneral(false)
    setOpenPhaseIds(new Set())
    setOpenLineIds(new Set())
  }, [])

  return {
    general: procedures.general,
    loading,
    error,
    saveGeneral,
    savePhase,
    saveLine,
    renamePhase,
    phaseProcedure,
    lineInstruction,
    hasPhaseProcedure,
    hasLineInstruction,
    openGeneral,
    setOpenGeneral,
    isPhaseOpen,
    togglePhaseOpen,
    isLineOpen,
    toggleLineOpen,
    isPhaseCollapsed,
    togglePhaseCollapsed,
    expandAll,
    collapseAll,
  }
}

/** One membership flipped, as a NEW set — state is never mutated in place. */
function toggled(current: ReadonlySet<string>, id: string): ReadonlySet<string> {
  const next = new Set(current)
  if (next.has(id)) next.delete(id)
  else next.add(id)
  return next
}
