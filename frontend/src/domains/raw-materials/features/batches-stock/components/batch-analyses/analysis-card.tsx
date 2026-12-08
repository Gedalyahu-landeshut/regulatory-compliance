"use client"

/**
 * One analysis, as a collapsible card (MP-689).
 *
 * The collapsed row is the point: verdict, type, date, who ran it, how many parameters, how many
 * failed and which specification version it was pinned to — enough to answer "is this lot good?"
 * without expanding anything.
 */

import { useState } from "react"
import { ChevronDown, ChevronRight, Pencil, Ban } from "lucide-react"

import type { BatchAnalysis } from "@/domains/raw-materials/types/batch-analyses"
import {
  countFailedRows,
  formatResult,
  formatSpecification,
  isAnalysisFrozen,
} from "@/domains/raw-materials/lib/batch-analysis-verdict"
import { formatBatchDate } from "@/domains/raw-materials/lib/batches-date-utils"
import { AnalysisVerdictBadge, ParameterVerdictLabel } from "./analysis-verdict-badge"
import { Badge } from "@/shared/ui/badge"
import { Button } from "@/shared/ui/button"
import { Collapsible, CollapsibleContent, CollapsibleTrigger } from "@/shared/ui/collapsible"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { cn } from "@/shared/lib/utils"

interface AnalysisCardProps {
  analysis: BatchAnalysis
  onEdit: () => void
  onCancel: () => void
}

export function AnalysisCard({ analysis, onEdit, onCancel }: AnalysisCardProps) {
  const [expanded, setExpanded] = useState(false)

  const failedCount = countFailedRows(analysis.rows)
  const frozen = isAnalysisFrozen(analysis)
  const cancelled = analysis.cancelled
  // The pinned specification version was deleted, which nulls the pin and makes the analysis
  // read-only: re-seeding its rows would judge it against criteria it never carried, and the
  // server refuses the update with a 409. Cancel stays available — the record is still evidence.
  const pinLost = analysis.specVersionId === null
  const editable = !frozen && !pinLost

  return (
    <Collapsible
      open={expanded}
      onOpenChange={setExpanded}
      className={cn(
        "rounded-md border border-slate-200 bg-white",
        cancelled && "border-slate-200 bg-slate-50/60"
      )}
    >
      <CollapsibleTrigger asChild>
        <button
          type="button"
          className="flex w-full items-start justify-between gap-3 px-3 py-2.5 text-left hover:bg-slate-50"
        >
          <div className={cn("min-w-0 space-y-1", cancelled && "opacity-60")}>
            <div className="flex flex-wrap items-center gap-2">
              {expanded ? (
                <ChevronDown className="h-4 w-4 shrink-0 text-slate-400" />
              ) : (
                <ChevronRight className="h-4 w-4 shrink-0 text-slate-400" />
              )}
              <span className={cn(cancelled && "line-through")}>
                <AnalysisVerdictBadge verdict={analysis.verdict} />
              </span>
              <span
                className={cn(
                  "text-sm font-medium text-slate-900",
                  cancelled && "line-through"
                )}
              >
                {analysis.typeLabel}
              </span>
              {cancelled && (
                <Badge className="border border-slate-300 bg-slate-100 font-medium text-slate-600">
                  Cancelled
                </Badge>
              )}
            </div>
            <div
              className={cn(
                "flex flex-wrap items-center gap-x-3 gap-y-1 pl-6 text-xs text-slate-500",
                cancelled && "line-through"
              )}
            >
              <span>{formatBatchDate(analysis.analysisDate)}</span>
              <span>{analysis.performedBy}</span>
              <span>
                {analysis.rows.length} parameter{analysis.rows.length === 1 ? "" : "s"}
              </span>
              {failedCount > 0 && (
                <span className="font-medium text-red-600">{failedCount} failed</span>
              )}
              <span>Spec V{analysis.specVersionNumber}</span>
            </div>
            {cancelled && analysis.cancellationReason && (
              <p className="pl-6 text-xs text-slate-500">
                Cancelled — {analysis.cancellationReason}
              </p>
            )}
          </div>
        </button>
      </CollapsibleTrigger>

      <CollapsibleContent>
        <div className="space-y-3 border-t border-slate-100 px-3 py-3">
          <div className="overflow-x-auto rounded-md border">
            <Table>
              <TableHeader>
                <TableRow className="bg-slate-50">
                  <TableHead className="font-semibold">Parameter</TableHead>
                  <TableHead className="font-semibold">Specification</TableHead>
                  <TableHead className="font-semibold">Result</TableHead>
                  <TableHead className="font-semibold">Verdict</TableHead>
                  <TableHead className="font-semibold">Comment</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {analysis.rows.map((row) => (
                  <TableRow key={row.id}>
                    <TableCell className="font-medium text-slate-900">
                      {row.analysisDefinitionName}
                    </TableCell>
                    <TableCell
                      className={cn(
                        "text-sm",
                        row.specified ? "text-slate-700" : "italic text-slate-400"
                      )}
                    >
                      {formatSpecification(row)}
                    </TableCell>
                    <TableCell className="text-sm text-slate-700">{formatResult(row)}</TableCell>
                    <TableCell>
                      {/* The verdict the write side stored, not a client-side recomputation — so
                          this column can never disagree with the badge above. */}
                      <ParameterVerdictLabel verdict={row.verdict} />
                    </TableCell>
                    <TableCell className="text-sm text-slate-600">{row.comment || "—"}</TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </div>

          {!cancelled && (
            <div className="flex items-center justify-end gap-3">
              {pinLost && !frozen && (
                <p className="text-xs text-slate-500">
                  Specification version {analysis.specVersionNumber} was deleted — this analysis
                  can no longer be edited.
                </p>
              )}
              {editable ? (
                <Button variant="outline" size="sm" className="gap-1" onClick={onEdit}>
                  <Pencil className="h-3.5 w-3.5" />
                  Edit
                </Button>
              ) : (
                <Button
                  variant="outline"
                  size="sm"
                  className="gap-1 text-red-600 hover:text-red-700"
                  onClick={onCancel}
                >
                  <Ban className="h-3.5 w-3.5" />
                  Cancel analysis
                </Button>
              )}
            </div>
          )}
        </div>
      </CollapsibleContent>
    </Collapsible>
  )
}
