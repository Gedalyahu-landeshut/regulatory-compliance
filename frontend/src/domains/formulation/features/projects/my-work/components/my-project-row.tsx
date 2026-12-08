// src/domains/formulation/features/projects/my-work/components/my-project-row.tsx
"use client"

import * as React from "react"
import Link from "next/link"
import { cn } from "@/shared/lib/utils"
import { computeProjectProgressFromSummary } from "../../lib/project-progress"
import { projectStatusMeta } from "../../lib/project-status"
import { ProjectStatusBadge } from "../../components/project-status-badge"
import type { ProjectStatus, ProjectSummary } from "../../types"

interface MyProjectRowProps {
  project: ProjectSummary
  statuses: ProjectStatus[]
}

export function MyProjectRow({ project, statuses }: MyProjectRowProps) {
  const progress = computeProjectProgressFromSummary(project)
  const percentage = Math.max(0, Math.min(100, progress.percentage))
  // Single-source the progress colors from the central status palette so the
  // my-work row matches ProjectCard exactly for the same project. (No isLate
  // override on the bar — the card doesn't have one, and the two views must agree.)
  const statusMeta = projectStatusMeta(project.projectStatusName, statuses)
  const barColor = progress.hasMilestones ? statusMeta.color : "#cbd5e1" // slate-300
  const labelColor = progress.hasMilestones ? "text-slate-500" : "text-slate-400"
  const pctColor = progress.hasMilestones ? statusMeta.color : undefined
  return (
    <Link
      href={`/formulation/projects/${project.id}`}
      aria-label={`Open project ${project.name}`}
      className="block rounded-lg border border-slate-200 bg-white p-3 transition-colors hover:border-slate-400"
    >
      <div className="flex items-center gap-3.5">
        <div className="min-w-[100px] font-mono text-[11.5px] text-slate-500">
          {project.code}
        </div>
        <div className="flex-1 truncate text-[13px] font-semibold text-slate-900">
          {project.name}
        </div>
        <div className="min-w-[120px] truncate text-[12px] text-slate-500">
          {project.brandName || "—"}
        </div>
        <ProjectStatusBadge statusName={project.projectStatusName} statuses={statuses} className="text-[11px]" />
        <div
          className="flex min-w-[180px] items-center gap-2"
          role="progressbar"
          aria-valuemin={0}
          aria-valuemax={100}
          aria-valuenow={percentage}
          aria-label={`${project.name} progress`}
        >
          <span className={cn("min-w-[80px] truncate text-[11px]", labelColor)}>
            {progress.label}
          </span>
          <div className="h-1 flex-1 overflow-hidden rounded-full bg-slate-200">
            <div
              className="h-full rounded-full"
              style={{ width: `${percentage}%`, backgroundColor: barColor }}
            />
          </div>
          <span
            className={cn(
              "min-w-[28px] text-right text-[11px] tabular-nums",
              !pctColor && "text-slate-400",
            )}
            style={pctColor ? { color: pctColor } : undefined}
          >
            {percentage}%
          </span>
        </div>
        <span className="flex-shrink-0 text-[11.5px] text-slate-400">
          {project.variantsCount}{" "}
          {project.variantsCount === 1 ? "variant" : "variants"}
        </span>
      </div>
    </Link>
  )
}
