"use client"

/**
 * useStockEdit — inline edit state for the Stock section of the batch detail panel (§6.3):
 * quantity available, unit, expiration date and retest date.
 */

import { useEffect, useState } from "react"

import type {
  BatchView,
  UpdateBatchStockRequest,
} from "@/domains/raw-materials/types/batches"

export interface StockDraft {
  qtyAvailable: string
  unitId: string
  expirationDate: string
  noExpirationDate: boolean
  retestDate: string
}

function seed(batch: BatchView): StockDraft {
  return {
    qtyAvailable: batch.qtyAvailable != null ? String(batch.qtyAvailable) : "",
    unitId: batch.unitId ?? "",
    expirationDate: batch.expirationDate ?? "",
    noExpirationDate: batch.expirationDate === null,
    retestDate: batch.retestDate ?? "",
  }
}

export function useStockEdit(
  batch: BatchView,
  onSave: (data: UpdateBatchStockRequest) => Promise<void>
) {
  const [isEditing, setIsEditing] = useState(false)
  const [draft, setDraft] = useState<StockDraft>(seed(batch))
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    if (!isEditing) setDraft(seed(batch))
  }, [batch, isEditing])

  const setField = <K extends keyof StockDraft>(key: K, value: StockDraft[K]) => {
    setDraft((d) => ({ ...d, [key]: value }))
  }

  const start = () => {
    setDraft(seed(batch))
    setError(null)
    setIsEditing(true)
  }
  const cancel = () => {
    setDraft(seed(batch))
    setError(null)
    setIsEditing(false)
  }

  const save = async () => {
    const rawQty = draft.qtyAvailable.trim()
    let qty: number | null = null
    if (rawQty) {
      const n = Number(rawQty)
      if (Number.isNaN(n) || n < 0) {
        setError("Quantity must be a positive value.")
        return
      }
      qty = n
    }
    if (qty != null && !draft.unitId) {
      setError("Please select a unit for the quantity.")
      return
    }
    if (!draft.noExpirationDate && !draft.expirationDate) {
      setError('Please enter an expiration date or check "No expiration date".')
      return
    }
    setError(null)
    setSaving(true)
    try {
      await onSave({
        qtyAvailable: qty,
        unitId: qty != null ? draft.unitId : null,
        expirationDate: draft.noExpirationDate ? null : draft.expirationDate || null,
        retestDate: draft.retestDate || null,
      })
      setIsEditing(false)
    } finally {
      setSaving(false)
    }
  }

  // Non-blocking warning (§8.4): retest after expiration.
  const warning =
    !draft.noExpirationDate &&
    draft.retestDate &&
    draft.expirationDate &&
    new Date(draft.retestDate) > new Date(draft.expirationDate)
      ? "The retest date is after the expiration date."
      : null

  return { isEditing, draft, setField, saving, error, warning, start, cancel, save }
}

export type UseStockEditResult = ReturnType<typeof useStockEdit>
