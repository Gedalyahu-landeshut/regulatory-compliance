"use client"

import * as React from "react"
import { Pencil } from "lucide-react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import type { ProjectPricing } from "../../../../types"
import type { UseProjectDescriptionReturn } from "../../../hooks/use-project-description"
import { useCurrencyOptions } from "../../../hooks/use-project-field-options"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { formatMoney } from "../../../../lib/project-detail-fields"
import {
  PricingCardForm,
  pricingFormSchema,
  toPricingFormValues,
  toPricingInput,
  type PricingFormValues,
} from "./pricing-card-form"

interface PricingCardProps {
  pricing: ProjectPricing
  update: UseProjectDescriptionReturn["update"]
  disabled?: boolean
  onEditingChange?: (editing: boolean) => void
}

const fmt = (value: number | null, currencyCode: string | null) =>
  value === null ? "—" : formatMoney(value, currencyCode)

export function PricingCard({ pricing, update, disabled, onEditingChange }: PricingCardProps) {
  const [editing, setEditing] = React.useState(false)
  React.useEffect(() => { onEditingChange?.(editing) }, [editing, onEditingChange])

  const { currencyCode, currencyName } = pricing
  const savedCurrency = React.useMemo(
    () =>
      currencyCode
        ? { value: currencyCode, label: `${currencyCode} — ${currencyName ?? currencyCode}` }
        : null,
    [currencyCode, currencyName],
  )
  const { currencyOptions, loading, error } = useCurrencyOptions(editing, savedCurrency)

  // Submit lives in the card header, not in a <form> (frontend/CLAUDE.md).
  const form = useForm<PricingFormValues>({
    resolver: zodResolver(pricingFormSchema),
    defaultValues: toPricingFormValues(pricing),
  })
  const { isDirty, isSubmitting } = form.formState

  const startEditing = () => {
    // Start from the saved values, so a cancelled edit or a refetch never leaks into the next one.
    form.reset(toPricingFormValues(pricing))
    setEditing(true)
  }

  const save = form.handleSubmit(async (values) => {
    try {
      await update({ pricing: toPricingInput(values) })
      setEditing(false)
    } catch {
      // The error is already shown; stay in edit mode so nothing typed is lost.
    }
  })

  return (
    <Card className="border-slate-200 bg-white shadow-sm">
      <CardHeader className="flex flex-row items-center justify-between gap-2">
        <CardTitle className="text-base">Pricing</CardTitle>
        {editing ? (
          <div className="flex gap-2">
            <Button variant="ghost" size="sm" onClick={() => setEditing(false)}>Cancel</Button>
            <Button size="sm" disabled={!isDirty || isSubmitting} onClick={save}>Save</Button>
          </div>
        ) : (
          <Button variant="outline" size="sm" disabled={disabled} onClick={startEditing}>
            <Pencil className="mr-1.5 h-3.5 w-3.5" /> Edit
          </Button>
        )}
      </CardHeader>
      <CardContent>
        {editing ? (
          <PricingCardForm
            form={form}
            currencyOptions={currencyOptions}
            optionsLoading={loading}
            optionsFailed={error !== null}
          />
        ) : (
          <dl className="space-y-2">
            <div>
              <dt className="text-xs uppercase tracking-wide text-slate-500">Currency</dt>
              <dd className="text-sm text-slate-900">
                {currencyCode ? (
                  currencyName ? `${currencyName} (${currencyCode})` : currencyCode
                ) : (
                  <span className="text-slate-400">Not specified</span>
                )}
              </dd>
            </div>
            <div className="grid grid-cols-3 gap-3">
              <div>
                <dt className="text-xs uppercase tracking-wide text-slate-500">Cost</dt>
                <dd className="text-sm font-medium text-slate-900">{fmt(pricing.costPriceTarget, currencyCode)}</dd>
              </div>
              <div>
                <dt className="text-xs uppercase tracking-wide text-slate-500">Distributor</dt>
                <dd className="text-sm font-medium text-slate-900">{fmt(pricing.distributorPriceTarget, currencyCode)}</dd>
              </div>
              <div>
                <dt className="text-xs uppercase tracking-wide text-slate-500">Retail</dt>
                <dd className="text-sm font-medium text-slate-900">{fmt(pricing.retailPriceTarget, currencyCode)}</dd>
              </div>
            </div>
          </dl>
        )}
      </CardContent>
    </Card>
  )
}
