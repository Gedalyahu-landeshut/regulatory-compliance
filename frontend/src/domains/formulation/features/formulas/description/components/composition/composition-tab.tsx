// src/domains/formulation/features/formulas/description/components/composition/composition-tab.tsx
"use client"

import * as React from "react"
import { Check, ChevronsDownUp, Lock, Pencil, RotateCcw } from "lucide-react"
import { toast } from "sonner"
import { RawMaterialSearchModal } from "@/domains/raw-materials/components"
import type { RawMaterial } from "@/domains/raw-materials/models"
import { ColumnVisibilityControl, type ColumnConfig } from "@/shared/components"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import { ErrorState } from "@/shared/components/states"
import { Button } from "@/shared/ui/button"
import { Skeleton } from "@/shared/ui/skeleton"
import { cn } from "@/shared/lib/utils"
import { CompositionFooter } from "./composition-footer"
import { CompositionGrid } from "./composition-grid"
import { PhaseDeleteWarningDialog } from "./phase-delete-warning-dialog"
import { OperatingProcedureCard } from "../procedures/operating-procedure-card"
import { NotIncludedLevelDialog } from "./not-included-level-dialog"
import { RAW_MATERIAL_PANEL_EXIT_TIMEOUT_MS, RawMaterialPanel } from "./raw-material-panel"
import { FormulaSidePanel } from "./formula-panel"
import {
  cellId,
  focusCell,
  rawMaterialTriggerId,
  visibleCompositionCell,
} from "./composition-cells"
import type { CompositionCell } from "./composition-cells"
import {
  dropPosition,
  isPremixLine,
  moveGroupOrder,
  moveRowOrder,
} from "../../../lib/composition-math"
import { premixLineWarningCause } from "../../../lib/premix-rules"
import type { PremixLineWarningCause } from "../../../lib/premix-rules"
import { COMPOSITION_COLUMNS } from "../../../lib/composition-columns"
import { useCompositionColumnVisibility } from "../../hooks/use-composition-column-visibility"
import { useCompositionColumnWidths } from "../../hooks/use-composition-column-widths"
import { useInciNameType } from "../../hooks/use-inci-name-type"
import { usePremixExpansion } from "../../hooks/use-premix-expansion"
import type { UseFormulaCompositionResult } from "../../hooks/use-formula-composition"
import type { UseFormulaProceduresResult } from "../../hooks/use-formula-procedures"
import type {
  CompositionCandidate,
  CompositionSidePanelSelection,
  FormulaLine,
  FormulaStatusRef,
  SelectedFormula,
  SelectedRawMaterial,
} from "../../../types"

/**
 * The grid's editing mode (MP-690 follow-up). The composition OPENS in `"read"`
 * and only becomes editable when the formulator asks for it, because every cell
 * edit is an immediate `PUT`/`PATCH` on the real composition.
 *
 * It is the SECOND of the two independent sources of read-only rendering; the
 * first is the §4.4 status lock. See `CompositionTabProps#locked` below.
 *
 * It is OWNED BY `FormulaDescriptionTabs` and arrives here as a prop, because
 * Radix unmounts an inactive tab's content — see `CompositionTabProps#mode`.
 */
export type CompositionMode = "read" | "edit"

/**
 * The DOM id of the note beside the mode toggle, which the toggle points at
 * with `aria-describedby` so its state is explained rather than just dimmed.
 */
const MODE_NOTE_ID = "composition-mode-note"

interface CompositionTabProps {
  composition: UseFormulaCompositionResult
  /**
   * MP-723's operating procedures (general / per phase / per line), the phase
   * rename and the open / collapsed view state, owned by the page.
   *
   * A SIBLING controller, not part of `composition`: the procedures are served
   * by their own endpoints (`api/formula-procedures.ts`). Everything it
   * renders follows the SAME `readOnly` boolean derived below — it adds no
   * read-only source of its own.
   */
  procedures: UseFormulaProceduresResult
  /**
   * §4.4 composition lock, read from the formula's served `locksComposition`.
   *
   * NOT the same thing as the `readOnly` this component derives below, and the
   * difference is deliberate. `locked` is a STATUS fact about the formula: it
   * is what the lock banner reports and what makes the Edit toggle unavailable.
   * Read mode is a per-view choice by the same user, which must never be
   * reported as a lock. Only `readOnly` — `locked || mode === "read"` — reaches
   * the grid and the footer.
   */
  locked: boolean
  /**
   * Read mode vs edit mode, LIFTED to `FormulaDescriptionTabs`.
   *
   * It is not this component's state, and that is load-bearing: Radix unmounts
   * an inactive `TabsContent`, so a trip to History and back remounts this
   * component — state held here was silently reset to `"read"`, discarding the
   * formulator's switch to Edit mid-session. The tabs component outlives the
   * switch, so the choice survives it there.
   *
   * STILL NOT PERSISTED, by product decision: the owner initialises it to
   * `"read"` on every page load, with no URL param and no `localStorage` key.
   * Lifting it only has to outlive a tab switch within one page view.
   */
  mode: CompositionMode
  /** Reports the mode toggle's choice to the owner above. */
  onModeChange: (mode: CompositionMode) => void
  /**
   * What the ONE side-panel slot is OPEN on — a raw material, a formula (MP-691
   * AC14) — or null when it is closed.
   *
   * It is the selection, not "whatever is on screen": a panel playing its exit
   * is already null here and is rendered from this component's own
   * `exitingSelection` for those last ~180ms. LIFTED to
   * `FormulaDescriptionPage` for the same reason `mode` is lifted one level:
   * Radix unmounts an inactive `TabsContent`, so Composition → History →
   * Composition would otherwise close the panel and throw away everything it
   * had loaded — and the page is also what reserves the drawer's width.
   *
   * ONE UNION RATHER THAN TWO SELECTIONS: opening either panel closes the
   * other, which is what makes one slot, one drawer and one reserved width
   * correct.
   *
   * NOT PERSISTED — no `?param`, no `localStorage` — the same product decision
   * as `mode`: the grid opens with no panel on every page load.
   */
  selection: CompositionSidePanelSelection
  /** Opens the slot on a material or a formula, or closes it with `null`. */
  onSelectionChange: (selection: CompositionSidePanelSelection) => void
  /**
   * The loaded status reference rows, for the formula panel's status pill
   * (`FormulaStatusBadge` renders label and colour from them, never from a
   * hardcoded class — the colour is admin-managed runtime data).
   */
  statuses: readonly FormulaStatusRef[]
  /**
   * The CODE of the formula's industrial site, which the advanced-search modal
   * opens pre-filtered to. Null when the site is not resolved — the modal then
   * opens unfiltered, which is its behaviour everywhere else.
   */
  siteCode: string | null
  /**
   * Whether the FORMULA BEING EDITED is itself a pre-mix (MP-691 §5.3).
   *
   * The ONE thing that decides whether ticking "Not included" asks where the
   * exclusion applies: on a pre-mix the question has two real answers and is
   * mandatory, on any other formula it has none and is not asked (AC11).
   */
  isPremix: boolean
}

/**
 * The Composition tab: the grid, its footer, the delete confirmation, the
 * advanced-search modal, and all of the grid's focus management.
 *
 * Focus is placed here rather than inside the rows because every placement
 * crosses a React commit — the cell to focus after creating or removing a row
 * does not exist when the decision is made. A pending target is recorded and
 * applied once the new rows have rendered.
 */
export function CompositionTab({
  composition, procedures, locked, mode, onModeChange,
  selection, onSelectionChange, statuses, siteCode, isPremix,
}: CompositionTabProps) {
  const {
    lines: rows,
    groups,
    siteDataById,
    industrialSiteId,
    referenceWeightG,
    summary,
    cost,
    premixTreeById,
    premixPriceByLineId,
    premixTotalByLineId,
    premixTreeRefreshes,
    loading,
    error,
    refetch,
    addLine,
    updateLine,
    moveLine,
    removeLine,
    reorderLines,
    setReferenceWeight,
    searchCandidates,
    loadLotOptions,
  } = composition

  /**
   * The ONE boolean every child renders from.
   *
   * TWO INDEPENDENT SOURCES OF READ-ONLY, collapsed here and nowhere else:
   * the §4.4 status lock (`locked`, a fact about the formula) and the `mode`
   * prop (a choice by this user, in this view). `readOnly` is what the grid and
   * the footer render from; `locked` keeps its own two jobs — the lock banner's
   * message and the Edit toggle's availability — so neither can be mistaken for
   * the other.
   *
   * THE MODE IS NOT PERSISTED, by product decision: the PO asked for "the grid
   * opens in Read mode", explicitly NOT for "remember the last mode per user".
   * Its owner holds it as plain state initialised to `"read"`, with no URL
   * param and no `localStorage` key — unlike the INCI name type and the column
   * widths below, which ARE persisted display preferences. Do not "improve"
   * this by storing it; opening read-only is the safeguard, and a remembered
   * edit mode would defeat it.
   */
  const readOnly = locked || mode === "read"

  /**
   * The note beside the mode toggle, or null when there is nothing to say.
   *
   * TWO of the three states carry one. A LOCKED formula must: the toggle is
   * disabled, and the shared `Button` carries `disabled:pointer-events-none`,
   * so a native tooltip would never be shown and this note is the only place
   * the reason can appear — which is why `aria-describedby` points at it.
   * EDIT mode must: nothing else tells the formulator their keystrokes are
   * already saved.
   *
   * PLAIN READ MODE CARRIES NONE (PO, 2026-10-14). It used to read "The
   * composition is read-only. Switch to editing to change it.", which only
   * restated the button sitting next to it — every cell is already rendered as
   * text rather than an input, and the button is labelled `Edit composition`.
   *
   * The `<p>` is not rendered at all in that state rather than rendered empty,
   * and the toggle drops its `aria-describedby` with it: an `aria-describedby`
   * resolving to an empty element announces nothing while still promising a
   * description.
   */
  const modeNote: string | null = locked
    ? "Locked by this formula's status — a Lab Director must unlock the composition before it can be edited."
    : readOnly
      ? null
      : "Every cell is saved as soon as you leave it — there is no separate Save."

  /**
   * The INCI column's name selector (AC18).
   *
   * Held HERE and not on the detail page, unlike `useFormulaComposition`:
   * nothing outside this grid reads the chosen name type, so there is no reason
   * to lift it — and the choice survives the unmount anyway, in `localStorage`.
   */
  const inciNameType = useInciNameType()

  /**
   * The grid's column widths (defaults + the user's drags), held here for the
   * same reason as the name selector above: it is a display preference nothing
   * outside the grid reads, and it persists in `localStorage` rather than in this
   * state, so Radix unmounting the tab costs nothing.
   *
   * Its lazy initialiser reads storage, which the server cannot — safe here
   * because the only things that render from the widths are `CompositionGrid`
   * and the `Reset column widths` button on the mode-toggle row below, both of
   * which sit inside the `loading` gate, so the first server render and React's
   * hydration pass both produce the skeleton instead. The hook's own doc records
   * that dependency.
   */
  const columnWidths = useCompositionColumnWidths()

  /**
   * The grid's column widths are reset from the mode-toggle row below, not from
   * inside the grid: the grid used to render its own right-aligned row for this
   * button, which cost a whole band of vertical space above the table for one
   * occasional control. `isCustomised` is false until a column has actually been
   * moved, so nothing is rendered for it on a grid nobody has dragged.
   */
  const { reset: resetColumnWidths, isCustomised: columnWidthsCustomised } = columnWidths

  /**
   * MP-733 — WHICH columns the grid shows, beside the hook that owns how WIDE
   * they are.
   *
   * TWO HOOKS RATHER THAN ONE, and the split is not arbitrary: a width is a
   * number per column written sixty times a second by a drag (hence the
   * debounce); a choice is a boolean per column written once by a click. They
   * also RESET SEPARATELY (PO, 2026-10-14 / 2026-10-24) — the Columns dropdown's
   * Reset restores the column CHOICE, and `Reset column widths` keeps its own
   * button on this same row — so one combined hook would have to offer two
   * resets anyway.
   *
   * Its lazy initialiser reads `localStorage` for the same reason, and with the
   * same safety, as the widths hook's: everything that renders from it sits
   * inside the `loading` gate below, so the first server render and React's
   * hydration pass both produce the skeleton — which draws the DEFAULT columns.
   */
  const columnVisibility = useCompositionColumnVisibility()

  /**
   * The Columns dropdown's two lists, built from the ONE column table so that a
   * column renamed there is renamed in the dropdown (AC1 — "lists every
   * column"). The hideable ones carry a live checkbox; the four always-shown
   * ones are listed checked and disabled (AC2), which states the rule rather
   * than leaving it to be inferred from their absence.
   *
   * `[]` dependencies on purpose: `COMPOSITION_COLUMNS` is a module constant.
   */
  const hideableColumnConfigs: ColumnConfig[] = React.useMemo(
    () =>
      COMPOSITION_COLUMNS.filter((column) => column.hideable).map((column) => ({
        id: column.id,
        label: column.label,
      })),
    [],
  )
  const lockedColumnConfigs: ColumnConfig[] = React.useMemo(
    () =>
      COMPOSITION_COLUMNS.filter((column) => !column.hideable).map((column) => ({
        id: column.id,
        label: column.label,
      })),
    [],
  )

  /**
   * Which pre-mix (+) details are open (MP-691 §5.2).
   *
   * Held here for the same reason as the two above: it is display state nothing
   * outside the grid reads, and the composition hook is the owner of the DATA.
   */
  const premixExpansion = usePremixExpansion()

  /**
   * Every pre-mix tree is re-resolved when the formula's industrial site changes
   * (AC3), so the open paths refer to figures that no longer exist. Collapsing
   * them is synchronising display state with that reload, which is what an
   * effect is for.
   */
  const { collapseAll } = premixExpansion
  React.useEffect(() => {
    collapseAll()
  }, [industrialSiteId, collapseAll])

  const [pendingDelete, setPendingDelete] = React.useState<FormulaLine | null>(null)

  /**
   * AC8 — the phase an action is about to delete, or null when none is.
   *
   * A phase disappears when the action removes the LAST line of a phase that
   * HAS an operating procedure: the server deletes an emptied phase, and the
   * procedure goes with it. Derived from the groups and the procedures
   * controller when it is asked, never stored — a stored copy could disagree
   * with the grid by a render.
   *
   * `nextPhaseLabel` is the label the line is moving TO (null for a deletion):
   * a "change" that lands on the same label loses nothing.
   */
  const phaseLostBy = (rowId: string, nextPhaseLabel: string | null): string | null => {
    const group = groups.find((g) => g.rows.some((r) => r.id === rowId))
    if (!group || group.rows.length !== 1) return null
    // The served label is the only label: a rename adopts the composition it is
    // answered with, so this group already carries the new name (MP-723 AC6).
    const label = group.phase
    // The no-phase group is not a phase and has no procedure (AC2).
    if (label.trim().length === 0) return null
    if (!procedures.hasPhaseProcedure(group.phaseId)) return null
    if (nextPhaseLabel !== null && nextPhaseLabel.trim() === label.trim()) return null
    return label
  }

  /**
   * The warning the shared delete dialog shows (AC8, path a): today's sentence,
   * plus the phase's fate when this row is the last line of a phase that has a
   * procedure. ONE dialog for the gesture — the row delete is not routed through
   * `PhaseDeleteWarningDialog` as well.
   */
  const deleteWarning = (() => {
    const base = "The row is removed from the composition and the total is recalculated."
    if (pendingDelete === null) return base
    const label = phaseLostBy(pendingDelete.id, null)
    if (label === null) return base
    return `${base} It is the last line of phase ${label}, so that phase is deleted — and its operating procedure is deleted with it.`
  })()

  /**
   * The AC8 confirmation for the two paths that are not deletions — a Phase cell
   * change and a drag into another phase — and the resolver of the promise the
   * caller is waiting on.
   *
   * The resolver is a REF because nothing renders from it; the dialog's content
   * is state because everything about it does. Every exit from the dialog
   * settles the promise, so a gesture can never be left pending.
   */
  const [phaseWarning, setPhaseWarning] = React.useState<{
    phaseLabel: string
    action: string
  } | null>(null)
  const phaseWarningResolveRef = React.useRef<((confirmed: boolean) => void) | null>(null)

  const askPhaseWarning = (phaseLabel: string, action: string): Promise<boolean> =>
    new Promise<boolean>((resolve) => {
      phaseWarningResolveRef.current = resolve
      setPhaseWarning({ phaseLabel, action })
    })

  const settlePhaseWarning = (confirmed: boolean) => {
    const resolve = phaseWarningResolveRef.current
    phaseWarningResolveRef.current = null
    setPhaseWarning(null)
    resolve?.(confirmed)
  }

  /**
   * A row's Phase cell is about to be committed (AC8, path b). Resolves TRUE
   * when the write may proceed — either nothing is lost, or the user confirmed
   * losing the phase and its procedure — and FALSE when they cancelled, which
   * puts the cell back and writes nothing.
   */
  const handleConfirmPhaseChange = async (rowId: string, nextPhase: string): Promise<boolean> => {
    const label = phaseLostBy(rowId, nextPhase)
    if (label === null) return true
    return await askPhaseWarning(label, "Changing this line's phase")
  }

  /**
   * The row whose "Not included" checkbox is waiting on §5.3's level question.
   * Nothing is written while it waits, so Cancel leaves the box unticked (AC11).
   */
  const [notIncludedRowId, setNotIncludedRowId] = React.useState<string | null>(null)
  /** The row whose Raw Material cell opened the advanced-search modal. */
  const [advancedSearchRowId, setAdvancedSearchRowId] = React.useState<string | null>(null)
  /**
   * The cell a completed mutation wants focused.
   *
   * STATE, not a ref, and that is load-bearing. A mutation resolves *after* its
   * rows have been committed, so a ref set at that point would never be read
   * again — nothing would re-render to run the effect. Setting state always
   * schedules the render that runs it, and because the rows were set first,
   * the target cell is in the DOM by the time it does.
   */
  const [focusTarget, setFocusTarget] = React.useState<
    { rowId: string; cell: CompositionCell } | null
  >(null)

  // Moving the browser's focus to match freshly rendered rows is synchronising
  // with something outside React, which is what an effect is for.
  React.useEffect(() => {
    if (!focusTarget) return
    focusCell(focusTarget.rowId, focusTarget.cell)
    setFocusTarget(null)
  }, [focusTarget])

  /**
   * The cell a placement BELOW asks for, mapped to one that is really on screen
   * (MP-733).
   *
   * EVERY PLACEMENT IN THIS COMPONENT GOES THROUGH IT, here and in
   * `handleAdvanceFromPercent`'s immediate move. Four of them aim at the Phase
   * cell, and Phase is hideable: `focusCell` does nothing when its input is
   * absent, so a hidden Phase column used to swallow Enter and Tab in the %
   * cell — whose handler has already called `preventDefault`, leaving the
   * formulator stuck in it — and left a created or deleted row's cursor nowhere.
   * `visibleCompositionCell` walks the documented order (Phase → Raw material →
   * RM code → % → Lot) to the first editable cell the TARGET ROW renders.
   *
   * WHICH ROW IT AIMS AT IS PART OF THE QUESTION, hence the second argument.
   * A pre-mix line renders neither a Raw material nor an RM code input
   * (MP-691), so "Raw material is visible" is not enough to promise a landing
   * cell: Phase hidden plus a pre-mix target resolved to `rm` and moved the
   * cursor nowhere, which is the same keyboard trap over again. The parameter is
   * REQUIRED so that a placement added later cannot leave the fact out; `%` is
   * the cell every row renders in edit mode, so one always exists.
   */
  const resolveFocusCell = (
    cell: CompositionCell,
    targetIsPremixLine: boolean,
  ): CompositionCell =>
    visibleCompositionCell(cell, columnVisibility.isVisible, targetIsPremixLine)

  const requestFocus = (rowId: string, cell: CompositionCell, targetIsPremixLine: boolean) => {
    setFocusTarget({ rowId, cell: resolveFocusCell(cell, targetIsPremixLine) })
  }

  /**
   * The DOM ID of the element that opened the side panel, so focus can go back
   * to it when the panel closes.
   *
   * AN ELEMENT ID RATHER THAN A ROW ID SINCE MP-691: the read-mode Raw material
   * cell is no longer the only trigger — a pre-mix line's code cell and a
   * nested pre-mix's name in the (+) detail open the FORMULA panel (AC14), and
   * each hands its own id up with the selection. The raw-material path still
   * stores exactly `rawMaterialTriggerId(rowId)`, so its behaviour is unchanged.
   *
   * A REF, not state: nothing renders from it. It is deliberately not part of
   * the lifted selection either — a trip to History unmounts this component and
   * the whole grid with it, so there is no trigger to return focus to on the way
   * back, and the ref being empty is exactly the right answer in that case.
   *
   * IT IS DROPPED WHENEVER THE SLOT IS RE-TARGETED FROM OUTSIDE THIS COMPONENT
   * (the effect below). The §4.5 alert and the unlock dialog set the selection
   * on the PAGE, never through the two handlers here, so a ref left over from
   * an in-grid trigger would survive into a panel it did not open and Escape
   * would send focus back to a code chip the reader never clicked. Empty is the
   * right answer there, exactly as it is for a panel opened from the alert with
   * nothing opened in the grid first.
   */
  const panelOpenerIdRef = React.useRef<string | null>(null)

  /**
   * WHAT THE SLOT IS SHOWING, as one comparable string — the same identity the
   * panel's `key` is built from (kind + subject id), so "a different panel" means
   * the same thing to focus return as it does to React.
   */
  const selectionIdentity =
    selection === null
      ? null
      : selection.kind === "raw-material"
        ? `raw-material:${selection.material.id}`
        : `formula:${selection.formula.id}`
  /** The identity the opener above belongs to, so a re-target can be detected. */
  const panelOpenerSelectionRef = React.useRef<string | null>(null)

  // Keeping a REF in step with a prop owned two levels up is synchronising with
  // something outside this component, which is what an effect is for. The two
  // open handlers below record both values before calling `onSelectionChange`,
  // so their own re-render finds them already equal and changes nothing; a
  // selection set anywhere else lands here as a mismatch and clears the opener.
  React.useEffect(() => {
    if (panelOpenerSelectionRef.current === selectionIdentity) return
    panelOpenerSelectionRef.current = selectionIdentity
    panelOpenerIdRef.current = null
  }, [selectionIdentity])

  /**
   * The selection the side panel is ANIMATING OUT with, or null.
   *
   * THIS IS WHAT GIVES THE DRAWER AN EXIT. The selection itself is owned by
   * `FormulaDescriptionPage` (see `selection` above) and that ownership is not
   * moved: dropping it is still what "closed" means, and the reserved page
   * width keys on it. But a node removed in the same commit cannot animate, so
   * the selection is kept HERE for the length of the animation and the panel is
   * rendered from `selection ?? exitingSelection` — present, inert, and on its
   * way out.
   *
   * It is never set while another subject is open: opening a different one goes
   * nowhere near `beginPanelExit`, and the `key` below makes that a fresh panel
   * that plays the ENTRANCE, not an exit followed by an entrance — including a
   * switch from a raw material to a formula, which is why the kind is part of
   * that key.
   */
  const [exitingSelection, setExitingSelection] =
    React.useState<CompositionSidePanelSelection>(null)

  /**
   * THE DEADLINE THAT GUARANTEES THE PANEL GOES AWAY.
   *
   * `animationend` is the fast path and nothing more: it never fires under
   * `prefers-reduced-motion` (the animation classes are behind `motion-safe:`,
   * so no animation runs at all), and a user agent that refuses the animation
   * for any other reason is silent in the same way. This timer clears the
   * state regardless, so the worst case is a drawer that disappears without
   * sliding — never one that stays on screen for ever.
   *
   * Owned by the EFFECT rather than by a ref written in the close handler, so
   * React cleans it up on its own: `animationend` landing first sets
   * `exitingSelection` to null, which re-runs this and clears the pending
   * timeout, and an unmount mid-exit clears it too. Re-running on a new exit
   * restarts the window, which is what a new exit wants. A timer is outside
   * React, which is what this effect is synchronising with.
   *
   * ONE DEADLINE FOR BOTH PANELS. They play the same exit, for the same
   * `RAW_MATERIAL_PANEL_EXIT_MS` — both roots take that figure from the one
   * `PANEL_EXIT_DURATION_STYLE` — so this deadline keeps the name of the file
   * that declares them rather than being copied under a second name that would
   * then have to be kept in step with it.
   */
  React.useEffect(() => {
    if (exitingSelection === null) return
    const timer = window.setTimeout(
      () => setExitingSelection(null),
      RAW_MATERIAL_PANEL_EXIT_TIMEOUT_MS,
    )
    return () => window.clearTimeout(timer)
  }, [exitingSelection])

  /** The panel's exit has finished, so its node can go. */
  const finishPanelExit = () => setExitingSelection(null)

  /**
   * Drops the selection and hands it to the exit above, which is what every
   * close goes through — the X button, Escape, and switching to Edit mode.
   */
  const beginPanelExit = () => {
    if (selection === null) return
    setExitingSelection(selection)
    onSelectionChange(null)
  }

  const handleOpenRawMaterial = (rowId: string, material: SelectedRawMaterial) => {
    panelOpenerIdRef.current = rawMaterialTriggerId(rowId)
    panelOpenerSelectionRef.current = `raw-material:${material.id}`
    onSelectionChange({ kind: "raw-material", material })
  }

  /**
   * A formula named in the GRID was clicked (MP-691 AC14) — a pre-mix line's
   * code cell, or a nested pre-mix's name in the (+) detail.
   *
   * The trigger hands its OWN DOM id up, so focus returns to exactly the element
   * that opened the panel wherever it sits, without this component having to
   * know how either trigger builds its id.
   *
   * Opening this REPLACES an open raw-material panel, because the two share one
   * slot: `onSelectionChange` is given the other variant of the union, and the
   * previous panel's node is replaced rather than animated out — exactly as
   * opening a different raw material already behaves.
   */
  const handleOpenFormula = (triggerId: string, formula: SelectedFormula) => {
    panelOpenerIdRef.current = triggerId
    panelOpenerSelectionRef.current = `formula:${formula.id}`
    onSelectionChange({ kind: "formula", formula })
  }

  /**
   * Starts the panel's exit and puts focus back on the element that opened it —
   * the X button and Escape are both about to leave the accessibility tree
   * (the exiting panel is `aria-hidden` and takes no pointer events), and
   * focus would otherwise fall to `<body>`.
   *
   * `focusCell` is NOT used: it focuses an INPUT and selects its text, and every
   * panel trigger is a button. A trigger that no longer exists — a removed row,
   * a collapsed (+) detail, or a panel opened from the §4.5 alert outside this
   * component — simply gets no focus.
   */
  const handleClosePanel = () => {
    const openerId = panelOpenerIdRef.current
    panelOpenerIdRef.current = null
    beginPanelExit()
    if (openerId === null) return
    const trigger = document.getElementById(openerId)
    if (trigger instanceof HTMLElement) trigger.focus()
  }

  /**
   * A material chosen from the row's own autocomplete.
   *
   * IT REPORTS THE WRITE BACK, and the Raw Material cell needs that as much as
   * every other cell does. Picking a suggestion has already written the
   * candidate's name into the cell's draft, and that draft re-seeds only when
   * `row.commercialName` changes — which a REFUSAL never does. Without the
   * boolean the cell went on naming a material the composition does not hold,
   * beside a code, an INCI list and a quantity all reading "—", until it
   * happened to blur. The server refuses such a write on a locked formula, or
   * for a material it does not accept.
   *
   * Only the id is sent: the commercial name is derived server-side from it,
   * and changing the material clears the line's lot (see `updateFormulaLine`).
   */
  const handleSelectCandidate = async (
    rowId: string,
    candidate: CompositionCandidate,
  ): Promise<boolean> => {
    // EXACTLY ONE REFERENCE PER LINE (AC7): picking a pre-mix clears the raw
    // material and picking a raw material clears the pre-mix, so a line can
    // never hold both. Each patch names BOTH fields for that reason; the hook
    // issues the two writes in the order that keeps them in agreement, and the
    // 5-level and cycle rules can refuse the pre-mix side here (AC6), in which
    // case nothing is written and the cell puts itself back.
    const written =
      candidate.kind === "PREMIX"
        ? await updateLine(rowId, {
            premixFormulaId: candidate.premixFormulaId,
            rawMaterialId: null,
          })
        : await updateLine(rowId, {
            rawMaterialId: candidate.rawMaterialId,
            premixFormulaId: null,
          })
    // Selecting an ingredient continues into the % cell — the next thing typed
    // when writing a line top to bottom. The candidate's kind is what this row
    // has just BECOME, so a pre-mix pick states the target as a pre-mix line
    // rather than reading the row back from a `rows` array the write has not
    // refreshed yet.
    if (written) requestFocus(rowId, "pct", candidate.kind === "PREMIX")
    return written
  }

  /**
   * A phase write has landed on `rowId`.
   *
   * Relabelling a row in place keeps its DOM node — the grid is one flat keyed
   * list, so `row.id` alone is the row's identity — and nothing needs doing. A
   * label that moves the row to a different POSITION relocates its node, which
   * a browser MAY treat as losing focus (Chromium keeps it; blurring on a node
   * move is the older behaviour and the one to be safe against). This is the
   * backstop for that case only: it puts focus back on the Raw Material cell of
   * the same row, which is where both commit paths were heading anyway — Enter
   * places it there, Tab reaches it natively.
   *
   * SO IT ACTS ONLY WHEN FOCUS WAS ACTUALLY LOST, and is a no-op the rest of the
   * time. A commit that resolves while the formulator is already typing in the
   * next cell must not yank focus back and select what they have typed.
   *
   * THE SAME ROW IS STILL A ROW TO ASK ABOUT: a pre-mix line renders no Raw
   * Material input (MP-691), so the backstop would have dropped focus on
   * `<body>` on exactly the lines whose node a relabel moves. A phase commit
   * cannot change what a line REFERENCES, so reading the flag off the current
   * `rows` is accurate here even though the write has just resolved.
   */
  const handlePhaseCommitted = (rowId: string) => {
    const active = document.activeElement
    if (active !== null && active !== document.body) return
    const target = rows.find((r) => r.id === rowId)
    if (!target) return
    requestFocus(rowId, "rm", isPremixLine(target))
  }

  /**
   * True while an `addLine` issued by `handleAdvanceFromPercent` is unresolved.
   *
   * A ref, not state: nothing renders from it, and it has to be readable and
   * writable synchronously within one key event. Focus does not leave the % cell
   * until the new row exists, so the key can repeat for the whole round trip.
   */
  const advanceInFlightRef = React.useRef(false)

  /**
   * Enter or Tab in a % cell. On the last row there is nothing to move to, so a
   * row is created first, carrying this row's phase label so the formulator
   * stays in the same phase. Either way the cursor lands on the first editable
   * cell that row really renders — the Phase cell when it is shown, the Raw
   * material cell when the user has hidden Phase, the % cell when the row is a
   * pre-mix line that renders no Raw material input.
   *
   * THE CREATE IS GUARDED AGAINST ITSELF. Focus stays in the % cell for the
   * whole time the create is in flight, so a second Enter — or simply a held
   * key repeating — would find `rows[index + 1]` still undefined and issue a
   * SECOND `addFormulaLine`: two empty rows for one gesture, and two
   * `requestFocus` calls racing for the cursor.
   */
  const handleAdvanceFromPercent = (rowId: string) => {
    const index = rows.findIndex((r) => r.id === rowId)
    if (index < 0) return
    const next = rows[index + 1]
    if (next) {
      // The row already exists and is on screen, so focus can move immediately
      // — no mutation, and nothing to wait for. Through `resolveFocusCell`, so a
      // hidden Phase column moves to the next row's Raw material cell instead of
      // aiming at an input that is not rendered (this key press has already been
      // `preventDefault`ed by the row, so "nowhere" would mean stuck) — and so
      // that a PRE-MIX next row, which renders no Raw material input at all,
      // takes the cursor to its % cell rather than nowhere.
      focusCell(next.id, resolveFocusCell("phase", isPremixLine(next)))
      return
    }
    if (advanceInFlightRef.current) return
    advanceInFlightRef.current = true
    const phase = rows[index].phase
    void addLine(rowId, phase).then((createdId) => {
      advanceInFlightRef.current = false
      // A line is created empty — no raw material and no pre-mix — so the
      // created row is never a pre-mix line and renders every editable cell.
      if (createdId) requestFocus(createdId, "phase", false)
    })
  }

  const handleAddRow = () => {
    const last = rows[rows.length - 1]
    void addLine(last?.id ?? null, last?.phase ?? "").then((createdId) => {
      // Freshly created, so not a pre-mix line (see `handleAdvanceFromPercent`).
      if (createdId) requestFocus(createdId, "phase", false)
    })
  }

  /**
   * Removes a row and places focus on the next row's first visible editable cell
   * — or the previous row's, when the row removed was the last one.
   *
   * A FAILED REMOVAL KEEPS THE DIALOG OPEN, and that is what the `throw` below
   * is for. `DeleteConfirmationDialog` closes itself by calling `onOpenChange`
   * after `onConfirm` RESOLVES, so resolving on a failure would dismiss the
   * dialog and move focus as though the row were gone — while the grid still
   * shows it and only a toast disagreed. Throwing is the dialog's own documented
   * "stay open" signal: it catches, logs, and leaves the dialog where it is. The
   * hook has already toasted the reason, so nothing is thrown past it.
   */
  const handleConfirmDelete = async () => {
    const row = pendingDelete
    if (!row) return
    const index = rows.findIndex((r) => r.id === row.id)
    const neighbour = index >= 0 ? (rows[index + 1] ?? rows[index - 1] ?? null) : null
    const removed = await removeLine(row.id)
    if (!removed) throw new Error("The line was not removed")
    setPendingDelete(null)
    // The neighbour is captured BEFORE the removal, so its own pre-mix fact
    // travels with it: a surviving pre-mix neighbour renders no Raw material
    // input, and resolving against the columns alone used to drop focus on
    // `<body>` when the Phase column was hidden.
    if (neighbour) requestFocus(neighbour.id, "phase", isPremixLine(neighbour))
  }

  /** Moves a row one position within its own phase group. */
  const handleMoveRow = (rowId: string, direction: -1 | 1) => {
    const order = rows.map((r) => r.id)
    const from = order.indexOf(rowId)
    const neighbour = from < 0 ? undefined : order[from + direction]
    if (neighbour === undefined) return
    // No phase change here — the buttons are disabled at a group's edges — so
    // a reorder is the whole gesture.
    void reorderLines(moveRowOrder(order, rowId, neighbour))
  }

  /**
   * Moves a whole phase group past its neighbour, which is how a formulator who
   * typed phase B before phase A reorders the phases themselves.
   */
  const handleMoveGroup = (phase: string, direction: -1 | 1) => {
    // `null` means no such move exists, and must not become a write.
    const order = moveGroupOrder(groups, phase, direction)
    if (order === null) return
    void reorderLines(order)
  }

  /**
   * Drops a row onto another: it takes the target's position AND the target's
   * phase label, which is what makes the gesture mean "move this line
   * into that phase".
   *
   * ONE WRITE for the whole gesture, same phase or another one —
   * `PATCH .../lines/{lineId}/position` with the target phase and the line the
   * dropped one lands after (`dropPosition`). A refusal (the composition lock)
   * therefore changes nothing at all, rather than half a gesture.
   */
  const handleDropRowOn = (draggedRowId: string, targetRowId: string) => {
    const position = dropPosition(rows, draggedRowId, targetRowId)
    if (position === null) return
    // AC8, path c — dragging the LAST line of a phase that has a procedure out
    // of it deletes the phase and the procedure with it, so it is confirmed
    // first. Cancel changes nothing at all: the drag was never written, so there
    // is nothing to put back.
    const label = phaseLostBy(draggedRowId, position.phase)
    if (label === null) {
      void moveLine(draggedRowId, position.phase, position.afterLineId)
      return
    }
    void askPhaseWarning(label, "Moving this line into another phase").then((confirmed) => {
      if (confirmed) void moveLine(draggedRowId, position.phase, position.afterLineId)
    })
  }

  /**
   * A material chosen in the advanced-search modal.
   *
   * The modal is a general raw-material browser, not a composition picker: it
   * lists every material whatever its internal status. So what it returns is a
   * candidate, and this handler pre-checks it before the row is written — the
   * autocomplete next to it only offers materials the server already filtered.
   *
   * THE PRE-CHECK READS THE SERVED FLAG, NOT A STATUS NAME (MP-706). The search
   * row carries `internalStatusUsableInFormula`, computed server-side from the
   * status's "Usable in formulas" setting — false when the material has no
   * status — so this answer and the server's are the same answer. It is still
   * PRESENTATION, not enforcement: the BACKEND OWNS THE RULE, from
   * `rawMaterialId`, and refuses the write itself. What is here is the courtesy
   * of not letting a pick fail a moment later.
   *
   * RETURNING FALSE KEEPS THE MODAL OPEN, with the search that found the
   * material still in it — for the pre-check AND for the server's refusal of
   * the write, which the modal awaits before it decides.
   *
   * SITE SCOPING IS ENFORCED BY WHAT IS *NOT* WRITTEN HERE. Only the id is sent;
   * the modal row's own code and price are discarded, and the hook resolves both
   * against THIS formula's industrial site. A material with no association at
   * that site is not rejected client-side — it renders as "No code for this
   * site — price unavailable", the same state the autocomplete can produce —
   * unless the server refuses it.
   */
  const handleAdvancedSelect = async (material: RawMaterial): Promise<boolean> => {
    const rowId = advancedSearchRowId
    if (!rowId) return false
    if (!material.internalStatusUsableInFormula) {
      toast.error(
        material.internalStatusName
          ? `${material.commercialName}: this raw material's status cannot be used in formulas.`
          : `${material.commercialName} has no internal status, so it cannot be used in formulas.`,
      )
      return false
    }
    return await updateLine(rowId, { rawMaterialId: material.rawMaterialId })
  }

  /**
   * What the panel slot renders, and whether it is leaving.
   *
   * Derived during render rather than held as a third piece of state: both
   * answers follow from the selection and the exiting one, and an effect
   * mirroring them would only be a slower copy that can disagree.
   */
  const panelSelection = selection ?? exitingSelection
  const panelExiting = selection === null && exitingSelection !== null

  /**
   * MP-691 AC15's cause per PRE-MIX, derived during render from the trees the
   * hook has already resolved.
   *
   * KEYED BY PRE-MIX FORMULA ID, not by line id like the price and total maps
   * the hook builds, because the cause is a property of the TREE and of nothing
   * else: a formula that uses the same pre-mix on two lines asks the question
   * once and both lines read the same answer.
   *
   * Resolved HERE rather than in the row so the walk happens once per tree when
   * the trees change, instead of once per row on every render — the same reason
   * the price verdict and the pre-mix total are resolved outside the row. A
   * pre-mix with nothing to warn about has NO ENTRY, so `undefined` at the row
   * means "no warning" and the row needs no second test.
   */
  const premixWarningByFormulaId = React.useMemo(() => {
    const byFormulaId = new Map<string, PremixLineWarningCause>()
    for (const [premixFormulaId, tree] of premixTreeById) {
      const cause = premixLineWarningCause(tree)
      if (cause !== null) byFormulaId.set(premixFormulaId, cause)
    }
    return byFormulaId
  }, [premixTreeById])

  return (
    <div className="p-6">
      {/* THE GRID AND THE PANEL SIT SIDE BY SIDE FROM `xl`, AND STACK BELOW IT
          — CSS only, ONE mount, no `Sheet` and no media-query hook. The panel
          composes three raw-material sections that each fetch their own data,
          so a JS breakpoint switching between an inline panel and a Sheet would
          mount them TWICE and double every one of those requests, and a
          `useIsMobile`-style hook would hydrate on the wrong branch first. The
          grid column takes the remaining width (`min-w-0 flex-1`) and narrows
          itself the way it always has — `table-fixed` + the `<colgroup>` inside
          an `overflow-x-auto` wrapper.

          FROM `xl` THE PANEL IS A DRAWER FIXED TO THE VIEWPORT — half the
          WINDOW wide and the full window tall — not a column inside this row.
          Two earlier shapes were wrong for the same reason: `w-1/2` measured
          this row's content box, which the sidebar and the page padding have
          already narrowed well below the window (the panel came out ~590px and
          clipped the raw-material cards' header actions, which are laid out
          for a full-width page), and `w-[50vw]` in flow was the right width
          but still boxed inside the tab's card and its vertical padding. The
          raw-material sections are full pages elsewhere; they need the window,
          not the leftovers of a tab. The grid keeps what the padding below
          leaves it, which is less than it had — that is the trade the PO
          chose. */}
      <div
        className={cn(
          "flex flex-col gap-4 xl:flex-row",
          // THE DRAWER'S RESERVED WIDTH IS NOT RESERVED HERE. It used to be,
          // and that was wrong: the drawer is fixed to the WINDOW and covers
          // the whole page, but this row holds only the grid and the footer —
          // so the header and the Lab notes card, which are siblings of the
          // tabs rather than children of this row, stayed full width and were
          // covered by it. `FormulaDescriptionPage` reserves the width for the
          // entire page instead, which is the only element that spans
          // everything the drawer overlaps.
        )}
      >
        <div className="min-w-0 flex-1 space-y-4">
          {/* THE BANNER STAYS ON `locked`, NOT ON `readOnly`. It reports the
              §4.4 STATUS lock — "until a Lab Director unlocks it" — which is
              only true of that lock. Switching to Read mode makes the grid
              read-only too, but nothing about the formula changed and no Lab
              Director is involved, so this must not appear for it. */}
          {locked ? (
            <div className="flex items-start gap-2 rounded-xl border border-slate-200 bg-slate-50 px-3.5 py-3">
              <Lock className="mt-0.5 h-4 w-4 shrink-0 text-slate-600" aria-hidden />
              <p className="text-[12.5px] text-slate-900">
                {/* ONE STRING, EXTENDED (MP-723 AC9) — not a second banner and
                    not a second condition: the operating procedures are frozen
                    by exactly the same lock, so they are named in the same
                    sentence. */}
                <strong>Composition locked.</strong> No raw material can be added, removed or
                modified, no percentage can be changed, the reference weight cannot be edited
                and the operating procedures cannot be modified, until a Lab Director unlocks
                it.
              </p>
            </div>
          ) : null}

          {error ? (
            <ErrorState
              error={error}
              title="Couldn't load the composition"
              onRetry={() => void refetch()}
              isRetrying={loading}
            />
          ) : loading ? (
            <div className="space-y-2" aria-busy="true" aria-label="Loading composition">
              <Skeleton className="h-9 w-full" />
              <Skeleton className="h-40 w-full" />
              <Skeleton className="h-20 w-full" />
            </div>
          ) : (
            <>
              {/* AC1 — THE FORMULA'S GENERAL OPERATING PROCEDURE, above the
                  grid and INSIDE this gate, so it never sits over a skeleton
                  (the page's own skeleton renders a collapsed block in its
                  place). Collapsed it is one row; expanded it shows the text,
                  and in edit mode it is edited and saved exactly like the Notes
                  card. Its open state is the controller's, so AC5's two buttons
                  below can drive it. */}
              <OperatingProcedureCard
                text={procedures.general}
                readOnly={readOnly}
                open={procedures.openGeneral}
                onOpenChange={procedures.setOpenGeneral}
                onSave={procedures.saveGeneral}
              />

              {/* The mode toggle. Rendered with the grid rather than above the
                  loading gate, so Edit is not offered over a skeleton.

                  DISABLED WITH ITS REASON ON A LOCKED FORMULA, not hidden — the
                  register this feature already uses for a blocked action (the
                  creation form's `duplicate-last` radio stays visible with its
                  explanation). A VALIDATED formula's writes are refused with 409
                  server-side, so an enabled Edit would promise what the server
                  then declines.

                  THE REASON IS VISIBLE TEXT, not a `title`: the shared Button
                  carries `disabled:pointer-events-none`, so a disabled button
                  never receives the hover that would show a native tooltip — a
                  reason put there would reach nobody. The note beside the button
                  carries it, and `aria-describedby` ties the two together.

                  IT SHARES ITS ROW WITH `Reset column widths` (PO, 2026-10-14):
                  the toggle at the left, the reset at the right. The toggle and
                  its note are wrapped together in the growing half of the row,
                  so the note stays immediately after the button it describes and
                  wraps onto its own line rather than being squeezed by the reset
                  — `aria-describedby` points at it either way, but a note pushed
                  away from its button stops reading as that button's
                  explanation. */}
              <div className="flex flex-wrap items-center gap-3">
                <div className="flex min-w-0 flex-1 items-center gap-3">
                  {readOnly ? (
                    <Button
                      type="button"
                      variant="outline"
                      size="sm"
                      disabled={locked}
                      aria-describedby={modeNote === null ? undefined : MODE_NOTE_ID}
                      onClick={() => {
                        // THE SIDE PANEL IS A READ-MODE AFFORDANCE, so switching
                        // to editing closes it: the cell that opens it becomes
                        // the raw-material search input, and the grid takes its
                        // full width back for typing. It leaves through the same
                        // exit animation as the X button — a mode change is no
                        // reason for it to vanish on the spot.
                        beginPanelExit()
                        onModeChange("edit")
                      }}
                    >
                      <Pencil className="mr-1.5 h-3.5 w-3.5" />
                      Edit composition
                    </Button>
                  ) : (
                    <Button
                      type="button"
                      variant="secondary"
                      size="sm"
                      aria-describedby={modeNote === null ? undefined : MODE_NOTE_ID}
                      onClick={() => onModeChange("read")}
                    >
                      <Check className="mr-1.5 h-3.5 w-3.5" />
                      Done editing
                    </Button>
                  )}
                  {modeNote === null ? null : (
                    <p id={MODE_NOTE_ID} className="text-[11.5px] text-slate-600">
                      {modeNote}
                    </p>
                  )}
                </div>

                {/* OUTSIDE THE `readOnly` GATE, and that is the point of it
                    being here rather than with the editing controls: resizing a
                    column changes what is DISPLAYED, not the composition, so it
                    stays available on a read-only grid whichever source made it
                    read-only — the §4.4 status lock or Read mode — exactly like
                    the INCI name selector. It appears only once a column has
                    been moved, so the row carries no permanent chrome for it.
                    Home on a focused resize handle, or a double-click on it,
                    resets that ONE column; this resets all ten. */}
                {/* AC5 — SHOW ALL / HIDE ALL, on this row and OUTSIDE the
                    `readOnly` gate for the same reason as `Reset column widths`
                    beside them: expanding and collapsing change what is
                    DISPLAYED, not the composition, so they stay available in
                    Read mode and on a locked formula (AC9, AC10). "Show all"
                    opens the general procedure, every phase procedure that HAS
                    text, and every collapsed phase; "Hide all" closes the
                    general procedure and every procedure area. */}
                <Button
                  type="button"
                  variant="ghost"
                  size="sm"
                  className="h-7 shrink-0 gap-1.5 text-[11.5px] text-slate-600 hover:text-slate-900"
                  title="Expand the operating procedures and show every phase's lines"
                  onClick={procedures.expandAll}
                >
                  <ChevronsDownUp className="h-3 w-3 rotate-180" />
                  Show all procedures
                </Button>
                <Button
                  type="button"
                  variant="ghost"
                  size="sm"
                  className="h-7 shrink-0 gap-1.5 text-[11.5px] text-slate-600 hover:text-slate-900"
                  title="Collapse the operating procedures"
                  onClick={procedures.collapseAll}
                >
                  <ChevronsDownUp className="h-3 w-3" />
                  Hide all procedures
                </Button>

                {/* MP-733 AC1 — THE COLUMNS CONTROL, on this row and OUTSIDE
                    the `readOnly` gate for exactly the reason `Reset column
                    widths` beside it is: choosing which columns are shown
                    changes what is DISPLAYED, not the composition, so it stays
                    available in Read mode and on a §4.4-locked formula.

                    IT IS THE SHARED CONTROL, the app's only Columns dropdown.
                    MP-733 gave it the two optional props this call uses
                    (`lockedColumns`, `onReset`) and changed nothing for its
                    seven other call sites.

                    Its Reset restores the column CHOICE only — the widths keep
                    their own Reset to the right (PO, 2026-10-24). It is supplied
                    unconditionally, unlike that one: this Reset lives inside the
                    dropdown, so it costs no permanent chrome on this row. */}
                <ColumnVisibilityControl
                  columnVisibility={columnVisibility.visibility}
                  onColumnVisibilityChange={columnVisibility.setVisibility}
                  hideableColumns={hideableColumnConfigs}
                  lockedColumns={lockedColumnConfigs}
                  onReset={columnVisibility.reset}
                />

                {columnWidthsCustomised ? (
                  <Button
                    type="button"
                    variant="ghost"
                    size="sm"
                    className="h-7 shrink-0 gap-1.5 text-[11.5px] text-slate-600 hover:text-slate-900"
                    onClick={resetColumnWidths}
                  >
                    <RotateCcw className="h-3 w-3" />
                    Reset column widths
                  </Button>
                ) : null}
              </div>

              <CompositionGrid
                groups={groups}
                siteDataById={siteDataById}
                referenceWeightG={referenceWeightG}
                qspPercent={summary.qspPercent}
                inciNameTypes={inciNameType.options}
                inciNameTypeId={inciNameType.selectedId}
                onInciNameTypeChange={inciNameType.setSelectedId}
                columnWidths={columnWidths}
                columnVisibility={columnVisibility}
                industrialSiteId={industrialSiteId}
                premixTreeById={premixTreeById}
                premixPriceByLineId={premixPriceByLineId}
                premixTotalByLineId={premixTotalByLineId}
                premixWarningByFormulaId={premixWarningByFormulaId}
                isPremixFormula={isPremix}
                expansion={premixExpansion}
                onRequestNotIncludedLevel={setNotIncludedRowId}
                readOnly={readOnly}
                selectedRawMaterialId={
                  selection?.kind === "raw-material" ? selection.material.id : null
                }
                selectedFormulaId={selection?.kind === "formula" ? selection.formula.id : null}
                procedures={procedures}
                onOpenRawMaterial={handleOpenRawMaterial}
                onOpenFormula={handleOpenFormula}
                onPatch={updateLine}
                onConfirmPhaseChange={handleConfirmPhaseChange}
                onSelectCandidate={handleSelectCandidate}
                onSearchCandidates={searchCandidates}
                onLoadLotOptions={loadLotOptions}
                onOpenAdvancedSearch={setAdvancedSearchRowId}
                onRequestDelete={setPendingDelete}
                onMoveRow={handleMoveRow}
                onMoveGroup={handleMoveGroup}
                onAdvanceFromPercent={handleAdvanceFromPercent}
                onPhaseCommitted={handlePhaseCommitted}
                onDropRowOn={handleDropRowOn}
                onAddRow={handleAddRow}
              />
              <CompositionFooter
                summary={summary}
                cost={cost}
                referenceWeightG={referenceWeightG}
                readOnly={readOnly}
                onReferenceWeightChange={setReferenceWeight}
              />
            </>
          )}
        </div>

        {/* THE ONE SIDE-PANEL SLOT. What a reader clicked — a read-mode Raw
            material cell, or (MP-691 AC14) a formula code on a line or in the
            §4.5 alert, or a nested pre-mix's name in the (+) detail — or, for
            the length of the exit animation, what has just been closed.
            OUTSIDE the loading / error gate above on purpose: a refetch of the
            COMPOSITION says nothing about the subject being read, and
            unmounting the panel for it would throw away — and then re-issue —
            every request it made.
            `key` makes another subject a FRESH panel, which is what resets the
            raw-material panel's nav back to Composition and replays the
            entrance animation. THE KIND IS PART OF THE KEY so that switching
            from a material to a formula is a new panel too, rather than React
            reconciling two different components onto one key. */}
        {panelSelection === null ? null : (
          <aside
            className={cn(
              "xl:fixed xl:inset-y-0 xl:right-0 xl:z-40 xl:w-[50vw]",
              // Already closed as far as the page is concerned: it is only
              // still here to finish moving, so it must not swallow the click
              // that lands where it used to be.
              panelExiting && "pointer-events-none",
            )}
            // Out of the accessibility tree for the same window. Focus has
            // already been moved back to the trigger by the close handler, so
            // nothing focused is being hidden.
            aria-hidden={panelExiting || undefined}
          >
            {panelSelection.kind === "raw-material" ? (
              <RawMaterialPanel
                key={`raw-material:${panelSelection.material.id}`}
                material={panelSelection.material}
                exiting={panelExiting}
                onExited={finishPanelExit}
                onClose={handleClosePanel}
              />
            ) : (
              <FormulaSidePanel
                key={`formula:${panelSelection.formula.id}`}
                formula={panelSelection.formula}
                statuses={statuses}
                // THE PANEL READS THE GRID'S OWN INVALIDATION SIGNAL. The hook
                // bumps this when the window comes back from long enough away,
                // which is the round trip the panel's "Open full page" link
                // creates; both of the panel's reads depend on it, so the panel
                // body and the pre-mix line it was opened from cannot end up
                // showing different figures for the same pre-mix. It is a
                // dependency and NOT part of the `key` above on purpose: the
                // panel re-reads in place rather than remounting and replaying
                // its entrance animation.
                refreshes={premixTreeRefreshes}
                exiting={panelExiting}
                onExited={finishPanelExit}
                onClose={handleClosePanel}
              />
            )}
          </aside>
        )}
      </div>

      <DeleteConfirmationDialog<FormulaLine>
        open={pendingDelete !== null}
        onOpenChange={(open) => {
          if (!open) setPendingDelete(null)
        }}
        entry={pendingDelete}
        title="Remove this ingredient?"
        // A PREMIX line carries its name in `premixName` and leaves
        // `commercialName` empty, so a priced pre-mix row would otherwise be
        // confirmed as "this empty row".
        getEntityName={(row) => row.premixName || row.commercialName || "this empty row"}
        getEntityType={() => "ingredient"}
        // AC8, path a: the SHARED dialog carries the phase's fate in its own
        // `warningMessage` — no second dialog for a deletion.
        warningMessage={deleteWarning}
        onConfirm={handleConfirmDelete}
      />

      {/* AC8, paths b and c — a Phase cell change and a drag that would empty a
          phase holding an operating procedure. */}
      <PhaseDeleteWarningDialog
        open={phaseWarning !== null}
        phaseLabel={phaseWarning?.phaseLabel ?? ""}
        action={phaseWarning?.action ?? ""}
        onConfirm={() => settlePhaseWarning(true)}
        onCancel={() => settlePhaseWarning(false)}
      />

      {/* §5.3's level question, mounted by the tab for the same reason the delete
          confirmation is: a modal this grid owns belongs here, not inside a row.

          CANCEL WRITES NOTHING, so the checkbox stays unticked — the row renders
          `row.notIncluded`, which no write has changed. Confirm writes the flag
          AND the answer in one patch, so a stored "Not included" on a pre-mix
          formula always carries its level (AC11). */}
      <NotIncludedLevelDialog
        open={notIncludedRowId !== null}
        onOpenChange={(open) => {
          if (!open) setNotIncludedRowId(null)
        }}
        onConfirm={(level) => {
          const rowId = notIncludedRowId
          setNotIncludedRowId(null)
          if (rowId === null) return
          void updateLine(rowId, { notIncluded: true, notIncludedLevel: level })
        }}
      />

      {/* Mounted only while it is open. The modal's own list hook fetches raw
          materials as soon as it mounts and takes no `enabled` flag, so leaving
          it mounted would put a raw-materials search on every view of this tab.
          This is the same "a closed dialog fetches nothing" rule other dialogs
          get by passing `open` through as `enabled`. */}
      {advancedSearchRowId === null ? null : (
        <RawMaterialSearchModal
          open
          // OPENS ON THIS FORMULA'S SITE. The modal is a general browser over
          // every site's materials, and a formulator adding a raw material to
          // THIS formula only ever wants the ones coded here — the row is
          // resolved against this site whatever they pick, so an out-of-site
          // material lands as "No code for this site". They can still widen the
          // filter by clearing it; closing the modal restores this default.
          defaultSiteCode={siteCode}
          onOpenChange={(open) => {
            if (open) return
            // Closing the modal returns focus to the Raw Material cell that
            // opened it, however it was closed — selection, Escape or backdrop.
            const rowId = advancedSearchRowId
            setAdvancedSearchRowId(null)
            // Radix restores focus to its own trigger as it closes, so the move
            // is queued behind that restoration rather than racing it.
            window.setTimeout(() => {
              const cell = document.getElementById(cellId(rowId, "rm"))
              if (cell instanceof HTMLInputElement) cell.focus()
            }, 0)
          }}
          onSelect={handleAdvancedSelect}
        />
      )}
    </div>
  )
}
