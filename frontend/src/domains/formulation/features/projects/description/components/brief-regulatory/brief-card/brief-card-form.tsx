"use client"

import type { UseFormReturn } from "react-hook-form"
import * as z from "zod"
import { Textarea } from "@/shared/ui/textarea"
import { Label } from "@/shared/ui/label"
import type { ProjectBrief } from "../../../../types"
import { BRIEF_TEXT_MAX_LENGTH } from "../../../../lib/project-detail-fields"

// Mirrors the server's cap, checked on the trimmed text that is saved.
const briefText = z
  .string()
  .trim()
  .max(BRIEF_TEXT_MAX_LENGTH, "Enter at most 10,000 characters.")

export const briefFormSchema = z.object({
  targetConsumer: briefText,
  claims: briefText,
  formulationConstraints: briefText,
  packagingConstraints: briefText,
})

export type BriefFormValues = z.infer<typeof briefFormSchema>

const BRIEF_FIELDS = [
  ["targetConsumer", "Target consumer"],
  ["claims", "Claims / revendications"],
  ["formulationConstraints", "Formulation constraints"],
  ["packagingConstraints", "Packaging constraints"],
] as const

/** Form values for the saved brief. */
export function toBriefFormValues(brief: ProjectBrief): BriefFormValues {
  return {
    targetConsumer: brief.targetConsumer,
    claims: brief.claims,
    formulationConstraints: brief.formulationConstraints,
    packagingConstraints: brief.packagingConstraints,
  }
}

/** Request body for valid form values: each text is saved trimmed. */
export function toBriefInput(values: BriefFormValues): ProjectBrief {
  return {
    targetConsumer: values.targetConsumer.trim(),
    claims: values.claims.trim(),
    formulationConstraints: values.formulationConstraints.trim(),
    packagingConstraints: values.packagingConstraints.trim(),
  }
}

interface BriefCardFormProps {
  /** Owned by BriefCard, which submits it from its header. */
  form: UseFormReturn<BriefFormValues>
}

export function BriefCardForm({ form }: BriefCardFormProps) {
  const { errors } = form.formState

  // A <div>, not a <form>: the card header submits through form.handleSubmit (frontend/CLAUDE.md).
  return (
    <div className="space-y-4">
      {BRIEF_FIELDS.map(([name, label]) => (
        <div key={name} className="space-y-1">
          <Label htmlFor={name} className="text-xs uppercase tracking-wide text-slate-500">{label}</Label>
          <Textarea id={name} rows={3} {...form.register(name)} />
          {errors[name] ? <p className="text-xs text-red-600">{errors[name]?.message}</p> : null}
        </div>
      ))}
    </div>
  )
}
