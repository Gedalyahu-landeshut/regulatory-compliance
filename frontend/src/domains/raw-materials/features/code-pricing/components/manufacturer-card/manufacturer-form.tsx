"use client"

import * as React from "react"
import { forwardRef, useEffect } from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import { Combobox } from "@/shared/ui/combobox"
import type { CompaniesResponse, SiteResponse } from "@/domains/companies/types"
import type { ManufacturerAssignment, SaveManufacturerRequest } from "@/domains/raw-materials/api/manufacturer"

// ============================================================================
// Validation Schema
// ============================================================================

const manufacturerSchema = z.object({
  manufacturerId: z.string().nullable(),
  manufacturerSiteId: z.string().nullable(),
})

type ManufacturerFormData = z.infer<typeof manufacturerSchema>

// ============================================================================
// Types
// ============================================================================

interface ManufacturerFormProps {
  isEditing: boolean
  isSubmitting: boolean
  assignment: ManufacturerAssignment | null
  manufacturers: CompaniesResponse[]
  sites: SiteResponse[]
  sitesLoading: boolean
  onSave: (data: SaveManufacturerRequest) => Promise<boolean>
  onManufacturerChange: (manufacturerId: string) => void
}

// ============================================================================
// Component
// ============================================================================

/**
 * Manufacturer Form (Dumb Component)
 *
 * Renders the manufacturer and manufacturer site select fields.
 * Uses label-based read mode as per CLAUDE.md pattern.
 * Manufacturer Site is a cascading select — disabled until a manufacturer is chosen.
 *
 * @see CLAUDE.md: Form Field Read Mode Pattern
 * @see CLAUDE.md: Card Components with Forms pattern
 */
export const ManufacturerForm = forwardRef<HTMLFormElement, ManufacturerFormProps>(
  function ManufacturerForm(
    {
      isEditing,
      isSubmitting,
      assignment,
      manufacturers,
      sites,
      sitesLoading,
      onSave,
      onManufacturerChange,
    },
    ref
  ) {
    const form = useForm<ManufacturerFormData>({
      resolver: zodResolver(manufacturerSchema),
      defaultValues: {
        manufacturerId: assignment?.manufacturerId ?? null,
        manufacturerSiteId: assignment?.manufacturerSiteId ?? null,
      },
    })

    // Sync form values when assignment changes (e.g., after fetch or save)
    useEffect(() => {
      form.reset({
        manufacturerId: assignment?.manufacturerId ?? null,
        manufacturerSiteId: assignment?.manufacturerSiteId ?? null,
      })
    }, [assignment, form])

    const watchedManufacturerId = form.watch("manufacturerId")

    // Build combobox options
    const manufacturerOptions = React.useMemo(
      () =>
        manufacturers.map((m) => ({
          value: m.id,
          label: m.name,
        })),
      [manufacturers]
    )

    const siteOptions = React.useMemo(
      () =>
        sites.map((s) => ({
          value: s.id,
          label: s.siteName ?? s.city,
        })),
      [sites]
    )

    // Helper: resolve manufacturer name from ID
    const getManufacturerName = (id: string | null | undefined): string => {
      if (!id) return "Not specified"
      return manufacturers.find((m) => m.id === id)?.name ?? "Not specified"
    }

    // Helper: resolve site name from ID
    const getSiteName = (id: string | null | undefined): string => {
      if (!id) return "Not specified"
      return sites.find((s) => s.id === id)?.siteName ?? sites.find((s) => s.id === id)?.city ?? "Not specified"
    }

    const handleSubmit = async (data: ManufacturerFormData) => {
      const success = await onSave({
        manufacturerId: data.manufacturerId ?? null,
        manufacturerSiteId: data.manufacturerSiteId ?? null,
      })
      if (success) {
        form.reset(data)
      }
    }

    // ── View mode ──────────────────────────────────────────────────────────────
    if (!isEditing) {
      return (
        <div className="space-y-3">
          <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
            {/* Manufacturer Name - read */}
            <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
              <p className="text-xs font-medium uppercase tracking-wide text-slate-600">
                Manufacturer Name
              </p>
              <p className="mt-2 text-sm font-semibold text-slate-900">
                {getManufacturerName(assignment?.manufacturerId)}
              </p>
            </div>

            {/* Manufacturer Site - read */}
            <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
              <p className="text-xs font-medium uppercase tracking-wide text-slate-600">
                Manufacturer Site
              </p>
              <p className="mt-2 text-sm font-semibold text-slate-900">
                {getSiteName(assignment?.manufacturerSiteId)}
              </p>
            </div>
          </div>

        </div>
      )
    }

    // ── Edit mode ──────────────────────────────────────────────────────────────
    return (
      <Form {...form}>
        <form ref={ref} onSubmit={form.handleSubmit(handleSubmit)} className="space-y-4">
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            {/* Manufacturer Name */}
            <FormField
              control={form.control}
              name="manufacturerId"
              render={({ field }) => (
                <FormItem>
                  <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3 hover:bg-slate-100/50 transition-colors">
                    <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                      Manufacturer Name
                    </FormLabel>
                    <FormControl>
                      <div className="mt-2">
                        <Combobox
                          options={manufacturerOptions}
                          value={field.value ?? ""}
                          onValueChange={(val) => {
                            const newVal = val || null
                            field.onChange(newVal)
                            // Clear cascading site when manufacturer changes
                            form.setValue("manufacturerSiteId", null)
                            if (newVal) {
                              onManufacturerChange(newVal)
                            }
                          }}
                          placeholder="Select manufacturer..."
                          searchPlaceholder="Search manufacturers..."
                          emptyText="No manufacturers found."
                          disabled={isSubmitting}
                        />
                      </div>
                    </FormControl>
                    <FormMessage />
                  </div>
                </FormItem>
              )}
            />

            {/* Manufacturer Site (cascading) */}
            <FormField
              control={form.control}
              name="manufacturerSiteId"
              render={({ field }) => (
                <FormItem>
                  <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3 hover:bg-slate-100/50 transition-colors">
                    <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                      Manufacturer Site
                    </FormLabel>
                    <FormControl>
                      <div className="mt-2">
                        <Combobox
                          options={siteOptions}
                          value={field.value ?? ""}
                          onValueChange={(val) => field.onChange(val || null)}
                          placeholder={
                            !watchedManufacturerId
                              ? "Select a manufacturer first"
                              : sitesLoading
                                ? "Loading sites..."
                                : "Select site (optional)..."
                          }
                          searchPlaceholder="Search sites..."
                          emptyText="No sites available for this manufacturer."
                          disabled={isSubmitting || !watchedManufacturerId || sitesLoading}
                        />
                      </div>
                    </FormControl>
                    <FormMessage />
                  </div>
                </FormItem>
              )}
            />
          </div>
        </form>
      </Form>
    )
  }
)
