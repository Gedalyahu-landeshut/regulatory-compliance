// src/domains/formulation/features/formulas/lib/composition-math.ts
//
// Every derived value the composition grid shows (MP-690): the QSP total, the
// per-phase subtotals, the quantities to weigh and the estimated cost.
//
// Pure functions only — no React, no api layer, no side effects. The grid and
// the hook both derive from here during render, which is why none of these may
// allocate anything they do not return.
//
// THE COST RULES HAVE A SERVER COPY (MP-729 AC4). `estimateCost`,
// `premixLinePricePerKg`, `summariseComposition` and `isPerKilogram` are ported
// to the backend in `FormulaCostMath` (backend/applications/regplatform-core/…/
// service/formula/FormulaCostMath.java), which `FormulaCostService` uses to
// compute the variant's `estCostPerKg` / `estCostCurrencyCode`. The figure on the
// variant and the figure in this formula's cost footer must agree: change these
// four and FormulaCostMath / FormulaCostService together.
// Parity fixture: the backend asserts FormulaCostMath against the shared fixture in
// backend/applications/regplatform-core/src/test/resources/cost-parity/ — any change to
// estimateCost / premixLinePricePerKg / summariseComposition / isPerKilogram must
// regenerate that fixture and update FormulaCostMath.

import type {
  FormulaLine,
  NotIncludedLevel,
  PremixIngredientNode,
  PremixLinePrice,
  PremixTree,
  RawMaterialSiteData,
} from "../types"

/** Rounds to 2 decimals, the precision every percentage and money figure is shown at. */
function round2(value: number): number {
  return Math.round(value * 100) / 100
}

/** Rounds to 3 decimals — quantities in grams are shown finer than percentages. */
function round3(value: number): number {
  return Math.round(value * 1000) / 1000
}

/**
 * WHETHER A ROW POINTS AT A PRE-MIX — THE ONE DERIVATION SITE (MP-691 §5.1).
 *
 * A composition line carries NO discriminator: its reference fields alone say
 * what it is, and `premixFormulaId` is the one that decides. Every reader in
 * this feature — the cost calculation below, the composition hook, the grid, the
 * row and the read-only (+) detail rows — asks the question here rather than
 * inlining the comparison, so there is exactly one place the answer can come
 * from and no second representation of the same fact to disagree with it.
 *
 * It is generic over the FIELD and not tied to `FormulaLine`, because the same
 * question is asked of a composition line, of a `PremixIngredientNode` inside a
 * pre-mix and of a `PremixDetailRow` of the (+) view — three shapes of the same
 * answer. And it is a TYPE GUARD, so a caller that goes on to read the reference
 * gets it as a `string` from the predicate itself: the alternative is a second
 * `!== null` test beside the call, which is the duplication this removes. The
 * raw-material case is its negation.
 */
export function isPremixLine<T extends { premixFormulaId: string | null }>(
  row: T,
): row is T & { premixFormulaId: string } {
  return row.premixFormulaId !== null
}

/**
 * A row counts toward the composition once it points at SOMETHING: a raw
 * material, or — since MP-691 — a pre-mix (AC7). A row with neither reference is
 * an empty row and contributes to no total, no phase subtotal, no quantity and
 * no cost.
 *
 * Every derivation in this file reads through this one predicate, which is what
 * lets a pre-mix line enter the total, its phase's subtotal and its "Qty to
 * weigh" cell with no change at any call site.
 */
function isFilled(row: FormulaLine): boolean {
  return isPremixLine(row) || row.rawMaterialId !== null
}

export interface CompositionSummary {
  /** Sum of the percentages of every filled, non-QSP row. */
  subtotal: number
  /** `100 - subtotal`, or null when the formula has no QSP row. May be negative. */
  qspPercent: number | null
  /** What the footer shows against 100.00. */
  total: number
  hasQsp: boolean
  /**
   * True when a QSP row exists but the other rows already exceed 100%, which
   * would make the QSP percentage negative. The total still reads 100 in that
   * case, so this flag is what stops it being reported as complete.
   */
  overfilled: boolean
}

/**
 * Totals a composition.
 *
 * A QSP row has no typed percentage: it absorbs whatever is left of 100%, so the
 * total of a formula carrying one is 100 by construction. That is only true
 * while the other rows sum to at most 100 — beyond that the QSP share would be
 * negative, which `overfilled` reports. The footer colours the total from these
 * facts as information only: since AC6 was amended (PO, 2026-10-03) the total
 * blocks no status change.
 */
export function summariseComposition(
  rows: readonly FormulaLine[],
): CompositionSummary {
  const hasQsp = rows.some((r) => r.isQsp && isFilled(r))
  const subtotal = round2(
    rows.reduce(
      (acc, r) => (isFilled(r) && !r.isQsp ? acc + (r.percentage ?? 0) : acc),
      0,
    ),
  )
  const qspPercent = hasQsp ? round2(100 - subtotal) : null
  const total = hasQsp ? round2(subtotal + (qspPercent ?? 0)) : subtotal
  const overfilled = hasQsp && subtotal > 100
  return {
    subtotal,
    qspPercent,
    total,
    hasQsp,
    overfilled,
  }
}

/**
 * The percentage a row actually contributes: its own, or the derived remainder
 * for the QSP row. Null while the row is empty or unfilled.
 *
 * Exported because the row renders its "Qty to weigh" from it: a percentage
 * typed before a raw material was chosen counts for nothing in the total, the
 * phase subtotal or the cost, and must not read as a quantity in the grid
 * either.
 */
export function effectivePercent(
  row: FormulaLine,
  qspPercent: number | null,
): number | null {
  if (!isFilled(row)) return null
  if (row.isQsp) return qspPercent
  return row.percentage
}

/** Qty to weigh, in grams: `(% / 100) x reference weight`. */
export function quantityG(percent: number, referenceWeightG: number): number {
  return round3((percent / 100) * referenceWeightG)
}

export interface PhaseGroup {
  /**
   * The stored phase's id, taken from the group's FIRST row (MP-723), so
   * phase-keyed data — the operating procedures, the local rename, the collapse
   * state — can be attached to a group without keying on its label.
   *
   * Every row of the group carries the same id: one label is one stored phase,
   * and same-phase rows are contiguous. The no-phase group's rows carry the id
   * of the backend's unnamed phase, which is a real id — AC2 identifies that
   * group by its empty LABEL, never by its id.
   */
  phaseId: string
  /** The shared phase label. `""` for rows with no phase yet. */
  phase: string
  rows: FormulaLine[]
  /** Sum of the effective percentages of this group's filled rows. */
  subtotal: number
}

/**
 * Groups rows by phase label, in first-appearance order, keeping each group's
 * rows in their stored order. The QSP row contributes its derived percentage to
 * its group's subtotal, exactly as it does to the total.
 */
export function groupByPhase(
  rows: readonly FormulaLine[],
  qspPercent: number | null,
): PhaseGroup[] {
  const groups: PhaseGroup[] = []
  const byPhase = new Map<string, PhaseGroup>()
  for (const row of rows) {
    let group = byPhase.get(row.phase)
    if (!group) {
      group = { phaseId: row.phaseId, phase: row.phase, rows: [], subtotal: 0 }
      byPhase.set(row.phase, group)
      groups.push(group)
    }
    group.rows.push(row)
    group.subtotal = round2(group.subtotal + (effectivePercent(row, qspPercent) ?? 0))
  }
  return groups
}

/**
 * The flat row order that results from moving `movedRowId` to where
 * `targetRowId` currently sits. Returns a copy; the input is never mutated.
 *
 * The ordering arithmetic lives here, once, rather than as hand-rolled
 * `splice` calls in `CompositionTab`. Its callers are the row ↑/↓ buttons (whose
 * result is submitted as-is to `reorderFormulaLines`) and `dropPosition` below,
 * which turns a drag into the single position write the server takes.
 */
export function moveRowOrder(
  rowIds: readonly string[],
  movedRowId: string,
  targetRowId: string,
): string[] {
  const from = rowIds.indexOf(movedRowId)
  const to = rowIds.indexOf(targetRowId)
  const next = [...rowIds]
  if (from < 0 || to < 0 || from === to) return next
  next.splice(to, 0, ...next.splice(from, 1))
  return next
}

/**
 * Where a dragged line lands when it is dropped on `targetLineId`: the target's
 * phase, directly after the line that will precede it — or first in that phase
 * (`afterLineId: null`) when the line before it belongs to another phase. Null
 * when either id is unknown or the line is dropped on itself.
 *
 * Derived from `moveRowOrder`, so a drop lands exactly where the same move
 * would put it in the flat order: below the target when dragged downwards,
 * above it when dragged upwards. The result is what
 * `PATCH /v1/formulas/{id}/lines/{lineId}/position` takes, so the whole
 * gesture — same phase or another one — is one write.
 */
export function dropPosition(
  lines: readonly FormulaLine[],
  draggedLineId: string,
  targetLineId: string,
): { phase: string; afterLineId: string | null } | null {
  const target = lines.find((r) => r.id === targetLineId)
  if (!target || draggedLineId === targetLineId) return null
  if (!lines.some((r) => r.id === draggedLineId)) return null
  const order = moveRowOrder(lines.map((r) => r.id), draggedLineId, targetLineId)
  const previousId = order[order.indexOf(draggedLineId) - 1]
  const previous = previousId === undefined ? undefined : lines.find((r) => r.id === previousId)
  return {
    phase: target.phase,
    afterLineId: previous !== undefined && previous.phase === target.phase ? previous.id : null,
  }
}

/**
 * The flat row order that results from moving a whole PHASE GROUP one position
 * past its neighbour, or `null` when no such move exists.
 *
 * The group twin of `moveRowOrder`, and here for the same reason. Moving a
 * group is what lets a formulator who typed phase B before phase A reorder the
 * phases themselves; the server keeps each phase's lines together whatever
 * order is submitted.
 *
 * IT RETURNS `null` RATHER THAN THE UNCHANGED ORDER, which is the one place it
 * differs from `moveRowOrder`. An impossible move (an unknown phase, or a group
 * already at the edge) must produce NO WRITE: the caller submits whatever it is
 * given, and that is a real `PUT .../lines/order` issued for a
 * gesture that changed nothing. `moveRowOrder`'s callers guard the edges
 * themselves — the row ↑/↓ buttons are disabled there — so returning a copy is
 * safe for it and would not be here.
 */
export function moveGroupOrder(
  groups: readonly PhaseGroup[],
  phase: string,
  direction: -1 | 1,
): string[] | null {
  const index = groups.findIndex((g) => g.phase === phase)
  const target = index + direction
  if (index < 0 || target < 0 || target >= groups.length) return null
  const reordered = [...groups]
  reordered.splice(target, 0, ...reordered.splice(index, 1))
  return reordered.flatMap((g) => g.rows.map((r) => r.id))
}

/** Why a row could not be counted in the estimated cost. */
export interface ExcludedLine {
  name: string
  reason: string
}

export interface CostEstimate {
  /**
   * The currency the figure is expressed in — the majority currency among the
   * kilogram-priced rows. Derived on every render, never stored. Null when no
   * row could be priced at all.
   */
  currencyCode: string | null
  /** Cost of one batch at the current reference weight, in `currencyCode`. */
  batchCost: number | null
  /** The same cost expressed per kilogram of finished formula. */
  costPerKg: number | null
  /** Rows that entered the figure. */
  includedCount: number
  /** Rows that could have entered it — every row pointing at a raw material. */
  consideredCount: number
  /** Rows left out, each with the reason it was left out. */
  excluded: ExcludedLine[]
}

const EMPTY_COST: CostEstimate = {
  currencyCode: null,
  batchCost: null,
  costPerKg: null,
  includedCount: 0,
  consideredCount: 0,
  excluded: [],
}

/** Unit codes that mean "per kilogram". Anything else cannot enter the total. */
function isPerKilogram(unitCode: string): boolean {
  const normalised = unitCode.trim().toLowerCase()
  return normalised === "kg" || normalised === "kilogram" || normalised === "kilograms"
}

/**
 * The default for `estimateCost`'s pre-mix price map: a module-level empty map
 * rather than a `new Map()` default expression, which would allocate one per
 * call and make the parameter a new identity on every render.
 */
const NO_PREMIX_PRICES: ReadonlyMap<string, PremixLinePrice> = new Map()

/**
 * Estimates what one batch of this formula costs, at the current reference
 * weight.
 *
 * The system converts nothing: prices carry their own currency and their own
 * unit, and there is no exchange rate and no density anywhere in the product. So
 * rather than produce a number that is quietly wrong, this function picks the
 * currency most kilogram-priced rows already use, counts only the rows that
 * match it, and reports every row it left out with the reason. The caller shows
 * both the figure and that count — "cost based on 11 of 14 ingredients" beats a
 * total that silently swallowed two dollar prices.
 *
 * THE QSP ROW IS INCLUDED, at its derived `100 - T` percentage. The original
 * spec's §10.5 contradicts itself on this point; MP-690 resolves it in favour of
 * inclusion, because the QSP ingredient is physically in the batch and is
 * usually its largest single component — excluding it would understate the cost
 * of almost every formula.
 */
export function estimateCost(
  rows: readonly FormulaLine[],
  siteDataById: ReadonlyMap<string, RawMaterialSiteData>,
  referenceWeightG: number,
  summary: CompositionSummary,
  /**
   * The resolved price per kg of every PREMIX row, by line id (MP-691).
   *
   * A row whose verdict is `priced` enters the total exactly as a raw-material
   * row does; a refused verdict is excluded with the verdict's OWN reason, so
   * the footer and the row's Price cell cannot disagree about why a line has no
   * price (AC4). A row missing from the map is a tree that has not resolved yet
   * and is excluded the same way.
   *
   * Last, with a default, so the signature stays additive for MP-690's callers.
   */
  premixPriceByLineId: ReadonlyMap<string, PremixLinePrice> = NO_PREMIX_PRICES,
): CostEstimate {
  interface PricedRow {
    name: string
    percent: number
    pricePerKg: number
    currencyCode: string
  }

  const considered = rows.filter(isFilled)
  if (considered.length === 0) return EMPTY_COST

  const priced: PricedRow[] = []
  const unpriced: ExcludedLine[] = []

  for (const row of considered) {
    const site = row.rawMaterialId ? siteDataById.get(row.rawMaterialId) : undefined
    const name =
      site?.commercialName ||
      row.commercialName ||
      // A PREMIX row has no commercial name: it is named by the pre-mix's own
      // name, falling back to its code, so the footer's excluded list names the
      // same thing the grid's Raw material cell shows.
      row.premixName ||
      row.premixCode ||
      "Unnamed ingredient"
    const percent = effectivePercent(row, summary.qspPercent)

    // THREE DISTINCT STATES, named separately, because the footer prints this
    // reason next to a grid the user is looking at. "no percentage" on a row
    // whose % cell visibly reads `0`, or on the QSP row of an overfilled formula
    // whose cell visibly reads a negative number, contradicts the grid — and the
    // 0–100 bound admits an exact 0, so it is a value a formulator can type.
    if (percent === null) {
      unpriced.push({ name, reason: "no percentage" })
      continue
    }
    if (percent === 0) {
      unpriced.push({ name, reason: "0 %" })
      continue
    }
    if (percent < 0) {
      // Only reachable on the QSP row: a typed percentage is bounded at 0, so a
      // negative share is the derived `100 - T` of a formula already over 100 %.
      // The footer's total already says so in full; this keeps the two agreeing.
      unpriced.push({ name, reason: "negative QSP share" })
      continue
    }
    // A PRE-MIX ROW IS PRICED FROM ITS OWN INGREDIENTS, level by level, at this
    // formula's site — `premixLinePricePerKg` has already done that walk and
    // handed down one verdict. Checked here, before the raw-material branches
    // below, because a pre-mix row has no `rawMaterialId` and would otherwise
    // fall into "no code for this site" and contradict its own Price cell.
    if (isPremixLine(row)) {
      const verdict = premixPriceByLineId.get(row.id)
      if (verdict === undefined || !verdict.priced) {
        unpriced.push({
          name,
          // An absent verdict is a tree still resolving, which is a different
          // sentence from a rule the pre-mix failed — and the row's Price cell
          // says the same thing while it waits.
          reason: verdict === undefined ? "pre-mix price not resolved" : verdict.reason,
        })
        continue
      }
      priced.push({
        name,
        percent,
        pricePerKg: verdict.pricePerKg,
        currencyCode: verdict.currencyCode,
      })
      continue
    }
    // No site data at all, or site data with no code: both mean this material
    // has no association with the formula's industrial site. The row itself says
    // "No code for this site — price unavailable" in that state, and the footer
    // has to name the same reason — an entry with a null code always has a null
    // price too, so testing the price first would report every one of them as
    // "no price" and contradict the row.
    if (!site || site.rawMaterialSiteCode === null) {
      unpriced.push({ name, reason: "no code for this site" })
      continue
    }
    if (site.pricePerUnit === null || site.currencyCode === null || site.unitCode === null) {
      unpriced.push({ name, reason: "no price" })
      continue
    }
    if (!isPerKilogram(site.unitCode)) {
      unpriced.push({ name, reason: `priced per ${site.unitCode}` })
      continue
    }
    priced.push({
      name,
      percent,
      pricePerKg: site.pricePerUnit,
      currencyCode: site.currencyCode,
    })
  }

  if (priced.length === 0) {
    return { ...EMPTY_COST, consideredCount: considered.length, excluded: unpriced }
  }

  // Majority currency. Ties break on first appearance in grid order, so the
  // chosen currency is stable for a given set of rows rather than depending on
  // Map iteration luck.
  const counts = new Map<string, number>()
  for (const row of priced) {
    counts.set(row.currencyCode, (counts.get(row.currencyCode) ?? 0) + 1)
  }
  let currencyCode = priced[0].currencyCode
  for (const row of priced) {
    if ((counts.get(row.currencyCode) ?? 0) > (counts.get(currencyCode) ?? 0)) {
      currencyCode = row.currencyCode
    }
  }

  const excluded = [...unpriced]
  let batchCost = 0
  let includedCount = 0
  for (const row of priced) {
    if (row.currencyCode !== currencyCode) {
      excluded.push({ name: row.name, reason: `priced in ${row.currencyCode}` })
      continue
    }
    batchCost += (row.percent / 100) * (referenceWeightG / 1000) * row.pricePerKg
    includedCount += 1
  }

  const batchKg = referenceWeightG / 1000
  return {
    currencyCode,
    batchCost: round2(batchCost),
    costPerKg: batchKg > 0 ? round2(batchCost / batchKg) : null,
    includedCount,
    consideredCount: considered.length,
    excluded,
  }
}

// ---------------------------------------------------------------------------
// Pre-mix lines (MP-691)
// ---------------------------------------------------------------------------

/**
 * The price per kilogram of a pre-mix line, computed from the pre-mix's
 * ingredients LEVEL BY LEVEL at the editing formula's industrial site.
 *
 * PROPORTIONS ARE USED AS ENTERED and are never normalised to 100 (AC5): a
 * pre-mix totalling 95 % is priced at 95 % of its leaves, because 95 % of a
 * kilogram of it is what goes into the batch. A nested pre-mix contributes its
 * OWN resolved price per kg times its share, which is what makes the compounding
 * correct at every level.
 *
 * IT IS PRICED ONLY IF EVERY LEAF AT EVERY LEVEL has a kilogram price in ONE
 * SAME currency at that site. Nothing is converted — there is no exchange rate
 * and no density anywhere in the product — so rather than produce a figure that
 * is quietly wrong, this returns `{ priced: false, reason }` drawn from the SAME
 * vocabulary `estimateCost` prints for a raw-material row, with the offending
 * ingredient named so the row and the footer can be read against the grid (AC4).
 */
export function premixLinePricePerKg(tree: PremixTree): PremixLinePrice {
  if (tree.nodes.length === 0) {
    return { priced: false, reason: "the pre-mix has no ingredients" }
  }
  return priceOfNodes(tree.nodes)
}

/**
 * The price per kg of a set of sibling nodes: the share-weighted sum of their
 * own prices. Returns the first refusal it meets, so the reason names the
 * ingredient a formulator has to go and fix.
 */
function priceOfNodes(nodes: readonly PremixIngredientNode[]): PremixLinePrice {
  let total = 0
  let currencyCode: string | null = null
  for (const node of nodes) {
    const own = priceOfNode(node)
    if (!own.priced) return own
    if (currencyCode === null) {
      currencyCode = own.currencyCode
    } else if (own.currencyCode !== currencyCode) {
      // The FIRST currency seen is the base, so the reason names the odd one
      // out rather than the majority — on a pre-mix line there is no majority
      // to take, unlike the whole-formula cost.
      return { priced: false, reason: `priced in ${own.currencyCode} (${node.name})` }
    }
    total += (node.percentInPremix / 100) * own.pricePerKg
  }
  if (currencyCode === null) {
    return { priced: false, reason: "the pre-mix has no ingredients" }
  }
  return { priced: true, pricePerKg: round2(total), currencyCode }
}

/** One node's own price per kg: its leaf price, or its children's weighted sum. */
function priceOfNode(node: PremixIngredientNode): PremixLinePrice {
  // WHAT A NODE IS, IS ITS REFERENCE FIELDS — asked through the one predicate at
  // the top of this file, exactly as it is asked of a composition line, and
  // asked FIRST. A nested pre-mix is priced by its ingredients whether it has
  // any or none: `priceOfNodes` answers "the pre-mix has no ingredients" for an
  // empty list, which is the right verdict for an empty pre-mix AND for one
  // truncated at the depth cap. Testing `children.length` here instead would
  // drop both of those into the leaf branches below, where the three nulls the
  // server sends on EVERY pre-mix node unconditionally would report a pre-mix as
  // a raw material with no code at this site.
  if (isPremixLine(node)) return priceOfNodes(node.children)
  // THE THREE LEAF STATES, named exactly as `estimateCost` names them for a
  // raw-material row. NO `rawmaterial_site` ROW AT THIS SITE is the "no code for
  // this site" state, and the row's existence is what `rawMaterialSiteCode`
  // reports — an entry WITH a code but no price yet is the different, narrower
  // "no price" one. The two cannot be told apart from the price triple, since a
  // material with no association answers one row with every site field null, so
  // reading the prices here would report every unfilled price as a missing code
  // and contradict what the raw-material rows beside this line already say
  // (`estimateCost` branches on the same field, from `RawMaterialSiteData`).
  if (node.rawMaterialSiteCode === null) {
    return { priced: false, reason: `no code for this site (${node.name})` }
  }
  if (node.pricePerKg === null || node.currencyCode === null || node.unitCode === null) {
    return { priced: false, reason: `no price (${node.name})` }
  }
  if (!isPerKilogram(node.unitCode)) {
    return { priced: false, reason: `priced per ${node.unitCode} (${node.name})` }
  }
  return { priced: true, pricePerKg: node.pricePerKg, currencyCode: node.currencyCode }
}

/** One row of the (+) detail view: an ingredient of a pre-mix, read-only (AC8). */
export interface PremixDetailRow {
  /**
   * The expansion key: the line id followed by the node ids of the nesting path,
   * joined by `|`. It is this row's React key AND what `use-premix-expansion`
   * toggles, so the same nested pre-mix opened under one line stays closed under
   * another.
   */
  path: string
  /** The path that must be expanded for this row to be visible. */
  parentPath: string
  depth: number
  /**
   * The nested pre-mix this ingredient references, or null when it is a raw
   * material. Carried from the node so the renderer asks `isPremixLine` the same
   * question the grid asks of a line, instead of a discriminator of its own.
   */
  premixFormulaId: string | null
  name: string
  inciNames: string[]
  /** The share inside its own pre-mix, as entered. */
  percentInPremix: number
  /**
   * The ingredient's percentage in the FINAL formula: the line's effective
   * percentage times the compounded share through every level. Null while the
   * line itself has no usable percentage.
   */
  percentInFinalFormula: number | null
  /**
   * The ingredient is marked "Not included" IN ITS OWN PRE-MIX (AC-E2).
   *
   * CARRIED STRAIGHT FROM THE NODE AND READ BY NOBODY HERE. It is a regulatory
   * statement about the pre-mix's own composition, not an input to any figure:
   * the exclusion does NOT remove the ingredient from the pre-mix's price, from
   * this row's percentage, from the line's total or from the footer's excluded
   * count — "Not included" means weighed in the lab and left out of documents,
   * so the weight and the cost are exactly as they were. The one cost
   * calculation above is untouched by these two members, deliberately.
   */
  notIncluded: boolean
  /** Where that exclusion applies, or null. Carried, never derived. */
  notIncludedLevel: NotIncludedLevel | null
  /** Whether this node has ingredients of its own, i.e. carries its own (+). */
  hasChildren: boolean
}

/**
 * Flattens a pre-mix's tree into read-only detail rows, DEPTH-FIRST and capped
 * at `maxDepth` levels (AC8).
 *
 * EVERY node is returned, with its `path` and `parentPath`; WHICH rows are
 * visible is the expansion state's decision, held in the component. The
 * arithmetic belongs here, beside the cost it has to agree with — and the
 * depth-first order is what lets the renderer decide visibility in one forward
 * pass, since a node always follows its parent.
 */
export function premixDetailRows(
  line: FormulaLine,
  tree: PremixTree,
  qspPercent: number | null,
  maxDepth: number,
): PremixDetailRow[] {
  const linePercent = effectivePercent(line, qspPercent)
  const rows: PremixDetailRow[] = []
  walkDetail(tree.nodes, line.id, linePercent, 1, maxDepth, rows)
  return rows
}

function walkDetail(
  nodes: readonly PremixIngredientNode[],
  parentPath: string,
  /** The share of the FINAL formula this level as a whole represents, or null. */
  parentPercent: number | null,
  depth: number,
  maxDepth: number,
  out: PremixDetailRow[],
): void {
  if (depth > maxDepth) return
  for (const node of nodes) {
    const path = `${parentPath}|${node.nodeId}`
    const percentInFinalFormula =
      parentPercent === null ? null : round2(parentPercent * (node.percentInPremix / 100))
    out.push({
      path,
      parentPath,
      depth,
      premixFormulaId: node.premixFormulaId,
      name: node.name,
      inciNames: node.inciNames,
      percentInPremix: node.percentInPremix,
      percentInFinalFormula,
      notIncluded: node.notIncluded,
      notIncludedLevel: node.notIncludedLevel,
      hasChildren: node.children.length > 0 && depth < maxDepth,
    })
    walkDetail(node.children, path, percentInFinalFormula, depth + 1, maxDepth, out)
  }
}
