"use client"

import * as React from "react"
import { UseFormReturn } from "react-hook-form"
import * as z from "zod"

import { Badge } from "@/shared/ui/badge"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import { Separator } from "@/shared/ui/separator"
import { MultiSelect } from "@/shared/ui/multi-select"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"
import { GhsPictogram } from "@/domains/raw-materials/features/ghs-risk/components/ghs-pictogram"
import type { GHSLabelingDataResponse } from "@/domains/raw-materials/api/ghs-risk"
import type {
  GhsHCodeResponse,
  GhsPpeResponse,
} from "@/domains/raw-materials/api/ghs-reference-data"

export const labelingFormSchema = z.object({
  hCodeIds: z.array(z.string()),
  ppeIds: z.array(z.string()),
})

export type LabelingFormData = z.infer<typeof labelingFormSchema>

interface GHSLabelingFormProps {
  isEditing: boolean
  labelingData: GHSLabelingDataResponse | null
  form: UseFormReturn<LabelingFormData>
  hCodes: GhsHCodeResponse[]
  ppe: GhsPpeResponse[]
}

export function GHSLabelingForm({
  isEditing,
  labelingData,
  form,
  hCodes,
  ppe,
}: GHSLabelingFormProps) {
  if (!isEditing) {
    return (
      <div className="space-y-6">
        <div className="space-y-4">
          {/* Hazard Statements */}
          <div>
            <div className="text-sm font-medium text-slate-700 mb-2">Hazard Statements (H-Codes)</div>
            {labelingData?.hCodes && labelingData.hCodes.length > 0 ? (
              <div className="space-y-2">
                {labelingData.hCodes.map((hc) => (
                  <div key={hc.id} className="flex items-start gap-2">
                    <Badge variant="outline" className="shrink-0 font-mono">{hc.code}</Badge>
                    <span className="text-sm text-slate-600">{hc.hazardStatement}</span>
                  </div>
                ))}
              </div>
            ) : (
              <span className="text-sm text-slate-400 italic">No hazard statements selected</span>
            )}
          </div>

          {/* PPE Requirements */}
          <div>
            <div className="text-sm font-medium text-slate-700 mb-2">PPE Requirements</div>
            {labelingData?.ppe && labelingData.ppe.length > 0 ? (
              <div className="flex flex-wrap gap-3">
                {labelingData.ppe.map((p) => (
                  <div key={p.id} className="flex flex-col items-center gap-1 w-16">
                    {p.pictogramUrl ? (
                      <GhsPictogram pictogramUrl={p.pictogramUrl} alt={p.description} size={48} />
                    ) : (
                      <div className="h-12 w-12 rounded border border-slate-200 bg-slate-50" />
                    )}
                    <span className="text-xs text-slate-600 text-center leading-tight">{p.description}</span>
                  </div>
                ))}
              </div>
            ) : (
              <span className="text-sm text-slate-400 italic">No PPE requirements selected</span>
            )}
          </div>
        </div>

        {/* Audit Trail */}
        {(labelingData?.createdDate || labelingData?.createdBy || labelingData?.modifiedDate || labelingData?.modifiedBy) && (
          <>
            <Separator />
            <div className="flex justify-end">
              <AuditInfoPopover
                createdAt={labelingData?.createdDate}
                createdBy={labelingData?.createdBy}
                modifiedAt={labelingData?.modifiedDate}
                modifiedBy={labelingData?.modifiedBy}
                align="end"
              />
            </div>
          </>
        )}
      </div>
    )
  }

  return (
    <Form {...form}>
      <div className="space-y-6">
        {/* H-Codes */}
        <FormField
          control={form.control}
          name="hCodeIds"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Hazard Statements (H-Codes)</FormLabel>
              <FormControl>
                <MultiSelect
                  options={hCodes.map((hc) => ({ value: hc.id, label: `${hc.code} – ${hc.hazardStatement}` }))}
                  selected={field.value}
                  onChange={field.onChange}
                  placeholder="Select hazard statements..."
                  searchPlaceholder="Search H-codes..."
                  emptyText="No hazard statements found."
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        {/* PPE */}
        <FormField
          control={form.control}
          name="ppeIds"
          render={({ field }) => (
            <FormItem>
              <FormLabel>PPE Requirements</FormLabel>
              <FormControl>
                <MultiSelect
                  options={ppe.map((p) => ({ value: p.id, label: p.description, renderIcon: p.pictogramUrl ? () => <GhsPictogram pictogramUrl={p.pictogramUrl!} alt={p.description} size={32} /> : undefined }))}
                  selected={field.value}
                  onChange={field.onChange}
                  placeholder="Select PPE requirements..."
                  searchPlaceholder="Search PPE..."
                  emptyText="No PPE requirements found."
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
      </div>
    </Form>
  )
}
