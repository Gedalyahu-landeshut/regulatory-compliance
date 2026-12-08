"use client"

import * as React from "react"
import { Pencil } from "lucide-react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import type { ProjectSamples } from "../../../../types"
import type { UseProjectDescriptionReturn } from "../../../hooks/use-project-description"
import { useSampleUnitOptions } from "../../../hooks/use-project-field-options"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import {
  SamplesCardForm,
  samplesFormSchema,
  toSamplesFormValues,
  toSamplesInput,
  type SamplesFormValues,
} from "./samples-card-form"

interface SamplesCardProps {
  samples: ProjectSamples
  update: UseProjectDescriptionReturn["update"]
  disabled?: boolean
  onEditingChange?: (editing: boolean) => void
}

const unitLabel = (code: string | null, name: string | null) =>
  name && code ? `${name} (${code})` : (name ?? code ?? "")

export function SamplesCard({ samples, update, disabled, onEditingChange }: SamplesCardProps) {
  const [editing, setEditing] = React.useState(false)
  React.useEffect(() => { onEditingChange?.(editing) }, [editing, onEditingChange])

  const {
    sampleQuantityUnitId,
    sampleQuantityUnitCode,
    sampleQuantityUnitName,
    bulkWeightUnitId,
    bulkWeightUnitCode,
    bulkWeightUnitName,
  } = samples
  const saved = React.useMemo(
    () => ({
      sampleQuantityUnit: sampleQuantityUnitId
        ? { value: sampleQuantityUnitId, label: unitLabel(sampleQuantityUnitCode, sampleQuantityUnitName) }
        : null,
      bulkWeightUnit: bulkWeightUnitId
        ? { value: bulkWeightUnitId, label: unitLabel(bulkWeightUnitCode, bulkWeightUnitName) }
        : null,
    }),
    [
      sampleQuantityUnitId,
      sampleQuantityUnitCode,
      sampleQuantityUnitName,
      bulkWeightUnitId,
      bulkWeightUnitCode,
      bulkWeightUnitName,
    ],
  )
  const { countUnitOptions, weightUnitOptions, loading, error } = useSampleUnitOptions(editing, saved)

  // Submit lives in the card header, not in a <form> (frontend/CLAUDE.md).
  const form = useForm<SamplesFormValues>({
    resolver: zodResolver(samplesFormSchema),
    defaultValues: toSamplesFormValues(samples),
  })
  const { isDirty, isSubmitting } = form.formState

  const startEditing = () => {
    // Start from the saved values, so a cancelled edit or a refetch never leaks into the next one.
    form.reset(toSamplesFormValues(samples))
    setEditing(true)
  }

  const save = form.handleSubmit(async (values) => {
    try {
      await update({ samples: toSamplesInput(values) })
      setEditing(false)
    } catch {
      // The error is already shown; stay in edit mode so nothing typed is lost.
    }
  })

  return (
    <Card className="border-slate-200 bg-white shadow-sm">
      <CardHeader className="flex flex-row items-center justify-between gap-2">
        <CardTitle className="text-base">Samples required</CardTitle>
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
          <SamplesCardForm
            form={form}
            countUnitOptions={countUnitOptions}
            weightUnitOptions={weightUnitOptions}
            optionsLoading={loading}
            optionsFailed={error !== null}
          />
        ) : (
          <div className="grid grid-cols-2 gap-4 text-sm">
            <div>
              <div className="text-xs uppercase tracking-wide text-slate-500">Sample quantity</div>
              <div className="mt-0.5 text-slate-900">
                {samples.sampleQuantity !== null
                  ? `${samples.sampleQuantity} ${sampleQuantityUnitCode ?? ""}`.trim()
                  : <span className="text-slate-400">—</span>}
              </div>
            </div>
            <div>
              <div className="text-xs uppercase tracking-wide text-slate-500">Bulk weight</div>
              <div className="mt-0.5 text-slate-900">
                {samples.bulkWeight !== null
                  ? `${samples.bulkWeight} ${bulkWeightUnitCode ?? ""}`.trim()
                  : <span className="text-slate-400">—</span>}
              </div>
            </div>
          </div>
        )}
      </CardContent>
    </Card>
  )
}
