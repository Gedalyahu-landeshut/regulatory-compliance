"use client"

import { Controller, type UseFormReturn } from "react-hook-form"
import * as z from "zod"
import type { ProjectSamplesInput } from "../../../../types"
import type { FieldOption } from "../../../hooks/use-project-field-options"
import { Combobox } from "@/shared/ui/combobox"
import { Input } from "@/shared/ui/input"
import { OPTIONS_LOAD_ERROR } from "../../../../lib/project-detail-fields"

const amount = z
  .string()
  .trim()
  .refine((s) => s === "" || (Number.isFinite(Number(s)) && Number(s) >= 0), {
    message: "Enter a number of 0 or more.",
  })

// Mirrors the server: an amount needs a unit. A unit without an amount is dropped on save.
export const samplesFormSchema = z
  .object({
    sampleQuantity: amount,
    sampleQuantityUnitId: z.string(),
    bulkWeight: amount,
    bulkWeightUnitId: z.string(),
  })
  .superRefine((values, ctx) => {
    if (values.sampleQuantity !== "" && values.sampleQuantityUnitId === "") {
      ctx.addIssue({ code: "custom", path: ["sampleQuantityUnitId"], message: "Choose a unit." })
    }
    if (values.bulkWeight !== "" && values.bulkWeightUnitId === "") {
      ctx.addIssue({ code: "custom", path: ["bulkWeightUnitId"], message: "Choose a unit." })
    }
  })

export type SamplesFormValues = z.infer<typeof samplesFormSchema>

/** Form values for the saved samples: empty strings stand for "not set". */
export function toSamplesFormValues(samples: ProjectSamplesInput): SamplesFormValues {
  return {
    sampleQuantity: samples.sampleQuantity?.toString() ?? "",
    sampleQuantityUnitId: samples.sampleQuantityUnitId ?? "",
    bulkWeight: samples.bulkWeight?.toString() ?? "",
    bulkWeightUnitId: samples.bulkWeightUnitId ?? "",
  }
}

/** Request body for valid form values. */
export function toSamplesInput(values: SamplesFormValues): ProjectSamplesInput {
  const sampleQuantity = values.sampleQuantity === "" ? null : Number(values.sampleQuantity)
  const bulkWeight = values.bulkWeight === "" ? null : Number(values.bulkWeight)
  return {
    sampleQuantity,
    // The server refuses a unit without an amount: send null whenever the amount is empty.
    sampleQuantityUnitId: sampleQuantity === null ? null : values.sampleQuantityUnitId,
    bulkWeight,
    bulkWeightUnitId: bulkWeight === null ? null : values.bulkWeightUnitId,
  }
}

interface SamplesCardFormProps {
  /** Owned by SamplesCard, which submits it from its header. */
  form: UseFormReturn<SamplesFormValues>
  /** Active units of type COUNT. */
  countUnitOptions: FieldOption[]
  /** Active units of type WEIGHT. */
  weightUnitOptions: FieldOption[]
  /** True while the unit lists load. */
  optionsLoading: boolean
  /** True when the unit lists failed to load. */
  optionsFailed: boolean
}

export function SamplesCardForm({
  form,
  countUnitOptions,
  weightUnitOptions,
  optionsLoading,
  optionsFailed,
}: SamplesCardFormProps) {
  const { errors } = form.formState

  const rows = [
    {
      amountName: "sampleQuantity",
      unitName: "sampleQuantityUnitId",
      label: "Sample quantity",
      options: countUnitOptions,
      noUnitsHint: "No count units. Add them in Admin.",
    },
    {
      amountName: "bulkWeight",
      unitName: "bulkWeightUnitId",
      label: "Bulk weight",
      options: weightUnitOptions,
      noUnitsHint: "No weight units. Add them in Admin.",
    },
  ] as const

  // A <div>, not a <form>: the card header submits through form.handleSubmit (frontend/CLAUDE.md).
  // step="any" keeps the browser from refusing decimals: zod checks ">= 0", the server checks precision.
  return (
    <div className="space-y-4">
      <div className="grid grid-cols-2 gap-3">
        {rows.map((row) => (
          <div key={row.amountName} className="space-y-1">
            <div className="text-xs uppercase tracking-wide text-slate-500">{row.label}</div>
            <div className="flex gap-2">
              <Input type="number" step="any" min={0} className="flex-1" {...form.register(row.amountName)} />
              <Controller
                control={form.control}
                name={row.unitName}
                render={({ field }) => (
                  <Combobox
                    options={row.options}
                    value={field.value}
                    onValueChange={field.onChange}
                    placeholder="Unit"
                    searchPlaceholder="Search…"
                    emptyText={optionsLoading ? "Loading…" : optionsFailed ? OPTIONS_LOAD_ERROR : "No units"}
                    className="w-40"
                  />
                )}
              />
            </div>
            {errors[row.amountName] ? (
              <p className="text-xs text-red-600">{errors[row.amountName]?.message}</p>
            ) : null}
            {errors[row.unitName] ? (
              <p className="text-xs text-red-600">{errors[row.unitName]?.message}</p>
            ) : null}
            {!optionsLoading && !optionsFailed && row.options.length === 0 ? (
              <p className="text-xs text-slate-500">{row.noUnitsHint}</p>
            ) : null}
          </div>
        ))}
      </div>
      {optionsFailed ? <p className="text-xs text-red-600">{OPTIONS_LOAD_ERROR}</p> : null}
    </div>
  )
}
