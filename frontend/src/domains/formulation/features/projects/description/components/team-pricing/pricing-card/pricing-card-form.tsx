"use client"

import { Controller, type UseFormReturn } from "react-hook-form"
import * as z from "zod"
import type { ProjectPricingInput } from "../../../../types"
import type { FieldOption } from "../../../hooks/use-project-field-options"
import { Combobox } from "@/shared/ui/combobox"
import { Input } from "@/shared/ui/input"
import { OPTIONS_LOAD_ERROR } from "../../../../lib/project-detail-fields"

const TARGET_FIELDS = [
  ["costPriceTarget", "Cost price target"],
  ["distributorPriceTarget", "Distributor price target"],
  ["retailPriceTarget", "Retail price target"],
] as const

const amount = z
  .string()
  .trim()
  .refine((s) => s === "" || (Number.isFinite(Number(s)) && Number(s) >= 0), {
    message: "Enter a number of 0 or more.",
  })

// Mirrors the server: any price target needs a currency.
export const pricingFormSchema = z
  .object({
    currencyCode: z.string(),
    costPriceTarget: amount,
    distributorPriceTarget: amount,
    retailPriceTarget: amount,
  })
  .superRefine((values, ctx) => {
    const anyTarget = TARGET_FIELDS.some(([name]) => values[name] !== "")
    if (anyTarget && values.currencyCode === "") {
      ctx.addIssue({
        code: "custom",
        path: ["currencyCode"],
        message: "Choose a currency for the price targets.",
      })
    }
  })

export type PricingFormValues = z.infer<typeof pricingFormSchema>

const toNumberOrNull = (s: string): number | null => (s === "" ? null : Number(s))

/** Form values for the saved pricing: empty strings stand for "not set". */
export function toPricingFormValues(pricing: ProjectPricingInput): PricingFormValues {
  return {
    currencyCode: pricing.currencyCode ?? "",
    costPriceTarget: pricing.costPriceTarget?.toString() ?? "",
    distributorPriceTarget: pricing.distributorPriceTarget?.toString() ?? "",
    retailPriceTarget: pricing.retailPriceTarget?.toString() ?? "",
  }
}

/** Request body for valid form values. */
export function toPricingInput(values: PricingFormValues): ProjectPricingInput {
  return {
    currencyCode: values.currencyCode === "" ? null : values.currencyCode,
    costPriceTarget: toNumberOrNull(values.costPriceTarget),
    distributorPriceTarget: toNumberOrNull(values.distributorPriceTarget),
    retailPriceTarget: toNumberOrNull(values.retailPriceTarget),
  }
}

interface PricingCardFormProps {
  /** Owned by PricingCard, which submits it from its header. */
  form: UseFormReturn<PricingFormValues>
  currencyOptions: FieldOption[]
  /** True while the currency list loads. */
  optionsLoading: boolean
  /** True when the currency list failed to load. */
  optionsFailed: boolean
}

export function PricingCardForm({
  form,
  currencyOptions,
  optionsLoading,
  optionsFailed,
}: PricingCardFormProps) {
  const { errors } = form.formState

  // A <div>, not a <form>: the card header submits through form.handleSubmit (frontend/CLAUDE.md).
  // step="any" keeps the browser from refusing decimals: zod checks ">= 0", the server checks precision.
  return (
    <div className="space-y-4">
      <div className="space-y-1">
        <div className="text-xs uppercase tracking-wide text-slate-500">Currency</div>
        <Controller
          control={form.control}
          name="currencyCode"
          render={({ field }) => (
            <Combobox
              options={currencyOptions}
              value={field.value}
              onValueChange={field.onChange}
              placeholder="Select a currency…"
              searchPlaceholder="Search…"
              emptyText={optionsLoading ? "Loading…" : optionsFailed ? OPTIONS_LOAD_ERROR : "No currencies"}
            />
          )}
        />
        {errors.currencyCode ? (
          <p className="text-xs text-red-600">{errors.currencyCode.message}</p>
        ) : null}
        {optionsFailed ? <p className="text-xs text-red-600">{OPTIONS_LOAD_ERROR}</p> : null}
      </div>
      {TARGET_FIELDS.map(([name, label]) => (
        <div key={name} className="space-y-1">
          <div className="text-xs uppercase tracking-wide text-slate-500">{label}</div>
          <Input type="number" step="any" min={0} {...form.register(name)} />
          {errors[name] ? <p className="text-xs text-red-600">{errors[name]?.message}</p> : null}
        </div>
      ))}
    </div>
  )
}
