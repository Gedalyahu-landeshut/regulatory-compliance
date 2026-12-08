"use client"

/**
 * Batch analysis dialog (MP-689) — the write side.
 *
 * Smart component: owns the RHF form through `useBatchAnalysisForm`, submits through the callbacks
 * the page wired to `useBatchAnalyses`, and hands the saved analysis back so the caller can decide
 * what to propose for the batch.
 */

import { useSession } from "next-auth/react"

import type {
  BatchAnalysis,
  CreateBatchAnalysisRequest,
  UpdateBatchAnalysisRequest,
} from "@/domains/raw-materials/types/batch-analyses"
import { useBatchAnalysisForm } from "@/domains/raw-materials/hooks/batches-stock/use-batch-analysis-form"
import { BatchAnalysisForm } from "./batch-analysis-form"
import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"

interface BatchAnalysisDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  rawMaterialId: string
  batchId: string
  /** The analysis being edited, or null when recording a new one. */
  existing: BatchAnalysis | null
  onCreate: (data: CreateBatchAnalysisRequest) => Promise<BatchAnalysis>
  onUpdate: (id: string, data: UpdateBatchAnalysisRequest) => Promise<BatchAnalysis>
  onSaved: (analysis: BatchAnalysis) => void
}

export function BatchAnalysisDialog({
  open,
  onOpenChange,
  rawMaterialId,
  batchId,
  existing,
  onCreate,
  onUpdate,
  onSaved,
}: BatchAnalysisDialogProps) {
  const { data: session } = useSession()
  const controller = useBatchAnalysisForm({
    open,
    rawMaterialId,
    existing,
    defaultPerformedBy: session?.user?.name ?? "",
  })

  const { buildSubmitHandler, submitting, selectedVersion } = controller

  const handleSubmit = buildSubmitHandler(async (values) => {
    const saved = existing
      ? await onUpdate(existing.id, values)
      : await onCreate({ ...values, batchId })
    onOpenChange(false)
    onSaved(saved)
  })

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-5xl">
        <DialogHeader>
          <DialogTitle>{existing ? "Edit analysis" : "Record analysis"}</DialogTitle>
        </DialogHeader>

        <BatchAnalysisForm controller={controller} />

        <DialogFooter>
          <Button variant="outline" onClick={() => onOpenChange(false)} disabled={submitting}>
            Cancel
          </Button>
          <Button onClick={handleSubmit} disabled={submitting || !selectedVersion}>
            {submitting ? "Saving…" : "Save analysis"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
