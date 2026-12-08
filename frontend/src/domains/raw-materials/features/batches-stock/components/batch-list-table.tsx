"use client"

import { AlertTriangle, Pencil, Trash2 } from "lucide-react"

import type { BatchView } from "@/domains/raw-materials/types/batches"
import type { BatchAnalysis } from "@/domains/raw-materials/types/batch-analyses"
import {
  findLatestActiveAnalysis,
  UNDER_CONCESSION_LABEL,
} from "@/domains/raw-materials/lib/batch-analysis-verdict"
import {
  formatBatchDate,
  isWithin90Days,
} from "@/domains/raw-materials/lib/batches-date-utils"
import { BatchStatusBadge } from "./batch-status-badge"
import { AnalysisVerdictBadge } from "./batch-analyses/analysis-verdict-badge"
import { Badge } from "@/shared/ui/badge"
import { Button } from "@/shared/ui/button"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { cn } from "@/shared/lib/utils"

interface BatchListTableProps {
  batches: BatchView[]
  selectedId: string | null
  onRowClick: (batch: BatchView) => void
  onEdit: (batch: BatchView) => void
  onDelete: (batch: BatchView) => void
  loading?: boolean
  /** Analyses per batch id (MP-689). Missing or empty leaves the Analyses cell blank. */
  analysesByBatch: Map<string, BatchAnalysis[]>
}

const EM_DASH = "—"

/**
 * Batch list table (§3.2). Hand-rolled with shadcn `<Table>` (mirrors the in-module
 * `site-codes-table` precedent) because it needs row-click → detail panel, selected-row
 * highlight, per-row expired opacity, and hover-revealed action icons — states the shared
 * SimpleDataTable does not expose. The per-RM list is bounded, so no server pagination.
 */
export function BatchListTable({
  batches,
  selectedId,
  onRowClick,
  onEdit,
  onDelete,
  loading = false,
  analysesByBatch,
}: BatchListTableProps) {
  return (
    <div className="rounded-md border">
      <Table>
        <TableHeader>
          <TableRow>
            <TableHead>Supplier Lot No.</TableHead>
            <TableHead>Internal Lot No.</TableHead>
            <TableHead>Site</TableHead>
            <TableHead>Supplier</TableHead>
            <TableHead>Status</TableHead>
            <TableHead>Analyses</TableHead>
            <TableHead className="text-right">Qty Available</TableHead>
            <TableHead>Receipt Date</TableHead>
            <TableHead>Expiration Date</TableHead>
            <TableHead>Retest Date</TableHead>
            <TableHead className="w-[90px] text-right">Actions</TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {loading ? (
            <TableRow>
              <TableCell colSpan={11} className="h-24 text-center text-slate-400">
                Loading batches…
              </TableCell>
            </TableRow>
          ) : batches.length === 0 ? (
            <TableRow>
              <TableCell colSpan={11} className="h-24 text-center text-slate-500">
                No batches recorded for this raw material yet.
              </TableCell>
            </TableRow>
          ) : (
            batches.map((batch) => {
              const isSelected = batch.id === selectedId
              const expWarn = isWithin90Days(batch.expirationDate)
              // Cancelled analyses are excluded, so a batch whose only analysis was cancelled
              // reads as having none — same as a batch that was never analysed.
              const latestAnalysis = findLatestActiveAnalysis(analysesByBatch.get(batch.id) ?? [])
              return (
                <TableRow
                  key={batch.id}
                  onClick={() => onRowClick(batch)}
                  data-state={isSelected ? "selected" : undefined}
                  className={cn(
                    "group cursor-pointer",
                    batch.isExpired && "opacity-50",
                    isSelected && "bg-slate-100"
                  )}
                >
                  <TableCell className="font-mono text-xs">{batch.supplierLotNo}</TableCell>
                  <TableCell className="font-mono text-xs">
                    {batch.internalLotNo || EM_DASH}
                  </TableCell>
                  <TableCell>{batch.siteName}</TableCell>
                  <TableCell>{batch.supplierName}</TableCell>
                  <TableCell>
                    <div className="flex flex-wrap items-center gap-1">
                      <BatchStatusBadge statusId={batch.effectiveStatus} />
                      {/* Concession is an attribute of the batch, never a status — the badge sits
                          beside the status badge and the status filter's options are unchanged. */}
                      {batch.releasedUnderConcession && (
                        <Badge
                          className="border border-amber-200 bg-amber-100 text-xs font-medium text-amber-800"
                          title={batch.concessionReason ?? undefined}
                        >
                          {UNDER_CONCESSION_LABEL}
                        </Badge>
                      )}
                    </div>
                  </TableCell>
                  <TableCell>
                    {latestAnalysis && <AnalysisVerdictBadge verdict={latestAnalysis.verdict} />}
                  </TableCell>
                  <TableCell className="text-right font-semibold">
                    {batch.qtyAvailable != null
                      ? `${batch.qtyAvailable} ${batch.unitCode ?? ""}`.trim()
                      : EM_DASH}
                  </TableCell>
                  <TableCell>{formatBatchDate(batch.receiptDate)}</TableCell>
                  <TableCell>
                    {batch.expirationDate ? (
                      <span
                        className={cn(
                          "inline-flex items-center gap-1",
                          expWarn && "font-medium text-orange-600"
                        )}
                      >
                        {expWarn && <AlertTriangle className="h-3.5 w-3.5" />}
                        {formatBatchDate(batch.expirationDate)}
                      </span>
                    ) : (
                      EM_DASH
                    )}
                  </TableCell>
                  <TableCell>{formatBatchDate(batch.retestDate)}</TableCell>
                  <TableCell onClick={(e) => e.stopPropagation()} className="text-right">
                    <div className="flex justify-end gap-1 opacity-0 transition-opacity group-hover:opacity-100 focus-within:opacity-100">
                      <Button
                        variant="ghost"
                        size="icon"
                        className="h-7 w-7"
                        aria-label="Edit batch"
                        onClick={() => onEdit(batch)}
                      >
                        <Pencil className="h-3.5 w-3.5" />
                      </Button>
                      <Button
                        variant="ghost"
                        size="icon"
                        className="h-7 w-7 text-red-600 hover:text-red-700"
                        aria-label="Delete batch"
                        onClick={() => onDelete(batch)}
                      >
                        <Trash2 className="h-3.5 w-3.5" />
                      </Button>
                    </div>
                  </TableCell>
                </TableRow>
              )
            })
          )}
        </TableBody>
      </Table>
    </div>
  )
}
