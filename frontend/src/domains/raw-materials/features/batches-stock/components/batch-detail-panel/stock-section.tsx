"use client"

import type { BatchView, UpdateBatchStockRequest } from "@/domains/raw-materials/types/batches"
import { isDatePast, isWithin90Days } from "@/domains/raw-materials/lib/batches-date-utils"
import { useStockEdit } from "@/domains/raw-materials/hooks/batches-stock/use-stock-edit"
import { useUnitsReference } from "@/domains/raw-materials/hooks/code-pricing/use-units-reference"
import { StockForm } from "./stock-form"

interface StockSectionProps {
  batch: BatchView
  onSave: (data: UpdateBatchStockRequest) => Promise<void>
}

/**
 * Stock section of the detail panel (§6.3) — smart wrapper. Owns the edit state (`useStockEdit`)
 * and the derived expiry/retest display signals, and fetches the live quantity-units reference
 * list (`useUnitsReference`, `code-pricing`'s pattern) for the edit-mode Unit select; renders the
 * UI via the dumb `StockForm`.
 */
export function StockSection({ batch, onSave }: StockSectionProps) {
  const edit = useStockEdit(batch, onSave)
  const { units } = useUnitsReference()
  const expWarn = isWithin90Days(batch.expirationDate)
  const retestPast = isDatePast(batch.retestDate)

  return (
    <StockForm batch={batch} expWarn={expWarn} retestPast={retestPast} units={units} {...edit} />
  )
}
