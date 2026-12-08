"use client"

/**
 * Add/Edit Raw Material Form (Dumb Component)
 *
 * Pure presentation component that renders the raw material form.
 * All business logic and state management is handled by the parent component.
 *
 * @see CLAUDE.md: Card Components with Forms pattern
 */

import * as React from "react"
import { UseFormReturn } from "react-hook-form"
import { Sparkles, Loader2 } from "lucide-react"
import { Button } from "@/shared/ui/button"
import {
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import { Textarea } from "@/shared/ui/textarea"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import type { CreateRawMaterialFormData } from "@/domains/raw-materials/models"
import type { ProductType } from "@/domains/raw-materials/api/product-types"
import type { Site } from "@/domains/raw-materials/api/sites"
import type { InternalStatus } from "@/domains/raw-materials/api/internal-statuses"
import type { CompaniesResponse } from "@/domains/companies/types"
import { useCodeGeneration } from "@/domains/raw-materials/hooks/dashboard"
import { Combobox } from "@/shared/ui/combobox"

// ============================================================================
// Types
// ============================================================================

interface AddEditRawMaterialFormProps {
  /**
   * React Hook Form instance
   */
  form: UseFormReturn<CreateRawMaterialFormData>

  /**
   * Form mode (add or edit)
   */
  mode: "add" | "edit"

  /**
   * Whether form is currently submitting
   */
  isSubmitting: boolean

  /**
   * Product types for dropdown
   */
  productTypes: ProductType[]

  /**
   * Whether product types are loading
   */
  isLoadingProductTypes: boolean

  /**
   * Sites for dropdown (only in create mode)
   */
  sites?: Site[]

  /**
   * Manufacturers for dropdown (only in create mode)
   */
  manufacturers?: CompaniesResponse[]

  /**
   * Supplier companies for dropdown (only in create mode)
   */
  supplierCompanies?: CompaniesResponse[]

  /**
   * Internal statuses for dropdown (only in create mode)
   */
  internalStatuses?: InternalStatus[]

  /**
   * Whether sites/manufacturers/suppliers are loading (only in create mode)
   */
  isLoadingReferenceData?: boolean

  /**
   * Form submission handler
   */
  onSubmit: (values: CreateRawMaterialFormData) => Promise<void>

  /**
   * Cancel button handler
   */
  onCancel: () => void
}

// ============================================================================
// Component
// ============================================================================

/**
 * AddEditRawMaterialForm Component (Dumb)
 *
 * Renders the form UI for adding/editing raw materials.
 * Receives all data and handlers as props.
 */

export function AddEditRawMaterialForm({
  form,
  mode,
  isSubmitting,
  productTypes,
  isLoadingProductTypes,
  sites = [],
  manufacturers = [],
  supplierCompanies = [],
  internalStatuses = [],
  isLoadingReferenceData = false,
  onSubmit,
  onCancel,
}: AddEditRawMaterialFormProps) {
  const { isGenerating, generateCode } = useCodeGeneration()

  // Handle generate code preview
  const handleGenerateCodePreview = async () => {
    try {
      const generatedCode = await generateCode()
      form.setValue("rawMaterialCode", generatedCode)
    } catch {
      // Error is already handled by the hook (toast shown)
    }
  }

  return (
    <>
      <DialogHeader>
        <DialogTitle>
          {mode === "edit" ? "Edit Raw Material" : "Create New Raw Material"}
        </DialogTitle>
      </DialogHeader>

      <Form {...form}>
        <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4 py-4">
          {/* Commercial Name */}
          <FormField
            control={form.control}
            name="commercialName"
            render={({ field }) => (
              <FormItem>
                <FormLabel>
                  Commercial Name <span className="text-destructive">*</span>
                </FormLabel>
                <FormControl>
                  <Input
                    placeholder="Enter the commercial name..."
                    autoFocus
                    {...field}
                    disabled={isSubmitting}
                  />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />

          {/* Create-Only Fields */}
          {mode === "add" && (
            <>
              {/* Manufacturer (Full Width) */}
              <FormField
                control={form.control}
                name="manufacturerId"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Manufacturer</FormLabel>
                    <Select
                      onValueChange={field.onChange}
                      value={field.value}
                      disabled={isSubmitting || isLoadingReferenceData}
                    >
                      <FormControl>
                        <SelectTrigger>
                          <SelectValue placeholder="Select a manufacturer" />
                        </SelectTrigger>
                      </FormControl>
                      <SelectContent>
                        {manufacturers.map((manufacturer) => (
                          <SelectItem key={manufacturer.id} value={manufacturer.id}>
                            {manufacturer.name}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    <FormMessage />
                  </FormItem>
                )}
              />

              {/* Row: Site and Supplier (Side by Side) */}
              <div className="grid grid-cols-2 gap-4">
                {/* Site */}
                <FormField
                  control={form.control}
                  name="siteId"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>Site</FormLabel>
                      <Select
                        onValueChange={field.onChange}
                        value={field.value || ""}
                        disabled={isSubmitting || isLoadingReferenceData}
                      >
                        <FormControl>
                          <SelectTrigger>
                            <SelectValue placeholder="Select a site" />
                          </SelectTrigger>
                        </FormControl>
                        <SelectContent>
                          {sites.map((site) => (
                            <SelectItem key={site.id} value={site.id} disabled={site.active === false}>
                              {site.name} ({site.code})
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                {/* Supplier (site-level) */}
                <FormField
                  control={form.control}
                  name="supplierCompanyId"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>Supplier</FormLabel>
                      <Select
                        onValueChange={field.onChange}
                        value={field.value}
                        disabled={isSubmitting || isLoadingReferenceData}
                      >
                        <FormControl>
                          <SelectTrigger>
                            <SelectValue placeholder="Select a supplier" />
                          </SelectTrigger>
                        </FormControl>
                        <SelectContent>
                          {supplierCompanies.map((supplier) => (
                            <SelectItem key={supplier.id} value={supplier.id}>
                              {supplier.name}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              </div>

              {/* Raw Material Code (conditional on Site selection) */}
              <FormField
                control={form.control}
                name="rawMaterialCode"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Raw Material Code</FormLabel>
                    <FormControl>
                      <div className="flex gap-2">
                        <Input
                          placeholder={form.watch("siteId") ? "e.g., SAMP-8156" : "Select a site first"}
                          {...field}
                          disabled={isSubmitting || !form.watch("siteId")}
                          className="flex-1"
                        />
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon"
                          className="h-10 w-10"
                          onClick={handleGenerateCodePreview}
                          disabled={isSubmitting || isGenerating || !form.watch("siteId")}
                          title="Generate sample code"
                        >
                          {isGenerating ? (
                            <Loader2 className="h-4 w-4 animate-spin" />
                          ) : (
                            <Sparkles className="h-4 w-4" />
                          )}
                          <span className="sr-only">Generate sample code</span>
                        </Button>
                      </div>
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

            </>
          )}

          {/* Description */}
          <FormField
            control={form.control}
            name="description"
            render={({ field }) => (
              <FormItem>
                <FormLabel>Description</FormLabel>
                <FormControl>
                  <Textarea
                    placeholder="Enter a detailed description..."
                    rows={3}
                    {...field}
                  />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />

          {/* Product Type & Internal Status (Side by Side) */}
          <div className="grid grid-cols-2 gap-4">
            {/* Product Type */}
            <FormField
              control={form.control}
              name="productTypeId"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Product Type</FormLabel>
                  <Select
                    onValueChange={field.onChange}
                    value={field.value}
                    disabled={isLoadingProductTypes}
                  >
                    <FormControl>
                      <SelectTrigger>
                        <SelectValue
                          placeholder={isLoadingProductTypes ? "Loading..." : "Select a product type..."}
                        />
                      </SelectTrigger>
                    </FormControl>
                    <SelectContent>
                      {productTypes.map((type) => (
                        <SelectItem key={type.id} value={type.id} disabled={type.active === false}>
                          {type.name}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Internal Status */}
            <FormField
              control={form.control}
              name="internalStatusId"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Internal Status</FormLabel>
                  <FormControl>
                    <Combobox
                      options={internalStatuses.map((status) => ({
                        label: status.code,
                        value: status.id,
                        active: status.active,
                      }))}
                      value={field.value || ""}
                      onValueChange={field.onChange}
                      placeholder={isLoadingReferenceData ? "Loading..." : "Select internal status..."}
                      searchPlaceholder="Search internal statuses..."
                      emptyText="No internal status found"
                      disabled={isLoadingReferenceData || isSubmitting}
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
          </div>

          {/* Dialog Footer */}
          <DialogFooter>
            <Button
              type="button"
              variant="outline"
              onClick={onCancel}
              disabled={isSubmitting}
            >
              Cancel
            </Button>
            <Button type="submit" disabled={isSubmitting || !form.formState.isValid}>
              {isSubmitting ? "Saving..." : mode === "edit" ? "Update" : "Create"}
            </Button>
          </DialogFooter>
        </form>
      </Form>
    </>
  )
}
