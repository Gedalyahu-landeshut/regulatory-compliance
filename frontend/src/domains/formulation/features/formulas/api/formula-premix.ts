// src/domains/formulation/features/formulas/api/formula-premix.ts
//
// MP-691 (Ticket 3) — data layer for "use a pre-mix as an ingredient", ON THE
// REAL BACKEND.
//
// TWO READS LIVE HERE AND NOTHING ELSE: the PRE-MIX HALF of the grid's
// ingredient search, and one pre-mix's ingredient tree priced for the EDITING
// formula's industrial site. Everything else the mock stage kept in this file
// was deleted at the flip rather than re-pointed, because the backend serves it
// on endpoints that already had an owner in this feature:
//
//   * the five MP-691 fields of a composition line arrive on every line of
//     `GET /v1/formulas/{id}/composition` and are mapped in
//     `api/formula-composition.ts#toLine` — there is no overlay to read and no
//     code or name to resolve client-side;
//   * WRITING them is the existing full-replacement line PUT, so the pre-mix
//     reference, the "Not included" pair and the AC7 swap all go through
//     `updateFormulaLine` as ONE call;
//   * removing a pre-mix line is the existing line DELETE (`removeFormulaLine`),
//     which now reconciles the `formula_premix_use` record — the half of AC10
//     that moves the §4.5 count;
//   * that record is read by `api/formulas.ts#listDaughterFormulas`, which has
//     always read `GET /v1/formulas/{id}/daughters` and now gets real rows.
//
// THE RAW-MATERIAL HALF OF THE SEARCH IS MP-690'S, REUSED UNCHANGED.
// `searchCompositionCandidates` calls `searchRawMaterialCandidates` and the
// pre-mix endpoint side by side and merges the two results, adding the `kind`
// label the grid's single `SuggestInput` discriminates on. NEITHER ENDPOINT
// SERVES A DISCRIMINATOR — a pre-mix candidate and a raw-material candidate come
// from two shapes that cannot disagree about what they are, so the label is
// applied here, once, where the two lists meet.
//
// ---------------------------------------------------------------------------
// ERROR CONTRACT
// ---------------------------------------------------------------------------
//
// Both functions are READS, so neither has a `refused` outcome: a rule refusal
// belongs to a write, and every MP-691 write is `api/formula-composition.ts`'s,
// where a 400 ProblemDetail already resolves as
// `{ outcome: "refused", message: detail }`.
//
// `{ suppressToast: true }` on both, for the reason that file's header gives:
// `useFormulaComposition` is the single error surface, and the interceptor's
// toast beside it would show every failure twice. A failure of the search
// rethrows and the cell's suggestion list stays empty (`SuggestInput` catches
// it); a 404 from the tree is NOT a failure — it is a pre-mix that no longer
// exists, mapped to null exactly as `getFormulaById` maps its own.

import apiClient from "@/shared/lib/api-client"
import {
  notIncludedLevelFromResponse,
  searchRawMaterialCandidates,
} from "./formula-composition"
import type {
  CompositionCandidate,
  PremixCandidate,
  PremixIngredientNode,
  PremixTree,
} from "../types"

// ---------------------------------------------------------------------------
// Response shapes
// ---------------------------------------------------------------------------

/**
 * Numeric columns arrive as JSON numbers from a `BigDecimal`, but Jackson can
 * serialise a `BigDecimal` as a string depending on configuration — the same
 * defensive coercion `api/formula-composition.ts` applies to every percentage
 * and price it maps.
 */
type Decimal = number | string

/** `GET /v1/formulas/premix-candidates` — `PremixCandidate` minus its `kind` label. */
interface PremixCandidateResponse {
  premixFormulaId: string
  code: string
  /** "" when the formula has no name. */
  name: string
  statusCode: string
  statusLabel: string
  /** The admin-settable hex of the status reference row. */
  statusColor: string
  /** The pre-mix's own total, AS ENTERED — never normalised to 100 (AC5). */
  premixTotalPercent: Decimal
}

/** One node of `GET /v1/formulas/{premixFormulaId}/premix-tree`. */
interface PremixTreeNodeResponse {
  /** The ingredient composition LINE's id — stable, and the expansion-path key. */
  nodeId: string
  depth: number
  rawMaterialId: string | null
  premixFormulaId: string | null
  name: string
  inciNames: string[]
  percentInPremix: Decimal
  /**
   * MP-691 AC15: true when a percentage was TYPED on this node's line — a typed
   * `0` counts as typed; false only for an empty percentage cell. Served on
   * every node at every level.
   */
  percentageTyped: boolean
  /** MP-691 AC15: true when this node IS its own pre-mix's QSP line. */
  qspLine: boolean
  /**
   * The RAW MATERIAL's code at the requested site (`rawmaterial_site.rawmaterial_code`),
   * NOT the site's own code — null when the material has no row there, and
   * always null on a nested pre-mix node. AC4's "no code for this site" is this
   * field being null, which the price triple cannot express on its own.
   */
  rawMaterialSiteCode: string | null
  pricePerKg: Decimal | null
  currencyCode: string | null
  unitCode: string | null
  notIncluded: boolean
  /** The level as its stored CODE; narrowed by `notIncludedLevelFromResponse`. */
  notIncludedLevel: string | null
  children: PremixTreeNodeResponse[]
}

interface PremixTreeResponse {
  premixFormulaId: string
  code: string
  /** "" when the formula has no name. */
  name: string
  industrialSiteId: string
  totalPercent: Decimal
  /** 0 when the pre-mix has no ingredients. */
  depth: number
  nodes: PremixTreeNodeResponse[]
}

// ---------------------------------------------------------------------------
// Reads
// ---------------------------------------------------------------------------

/**
 * The grid's ingredient search: raw materials AND pre-mixes in ONE list, each
 * marked, pre-mixes offered whatever their status (AC1).
 *
 * Pre-mixes are listed FIRST: a formulator who typed a pre-mix code must not
 * have to scroll past an unbounded raw-material result set to find it, and the
 * raw-material search returns every match by design.
 *
 * The two halves are fetched IN PARALLEL — they are independent reads of two
 * different endpoints, and serialising them would double the latency of every
 * keystroke the debounce lets through.
 */
export async function searchCompositionCandidates(
  query: string,
  industrialSiteId: string,
): Promise<CompositionCandidate[]> {
  // The same guard the live candidate search applies: both endpoints REQUIRE a
  // site (400 without one), and without a site there are no site-scoped prices
  // or codes to rank, so there is nothing to offer.
  if (industrialSiteId.length === 0) return []
  const [premixes, rawMaterials] = await Promise.all([
    searchPremixCandidates(query, industrialSiteId),
    searchRawMaterialCandidates(query, industrialSiteId),
  ])
  return [
    ...premixes,
    ...rawMaterials.map((candidate) => ({ ...candidate, kind: "RAW_MATERIAL" as const })),
  ]
}

/**
 * The pre-mix half, ranked server-side the way the raw-material search is ranked
 * so the merged list reads as one. A blank term answers an empty list, which is
 * why the grid's two ingredient cells open their list from the first character.
 */
async function searchPremixCandidates(
  query: string,
  industrialSiteId: string,
): Promise<PremixCandidate[]> {
  const response = await apiClient.get<PremixCandidateResponse[]>(
    "/v1/formulas/premix-candidates",
    { params: { q: query, siteId: industrialSiteId }, suppressToast: true },
  )
  return response.data.map(toPremixCandidate)
}

function toPremixCandidate(candidate: PremixCandidateResponse): PremixCandidate {
  return {
    kind: "PREMIX",
    premixFormulaId: candidate.premixFormulaId,
    code: candidate.code,
    name: candidate.name,
    statusCode: candidate.statusCode,
    statusLabel: candidate.statusLabel,
    statusColor: candidate.statusColor,
    premixTotalPercent: Number(candidate.premixTotalPercent),
  }
}

/**
 * A pre-mix's ingredient tree, ALREADY PRICED for `industrialSiteId` — the site
 * of the formula being edited, not the pre-mix's own, because that is where the
 * product is made (ticket §Price of a pre-mix line).
 *
 * `premixFormulaId` addresses the PRE-MIX being read; `siteId` is the EDITING
 * formula's site, and is required. Null for a formula that does not exist: the
 * endpoint 404s, which is mapped here exactly as `getFormulaById` maps its own
 * and as `useFormulaComposition` already expects (an unresolved tree is a verdict
 * the row and the cost footer both render, not an error).
 *
 * THE SERVER SERVES FIGURES, NOT VERDICTS. The walk is capped at five levels
 * server-side and refuses nothing at read time — the depth rule is a write rule —
 * and the em dash with its reason, the excluded count and the "total is not
 * 100 %" warning are all produced by `lib/composition-math.ts`, which is the one
 * cost calculation. A pre-mix NODE carries `inciNames: []`, a null
 * `rawMaterialSiteCode` and all three price fields null (no combined INCI list
 * at any level, AC9; no site row, because it is not a raw material; its
 * children's share-weighted sum is the client's business) — which is why
 * `priceOfNode` decides what a node is from its reference fields BEFORE it looks
 * at any of them. Its `name` falls back to its code so a nested level is always
 * identifiable (AC-E1).
 */
export async function getPremixTree(
  premixFormulaId: string,
  industrialSiteId: string,
): Promise<PremixTree | null> {
  try {
    const response = await apiClient.get<PremixTreeResponse>(
      `/v1/formulas/${premixFormulaId}/premix-tree`,
      { params: { siteId: industrialSiteId }, suppressToast: true },
    )
    return toPremixTree(response.data)
  } catch (err: unknown) {
    const status = (err as { status?: number })?.status
    if (status === 404) return null
    throw err
  }
}

function toPremixTree(dto: PremixTreeResponse): PremixTree {
  return {
    premixFormulaId: dto.premixFormulaId,
    code: dto.code,
    name: dto.name,
    industrialSiteId: dto.industrialSiteId,
    // AS ENTERED, never normalised (AC5) — the row warns when it is not 100 %.
    totalPercent: Number(dto.totalPercent),
    depth: dto.depth,
    nodes: dto.nodes.map(toPremixNode),
  }
}

/**
 * One node, with its children NESTED — the recursive shape
 * `lib/composition-math.ts#premixDetailRows` already walks and
 * `premixLinePricePerKg` already prices, level by level.
 */
function toPremixNode(node: PremixTreeNodeResponse): PremixIngredientNode {
  return {
    nodeId: node.nodeId,
    depth: node.depth,
    rawMaterialId: node.rawMaterialId,
    premixFormulaId: node.premixFormulaId,
    name: node.name,
    inciNames: node.inciNames,
    percentInPremix: Number(node.percentInPremix),
    // MP-691 AC15: the two facts `lib/premix-rules.ts#premixLineWarningCause`
    // reads, served per node and carried as-is — never re-derived from the share.
    percentageTyped: node.percentageTyped,
    qspLine: node.qspLine,
    // Carried, never derived from the price triple: it is the existence of the
    // material's row at this site, which is what tells AC4's "no code for this
    // site" apart from "a code with no price yet" (`priceOfNode`).
    rawMaterialSiteCode: node.rawMaterialSiteCode,
    pricePerKg: toNumberOrNull(node.pricePerKg),
    currencyCode: node.currencyCode,
    unitCode: node.unitCode,
    // AC-E2: an ingredient marked excluded IN ITS OWN PRE-MIX, with the level
    // that exclusion applies at. Carried on the node so the read-only (+) detail
    // can state it where the ingredient is, rather than re-deriving it from the
    // line that references the pre-mix — which is a different fact.
    notIncluded: node.notIncluded,
    notIncludedLevel: notIncludedLevelFromResponse(node.notIncludedLevel),
    children: node.children.map(toPremixNode),
  }
}

function toNumberOrNull(value: Decimal | null): number | null {
  return value === null ? null : Number(value)
}
