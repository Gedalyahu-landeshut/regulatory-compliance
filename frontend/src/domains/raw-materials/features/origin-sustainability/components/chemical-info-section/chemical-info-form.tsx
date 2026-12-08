"use client"

import * as React from "react"
import { forwardRef } from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"

import type { ChemicalInfo, UpdateChemicalInfoData } from "@/domains/raw-materials/hooks/origin-sustainability"
import type { ChemicalCategory } from "@/shared/types"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import { Textarea } from "@/shared/ui/textarea"
import { Combobox } from "@/shared/ui/combobox"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"

// Validation schema
const schema = z.object({
  chemicalCategoryId: z.string().optional().nullable(),
  chemicalCategoryComposition: z.string().optional().nullable(),
  detailsOfOrigins: z.string().optional().nullable(),
  manufacturingProcess: z.string().optional().nullable(),
  startingCompound: z.string().optional().nullable(),
})

type FormData = z.infer<typeof schema>

interface ChemicalInfoFormProps {
  chemicalInfo: ChemicalInfo | null
  categories: ChemicalCategory[]
  isEditing: boolean
  onSubmit: (data: UpdateChemicalInfoData) => Promise<void>
}

/**
 * Dumb component for Chemical Information form
 * Pure UI component, no state management
 * Receives all data and handlers via props
 */
export const ChemicalInfoForm = forwardRef<HTMLFormElement, ChemicalInfoFormProps>(
  function ChemicalInfoForm(
    { chemicalInfo, categories, isEditing, onSubmit }: ChemicalInfoFormProps,
    ref
  ) {
  const form = useForm<FormData>({
    resolver: zodResolver(schema),
    defaultValues: {
      chemicalCategoryId: chemicalInfo?.chemicalCategoryId || "",
      chemicalCategoryComposition: chemicalInfo?.chemicalCategoryComposition || "",
      detailsOfOrigins: chemicalInfo?.detailsOfOrigins || "",
      manufacturingProcess: chemicalInfo?.manufacturingProcess || "",
      startingCompound: chemicalInfo?.startingCompound || "",
    },
  })

  // Update form values when chemicalInfo changes
  React.useEffect(() => {
    if (chemicalInfo) {
      form.reset({
        chemicalCategoryId: chemicalInfo.chemicalCategoryId || "",
        chemicalCategoryComposition: chemicalInfo.chemicalCategoryComposition || "",
        detailsOfOrigins: chemicalInfo.detailsOfOrigins || "",
        manufacturingProcess: chemicalInfo.manufacturingProcess || "",
        startingCompound: chemicalInfo.startingCompound || "",
      })
    }
  }, [chemicalInfo, form])

  const handleFormSubmit = async (values: FormData) => {
    await onSubmit(values)
  }

  // Helper to get category name by ID
  const getCategoryName = (categoryId: string | null | undefined): string => {
    if (!categoryId) return "Not specified"
    const category = categories.find((cat) => cat.id === categoryId)
    return category?.name || "Not specified"
  }

  return (
    <Form {...form}>
      <form ref={ref} onSubmit={form.handleSubmit(handleFormSubmit)} className="space-y-4">
        {/* Chemical Category */}
        <FormField
          control={form.control}
          name="chemicalCategoryId"
          render={({ field }) => (
            <FormItem>
              <div
                className={`rounded-md border border-slate-200/60 bg-slate-50/50 p-3 ${
                  isEditing ? "hover:bg-slate-100/50 transition-colors" : ""
                }`}
              >
                <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                  Chemical Category
                </FormLabel>
                {isEditing ? (
                  <FormControl>
                    <div className="mt-2">
                      <Combobox
                        value={field.value || ""}
                        onValueChange={field.onChange}
                        options={categories.map((cat) => ({
                          label: cat.name,
                          value: cat.id,
                          active: cat.active,
                        }))}
                        placeholder="Select chemical category"
                        emptyText="No categories found"
                      />
                    </div>
                  </FormControl>
                ) : (
                  <p className="mt-2 text-sm font-semibold text-slate-900">
                    {getCategoryName(field.value)}
                  </p>
                )}
              </div>
              <FormMessage />
            </FormItem>
          )}
        />

        {/* Chemical Category Composition */}
        <FormField
          control={form.control}
          name="chemicalCategoryComposition"
          render={({ field }) => (
            <FormItem>
              <div
                className={`rounded-md border border-slate-200/60 bg-slate-50/50 p-3 ${
                  isEditing ? "hover:bg-slate-100/50 transition-colors" : ""
                }`}
              >
                <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                  Chemical Category Composition
                </FormLabel>
                {isEditing ? (
                  <FormControl>
                    <div className="mt-2">
                      <Textarea
                        {...field}
                        value={field.value || ""}
                        placeholder="Describe the chemical category composition..."
                        rows={4}
                        className="resize-none"
                      />
                    </div>
                  </FormControl>
                ) : (
                  <p className="mt-2 text-sm text-slate-600 whitespace-pre-wrap">
                    {field.value || "Not specified"}
                  </p>
                )}
              </div>
              <FormMessage />
            </FormItem>
          )}
        />

        {/* Details of Origins */}
        <FormField
          control={form.control}
          name="detailsOfOrigins"
          render={({ field }) => (
            <FormItem>
              <div
                className={`rounded-md border border-slate-200/60 bg-slate-50/50 p-3 ${
                  isEditing ? "hover:bg-slate-100/50 transition-colors" : ""
                }`}
              >
                <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                  Details of Origins
                </FormLabel>
                {isEditing ? (
                  <FormControl>
                    <div className="mt-2">
                      <Textarea
                        {...field}
                        value={field.value || ""}
                        placeholder="Describe the nature or specifics of the origins..."
                        rows={4}
                        className="resize-none"
                      />
                    </div>
                  </FormControl>
                ) : (
                  <p className="mt-2 text-sm text-slate-600 whitespace-pre-wrap">
                    {field.value || "Not specified"}
                  </p>
                )}
              </div>
              <FormMessage />
            </FormItem>
          )}
        />

        {/* Manufacturing Process & Starting Compound - Nested Tabs */}
        <div
          className={`rounded-md border border-slate-200/60 bg-slate-50/50 p-3 ${
            isEditing ? "hover:bg-slate-100/50 transition-colors" : ""
          }`}
        >
          <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
            Manufacturing Process & Starting Compound
          </FormLabel>
          <div className="mt-2">
            <Tabs defaultValue="process" className="w-full">
              <TabsList className="grid w-full grid-cols-2">
                <TabsTrigger value="process">Manufacturing Process</TabsTrigger>
                <TabsTrigger value="compound">Starting Compound</TabsTrigger>
              </TabsList>

              <TabsContent value="process" className="mt-4">
                <FormField
                  control={form.control}
                  name="manufacturingProcess"
                  render={({ field }) => (
                    <FormItem>
                      {isEditing ? (
                        <FormControl>
                          <Textarea
                            {...field}
                            value={field.value || ""}
                            placeholder="Describe the manufacturing process..."
                            rows={6}
                            className="resize-none"
                          />
                        </FormControl>
                      ) : (
                        <p className="text-sm text-slate-600 whitespace-pre-wrap min-h-[100px]">
                          {field.value || "Not specified"}
                        </p>
                      )}
                      <FormMessage />
                    </FormItem>
                  )}
                />
              </TabsContent>

              <TabsContent value="compound" className="mt-4">
                <FormField
                  control={form.control}
                  name="startingCompound"
                  render={({ field }) => (
                    <FormItem>
                      {isEditing ? (
                        <FormControl>
                          <Textarea
                            {...field}
                            value={field.value || ""}
                            placeholder="Describe the starting compound(s)..."
                            rows={6}
                            className="resize-none"
                          />
                        </FormControl>
                      ) : (
                        <p className="text-sm text-slate-600 whitespace-pre-wrap min-h-[100px]">
                          {field.value || "Not specified"}
                        </p>
                      )}
                      <FormMessage />
                    </FormItem>
                  )}
                />
              </TabsContent>
            </Tabs>
          </div>
        </div>
      </form>
    </Form>
  )
}
)
