"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { Combobox } from "@/shared/ui/combobox"
import { MilestoneLabelCombobox } from "../../../../components/milestone-label-combobox"
import type { MilestoneLabel, MilestoneStatus, ProjectMilestone } from "../../../../types"

const schema = z.object({
  label: z.string().trim().min(1, "Required"),
  targetDate: z.string().optional(),
  milestoneStatusId: z.string().min(1, "Required"),
  notes: z.string().optional(),
})

type FormValues = z.infer<typeof schema>

interface MilestonesCardFormProps {
  initial?: ProjectMilestone | null
  onSubmit: (values: { label: string; targetDate: string | null; milestoneStatusId: string; notes: string | null }) => Promise<void>
  onCancel: () => void
  /** Milestone-label library + inline create for the label autocomplete (MP-642). */
  labels: MilestoneLabel[]
  onCreateLabel: (name: string) => Promise<string>
  milestoneStatuses: MilestoneStatus[]
}

export function MilestonesCardForm({ initial, onSubmit, onCancel, labels, onCreateLabel, milestoneStatuses }: MilestonesCardFormProps) {
  const defaultStatusId =
    milestoneStatuses.find((s) => s.name === "Pending")?.id ?? milestoneStatuses[0]?.id ?? ""
  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      label: initial?.label ?? "",
      targetDate: initial?.targetDate ?? "",
      milestoneStatusId: initial?.milestoneStatusId ?? defaultStatusId,
      notes: initial?.notes ?? "",
    },
  })

  const statusOptions = milestoneStatuses.map((s) => ({ value: s.id, label: s.name }))

  const handle = form.handleSubmit(async (values) => {
    await onSubmit({
      label: values.label.trim(),
      targetDate: values.targetDate ? values.targetDate : null,
      milestoneStatusId: values.milestoneStatusId,
      notes: values.notes && values.notes.trim() !== "" ? values.notes.trim() : null,
    })
  })

  return (
    <tr className="border-b border-slate-100 bg-slate-50/60">
      <td className="px-3 py-2">
        <MilestoneLabelCombobox
          labels={labels}
          value={form.watch("label")}
          onChange={(v) => form.setValue("label", v, { shouldValidate: true, shouldDirty: true })}
          onCreate={onCreateLabel}
          placeholder="Select or type a label…"
        />
        {form.formState.errors.label ? (
          <p className="mt-1 text-xs text-red-600">{form.formState.errors.label.message}</p>
        ) : null}
      </td>
      <td className="px-3 py-2">
        <Input type="date" {...form.register("targetDate")} />
      </td>
      <td className="px-3 py-2">
        <Combobox
          options={statusOptions}
          value={form.watch("milestoneStatusId")}
          onValueChange={(v) => form.setValue("milestoneStatusId", v, { shouldDirty: true, shouldValidate: true })}
          emptyText="No status"
        />
      </td>
      <td className="px-3 py-2">
        <Input placeholder="Notes" {...form.register("notes")} />
      </td>
      <td className="w-32 px-2 py-2 text-right">
        <div className="flex justify-end gap-1">
          <Button type="button" variant="ghost" size="sm" onClick={onCancel}>Cancel</Button>
          <Button type="button" size="sm" onClick={handle} disabled={!form.formState.isValid}>Save</Button>
        </div>
      </td>
    </tr>
  )
}
