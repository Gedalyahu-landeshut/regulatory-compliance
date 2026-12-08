"use client"

import { useState } from "react"
import { History, X } from "lucide-react"
import { toast } from "sonner"

import type { CompaniesResponse } from "@/domains/companies/types"
import type {
  BatchStatusId,
  BatchView,
  UpdateBatchIdentificationRequest,
  UpdateBatchStockRequest,
} from "@/domains/raw-materials/types/batches"
import type {
  BatchAnalysis,
  CreateBatchAnalysisRequest,
  UpdateBatchAnalysisRequest,
} from "@/domains/raw-materials/types/batch-analyses"
import { UNDER_CONCESSION_LABEL } from "@/domains/raw-materials/lib/batch-analysis-verdict"
import {
  STATUS_REJECTED,
  STATUS_RELEASED,
} from "@/domains/raw-materials/lib/batches-reference-data"
import { BatchStatusBadge } from "../batch-status-badge"
import { IdentificationSection } from "./identification-section"
import { StockSection } from "./stock-section"
import { NotesSection } from "./notes-section"
import { AnalysesSection } from "./analyses-section"
import { BatchHistoryDialog } from "./batch-history-dialog"
import { StatusChangeDropdown } from "./status-change-dropdown"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Card, CardContent } from "@/shared/ui/card"
import { Separator } from "@/shared/ui/separator"

interface BatchDetailPanelProps {
  batch: BatchView
  onClose: () => void
  onChangeStatus: (statusId: BatchStatusId) => Promise<void>
  onSaveStock: (data: UpdateBatchStockRequest) => Promise<void>
  onSaveIdentification: (data: UpdateBatchIdentificationRequest) => Promise<void>
  onSaveNotes: (notes: string) => Promise<void>
  suppliers: CompaniesResponse[]
  /** When true, open the Identification section directly in edit mode (list row Edit action). */
  autoEditIdentification?: boolean
  onAutoEditConsumed?: () => void
  /** Analyses recorded on this batch (MP-689). */
  analyses: BatchAnalysis[]
  /** True while the analyses are being fetched — the section must not claim there are none yet. */
  analysesLoading: boolean
  /** Set when that fetch failed, so the section reports it instead of showing an empty state. */
  analysesError: Error | null
  rawMaterialId: string
  onCreateAnalysis: (data: CreateBatchAnalysisRequest) => Promise<BatchAnalysis>
  onUpdateAnalysis: (id: string, data: UpdateBatchAnalysisRequest) => Promise<BatchAnalysis>
  onCancelAnalysis: (id: string, reason: string) => Promise<BatchAnalysis>
  /**
   * Records the concession. The endpoint releases the batch in the same transaction, so the
   * caller's only remaining job is to refresh the batch it just changed.
   */
  onReleaseUnderConcession: (reason: string) => Promise<void>
  onSetRetestDate: (date: string) => Promise<void>
}

/** Batch Detail Panel (§6): header + two equal columns (left: id/stock/notes, right: analyses/history). */
export function BatchDetailPanel({
  batch,
  onClose,
  onChangeStatus,
  onSaveStock,
  onSaveIdentification,
  onSaveNotes,
  suppliers,
  autoEditIdentification = false,
  onAutoEditConsumed,
  analyses,
  analysesLoading,
  analysesError,
  rawMaterialId,
  onCreateAnalysis,
  onUpdateAnalysis,
  onCancelAnalysis,
  onReleaseUnderConcession,
  onSetRetestDate,
}: BatchDetailPanelProps) {
  const [isHistoryDialogOpen, setIsHistoryDialogOpen] = useState(false)

  return (
    <Card className="border-slate-200">
      <CardContent className="space-y-4 pt-6">
        {/* Header */}
        <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex flex-wrap items-center gap-2">
            <span className="font-mono text-sm font-semibold text-slate-900">
              {batch.supplierLotNo}
            </span>
            <BatchStatusBadge statusId={batch.effectiveStatus} />
            {batch.releasedUnderConcession && (
              <Badge
                className="border border-amber-200 bg-amber-100 font-medium text-amber-800"
                title={batch.concessionReason ?? undefined}
              >
                {UNDER_CONCESSION_LABEL}
              </Badge>
            )}
            <Badge variant="outline" className="border-slate-200 text-slate-600">
              {batch.siteName}
            </Badge>
          </div>
          <div className="flex items-center gap-3">
            <div className="flex items-center gap-2">
              <span className="text-sm font-medium text-slate-600">Status</span>
              <StatusChangeDropdown batch={batch} onChangeStatus={onChangeStatus} />
            </div>
            <Button
              variant="outline"
              size="sm"
              className="gap-1"
              onClick={() => setIsHistoryDialogOpen(true)}
            >
              <History className="h-4 w-4" />
              History
            </Button>
            <Button
              variant="ghost"
              size="sm"
              className="gap-1"
              aria-label="Close detail panel"
              onClick={onClose}
            >
              <X className="h-4 w-4" />
              Close
            </Button>
          </div>
        </div>

        <Separator />

        {/* Two-column body */}
        <div className="grid gap-6 lg:grid-cols-2">
          <div className="space-y-6">
            <IdentificationSection
              batch={batch}
              onSave={onSaveIdentification}
              suppliers={suppliers}
              autoEdit={autoEditIdentification}
              onAutoEditConsumed={onAutoEditConsumed}
            />
            <StockSection batch={batch} onSave={onSaveStock} />
            <NotesSection notes={batch.notes} onSave={onSaveNotes} />
          </div>
          <div className="space-y-6">
            <AnalysesSection
              analyses={analyses}
              loading={analysesLoading}
              error={analysesError}
              rawMaterialId={rawMaterialId}
              batchId={batch.id}
              batchStatus={batch.effectiveStatus}
              onCreate={onCreateAnalysis}
              onUpdate={onUpdateAnalysis}
              onCancel={onCancelAnalysis}
              onRelease={() => onChangeStatus(STATUS_RELEASED)}
              onReject={() => onChangeStatus(STATUS_REJECTED)}
              onConcede={async (reason) => {
                // One write. `PATCH /v1/batches/{id}/concession` stores the flag and the reason
                // and moves the batch to RELEASED in the same transaction, writing both the
                // STATUS_CHANGED and the RELEASED_UNDER_CONCESSION audit entries — so there is no
                // follow-up status change to make, and no ordering to get wrong.
                //
                // The reason is deliberately NOT appended to the free-text notes any more: the
                // backend now persists it on the batch, and writing it twice would duplicate the
                // justification in two places that could then disagree.
                await onReleaseUnderConcession(reason)
                toast.success("Batch released under concession")
              }}
              onSetRetestDate={onSetRetestDate}
            />
          </div>
        </div>
      </CardContent>

      <BatchHistoryDialog
        open={isHistoryDialogOpen}
        onOpenChange={setIsHistoryDialogOpen}
        auditTrail={batch.auditTrail}
      />
    </Card>
  )
}
