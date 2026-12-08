// src/domains/formulation/features/formulas/components/create-formula-dialog.tsx
"use client"

import * as React from "react"
import { useRouter } from "next/navigation"
import type { ProjectSummary, TeamMember } from "@/domains/formulation/features/projects/types"
import type { Variant } from "@/domains/formulation/features/variants/types"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/shared/ui/dialog"
import { CreateFormulaForm } from "./create-formula-form"
import { formulaHref } from "../lib/formula-routes"
import type {
  CreateFormulaInput,
  CreateFormulaResult,
  FormulaCreationSource,
  FormulaStatusRef,
  IndustrialSite,
} from "../types"

interface CreateFormulaDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  variants: Variant[]
  projects: ProjectSummary[]
  sites: IndustrialSite[]
  teamMembers: TeamMember[]
  /** The loaded status reference rows — passed to the duplicate-source picker. */
  statuses: readonly FormulaStatusRef[]
  defaultFormulatorId: string
  /** Which Source option starts selected; defaults to `duplicate-last` (§3.3). */
  defaultSource?: FormulaCreationSource
  /** Set when opened from a formula detail page — pre-fills and locks the Variant. */
  lockedVariantId?: string | null
  onVariantCreated: (variant: Variant) => void
  onCreate: (input: CreateFormulaInput) => Promise<CreateFormulaResult>
}

export function CreateFormulaDialog({
  open, onOpenChange, variants, projects, sites, teamMembers, statuses,
  defaultFormulatorId, defaultSource, lockedVariantId = null, onVariantCreated, onCreate,
}: CreateFormulaDialogProps) {
  const router = useRouter()
  // Force-remount the form on each open so it starts from clean defaults and
  // re-requests its code suggestion.
  const formKey = open ? "open" : "closed"

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-h-[92vh] overflow-y-auto sm:max-w-[560px]">
        <DialogHeader>
          <DialogTitle>New Formula</DialogTitle>
          <DialogDescription>
            Choose how to initialise the composition, then confirm the formula attributes.
          </DialogDescription>
        </DialogHeader>
        <CreateFormulaForm
          key={formKey}
          variants={variants}
          projects={projects}
          sites={sites}
          teamMembers={teamMembers}
          statuses={statuses}
          defaultFormulatorId={defaultFormulatorId}
          defaultSource={defaultSource}
          lockedVariantId={lockedVariantId}
          onVariantCreated={onVariantCreated}
          onCancel={() => onOpenChange(false)}
          onSubmit={async (input) => {
            const result = await onCreate(input)
            // A duplicate code leaves the dialog open and is handed back for the
            // form to render on the `code` field, so nothing typed is lost.
            if (result.outcome === "duplicate-code") return result.message
            onOpenChange(false)
            // §3.3: "the user is taken directly to the Formula detail page".
            router.push(formulaHref(result.formula.id))
            return null
          }}
        />
      </DialogContent>
    </Dialog>
  )
}
