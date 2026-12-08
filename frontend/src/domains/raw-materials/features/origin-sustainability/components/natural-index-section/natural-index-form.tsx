"use client"

import * as React from "react"
import { forwardRef } from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"

import type { RawMaterialNaturalIndex } from "@/shared/types"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
} from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"

// Validation schema - all fields optional strings, validated on submit
const schema = z.object({
  isoNaturalContent: z.string(),
  isoNaturalOriginContent: z.string(),
  isoOrganicContent: z.string(),
  isoOrganicOriginContent: z.string(),
  cosmosSyntheticGraft: z.string(),
  cosmosSynthetic: z.string(),
  cosmosPpai: z.string(),
  cosmosCpai: z.string(),
  cosmosOrganicPpai: z.string(),
  cosmosOrganicCpai: z.string(),
})

type FormData = z.infer<typeof schema>

interface NaturalIndexFormProps {
  naturalIndex: RawMaterialNaturalIndex | null
  isEditing: boolean
  modifiedFields: Set<string>
  onSubmit: (data: Partial<Record<keyof FormData, number>>) => Promise<void>
  onFieldChange: (fieldName: string, value: number | undefined) => void
}

// Helper to format value for display
const formatDisplayValue = (value: number | null | undefined): string => {
  if (value === null || value === undefined) return "Not specified"
  return `${value.toFixed(4)}%`
}

// Helper to format value for input - show value as string or empty
const formatInputValue = (value: number | null | undefined): string => {
  if (value === null || value === undefined) return ""
  return value.toString()
}

/**
 * Dumb component for Natural Index form
 * Pure UI component, no state management
 * Receives all data and handlers via props
 */
export const NaturalIndexForm = forwardRef<HTMLFormElement, NaturalIndexFormProps>(
  function NaturalIndexForm(
    { naturalIndex, isEditing, onSubmit, onFieldChange }: NaturalIndexFormProps,
    ref
  ) {
  const form = useForm<FormData>({
    resolver: zodResolver(schema),
    defaultValues: {
      isoNaturalContent: "",
      isoNaturalOriginContent: "",
      isoOrganicContent: "",
      isoOrganicOriginContent: "",
      cosmosSyntheticGraft: "",
      cosmosSynthetic: "",
      cosmosPpai: "",
      cosmosCpai: "",
      cosmosOrganicPpai: "",
      cosmosOrganicCpai: "",
    } as any,
  })

  // Load existing data
  React.useEffect(() => {
    if (naturalIndex) {
      const data: any = {
        isoNaturalContent: naturalIndex.isoNaturalContent != null ? naturalIndex.isoNaturalContent.toString() : "",
        isoNaturalOriginContent: naturalIndex.isoNaturalOriginContent != null ? naturalIndex.isoNaturalOriginContent.toString() : "",
        isoOrganicContent: naturalIndex.isoOrganicContent != null ? naturalIndex.isoOrganicContent.toString() : "",
        isoOrganicOriginContent: naturalIndex.isoOrganicOriginContent != null ? naturalIndex.isoOrganicOriginContent.toString() : "",
        cosmosSyntheticGraft: naturalIndex.cosmosSyntheticGraft != null ? naturalIndex.cosmosSyntheticGraft.toString() : "",
        cosmosSynthetic: naturalIndex.cosmosSynthetic != null ? naturalIndex.cosmosSynthetic.toString() : "",
        cosmosPpai: naturalIndex.cosmosPpai != null ? naturalIndex.cosmosPpai.toString() : "",
        cosmosCpai: naturalIndex.cosmosCpai != null ? naturalIndex.cosmosCpai.toString() : "",
        cosmosOrganicPpai: naturalIndex.cosmosOrganicPpai != null ? naturalIndex.cosmosOrganicPpai.toString() : "",
        cosmosOrganicCpai: naturalIndex.cosmosOrganicCpai != null ? naturalIndex.cosmosOrganicCpai.toString() : "",
      }
      form.reset(data)
    }
  }, [naturalIndex, form])

  const handleFieldChange = (fieldName: string, rawValue: string) => {
    // Only pass value if not empty
    const value = rawValue === "" ? undefined : parseFloat(rawValue)
    onFieldChange(fieldName, value)
  }

  const handleFormSubmit = async (values: FormData) => {
    // Convert string values to numbers, exclude empty fields (don't send them to backend)
    const submittedData: any = {}
    Object.entries(values).forEach(([key, value]) => {
      if (value !== "" && value !== null && value !== undefined) {
        submittedData[key] = typeof value === "string" ? parseFloat(value) : value
      }
    })
    await onSubmit(submittedData)
  }

  // Render a field in read mode - always show all fields
  const renderReadField = (fieldName: string, label: string, value: number | null | undefined) => {
    return (
      <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
        <span className="text-xs font-medium uppercase tracking-wide text-slate-600">
          {label}
        </span>
        <p className="mt-2 text-sm font-semibold text-slate-900">
          {formatDisplayValue(value)}
        </p>
      </div>
    )
  }

  // Render a field in edit mode
  const renderEditField = (
    name: keyof FormData,
    label: string,
    step: string = "0.0001"
  ) => (
    <FormField
      control={form.control}
      name={name}
      render={({ field }) => (
        <FormItem>
          <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3 hover:bg-slate-100/50 transition-colors">
            <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
              {label}
            </FormLabel>
            <FormControl>
              <div className="mt-2">
                <Input
                  type="number"
                  step={step}
                  min="0"
                  max="100"
                  value={field.value || ""}
                  onChange={(e) => {
                    const rawValue = e.target.value
                    // Store as string in form, will be converted on submit
                    field.onChange(rawValue)
                    handleFieldChange(name, rawValue)
                  }}
                />
              </div>
            </FormControl>
          </div>
        </FormItem>
      )}
    />
  )

  return (
    <Form {...form}>
      <form ref={ref} onSubmit={form.handleSubmit(handleFormSubmit)} className="space-y-4">
        <Tabs defaultValue="iso" className="w-full">
          <TabsList className="grid w-full grid-cols-2">
            <TabsTrigger value="iso">ISO 16128</TabsTrigger>
            <TabsTrigger value="cosmos">COSMOS</TabsTrigger>
          </TabsList>

          {/* ISO 16128 Tab */}
          <TabsContent value="iso" className="mt-4">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {isEditing ? (
                <>
                  {renderEditField("isoNaturalContent", "Natural Content (%)")}
                  {renderEditField("isoNaturalOriginContent", "Natural Origin Content (%)")}
                  {renderEditField("isoOrganicContent", "Organic Content (%)")}
                  {renderEditField("isoOrganicOriginContent", "Organic Origin Content (%)")}
                </>
              ) : (
                <>
                  {renderReadField("isoNaturalContent", "Natural Content (%)", naturalIndex?.isoNaturalContent)}
                  {renderReadField("isoNaturalOriginContent", "Natural Origin Content (%)", naturalIndex?.isoNaturalOriginContent)}
                  {renderReadField("isoOrganicContent", "Organic Content (%)", naturalIndex?.isoOrganicContent)}
                  {renderReadField("isoOrganicOriginContent", "Organic Origin Content (%)", naturalIndex?.isoOrganicOriginContent)}
                </>
              )}
            </div>
          </TabsContent>

          {/* COSMOS Tab */}
          <TabsContent value="cosmos" className="mt-4">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {isEditing ? (
                <>
                  {renderEditField("cosmosSyntheticGraft", "Synthetic Graft (%)", "0.000001")}
                  {renderEditField("cosmosSynthetic", "Synthetic (%)", "0.000001")}
                  {renderEditField("cosmosPpai", "PPAI (%)", "0.000001")}
                  {renderEditField("cosmosCpai", "CPAI (%)", "0.000001")}
                  {renderEditField("cosmosOrganicPpai", "Organic PPAI (%)", "0.000001")}
                  {renderEditField("cosmosOrganicCpai", "Organic CPAI (%)", "0.000001")}
                </>
              ) : (
                <>
                  {renderReadField("cosmosSyntheticGraft", "Synthetic Graft (%)", naturalIndex?.cosmosSyntheticGraft)}
                  {renderReadField("cosmosSynthetic", "Synthetic (%)", naturalIndex?.cosmosSynthetic)}
                  {renderReadField("cosmosPpai", "PPAI (%)", naturalIndex?.cosmosPpai)}
                  {renderReadField("cosmosCpai", "CPAI (%)", naturalIndex?.cosmosCpai)}
                  {renderReadField("cosmosOrganicPpai", "Organic PPAI (%)", naturalIndex?.cosmosOrganicPpai)}
                  {renderReadField("cosmosOrganicCpai", "Organic CPAI (%)", naturalIndex?.cosmosOrganicCpai)}
                </>
              )}
            </div>
          </TabsContent>
        </Tabs>
      </form>
    </Form>
  )
}
)
