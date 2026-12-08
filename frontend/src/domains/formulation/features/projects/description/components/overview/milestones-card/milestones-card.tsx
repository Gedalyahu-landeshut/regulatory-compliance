"use client"

import * as React from "react"
import { Plus, LayoutTemplate } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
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
import { Popover, PopoverContent, PopoverTrigger } from "@/shared/ui/popover"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import type { MilestoneLabel, MilestoneStatus, MilestoneTemplate, ProjectMilestone } from "../../../../types"
import type { UseProjectDescriptionReturn } from "../../../hooks/use-project-description"
import { MilestoneRow } from "./milestone-row"
import { MilestonesCardForm } from "./milestones-card-form"

interface MilestonesCardProps {
  milestones: ProjectMilestone[]
  templates: MilestoneTemplate[]
  applyTemplate: UseProjectDescriptionReturn["applyTemplate"]
  addMilestone: UseProjectDescriptionReturn["addMilestone"]
  updateMilestone: UseProjectDescriptionReturn["updateMilestone"]
  deleteMilestone: UseProjectDescriptionReturn["deleteMilestone"]
  reorderMilestones: UseProjectDescriptionReturn["reorderMilestones"]
  /** Milestone-label library + inline create for the label autocomplete (MP-642). */
  labels: MilestoneLabel[]
  onCreateLabel: (name: string) => Promise<string>
  milestoneStatuses: MilestoneStatus[]
}

export function MilestonesCard({
  milestones,
  templates,
  applyTemplate,
  addMilestone,
  updateMilestone,
  deleteMilestone,
  reorderMilestones,
  labels,
  onCreateLabel,
  milestoneStatuses,
}: MilestonesCardProps) {
  const [adding, setAdding] = React.useState(false)
  const [editingId, setEditingId] = React.useState<string | null>(null)
  const [pendingDelete, setPendingDelete] = React.useState<ProjectMilestone | null>(null)
  const [templateMenuOpen, setTemplateMenuOpen] = React.useState(false)
  const [pendingTemplate, setPendingTemplate] = React.useState<MilestoneTemplate | null>(null)
  const [applying, setApplying] = React.useState(false)

  const sorted = React.useMemo(
    () => [...milestones].sort((a, b) => a.sortOrder - b.sortOrder),
    [milestones],
  )

  const handleMove = async (idx: number, dir: -1 | 1) => {
    const target = idx + dir
    if (target < 0 || target >= sorted.length) return
    const ids = sorted.map((m) => m.id)
    ;[ids[idx], ids[target]] = [ids[target], ids[idx]]
    await reorderMilestones(ids)
  }

  const runApply = async (template: MilestoneTemplate) => {
    setApplying(true)
    try {
      await applyTemplate(template.id)
      setPendingTemplate(null)
    } catch {
      // applyTemplate already surfaced the error via toast; keep the dialog open.
    } finally {
      setApplying(false)
    }
  }

  // Picking a template applies it directly when the project has no milestones,
  // otherwise routes through the replace-confirmation dialog.
  const handleTemplatePick = (template: MilestoneTemplate) => {
    setTemplateMenuOpen(false)
    if (milestones.length > 0) {
      setPendingTemplate(template)
    } else {
      void runApply(template)
    }
  }

  return (
    <Card className="border-slate-200 bg-white shadow-sm">
      <CardHeader className="flex flex-row items-center justify-between gap-2">
        <CardTitle className="text-base">Project milestones</CardTitle>
        <div className="flex gap-2">
          {templates.length > 0 ? (
            <Popover open={templateMenuOpen} onOpenChange={setTemplateMenuOpen}>
              <PopoverTrigger asChild>
                <Button variant="outline" size="sm">
                  <LayoutTemplate className="mr-1.5 h-3.5 w-3.5" />
                  Apply template
                </Button>
              </PopoverTrigger>
              <PopoverContent align="end" className="w-64 p-1">
                <p className="px-2 py-1.5 text-[11px] font-semibold uppercase tracking-wide text-slate-500">
                  Milestone templates
                </p>
                {templates.map((t) => (
                  <button
                    key={t.id}
                    type="button"
                    onClick={() => handleTemplatePick(t)}
                    className="flex w-full flex-col items-start gap-0.5 rounded px-2 py-1.5 text-left text-sm hover:bg-slate-100"
                  >
                    <span className="font-medium text-slate-900">{t.name}</span>
                    <span className="text-xs text-slate-500">
                      {t.milestoneLabels.length} milestone
                      {t.milestoneLabels.length === 1 ? "" : "s"}
                    </span>
                  </button>
                ))}
              </PopoverContent>
            </Popover>
          ) : null}
          <Button size="sm" onClick={() => { setAdding(true); setEditingId(null) }}>
            <Plus className="mr-1.5 h-3.5 w-3.5" /> Add milestone
          </Button>
        </div>
      </CardHeader>
      <CardContent className="px-0 pb-2">
        <Table className="text-left">
          <TableHeader>
            <TableRow className="border-b border-slate-200 text-[11px] uppercase tracking-wide text-slate-500">
              <TableHead className="px-3 py-2">Label</TableHead>
              <TableHead className="px-3 py-2">Target date</TableHead>
              <TableHead className="px-3 py-2">Status</TableHead>
              <TableHead className="px-3 py-2">Notes</TableHead>
              <TableHead className="w-20 px-2 py-2"></TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {sorted.map((m, idx) =>
              editingId === m.id ? (
                <MilestonesCardForm
                  key={m.id}
                  initial={m}
                  labels={labels}
                  onCreateLabel={onCreateLabel}
                  milestoneStatuses={milestoneStatuses}
                  onSubmit={async (values) => {
                    await updateMilestone(m.id, values)
                    setEditingId(null)
                  }}
                  onCancel={() => setEditingId(null)}
                />
              ) : (
                <MilestoneRow
                  key={m.id}
                  milestone={m}
                  isFirst={idx === 0}
                  isLast={idx === sorted.length - 1}
                  onEdit={() => { setEditingId(m.id); setAdding(false) }}
                  onDelete={() => setPendingDelete(m)}
                  onMoveUp={() => handleMove(idx, -1)}
                  onMoveDown={() => handleMove(idx, 1)}
                />
              ),
            )}
            {adding ? (
              <MilestonesCardForm
                labels={labels}
                onCreateLabel={onCreateLabel}
                milestoneStatuses={milestoneStatuses}
                onSubmit={async (values) => {
                  await addMilestone(values)
                  setAdding(false)
                }}
                onCancel={() => setAdding(false)}
              />
            ) : null}
            {sorted.length === 0 && !adding ? (
              <TableRow>
                <TableCell colSpan={5} className="px-3 py-6 text-center text-sm text-slate-400">
                  No milestones yet. Click <span className="font-medium">Add milestone</span>
                  {templates.length > 0 ? (
                    <> or <span className="font-medium">Apply template</span></>
                  ) : null}{" "}
                  to get started.
                </TableCell>
              </TableRow>
            ) : null}
          </TableBody>
        </Table>
      </CardContent>

      <AlertDialog open={pendingDelete !== null} onOpenChange={(open) => !open && setPendingDelete(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete milestone?</AlertDialogTitle>
            <AlertDialogDescription>
              This removes &ldquo;{pendingDelete?.label}&rdquo; from the project. This action can be undone manually by re-adding the milestone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={async () => {
                if (pendingDelete) {
                  await deleteMilestone(pendingDelete.id)
                  setPendingDelete(null)
                }
              }}
            >
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>

      <AlertDialog
        open={pendingTemplate !== null}
        onOpenChange={(open) => {
          if (!open && !applying) setPendingTemplate(null)
        }}
      >
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Replace milestones with this template?</AlertDialogTitle>
            <AlertDialogDescription>
              Applying &ldquo;{pendingTemplate?.name}&rdquo; replaces the current{" "}
              {milestones.length} milestone{milestones.length === 1 ? "" : "s"} with the
              template&rsquo;s {pendingTemplate?.milestoneLabels.length ?? 0} milestone
              {(pendingTemplate?.milestoneLabels.length ?? 0) === 1 ? "" : "s"}. Existing
              dates, statuses, and notes will be lost.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel disabled={applying}>Cancel</AlertDialogCancel>
            <AlertDialogAction
              disabled={applying}
              onClick={(e) => {
                e.preventDefault()
                if (pendingTemplate) void runApply(pendingTemplate)
              }}
            >
              {applying ? "Applying…" : "Replace milestones"}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </Card>
  )
}
