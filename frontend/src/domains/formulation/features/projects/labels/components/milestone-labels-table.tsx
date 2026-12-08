// src/domains/formulation/features/projects/labels/components/milestone-labels-table.tsx
"use client"

import * as React from "react"
import { format } from "date-fns"
import { Pencil, Trash2 } from "lucide-react"
import { Badge } from "@/shared/ui/badge"
import { Button } from "@/shared/ui/button"
import { cn } from "@/shared/lib/utils"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/shared/ui/alert-dialog"
import type { MilestoneLabel } from "../../types"

interface MilestoneLabelsTableProps {
  labels: MilestoneLabel[]
  /** Map of labelId → number of active templates referencing it. Missing keys treated as 0. */
  usageById: Record<string, number>
  onEdit: (label: MilestoneLabel) => void
  onDelete: (id: string) => Promise<void>
}

export function MilestoneLabelsTable({ labels, usageById, onEdit, onDelete }: MilestoneLabelsTableProps) {
  const [pendingDelete, setPendingDelete] = React.useState<MilestoneLabel | null>(null)
  const [isDeleting, setIsDeleting] = React.useState(false)

  return (
    <div className="rounded-lg border border-slate-200 bg-white">
      <Table className="text-left">
        <TableHeader>
          <TableRow className="border-b border-slate-200 text-[11px] uppercase tracking-wide text-slate-500">
            <TableHead className="px-4 py-2">Label</TableHead>
            <TableHead className="px-4 py-2">Active</TableHead>
            <TableHead className="px-4 py-2">Last modified</TableHead>
            <TableHead className="w-24 px-4 py-2 text-right">Actions</TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {labels.length === 0 ? (
            <TableRow>
              <TableCell colSpan={4} className="px-4 py-10 text-center text-sm text-slate-400">
                No labels found.
              </TableCell>
            </TableRow>
          ) : (
            labels.map((label) => {
              const usage = usageById[label.id] ?? 0
              return (
                <TableRow
                  key={label.id}
                  className={cn(
                    "border-b border-slate-100 last:border-0",
                    !label.active && "bg-slate-50/60 text-slate-500",
                  )}
                >
                  <TableCell className="px-4 py-3">
                    <div>
                      <div className="flex items-center gap-2">
                        <span className={cn("font-medium", label.active ? "text-slate-900" : "text-slate-500")}>
                          {label.name}
                        </span>
                        {!label.active ? (
                          <span className="inline-flex rounded-full bg-slate-200 px-1.5 py-0.5 text-[10px] font-semibold uppercase tracking-wide text-slate-600">
                            Inactive
                          </span>
                        ) : null}
                      </div>
                      <div className="mt-0.5 text-[11px] text-slate-500">
                        {usage === 0
                          ? "Not used in any active template"
                          : `Used in ${usage} active template${usage === 1 ? "" : "s"}`}
                      </div>
                    </div>
                  </TableCell>
                  <TableCell className="px-4 py-3">
                    <Badge variant={label.active ? "default" : "secondary"}>
                      {label.active ? "Yes" : "No"}
                    </Badge>
                  </TableCell>
                  <TableCell className="px-4 py-3 text-[12px] text-slate-500">
                    {format(new Date(label.updatedAt), "dd MMM yyyy")}
                  </TableCell>
                  <TableCell className="px-4 py-3 text-right">
                    <Button variant="ghost" size="icon" onClick={() => onEdit(label)} aria-label={`Edit ${label.name}`}>
                      <Pencil className="h-4 w-4" />
                    </Button>
                    <Button
                      variant="ghost"
                      size="icon"
                      onClick={() => setPendingDelete(label)}
                      aria-label={`Delete ${label.name}`}
                    >
                      <Trash2 className="h-4 w-4 text-red-500" />
                    </Button>
                  </TableCell>
                </TableRow>
              )
            })
          )}
        </TableBody>
      </Table>

      <AlertDialog
        open={pendingDelete !== null}
        onOpenChange={(open) => {
          if (!open && !isDeleting) setPendingDelete(null)
        }}
      >
        <AlertDialogContent>
          {(() => {
            const usage = pendingDelete ? usageById[pendingDelete.id] ?? 0 : 0
            const blocked = usage > 0
            return (
              <>
                <AlertDialogHeader>
                  <AlertDialogTitle>
                    {blocked ? "Cannot delete this label" : "Delete label?"}
                  </AlertDialogTitle>
                  <AlertDialogDescription>
                    {blocked ? (
                      <>
                        &ldquo;{pendingDelete?.name}&rdquo; is used in {usage} active template
                        {usage === 1 ? "" : "s"}. Rename it there or deactivate the template before deleting.
                      </>
                    ) : (
                      <>
                        Removes &ldquo;{pendingDelete?.name}&rdquo; from the label library. Project milestones
                        that already use this text keep it — only the shared library entry is removed.
                      </>
                    )}
                  </AlertDialogDescription>
                </AlertDialogHeader>
                <AlertDialogFooter>
                  <AlertDialogCancel disabled={isDeleting}>{blocked ? "Close" : "Cancel"}</AlertDialogCancel>
                  {!blocked ? (
                    <AlertDialogAction
                      disabled={isDeleting}
                      onClick={async (e) => {
                        if (!pendingDelete) return
                        e.preventDefault()
                        setIsDeleting(true)
                        try {
                          await onDelete(pendingDelete.id)
                          setPendingDelete(null)
                        } catch {
                          // toast shown upstream; leave dialog open.
                        } finally {
                          setIsDeleting(false)
                        }
                      }}
                    >
                      {isDeleting ? "Deleting…" : "Delete"}
                    </AlertDialogAction>
                  ) : null}
                </AlertDialogFooter>
              </>
            )
          })()}
        </AlertDialogContent>
      </AlertDialog>
    </div>
  )
}
