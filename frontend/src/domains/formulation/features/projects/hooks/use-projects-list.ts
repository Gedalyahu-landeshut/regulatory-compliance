// src/domains/formulation/features/projects/hooks/use-projects-list.ts
"use client"

import * as React from "react"
import {
  createProject as apiCreateProject,
  deleteProject as apiDeleteProject,
  updateProjectDetails as apiUpdateProjectDetails,
  searchProjects,
} from "../api/projects"
import { useProjectReferenceData } from "./use-project-reference-data"
import { countAdvancedFilters } from "../lib/project-filters"
import {
  EMPTY_PROJECT_FILTERS,
  type Brand,
  type CreateProjectInput,
  type Lab,
  type MilestoneTemplate,
  type ProductType,
  type Project,
  type ProjectFilters,
  type ProjectStatus,
  type ProjectSummary,
  type RinseStatus,
  type Subcontractor,
  type TeamMember,
} from "../types"

const DEFAULT_PAGE_SIZE = 20

interface UseProjectsListReturn {
  brands: Brand[]
  labs: Lab[]
  subcontractors: Subcontractor[]
  productTypes: ProductType[]
  teamMembers: TeamMember[]
  statuses: ProjectStatus[]
  rinseStatuses: RinseStatus[]
  milestoneTemplates: MilestoneTemplate[]

  projects: ProjectSummary[]
  total: number
  activeCount: number
  totalPages: number
  page: number
  pageSize: number
  setPage: (page: number) => void
  loading: boolean
  error: Error | null

  filters: ProjectFilters
  setFilters: React.Dispatch<React.SetStateAction<ProjectFilters>>
  resetFilters: () => void

  createProject: (input: CreateProjectInput) => Promise<Project>
  updateProjectDetails: (id: string, input: CreateProjectInput) => Promise<Project>
  deleteProject: (id: string) => Promise<void>
}

export function useProjectsList(): UseProjectsListReturn {
  // Reference lists (brands / labs / subcontractors / product types / team / statuses
  // / active templates) come from the lighter shared hook so leaf dropdowns don't need
  // the whole catalog. This hook adds server-side search + create/update on top.
  const refData = useProjectReferenceData()
  const {
    brands,
    labs,
    subcontractors,
    productTypes,
    teamMembers,
    statuses,
    rinseStatuses,
    milestoneTemplates,
  } = refData

  const [projects, setProjects] = React.useState<ProjectSummary[]>([])
  const [total, setTotal] = React.useState(0)
  const [totalPages, setTotalPages] = React.useState(0)
  const [activeCount, setActiveCount] = React.useState(0)
  const [page, setPage] = React.useState(0)
  const [projectsLoading, setProjectsLoading] = React.useState(true)
  const [projectsError, setProjectsError] = React.useState<Error | null>(null)

  const [filters, setFiltersState] = React.useState<ProjectFilters>(
    EMPTY_PROJECT_FILTERS,
  )

  // Debounce free-text search so keystrokes don't each fire a request.
  const [debouncedSearch, setDebouncedSearch] = React.useState(filters.search)
  React.useEffect(() => {
    const handle = setTimeout(() => setDebouncedSearch(filters.search), 300)
    return () => clearTimeout(handle)
  }, [filters.search])

  const setFilters: React.Dispatch<React.SetStateAction<ProjectFilters>> = React.useCallback(
    (update) => {
      setPage(0)
      setFiltersState(update)
    },
    [],
  )

  const effectiveFilters = React.useMemo(
    () => ({ ...filters, search: debouncedSearch }),
    [filters, debouncedSearch],
  )

  const refetch = React.useCallback(async () => {
    setProjectsLoading(true)
    try {
      const result = await searchProjects(effectiveFilters, page, DEFAULT_PAGE_SIZE)
      setProjects(result.items)
      setTotal(result.totalElements)
      setTotalPages(result.totalPages)
      setActiveCount(result.activeCount)
      setProjectsError(null)
    } catch (err) {
      setProjectsError(err instanceof Error ? err : new Error("Failed to load projects"))
    } finally {
      setProjectsLoading(false)
    }
  }, [effectiveFilters, page])

  React.useEffect(() => {
    let cancelled = false
    ;(async () => {
      setProjectsLoading(true)
      try {
        const result = await searchProjects(effectiveFilters, page, DEFAULT_PAGE_SIZE)
        if (cancelled) return
        setProjects(result.items)
        setTotal(result.totalElements)
        setTotalPages(result.totalPages)
        setActiveCount(result.activeCount)
        setProjectsError(null)
      } catch (err) {
        if (cancelled) return
        setProjectsError(err instanceof Error ? err : new Error("Failed to load projects"))
      } finally {
        if (!cancelled) setProjectsLoading(false)
      }
    })()
    return () => {
      cancelled = true
    }
  }, [effectiveFilters, page])

  const loading = refData.loading || projectsLoading
  const error = refData.error ?? projectsError

  const resetFilters = React.useCallback(() => {
    setPage(0)
    setFiltersState(EMPTY_PROJECT_FILTERS)
  }, [])

  const createProject = React.useCallback(
    async (input: CreateProjectInput) => {
      const created = await apiCreateProject(input, teamMembers)
      await refetch()
      return created
    },
    [teamMembers, refetch],
  )

  const updateProjectDetails = React.useCallback(
    async (id: string, input: CreateProjectInput) => {
      const updated = await apiUpdateProjectDetails(id, input, teamMembers)
      await refetch()
      return updated
    },
    [teamMembers, refetch],
  )

  const deleteProject = React.useCallback(
    async (id: string) => {
      await apiDeleteProject(id)
      await refetch()
    },
    [refetch],
  )

  return {
    brands,
    labs,
    subcontractors,
    productTypes,
    teamMembers,
    statuses,
    rinseStatuses,
    milestoneTemplates,

    projects,
    total,
    activeCount,
    totalPages,
    page,
    pageSize: DEFAULT_PAGE_SIZE,
    setPage,
    loading,
    error,

    filters,
    setFilters,
    resetFilters,

    createProject,
    updateProjectDetails,
    deleteProject,
  }
}

export { countAdvancedFilters }
