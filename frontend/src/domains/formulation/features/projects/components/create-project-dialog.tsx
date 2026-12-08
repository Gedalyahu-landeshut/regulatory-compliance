// src/domains/formulation/features/projects/components/create-project-dialog.tsx
"use client"

import * as React from "react"
import { useRouter } from "next/navigation"
import { toast } from "sonner"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { useProjectsList } from "../hooks/use-projects-list"
import type { CreateProjectInput, Project } from "../types"
import { CreateProjectForm } from "./create-project-form"

interface CreateProjectDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  // Dependency-inject the hook so the parent can share a single instance with
  // the grid. This keeps the optimistic prepend working.
  projectsList: ReturnType<typeof useProjectsList>
  /** When set, the dialog is in edit mode and submits via updateProjectDetails. */
  project?: Project
  /** Fired after a successful create/update with the resulting project. */
  onSaved?: (project: Project) => void
  /** When true, navigate to the new project's detail page after a successful create (MP-607). */
  navigateOnSuccess?: boolean
  /** Number of child entities (variants) on `project`; drives the code-change warning in edit mode. */
  childrenCount?: number
}

function projectToInput(p: Project): Partial<CreateProjectInput> {
  return {
    name: p.name,
    code: p.code,
    rinseStatusId: p.rinseStatusId,
    brandId: p.brandId,
    productTypeId: p.formulationProductTypeId,
    labId: p.labId,
    subcontractorId: p.subcontractorId,
    teamMemberIds: p.team.map((m) => m.teamMemberId),
    targetLaunchDate: p.targetLaunchDate,
  }
}

export function CreateProjectDialog({
  open,
  onOpenChange,
  projectsList,
  project,
  onSaved,
  navigateOnSuccess = false,
  childrenCount = 0,
}: CreateProjectDialogProps) {
  const router = useRouter()
  const {
    brands,
    labs,
    subcontractors,
    productTypes,
    teamMembers,
    rinseStatuses,
    milestoneTemplates,
    createProject,
    updateProjectDetails,
  } = projectsList

  const [isSubmitting, setIsSubmitting] = React.useState(false)
  const isEdit = Boolean(project)

  const handleSubmit = React.useCallback(
    async (input: CreateProjectInput) => {
      setIsSubmitting(true)
      try {
        let saved: Project
        if (project) {
          saved = await updateProjectDetails(project.id, input)
          toast.success(`Project ${saved.code} updated`)
          onSaved?.(saved)
          onOpenChange(false)
        } else {
          saved = await createProject(input)
          toast.success(`Project ${saved.code} created`)
          onSaved?.(saved)
          onOpenChange(false)
          if (navigateOnSuccess) {
            router.push(`/formulation/projects/${saved.id}`)
          }
        }
      } catch (err) {
        const message =
          err instanceof Error
            ? err.message
            : isEdit
              ? "Could not update project"
              : "Could not create project"
        toast.error(message)
      } finally {
        setIsSubmitting(false)
      }
    },
    [createProject, updateProjectDetails, project, isEdit, onSaved, onOpenChange, navigateOnSuccess, router],
  )

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-2xl">
        <DialogHeader>
          <DialogTitle>{isEdit ? "Edit project" : "New project"}</DialogTitle>
          <DialogDescription>
            {isEdit
              ? "Update project details. Milestones and tab data are edited from the detail page."
              : "3 required fields · everything else can be completed after creation"}
          </DialogDescription>
        </DialogHeader>

        {/* Remount the form every time the dialog opens so defaults + auto-suggest
            recompute from the latest project list. */}
        {open ? (
          <CreateProjectForm
            brands={brands}
            productTypes={productTypes}
            labs={labs}
            subcontractors={subcontractors}
            teamMembers={teamMembers}
            rinseStatuses={rinseStatuses}
            milestoneTemplates={milestoneTemplates}
            childrenCount={childrenCount}
            onSubmit={handleSubmit}
            onCancel={() => onOpenChange(false)}
            isSubmitting={isSubmitting}
            mode={isEdit ? "edit" : "create"}
            defaultValues={project ? projectToInput(project) : undefined}
          />
        ) : null}
      </DialogContent>
    </Dialog>
  )
}
