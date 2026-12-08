// src/domains/formulation/features/formulas/description/components/composition/composition-grid.tsx
"use client"

import * as React from "react"
import { ChevronDown, ChevronUp, Plus } from "lucide-react"
import { Button } from "@/shared/ui/button"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/shared/ui/table"
import { cn } from "@/shared/lib/utils"
import { ColumnResizeHandle } from "./column-resize-handle"
import { CompositionRow } from "./composition-row"
import { LineInstructionRow } from "./line-instruction-row"
import { PhaseHeaderControls } from "./phase-header-controls"
import { PhaseProcedureRow } from "./phase-procedure-row"
import { renderPremixDetailRows } from "./premix-detail-rows"
import { premixDetailRows } from "../../../lib/composition-math"
import type { PhaseGroup } from "../../../lib/composition-math"
import { PREMIX_MAX_DEPTH } from "../../../lib/premix-rules"
import type { PremixLineWarningCause } from "../../../lib/premix-rules"
import type { UsePremixExpansionResult } from "../../hooks/use-premix-expansion"
import {
  COMPOSITION_COLUMN_BY_ID,
  FILL_COLUMN_ID,
  compositionTableWidth,
  type CompositionColumnId,
} from "../../../lib/composition-columns"
import type { UseCompositionColumnVisibilityResult } from "../../hooks/use-composition-column-visibility"
import type { UseCompositionColumnWidthsResult } from "../../hooks/use-composition-column-widths"
import type { UseFormulaProceduresResult } from "../../hooks/use-formula-procedures"
import type {
  CompositionCandidate,
  FormulaLine,
  FormulaLineBatch,
  InciNameTypeId,
  InciNameTypeOption,
  PremixLinePrice,
  PremixTree,
  RawMaterialSiteData,
  SelectedFormula,
  SelectedRawMaterial,
  UpdateFormulaLinePatch,
} from "../../../types"

interface CompositionGridProps {
  groups: PhaseGroup[]
  /**
   * Everything the grid shows about each raw material, resolved for this
   * formula's site — MP-733's six optional columns included. Keyed by raw
   * material id, so a pre-mix line (which has none) simply never looks one up.
   */
  siteDataById: ReadonlyMap<string, RawMaterialSiteData>
  referenceWeightG: number
  qspPercent: number | null
  /** EU, US and every substance alias type — the INCI column's name options (AC18). */
  inciNameTypes: readonly InciNameTypeOption[]
  inciNameTypeId: InciNameTypeId
  onInciNameTypeChange: (id: InciNameTypeId) => void
  /**
   * The widths hook's whole result, passed as one prop the same way the tab
   * receives `composition` — splitting it into separate props would let a caller
   * wire some of them and not others.
   *
   * The grid reads `widths` (the `<colgroup>`) and `setWidth` (what every
   * `ColumnResizeHandle` writes through). The other two members, `reset` and
   * `isCustomised`, are read by `CompositionTab`, which renders the
   * `Reset column widths` button on the Edit-composition line above this grid.
   *
   * Resizing stays live whenever the grid is READ-ONLY, from either source (the
   * §4.4 status lock or Read mode): a column width changes what is displayed,
   * not the composition, exactly like the INCI name selector.
   */
  columnWidths: UseCompositionColumnWidthsResult
  /**
   * MP-733 — WHICH columns the grid renders, and the per-user choice behind
   * them. Passed as the WHOLE hook result for the reason `columnWidths` above is:
   * splitting it into separate props would let a caller wire some members and not
   * others.
   *
   * The grid reads `visibleColumns` (its `<colgroup>`, its header row and the
   * count it hands the full-width rows), `isVisible` (which body cells each row
   * renders) and `visibility` (`compositionTableWidth`). `setVisibility` and
   * `reset` are read by `CompositionTab`, which
   * renders the `Columns` control on the toolbar row above this grid — OUTSIDE
   * the `readOnly` gate, because choosing columns changes what is DISPLAYED and
   * not the composition, exactly like the INCI name selector and the resize
   * handles.
   */
  columnVisibility: UseCompositionColumnVisibilityResult
  /**
   * MP-723's operating-procedures controller, owned by the detail page.
   *
   * The grid reads four things from it: the label a phase is SHOWN under (the
   * local rename, AC6), each phase's and each line's procedure text (AC2, AC3),
   * which areas are open, and which phases are collapsed (AC4). It writes
   * through the same controller's `savePhase` / `saveLine` / `renamePhase`.
   *
   * ANY `useMemo` / `useCallback` HERE MUST DEPEND ON THE MEMBER IT USES, never
   * on this object: the hook returns a new object every render, so depending on
   * it would give `phaseSuggestions` a new identity every render and put
   * `SuggestInput`'s debounced fetch into a 200 ms loop (see `getSuggestions`).
   */
  procedures: UseFormulaProceduresResult
  /** The formula's industrial site — a linked batch held elsewhere is flagged (AC23). */
  industrialSiteId: string
  /**
   * MP-691: the ingredient tree of every pre-mix in the grid, priced for this
   * formula's site. A line whose tree is absent cannot be expanded yet, and its
   * Price cell says so.
   */
  premixTreeById: ReadonlyMap<string, PremixTree>
  /** The price verdict of every pre-mix line, by line id (AC2-AC4). */
  premixPriceByLineId: ReadonlyMap<string, PremixLinePrice>
  /** Each referenced pre-mix's OWN total, by line id — the AC5 warning. */
  premixTotalByLineId: ReadonlyMap<string, number>
  /**
   * AC15's warning cause per PRE-MIX FORMULA ID — a missing percentage or an
   * over-filled pre-mix, at any level of its tree. A pre-mix with nothing to
   * warn about has no entry.
   *
   * Keyed by pre-mix rather than by line, unlike the two maps above, because the
   * cause is a property of the tree: two lines referencing one pre-mix read the
   * same answer. Resolved once by `CompositionTab`, never walked in a row.
   */
  premixWarningByFormulaId: ReadonlyMap<string, PremixLineWarningCause>
  /**
   * Whether the FORMULA BEING EDITED is itself a pre-mix: the only thing that
   * decides whether ticking "Not included" asks for a level (AC11).
   */
  isPremixFormula: boolean
  /** Which (+) detail paths are open. Display-only state, owned by the tab. */
  expansion: UsePremixExpansionResult
  /** Ticking "Not included" on a pre-mix formula's line: ask the level (AC11). */
  onRequestNotIncludedLevel: (rowId: string) => void
  /**
   * Nothing about the composition can be modified: no editable cell, no row
   * action, no reordering, no add-row button.
   *
   * ONE boolean for TWO independent sources, collapsed by `CompositionTab` —
   * the §4.4 status lock (`locked`) and the tab's Read mode. This component
   * deliberately cannot tell them apart, because every rendering decision below
   * is the same either way. What differs is the MESSAGE, and that is why the
   * lock banner and the Edit toggle stay on `locked` in `CompositionTab` and
   * are not rendered here.
   */
  readOnly: boolean
  /**
   * The raw material the side panel is currently showing, or null when it is
   * closed. Every row holding that material is marked, so a reader can see
   * which line the panel beside the grid describes.
   *
   * The grid itself renders nothing for it: the panel is mounted by
   * `CompositionTab`, next to this grid rather than inside it.
   */
  selectedRawMaterialId: string | null
  /**
   * The formula the side panel is currently showing, or null (MP-691 AC14).
   *
   * Every pre-mix line referencing that formula is marked, the same way and for
   * the same reason as the raw-material case above: the panel describes the
   * SUBJECT, not the row that opened it, so two lines using one pre-mix are both
   * marked. Null whenever the slot holds a raw material or nothing.
   */
  selectedFormulaId: string | null
  /** A read-mode Raw material cell was clicked: open the panel on its material. */
  onOpenRawMaterial: (rowId: string, material: SelectedRawMaterial) => void
  /**
   * A formula named in the grid was clicked (MP-691 AC14): open the read-only
   * formula panel. ONE callback for both in-grid triggers — a pre-mix line's
   * code cell and a nested pre-mix's NAME in the (+) detail, which carries no
   * code — each passing its own trigger DOM id so focus returns there when the
   * panel closes.
   */
  onOpenFormula: (triggerId: string, formula: SelectedFormula) => void
  /**
   * Applies a partial edit to one row. Resolves FALSE when the edit was refused
   * or failed and nothing was written — the row re-seeds the affected cell from
   * its stored value in that case, so the grid never shows a value the store
   * does not hold.
   */
  onPatch: (rowId: string, patch: UpdateFormulaLinePatch) => Promise<boolean>
  /**
   * AC8 — asked before a Phase cell commit is written. Resolves TRUE when the
   * write may proceed: either nothing is lost, or the user confirmed deleting a
   * phase that would be left with no line AND has a procedure. FALSE puts the
   * cell back and writes nothing.
   *
   * Only `CompositionTab` can answer it — the decision needs the groups and the
   * procedures controller — so the grid just forwards it to the rows.
   */
  onConfirmPhaseChange: (rowId: string, nextPhase: string) => Promise<boolean>
  /**
   * Writes a material chosen from the row's autocomplete. Resolves FALSE on the
   * same terms as `onPatch` — the Raw Material cell re-seeds its draft from the
   * stored name in that case, or it would go on naming a material the
   * composition does not hold.
   */
  onSelectCandidate: (rowId: string, candidate: CompositionCandidate) => Promise<boolean>
  /** Raw materials AND pre-mixes in one list, each marked (AC1). */
  onSearchCandidates: (query: string) => Promise<CompositionCandidate[]>
  /** The batches of a raw material at the formula's site, matching the typed text (AC20). */
  onLoadLotOptions: (rawMaterialId: string, query: string) => Promise<FormulaLineBatch[]>
  onOpenAdvancedSearch: (rowId: string) => void
  onRequestDelete: (row: FormulaLine) => void
  /** Moves a row within its phase group. */
  onMoveRow: (rowId: string, direction: -1 | 1) => void
  /** Moves a whole phase group relative to the other groups. */
  onMoveGroup: (phase: string, direction: -1 | 1) => void
  onAdvanceFromPercent: (rowId: string) => void
  /** A phase write has landed: the row may have moved, so focus may need placing. */
  onPhaseCommitted: (rowId: string) => void
  /** Drops the dragged row at the target row's position, adopting its phase. */
  onDropRowOn: (draggedRowId: string, targetRowId: string) => void
  onAddRow: () => void
}

/**
 * The composition table: one header per phase label with that phase's subtotal,
 * then its rows.
 *
 * Rows sharing a phase label are always contiguous — the server stores a phase
 * as one row holding its lines and serves them phase by phase — so one label
 * can never produce two headers with two partial subtotals.
 *
 * THE BODY IS ONE FLAT KEYED LIST, headers and rows as siblings, and that is
 * load-bearing rather than a style choice. Since MP-691 an expanded pre-mix
 * line's read-only detail rows are MORE SIBLINGS in the same list, keyed by
 * their expansion path (`renderPremixDetailRows` is a function, not a component,
 * precisely so that they can be). Wrapping each group in a
 * `<Fragment key={group.phase}>` made a row's React identity `(phase, rowId)`:
 * React never moves a child between parents, so relabelling a row's phase — the
 * very first thing AC13 asks a formulator to do on an empty grid — changed the
 * fragment key, unmounted the row's inputs and dropped focus to `<body>`. Flat,
 * `key={row.id}` IS the identity: the header's key changes on its own and the
 * row's DOM node is left alone, so the keyboard walk survives the commit. A row
 * that genuinely moves to another position is relocated rather than rebuilt,
 * which Chromium survives with its focus intact; `onPhaseCommitted` is the
 * backstop for browsers that blur a moved node.
 *
 * This composes the shadcn `Table` primitives directly instead of the shared
 * `SimpleDataTable`. That wrapper builds list tables: sorting, server
 * pagination, column visibility, one row shape. This grid has none of those and
 * needs what the wrapper cannot express — an input in every cell, group header
 * rows interleaved with data rows, drag-reorderable rows, and a keyboard model
 * that claims Tab and Enter.
 *
 * COLUMN WIDTHS COME FROM A `<colgroup>`, AND THE TABLE IS `table-fixed`. The
 * shared `Table` primitive renders every table in the app with `table-auto`, and
 * under `table-layout: auto` an explicit width is only a hint the browser may
 * override from the content — which is why this grid's old `w-10` / `w-32` /
 * `w-40` / `w-28` / `w-36` header classes were declared and then largely
 * ignored, leaving ten columns that all looked the same. `table-fixed` is
 * applied HERE, through this grid's own `className`, and the primitive's default
 * is deliberately left alone. The widths themselves, their bounds and the
 * reasoning for the pixel total live in `lib/composition-columns.ts`; every data
 * column carries a `ColumnResizeHandle` on its right border, and the user's
 * drags persist per user in `localStorage`
 * (`use-composition-column-widths.ts`).
 *
 * WHICH COLUMNS RENDER IS ALSO THE USER'S CHOICE (MP-733). `visibleColumns`
 * below is derived once from `useCompositionColumnVisibility` and drives the
 * `<colgroup>`, every header, the `colSpan` of every full-width row and — through
 * `isVisible` — every body cell in `CompositionRow` and in the (+) detail rows.
 * Two things keep the layout honest: the Raw material column (`FILL_COLUMN_ID`)
 * is not hideable, so there is always exactly one width-less `<col>`; and
 * `compositionTableWidth` sums only the visible columns, so seventeen possible
 * columns cannot pin the table wider than its card for a user showing eleven.
 */
export function CompositionGrid({
  groups,
  siteDataById,
  referenceWeightG,
  qspPercent,
  inciNameTypes,
  inciNameTypeId,
  onInciNameTypeChange,
  columnWidths,
  columnVisibility,
  procedures,
  industrialSiteId,
  premixTreeById,
  premixPriceByLineId,
  premixTotalByLineId,
  premixWarningByFormulaId,
  isPremixFormula,
  expansion,
  onRequestNotIncludedLevel,
  readOnly,
  selectedRawMaterialId,
  selectedFormulaId,
  onOpenRawMaterial,
  onOpenFormula,
  onPatch,
  onConfirmPhaseChange,
  onSelectCandidate,
  onSearchCandidates,
  onLoadLotOptions,
  onOpenAdvancedSearch,
  onRequestDelete,
  onMoveRow,
  onMoveGroup,
  onAdvanceFromPercent,
  onPhaseCommitted,
  onDropRowOn,
  onAddRow,
}: CompositionGridProps) {
  const [draggedRowId, setDraggedRowId] = React.useState<string | null>(null)

  // THE DEPENDENCY IS `groups`, AND NOTHING FROM `procedures`. The controller's
  // return value is a new object on every render, so depending on it would give
  // this memo — and through it `CompositionRow`'s `suggestPhases` callback — a
  // new identity every render, and `SuggestInput` re-runs its debounced fetch
  // whenever that identity changes: the documented 200 ms loop.
  //
  // The served label is the ONLY label (MP-723): a rename adopts the composition
  // the PATCH answers with, so `group.phase` is already the new name by the time
  // this re-runs. There is no rename overlay to read through.
  const phaseSuggestions = React.useMemo(
    () => groups.map((g) => g.phase).filter((p) => p.length > 0),
    [groups],
  )

  // Only the two the grid itself needs: the `<colgroup>`'s widths and the setter
  // every resize handle writes through. The hook's `reset` and `isCustomised`
  // are read by `CompositionTab`, which renders the `Reset column widths`
  // button on the Edit-composition line above this grid.
  const { widths, setWidth } = columnWidths

  // MP-733 — ONE LIST, DERIVED ONCE BY THE HOOK: the `<colgroup>` below, the
  // header row, every body cell and every full-width `colSpan` come from it, so
  // they cannot disagree about which columns exist. It replaces the old
  // `COMPOSITION_COLUMN_COUNT`, which was the right `colSpan` only while every
  // column was always shown. Taken from the hook rather than recomputed here,
  // so the list and the `isVisible` the cells read are one derivation of the
  // user's choice and not two.
  const { isVisible, visibility, visibleColumns } = columnVisibility
  const visibleColumnCount = visibleColumns.length

  /**
   * One header cell, with the column's resize handle when it has one.
   *
   * A plain function returning JSX, not a component: it closes over `widths` and
   * `setWidth`, and making it a component would put a new type in the tree on
   * every render for no gain. The visible label stays written out at each call —
   * the `#` and actions headers have none and the INCI header is a label plus a
   * control, so a data-driven header row would be more indirection than markup.
   * No width class here: the `<colgroup>` below is the single source of truth for
   * that, and a `w-*` class next to it would be the "declared then ignored" trap
   * this change removes.
   */
  const head = (id: CompositionColumnId, className: string, content?: React.ReactNode) => {
    const column = COMPOSITION_COLUMN_BY_ID[id]
    return (
      <TableHead
        className={cn(
          "px-1 text-[11px] font-semibold uppercase tracking-wide text-slate-600",
          // The handle is positioned against this cell.
          column.resizable && "relative",
          className,
        )}
      >
        {content}
        {column.resizable ? (
          <ColumnResizeHandle
            column={column}
            width={widths[id]}
            onWidthChange={(width) => setWidth(id, width)}
          />
        ) : null}
      </TableHead>
    )
  }

  // Row numbers run across the whole grid, not per group, so they match the
  // flat order the ↑/↓ buttons and drag-and-drop rearrange.
  let rowNumber = 0

  return (
    <div className="space-y-3">
      <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-xs">
        {/* `table-fixed` + explicit pixel `<col>` widths is what makes the
            widths real and a drag land 1:1 under the cursor; the wrapper above
            scrolls when the viewport is narrower than the total. See the note at
            the top of this file and `lib/composition-columns.ts`.
            The table fills its card (width 100%) and never shrinks below the
            column total (minWidth). The Raw material column's `<col>` carries
            no width, so under `table-fixed` it takes whatever the card has left
            over: every other column keeps exactly its set width, and the Raw
            material column is never narrower than its own set width, because
            that width is part of the minWidth total. */}
        {/* `[&_tr]:border-slate-200` puts every row rule on the ONE hairline
            value this page uses. `shared/ui/table.tsx` gives each row
            `border-b` in the theme's `--border`, a slightly different neutral
            from the `border-slate-200` the surrounding card, footer and header
            declare — close enough to miss in isolation and visible where the
            two meet. The shared primitive is deliberately not changed. */}
        <Table
          className="table-fixed [&_tr]:border-slate-200"
          style={{ width: "100%", minWidth: compositionTableWidth(widths, visibility) }}
        >
          {/* THE VISIBLE COLUMNS ONLY (MP-733), and `FILL_COLUMN_ID` (Raw
              material) is non-hideable, so there is still always exactly one
              width-less `<col>` taking the card's slack. */}
          <colgroup>
            {visibleColumns.map((column) => (
              <col
                key={column.id}
                style={column.id === FILL_COLUMN_ID ? undefined : { width: widths[column.id] }}
              />
            ))}
          </colgroup>
          <TableHeader>
            {/* The ONE grey fill left inside the grid. It marks the column
                strip as chrome rather than data — with the phase rows now
                unfilled, this is also what keeps the two kinds of header
                apart. */}
            {/* EACH HEADER IS GATED BY ITS OWN `isVisible` (MP-733) rather than
                generated from `visibleColumns`: the `#` and actions headers have
                no label, and the INCI header is a label PLUS a control, so a
                data-driven header row would be more indirection than markup.
                The order here IS the column table's order — AC6's fixed
                places. */}
            <TableRow className="bg-slate-50">
              {isVisible("index") ? head("index", "", "#") : null}
              {isVisible("phase") ? head("phase", "", "Phase") : null}
              {isVisible("rawMaterial") ? head("rawMaterial", "", "Raw material") : null}
              {/* "RM code", not "Site code" (PO, 2026-09-30). Repo-wide
                  `siteCode` means the SITE's own code (`PAR`) — see
                  `raw-materials/api/sites.ts` — while this column holds the raw
                  material's code AT this site (`PAR-AQ01`); the underlying field
                  was renamed `rawMaterialSiteCode` for that reason and the header
                  was missed. "RM code" also matches how the raw-materials
                  dashboard already labels the same value ("Code MP"). */}
              {isVisible("rmCode") ? head("rmCode", "px-2", "RM code") : null}
              {/* MP-733 AC6 — Supplier and Manufacturer sit directly after RM
                  code, next to the other two values that come from the
                  raw-material↔site association (the code itself and the
                  price). */}
              {isVisible("supplier") ? head("supplier", "px-2", "Supplier") : null}
              {isVisible("manufacturer") ? head("manufacturer", "px-2", "Manufacturer") : null}
              {isVisible("percent") ? head("percent", "text-right", "% (w/w)") : null}
              {isVisible("quantity") ? head("quantity", "px-2 text-right", "Qty to weigh") : null}
              {isVisible("price") ? head("price", "px-2 text-right", "Price") : null}
              {/* The ONE header that carries a control (AC18): which of the
                  substance's names the column shows. It stays enabled whenever
                  the grid is read-only, from either source (the §4.4 status
                  lock or Read mode) — it changes what is displayed, not the
                  composition — and it is a normal tab stop, since it sits
                  before every row and so cannot interrupt the documented
                  Phase -> Raw material -> RM code -> % -> Lot walk. */}
              {isVisible("inci")
                ? head(
                    "inci",
                    "px-2",
                    <div className="flex items-center gap-1.5">
                      <span>INCI</span>
                      <Select value={inciNameTypeId} onValueChange={onInciNameTypeChange}>
                        <SelectTrigger
                          size="sm"
                          aria-label="INCI name type"
                          title="Which of each substance's names the INCI column shows"
                          className="h-6 w-auto gap-1 rounded-md border-slate-200 bg-white px-1.5 py-0 text-[10.5px] font-semibold uppercase tracking-wide text-slate-600 shadow-none"
                        >
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent align="start">
                          {inciNameTypes.map((option) => (
                            <SelectItem
                              key={option.id}
                              value={option.id}
                              className="text-[12px]"
                            >
                              {option.label}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                    </div>,
                  )
                : null}
              {/* MP-733 AC6 — CAS and Functions directly after INCI: all three
                  describe the material's composition, so they are read
                  together. */}
              {isVisible("cas") ? head("cas", "px-2", "CAS") : null}
              {isVisible("functions") ? head("functions", "px-2", "Functions") : null}
              {/* MP-733 AC6 — Internal status and Origins before Lot. */}
              {isVisible("internalStatus")
                ? head("internalStatus", "px-2", "Internal status")
                : null}
              {isVisible("origins") ? head("origins", "px-2", "Origins") : null}
              {isVisible("lot") ? head("lot", "", "Lot") : null}
              {/* MP-691 §5.3: weighed in the lab, excluded from regulatory
                  documents. The header is plain text — the per-row control is a
                  checkbox, reached by native tab order. */}
              {isVisible("notIncluded") ? head("notIncluded", "px-2", "Not included") : null}
              {isVisible("actions") ? head("actions", "") : null}
            </TableRow>
          </TableHeader>
          <TableBody>
            {groups.length === 0 ? (
              <TableRow>
                <TableCell
                  colSpan={visibleColumnCount}
                  className="h-24 text-center text-[12.5px] text-slate-600"
                >
                  No ingredient yet. Add the first row and start typing a raw material name.
                </TableCell>
              </TableRow>
            ) : (
              groups.flatMap((group, groupIndex) => {
                // The label the phase is shown under, written and moved by:
                // the SERVED one, which an MP-723 rename has already updated
                // (AC6) because the rename's answer is adopted into the
                // composition rather than overlaid on it.
                const label = group.phase
                const named = label.trim().length > 0
                const collapsed = procedures.isPhaseCollapsed(group.phaseId)
                const procedureOpen = procedures.isPhaseOpen(group.phaseId)

                /* A PHASE HEADER IS A SEPARATOR MADE OF SPACE, TYPE AND A
                   RULE — not of a filled band. It used to be a
                   `bg-slate-100/70` strip, which was the only grey left once
                   the page went white and read as a defect rather than a
                   division. What replaces it: a block of space above the
                   label (`pt-5`), a near-black label at wide letter-spacing,
                   and the row's OWN bottom rule tying it to the lines under
                   it. No `border-t` here on purpose — the previous group's
                   last row already draws one, and adding a second would put a
                   2px line between every pair of groups.
                   `hover:bg-transparent` cancels `TableRow`'s own
                   `hover:bg-muted/50`, which the old fill used to mask — a
                   separator that lights up under the cursor reads as a row
                   you can act on, and this one is not. The subtotal stays a
                   tabular figure at secondary weight so it is read as a
                   number rather than as part of the label.

                   ITS KEY IS THE PHASE'S ID, not its label (MP-723): a rename
                   must not rebuild the header it was typed into. */
                const rows: React.ReactNode[] = [
                  <TableRow
                    key={`phase:${group.phaseId}`}
                    className="hover:bg-transparent"
                  >
                    <TableCell colSpan={visibleColumnCount} className="px-2 pt-5 pb-2">
                      <div className="flex items-center gap-2.5">
                        {/* The collapse toggle, the name (an in-place rename in
                            edit mode), the subtotal and the procedure button —
                            MP-723 AC2/AC4/AC6/AC7. */}
                        <PhaseHeaderControls
                          label={label}
                          subtotal={group.subtotal}
                          hasProcedure={procedures.hasPhaseProcedure(group.phaseId)}
                          procedureText={procedures.phaseProcedure(group.phaseId)}
                          procedureOpen={procedureOpen}
                          collapsed={collapsed}
                          hiddenLineCount={group.rows.length}
                          readOnly={readOnly}
                          onToggleProcedure={() => procedures.togglePhaseOpen(group.phaseId)}
                          onToggleCollapsed={() =>
                            procedures.togglePhaseCollapsed(group.phaseId)
                          }
                          onRename={(next) => procedures.renamePhase(group.phaseId, next)}
                        />
                        {/* The group ↑/↓ buttons and their edit-mode gate are
                            untouched by MP-723. They still take the SERVED
                            label: `moveGroupOrder` finds the group by it. */}
                        {readOnly ? null : (
                          <span className="ml-auto flex items-center gap-0.5">
                            <Button
                              type="button"
                              variant="ghost"
                              size="icon"
                              className="h-6 w-6 text-slate-400 hover:text-slate-900"
                              disabled={groupIndex === 0}
                              aria-label={`Move phase ${label || "(none)"} up`}
                              title="Move this phase up"
                              onClick={() => onMoveGroup(group.phase, -1)}
                            >
                              <ChevronUp className="h-3.5 w-3.5" />
                            </Button>
                            <Button
                              type="button"
                              variant="ghost"
                              size="icon"
                              className="h-6 w-6 text-slate-400 hover:text-slate-900"
                              disabled={groupIndex === groups.length - 1}
                              aria-label={`Move phase ${label || "(none)"} down`}
                              title="Move this phase down"
                              onClick={() => onMoveGroup(group.phase, 1)}
                            >
                              <ChevronDown className="h-3.5 w-3.5" />
                            </Button>
                          </span>
                        )}
                      </div>
                    </TableCell>
                  </TableRow>,
                ]

                // AC2 — the phase's procedure area, between the header and this
                // phase's lines, for a NAMED phase only. A sibling row in the
                // SAME flat keyed list, never a wrapper.
                if (named && procedureOpen) {
                  rows.push(
                    <PhaseProcedureRow
                      key={`phase-procedure:${group.phaseId}`}
                      label={label}
                      text={procedures.phaseProcedure(group.phaseId)}
                      readOnly={readOnly}
                      columnCount={visibleColumnCount}
                      onSave={(text) => procedures.savePhase(group.phaseId, text)}
                    />,
                  )
                }

                if (collapsed) {
                  // AC4 — a collapsed phase renders no data row; its header and
                  // subtotal stay and the header says how many lines are
                  // hidden. THE ROW NUMBERS ARE STILL THE GRID'S FLAT 1..N, so
                  // the counter is advanced past the rows nobody can see:
                  // collapsing must not renumber the rows that remain.
                  rowNumber += group.rows.length
                } else {
                  group.rows.forEach((row, indexInGroup) => {
                    rowNumber += 1
                    // MP-691: an EXPANDED pre-mix line emits its read-only
                    // detail rows as SIBLINGS after itself, inside this same one
                    // flat keyed list. They are keyed by expansion path, the data
                    // rows are still keyed by `row.id`, and the grid gains no new
                    // parent — which keeps the focus guarantees documented above
                    // intact.
                    const tree =
                      row.premixFormulaId === null
                        ? undefined
                        : premixTreeById.get(row.premixFormulaId)
                    const lineRowNumber = rowNumber
                    rows.push(
                      <CompositionRow
                        key={row.id}
                        row={row}
                        rowNumber={lineRowNumber}
                        siteData={
                          row.rawMaterialId ? siteDataById.get(row.rawMaterialId) : undefined
                        }
                        isVisible={isVisible}
                        referenceWeightG={referenceWeightG}
                        qspPercent={qspPercent}
                        phaseLabel={label}
                        phaseSuggestions={phaseSuggestions}
                        inciNameTypeId={inciNameTypeId}
                        inciNameTypeOptions={inciNameTypes}
                        industrialSiteId={industrialSiteId}
                        premixPrice={premixPriceByLineId.get(row.id)}
                        premixTotalPercent={premixTotalByLineId.get(row.id)}
                        premixWarningCause={
                          row.premixFormulaId === null
                            ? undefined
                            : premixWarningByFormulaId.get(row.premixFormulaId)
                        }
                        isPremixFormula={isPremixFormula}
                        expanded={expansion.isExpanded(row.id)}
                        canExpand={tree !== undefined}
                        onToggleExpand={expansion.toggle}
                        onRequestNotIncludedLevel={onRequestNotIncludedLevel}
                        readOnly={readOnly}
                        canMoveUp={indexInGroup > 0}
                        canMoveDown={indexInGroup < group.rows.length - 1}
                        dragging={draggedRowId === row.id}
                        panelOpen={
                          (row.rawMaterialId !== null &&
                            row.rawMaterialId === selectedRawMaterialId) ||
                          // MP-691 AC14: matched on the FORMULA for a pre-mix
                          // line, exactly as the raw-material case is matched on
                          // the material. One expression and still ONE
                          // background class, so the drag-and-drop and the row's
                          // own hover are untouched.
                          (row.premixFormulaId !== null &&
                            row.premixFormulaId === selectedFormulaId)
                        }
                        hasInstruction={procedures.hasLineInstruction(row.id)}
                        instructionText={procedures.lineInstruction(row.id)}
                        instructionOpen={procedures.isLineOpen(row.id)}
                        onToggleInstruction={procedures.toggleLineOpen}
                        onOpenRawMaterial={onOpenRawMaterial}
                        onOpenFormula={onOpenFormula}
                        onPatch={onPatch}
                        onConfirmPhaseChange={onConfirmPhaseChange}
                        onSelectCandidate={onSelectCandidate}
                        onSearchCandidates={onSearchCandidates}
                        onLoadLotOptions={onLoadLotOptions}
                        onOpenAdvancedSearch={onOpenAdvancedSearch}
                        onRequestDelete={onRequestDelete}
                        onMove={onMoveRow}
                        onAdvanceFromPercent={onAdvanceFromPercent}
                        onPhaseCommitted={onPhaseCommitted}
                        onDragStart={setDraggedRowId}
                        onDragEnd={() => setDraggedRowId(null)}
                        onDropOn={(targetRowId) => {
                          if (draggedRowId && draggedRowId !== targetRowId) {
                            onDropRowOn(draggedRowId, targetRowId)
                          }
                          setDraggedRowId(null)
                        }}
                      />,
                    )
                    // AC3 — this line's instruction area, directly under it and
                    // keyed by the LINE's id, so a reorder, a re-phasing or a
                    // rename leaves it where it belongs. It sits ABOVE an
                    // expanded pre-mix's detail rows: the instruction belongs to
                    // the line, the detail rows to the pre-mix it names.
                    if (procedures.isLineOpen(row.id)) {
                      rows.push(
                        <LineInstructionRow
                          key={`line-instruction:${row.id}`}
                          materialName={
                            row.premixFormulaId === null ? row.commercialName : row.premixName
                          }
                          text={procedures.lineInstruction(row.id)}
                          readOnly={readOnly}
                          columnCount={visibleColumnCount}
                          onSave={(text) => procedures.saveLine(row.id, text)}
                        />,
                      )
                    }
                    if (tree !== undefined && expansion.isExpanded(row.id)) {
                      rows.push(
                        ...renderPremixDetailRows({
                          rows: premixDetailRows(row, tree, qspPercent, PREMIX_MAX_DEPTH),
                          isExpanded: expansion.isExpanded,
                          onToggle: expansion.toggle,
                          rowNumber: lineRowNumber,
                          isVisible,
                          selectedFormulaId,
                          onOpenFormula,
                        }),
                      )
                    }
                  })
                }

                return rows
              })
            )}
          </TableBody>
        </Table>
      </div>

      {readOnly ? null : (
        <div className="flex items-center gap-3">
          <Button type="button" variant="outline" size="sm" onClick={onAddRow}>
            <Plus className="mr-1.5 h-3.5 w-3.5" />
            Add ingredient
          </Button>
          <p className="text-[11.5px] text-slate-600">
            Type <span className="font-semibold">QSP</span> in the % cell to make a row the QSP
            ingredient. Enter or Tab in % moves to the next row and creates one when needed. Drag a
            row onto another to move it there and adopt that row&apos;s phase. A raw material can be
            chosen by name or by its <span className="font-semibold">RM code</span> — both cells
            search the same materials. Drag a column&apos;s right-hand border to resize it (or focus
            it and use the arrow keys).
          </p>
        </div>
      )}
    </div>
  )
}
