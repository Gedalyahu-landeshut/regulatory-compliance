// src/domains/formulation/features/projects/components/project-status-badge.tsx
import * as React from "react"
import { cn } from "@/shared/lib/utils"
import { projectStatusMeta } from "../lib/project-status"
import type { ProjectStatus } from "../types"

interface ProjectStatusBadgeProps {
  statusName: string
  statuses: ProjectStatus[]
  className?: string
}

export function ProjectStatusBadge({ statusName, statuses, className }: ProjectStatusBadgeProps) {
  const meta = projectStatusMeta(statusName, statuses)
  return (
    <span
      className={cn(
        "inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-semibold whitespace-nowrap",
        className,
      )}
      style={{ backgroundColor: meta.color, color: meta.textColor }}
    >
      {meta.label}
    </span>
  )
}
