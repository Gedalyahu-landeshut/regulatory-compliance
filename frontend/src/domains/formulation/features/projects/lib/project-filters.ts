// src/domains/formulation/features/projects/lib/project-filters.ts
import type { ProjectFilters } from "../types"

/** How many advanced filters are active — used to show a badge count on the button. */
export function countAdvancedFilters(filters: ProjectFilters): number {
  let n = 0
  if (filters.labId) n++
  if (filters.productTypeId) n++
  if (filters.launchDateFrom || filters.launchDateTo) n++ // range counted once
  return n
}
