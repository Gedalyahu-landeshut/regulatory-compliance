// src/domains/formulation/features/projects/lib/suggest-project-code.ts
import type { Project, ProductType } from "../types"

const CODE_PREFIX_RE = /^PRJ(\d{4})/
const SEED_FLOOR = 5234 // next suggestion is 5235 even on an empty catalog

/**
 * Suggests the next project code following the PRJ#### + optional galenic-code
 * pattern. Pure function; takes the current project list and an optional
 * product type.
 *
 * Examples:
 *   suggestProjectCode([], undefined)                              // "PRJ5235"
 *   suggestProjectCode(existing, { galenicCode: "MA", … })         // "PRJ5330MA"
 *   suggestProjectCode(existing, { galenicCode: undefined, … })    // "PRJ5330"
 */
export function suggestProjectCode(
  existing: readonly Project[],
  productType?: ProductType | null,
): string {
  let maxNum = SEED_FLOOR
  for (const p of existing) {
    const match = p.code.match(CODE_PREFIX_RE)
    if (!match) continue
    const n = parseInt(match[1], 10)
    if (n > maxNum) maxNum = n
  }
  const next = String(maxNum + 1).padStart(4, "0")
  const suffix = productType?.galenicCode ?? ""
  return `PRJ${next}${suffix}`
}
