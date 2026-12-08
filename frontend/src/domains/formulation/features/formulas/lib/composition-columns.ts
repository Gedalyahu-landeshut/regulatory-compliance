// src/domains/formulation/features/formulas/lib/composition-columns.ts

/**
 * The composition grid's columns and their widths — ONE declaration, imported by
 * the grid that renders them and by the hook that persists the user's drags.
 *
 * WHY THIS FILE EXISTS AT ALL. The widths used to be Tailwind `w-*` classes on
 * the `<TableHead>`s (`w-10`, `w-32`, `w-40`, `w-28`, `w-36`) — and they were
 * declared and then ignored: `shared/ui/table.tsx` renders every table in the
 * app with `table-auto`, and under `table-layout: auto` an explicit width is a
 * hint the browser may override from the content. Every column came out roughly
 * the same. The grid now applies `table-fixed` **to itself** (the shared
 * primitive's default is untouched, since every other table in the app renders
 * through it) and drives the widths from a `<colgroup>`, which is what makes a
 * declared width real — and, once real, draggable.
 *
 * WHY PIXELS, AND ONE FILL COLUMN. Under `table-fixed`, if every column had a
 * width and the table were wider than their sum, the browser would spread the
 * slack over ALL columns proportionally, so a drag of 50 px would move the
 * border by something other than 50 px. Pinning the table to the exact sum
 * avoided that but left a blank band to the right of the grid on a wide screen.
 * So the table is 100% of its card with the column sum as its MINIMUM, and
 * exactly one column — `FILL_COLUMN_ID` below — has no width in the
 * `<colgroup>`: it takes all the slack, every other column renders at exactly
 * its set width, and drags on those land 1:1. The fill column's set width is
 * its minimum; its resize handle starts a drag from its rendered width (see
 * `column-resize-handle.tsx`). The existing `overflow-x-auto` wrapper still
 * scrolls when the card is narrower than the sum.
 *
 * `minWidth` exists so a column cannot be dragged to zero and become
 * unrecoverable; `maxWidth` bounds the other direction and gives the resize
 * handle a meaningful `aria-valuemax`.
 *
 * WHICH COLUMNS ARE SHOWN IS ALSO DECLARED HERE (MP-733). Each column carries
 * `hideable` (may the Columns control hide it) and `defaultVisible` (does a user
 * who never touched the control see it), and `visibleCompositionColumns` below
 * is the one list the `<colgroup>`, the header row, every body cell and every
 * full-width `colSpan` are derived from. Two invariants hold it together:
 *   * `FILL_COLUMN_ID` (Raw material) is NOT hideable, so the `<colgroup>`
 *     always has exactly one width-less `<col>` and drags on the others keep
 *     landing 1:1;
 *   * `compositionTableWidth` sums the VISIBLE columns only, so seventeen
 *     possible columns cannot pin the table wider than its card for a user who
 *     shows eleven of them.
 */
export type CompositionColumnId =
  | "index"
  | "phase"
  | "rawMaterial"
  | "rmCode"
  | "supplier"
  | "manufacturer"
  | "percent"
  | "quantity"
  | "price"
  | "inci"
  | "cas"
  | "functions"
  | "internalStatus"
  | "origins"
  | "lot"
  | "notIncluded"
  | "actions"

export interface CompositionColumn {
  id: CompositionColumnId
  /**
   * Names the column in the resize handle's accessible name and its tooltip.
   * The header cell renders its own visible label; this is not it, because the
   * INCI header is a label *plus* a control and the `#` and actions headers have
   * no text at all.
   */
  label: string
  defaultWidth: number
  minWidth: number
  maxWidth: number
  /**
   * Whether the user may resize it. FALSE for the `#` column and the row-actions
   * column: both are sized to their glyphs (two digits and a grip; three icon
   * buttons) and have no content that can want more or less room.
   */
  resizable: boolean
  /**
   * Whether the Columns control may hide it (MP-733 AC2).
   *
   * FALSE for four columns: `rawMaterial` and `percent` (AC2 — without them the
   * grid makes no sense), `actions` (AC2's row actions) and `index` (PO,
   * 2026-10-24 — the `#` cell carries the drag grip, so hiding it would take the
   * mouse reorder away with it). Everything else is hideable, "Not included"
   * included (same decision).
   *
   * `rawMaterial` being non-hideable is also load-bearing for the LAYOUT: it is
   * `FILL_COLUMN_ID`, so the `<colgroup>` always has exactly one width-less
   * `<col>` and drags on every other column keep landing 1:1.
   */
  hideable: boolean
  /**
   * Whether a user who has never used the Columns control sees it (MP-733 AC3).
   *
   * TRUE for the eleven columns of today, FALSE for the six MP-733 added: the
   * default view must be exactly today's grid.
   */
  defaultVisible: boolean
}

/**
 * In render order, left to right. The sum of `defaultWidth` is the grid's
 * default table width.
 */
export const COMPOSITION_COLUMNS: readonly CompositionColumn[] = [
  // Row number + drag grip: two glyphs, nothing else ever.
  { id: "index", label: "Row number", defaultWidth: 44, minWidth: 44, maxWidth: 44, resizable: false, hideable: false, defaultVisible: true },
  // Short labels — "A", "AQUEOUS".
  { id: "phase", label: "Phase", defaultWidth: 110, minWidth: 70, maxWidth: 400, resizable: true, hideable: true, defaultVisible: true },
  // The longest content in the grid ("Caprylic/Capric Triglyceride") plus the
  // status chip and the advanced-search magnifier: the widest column.
  { id: "rawMaterial", label: "Raw material", defaultWidth: 300, minWidth: 160, maxWidth: 700, resizable: true, hideable: false, defaultVisible: true },
  // "PAR-AQ01", with the amber "no code for this site" note wrapping beneath it.
  { id: "rmCode", label: "RM code", defaultWidth: 150, minWidth: 100, maxWidth: 400, resizable: true, hideable: true, defaultVisible: true },
  // MP-733 — THE SUPPLIER OF THE FORMULA'S SITE, like the code and the price
  // beside it: `RawMaterialSiteData.supplierName`, already served. A company
  // name, so it is sized like one.
  { id: "supplier", label: "Supplier", defaultWidth: 170, minWidth: 110, maxWidth: 400, resizable: true, hideable: true, defaultVisible: false },
  // MP-733 — the manufacturer AND ITS SITE beneath it, which is why this is the
  // widest of the six: two lines of company name. Global per material, not per
  // site ("The manufacturer is the same for all sites").
  { id: "manufacturer", label: "Manufacturer", defaultWidth: 180, minWidth: 120, maxWidth: 400, resizable: true, hideable: true, defaultVisible: false },
  // "100.00" plus the QSP sub-line.
  { id: "percent", label: "% (w/w)", defaultWidth: 90, minWidth: 80, maxWidth: 300, resizable: true, hideable: false, defaultVisible: true },
  // "70.000 g".
  { id: "quantity", label: "Qty to weigh", defaultWidth: 110, minWidth: 90, maxWidth: 300, resizable: true, hideable: true, defaultVisible: true },
  // "410.00 EUR/kg".
  { id: "price", label: "Price", defaultWidth: 130, minWidth: 100, maxWidth: 300, resizable: true, hideable: true, defaultVisible: true },
  // Three `·`-joined names plus "+N": second widest.
  { id: "inci", label: "INCI", defaultWidth: 220, minWidth: 140, maxWidth: 700, resizable: true, hideable: true, defaultVisible: true },
  // MP-733 — the CAS numbers of the material's ACTIVE composition. Already
  // served as ONE comma-separated string ordered most concentrated first
  // (`RawMaterialSiteData.casNumber`), so there is nothing to re-order here.
  { id: "cas", label: "CAS", defaultWidth: 170, minWidth: 110, maxWidth: 400, resizable: true, hideable: true, defaultVisible: false },
  // MP-733 — the Function Inventory entries of the material's substances, each
  // listed once. MP-732 will narrow this to the functions SELECTED in the
  // formula, which changes the column's data source and not the column.
  { id: "functions", label: "Functions", defaultWidth: 180, minWidth: 120, maxWidth: 500, resizable: true, hideable: true, defaultVisible: false },
  // MP-733 — the material's internal status, rendered as the coloured chip the
  // ingredient suggestion list already builds from the same served pair.
  { id: "internalStatus", label: "Internal status", defaultWidth: 130, minWidth: 100, maxWidth: 300, resizable: true, hideable: true, defaultVisible: false },
  // MP-733 — the main origins with their percentages, one per line.
  { id: "origins", label: "Origins", defaultWidth: 170, minWidth: 110, maxWidth: 400, resizable: true, hideable: true, defaultVisible: false },
  { id: "lot", label: "Lot", defaultWidth: 130, minWidth: 90, maxWidth: 400, resizable: true, hideable: true, defaultVisible: true },
  // MP-691 §5.3: a checkbox and the stored level beneath it. NOT RESIZABLE, for
  // the same reason as the `#` and row-actions columns — a checkbox has no
  // content that can want more or less room. HIDEABLE since MP-733 (PO,
  // 2026-10-24): "lot, price" were the columns the ticket names as unused by
  // some, and this one is in the same category.
  { id: "notIncluded", label: "Not included", defaultWidth: 90, minWidth: 80, maxWidth: 140, resizable: false, hideable: true, defaultVisible: true },
  // Three icon buttons.
  { id: "actions", label: "Row actions", defaultWidth: 110, minWidth: 110, maxWidth: 110, resizable: false, hideable: false, defaultVisible: true },
]

/**
 * The column that takes the card's leftover width when the columns add up to
 * less than the card. Its set width is then a MINIMUM, not an exact width.
 * Raw material, because its input stretches to fill the room; INCI would not
 * use it, since it shows at most three names whatever its width (AC17).
 */
export const FILL_COLUMN_ID: CompositionColumnId = "rawMaterial"

/**
 * The same columns by id. A `Record` rather than a `Map` so that indexing it with
 * a `CompositionColumnId` yields a `CompositionColumn` and not a
 * `CompositionColumn | undefined` the header markup would have to guard.
 */
export const COMPOSITION_COLUMN_BY_ID: Record<CompositionColumnId, CompositionColumn> =
  COMPOSITION_COLUMNS.reduce((byId, column) => {
    byId[column.id] = column
    return byId
  }, {} as Record<CompositionColumnId, CompositionColumn>)

export type CompositionColumnWidths = Record<CompositionColumnId, number>

export const DEFAULT_COMPOSITION_COLUMN_WIDTHS: CompositionColumnWidths =
  COMPOSITION_COLUMNS.reduce((widths, column) => {
    widths[column.id] = column.defaultWidth
    return widths
  }, {} as CompositionColumnWidths)

/**
 * Keeps a width inside its column's bounds. Applied to every drag, every
 * arrow-key step AND every value read back out of storage, so a hand-edited or
 * stale localStorage entry cannot produce a zero-width column.
 */
export function clampCompositionColumnWidth(column: CompositionColumn, width: number): number {
  if (!Number.isFinite(width)) return column.defaultWidth
  return Math.min(column.maxWidth, Math.max(column.minWidth, Math.round(width)))
}

/**
 * The table's own MINIMUM width: the sum of the columns it actually renders. See
 * the note at the top.
 *
 * VISIBLE ONLY (MP-733), and the second parameter is required so that no caller
 * can forget it. With seventeen possible columns, summing them all would pin the
 * table far wider than its card — and leave the `overflow-x-auto` wrapper
 * scrolling — even for the user who had hidden every optional column.
 */
export function compositionTableWidth(
  widths: CompositionColumnWidths,
  visibility: CompositionColumnVisibility,
): number {
  return COMPOSITION_COLUMNS.reduce(
    (total, column) => (visibility[column.id] ? total + widths[column.id] : total),
    0,
  )
}

/** Whether any column has been moved off its default — what the Reset affordance keys on. */
export function hasCustomCompositionColumnWidths(widths: CompositionColumnWidths): boolean {
  return COMPOSITION_COLUMNS.some((column) => widths[column.id] !== column.defaultWidth)
}

// ---------------------------------------------------------------------------
// Which columns are SHOWN (MP-733)
// ---------------------------------------------------------------------------

export type CompositionColumnVisibility = Record<CompositionColumnId, boolean>

/** What a user who has never used the Columns control sees — today's grid (AC3). */
export const DEFAULT_COMPOSITION_COLUMN_VISIBILITY: CompositionColumnVisibility =
  COMPOSITION_COLUMNS.reduce((visibility, column) => {
    visibility[column.id] = column.defaultVisible
    return visibility
  }, {} as CompositionColumnVisibility)

/**
 * Turns anything at all into a visibility the grid can render.
 *
 * Applied to EVERY value read out of storage AND to every whole-object update
 * the shared Columns control hands back, for the reason
 * `clampCompositionColumnWidth` exists above: the stored blob is user-writable
 * and outlives this build. A column removed from `COMPOSITION_COLUMNS`, a `null`
 * from an older shape, a hand-edited `"false"` string, and a Hide All that only
 * names the HIDEABLE columns must all degrade to a grid that renders correctly.
 *
 * Two rules, in this order:
 *   * a NON-HIDEABLE column is forced visible — AC2's rule lives with the column
 *     table, not only in the markup that happens to honour it;
 *   * anything missing or not a boolean falls back to that column's
 *     `defaultVisible`, so a partial object is completed rather than rejected.
 * Unknown keys are ignored.
 */
export function clampCompositionColumnVisibility(raw: unknown): CompositionColumnVisibility {
  const stored = typeof raw === "object" && raw !== null ? (raw as Record<string, unknown>) : {}
  return COMPOSITION_COLUMNS.reduce((visibility, column) => {
    if (!column.hideable) {
      visibility[column.id] = true
      return visibility
    }
    const value = stored[column.id]
    visibility[column.id] = typeof value === "boolean" ? value : column.defaultVisible
    return visibility
  }, {} as CompositionColumnVisibility)
}

/**
 * The columns the grid renders, in table order.
 *
 * THE ONE LIST the `<colgroup>`, the header row, every body cell and every
 * full-width `colSpan` are derived from, so they cannot disagree about which
 * columns exist. It replaces the old `COMPOSITION_COLUMN_COUNT` constant, which
 * was the right `colSpan` only while every column was always shown.
 */
export function visibleCompositionColumns(
  visibility: CompositionColumnVisibility,
): CompositionColumn[] {
  return COMPOSITION_COLUMNS.filter((column) => visibility[column.id])
}

// NO `hasCustomCompositionColumnVisibility` HERE, deliberately, where the widths
// have `hasCustomCompositionColumnWidths` above: the widths' Reset is a toolbar
// button that appears only once a column has been dragged, while the columns'
// Reset sits inside the Columns dropdown and is offered unconditionally (AC5).
// Nothing would read it.
