// src/domains/formulation/features/formulas/components/inline-create-variant-dialog.tsx
"use client"

import * as React from "react"
import { Sparkles } from "lucide-react"
import { toast } from "sonner"
import type { ProjectSummary } from "@/domains/formulation/features/projects/types"
import { createVariant } from "@/domains/formulation/features/variants/api/variants"
import { suggestVariantCode } from "@/domains/formulation/features/variants/lib/suggest-variant-code"
import type { Variant } from "@/domains/formulation/features/variants/types"
import { Button } from "@/shared/ui/button"
import { Combobox } from "@/shared/ui/combobox"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/shared/ui/dialog"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"

interface InlineCreateVariantDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  projects: ProjectSummary[]
  existingVariants: readonly Variant[]
  onCreated: (variant: Variant) => void
}

const LABEL_CLASS = "text-[11px] font-bold uppercase tracking-wide text-slate-500"

/**
 * Lightweight secondary modal for §3.4 "inline Variant creation", opened from the
 * formula creation modal when no suitable Variant exists yet.
 *
 * DEVIATION from §3.4, which specifies "Variant name + code only": a Variant
 * cannot exist without a Project, and the formula creation modal carries no
 * project context (its Variant dropdown spans every variant in the system). The
 * Project combobox below is therefore the true minimum, not an added field.
 *
 * This calls the REAL variants backend — Variants shipped in MP-610, so mocking
 * the creation here would fabricate data the server already owns.
 */
export function InlineCreateVariantDialog({
  open, onOpenChange, projects, existingVariants, onCreated,
}: InlineCreateVariantDialogProps) {
  const [projectId, setProjectId] = React.useState("")
  const [name, setName] = React.useState("")
  const [code, setCode] = React.useState("")
  const [submitting, setSubmitting] = React.useState(false)

  // Reset the fields whenever the dialog is reopened.
  React.useEffect(() => {
    if (!open) {
      setProjectId("")
      setName("")
      setCode("")
      setSubmitting(false)
    }
  }, [open])

  const handleAuto = () => {
    const project = projects.find((p) => p.id === projectId)
    if (!project) return
    setCode(suggestVariantCode(existingVariants, project.code))
  }

  const handleProjectChange = (value: string) => {
    setProjectId(value)
    const project = projects.find((p) => p.id === value)
    if (project) setCode(suggestVariantCode(existingVariants, project.code))
  }

  const canSubmit = projectId !== "" && name.trim() !== "" && code.trim() !== "" && !submitting

  const handleSubmit = async () => {
    if (!canSubmit) return
    setSubmitting(true)
    try {
      const created = await createVariant({
        projectId,
        name: name.trim(),
        code: code.trim(),
        shade: "",
        description: "",
      })
      toast.success(`Variant ${created.code} created`)
      onCreated(created)
      onOpenChange(false)
    } catch {
      // apiClient's interceptor already toasted the ProblemDetail; keep the
      // dialog open so the user can correct the name or code and retry.
      setSubmitting(false)
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[440px]">
        <DialogHeader>
          <DialogTitle>New Variant</DialogTitle>
          <DialogDescription>
            The new variant is selected automatically when you return to the formula.
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-3">
          <div className="space-y-1.5">
            <Label className={LABEL_CLASS}>
              Project <span className="ml-1 text-red-500">*</span>
            </Label>
            <Combobox
              value={projectId}
              onValueChange={handleProjectChange}
              className="w-full"
              placeholder="— select a project —"
              emptyText="No projects"
              options={projects.map((p) => ({ value: p.id, label: `${p.code} · ${p.name}` }))}
            />
          </div>

          <div className="space-y-1.5">
            <Label className={LABEL_CLASS}>
              Variant name <span className="ml-1 text-red-500">*</span>
            </Label>
            <Input
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="e.g. Shade Noir Intense"
            />
          </div>

          <div className="space-y-1.5">
            <Label className={LABEL_CLASS}>
              Variant code <span className="ml-1 text-red-500">*</span>
            </Label>
            <div className="relative">
              <Input
                value={code}
                onChange={(e) => setCode(e.target.value)}
                className="pr-16 font-mono text-[12px]"
                placeholder="e.g. PRJ5234MA-4"
              />
              <button
                type="button"
                onClick={handleAuto}
                className="absolute right-1.5 top-1/2 -translate-y-1/2 inline-flex items-center gap-1 rounded bg-slate-100 px-2 py-1 text-[10.5px] font-semibold text-slate-700 hover:bg-slate-200"
              >
                <Sparkles className="h-3 w-3" /> Auto
              </button>
            </div>
          </div>
        </div>

        <div className="flex justify-end gap-2 border-t border-slate-200 pt-3">
          <Button type="button" variant="outline" onClick={() => onOpenChange(false)} disabled={submitting}>
            Cancel
          </Button>
          <Button type="button" onClick={handleSubmit} disabled={!canSubmit}>
            {submitting ? "Creating…" : "Create Variant"}
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  )
}
