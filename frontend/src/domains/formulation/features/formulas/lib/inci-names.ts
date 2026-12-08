// src/domains/formulation/features/formulas/lib/inci-names.ts
//
// MP-690 AC17 / AC18: how the composition grid's INCI column picks and orders
// the names it shows. Pure functions only — no React, no data access.

import type { InciEntry, InciNameTypeId, InciNameTypeOption } from "../types"

/**
 * The two BUILT-IN name types. They are identifiers like any other option, not
 * a separate mode: the selector's value is always one id, and the alias types
 * (UUIDs) sit beside these two in the same list. `"EU"` and `"US"` cannot
 * collide with an alias-type id, which is a UUID.
 */
export const INCI_NAME_TYPE_EU: InciNameTypeId = "EU"
export const INCI_NAME_TYPE_US: InciNameTypeId = "US"

/**
 * The options the selector always has, even when the alias-type list has not
 * loaded or failed to load. EU is first because it is the default (AC18).
 */
export const BUILT_IN_INCI_NAME_TYPES: readonly InciNameTypeOption[] = [
  { id: INCI_NAME_TYPE_EU, label: "EU" },
  { id: INCI_NAME_TYPE_US, label: "US" },
]

/** How many entries the INCI cell renders before collapsing the rest into "+N" (AC17). */
export const INCI_VISIBLE_LIMIT = 3

/** One entry of the INCI column, resolved for the selected name type. */
export interface ResolvedInciName {
  /** Stable React key: one substance appears at most once in a composition. */
  substanceId: string
  name: string
  /**
   * True when the substance has no name of the selected type and its EU name is
   * being shown instead. The cell renders these muted, so the fallback is
   * visible rather than silent (AC18), and the entry is never blank.
   */
  fallback: boolean
}

/**
 * The names to show for one raw material, in the order AC17 specifies:
 * `percentageUsed` DESCENDING across ingredients and allergens alike.
 *
 * THE ORDER IS ASSERTED HERE rather than trusted from the server, and this is
 * the only reader of `InciEntry.percentageUsed`. AC17 states the ordering as a
 * property of the COLUMN, so the column is where it has to hold. Sorting a list
 * of at most a handful of substances costs nothing, and it keeps the criterion
 * true whatever order the site-data endpoint serves.
 *
 * `sort` is stable (ES2019), so entries sharing a percentage keep the
 * aggregation's order (ingredients before allergens).
 */
export function resolveInciNames(
  entries: readonly InciEntry[],
  nameTypeId: InciNameTypeId,
): ResolvedInciName[] {
  return [...entries]
    .sort((a, b) => b.percentageUsed - a.percentageUsed)
    .map((entry) => {
      if (nameTypeId === INCI_NAME_TYPE_EU) {
        return { substanceId: entry.substanceId, name: entry.euName, fallback: false }
      }
      const value = entry.namesByType[nameTypeId]
      // A blank value is treated as absent: a served empty string is "this
      // substance has no name of that type", not a name that happens to be "".
      if (value !== undefined && value.trim().length > 0) {
        return { substanceId: entry.substanceId, name: value, fallback: false }
      }
      return { substanceId: entry.substanceId, name: entry.euName, fallback: true }
    })
}

/**
 * Every name of a raw material as one line, comma-separated — the whole list,
 * uncapped.
 *
 * Used where a single string is what fits: the INCI cell's hover title (AC17's
 * "the full list appears on hover") and the autocomplete suggestion line, whose
 * own segments are already joined with `·`. The CELL uses `·` between its first
 * three entries, per AC17, and renders them as separate elements because a
 * fallback entry is styled differently from a real one.
 *
 * Returns "" when there is nothing to show, so each caller picks its own
 * placeholder.
 */
export function inciSummaryText(
  entries: readonly InciEntry[],
  nameTypeId: InciNameTypeId,
): string {
  return resolveInciNames(entries, nameTypeId)
    .map((resolved) => resolved.name)
    .join(", ")
}

/**
 * The label of the selected option, for the fallback tooltip ("no Brazil name —
 * showing the EU name"). Falls back to the raw id, which can only be seen if an
 * option disappeared between render and lookup.
 */
export function inciNameTypeLabel(
  nameTypeId: InciNameTypeId,
  options: readonly InciNameTypeOption[],
): string {
  return options.find((option) => option.id === nameTypeId)?.label ?? nameTypeId
}
