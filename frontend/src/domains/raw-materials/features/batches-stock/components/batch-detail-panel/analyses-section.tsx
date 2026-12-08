"use client"

/**
 * Analyses section (§6.5, MP-689) — the read side of a batch's internal analyses.
 *
 * A stack of collapsible cards, newest first, in the detail panel's right column. Owns only UI
 * state (which dialog is open, which analysis is being edited or cancelled, the pending proposal);
 * every mutation goes through callbacks the page wired to `useBatchAnalyses`.
 *
 * Scope note: this records analyses performed **internally**. A supplier CoA is the authoritative
 * document and is deliberately not transcribed here — a customer who trusts one flips the batch
 * status by hand with the existing status dropdown.
 */

import { useMemo, useState } from "react"
import { FlaskConical, Plus } from "lucide-react"

import type {
  BatchAnalysis,
  CreateBatchAnalysisRequest,
  UpdateBatchAnalysisRequest,
} from "@/domains/raw-materials/types/batch-analyses"
import type { BatchStatusId } from "@/domains/raw-materials/types/batches"
import {
  compareByRecency,
  deriveBatchProposal,
  type BatchProposal,
} from "@/domains/raw-materials/lib/batch-analysis-verdict"
import { AnalysisCard } from "../batch-analyses/analysis-card"
import { BatchAnalysisDialog } from "../batch-analyses/batch-analysis-dialog"
import { BatchProposalDialog } from "../batch-analyses/batch-proposal-dialog"
import { CancelAnalysisDialog } from "../batch-analyses/cancel-analysis-dialog"
import { Button } from "@/shared/ui/button"

interface AnalysesSectionProps {
  analyses: BatchAnalysis[]
  /** True while the analyses are still loading — distinguishes "none yet" from "not known yet". */
  loading: boolean
  /** Set when the load failed, so an empty list is never read as "no analysis was performed". */
  error: Error | null
  rawMaterialId: string
  batchId: string
  /** The batch's effective status — decides what a saved analysis may propose. */
  batchStatus: BatchStatusId
  onCreate: (data: CreateBatchAnalysisRequest) => Promise<BatchAnalysis>
  onUpdate: (id: string, data: UpdateBatchAnalysisRequest) => Promise<BatchAnalysis>
  onCancel: (id: string, reason: string) => Promise<BatchAnalysis>
  onRelease: () => Promise<void>
  onReject: () => Promise<void>
  onConcede: (reason: string) => Promise<void>
  onSetRetestDate: (date: string) => Promise<void>
}

interface PendingProposal {
  proposal: BatchProposal
  analysis: BatchAnalysis
}

export function AnalysesSection({
  analyses,
  loading,
  error,
  rawMaterialId,
  batchId,
  batchStatus,
  onCreate,
  onUpdate,
  onCancel,
  onRelease,
  onReject,
  onConcede,
  onSetRetestDate,
}: AnalysesSectionProps) {
  const [dialogOpen, setDialogOpen] = useState(false)
  const [editing, setEditing] = useState<BatchAnalysis | null>(null)
  const [cancelling, setCancelling] = useState<BatchAnalysis | null>(null)
  const [pending, setPending] = useState<PendingProposal | null>(null)

  const ordered = useMemo(() => analyses.slice().sort(compareByRecency), [analyses])

  const handleAdd = () => {
    setEditing(null)
    setDialogOpen(true)
  }

  const handleEdit = (analysis: BatchAnalysis) => {
    setEditing(analysis)
    setDialogOpen(true)
  }

  const handleSaved = (analysis: BatchAnalysis) => {
    setEditing(null)
    const proposal = deriveBatchProposal(analysis.verdict, analysis.type, batchStatus)
    setPending(proposal ? { proposal, analysis } : null)
  }

  return (
    <section className="space-y-3">
      <div className="flex items-center justify-between">
        <h3 className="text-sm font-semibold text-slate-700">Analyses</h3>
        <Button variant="outline" size="sm" className="h-7 gap-1" onClick={handleAdd}>
          <Plus className="h-3.5 w-3.5" />
          Add analysis
        </Button>
      </div>

      {/* Whatever is known comes first — a refetch after a save must not blank the stack. With
          nothing to show, say *why*: an empty list would otherwise assert this lot was never
          analysed when the analyses are merely still loading, or failed to load. */}
      {ordered.length > 0 ? (
        <div className="space-y-2">
          {ordered.map((analysis) => (
            <AnalysisCard
              key={analysis.id}
              analysis={analysis}
              onEdit={() => handleEdit(analysis)}
              onCancel={() => setCancelling(analysis)}
            />
          ))}
        </div>
      ) : loading ? (
        <div className="rounded-md border border-dashed border-slate-200 bg-slate-50/50 px-4 py-6 text-center">
          <p className="text-sm text-slate-500">Loading analyses…</p>
        </div>
      ) : error ? (
        <div className="rounded-md border border-dashed border-destructive/40 bg-destructive/5 px-4 py-6 text-center">
          <p className="text-sm text-destructive">Failed to load analyses: {error.message}</p>
          <p className="mt-1 text-xs text-slate-500">
            Use Retry above the batch list to load them again.
          </p>
        </div>
      ) : (
        <div className="flex flex-col items-center gap-2 rounded-md border border-dashed border-slate-200 bg-slate-50/50 px-4 py-6 text-center">
          <FlaskConical className="h-6 w-6 text-slate-300" />
          <p className="text-sm text-slate-500">
            No analysis recorded for this batch. Record one to capture what the lab measured against
            a specification version.
          </p>
        </div>
      )}

      <BatchAnalysisDialog
        open={dialogOpen}
        onOpenChange={(open) => {
          setDialogOpen(open)
          if (!open) setEditing(null)
        }}
        rawMaterialId={rawMaterialId}
        batchId={batchId}
        existing={editing}
        onCreate={onCreate}
        onUpdate={onUpdate}
        onSaved={handleSaved}
      />

      <CancelAnalysisDialog
        open={cancelling !== null}
        onOpenChange={(open) => !open && setCancelling(null)}
        onConfirm={async (reason) => {
          if (!cancelling) return
          await onCancel(cancelling.id, reason)
          setCancelling(null)
        }}
      />

      <BatchProposalDialog
        proposal={pending?.proposal ?? null}
        verdict={pending?.analysis.verdict ?? "INCOMPLETE"}
        analysisDate={pending?.analysis.analysisDate ?? ""}
        onRelease={onRelease}
        onReject={onReject}
        onConcede={onConcede}
        onSetRetestDate={onSetRetestDate}
        onDismiss={() => setPending(null)}
      />
    </section>
  )
}
