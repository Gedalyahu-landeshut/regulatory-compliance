"use client"

import { LatestFormulaCard } from "./latest-formula-card"
import { VariantAttributesCard } from "./variant-attributes-card"
import type { FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import type { Variant } from "../../../types"

interface Props {
  variant: Variant
  statuses: readonly FormulaStatusRef[]
  onEdit: () => void
}

export function OverviewTab({ variant, statuses, onEdit }: Props) {
  return (
    <div className="grid grid-cols-1 gap-4 px-7 py-5 lg:grid-cols-2">
      <LatestFormulaCard variant={variant} statuses={statuses} />
      <VariantAttributesCard variant={variant} onEdit={onEdit} />
    </div>
  )
}
