"use client"

import * as React from "react"
import { Pencil } from "lucide-react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import type { ProjectBrief } from "../../../../types"
import type { UseProjectDescriptionReturn } from "../../../hooks/use-project-description"
import {
  BriefCardForm,
  briefFormSchema,
  toBriefFormValues,
  toBriefInput,
  type BriefFormValues,
} from "./brief-card-form"

interface BriefCardProps {
  brief: ProjectBrief
  update: UseProjectDescriptionReturn["update"]
  disabled?: boolean
  onEditingChange?: (editing: boolean) => void
}

const FIELDS: { key: keyof ProjectBrief; label: string }[] = [
  { key: "targetConsumer", label: "Target consumer" },
  { key: "claims", label: "Claims / revendications" },
  { key: "formulationConstraints", label: "Formulation constraints" },
  { key: "packagingConstraints", label: "Packaging constraints" },
]

export function BriefCard({ brief, update, disabled, onEditingChange }: BriefCardProps) {
  const [editing, setEditing] = React.useState(false)
  React.useEffect(() => { onEditingChange?.(editing) }, [editing, onEditingChange])

  // Submit lives in the card header, not in a <form> (frontend/CLAUDE.md).
  const form = useForm<BriefFormValues>({
    resolver: zodResolver(briefFormSchema),
    defaultValues: toBriefFormValues(brief),
  })
  const { isDirty, isSubmitting } = form.formState

  const startEditing = () => {
    // Start from the saved values, so a cancelled edit or a refetch never leaks into the next one.
    form.reset(toBriefFormValues(brief))
    setEditing(true)
  }

  const save = form.handleSubmit(async (values) => {
    try {
      await update({ brief: toBriefInput(values) })
      setEditing(false)
    } catch {
      // The error is already shown; stay in edit mode so nothing typed is lost.
    }
  })

  return (
    <Card className="border-slate-200 bg-white shadow-sm">
      <CardHeader className="flex flex-row items-center justify-between gap-2">
        <CardTitle className="text-base">Brief</CardTitle>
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
          <BriefCardForm form={form} />
        ) : (
          <dl className="space-y-3">
            {FIELDS.map((f) => (
              <div key={f.key}>
                <dt className="text-xs uppercase tracking-wide text-slate-500">{f.label}</dt>
                <dd className="mt-0.5 whitespace-pre-wrap text-sm text-slate-900">
                  {brief[f.key] ? brief[f.key] : <span className="text-slate-400">Not specified</span>}
                </dd>
              </div>
            ))}
          </dl>
        )}
      </CardContent>
    </Card>
  )
}
