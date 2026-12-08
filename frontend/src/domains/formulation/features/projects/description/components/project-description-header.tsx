// src/domains/formulation/features/projects/description/components/project-description-header.tsx
"use client"

import * as React from "react"
import Link from "next/link"
import { useRouter } from "next/navigation"
import { toast } from "sonner"
import { ChevronLeft, Trash2 } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { cn } from "@/shared/lib/utils"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import { CreateProjectDialog } from "../../components/create-project-dialog"
import { ProjectStatusEditor } from "../../components/project-status-editor"
import { deleteProject } from "../../api/projects"
import type { useProjectsList } from "../../hooks/use-projects-list"
import { computeProjectProgress } from "../../lib/project-progress"
import { projectStatusMeta } from "../../lib/project-status"
import type { Project, ProjectStatus } from "../../types"
import { useVariantsByProject } from "../hooks/use-variants-by-project"

interface ProjectDescriptionHeaderProps {
  project: Project
  /**
   * Shared list hook, injected by the page so the Create/Edit dialog mutations
   * update shared in-memory state (uniqueness validation + optimistic prepend).
   * Injected rather than called here so the header owns no catalog fetch of its own.
   */
  projectsList: ReturnType<typeof useProjectsList>
  /** Called with the updated project after a successful edit, so the page can refresh its state. */
  onProjectUpdated?: (project: Project) => void
  /** Status change mutator from useProjectDescription. */
  changeStatus: (next: ProjectStatus, reason: string | null) => Promise<Project>
}

export function ProjectDescriptionHeader({
  project,
  projectsList,
  onProjectUpdated,
  changeStatus,
}: ProjectDescriptionHeaderProps) {
  const router = useRouter()
  const [createOpen, setCreateOpen] = React.useState(false)
  const [editOpen, setEditOpen] = React.useState(false)
  const [deleteOpen, setDeleteOpen] = React.useState(false)

  const handleDelete = async () => {
    // On failure (e.g. the 409 for a project whose variants still have formulas) the
    // apiClient interceptor has already shown the server's message; the rejection
    // propagates so the confirmation dialog stays open, with no success toast and no
    // navigation.
    await deleteProject(project.id)
    toast.success(`Project ${project.code} deleted`)
    router.push("/formulation/projects")
  }

  const subtitleParts = [
    project.brandName,
    project.formulationProductTypeName,
    project.rinseStatusName,
    project.labName,
    project.subcontractorName ? `Subcontractor: ${project.subcontractorName}` : null,
  ].filter((s): s is string => Boolean(s))

  const { variants } = useVariantsByProject(project.id)
  const progress = computeProjectProgress(project.milestones)
  const statusMeta = projectStatusMeta(project.projectStatusName, projectsList.statuses)
  const barColor = progress.hasMilestones ? statusMeta.color : "#cbd5e1" // slate-300
  const labelColor = progress.hasMilestones ? "text-slate-600" : "text-slate-400"
  const pctColor = progress.hasMilestones ? statusMeta.color : undefined

  return (
    <div className="space-y-3">
      {/* Back link */}
      <Link
        href="/formulation/projects"
        className="inline-flex items-center gap-1 text-xs text-slate-500 transition-colors hover:text-slate-900"
      >
        <ChevronLeft className="h-3.5 w-3.5" aria-hidden />
        Projects
      </Link>

      {/* Title row + actions */}
      <div className="flex items-start justify-between gap-4">
        <div className="min-w-0 space-y-1">
          <div className="font-mono text-[12px] text-slate-400">
            {project.code}
          </div>
          <h1 className="text-xl font-bold tracking-tight text-slate-900 truncate">
            {project.name}
          </h1>
          <div className="text-[12.5px] text-slate-500">
            {subtitleParts.join(" · ")}
          </div>

          {/* Tag pills */}
          <div className="flex flex-wrap items-center gap-1.5 pt-1">
            <ProjectStatusEditor
              project={project}
              statuses={projectsList.statuses}
              onChange={async (next, reason) => {
                await changeStatus(next, reason)
              }}
            />
            <span className="inline-flex rounded-full bg-slate-100 px-2 py-0.5 text-[11px] font-medium text-slate-600">
              {variants.length}{" "}
              {variants.length === 1 ? "variant" : "variants"}
            </span>
            {project.targetMarkets.length > 0 ? (
              <span className="inline-flex rounded-full bg-slate-100 px-2 py-0.5 text-[11px] font-medium text-slate-700">
                🌍 {project.targetMarkets.map((m) => m.code).join(" · ")}
              </span>
            ) : null}
            {project.regulatoryAlerts.length > 0 ? (
              <button
                type="button"
                onClick={() => {
                  const url = new URL(window.location.href)
                  url.searchParams.set("tab", "overview")
                  window.history.replaceState({}, "", url.toString())
                  // Defer scroll until tab content is in DOM
                  setTimeout(() => {
                    document.getElementById("regulatory-alerts-banner")?.scrollIntoView({ behavior: "smooth", block: "start" })
                  }, 50)
                }}
                className="inline-flex items-center gap-1 rounded-full bg-red-100 px-2 py-0.5 text-[11px] font-medium text-red-800 hover:bg-red-200"
              >
                ⚠ {project.regulatoryAlerts.length} alert{project.regulatoryAlerts.length === 1 ? "" : "s"}
              </button>
            ) : null}
          </div>

          {/* Progress bar — derived from milestones (done / total). */}
          <div className="max-w-md pt-2">
            <div className="flex items-baseline justify-between text-[11px]">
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
          </div>
        </div>

        <div className="flex shrink-0 items-center gap-2">
          <Button
            variant="outline"
            size="sm"
            className="text-red-600 hover:bg-red-50 hover:text-red-700"
            onClick={() => setDeleteOpen(true)}
          >
            <Trash2 className="mr-1.5 h-3.5 w-3.5" />
            Delete
          </Button>
          <Button
            variant="outline"
            size="sm"
            onClick={() => setEditOpen(true)}
          >
            Edit project
          </Button>
          <Button size="sm" onClick={() => setCreateOpen(true)}>
            + Create new project
          </Button>
        </div>
      </div>

      {/* Create dialog reused from the list view */}
      <CreateProjectDialog
        open={createOpen}
        onOpenChange={setCreateOpen}
        projectsList={projectsList}
      />

      {/* Edit reuses the same dialog/form in edit mode. */}
      <CreateProjectDialog
        open={editOpen}
        onOpenChange={setEditOpen}
        projectsList={projectsList}
        project={project}
        onSaved={onProjectUpdated}
        childrenCount={variants.length}
      />

      <DeleteConfirmationDialog
        open={deleteOpen}
        onOpenChange={setDeleteOpen}
        entry={project}
        onConfirm={handleDelete}
        getEntityName={(p) => `${p.name} (${p.code})`}
        getEntityType={() => "project"}
        warningMessage="This permanently deletes the project, its milestones, team assignments, and status history. This action cannot be undone."
      />
    </div>
  )
}
