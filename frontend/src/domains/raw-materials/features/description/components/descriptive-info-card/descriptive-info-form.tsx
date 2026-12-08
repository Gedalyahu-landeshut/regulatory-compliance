"use client"

import React from "react"
import { UseFormReturn } from "react-hook-form"
import { Save, X, Calendar as CalendarIcon, Loader2 } from "lucide-react"
import { format } from "date-fns"

import { Button } from "@/shared/ui/button"
import { Separator } from "@/shared/ui/separator"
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
import { MultiSelect, type MultiSelectOption } from "@/shared/ui/multi-select"
import { Popover, PopoverContent, PopoverTrigger } from "@/shared/ui/popover"
import { Calendar } from "@/shared/ui/calendar"
import { cn } from "@/shared/lib/utils"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"
import type { ProductType } from "@/domains/raw-materials/api/product-types"
import type { PropertyDefinition } from "@/domains/raw-materials/api/property-definitions"

interface DescriptiveInfoFormValues {
  description?: string | null
  launchDate?: string | null
  productTypeId?: string | null
}

interface DescriptiveInfoFormProps {
  form: UseFormReturn<DescriptiveInfoFormValues>
  isEditing: boolean
  isSubmitting: boolean
  mounted: boolean
  exists: boolean
  createdDate?: string | null
  createdBy?: string | null
  modifiedDate?: string | null
  modifiedBy?: string | null
  productTypes: ProductType[]
  loadingProductTypes: boolean
  date?: Date
  onDateSelect: (date: Date | undefined) => void
  onSave: (data: DescriptiveInfoFormValues) => Promise<void>
  onCancel: () => void
  // Properties fields
  propertyDefinitions?: PropertyDefinition[]
  selectedPropertyIds?: string[]
  loadingProperties?: boolean
  onPropertiesChange?: (propertyIds: string[]) => void
}

/**
 * DescriptiveInfoForm Component (Dumb Component)
 *
 * Pure presentation component that renders the descriptive information form.
 * All business logic and state management is handled by the parent component.
 */
export function DescriptiveInfoForm({
  form,
  isEditing,
  isSubmitting,
  mounted,
  exists,
  createdDate,
  createdBy,
  modifiedDate,
  modifiedBy,
  productTypes,
  loadingProductTypes,
  date,
  onDateSelect,
  onSave,
  onCancel,
  propertyDefinitions = [],
  selectedPropertyIds = [],
  loadingProperties = false,
  onPropertiesChange,
}: DescriptiveInfoFormProps) {
  if (!mounted) {
    return <div className="text-sm text-muted-foreground">Loading...</div>
  }

  return (
    <Form {...form}>
      <form onSubmit={form.handleSubmit(onSave)} className="space-y-6">
        {/* Show message if no description exists yet */}
        {!exists && !isEditing ? (
          <div className="text-center py-8 text-slate-500">
            <p className="mb-4">No descriptive information has been created yet.</p>
          </div>
        ) : (
          <>
            {/* Description Field */}
            <FormField
              control={form.control}
              name="description"
              render={({ field }) => (
                <FormItem>
                  <div
                    className={`rounded-md border border-slate-200/60 bg-slate-50/50 p-3 ${isEditing ? "hover:bg-slate-100/50 transition-colors" : ""
                      }`}
                  >
                    <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                      Description
                    </FormLabel>
                    {isEditing ? (
                      <FormControl>
                        <div className="mt-2">
                          <Textarea
                            {...field}
                            value={field.value || ""}
                            placeholder="Enter detailed description of the raw material..."
                            rows={6}
                            className="resize-none"
                            disabled={isSubmitting}
                          />
                        </div>
                      </FormControl>
                    ) : (
                      <p className="mt-2 text-sm text-slate-600 whitespace-pre-wrap">
                        {field.value || "No description provided"}
                      </p>
                    )}
                  </div>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Launch Date & Product Type (2-column grid) */}
            <div className="grid gap-3 md:grid-cols-2">
              {/* Launch Date */}
              <FormField
                control={form.control}
                name="launchDate"
                render={({ field }) => (
                  <FormItem className="flex flex-col">
                    <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
                      <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                        Launch Date
                      </FormLabel>
                      {isEditing ? (
                        <FormControl>
                          <div className="mt-2">
                            <Popover>
                              <PopoverTrigger asChild>
                                <Button
                                  variant="outline"
                                  className={cn(
                                    "w-full pl-3 text-left font-normal",
                                    !date && "text-muted-foreground"
                                  )}
                                  disabled={isSubmitting}
                                >
                                  {date ? format(date, "MMMM yyyy") : <span>Pick a month</span>}
                                  <CalendarIcon className="ml-auto h-4 w-4 opacity-50" />
                                </Button>
                              </PopoverTrigger>
                              <PopoverContent className="w-auto p-0" align="start">
                                <Calendar
                                  mode="single"
                                  selected={date}
                                  onSelect={onDateSelect}
                                  disabled={(date) =>
                                    date > new Date() || date < new Date("1900-01-01")
                                  }
                                  initialFocus
                                />
                              </PopoverContent>
                            </Popover>
                          </div>
                        </FormControl>
                      ) : (
                        <p className="mt-2 text-sm font-semibold text-slate-900">
                          {field.value
                            ? format(new Date(field.value + "T00:00:00"), "MMMM yyyy")
                            : "Not specified"}
                        </p>
                      )}
                    </div>
                    <FormMessage />
                  </FormItem>
                )}
              />

              {/* Product Type */}
              <FormField
                control={form.control}
                name="productTypeId"
                render={({ field }) => (
                  <FormItem>
                    <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
                      <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                        Product Type
                      </FormLabel>
                      {isEditing ? (
                        <FormControl>
                          <div className="mt-2">
                            <Combobox
                              options={productTypes.map((pt) => ({
                                label: pt.name,
                                value: pt.id,
                                active: pt.active,
                              }))}
                              value={field.value || ""}
                              onValueChange={field.onChange}
                              placeholder={loadingProductTypes ? "Loading..." : "Select product type..."}
                              searchPlaceholder="Search product types..."
                              emptyText="No product type found"
                              disabled={loadingProductTypes || isSubmitting}
                            />
                          </div>
                        </FormControl>
                      ) : (
                        <p className="mt-2 text-sm font-semibold text-slate-900">
                          {productTypes.find((t) => t.id === field.value)?.name ||
                            "Not specified"}
                        </p>
                      )}
                    </div>
                    <FormMessage />
                  </FormItem>
                )}
              />
            </div>

            {/* Properties Section */}
            <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
              <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                Properties
              </FormLabel>

              {isEditing ? (
                <div className="mt-2">
                  <MultiSelect
                    options={propertyDefinitions.map((prop) => ({
                      value: prop.id,
                      label: prop.name,
                      active: prop.active,
                    }))}
                    selected={selectedPropertyIds}
                    onChange={(values) => onPropertiesChange?.(values)}
                    placeholder="Select properties..."
                    searchPlaceholder="Search properties..."
                    emptyText="No properties found"
                    disabled={isSubmitting || loadingProperties}
                  />
                </div>
              ) : (
                <div className="mt-2">
                  {selectedPropertyIds.length === 0 ? (
                    <p className="text-sm text-muted-foreground">No properties selected</p>
                  ) : (
                    <p className="text-sm text-slate-900">
                      {propertyDefinitions
                        .filter((prop) => selectedPropertyIds.includes(prop.id))
                        .map((prop) => prop.name)
                        .join(", ")}
                    </p>
                  )}
                </div>
              )}
            </div>
          </>
        )}

        {/* Action Buttons (only show in edit mode) */}
        {isEditing && (
          <>
            <Separator />
            <div className="flex items-center justify-end gap-2">
              <Button
                type="button"
                variant="outline"
                onClick={onCancel}
                disabled={isSubmitting}
                className="gap-2"
              >
                <X className="h-4 w-4" />
                Cancel
              </Button>
              <Button type="submit" disabled={isSubmitting} className="gap-2">
                {isSubmitting ? (
                  <Loader2 className="h-4 w-4 animate-spin" />
                ) : (
                  <Save className="h-4 w-4" />
                )}
                {isSubmitting ? "Saving..." : exists ? "Update Description" : "Create Description"}
              </Button>
            </div>
          </>
        )}

        {/* Audit Trail (only show when NOT editing) */}
        {!isEditing && (createdDate || createdBy || modifiedDate || modifiedBy) && (
          <>
            <Separator />
            <div className="flex justify-end">
              <AuditInfoPopover
                createdAt={createdDate}
                createdBy={createdBy}
                modifiedAt={modifiedDate}
                modifiedBy={modifiedBy}
                align="end"
              />
            </div>
          </>
        )}
      </form>
    </Form>
  )
}
