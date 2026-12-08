// src/domains/formulation/features/variants/description/components/formulas/variant-formulas-table.tsx
"use client"

import * as React from "react"
import type { Formula, FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import { SimpleDataTable } from "@/shared/components"
import { cn } from "@/shared/lib/utils"
import {
  buildVariantFormulaColumns,
  isArchived,
  isInProduction,
} from "../../lib/variant-formula-columns"

interface VariantFormulasTableProps {
  formulas: Formula[]
  loading: boolean
  statuses: readonly FormulaStatusRef[]
  currentPage: number
  totalPages: number
  pageSize: number
  totalElements: number
  onNextPage: () => void
  onPreviousPage: () => void
  onPageSizeChange: (size: number) => void
}

/**
 * The variant's version history (MP-687). UI only.
 *
 * No `onRowClick`. The formulas LIST navigates by row click, but these rows
 * carry a tint and a row-hover background would fight it — and the ticket
 * requires the code itself to be the link, which is more discoverable and
 * keyboard-reachable anyway.
 */
export function VariantFormulasTable({
  formulas,
  loading,
  statuses,
  currentPage,
  totalPages,
  pageSize,
  totalElements,
  onNextPage,
  onPreviousPage,
  onPageSizeChange,
}: VariantFormulasTableProps) {
  const columns = React.useMemo(() => buildVariantFormulaColumns({ statuses }), [statuses])

  /**
   * The production formula is tinted wherever it sits — it is usually NOT the
   * most recent row — and archived versions are dimmed rather than hidden. The
   * two are mutually exclusive: a formula holds exactly one status.
   *
   * The tint repeats itself as a `hover:` variant on purpose: `TableRow` ships
   * `hover:bg-muted/50`, which would otherwise grey the production row out from
   * under the cursor. `cn`'s tailwind-merge keeps the last of two conflicting
   * `hover:bg-*` utilities, and this one is applied last.
   */
  const rowClassName = React.useCallback(
    (formula: Formula) =>
      cn(
        isInProduction(formula) && "bg-emerald-50 hover:bg-emerald-50",
        isArchived(formula) && "opacity-60",
      ),
    [],
  )

  return (
    <SimpleDataTable
      columns={columns}
      data={formulas}
      loading={loading}
      rowClassName={rowClassName}
      emptyMessage="No formulas for this variant yet."
      currentPage={currentPage}
      totalPages={totalPages}
      pageSize={pageSize}
      totalElements={totalElements}
      onNextPage={onNextPage}
      onPreviousPage={onPreviousPage}
      onPageSizeChange={onPageSizeChange}
      responsiveColumns={[{ id: "created", breakpoint: 760 }]}
    />
  )
}
