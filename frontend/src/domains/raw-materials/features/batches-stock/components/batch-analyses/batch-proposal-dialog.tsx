"use client"

/**
 * Post-save batch proposals (MP-689).
 *
 * Nothing here is applied automatically: saving an analysis *proposes* a batch change and the user
 * confirms it. Dismissing changes nothing at all. Concession is recorded as an attribute of the
 * batch, not as a fifth status — `BATCH_STATUSES` gains no entry.
 */

import { useEffect, useMemo, useState } from "react"
import { addYears, format } from "date-fns"

import type { AnalysisVerdict } from "@/domains/raw-materials/types/batch-analyses"
import type { BatchProposal } from "@/domains/raw-materials/lib/batch-analysis-verdict"
import { ANALYSIS_VERDICT_LABELS } from "@/domains/raw-materials/lib/batch-analysis-verdict"
import { parseLocalDate } from "@/domains/raw-materials/lib/batches-date-utils"
import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import { Separator } from "@/shared/ui/separator"
import { Textarea } from "@/shared/ui/textarea"

interface BatchProposalDialogProps {
  /** Null closes the dialog — there is nothing to propose. */
  proposal: BatchProposal | null
  verdict: AnalysisVerdict
  /** The saved analysis's date, used to suggest a retest one year later. */
  analysisDate: string
  onRelease: () => Promise<void>
  onReject: () => Promise<void>
  onConcede: (reason: string) => Promise<void>
  onSetRetestDate: (date: string) => Promise<void>
  onDismiss: () => void
}

export function BatchProposalDialog({
  proposal,
  verdict,
  analysisDate,
  onRelease,
  onReject,
  onConcede,
  onSetRetestDate,
  onDismiss,
}: BatchProposalDialogProps) {
  const [concessionReason, setConcessionReason] = useState("")
  const [retestDate, setRetestDate] = useState("")
  const [busy, setBusy] = useState(false)
  // Branches the user has already acted on — a Conforming retest can propose two things at once.
  const [handled, setHandled] = useState<string[]>([])

  const suggestedRetestDate = useMemo(() => {
    const parsed = parseLocalDate(analysisDate) ?? new Date()
    return format(addYears(parsed, 1), "yyyy-MM-dd")
  }, [analysisDate])

  useEffect(() => {
    if (proposal) {
      setConcessionReason("")
      setRetestDate(suggestedRetestDate)
      setHandled([])
      setBusy(false)
    }
  }, [proposal, suggestedRetestDate])

  const showStatus =
    !!proposal &&
    (proposal.release || proposal.rejectOrConcede) &&
    !handled.includes("status")
  const showRetest = !!proposal && proposal.retestDate && !handled.includes("retest")

  /**
   * Close as soon as nothing is left to propose — decided here rather than in an effect. An
   * effect would read `handled` from the render *before* the reset effect had cleared it, so a
   * second proposal arriving after a fully-handled first one would dismiss itself on open.
   */
  const run = async (key: string, action: () => Promise<void>) => {
    if (!proposal) return
    setBusy(true)
    try {
      await action()
      const next = [...handled, key]
      const statusLeft =
        (proposal.release || proposal.rejectOrConcede) && !next.includes("status")
      const retestLeft = proposal.retestDate && !next.includes("retest")
      if (statusLeft || retestLeft) setHandled(next)
      else onDismiss()
    } catch {
      // Swallowed, not ignored: every action here is a hook mutation that already reported its
      // own failure with `toast.error` and rethrew, so a second toast would double it. Catching
      // is what stops that rethrow becoming an unhandled rejection. The branch is deliberately
      // NOT added to `handled` and the dialog stays open, so the user can retry or dismiss.
    } finally {
      setBusy(false)
    }
  }

  return (
    <Dialog open={proposal !== null} onOpenChange={(next) => !next && onDismiss()}>
      <DialogContent className="sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>Analysis saved — {ANALYSIS_VERDICT_LABELS[verdict]}</DialogTitle>
          <DialogDescription>
            Nothing below is applied automatically. Confirm only what you want changed on the
            batch.
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-4">
          {showStatus && proposal?.release && (
            <div className="space-y-2 rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
              <p className="text-sm text-slate-700">
                Every specified parameter passed. Release this batch from quarantine?
              </p>
              <Button size="sm" disabled={busy} onClick={() => run("status", onRelease)}>
                Set status to Released
              </Button>
            </div>
          )}

          {showStatus && proposal?.rejectOrConcede && (
            <div className="space-y-3 rounded-md border border-red-200 bg-red-50/60 p-3">
              <p className="text-sm text-red-800">
                At least one specified parameter failed. Reject this batch, or release it under
                concession with a documented reason.
              </p>
              <Button
                size="sm"
                variant="destructive"
                disabled={busy}
                onClick={() => run("status", onReject)}
              >
                Set status to Rejected
              </Button>

              <Separator />

              <div className="space-y-2">
                <Label htmlFor="concession-reason">Release under concession — reason *</Label>
                <Textarea
                  id="concession-reason"
                  rows={3}
                  className="resize-none bg-white"
                  placeholder="e.g. Deviation accepted by QA: parameter marginal, no impact on the intended use."
                  value={concessionReason}
                  onChange={(e) => setConcessionReason(e.target.value)}
                />
                <Button
                  size="sm"
                  variant="outline"
                  disabled={busy || concessionReason.trim().length === 0}
                  onClick={() => run("status", () => onConcede(concessionReason.trim()))}
                >
                  Release under concession
                </Button>
              </div>
            </div>
          )}

          {showRetest && (
            <div className="space-y-2 rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
              <Label htmlFor="proposed-retest-date">
                Conforming retest — set a new retest date?
              </Label>
              <div className="flex items-center gap-2">
                <Input
                  id="proposed-retest-date"
                  type="date"
                  className="w-44"
                  value={retestDate}
                  onChange={(e) => setRetestDate(e.target.value)}
                />
                <Button
                  size="sm"
                  variant="outline"
                  disabled={busy || !retestDate}
                  onClick={() => run("retest", () => onSetRetestDate(retestDate))}
                >
                  Update retest date
                </Button>
              </div>
            </div>
          )}
        </div>

        <DialogFooter>
          <Button variant="ghost" onClick={onDismiss} disabled={busy}>
            Not now
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
