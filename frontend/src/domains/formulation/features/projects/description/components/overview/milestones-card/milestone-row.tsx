"use client"

import * as React from "react"
import { format, parseISO } from "date-fns"
import { AlertTriangle, ArrowDown, ArrowUp, Pencil, Trash2 } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { cn } from "@/shared/lib/utils"
import type { ProjectMilestone } from "../../../../types"

const STATUS_STYLES: Record<string, string> = {
  Pending: "bg-slate-100 text-slate-700",
  "In Progress": "bg-blue-100 text-blue-800",
  Done: "bg-green-100 text-green-800",
}

const DEFAULT_STATUS_STYLE = "bg-slate-100 text-slate-700"

interface MilestoneRowProps {
  milestone: ProjectMilestone
  isFirst: boolean
  isLast: boolean
  onEdit: () => void
  onDelete: () => void
  onMoveUp: () => void
  onMoveDown: () => void
}

export function MilestoneRow({
  milestone,
  isFirst,
  isLast,
  onEdit,
  onDelete,
  onMoveUp,
  onMoveDown,
}: MilestoneRowProps) {
  const today = new Date().toISOString().slice(0, 10)
  const isOverdue =
    milestone.targetDate !== null &&
    milestone.milestoneStatusName !== "Done" &&
    milestone.targetDate < today

  const isCurrent = milestone.milestoneStatusName === "In Progress"

  return (
    <tr className={cn("group border-b border-slate-100", isCurrent && "bg-blue-50/60")}>
      <td className="px-3 py-2 text-sm text-slate-900">{milestone.label}</td>
      <td className="px-3 py-2 text-sm">
        {milestone.targetDate ? (
          <span className={cn("inline-flex items-center gap-1", isOverdue && "text-orange-600")}>
            {isOverdue ? <AlertTriangle className="h-3.5 w-3.5" /> : null}
            {format(parseISO(milestone.targetDate), "MMM d, yyyy")}
          </span>
        ) : (
          <span className="text-slate-400">—</span>
        )}
      </td>
      <td className="px-3 py-2">
        <span
          className={cn(
            "inline-flex rounded-full px-2 py-0.5 text-[11px] font-medium",
            STATUS_STYLES[milestone.milestoneStatusName] ?? DEFAULT_STATUS_STYLE,
          )}
        >
          {milestone.milestoneStatusName}
        </span>
      </td>
      <td className="px-3 py-2 text-sm text-slate-600">
        {milestone.notes ?? <span className="text-slate-400">—</span>}
      </td>
      <td className="w-32 px-2 py-2 text-right">
        <div className="invisible flex justify-end gap-1 group-hover:visible">
          <Button variant="ghost" size="icon" className="h-7 w-7" disabled={isFirst} onClick={onMoveUp}>
            <ArrowUp className="h-3.5 w-3.5" />
          </Button>
          <Button variant="ghost" size="icon" className="h-7 w-7" disabled={isLast} onClick={onMoveDown}>
            <ArrowDown className="h-3.5 w-3.5" />
          </Button>
          <Button variant="ghost" size="icon" className="h-7 w-7" onClick={onEdit}>
            <Pencil className="h-3.5 w-3.5" />
          </Button>
          <Button variant="ghost" size="icon" className="h-7 w-7 text-red-600 hover:bg-red-50" onClick={onDelete}>
            <Trash2 className="h-3.5 w-3.5" />
          </Button>
        </div>
      </td>
    </tr>
  )
}
