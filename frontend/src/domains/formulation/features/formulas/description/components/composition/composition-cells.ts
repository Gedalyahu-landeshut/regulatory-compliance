// src/domains/formulation/features/formulas/description/components/composition/composition-cells.ts

import type { CompositionColumnId } from "../../../lib/composition-columns"

/**
 * The editable cells of a composition row, in tab order.
 *
 * `code` is the RM-code cell — the raw material's code AT THIS SITE, which the
 * column header calls "RM code" (PO, 2026-09-30) precisely because repo-wide
 * `siteCode` means the SITE's own code. It is a SECOND ENTRY POINT for choosing
 * the row's raw material — by that code rather than by its name (PO request,
 * same day). It searches the same candidates as `rm`, so one
 * search serves both cells, and it is a normal tab stop in its own column
 * position: the grid's headline feature is keyboard-only entry, so a cell the
 * keyboard cannot reach would be incoherent.
 *
 * THIS WIDENS THE DOCUMENTED WALK from four stops to five —
 * Phase -> Raw material -> RM code -> % -> Lot. AC2/AC13 still say read-only
 * columns ("site code", qty, price, INCI) are not tab stops; that column — the
 * one the ticket calls "Site Code (read-only)" and the grid now labels "RM code"
 * — is no longer read-only, so the clause is superseded for this one column and
 * the deviation is recorded in the design doc (§8 and §12) pending a PO
 * amendment. The other three columns are unchanged.
 */
export type CompositionCell = "phase" | "rm" | "code" | "pct" | "lot"

/** The documented walk, in tab order. */
const COMPOSITION_CELL_WALK: readonly CompositionCell[] = ["phase", "rm", "code", "pct", "lot"]

/** Which COLUMN each editable cell lives in — so a hidden column is a cell that is not there. */
const CELL_COLUMN_ID: Record<CompositionCell, CompositionColumnId> = {
  phase: "phase",
  rm: "rawMaterial",
  code: "rmCode",
  pct: "percent",
  lot: "lot",
}

/**
 * The cells a PRE-MIX line does not render, in either mode (MP-691).
 *
 * A pre-mix line's Raw material cell is its code chip plus the (+) that opens
 * its ingredients, and its RM code cell is empty — deliberately, so that "a
 * stored pre-mix line has NO cell from which its reference can be changed"
 * (see `composition-row.tsx`, Raw material and RM code). Neither is a
 * `SuggestInput`, so neither holds an input that can take focus: a VISIBLE
 * Raw material column says nothing about whether THIS row renders a cell in it.
 */
const PREMIX_ABSENT_CELLS: readonly CompositionCell[] = ["rm", "code"]

/**
 * The cell a programmatic focus placement should actually land on, given which
 * columns the user is showing (MP-733) AND which row it is aiming at.
 *
 * WHY EVERY PLACEMENT GOES THROUGH THIS. `focusCell` below is a no-op when its
 * input is absent, and four of the grid's placements aim at the Phase cell —
 * Enter or Tab in a % cell, the row those keys create, the Add row button and
 * the row after a delete. Phase is HIDEABLE since MP-733, so aiming at a fixed
 * cell id meant that hiding Phase left Enter and Tab in the % cell with nothing
 * to move to: the row handler has already called `preventDefault`, so the
 * formulator could not leave the cell at all, and a created or deleted row put
 * the cursor nowhere. Keyboard-only entry is this grid's headline feature, so
 * the target is resolved against what is really on screen instead.
 *
 * WHICH IS TWO FACTS, NOT ONE — the visible COLUMNS and the TARGET ROW. A
 * composition row does not render the same editable cells on every line: on a
 * pre-mix line the `rm` and `code` inputs are absent by design (see
 * `PREMIX_ABSENT_CELLS` above), so resolving against the columns alone
 * reinstated exactly the trap this function exists to close — Phase hidden
 * resolved to Raw material, which on a pre-mix target is nothing, and the %
 * cell swallowed Enter and Tab again. `targetIsPremixLine` is therefore
 * REQUIRED: a placement that cannot state what row it is aiming at cannot
 * promise the cell exists, and a future one must not be able to omit it
 * silently.
 *
 * It walks FORWARD from the desired cell in the documented order above — Phase
 * hidden therefore means Raw material, Phase hidden on a pre-mix line means %,
 * and Phase and RM code hidden means % — and only then back, which can arise
 * for `lot` alone. % IS THE GUARANTEED LANDING CELL: it is not hideable (AC2)
 * and its input is unconditional in edit mode, on a pre-mix line as much as on
 * a raw-material one. (Raw material is not hideable either, but it is NOT
 * always there to receive focus, which is the whole point above.) So the final
 * fallback is unreachable; it returns the desired cell, i.e. today's no-op,
 * rather than asserting.
 */
export function visibleCompositionCell(
  desired: CompositionCell,
  isVisible: (id: CompositionColumnId) => boolean,
  targetIsPremixLine: boolean,
): CompositionCell {
  const rendered = (cell: CompositionCell): boolean =>
    isVisible(CELL_COLUMN_ID[cell]) &&
    !(targetIsPremixLine && PREMIX_ABSENT_CELLS.includes(cell))
  const start = COMPOSITION_CELL_WALK.indexOf(desired)
  for (let index = start; index < COMPOSITION_CELL_WALK.length; index += 1) {
    const cell = COMPOSITION_CELL_WALK[index]
    if (rendered(cell)) return cell
  }
  for (let index = start - 1; index >= 0; index -= 1) {
    const cell = COMPOSITION_CELL_WALK[index]
    if (rendered(cell)) return cell
  }
  return desired
}

/**
 * The DOM id of one editable cell.
 *
 * The grid moves focus by id rather than by ref because the target frequently
 * does not exist yet at the moment the move is decided — creating a row and
 * focusing its Phase cell happens across a React commit. Ids survive that;
 * a ref captured before the commit does not.
 */
export function cellId(rowId: string, cell: CompositionCell): string {
  return `ing-${rowId}-${cell}`
}

/**
 * The DOM id of a READ-MODE Raw material cell's trigger — the button that opens
 * the raw-material side panel.
 *
 * It is a separate id from `cellId(rowId, "rm")` on purpose: that one belongs to
 * an editable cell, and `focusCell` below focuses it as an input and selects its
 * text, which is meaningless for a button. The tab uses this id to put focus
 * back on the trigger when the panel it opened is closed.
 */
export function rawMaterialTriggerId(rowId: string): string {
  return `ing-${rowId}-rm-trigger`
}

/**
 * Focuses a cell and selects its text, so typing replaces the previous value.
 * Does nothing when the cell is absent — a READ-ONLY grid renders no inputs,
 * whichever of the two sources made it read-only (the §4.4 status lock, or
 * the grid's Read mode), and a removed row's cells are gone.
 */
export function focusCell(rowId: string, cell: CompositionCell): void {
  const element = document.getElementById(cellId(rowId, cell))
  if (!(element instanceof HTMLInputElement)) return
  element.focus()
  element.select()
}
