// src/domains/formulation/features/variants/components/create-variant-dialog.tsx
"use client"

import * as React from "react"
import { useRouter } from "next/navigation"
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogDescription } from "@/shared/ui/dialog"
import { CreateVariantForm } from "./create-variant-form"
import type { ProjectSummary } from "@/domains/formulation/features/projects/types"
import type { CreateVariantInput, Variant } from "../types"

interface Props {
  open: boolean
  onOpenChange: (open: boolean) => void
  projects: ProjectSummary[]
  existing: readonly Variant[]
  lockedProjectId?: string | null
  /** Hook caller passes its `create` so list state stays in sync. */
  onCreate: (input: CreateVariantInput) => Promise<Variant>
  /** If true, push to the new variant's detail page on success. Default false. */
  navigateOnSuccess?: boolean
}

export function CreateVariantDialog({
  open, onOpenChange, projects, existing, lockedProjectId = null, onCreate, navigateOnSuccess = false,
}: Props) {
  const router = useRouter()
  // Force-remount the form on each open so the schema closure sees fresh `existing`.
  const formKey = open ? "open" : "closed"
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[520px]">
        <DialogHeader>
          <DialogTitle>New Variant</DialogTitle>
          <DialogDescription>
            3 required fields · other attributes can be completed on the Variant detail page
          </DialogDescription>
        </DialogHeader>
        <CreateVariantForm
          key={formKey}
          projects={projects}
          existing={existing}
          lockedProjectId={lockedProjectId}
          onCancel={() => onOpenChange(false)}
          onSubmit={async (input) => {
            const created = await onCreate(input)
            onOpenChange(false)
            if (navigateOnSuccess) {
              router.push(`/formulation/projects/${created.projectId}/variants/${created.id}`)
            }
          }}
        />
      </DialogContent>
    </Dialog>
  )
}
