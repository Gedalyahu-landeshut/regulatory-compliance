// src/domains/formulation/features/formulas/lib/formula-routes.ts

/**
 * The Formula detail route. This feature owns `/formulation/formulas/[formulaId]`,
 * so every link to a formula — including the ones on the Variant surfaces
 * (MP-693) — builds its href here rather than repeating the template string.
 */
export function formulaHref(formulaId: string): string {
  return `/formulation/formulas/${formulaId}`
}
