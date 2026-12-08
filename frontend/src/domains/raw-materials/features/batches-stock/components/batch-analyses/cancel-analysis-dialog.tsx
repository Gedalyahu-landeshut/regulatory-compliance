"use client"

/**
 * Cancel a frozen analysis (MP-689). A blocking confirmation with a mandatory reason — the
 * analysis stays listed, struck through, and is excluded from every verdict and count.
 */

import { useEffect, useState } from "react"

import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Label } from "@/shared/ui/label"
import { Textarea } from "@/shared/ui/textarea"

interface CancelAnalysisDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onConfirm: (reason: string) => Promise<void>
}

export function CancelAnalysisDialog({
  open,
  onOpenChange,
  onConfirm,
}: CancelAnalysisDialogProps) {
  const [reason, setReason] = useState("")
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    if (open) {
      setReason("")
      setSubmitting(false)
    }
  }, [open])

  const handleConfirm = async () => {
    setSubmitting(true)
    try {
      await onConfirm(reason.trim())
      onOpenChange(false)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-md">
        <DialogHeader>
          <DialogTitle>Cancel this analysis?</DialogTitle>
          <DialogDescription>
            The analysis stays in the batch history, shown struck through, and no longer counts
            towards the batch&apos;s analyses. A reason is required.
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-2">
          <Label htmlFor="cancel-analysis-reason">Reason *</Label>
          <Textarea
            id="cancel-analysis-reason"
            rows={3}
            className="resize-none"
            placeholder="e.g. Sample contaminated — analysis re-run under a new record."
            value={reason}
            onChange={(e) => setReason(e.target.value)}
          />
        </div>

        <DialogFooter>
          <Button variant="outline" onClick={() => onOpenChange(false)} disabled={submitting}>
            Keep analysis
          </Button>
          <Button
            variant="destructive"
            onClick={handleConfirm}
            disabled={submitting || reason.trim().length === 0}
          >
            {submitting ? "Cancelling…" : "Cancel analysis"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
