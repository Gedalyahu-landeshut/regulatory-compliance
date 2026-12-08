"use client"

import * as React from "react"
import { format } from "date-fns"
import { Pencil, Trash2 } from "lucide-react"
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
import { Switch } from "@/shared/ui/switch"
import type { MilestoneTemplate } from "../../types"

interface TemplatesTableProps {
  templates: MilestoneTemplate[]
  /** Map of templateId → number of projects referencing it. Missing keys are treated as 0. */
  usageById: Record<string, number>
  onEdit: (template: MilestoneTemplate) => void
  onDelete: (template: MilestoneTemplate) => Promise<void>
  onToggleActive: (template: MilestoneTemplate, active: boolean) => Promise<void>
}

export function TemplatesTable({ templates, usageById, onEdit, onDelete, onToggleActive }: TemplatesTableProps) {
  const [pendingDelete, setPendingDelete] = React.useState<MilestoneTemplate | null>(null)
  const [busyId, setBusyId] = React.useState<string | null>(null)
  const [isDeleting, setIsDeleting] = React.useState(false)

  const sorted = React.useMemo(
    () => [...templates].sort((a, b) => b.updatedAt.localeCompare(a.updatedAt)),
    [templates],
  )

  return (
    <div className="rounded-lg border border-slate-200 bg-white">
      <Table className="text-left">
        <TableHeader>
          <TableRow className="border-b border-slate-200 text-[11px] uppercase tracking-wide text-slate-500">
            <TableHead className="px-4 py-2">Name</TableHead>
            <TableHead className="px-4 py-2">Milestones</TableHead>
            <TableHead className="px-4 py-2">Active</TableHead>
            <TableHead className="px-4 py-2">Last modified</TableHead>
            <TableHead className="w-24 px-4 py-2 text-right">Actions</TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {sorted.length === 0 ? (
            <TableRow>
              <TableCell colSpan={5} className="px-4 py-10 text-center text-sm text-slate-400">
                No templates yet. Click <span className="font-medium">+ New template</span> to create one.
              </TableCell>
            </TableRow>
          ) : (
            sorted.map((tpl) => {
              const usage = usageById[tpl.id] ?? 0
              return (
              <TableRow
                key={tpl.id}
                className={cn(
                  "border-b border-slate-100 last:border-0",
                  !tpl.active && "bg-slate-50/60 text-slate-500",
                )}
              >
                <TableCell className={cn("px-4 py-3 font-medium", tpl.active ? "text-slate-900" : "text-slate-500")}>
                  <div className="flex items-center gap-2">
                    <span>{tpl.name}</span>
                    {!tpl.active ? (
                      <span className="inline-flex rounded-full bg-slate-200 px-1.5 py-0.5 text-[10px] font-semibold uppercase tracking-wide text-slate-600">
                        Inactive
                      </span>
                    ) : null}
                  </div>
                  <div className="mt-0.5 text-[11px] font-normal text-slate-500">
                    {usage === 0 ? "Not used yet" : `Used by ${usage} project${usage === 1 ? "" : "s"}`}
                  </div>
                </TableCell>
                <TableCell className="px-4 py-3 text-slate-600">
                  {tpl.milestoneLabels.length}{" "}
                  <span className="text-slate-400">
                    · {tpl.milestoneLabels.slice(0, 3).join(" · ")}
                    {tpl.milestoneLabels.length > 3 ? " …" : ""}
                  </span>
                </TableCell>
                <TableCell className="px-4 py-3">
                  <Switch
                    checked={tpl.active}
                    disabled={busyId === tpl.id}
                    onCheckedChange={async (next) => {
                      setBusyId(tpl.id)
                      try {
                        await onToggleActive(tpl, next)
                      } finally {
                        setBusyId(null)
                      }
                    }}
                  />
                </TableCell>
                <TableCell className="px-4 py-3 text-[12px] text-slate-500">
                  {format(new Date(tpl.updatedAt), "dd MMM yyyy")}
                </TableCell>
                <TableCell className="px-4 py-3 text-right">
                  <Button variant="ghost" size="icon" onClick={() => onEdit(tpl)} aria-label={`Edit ${tpl.name}`}>
                    <Pencil className="h-4 w-4" />
                  </Button>
                  <Button
                    variant="ghost"
                    size="icon"
                    onClick={() => setPendingDelete(tpl)}
                    aria-label={`Delete ${tpl.name}`}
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
            const pendingUsage = pendingDelete ? usageById[pendingDelete.id] ?? 0 : 0
            const blocked = pendingUsage > 0
            return (
              <>
                <AlertDialogHeader>
                  <AlertDialogTitle>
                    {blocked ? "Cannot delete this template" : "Delete template?"}
                  </AlertDialogTitle>
                  <AlertDialogDescription>
                    {blocked ? (
                      <>
                        &ldquo;{pendingDelete?.name}&rdquo; is currently used by {pendingUsage} project{pendingUsage === 1 ? "" : "s"}.
                        Deactivate it instead to hide it from new project creation while preserving history.
                      </>
                    ) : (
                      <>
                        Removes &ldquo;{pendingDelete?.name}&rdquo;. To preserve history for future audits, deactivate
                        the template instead.
                      </>
                    )}
                  </AlertDialogDescription>
                </AlertDialogHeader>
                <AlertDialogFooter>
                  <AlertDialogCancel disabled={isDeleting}>
                    {blocked ? "Close" : "Cancel"}
                  </AlertDialogCancel>
                  {!blocked ? (
                    <AlertDialogAction
                      disabled={isDeleting}
                      onClick={async (e) => {
                        if (!pendingDelete) return
                        e.preventDefault() // keep dialog open until delete resolves
                        setIsDeleting(true)
                        try {
                          await onDelete(pendingDelete)
                          setPendingDelete(null)
                        } catch {
                          // toast already shown upstream; leave dialog open so user can read it and Cancel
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
