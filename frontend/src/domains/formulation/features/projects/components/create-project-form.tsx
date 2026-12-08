// src/domains/formulation/features/projects/components/create-project-form.tsx
"use client"

import * as React from "react"
import { useForm, Controller } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { format, parseISO } from "date-fns"
import { AlertTriangle, CalendarIcon, Sparkles } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Calendar } from "@/shared/ui/calendar"
import { Combobox } from "@/shared/ui/combobox"
import { Input } from "@/shared/ui/input"
import { Popover, PopoverContent, PopoverTrigger } from "@/shared/ui/popover"
import { cn } from "@/shared/lib/utils"
import { createProjectSchema } from "../lib/project-create-schema"
import { suggestProjectCode } from "../api/projects"
import type {
  Brand,
  CreateProjectInput,
  Lab,
  MilestoneTemplate,
  ProductType,
  RinseStatus,
  Subcontractor,
  TeamMember,
} from "../types"
import { RinseStatusToggle } from "./rinse-status-toggle"
import { TeamMemberPicker } from "./team-member-picker"

interface CreateProjectFormProps {
  brands: Brand[]
  productTypes: ProductType[]
  labs: Lab[]
  subcontractors: Subcontractor[]
  teamMembers: TeamMember[]
  rinseStatuses: RinseStatus[]
  /** Active milestone templates for the create-modal selector. */
  milestoneTemplates?: MilestoneTemplate[]
  /** Number of child entities (variants); drives the code-change warning in edit mode. */
  childrenCount?: number
  onSubmit: (input: CreateProjectInput) => Promise<void>
  onCancel: () => void
  isSubmitting: boolean
  /** "edit" reuses the form to update an existing project. */
  mode?: "create" | "edit"
  defaultValues?: Partial<CreateProjectInput>
  submitLabel?: string
}

export function CreateProjectForm({
  brands,
  productTypes,
  labs,
  subcontractors,
  teamMembers,
  rinseStatuses,
  milestoneTemplates = [],
  childrenCount = 0,
  onSubmit,
  onCancel,
  isSubmitting,
  mode = "create",
  defaultValues,
  submitLabel,
}: CreateProjectFormProps) {
  const isEdit = mode === "edit"

  const {
    register,
    handleSubmit,
    control,
    setValue,
    watch,
    formState: { errors },
  } = useForm<CreateProjectInput>({
    resolver: zodResolver(createProjectSchema),
    defaultValues: {
      name: defaultValues?.name ?? "",
      code: defaultValues?.code ?? "",
      rinseStatusId:
        defaultValues?.rinseStatusId ??
        rinseStatuses.find((s) => s.name === "Leave-on")?.id ??
        rinseStatuses[0]?.id ??
        "",
      brandId: defaultValues?.brandId ?? null,
      productTypeId: defaultValues?.productTypeId ?? null,
      labId: defaultValues?.labId ?? null,
      subcontractorId: defaultValues?.subcontractorId ?? null,
      teamMemberIds: defaultValues?.teamMemberIds ?? [],
      targetLaunchDate: defaultValues?.targetLaunchDate ?? null,
      templateId: defaultValues?.templateId ?? null,
    },
  })

  // In edit mode, treat the code as user-set so the product-type effect doesn't clobber it.
  const codeDirty = React.useRef(isEdit)
  const productTypeId = watch("productTypeId")

  // Suggest an initial code on mount for create mode only.
  React.useEffect(() => {
    if (isEdit || codeDirty.current) return
    suggestProjectCode(null).then((code) => {
      if (!codeDirty.current) setValue("code", code, { shouldValidate: false })
    })
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  // Re-suggest code when product type changes, unless the user has edited it.
  React.useEffect(() => {
    if (codeDirty.current) return
    suggestProjectCode(productTypeId || null).then((code) => {
      if (!codeDirty.current) setValue("code", code, { shouldValidate: false })
    })
  }, [productTypeId, setValue])

  const regenerateCode = () => {
    codeDirty.current = false
    suggestProjectCode(productTypeId || null).then((code) => {
      setValue("code", code, { shouldValidate: true })
    })
  }

  const brandOptions = brands.map((b) => ({ value: b.id, label: b.name }))
  const productTypeOptions = productTypes.map((p) => ({ value: p.id, label: p.name }))
  const labOptions = labs.map((l) => ({ value: l.id, label: l.name }))
  const subcontractorOptions = subcontractors.map((s) => ({ value: s.id, label: s.name }))
  const templateOptions = milestoneTemplates.map((t) => ({ value: t.id, label: t.name }))

  // Edit mode: warn when changing the code of a project that already has children (variants),
  // since their codes won't cascade — they keep their original codes for traceability. (MP-607)
  const originalCode = defaultValues?.code ?? ""
  const watchedCode = watch("code")
  const showCodeChangeWarning = isEdit && childrenCount > 0 && watchedCode !== originalCode

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      {/* ── Required fields ─────────────────────────────────────────── */}
      <div className="space-y-1">
        <label htmlFor="cp-name" className="text-xs font-semibold uppercase tracking-wide text-slate-600">
          Project name <span className="text-red-500">*</span>
        </label>
        <Input
          id="cp-name"
          placeholder="e.g. Mascara Volume Extrême"
          aria-required="true"
          aria-invalid={Boolean(errors.name)}
          {...register("name")}
        />
        {errors.name ? (
          <p role="alert" className="text-xs text-red-600">{errors.name.message}</p>
        ) : null}
      </div>

      <div className="grid grid-cols-2 gap-3">
        <div className="space-y-1">
          <label htmlFor="cp-code" className="text-xs font-semibold uppercase tracking-wide text-slate-600">
            Project code <span className="text-red-500">*</span>
          </label>
          <div className="relative">
            <Input
              id="cp-code"
              className="pr-20"
              aria-required="true"
              aria-invalid={Boolean(errors.code)}
              {...register("code", {
                onChange: () => {
                  codeDirty.current = true
                },
              })}
            />
            <button
              type="button"
              onClick={regenerateCode}
              className="absolute right-1.5 top-1/2 flex -translate-y-1/2 items-center gap-1 rounded bg-slate-100 px-2 py-1 text-[11px] font-semibold text-slate-700 hover:bg-slate-200"
            >
              <Sparkles className="h-3 w-3" aria-hidden />
              Auto
            </button>
          </div>
          {errors.code ? (
            <p role="alert" className="text-xs text-red-600">{errors.code.message}</p>
          ) : null}
        </div>

        <div className="space-y-1">
          <label className="text-xs font-semibold uppercase tracking-wide text-slate-600">
            Rinse status <span className="text-red-500">*</span>
          </label>
          <Controller
            control={control}
            name="rinseStatusId"
            render={({ field }) => (
              <RinseStatusToggle
                options={rinseStatuses}
                value={field.value}
                onValueChange={field.onChange}
              />
            )}
          />
        </div>
      </div>

      {showCodeChangeWarning ? (
        <div className="flex items-start gap-2 rounded-md border border-amber-200 bg-amber-50 p-2.5 text-[12px] text-amber-800">
          <AlertTriangle className="mt-0.5 h-3.5 w-3.5 shrink-0" aria-hidden />
          <span>
            This project has {childrenCount} {childrenCount === 1 ? "variant" : "variants"}.
            Changing the project code will <strong>not</strong> update existing variant or formula
            codes — they keep their original codes for traceability.
          </span>
        </div>
      ) : null}

      {/* ── Optional divider ────────────────────────────────────────── */}
      <div className="flex items-center gap-3 pt-1">
        <span className="flex-1 border-t border-slate-200" />
        <span className="text-[10.5px] font-bold uppercase tracking-[0.6px] text-slate-400">
          Optional
        </span>
        <span className="flex-1 border-t border-slate-200" />
      </div>

      <div className="grid grid-cols-2 gap-3">
        <div className="space-y-1">
          <label className="text-xs font-semibold uppercase tracking-wide text-slate-600">
            Brand / Client
          </label>
          <Controller
            control={control}
            name="brandId"
            render={({ field }) => (
              <Combobox
                options={brandOptions}
                value={field.value ?? ""}
                onValueChange={(v) => field.onChange(v || null)}
                placeholder="— Select brand —"
                emptyText="No brands found"
              />
            )}
          />
        </div>

        <div className="space-y-1">
          <label className="text-xs font-semibold uppercase tracking-wide text-slate-600">
            Product type
          </label>
          <Controller
            control={control}
            name="productTypeId"
            render={({ field }) => (
              <Combobox
                options={productTypeOptions}
                value={field.value ?? ""}
                onValueChange={(v) => field.onChange(v || null)}
                placeholder="— Select type —"
                emptyText="No product types found"
              />
            )}
          />
        </div>
      </div>

      <div className="grid grid-cols-2 gap-3">
        <div className="space-y-1">
          <label className="text-xs font-semibold uppercase tracking-wide text-slate-600">
            Lab
          </label>
          <Controller
            control={control}
            name="labId"
            render={({ field }) => (
              <Combobox
                options={labOptions}
                value={field.value ?? ""}
                onValueChange={(v) => field.onChange(v || null)}
                placeholder="— Select lab —"
                emptyText="No labs found"
              />
            )}
          />
        </div>

        <div className="space-y-1">
          <label className="text-xs font-semibold uppercase tracking-wide text-slate-600">
            Team members
          </label>
          <Controller
            control={control}
            name="teamMemberIds"
            render={({ field }) => (
              <TeamMemberPicker
                options={teamMembers}
                value={field.value}
                onValueChange={field.onChange}
              />
            )}
          />
        </div>
      </div>

      <div className="space-y-1">
        <label className="text-xs font-semibold uppercase tracking-wide text-slate-600">
          Subcontractor
        </label>
        <Controller
          control={control}
          name="subcontractorId"
          render={({ field }) => (
            <Combobox
              options={subcontractorOptions}
              value={field.value ?? ""}
              onValueChange={(v) => field.onChange(v || null)}
              placeholder="— In-house (no subcontractor) —"
              emptyText="No subcontractors found"
            />
          )}
        />
        <p className="text-[11px] text-slate-500">
          Relevant for brands that outsource formulation to a third-party lab.
        </p>
      </div>

      {!isEdit ? (
        <div className="space-y-1">
          <label className="text-xs font-semibold uppercase tracking-wide text-slate-600">
            Milestone template
          </label>
          <Controller
            control={control}
            name="templateId"
            render={({ field }) => (
              <Combobox
                options={templateOptions}
                value={field.value ?? ""}
                onValueChange={(v) => field.onChange(v || null)}
                placeholder="— No template —"
                emptyText="No templates available"
              />
            )}
          />
          <p className="text-[11px] text-slate-500">
            Pre-populates the project with this template&apos;s milestones. You can edit them later.
          </p>
        </div>
      ) : null}

      <div className="space-y-1">
        <label className="text-xs font-semibold uppercase tracking-wide text-slate-600">
          Target launch date
        </label>
        <Controller
          control={control}
          name="targetLaunchDate"
          render={({ field }) => {
            const selected = field.value ? parseISO(field.value) : undefined
            return (
              <Popover>
                <PopoverTrigger asChild>
                  <Button
                    type="button"
                    variant="outline"
                    className={cn(
                      "w-full justify-start gap-2 font-normal",
                      !selected && "text-slate-500",
                    )}
                  >
                    <CalendarIcon className="h-4 w-4" aria-hidden />
                    {selected ? format(selected, "dd MMM yyyy") : "— Pick a date —"}
                  </Button>
                </PopoverTrigger>
                <PopoverContent align="start" className="w-auto p-0">
                  <Calendar
                    mode="single"
                    selected={selected}
                    onSelect={(d) =>
                      field.onChange(d ? format(d, "yyyy-MM-dd") : null)
                    }
                  />
                </PopoverContent>
              </Popover>
            )
          }}
        />
      </div>

      {/* ── Footer ─────────────────────────────────────────────────── */}
      <div className="flex items-center justify-end gap-2 border-t border-slate-200 pt-3">
        <Button type="button" variant="outline" onClick={onCancel} disabled={isSubmitting}>
          Cancel
        </Button>
        <Button type="submit" disabled={isSubmitting}>
          {isSubmitting
            ? isEdit
              ? "Saving…"
              : "Creating…"
            : submitLabel ?? (isEdit ? "Save changes" : "Create")}
        </Button>
      </div>
    </form>
  )
}
