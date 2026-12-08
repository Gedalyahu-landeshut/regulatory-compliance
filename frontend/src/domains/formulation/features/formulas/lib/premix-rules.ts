// src/domains/formulation/features/formulas/lib/premix-rules.ts
//
// TWO THINGS, AND ONLY TWO: MP-691 §5.2's nesting ceiling (`PREMIX_MAX_DEPTH`)
// and AC15's display verdict for a pre-mix line (`premixLineWarningCause`).
// Neither is a write rule — see the two paragraphs below for why that
// distinction is the whole point of this file.
//
// THE SERVER OWNS THE PRE-MIX RULES AND REFUSES THE WRITE ITSELF — never both
// references on one line, the referenced formula must carry the pre-mix flag
// whatever its status, no formula containing itself, at most five levels of
// nesting, no picked batch on a pre-mix line, and §5.3's exclusion level
// required on a pre-mix formula's ticked line and forbidden anywhere else. Each
// refusal arrives as a 400 whose localized `detail` is shown VERBATIM through
// the existing refuse-and-revert path (`api/formula-composition.ts`'s error
// contract, surfaced by `useFormulaComposition`), so the client previews none of
// them: a second, client-side copy of a rule would be an unwired judgement with
// nothing to render it, and the depth, cycle and one-reference predicates this
// file used to carry were deleted rather than left as placeholders.
//
// What remains is a FIGURE the client genuinely needs on its own: the depth the
// read-only (+) view stops expanding at. The server caps the tree it serves at
// the same five levels, so this is the client half of one shared ceiling, not a
// rule being re-asserted.
//
// SINCE MP-691 AC15 IT ALSO HOLDS ONE DISPLAY RULE, AND THE DISTINCTION IS THE
// WHOLE POINT OF THIS PARAGRAPH. `premixLineWarningCause` decides what the
// pre-mix LINE SAYS about figures that are ALREADY STORED: it refuses nothing,
// blocks nothing, changes no price and previews no server rule. The predicates
// this file used to carry were client-side copies of WRITE rules the server owns
// and enforces, which is why they were deleted; this is not one of them and must
// not be allowed to grow into one. If a future requirement needs the client to
// stop a write, that belongs to the server and its 400.
//
// Pure — no React, no api layer; the only import is the node/tree TYPES the rule
// reads.

import type { PremixIngredientNode, PremixTree } from "../types"

/**
 * §5.2's ceiling: pre-mixes nest at most 5 levels deep (AC6, AC8).
 *
 * Read by `composition-grid.tsx` (the `maxDepth` of `premixDetailRows`, which is
 * what makes a node at the cap carry no further `(+)`) and by
 * `use-premix-expansion.ts` (a deeper expansion path cannot exist, so it is
 * ignored). Both are about WHAT IS SHOWN; the identical write rule lives on the
 * server.
 */
export const PREMIX_MAX_DEPTH = 5

/** Shares are decimals, so sums are compared against 100 with this tolerance. */
const TOTAL_TOLERANCE = 0.005

/**
 * Why a pre-mix line shows AC15's warning — a DISPLAY verdict, see the header.
 *
 * `"missing-percentage"` — somewhere in the pre-mix, AT ANY LEVEL, an ingredient
 * that is not its own pre-mix's QSP line has no percentage typed. A typed `0 %`
 * is NOT a missing percentage; `PremixIngredientNode.percentageTyped` is what
 * carries that difference, which is also why THIS cause reads the FLAG and never
 * the share.
 *
 * `"over-filled"` — a pre-mix at some level has a QSP line AND its other shares
 * already sum above 100 %, so that QSP line's share would be below 0 %. This one
 * DOES sum the shares (`isOverFilled` below): it is a question about the figures
 * themselves, and the flags only say which node to leave out of the sum.
 */
export type PremixLineWarningCause = "missing-percentage" | "over-filled"

/**
 * The cause the pre-mix line names, or null when there is nothing to warn about.
 *
 * MISSING-PERCENTAGE IS REPORTED FIRST when both hold, so the line names ONE
 * cause and reads as one problem to go and fix rather than two.
 *
 * It walks the whole tree, to whatever depth the server served (capped at
 * `PREMIX_MAX_DEPTH` there), because AC15 asks about "any level of the pre-mix":
 * a missing percentage three levels down makes the line's price just as
 * unreliable as one at the top.
 *
 * THE FLAGS ARE THE SERVER'S. `percentageTyped` and `qspLine` arrive on every
 * node of the served tree and are never inferred from a share here, so a typed
 * `0 %` is never reported as missing, and a QSP line is recognised whether or
 * not its pre-mix is over-filled. The price the line shows is still the price of
 * the figures entered (AC15, AC16).
 */
export function premixLineWarningCause(tree: PremixTree): PremixLineWarningCause | null {
  if (hasMissingPercentage(tree.nodes)) return "missing-percentage"
  if (isOverFilled(tree.nodes)) return "over-filled"
  return null
}

/** Any non-QSP node, at any depth, whose percentage cell was left empty. */
function hasMissingPercentage(nodes: readonly PremixIngredientNode[]): boolean {
  return nodes.some(
    (node) => (!node.percentageTyped && !node.qspLine) || hasMissingPercentage(node.children),
  )
}

/**
 * Any level, at any depth, whose non-QSP shares sum above 100 % WHILE that level
 * has a QSP line.
 *
 * THE QSP LINE IS REQUIRED, and that is a decision rather than an oversight.
 * AC15 defines this cause as "its QSP line would be below 0 %", which
 * presupposes one — and a pre-mix with NO QSP line whose shares sum to 120
 * already says so, in the note immediately beside this one: its served
 * `totalPercent` is then 120, so the row renders "Pre-mix total is 120.00 % —
 * its proportions are used as entered". A pre-mix COMPLETED by a QSP line reads
 * exactly 100 instead (the server adds `100 - S` back), which is precisely why
 * that note stays silent there and why this cause has to exist at all. Without
 * the requirement, the two notes would say the same thing twice on the same line.
 */
function isOverFilled(nodes: readonly PremixIngredientNode[]): boolean {
  if (nodes.some((node) => node.qspLine)) {
    const typedShares = nodes
      .filter((node) => !node.qspLine)
      .reduce((sum, node) => sum + node.percentInPremix, 0)
    if (typedShares > 100 + TOTAL_TOLERANCE) return true
  }
  return nodes.some((node) => isOverFilled(node.children))
}
