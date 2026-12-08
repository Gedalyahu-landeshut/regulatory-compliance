// src/domains/formulation/features/projects/components/project-card.tsx
"use client"

import * as React from "react"
import Link from "next/link"
import { format } from "date-fns"
import { AlertTriangle, CheckCircle2, MoreVertical, Target, Trash2, User } from "lucide-react"
import { Card } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from "@/shared/ui/dropdown-menu"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import { cn } from "@/shared/lib/utils"
import { computeProjectProgressFromSummary } from "../lib/project-progress"
import { projectStatusMeta } from "../lib/project-status"
import { ProjectStatusBadge } from "./project-status-badge"
import type { ProjectStatus, ProjectSummary } from "../types"

interface ProjectCardProps {
  project: ProjectSummary
  statuses: ProjectStatus[]
  onDelete?: (id: string) => Promise<void>
}

export function ProjectCard({ project, statuses, onDelete }: ProjectCardProps) {
  const {
    code,
    name,
    brandName,
    projectStatusName,
    variantsCount,
    firstTeamMemberName,
    additionalTeamMemberCount,
    targetLaunchDate,
    isLate,
  } = project

  const [deleteOpen, setDeleteOpen] = React.useState(false)

  const statusMeta = projectStatusMeta(projectStatusName, statuses)
  const progress = computeProjectProgressFromSummary(project)

  const launchLabel = targetLaunchDate ? format(new Date(targetLaunchDate), "MMM yyyy") : "—"

  const barColor = progress.hasMilestones ? statusMeta.color : "#cbd5e1" // slate-300
  const labelColor = progress.hasMilestones ? "text-slate-500" : "text-slate-400"
  const pctColor = progress.hasMilestones ? statusMeta.color : undefined

  return (
    <div className="relative">
      <Link
        href={`/formulation/projects/${project.id}`}
        aria-label={`Open project ${project.name}`}
        className="block"
      >
      <Card className="cursor-pointer border-slate-200 p-4 transition-colors hover:border-slate-400">
        <div className="flex items-start justify-between gap-2">
          <div className="min-w-0">
            <div className="font-mono text-[11px] text-slate-400">{code}</div>
            <div className="text-[13.5px] font-semibold text-slate-900 truncate">
              {name}
            </div>
            <div className="text-xs text-slate-500 truncate">{brandName || "—"}</div>
          </div>
          <div className="flex shrink-0 items-center gap-1">
            <ProjectStatusBadge statusName={projectStatusName} statuses={statuses} />
            {onDelete ? (
              <DropdownMenu>
                <DropdownMenuTrigger asChild>
                  <Button
                    variant="ghost"
                    size="icon"
                    className="h-6 w-6"
                    aria-label={`More actions for ${name}`}
                    onClick={(e) => {
                      e.preventDefault()
                      e.stopPropagation()
                    }}
                  >
                    <MoreVertical className="h-3.5 w-3.5" />
                  </Button>
                </DropdownMenuTrigger>
                <DropdownMenuContent
                  align="end"
                  onClick={(e) => {
                    e.preventDefault()
                    e.stopPropagation()
                  }}
                >
                  <DropdownMenuItem
                    className="text-red-600 focus:text-red-700"
                    onSelect={() => setDeleteOpen(true)}
                  >
                    <Trash2 className="mr-2 h-3.5 w-3.5" />
                    Delete
                  </DropdownMenuItem>
                </DropdownMenuContent>
              </DropdownMenu>
            ) : null}
          </div>
        </div>

        <div className="mt-2 flex flex-wrap gap-1.5">
          <span className="inline-flex rounded-full bg-violet-100 px-2 py-0.5 text-[11px] font-medium text-violet-800">
            {variantsCount} {variantsCount === 1 ? "variant" : "variants"}
          </span>
        </div>

        <div className="mt-2.5 flex items-baseline justify-between text-[11px]">
          <span className={cn("truncate", labelColor)}>{progress.label}</span>
          <span
            className={cn("font-semibold", !pctColor && "text-slate-400")}
            style={pctColor ? { color: pctColor } : undefined}
          >
            {progress.percentage}%
          </span>
        </div>
        <div className="mt-1 h-1 overflow-hidden rounded-full bg-slate-200">
          <div
            className="h-full rounded-full"
            style={{ width: `${progress.percentage}%`, backgroundColor: barColor }}
          />
        </div>

        <div className="mt-2.5 flex items-center justify-between border-t border-slate-100 pt-2 text-[11.5px] text-slate-500">
          <span className="flex items-center gap-1.5">
            <User className="h-3.5 w-3.5" aria-hidden />
            {firstTeamMemberName ?? "—"}
            {additionalTeamMemberCount > 0 ? <span>· +{additionalTeamMemberCount}</span> : null}
          </span>
          <span className="flex items-center gap-1">
            {isLate ? (
              <span className="flex items-center gap-1 font-semibold text-red-500">
                <AlertTriangle className="h-3.5 w-3.5" aria-hidden />
                Late
              </span>
            ) : projectStatusName === "Completed" ? (
              <span className="flex items-center gap-1 text-green-600">
                <CheckCircle2 className="h-3.5 w-3.5" aria-hidden />
                {launchLabel}
              </span>
            ) : (
              <span className="flex items-center gap-1">
                <Target className="h-3.5 w-3.5" aria-hidden />
                {launchLabel}
              </span>
            )}
          </span>
        </div>
      </Card>
      </Link>

      {onDelete ? (
        <DeleteConfirmationDialog
          open={deleteOpen}
          onOpenChange={setDeleteOpen}
          entry={project}
          onConfirm={() => onDelete(project.id)}
          getEntityName={(p) => `${p.name} (${p.code})`}
          getEntityType={() => "project"}
          warningMessage="This permanently deletes the project, its milestones, team assignments, and status history. This action cannot be undone."
        />
      ) : null}
    </div>
  )
}
