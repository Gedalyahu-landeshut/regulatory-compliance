// src/domains/formulation/features/projects/my-work/components/my-projects-section.tsx
"use client"

import * as React from "react"
import { MyProjectRow } from "./my-project-row"
import type { ProjectStatus, ProjectSummary } from "../../types"

interface MyProjectsSectionProps {
  projects: ProjectSummary[]
  statuses: ProjectStatus[]
  loading?: boolean
  // Optional filter/search bar rendered directly under the "My projects" title so it
  // visibly belongs to this section (it only scopes this list) — MP-642.
  filterBar?: React.ReactNode
}

export function MyProjectsSection({ projects, statuses, loading, filterBar }: MyProjectsSectionProps) {
  return (
    <section className="space-y-3">
      <h2 className="flex items-center gap-3 text-[11px] font-bold uppercase tracking-[0.6px] text-slate-400">
        <span>My projects</span>
        <span className="h-px flex-1 bg-slate-200" aria-hidden />
      </h2>

      {filterBar}

      {loading ? (
        <div className="text-sm text-slate-500">Loading…</div>
      ) : projects.length === 0 ? (
        <div className="text-sm text-slate-500">
          You&apos;re not on any projects yet.
        </div>
      ) : (
        <div className="flex flex-col gap-1">
          {projects.map((p) => (
            <MyProjectRow key={p.id} project={p} statuses={statuses} />
          ))}
        </div>
      )}
    </section>
  )
}
