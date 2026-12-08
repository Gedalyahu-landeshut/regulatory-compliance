// src/domains/formulation/features/projects/components/all-projects-tab.tsx
"use client"

import * as React from "react"
import { toast } from "sonner"
import { EmptyState } from "@/shared/components/states"
import { Button } from "@/shared/ui/button"
import type { useProjectsList } from "../hooks/use-projects-list"
import { AllProjectsFilters } from "./all-projects-filters"
import { ProjectCard } from "./project-card"

interface AllProjectsTabProps {
  // Shared instance owned by the page so the create dialog and grid stay in sync.
  projectsList: ReturnType<typeof useProjectsList>
}

export function AllProjectsTab({ projectsList }: AllProjectsTabProps) {
  const {
    brands,
    labs,
    productTypes,
    subcontractors,
    teamMembers,
    statuses,
    projects,
    total,
    activeCount,
    page,
    totalPages,
    setPage,
    loading,
    error,
    filters,
    setFilters,
    deleteProject,
  } = projectsList

  // Result count co-located in the filter bar, e.g. "24 projects · 18 active" (MP-606).
  const resultLabel = `${total} project${total === 1 ? "" : "s"} · ${activeCount} active`

  const handleDelete = React.useCallback(
    async (id: string) => {
      const project = projects.find((p) => p.id === id)
      // On failure (e.g. the 409 for a project whose variants still have formulas) the
      // apiClient interceptor has already shown the server's message; the rejection
      // propagates so the confirmation dialog stays open and no success is shown.
      await deleteProject(id)
      toast.success(project ? `Project ${project.code} deleted` : "Project deleted")
    },
    [deleteProject, projects],
  )

  return (
    <div className="space-y-4">
      <AllProjectsFilters
        filters={filters}
        onFiltersChange={setFilters}
        brands={brands}
        labs={labs}
        productTypes={productTypes}
        subcontractors={subcontractors}
        teamMembers={teamMembers}
        statuses={statuses}
        resultLabel={resultLabel}
      />

      {error ? (
        <EmptyState
          title="Couldn't load projects"
          description={error.message}
          showAction={false}
        />
      ) : loading ? (
        <div className="text-sm text-slate-500">Loading projects…</div>
      ) : projects.length === 0 ? (
        <EmptyState
          title="No projects match your filters"
          description="Try clearing one or more filters to see more results."
          showAction={false}
        />
      ) : (
        <>
          <div className="grid grid-cols-[repeat(auto-fill,minmax(280px,1fr))] gap-3">
            {projects.map((p) => (
              <ProjectCard key={p.id} project={p} statuses={statuses} onDelete={handleDelete} />
            ))}
          </div>
          {totalPages > 1 ? (
            <div className="flex items-center justify-center gap-2 pt-2">
              <Button
                variant="outline"
                size="sm"
                disabled={page === 0}
                onClick={() => setPage(page - 1)}
              >
                Previous
              </Button>
              <span className="text-xs text-slate-500">
                Page {page + 1} of {totalPages}
              </span>
              <Button
                variant="outline"
                size="sm"
                disabled={page >= totalPages - 1}
                onClick={() => setPage(page + 1)}
              >
                Next
              </Button>
            </div>
          ) : null}
        </>
      )}
    </div>
  )
}
