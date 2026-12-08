// Generates cost-parity-cases.json: the expected cost per kg of each case below, computed by the
// REAL frontend cost functions (MP-729 AC4), for FormulaCostParityTest to hold the server's
// FormulaCostMath / FormulaCostService to.
//
// Regenerate (Node >= 22.6; the flag is Node's built-in TypeScript type stripping, no package
// needed), from backend/applications/regplatform-core:
//
//   node --experimental-strip-types --no-warnings src/test/resources/cost-parity/generate-cost-parity-fixture.mjs
//
// Then commit the rewritten cost-parity-cases.json. Run it after ANY change to estimateCost,
// premixLinePricePerKg, summariseComposition or round2 in composition-math.ts, and after adding a
// case here; FormulaCostParityTest fails until the server agrees.
//
// Nothing is copied: composition-math.ts is imported as-is. Its only imports are `import type`,
// which type stripping erases.
//
// INPUTS are written as decimal STRINGS, the way the database holds them. The server reads them as
// BigDecimal and converts at its boundary; this script turns them into numbers with Number(), which
// is what the client's api layer does to the served JSON (toNumberOrNull / Number(...)).

import { writeFileSync } from "node:fs"
import { fileURLToPath } from "node:url"

const COMPOSITION_MATH = new URL(
  "../../../../../../../frontend/src/domains/formulation/features/formulas/lib/composition-math.ts",
  import.meta.url,
)
const OUTPUT = new URL("./cost-parity-cases.json", import.meta.url)

const { estimateCost, premixLinePricePerKg, summariseComposition } = await import(COMPOSITION_MATH.href)

const num = (value) => (value === null || value === undefined ? null : Number(value))

// ── case builders ─────────────────────────────────────────────────────────────────────────────

/** A raw-material line. */
const rm = (material, percentage, qsp = false) => ({ material, percentage, qsp })
/** A pre-mix line. */
const pm = (premix, percentage, qsp = false) => ({ premix, percentage, qsp })
/** A material's price at the formula's site. `code: null` = a site row with no code. */
const price = (value, currency = "EUR", unit = "kg", code = "C") => ({ code, price: value, currency, unit })
/** A pre-mix leaf node. */
const leaf = (percent, value, currency = "EUR", unit = "kg", code = "C") => ({
  percent,
  code,
  price: value,
  currency,
  unit,
})
/** A nested pre-mix node. */
const nested = (percent, ...children) => ({ percent, children })

const cases = [
  {
    name: "50 % x 2.01 EUR/kg at 1000 g, the rest unpriced: 0.5 * 2.01 is 1.00499999999999989 -> 1.00 (exact decimals gave 1.01)",
    referenceWeightG: "1000.000",
    lines: [rm("A", "50"), rm("B", "50")],
    materials: { A: price("2.01"), B: price(null) },
  },
  {
    name: "half cent: 100 % x 1.005 at 1000 g -> 1.00 (1.005 is below the half in binary)",
    referenceWeightG: "1000",
    lines: [rm("A", "100")],
    materials: { A: price("1.005") },
  },
  {
    name: "half cent: 100 % x 0.125 at 1000 g -> 0.13 (an exact binary half rounds up)",
    referenceWeightG: "1000",
    lines: [rm("A", "100")],
    materials: { A: price("0.125") },
  },
  {
    name: "half cent through the batch detour: 50 % x 0.025 at 100 g",
    referenceWeightG: "100.000",
    lines: [rm("A", "50")],
    materials: { A: price("0.025") },
  },
  {
    name: "half cent through the batch detour: 10 % x 0.15 at 333 g",
    referenceWeightG: "333",
    lines: [rm("A", "10")],
    materials: { A: price("0.15") },
  },
  {
    name: "half cent at an odd weight: 33.3 % x 3.015 at 3 g",
    referenceWeightG: "3",
    lines: [rm("A", "33.3")],
    materials: { A: price("3.015") },
  },
  {
    name: "half cent summed over lines: 10 % x 0.1 + 20 % x 0.2 + 15 % x 0.35 + 5 % x 0.05 at 1000 g",
    referenceWeightG: "1000",
    lines: [rm("A", "10"), rm("B", "20"), rm("C", "15"), rm("D", "5")],
    materials: { A: price("0.1"), B: price("0.2"), C: price("0.35"), D: price("0.05") },
  },
  {
    name: "half cent: 25 % x 4.02 + 25 % x 0.02 at 250000 g",
    referenceWeightG: "250000",
    lines: [rm("A", "25"), rm("B", "25")],
    materials: { A: price("4.02"), B: price("0.02") },
  },
  {
    name: "QSP at 100 - round2(subtotal): 30.004 % x 10 + QSP (70.00 %) x 2 at 100 g",
    referenceWeightG: "100.000",
    lines: [rm("A", "30.004"), rm("Q", null, true)],
    materials: { A: price("10"), Q: price("2") },
  },
  {
    name: "QSP with float subtotal: 33.33 % x 1.11 + 33.33 % x 2.22 + QSP x 3.33 at 1000 g",
    referenceWeightG: "1000",
    lines: [rm("A", "33.33"), rm("B", "33.33"), rm("Q", null, true)],
    materials: { A: price("1.11"), B: price("2.22"), Q: price("3.33") },
  },
  {
    name: "negative QSP share is excluded: 80 % + 30 % + QSP (-10 %) at 100 g",
    referenceWeightG: "100",
    lines: [rm("A", "80"), rm("B", "30"), rm("Q", null, true)],
    materials: { A: price("10"), B: price("10"), Q: price("100") },
  },
  {
    name: "0 % and untyped lines are excluded (their USD would otherwise win)",
    referenceWeightG: "100",
    lines: [rm("A", "0"), rm("B", null), rm("C", "50")],
    materials: { A: price("10", "USD"), B: price("10", "USD"), C: price("4") },
  },
  {
    name: "mixed currencies, majority wins: USD 1 - EUR 2 -> EUR",
    referenceWeightG: "100",
    lines: [rm("A", "10"), rm("B", "20"), rm("C", "30")],
    materials: { A: price("10", "USD"), B: price("10"), C: price("10") },
  },
  {
    name: "mixed currencies with a tie: USD 2 - EUR 2 -> the first in grid order, USD",
    referenceWeightG: "100",
    lines: [rm("A", "10"), rm("B", "20"), rm("C", "30"), rm("D", "40")],
    materials: { A: price("10.05", "USD"), B: price("10"), C: price("10"), D: price("2.015", "USD") },
  },
  {
    name: "per-litre price is excluded; kg unit codes are trimmed and case-folded",
    referenceWeightG: "100",
    lines: [rm("A", "50"), rm("B", "50"), rm("C", "10")],
    materials: { A: price("10", "EUR", "L"), B: price("4", "EUR", "Kilograms"), C: price("6", "EUR", " KG ") },
  },
  {
    name: "no code at the site (null code, and no site row at all) is excluded",
    referenceWeightG: "100",
    lines: [rm("A", "40"), rm("NO_ROW", "40"), rm("C", "20")],
    materials: { A: price("10", "USD", "kg", null), C: price("5") },
  },
  {
    name: "no priced lines: no cost",
    referenceWeightG: "100",
    lines: [rm("A", "50"), rm("B", "50")],
    materials: { A: price(null), B: price("10", "EUR", "L") },
  },
  {
    name: "a reference weight of 0 gives no cost (batchKg > 0 guard)",
    referenceWeightG: "0",
    lines: [rm("A", "50")],
    materials: { A: price("10") },
  },
  {
    name: "a priced pre-mix enters at its own rounded price: P = 60 % x 10.015 + 40 % x 5.005",
    referenceWeightG: "1000",
    lines: [pm("P", "50"), rm("A", "50")],
    materials: { A: price("2.01") },
    premixes: { P: [leaf("60", "10.015"), leaf("40", "5.005")] },
  },
  {
    name: "2-level pre-mix rounds each level: P = 50 % N + 50 % x 1.005, N = 50 % x 0.01 + 50 % x 0.005",
    referenceWeightG: "1000",
    lines: [pm("P", "70"), rm("Q", null, true)],
    materials: { Q: price("1.235") },
    premixes: { P: [nested("50", leaf("50", "0.01"), leaf("50", "0.005")), leaf("50", "1.005")] },
  },
  {
    name: "pre-mix with an ingredient in another currency is unpriced",
    referenceWeightG: "100",
    lines: [pm("P", "50"), rm("A", "50")],
    materials: { A: price("2") },
    premixes: { P: [leaf("60", "10"), leaf("40", "5", "USD")] },
  },
  {
    name: "an empty pre-mix is unpriced",
    referenceWeightG: "100",
    lines: [pm("P", "100")],
    premixes: { P: [] },
  },
  {
    name: "over-filled pre-mix's negative QSP node rounds a negative half towards +infinity: -12.5 % x 1",
    referenceWeightG: "100",
    lines: [pm("P", "100")],
    premixes: { P: [leaf("-12.5", "1")] },
  },
]

// ── run each case through the real functions ──────────────────────────────────────────────────

function toNode(node, index) {
  if (node.children) {
    return {
      nodeId: `nested-${index}`,
      premixFormulaId: `nested-premix-${index}`,
      name: `Nested ${index}`,
      percentInPremix: Number(node.percent),
      rawMaterialSiteCode: null,
      pricePerKg: null,
      currencyCode: null,
      unitCode: null,
      children: node.children.map(toNode),
    }
  }
  return {
    nodeId: `leaf-${index}`,
    premixFormulaId: null,
    name: `Leaf ${index}`,
    percentInPremix: Number(node.percent),
    rawMaterialSiteCode: node.code,
    pricePerKg: num(node.price),
    currencyCode: node.currency,
    unitCode: node.unit,
    children: [],
  }
}

function expectedOf(testCase) {
  const rows = testCase.lines.map((line, index) => ({
    id: `line-${index}`,
    rawMaterialId: line.material ?? null,
    premixFormulaId: line.premix ?? null,
    percentage: num(line.percentage),
    isQsp: line.qsp,
    commercialName: `Line ${index}`,
    premixName: null,
    premixCode: null,
  }))
  const siteDataById = new Map(
    Object.entries(testCase.materials ?? {}).map(([id, site]) => [
      id,
      {
        commercialName: id,
        rawMaterialSiteCode: site.code,
        pricePerUnit: num(site.price),
        currencyCode: site.currency,
        unitCode: site.unit,
      },
    ]),
  )
  const premixPriceByLineId = new Map(
    rows
      .filter((row) => row.premixFormulaId !== null)
      .map((row) => [
        row.id,
        premixLinePricePerKg({ nodes: testCase.premixes[row.premixFormulaId].map(toNode) }),
      ]),
  )
  const cost = estimateCost(
    rows,
    siteDataById,
    Number(testCase.referenceWeightG),
    summariseComposition(rows),
    premixPriceByLineId,
  )
  // The variant serves the currency only together with a figure: the footer keeps a currency for
  // a zero reference weight, the variant does not (VariantResponse#estCostCurrencyCode).
  return cost.costPerKg === null
    ? { costPerKg: null, currencyCode: null }
    : { costPerKg: cost.costPerKg, currencyCode: cost.currencyCode }
}

// Math.round's edges, checked against FormulaCostMath#jsMathRound directly.
const mathRound = [
  0.49999999999999994, 0.5, 1.5, 2.5, -0.5, -1.5, -2.5, -0.4, -0.6, 100.49999999999999, 4503599627370497,
  -4503599627370497, 12.5, -12.5,
].map((x) => ({ x, expected: Math.round(x) }))

const fixture = {
  generatedBy:
    "node --experimental-strip-types --no-warnings src/test/resources/cost-parity/generate-cost-parity-fixture.mjs",
  source: "frontend/src/domains/formulation/features/formulas/lib/composition-math.ts",
  cases: cases.map((testCase) => ({ ...testCase, expected: expectedOf(testCase) })),
  mathRound,
}

writeFileSync(OUTPUT, `${JSON.stringify(fixture, null, 2)}\n`)
console.log(`Wrote ${fixture.cases.length} cases and ${mathRound.length} Math.round edges to ${fileURLToPath(OUTPUT)}`)
