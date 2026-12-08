"use client"

import * as React from "react"
import { UseFormReturn } from "react-hook-form"
import * as z from "zod"

import { Checkbox } from "@/shared/ui/checkbox"
import { Form, FormControl, FormDescription, FormField, FormItem, FormLabel, FormMessage } from "@/shared/ui/form"
import { Separator } from "@/shared/ui/separator"
import { Textarea } from "@/shared/ui/textarea"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"
import type { RawMaterialTestingStatusResponse } from "@/domains/raw-materials/api/animal-testing-declaration"

export const formSchema = z.object({
  noAnimalTestingAfterMarch2009: z.boolean(),
  comment: z.string().max(2000, "Comment must not exceed 2000 characters").nullable().optional(),
})

export type FormData = z.infer<typeof formSchema>

interface AnimalTestingDeclarationFormProps {
  isEditing: boolean
  exists: boolean
  declaration: RawMaterialTestingStatusResponse | null
  form: UseFormReturn<FormData>
  onSubmit: (data: FormData) => Promise<void>
}

export function AnimalTestingDeclarationForm({
  isEditing,
  exists,
  declaration,
  form,
  onSubmit,
}: AnimalTestingDeclarationFormProps) {
  if (!isEditing) {
    return (
      <div className="space-y-6">
        <div className="space-y-4">
          <div>
            <div className="text-sm font-medium text-slate-700 mb-2">
              No Animal Testing After March 2009
            </div>
            <div className="flex items-center gap-2">
              {declaration?.noAnimalTestingAfterMarch2009 ? (
                <div className="flex items-center gap-2 text-sm">
                  <div className="h-5 w-5 rounded border-2 border-green-600 bg-green-50 flex items-center justify-center">
                    <svg
                      className="h-3 w-3 text-green-600"
                      fill="none"
                      strokeLinecap="round"
                      strokeLinejoin="round"
                      strokeWidth="2"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                    >
                      <path d="M5 13l4 4L19 7" />
                    </svg>
                  </div>
                  <span className="text-green-700 font-medium">
                    No animal testing performed after March 2009
                  </span>
                </div>
              ) : (
                <div className="flex items-center gap-2 text-sm">
                  <div className="h-5 w-5 rounded border-2 border-slate-300 bg-slate-50" />
                  <span className="text-slate-600">
                    Animal testing may have been performed after March 2009 or information is missing
                  </span>
                </div>
              )}
            </div>
          </div>

          <div>
            <div className="text-sm font-medium text-slate-700 mb-2">Comment</div>
            <div className="text-sm text-slate-600 whitespace-pre-wrap">
              {declaration?.comment || <span className="text-slate-400 italic">No comment provided</span>}
            </div>
          </div>
        </div>


        {/* Audit Trail */}
        {(declaration?.createdDate || declaration?.createdBy || declaration?.modifiedDate || declaration?.modifiedBy) && (
          <>
            <Separator />
            <div className="flex justify-end">
              <AuditInfoPopover
                createdAt={declaration?.createdDate}
                createdBy={declaration?.createdBy}
                modifiedAt={declaration?.modifiedDate}
                modifiedBy={declaration?.modifiedBy}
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
      <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-6">
        <FormField
          control={form.control}
          name="noAnimalTestingAfterMarch2009"
          render={({ field }) => (
            <FormItem className="flex flex-row items-start space-x-3 space-y-0 rounded-md border p-4">
              <FormControl>
                <Checkbox checked={field.value} onCheckedChange={field.onChange} />
              </FormControl>
              <div className="space-y-1 leading-none">
                <FormLabel>No animal testing performed after March 2009</FormLabel>
                <FormDescription>
                  Type: Boolean (checkbox). Checked = No animal testing performed after March 2009.
                  Unchecked = Animal testing may have been performed after March 2009 or information is missing.
                </FormDescription>
              </div>
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="comment"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Comment</FormLabel>
              <FormControl>
                <Textarea
                  {...field}
                  value={field.value || ""}
                  placeholder="Provide additional details about animal testing status, supplier declarations, certificates, or regulatory context..."
                  rows={8}
                  className="resize-y"
                />
              </FormControl>
              <FormDescription>
                Max 2000 characters. Include supplier declarations, certificate references, or
                regulatory context.
              </FormDescription>
              <FormMessage />
            </FormItem>
          )}
        />
      </form>
    </Form>
  )
}
