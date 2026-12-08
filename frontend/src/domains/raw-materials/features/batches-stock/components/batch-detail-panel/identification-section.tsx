"use client"

import { useEffect } from "react"

import type { CompaniesResponse } from "@/domains/companies/types"
import type {
  BatchView,
  UpdateBatchIdentificationRequest,
} from "@/domains/raw-materials/types/batches"
import { useIdentificationEdit } from "@/domains/raw-materials/hooks/batches-stock/use-identification-edit"
import { IdentificationForm } from "./identification-form"

interface IdentificationSectionProps {
  batch: BatchView
  onSave: (data: UpdateBatchIdentificationRequest) => Promise<void>
  suppliers: CompaniesResponse[]
  /** When true, open directly in edit mode (triggered by the list row's Edit action, §3.2). */
  autoEdit?: boolean
  /** Called once the auto-edit intent has been consumed, so the parent can clear it. */
  onAutoEditConsumed?: () => void
}

/**
 * Identification section of the detail panel (§6.2) — smart wrapper. Owns the edit state
 * (`useIdentificationEdit`) and the auto-edit intent from the list row's Edit (✏️) action;
 * renders the read/edit UI via the dumb `IdentificationForm`. Site stays read-only — a batch is
 * scoped to one site (§1).
 */
export function IdentificationSection({
  batch,
  onSave,
  suppliers,
  autoEdit = false,
  onAutoEditConsumed,
}: IdentificationSectionProps) {
  const edit = useIdentificationEdit(batch, onSave)
  const { start } = edit

  // Enter edit mode when the list row's Edit (✏️) action requests it, then clear the intent.
  useEffect(() => {
    if (autoEdit) {
      start()
      onAutoEditConsumed?.()
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [autoEdit, batch.id])

  return <IdentificationForm batch={batch} suppliers={suppliers} {...edit} />
}
