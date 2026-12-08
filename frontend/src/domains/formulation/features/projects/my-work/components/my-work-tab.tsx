// src/domains/formulation/features/projects/my-work/components/my-work-tab.tsx
"use client"

import * as React from "react"
import { EmptyState } from "@/shared/components/states"
import { searchMyProjects } from "../../api/projects"
import { EMPTY_PROJECT_FILTERS, type ProjectFilters, type ProjectSummary } from "../../types"
import type { useProjectsList } from "../../hooks/use-projects-list"
import { AllProjectsFilters } from "../../components/all-projects-filters"
import { useMyWork } from "../hooks/use-my-work"
import { PendingActionsSection } from "./pending-actions-section"
import { MyProjectsSection } from "./my-projects-section"
import { RecentActivitySection } from "./recent-activity-section"

const PAGE_SIZE = 20

interface MyWorkTabProps {
  // Shared instance owned by the page. My Work uses it only as the source of reference-data
  // option lists (brands, labs, product types, subcontractors, statuses) for the filter bar
  // — NOT for its projects/filters, which stay independent from the All Projects tab.
  projectsList: ReturnType<typeof useProjectsList>
}

export function MyWorkTab({ projectsList }: MyWorkTabProps) {
  const { actions, activity, loading: myWorkLoading, error: myWorkError } = useMyWork()

  // Own filter state so All Projects and My Work don't bleed filters across tab switches.
  const [filters, setFilters] = React.useState<ProjectFilters>(EMPTY_PROJECT_FILTERS)
  const [debouncedSearch, setDebouncedSearch] = React.useState(filters.search)
  React.useEffect(() => {
    const handle = setTimeout(() => setDebouncedSearch(filters.search), 300)
    return () => clearTimeout(handle)
  }, [filters.search])

  const [projects, setProjects] = React.useState<ProjectSummary[]>([])
  const [total, setTotal] = React.useState(0)
  const [projectsLoading, setProjectsLoading] = React.useState(true)
  const [projectsError, setProjectsError] = React.useState<Error | null>(null)

  React.useEffect(() => {
    let cancelled = false
    setProjectsLoading(true)
    searchMyProjects({ ...filters, search: debouncedSearch }, 0, PAGE_SIZE)
      .then((result) => {
        if (cancelled) return
        setProjects(result.items)
        setTotal(result.totalElements)
        setProjectsError(null)
      })
      .catch((err: unknown) => {
        if (cancelled) return
        setProjectsError(err instanceof Error ? err : new Error("Failed to load your projects"))
      })
      .finally(() => {
        if (!cancelled) setProjectsLoading(false)
      })
    return () => {
      cancelled = true
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [
    debouncedSearch,
    filters.statusIds,
    filters.brandId,
    filters.subcontractorId,
    filters.labId,
    filters.productTypeId,
    filters.launchDateFrom,
    filters.launchDateTo,
  ])

  if (myWorkError || projectsError) {
    return (
      <EmptyState
        title="Couldn't load your work"
        description={(myWorkError ?? projectsError)?.message}
        showAction={false}
      />
    )
  }

  if (myWorkLoading) {
    return <div className="text-sm text-slate-500">Loading your work…</div>
  }

  return (
    <div className="space-y-6">
      <PendingActionsSection actions={actions} />

      {/* The filter bar lives inside the section, below the "My projects" title, so it
          reads as belonging to the list it scopes rather than to Pending Actions above
          it — same search + filters as All Projects, minus "All team members" since My
          Work is already scoped to the current user (MP-642). */}
      <MyProjectsSection
        projects={projects}
        statuses={projectsList.statuses}
        loading={projectsLoading}
        filterBar={
          <AllProjectsFilters
            filters={filters}
            onFiltersChange={setFilters}
            brands={projectsList.brands}
            labs={projectsList.labs}
            productTypes={projectsList.productTypes}
            subcontractors={projectsList.subcontractors}
            teamMembers={projectsList.teamMembers}
            statuses={projectsList.statuses}
            resultLabel={`${total} project${total === 1 ? "" : "s"}`}
            hideTeamMemberFilter
          />
        }
      />

      <RecentActivitySection activity={activity} />
    </div>
  )
}
