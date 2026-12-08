import type {
  IngredientCompositionResponse,
  AllergenCompositionResponse,
} from "@/domains/raw-materials/api/composition"
import type { SubstanceIdentifier } from "@/domains/substances/types"

// ============================================================================
// Types
// ============================================================================


/**
 * Filter options for composition table display
 */
export type CompositionFilterType = "all" | "ingredients" | "allergens"

/**
 * Unified row type for the composition table
 * Combines data from both ingredient and allergen composition responses
 * into a single row structure for unified table display
 */
export interface CompositionRow {
  id: string
  type: "ingredient" | "allergen"
  substanceId: string
  inciNameEu: string
  inciNameUs: string
  identifiers: SubstanceIdentifier[]
  selectedIdentifierId: string | null
  percentageUsed: number
  percentageMin?: number
  percentageMax?: number
  origins?: string
  reachRegistrationNumber?: string
  // For ingredients that are allergen substances
  isAllergenSubstance?: boolean
  // For allergens
  allergenGroupNames?: string[]
  includeInMainIngredients?: boolean
}

// ============================================================================
// Identifier Display Helpers
// ============================================================================

/**
 * Format an identifier for display in a dropdown option.
 * Shows "CAS: 68-12-2, 123-45-6 / EINECS: 200-679-5" — no source prefix.
 */
export function formatIdentifierLabel(identifier: SubstanceIdentifier): string {
  const parts: string[] = []

  if (identifier.casNumbers && identifier.casNumbers.length > 0) {
    parts.push(`CAS: ${identifier.casNumbers.join(", ")}`)
  }

  if (identifier.einecsNumbers && identifier.einecsNumbers.length > 0) {
    parts.push(`EINECS: ${identifier.einecsNumbers.join(", ")}`)
  }

  return parts.length > 0 ? parts.join(" / ") : "—"
}

/**
 * Get the display string for the selected identifier in a table cell.
 * Shows CAS & EINECS numbers from the selected identifier.
 * Returns "—" if no identifier is selected.
 */
export function getSelectedIdentifierDisplay(
  identifiers: SubstanceIdentifier[],
  selectedIdentifierId: string | null
): string {
  if (!selectedIdentifierId || !identifiers || identifiers.length === 0) {
    return "—"
  }

  const selected = identifiers.find((id) => id.id === selectedIdentifierId)
  if (!selected) return "—"

  const parts: string[] = []

  if (selected.casNumbers && selected.casNumbers.length > 0) {
    parts.push(`CAS: ${selected.casNumbers.join(", ")}`)
  }

  if (selected.einecsNumbers && selected.einecsNumbers.length > 0) {
    parts.push(`EINECS: ${selected.einecsNumbers.join(", ")}`)
  }

  return parts.length > 0 ? parts.join(" / ") : "—"
}

/**
 * Get CAS numbers from the selected identifier, without label prefix.
 * For use in table columns where the header already says "CAS Number".
 */
export function getSelectedCasDisplay(
  identifiers: SubstanceIdentifier[],
  selectedIdentifierId: string | null
): string {
  if (!selectedIdentifierId || !identifiers || identifiers.length === 0) {
    return "—"
  }
  const selected = identifiers.find((id) => id.id === selectedIdentifierId)
  if (!selected || !selected.casNumbers || selected.casNumbers.length === 0) {
    return "—"
  }
  return selected.casNumbers.join(", ")
}

/**
 * Get EINECS numbers from the selected identifier, without label prefix.
 * For use in table columns where the header already says "EINECS Number".
 */
export function getSelectedEinecsDisplay(
  identifiers: SubstanceIdentifier[],
  selectedIdentifierId: string | null
): string {
  if (!selectedIdentifierId || !identifiers || identifiers.length === 0) {
    return "—"
  }
  const selected = identifiers.find((id) => id.id === selectedIdentifierId)
  if (!selected || !selected.einecsNumbers || selected.einecsNumbers.length === 0) {
    return "—"
  }
  return selected.einecsNumbers.join(", ")
}

// ============================================================================
// Utility Functions
// ============================================================================

/**
 * Format a percentage value to a string with 6 decimal places
 * Returns "—" for null/undefined values
 */
export function formatPercentage(value?: number): string {
  if (value === undefined || value === null) return "—"
  return `${value.toFixed(6)}%`
}

/**
 * Merge ingredient and allergen composition responses into unified rows,
 * ordered by CONCENTRATION — `percentageUsed` descending ACROSS BOTH
 * CATEGORIES, not ingredients first and allergens after.
 *
 * The old "ingredients first, then allergens" order was replaced by MP-690's
 * AC17, which specifies the concentration order for the formula composition
 * grid's aggregated INCI column. That column is now aggregated server-side
 * (`POST /v1/raw-materials/site-data`) in the same order; the raw-material
 * Composition card (`features/composition/.../composition-table.tsx`) is this
 * function's consumer and lists its rows the same way, which is also how a
 * composition is conventionally read.
 *
 * `includeInMainIngredients` is deliberately NOT consulted: it decides whether
 * an allergen is *also* shown in the main ingredients table of that card, not
 * whether it is part of the composition. Every ingredient and every allergen is
 * returned exactly once.
 *
 * Ties keep their incoming order (ingredients before allergens, each in server
 * order), because `Array.prototype.sort` is stable as of ES2019.
 *
 * @param ingredients list of ingredient composition responses
 * @param allergens list of allergen composition responses
 * @returns unified list of composition rows, most concentrated first
 */
export function mergeCompositionRows(
  ingredients: IngredientCompositionResponse[],
  allergens: AllergenCompositionResponse[]
): CompositionRow[] {
  const ingredientRows: CompositionRow[] = ingredients.map((ing) => ({
    id: ing.id,
    type: "ingredient" as const,
    substanceId: ing.substanceId,
    inciNameEu: ing.inciNameEu,
    inciNameUs: ing.inciNameUs,
    identifiers: ing.identifiers,
    selectedIdentifierId: ing.selectedIdentifierId,
    percentageUsed: ing.percentageUsed,
    percentageMin: ing.percentageMin,
    percentageMax: ing.percentageMax,
    origins: ing.origins,
    reachRegistrationNumber: ing.reachRegistrationNumber,
    isAllergenSubstance: ing.isAllergenSubstance,
    includeInMainIngredients: ing.includeInMainIngredients,
  }))

  const allergenRows: CompositionRow[] = allergens.map((alg) => ({
    id: alg.id,
    type: "allergen" as const,
    substanceId: alg.substanceId,
    inciNameEu: alg.inciNameEu,
    inciNameUs: alg.inciNameUs,
    identifiers: alg.identifiers,
    selectedIdentifierId: alg.selectedIdentifierId,
    percentageUsed: alg.percentageUsed,
    percentageMin: alg.percentageMin,
    percentageMax: alg.percentageMax,
    origins: alg.origins,
    reachRegistrationNumber: alg.reachRegistrationNumber,
    allergenGroupNames: alg.allergenGroupNames,
    includeInMainIngredients: alg.includeInMainIngredients,
  }))

  // Concentration order, across both categories (MP-690 AC17). Stable, so rows
  // sharing a percentage keep ingredient-then-allergen order.
  return [...ingredientRows, ...allergenRows].sort(
    (a, b) => b.percentageUsed - a.percentageUsed
  )
}

/**
 * Filter composition rows based on filter type
 *
 * @param rows all composition rows
 * @param filterType filter to apply
 * @returns filtered rows
 */
export function filterCompositionRows(
  rows: CompositionRow[],
  filterType: CompositionFilterType
): CompositionRow[] {
  if (filterType === "all") return rows
  if (filterType === "ingredients") return rows.filter((r) => r.type === "ingredient")
  return rows.filter((r) => r.type === "allergen")
}

/**
 * Count allergens excluding those explicitly included in main ingredients
 * (since they appear in the ingredient table)
 *
 * @param allergens list of allergen composition responses
 * @returns count of allergens not included in main ingredients
 */
export function countExcludedAllergens(allergens: AllergenCompositionResponse[]): number {
  return allergens.filter((a) => !a.includeInMainIngredients).length
}

/**
 * Determine if a row represents an allergen in the ingredient table
 * (allergen substance that was explicitly included in main ingredients)
 *
 * @param row composition row
 * @returns true if allergen in ingredient table
 */
export function isAllergenInIngredients(row: CompositionRow): boolean {
  return row.type === "ingredient" && row.isAllergenSubstance === true
}

/**
 * Determine if a row represents an allergen in the allergen table
 *
 * @param row composition row
 * @returns true if allergen in allergen table
 */
export function isAllergenInAllergenTable(row: CompositionRow): boolean {
  return row.type === "allergen"
}

/**
 * Determine if a substance should show the allergen toggle button
 * Toggle should appear for:
 * - Allergens in allergen table
 * - Allergen substances in ingredient table
 *
 * @param row composition row
 * @returns true if toggle should be shown
 */
export function shouldShowAllergenToggle(row: CompositionRow): boolean {
  return isAllergenInAllergenTable(row) || isAllergenInIngredients(row)
}

/**
 * Get the toggle tooltip text based on row state
 * Explains what will happen when toggle is clicked
 *
 * @param row composition row
 * @returns tooltip text
 */
export function getAllergenToggleTooltip(row: CompositionRow): string {
  const isIncluded = isAllergenInIngredients(row) || row.includeInMainIngredients
  return isIncluded ? "Exclude from 100% total" : "Include in 100% total"
}
