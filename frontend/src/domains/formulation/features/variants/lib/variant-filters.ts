// src/domains/formulation/features/variants/lib/variant-filters.ts
import type { Project } from "@/domains/formulation/features/projects/types"
import type { Variant, VariantFilters } from "../types"

/**
 * Pure client-side filter. `projects` map is used to resolve brand + product type
 * filters (the Variant carries projectId only).
 */
export function filterVariants(
  variants: readonly Variant[],
  projectsById: Map<string, Project>,
  f: VariantFilters,
): Variant[] {
  const needle = f.search.trim().toLowerCase()
  const from = f.lastModifiedFrom ? new Date(f.lastModifiedFrom).getTime() : null
  // "To" is parsed as UTC midnight (start of day); make it inclusive of the
  // whole selected day so From=To=today still matches rows modified today.
  const to = f.lastModifiedTo
    ? new Date(f.lastModifiedTo).getTime() + 86_400_000 - 1
    : null
  return variants.filter((v) => {
    if (needle) {
      const hay = `${v.code} ${v.name}`.toLowerCase()
      if (!hay.includes(needle)) return false
    }
    if (f.projectId && v.projectId !== f.projectId) return false
    // No formulator predicate: MP-693 removed that filter along with the
    // hard-stubbed `Variant.formulatorId` it read, which made every selection
    // return zero rows. It returns with a real variant -> project-team relation.
    const project = projectsById.get(v.projectId)
    if (f.brandId && project?.brandId !== f.brandId) return false
    if (f.productTypeId && project?.formulationProductTypeId !== f.productTypeId) return false
    if (from !== null || to !== null) {
      const t = new Date(v.updatedAt).getTime()
      if (from !== null && t < from) return false
      if (to !== null && t > to) return false
    }
    return true
  })
}
