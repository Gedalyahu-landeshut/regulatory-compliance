"use client"

/**
 * useIdentificationEdit — inline edit state for the Identification section of the batch detail
 * panel (§6.2). Lets users correct the batch's core traceability fields (supplier lot no.,
 * internal lot no., supplier, receipt date). Site stays read-only — a batch is scoped to one
 * site (§1). Mirrors `useStockEdit` / `useNotesEdit`.
 */

import { useCallback, useEffect, useState } from "react"

import type {
  BatchView,
  UpdateBatchIdentificationRequest,
} from "@/domains/raw-materials/types/batches"

export interface IdentificationDraft {
  supplierLotNo: string
  internalLotNo: string
  supplierId: string
  receiptDate: string
}

function seed(batch: BatchView): IdentificationDraft {
  return {
    supplierLotNo: batch.supplierLotNo,
    internalLotNo: batch.internalLotNo,
    supplierId: batch.supplierId,
    receiptDate: batch.receiptDate,
  }
}

export function useIdentificationEdit(
  batch: BatchView,
  onSave: (data: UpdateBatchIdentificationRequest) => Promise<void>
) {
  const [isEditing, setIsEditing] = useState(false)
  const [draft, setDraft] = useState<IdentificationDraft>(seed(batch))
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState<string | null>(null)

  // Keep the draft in sync when the selected batch changes and we are not editing.
  useEffect(() => {
    if (!isEditing) setDraft(seed(batch))
  }, [batch, isEditing])

  const setField = <K extends keyof IdentificationDraft>(
    key: K,
    value: IdentificationDraft[K]
  ) => {
    setDraft((d) => ({ ...d, [key]: value }))
  }

  const start = useCallback(() => {
    setDraft(seed(batch))
    setError(null)
    setIsEditing(true)
  }, [batch])

  const cancel = useCallback(() => {
    setDraft(seed(batch))
    setError(null)
    setIsEditing(false)
  }, [batch])

  const save = async () => {
    // §8.4 blocking validations (internalLotNo is optional — defaulted server-side).
    if (!draft.supplierLotNo.trim()) {
      setError("Supplier lot number is required.")
      return
    }
    if (!draft.supplierId) {
      setError("Supplier is required for traceability.")
      return
    }
    if (!draft.receiptDate) {
      setError("Receipt date is required.")
      return
    }
    setError(null)
    setSaving(true)
    try {
      await onSave({
        supplierLotNo: draft.supplierLotNo.trim(),
        internalLotNo: draft.internalLotNo.trim(),
        supplierId: draft.supplierId,
        receiptDate: draft.receiptDate,
      })
      setIsEditing(false)
    } finally {
      setSaving(false)
    }
  }

  return { isEditing, draft, setField, saving, error, start, cancel, save }
}

export type UseIdentificationEditResult = ReturnType<typeof useIdentificationEdit>
