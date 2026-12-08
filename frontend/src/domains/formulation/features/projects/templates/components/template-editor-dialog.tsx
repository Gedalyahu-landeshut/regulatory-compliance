// src/domains/formulation/features/projects/templates/components/template-editor-dialog.tsx
"use client"

import * as React from "react"
import { Controller, useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Input } from "@/shared/ui/input"
import { Switch } from "@/shared/ui/switch"
import { buildTemplateSchema, type TemplateFormValues } from "../lib/template-schema"
import type { MilestoneLabel, MilestoneTemplate } from "../../types"
import { MilestoneLabelsEditor } from "./milestone-labels-editor"

interface TemplateEditorDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  templates: MilestoneTemplate[]
  /** Provided in edit mode; absent in create mode. */
  template?: MilestoneTemplate
  onSubmit: (values: TemplateFormValues) => Promise<void>
  /** Milestone-label library + inline create for the step autocomplete (MP-642). */
  labels: MilestoneLabel[]
  onCreateLabel: (name: string) => Promise<string>
}

export function TemplateEditorDialog({
  open,
  onOpenChange,
  templates,
  template,
  onSubmit,
  labels,
  onCreateLabel,
}: TemplateEditorDialogProps) {
  const isEdit = Boolean(template)
  const schema = React.useMemo(
    () => buildTemplateSchema(templates, template?.id),
    [templates, template?.id],
  )

  const {
    register,
    handleSubmit,
    control,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<TemplateFormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      name: template?.name ?? "",
      milestoneLabels: template?.milestoneLabels ?? [""],
      active: template?.active ?? true,
    },
  })

  React.useEffect(() => {
    if (open) {
      reset({
        name: template?.name ?? "",
        milestoneLabels: template?.milestoneLabels ?? [""],
        active: template?.active ?? true,
      })
    }
  }, [open, template, reset])

  const submit = handleSubmit(async (values) => {
    await onSubmit({
      ...values,
      milestoneLabels: values.milestoneLabels.map((l) => l.trim()).filter((l) => l.length > 0),
    })
    onOpenChange(false)
  })

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>{isEdit ? "Edit template" : "New milestone template"}</DialogTitle>
          <DialogDescription>
            Templates seed milestone labels onto a project at creation. Dates are filled in by the user later.
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={submit} className="space-y-4">
          <div className="space-y-1">
            <label htmlFor="tpl-name" className="text-xs font-semibold uppercase tracking-wide text-slate-600">
              Template name <span className="text-red-500">*</span>
            </label>
            <Input id="tpl-name" placeholder="e.g. New product — standard" {...register("name")} />
            {errors.name ? (
              <p role="alert" className="text-xs text-red-600">{errors.name.message}</p>
            ) : null}
          </div>

          <div className="space-y-1">
            <span className="text-xs font-semibold uppercase tracking-wide text-slate-600">
              Milestones <span className="text-red-500">*</span>
            </span>
            <Controller
              control={control}
              name="milestoneLabels"
              render={({ field }) => (
                <MilestoneLabelsEditor
                  value={field.value}
                  onChange={field.onChange}
                  disabled={isSubmitting}
                  labels={labels}
                  onCreateLabel={onCreateLabel}
                />
              )}
            />
            {errors.milestoneLabels ? (
              <p role="alert" className="text-xs text-red-600">
                {errors.milestoneLabels.message ??
                  (errors.milestoneLabels as unknown as { root?: { message?: string } }).root?.message}
              </p>
            ) : null}
          </div>

          <div className="flex items-center justify-between gap-2 rounded-md border border-slate-200 bg-slate-50 p-3">
            <div>
              <div className="text-xs font-semibold text-slate-700">Active</div>
              <p className="text-[11px] text-slate-500">
                Inactive templates are hidden from the project-creation dropdown.
              </p>
            </div>
            <Controller
              control={control}
              name="active"
              render={({ field }) => (
                <Switch checked={field.value} onCheckedChange={field.onChange} disabled={isSubmitting} />
              )}
            />
          </div>

          <DialogFooter>
            <Button type="button" variant="outline" onClick={() => onOpenChange(false)} disabled={isSubmitting}>
              Cancel
            </Button>
            <Button type="submit" disabled={isSubmitting}>
              {isSubmitting ? "Saving…" : isEdit ? "Save changes" : "Create template"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
