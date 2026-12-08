// src/domains/formulation/features/formulas/description/components/composition/premix-detail-rows.tsx
"use client"

import * as React from "react"
import { ChevronDown, ChevronRight } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { TableCell, TableRow } from "@/shared/ui/table"
import { PremixBadge } from "../../../components/premix-badge"
import { isPremixLine } from "../../../lib/composition-math"
import type { PremixDetailRow } from "../../../lib/composition-math"
import { INCI_VISIBLE_LIMIT } from "../../../lib/inci-names"
import {
  COMPOSITION_COLUMNS,
  type CompositionColumnId,
} from "../../../lib/composition-columns"
// The two §5.3 levels in the user's words, declared once beside their union, so
// the level a formulator chose in `NotIncludedLevelDialog` is stated here in the
// same vocabulary the grid row above uses rather than a second wording of the
// same answer.
import { NOT_INCLUDED_LEVEL_LABELS } from "../../../types"
import type { SelectedFormula } from "../../../types"
import { FORMULA_PANEL_ID } from "./formula-panel"

/** How far one nesting level indents the ingredient's name, in px. */
const INDENT_PER_LEVEL = 16

/**
 * The DOM id of a nested pre-mix's panel trigger (MP-691 AC14), keyed by its
 * EXPANSION PATH rather than by its formula id: the same nested pre-mix can
 * appear under two different lines, and focus has to come back to the one that
 * was actually clicked.
 */
function premixNodeTriggerId(path: string): string {
  return `premix-node-${path}`
}

export interface RenderPremixDetailRowsArgs {
  /** Every node of the line's tree, flattened DEPTH-FIRST by `premixDetailRows`. */
  rows: readonly PremixDetailRow[]
  isExpanded: (path: string) => boolean
  onToggle: (path: string) => void
  /** The pre-mix line's number in the grid, for the rows' accessible names. */
  rowNumber: number
  /**
   * Which columns the grid is currently rendering (MP-733).
   *
   * THESE ROWS MUST FOLLOW THE SAME LIST AS THE DATA ROWS, cell for cell: the
   * grid is `table-fixed` with a `<colgroup>`, so a detail row that still
   * rendered a hidden column's cell would knock every figure below it out of its
   * column. That is also why the cells are built BY COLUMN ID below instead of
   * being written out positionally as they were before MP-733.
   */
  isVisible: (id: CompositionColumnId) => boolean
  /**
   * The formula the side panel is showing, or null — so a nested pre-mix whose
   * formula is open can say so with `aria-expanded` / `aria-controls`.
   */
  selectedFormulaId: string | null
  /**
   * Opens a nested pre-mix in the read-only formula panel (MP-691 AC14), down to
   * the fifth level. The trigger's own DOM id travels with it so focus returns
   * there when the panel closes.
   *
   * THESE ROWS STAY READ-ONLY. This opens a panel and writes nothing — the same
   * category as the disclosure beside it, not an edit.
   */
  onOpenFormula: (triggerId: string, formula: SelectedFormula) => void
}

/**
 * The read-only (+) detail of a pre-mix line (AC8): the pre-mix's ingredients,
 * indented by depth, with their INCI names and their percentage IN THE FINAL
 * FORMULA. A nested pre-mix carries its own (+) and opens the same way, down to
 * 5 levels.
 *
 * NOTHING HERE IS EDITABLE — no input and no checkbox. The only two buttons are
 * the disclosure and (since MP-691 AC14) a nested pre-mix's NAME, which opens
 * that formula in the read-only side panel: both show what is already stored and
 * write nothing. That is the ticket's rule, not an omission: a pre-mix is never
 * changed from a formula that uses it. To change one you open it as a formula —
 * which the panel's "Open full page" link now offers in a new tab — where the
 * existing §4.5 impact alert tells you how many formulas use it.
 *
 * IT IS A FUNCTION, NOT A COMPONENT, and the verb in its name says so. The grid
 * calls it and spreads the result into its OWN flat keyed list, so these rows
 * are SIBLINGS of the data rows. Wrapping them in an element or a keyed Fragment
 * would re-introduce the per-group parent `composition-grid.tsx` documents at
 * length — React does not move a child between parents, and that is what cost
 * MP-690 its keyboard focus the first time round.
 *
 * It composes the shared `Table` primitives the grid itself composes, and is
 * deliberately NOT built on `ExpandableDataTable` / `SimpleDataTable`: those are
 * list tables and can express neither the grid's `<colgroup>` widths nor its
 * interleaved phase headers, so their rows would not line up with these.
 */
export function renderPremixDetailRows({
  rows,
  isExpanded,
  onToggle,
  rowNumber,
  isVisible,
  selectedFormulaId,
  onOpenFormula,
}: RenderPremixDetailRowsArgs): React.ReactElement[] {
  // ONE FORWARD PASS. The rows arrive depth-first, so a node always follows its
  // parent: a node is visible when its parent is visible AND expanded, and
  // depth 1 is visible because the caller only renders anything at all when the
  // LINE itself is expanded.
  const visibleParents = new Set<string>()
  const elements: React.ReactElement[] = []

  for (const row of rows) {
    if (row.depth > 1 && !visibleParents.has(row.parentPath)) continue
    if (row.hasChildren && isExpanded(row.path)) visibleParents.add(row.path)

    // The SAME derivation the grid applies to a composition line: an ingredient
    // is a nested pre-mix when it references one, and nothing else says so.
    const isNestedPremix = isPremixLine(row)
    const expanded = isExpanded(row.path)
    const inciShown = row.inciNames.slice(0, INCI_VISIBLE_LIMIT)
    const inciHidden = row.inciNames.length - inciShown.length

    // ONE CELL PER COLUMN ID, rendered below in table order and filtered by
    // `isVisible` (MP-733). It was eleven positional `<TableCell>`s until the
    // columns became hideable; a positional list cannot survive a hidden column,
    // because the grid is `table-fixed` and these rows have to line up with the
    // data rows above them cell for cell.
    //
    // THE SIX MP-733 CELLS ARE EMPTY HERE, for the reason RM code always was: an
    // ingredient INSIDE a pre-mix has no resolved supplier, manufacturer, CAS,
    // function, status or origin in this formula — the pre-mix is weighed as one
    // line, and its own ingredients' facts are read by opening it as a formula.
    const cellByColumnId: Record<CompositionColumnId, React.ReactNode> = {
      /* # */
      index: <TableCell key="index" className="px-1 py-1" />,
      /* Phase — a pre-mix's ingredients have no phase in THIS formula. */
      phase: <TableCell key="phase" className="px-1 py-1" />,
      /* Ingredient name, indented by its nesting depth. */
      rawMaterial: (
        <TableCell key="rawMaterial" className="px-1 py-1">
          <div
            className="flex items-center gap-1"
            style={{ paddingLeft: INDENT_PER_LEVEL * row.depth }}
          >
            {row.hasChildren ? (
              <Button
                type="button"
                variant="ghost"
                size="icon"
                // Out of the tab order, like the pre-mix line's own disclosure:
                // the grid's documented walk addresses the five EDITABLE CELLS
                // of a composition row, and a disclosure is not one of them.
                //
                // THE NESTED PRE-MIX'S NAME BESIDE IT *IS* FOCUSABLE, on
                // purpose (MP-691 AC14): opening a formula read-only is a
                // keyboard-reachable action, and the feature doc positively
                // permits a focusable non-input element in a row. What these
                // rows still add no stop for is EXPANDING — a gesture the mouse
                // has and the walk does not.
                tabIndex={-1}
                className="h-5 w-5 shrink-0 text-slate-400 hover:text-slate-900"
                aria-expanded={expanded}
                aria-label={`${expanded ? "Hide" : "Show"} the ingredients of ${row.name}, row ${rowNumber}`}
                title="Show this pre-mix's ingredients (read-only)"
                onClick={() => onToggle(row.path)}
              >
                {expanded ? (
                  <ChevronDown className="h-3 w-3" />
                ) : (
                  <ChevronRight className="h-3 w-3" />
                )}
              </Button>
            ) : (
              <span className="h-5 w-5 shrink-0" aria-hidden />
            )}
            {/* A NESTED PRE-MIX'S NAME IS A PANEL TRIGGER (MP-691 AC14), down to
                the fifth level — the trigger is the NAME because that is what
                this cell shows: these rows have never carried a code chip, and a
                node carries `premixFormulaId` and `name` ONLY (no code, no
                status, no site), so the panel's own formula-by-id read supplies
                the rest rather than this view inventing it or a backend field
                being added for it.

                Everything else about these rows is unchanged: still read-only,
                still one cell per rendered column, still no editable
                control. */}
            {isNestedPremix ? (
              <button
                type="button"
                id={premixNodeTriggerId(row.path)}
                title={`Open ${row.name || "this pre-mix"} (read-only)`}
                aria-expanded={row.premixFormulaId === selectedFormulaId}
                aria-controls={
                  row.premixFormulaId === selectedFormulaId ? FORMULA_PANEL_ID : undefined
                }
                onClick={() =>
                  onOpenFormula(premixNodeTriggerId(row.path), {
                    id: row.premixFormulaId,
                    name: row.name,
                    code: "",
                    status: "",
                    industrialSiteName: "",
                  })
                }
                className="truncate rounded text-left text-[12px] text-slate-600 underline decoration-slate-400 underline-offset-2 hover:text-blue-700 hover:decoration-blue-400"
              >
                {row.name || "—"}
              </button>
            ) : (
              <span className="truncate text-[12px] text-slate-600">{row.name || "—"}</span>
            )}
            {isNestedPremix ? <PremixBadge className="shrink-0 text-[10px]" /> : null}
          </div>
        </TableCell>
      ),
      /* RM code — not resolved for an ingredient inside a pre-mix. */
      rmCode: <TableCell key="rmCode" className="px-2 py-1" />,
      /* MP-733's six, all empty here — see the note above the record. */
      supplier: <TableCell key="supplier" className="px-2 py-1" />,
      manufacturer: <TableCell key="manufacturer" className="px-2 py-1" />,
      /* THE PERCENTAGE IN THE FINAL FORMULA (AC8): the line's percentage times
         this ingredient's share, compounded through every level. It is in the
         `%` column, where every other row's percentage is and where AC8's
         reader looks for it. */
      percent: (
        <TableCell key="percent" className="px-1 py-1 text-right">
          <span
            className="text-[11.5px] font-medium text-slate-900"
            title="Percentage in the final formula"
          >
            {row.percentInFinalFormula === null
              ? "—"
              : `${row.percentInFinalFormula.toFixed(2)} %`}
          </span>
        </TableCell>
      ),
      /* The share inside its OWN pre-mix, as entered — the figure AC8 does NOT
         ask for, so it is muted, labelled, and kept out of the `%` column so
         the two can never be read as one. There is no quantity to weigh on a
         detail row: the pre-mix is weighed as ONE line, not per ingredient. */
      quantity: (
        <TableCell key="quantity" className="px-2 py-1 text-right">
          {/* `truncate` rather than a wrap: the column is resizable down to
              90 px, and a figure bleeding into the Price cell beside it would be
              worse than an ellipsis with the whole label on hover. */}
          <span
            className="block truncate text-[11px] text-slate-600"
            title="Share inside its pre-mix"
          >
            {row.percentInPremix.toFixed(2)} % in pre-mix
          </span>
        </TableCell>
      ),
      /* Price — the pre-mix LINE carries the resolved figure; an ingredient's
         own price is not shown, because the ticket asks for the line's price
         and the ingredients' percentages, not a second cost breakdown. */
      price: <TableCell key="price" className="px-2 py-1" />,
      /* INCI — the ingredient's own names, capped like `InciCell` caps a raw
         material's, with the whole list on hover. They arrive already
         resolved and ordered, so `InciCell` itself (which takes a
         `RawMaterialSiteData`) does not fit here. */
      inci: (
        <TableCell key="inci" className="px-2 py-1">
          {row.inciNames.length === 0 ? (
            <span className="text-[12px] text-slate-400">—</span>
          ) : (
            <span
              className="line-clamp-1 text-[12px] text-slate-600"
              title={row.inciNames.join(", ")}
            >
              {inciShown.join(" · ")}
              {inciHidden > 0 ? (
                <span className="pl-1 font-medium text-slate-400">+{inciHidden}</span>
              ) : null}
            </span>
          )}
        </TableCell>
      ),
      cas: <TableCell key="cas" className="px-2 py-1" />,
      functions: <TableCell key="functions" className="px-2 py-1" />,
      internalStatus: <TableCell key="internalStatus" className="px-2 py-1" />,
      origins: <TableCell key="origins" className="px-2 py-1" />,
      /* Lot — a lot belongs to a weighed line, not to an ingredient of one. */
      lot: <TableCell key="lot" className="px-1 py-1" />,
      /* Not included (AC-E2) — THIS INGREDIENT'S OWN exclusion, recorded inside
         the pre-mix that contains it, which is a different fact from the
         pre-mix LINE's flag one row above: the line says the pre-mix is left
         out of THIS formula's documents, this says one ingredient was left
         out where the pre-mix itself is formulated. It is the only place that
         second fact can be read, which is why it is shown here.

         TEXT, NEVER A CONTROL. AC8 makes the whole (+) view read-only — the
         disclosure in the name cell is its one button — so there is no
         checkbox and nothing to click: changing it means opening the pre-mix
         as a formula. An ingredient that is not excluded renders NOTHING, as
         this cell always did, so the column stays quiet on the ordinary row.

         Same cell, no new column: the grid is `table-fixed` with a
         `<colgroup>`, so an extra cell here would knock every detail row out
         of alignment with the data rows. */
      notIncluded: (
        <TableCell key="notIncluded" className="px-2 py-1">
          {row.notIncluded ? (
            <span
              className="flex flex-col leading-tight"
              title="Not included in its own pre-mix"
            >
              <span className="text-[11.5px] font-medium text-slate-600">Not included</span>
              {row.notIncludedLevel !== null ? (
                // The dialog's OWN WORDS for the two levels, so §5.3 reads the
                // same wherever it is answered or stated.
                <span className="text-[10.5px] text-slate-400">
                  {NOT_INCLUDED_LEVEL_LABELS[row.notIncludedLevel]}
                </span>
              ) : null}
            </span>
          ) : null}
        </TableCell>
      ),
      /* Row actions — a detail row has none: it is read-only, and the one
         action it does carry (the disclosure) is in the name cell with the
         name it opens. */
      actions: <TableCell key="actions" className="px-1 py-1" />,
    }

    elements.push(
      <TableRow
        key={row.path}
        // SUBORDINATION IS CARRIED BY INDENT AND TYPE, NOT BY A FILL. These rows
        // used to sit on `bg-slate-50/60`; the page's surface system now keeps
        // exactly two grey fills (the table's header row and the §4.4 lock
        // banner), so a third one here would read as the grey wash the PO had
        // removed. What marks them instead is the ingredient name's indent, the
        // secondary text colour, and the empty cells either side of the figures.
        // `hover:bg-transparent` cancels `TableRow`'s own `hover:bg-muted/50`:
        // there is nothing here to act on, and a row that lights up under the
        // cursor reads as one that can be.
        className="hover:bg-transparent"
      >
        {COMPOSITION_COLUMNS.filter((column) => isVisible(column.id)).map(
          (column) => cellByColumnId[column.id],
        )}
      </TableRow>,
    )
  }

  return elements
}
