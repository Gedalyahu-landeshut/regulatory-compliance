// src/domains/formulation/features/projects/description/hooks/use-project-description.ts
"use client"

import * as React from "react"
import { toast } from "sonner"
import {
  getProjectById,
  patchProject,
  type PatchProjectFields,
  addMilestone as apiAddMilestone,
  updateMilestone as apiUpdateMilestone,
  deleteMilestone as apiDeleteMilestone,
  reorderMilestones as apiReorderMilestones,
  applyMilestoneTemplate as apiApplyMilestoneTemplate,
  listMilestoneTemplates,
  listTeamMembers,
  changeProjectStatus,
} from "../../api/projects"
import type {
  MilestoneTemplate,
  Project,
  ProjectMilestone,
  ProjectStatus,
} from "../../types"

/** An error the `apiClient` interceptor rejected with — it has already shown a toast. */
function isApiClientError(e: unknown): boolean {
  return typeof e === "object" && e !== null && typeof (e as { status?: unknown }).status === "number"
}

export function useProjectDescription(id: string) {
  const [project, setProject] = React.useState<Project | null>(null)
  const [templates, setTemplates] = React.useState<MilestoneTemplate[]>([])
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)
  const [notFound, setNotFound] = React.useState(false)

  React.useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError(null)
    setNotFound(false)
    Promise.all([getProjectById(id), listMilestoneTemplates({ activeOnly: true })])
      .then(([p, t]) => {
        if (cancelled) return
        setTemplates(t)
        if (!p) setNotFound(true)
        else setProject(p)
      })
      .catch((e: unknown) => {
        if (cancelled) return
        setError(e instanceof Error ? e : new Error(String(e)))
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [id])

  /** Saves a card's fields with one `PUT /v1/projects/{id}` (see {@link PatchProjectFields}). */
  const update = React.useCallback(
    async (patch: PatchProjectFields) => {
      try {
        const teamMembers = patch.teamMemberIds ? await listTeamMembers() : []
        const updated = await patchProject(id, patch, teamMembers)
        setProject(updated)
        toast.success("Saved")
        return updated
      } catch (e: unknown) {
        // The apiClient interceptor already showed the server's message (e.g. a price
        // target without a currency); only an error raised outside it needs a toast here.
        if (!isApiClientError(e)) {
          const message = e instanceof Error ? e.message : "Unknown error"
          toast.error(`Failed to save: ${message}`)
        }
        throw e
      }
    },
    [id],
  )

  const addMilestone = React.useCallback(
    async (input: { label: string; targetDate: string | null; notes: string | null }) => {
      const { milestone: created, labelNewlyCreated } = await apiAddMilestone(id, input)
      setProject((prev) => (prev ? { ...prev, milestones: [...prev.milestones, created] } : prev))
      toast.success("Milestone added")
      if (labelNewlyCreated) {
        toast.info("New label added to the library.")
      }
      return created
    },
    [id],
  )

  const updateMilestone = React.useCallback(
    async (milestoneId: string, patch: Partial<ProjectMilestone>) => {
      const updated = await apiUpdateMilestone(id, milestoneId, patch)
      setProject((prev) =>
        prev
          ? { ...prev, milestones: prev.milestones.map((m) => (m.id === milestoneId ? updated : m)) }
          : prev,
      )
      toast.success("Milestone updated")
      return updated
    },
    [id],
  )

  const deleteMilestone = React.useCallback(
    async (milestoneId: string) => {
      await apiDeleteMilestone(id, milestoneId)
      setProject((prev) =>
        prev
          ? { ...prev, milestones: prev.milestones.filter((m) => m.id !== milestoneId) }
          : prev,
      )
      toast.success("Milestone deleted")
    },
    [id],
  )

  const reorderMilestones = React.useCallback(
    async (orderedIds: string[]) => {
      const reordered = await apiReorderMilestones(id, orderedIds)
      setProject((prev) => (prev ? { ...prev, milestones: reordered } : prev))
      return reordered
    },
    [id],
  )

  const applyTemplate = React.useCallback(
    async (templateId: string) => {
      try {
        const updated = await apiApplyMilestoneTemplate(id, templateId)
        setProject(updated)
        toast.success("Milestone template applied")
        return updated
      } catch (e: unknown) {
        const message = e instanceof Error ? e.message : "Unknown error"
        toast.error(`Failed to apply template: ${message}`)
        throw e
      }
    },
    [id],
  )

  const changeStatus = React.useCallback(
    async (next: ProjectStatus, reason: string | null) => {
      try {
        const updated = await changeProjectStatus(id, next.id, reason)
        setProject(updated)
        toast.success("Status updated")
        return updated
      } catch (e: unknown) {
        const message = e instanceof Error ? e.message : "Unknown error"
        toast.error(`Failed to change status: ${message}`)
        throw e
      }
    },
    [id],
  )

  /** Replace the in-memory project entirely — used when an external mutator (the
   *  Create/Edit dialog from the projects list hook) returns a fresh project. */
  const replaceProject = React.useCallback((next: Project) => {
    setProject(next)
  }, [])

  return {
    project,
    templates,
    loading,
    error,
    notFound,
    update,
    replaceProject,
    addMilestone,
    updateMilestone,
    deleteMilestone,
    reorderMilestones,
    applyTemplate,
    changeStatus,
  }
}

export type UseProjectDescriptionReturn = ReturnType<typeof useProjectDescription>
