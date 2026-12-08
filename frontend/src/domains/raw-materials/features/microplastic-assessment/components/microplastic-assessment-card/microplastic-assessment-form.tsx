"use client"

import * as React from "react"
import { Check, ChevronsUpDown } from "lucide-react"
import { UseFormReturn } from "react-hook-form"
import * as z from "zod"

import { Button } from "@/shared/ui/button"
import { Command, CommandEmpty, CommandGroup, CommandInput, CommandItem, CommandList } from "@/shared/ui/command"
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/shared/ui/form"
import { Popover, PopoverContent, PopoverTrigger } from "@/shared/ui/popover"
import { Separator } from "@/shared/ui/separator"
import { Textarea } from "@/shared/ui/textarea"
import { cn } from "@/shared/lib/utils"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"
import { EmptyStateSimple } from "@/shared/components/states"
import type { RawMaterialSpmStatusResponse, SpmStatusResponse } from "@/domains/raw-materials/api/microplastic-assessment"

export const formSchema = z.object({
  spmStatusId: z.string().min(1, "SPM Status is required"),
  statusJustification: z.string().max(1000, "Justification must not exceed 1000 characters").nullable().optional(),
  assessmentMethod: z.string().max(500, "Assessment method must not exceed 500 characters").nullable().optional(),
  results: z.string().max(5000, "Results must not exceed 5000 characters").nullable().optional(),
})

export type FormData = z.infer<typeof formSchema>

interface MicroplasticAssessmentFormProps {
  isEditing: boolean
  exists: boolean
  assessment: RawMaterialSpmStatusResponse | null
  spmStatuses: SpmStatusResponse[]
  form: UseFormReturn<FormData>
  onSubmit: (data: FormData) => Promise<void>
  open: boolean
  setOpen: (open: boolean) => void
}

export function MicroplasticAssessmentForm({
  isEditing,
  exists,
  assessment,
  spmStatuses,
  form,
  onSubmit,
  open,
  setOpen,
}: MicroplasticAssessmentFormProps) {
  if (!isEditing) {
    return (
      <div className="space-y-6">
        <div className="space-y-4">
          <div>
            <div className="text-sm font-medium text-slate-700 mb-2">SPM Status</div>
            <div className="text-sm text-slate-900 font-medium">
              {assessment?.spmStatusResponse?.statusValue || (
                <span className="text-slate-400 italic">Not set</span>
              )}
            </div>
          </div>

          <div>
            <div className="text-sm font-medium text-slate-700 mb-2">SPM Status Justification</div>
            <div className="text-sm text-slate-600 whitespace-pre-wrap">
              {assessment?.statusJustification || (
                <span className="text-slate-400 italic">No justification provided</span>
              )}
            </div>
          </div>

          <div>
            <div className="text-sm font-medium text-slate-700 mb-2">Assessment Method</div>
            <div className="text-sm text-slate-600 whitespace-pre-wrap">
              {assessment?.assessmentMethod || (
                <span className="text-slate-400 italic">No assessment method provided</span>
              )}
            </div>
          </div>

          <div>
            <div className="text-sm font-medium text-slate-700 mb-2">Results</div>
            <div className="text-sm text-slate-600 whitespace-pre-wrap">
              {assessment?.results || <span className="text-slate-400 italic">No results provided</span>}
            </div>
          </div>
        </div>

        {!exists && (
          <EmptyStateSimple message="No microplastic assessment has been created yet. Click Edit to add one." />
        )}

        {/* Audit Trail */}
        {(assessment?.createdDate || assessment?.createdBy || assessment?.modifiedDate || assessment?.modifiedBy) && (
          <>
            <Separator />
            <div className="flex justify-end">
              <AuditInfoPopover
                createdAt={assessment?.createdDate}
                createdBy={assessment?.createdBy}
                modifiedAt={assessment?.modifiedDate}
                modifiedBy={assessment?.modifiedBy}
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
          name="spmStatusId"
          render={({ field }) => (
            <FormItem className="flex flex-col">
              <FormLabel>
                SPM Status <span className="text-red-500">*</span>
              </FormLabel>
              <Popover open={open} onOpenChange={setOpen}>
                <PopoverTrigger asChild>
                  <FormControl>
                    <Button
                      variant="outline"
                      role="combobox"
                      aria-expanded={open}
                      className={cn(
                        "w-full justify-between",
                        !field.value && "text-muted-foreground"
                      )}
                    >
                      {field.value
                        ? spmStatuses.find((status) => status.id === field.value)?.statusValue
                        : "Select SPM status..."}
                      <ChevronsUpDown className="ml-2 h-4 w-4 shrink-0 opacity-50" />
                    </Button>
                  </FormControl>
                </PopoverTrigger>
                <PopoverContent className="w-full p-0">
                  <Command>
                    <CommandInput placeholder="Search SPM status..." />
                    <CommandList>
                      <CommandEmpty>No SPM status found.</CommandEmpty>
                      <CommandGroup>
                        {spmStatuses.map((status) => (
                          <CommandItem
                            key={status.id}
                            value={status.statusValue}
                            disabled={status.active === false}
                            className={cn(status.active === false && "opacity-50 cursor-not-allowed")}
                            onSelect={() => {
                              form.setValue("spmStatusId", status.id)
                              setOpen(false)
                            }}
                          >
                            <Check
                              className={cn(
                                "mr-2 h-4 w-4",
                                status.id === field.value ? "opacity-100" : "opacity-0"
                              )}
                            />
                            {status.statusValue}
                          </CommandItem>
                        ))}
                      </CommandGroup>
                    </CommandList>
                  </Command>
                </PopoverContent>
              </Popover>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="statusJustification"
          render={({ field }) => (
            <FormItem>
              <FormLabel>SPM Status Justification</FormLabel>
              <FormControl>
                <Textarea
                  {...field}
                  value={field.value || ""}
                  placeholder="Explain why this status has been assigned to this raw material..."
                  rows={4}
                  className="resize-y"
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="assessmentMethod"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Assessment Method</FormLabel>
              <FormControl>
                <Textarea
                  {...field}
                  value={field.value || ""}
                  placeholder="Describe the methodology used to evaluate microplastic content (e.g., spectroscopy, filtration tests, supplier documentation)..."
                  rows={4}
                  className="resize-y"
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="results"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Results</FormLabel>
              <FormControl>
                <Textarea
                  {...field}
                  value={field.value || ""}
                  placeholder="Summarize test results, analytical conclusions, quantitative data, or observations regarding microplastic content..."
                  rows={8}
                  className="resize-y"
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
      </form>
    </Form>
  )
}
