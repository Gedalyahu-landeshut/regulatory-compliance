// src/domains/formulation/features/projects/description/pages/project-description-page.tsx
"use client"

import * as React from "react"
import Link from "next/link"
import { useParams } from "next/navigation"
import { ChevronLeft } from "lucide-react"
import { EmptyState } from "@/shared/components/states"
import { useProjectDescription } from "../hooks/use-project-description"
import { useProjectsList } from "../../hooks/use-projects-list"
import { ProjectDescriptionHeader } from "../components/project-description-header"
import { ProjectDescriptionTabs } from "../components/project-description-tabs"

export function ProjectDescriptionPage() {
  const params = useParams()
  const id = typeof params?.id === "string" ? params.id : ""
  const description = useProjectDescription(id)
  const { project, loading, error, notFound, replaceProject, changeStatus } = description
  // Owned once here (the orchestrator) and injected into the header's Create/Edit
  // dialog, so no leaf component spins up its own catalog fetch. (A2)
  // The full `description` object (mutators included) is also passed down through
  // ProjectDescriptionTabs to the tab bodies — a single hook instance/source of
  // truth for `project`, so mutations are visible everywhere immediately instead
  // of each tab re-instantiating its own independent copy of the fetched project.
  const projectsList = useProjectsList()

  return (
    <div className="mx-auto w-full max-w-[1400px] space-y-4 p-6">
      {loading ? (
        <div className="text-sm text-slate-500">Loading project…</div>
      ) : error ? (
        <EmptyState
          title="Couldn't load project"
          description={error.message}
          showAction={false}
        />
      ) : notFound || !project ? (
        <div className="space-y-3">
          <Link
            href="/formulation/projects"
            className="inline-flex items-center gap-1 text-xs text-slate-500 transition-colors hover:text-slate-900"
          >
            <ChevronLeft className="h-3.5 w-3.5" aria-hidden />
            Projects
          </Link>
          <EmptyState
            title="Project not found"
            description="The project you're looking for doesn't exist or has been deleted."
            showAction={false}
          />
        </div>
      ) : (
        <>
          <ProjectDescriptionHeader
            project={project}
            projectsList={projectsList}
            onProjectUpdated={replaceProject}
            changeStatus={changeStatus}
          />
          <ProjectDescriptionTabs project={project} description={description} />
        </>
      )}
    </div>
  )
}
