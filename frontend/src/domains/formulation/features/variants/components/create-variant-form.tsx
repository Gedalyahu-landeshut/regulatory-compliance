// src/domains/formulation/features/variants/components/create-variant-form.tsx
"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { Sparkles } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Combobox } from "@/shared/ui/combobox"
import { Input } from "@/shared/ui/input"
import { Textarea } from "@/shared/ui/textarea"
import {
  Form, FormControl, FormField, FormItem, FormLabel, FormMessage,
} from "@/shared/ui/form"
import type { ProjectSummary } from "@/domains/formulation/features/projects/types"
import { suggestVariantCode } from "../lib/suggest-variant-code"
import { buildCreateVariantSchema } from "../lib/variant-schema"
import type { CreateVariantInput, Variant } from "../types"

interface Props {
  projects: ProjectSummary[]
  existing: readonly Variant[]
  lockedProjectId: string | null
  onSubmit: (input: CreateVariantInput) => Promise<void>
  onCancel: () => void
}

const LABEL_CLASS = "text-[11px] font-bold uppercase tracking-wide text-slate-500"

export function CreateVariantForm({ projects, existing, lockedProjectId, onSubmit, onCancel }: Props) {
  const schema = React.useMemo(() => buildCreateVariantSchema(existing), [existing])
  type Values = CreateVariantInput
  const codeManuallyEdited = React.useRef(false)
  const form = useForm<Values>({
    resolver: zodResolver(schema),
    defaultValues: {
      projectId: lockedProjectId ?? "",
      name: "",
      code: "",
      shade: "",
      description: "",
    },
  })
  const [submitting, setSubmitting] = React.useState(false)

  const watchedProject = form.watch("projectId")

  React.useEffect(() => {
    if (codeManuallyEdited.current) return
    if (!watchedProject) { form.setValue("code", "", { shouldValidate: false }); return }
    const project = projects.find((p) => p.id === watchedProject)
    if (!project) return
    form.setValue("code", suggestVariantCode(existing, project.code), { shouldValidate: false })
  }, [watchedProject, projects, existing, form])

  const handleAuto = () => {
    const projectId = form.getValues("projectId")
    const project = projects.find((p) => p.id === projectId)
    if (!project) return
    codeManuallyEdited.current = false
    form.setValue("code", suggestVariantCode(existing, project.code), { shouldValidate: true })
  }

  const handleSubmit = form.handleSubmit(async (values) => {
    setSubmitting(true)
    try {
      await onSubmit(values)
    } finally {
      setSubmitting(false)
    }
  })

  return (
    <Form {...form}>
      <form onSubmit={handleSubmit} className="space-y-4">
        <FormField
          control={form.control}
          name="projectId"
          render={({ field }) => (
            <FormItem>
              <FormLabel className={LABEL_CLASS}>
                Project <span className="ml-1 text-red-500">*</span>
              </FormLabel>
              <Combobox
                value={field.value}
                onValueChange={(v) => field.onChange(v)}
                className="w-full"
                placeholder="— select a project —"
                emptyText="No projects"
                disabled={!!lockedProjectId}
                options={projects.map((p) => ({ value: p.id, label: `${p.code} · ${p.name}` }))}
              />
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="name"
          render={({ field }) => (
            <FormItem>
              <FormLabel className={LABEL_CLASS}>
                Variant Name <span className="ml-1 text-red-500">*</span>
              </FormLabel>
              <FormControl>
                <Input {...field} placeholder="e.g. Shade Noir Intense" />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <div className="grid grid-cols-2 gap-3">
          <FormField
            control={form.control}
            name="code"
            render={({ field }) => (
              <FormItem>
                <FormLabel className={LABEL_CLASS}>
                  Variant Code <span className="ml-1 text-red-500">*</span>
                </FormLabel>
                <div className="relative">
                  <FormControl>
                    <Input
                      {...field}
                      onChange={(e) => { field.onChange(e); codeManuallyEdited.current = true }}
                      className="pr-16 font-mono text-[12px]"
                      placeholder="e.g. PRJ5234MA-4"
                    />
                  </FormControl>
                  <button
                    type="button"
                    onClick={handleAuto}
                    className="absolute right-1.5 top-1/2 -translate-y-1/2 inline-flex items-center gap-1 rounded bg-slate-100 px-2 py-1 text-[10.5px] font-semibold text-slate-700 hover:bg-slate-200"
                  >
                    <Sparkles className="h-3 w-3" /> Auto
                  </button>
                </div>
                <FormMessage />
              </FormItem>
            )}
          />

          <FormField
            control={form.control}
            name="shade"
            render={({ field }) => (
              <FormItem>
                <FormLabel className={LABEL_CLASS}>
                  Shade / Colour <span className="ml-1 font-normal text-slate-400">(optional)</span>
                </FormLabel>
                <FormControl>
                  <Input {...field} placeholder="e.g. Noir Intense" />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />
        </div>

        <FormField
          control={form.control}
          name="description"
          render={({ field }) => (
            <FormItem>
              <FormLabel className={LABEL_CLASS}>
                Description <span className="ml-1 font-normal text-slate-400">(optional)</span>
              </FormLabel>
              <FormControl>
                <Textarea
                  {...field}
                  rows={3}
                  placeholder="Brief description of this variant declination…"
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <div className="rounded-md border border-blue-200 bg-blue-50 px-3 py-2 text-[12px] text-blue-900">
          ℹ️ Additional attributes (texture, fragrance) can be completed on the Variant detail page after creation.
        </div>

        <div className="flex justify-end gap-2 border-t border-slate-200 pt-3">
          <Button type="button" variant="outline" onClick={onCancel} disabled={submitting}>
            Cancel
          </Button>
          <Button type="submit" disabled={submitting}>
            {submitting ? "Creating…" : "Create Variant"}
          </Button>
        </div>
      </form>
    </Form>
  )
}
