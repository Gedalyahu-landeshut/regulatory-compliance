"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { z } from "zod"

import {
  Dialog,
  DialogContent,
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
import { Button } from "@/shared/ui/button"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"

import { useSitesReference, useSuppliersReference } from "@/domains/raw-materials/hooks/code-pricing"
import type {
  AlternativeSupplierResponse,
  CreateAlternativeSupplierRequest,
  UpdateAlternativeSupplierRequest,
} from "@/domains/raw-materials/api/alternative-suppliers"

// ============================================================================
// Schema
// ============================================================================

const supplierFormSchema = z.object({
  siteId: z.string().min(1, "Site is required"),
  supplierId: z.string().min(1, "Supplier is required"),
  tradeName: z.string().min(1, "Trade name is required").max(100),
  supplierCode: z.string().max(50).optional(),
  moq: z.union([z.number().min(0), z.nan()]).optional().nullable(),
  averagePrice: z.union([z.number().min(0), z.nan()]).optional().nullable(),
  leadTimeDays: z.union([z.number().int().min(0), z.nan()]).optional().nullable(),
  status: z.enum(["ACTIVE", "INACTIVE", "PENDING"]),
  csarCode: z.string().max(50).optional(),
  chinaManufacturer: z.boolean().optional(),
  chinaRmName: z.string().optional(),
})

type SupplierFormData = z.infer<typeof supplierFormSchema>

// ============================================================================
// Types
// ============================================================================

interface AddEditSupplierDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  supplier: AlternativeSupplierResponse | null
  onSubmit: (data: CreateAlternativeSupplierRequest | UpdateAlternativeSupplierRequest) => Promise<boolean>
  isSubmitting: boolean
  rawMaterialId: string
}

// ============================================================================
// Component
// ============================================================================

export function AddEditSupplierDialog({
  open,
  onOpenChange,
  supplier,
  onSubmit,
  isSubmitting,
}: AddEditSupplierDialogProps) {
  const isEditing = !!supplier
  const { sites } = useSitesReference()
  const { suppliers } = useSuppliersReference()

  const form = useForm<SupplierFormData>({
    resolver: zodResolver(supplierFormSchema),
    defaultValues: {
      siteId: "",
      supplierId: "",
      tradeName: "",
      supplierCode: "",
      moq: undefined,
      averagePrice: undefined,
      leadTimeDays: undefined,
      status: "ACTIVE",
      csarCode: "",
      chinaManufacturer: false,
      chinaRmName: "",
    },
  })

  // Reset form when dialog opens/closes or supplier changes
  React.useEffect(() => {
    if (open) {
      if (supplier) {
        form.reset({
          siteId: supplier.siteId,
          supplierId: supplier.supplierId,
          tradeName: supplier.tradeName,
          supplierCode: supplier.supplierCode || "",
          moq: supplier.moq,
          averagePrice: supplier.averagePrice,
          leadTimeDays: supplier.leadTimeDays,
          status: supplier.status,
          csarCode: supplier.csarCode || "",
          chinaManufacturer: supplier.chinaManufacturer || false,
          chinaRmName: supplier.chinaRmName || "",
        })
      } else {
        form.reset({
          siteId: "",
          supplierId: "",
          tradeName: "",
          supplierCode: "",
          moq: undefined,
          averagePrice: undefined,
          leadTimeDays: undefined,
          status: "ACTIVE",
          csarCode: "",
          chinaManufacturer: false,
          chinaRmName: "",
        })
      }
    }
  }, [open, supplier, form])

  const handleFormSubmit = async (data: SupplierFormData) => {
    // Clean up NaN and empty values
    const cleanNumber = (val: number | null | undefined): number | undefined => {
      if (val === null || val === undefined || Number.isNaN(val)) return undefined
      return val
    }

    const requestData = {
      ...data,
      moq: cleanNumber(data.moq),
      averagePrice: cleanNumber(data.averagePrice),
      leadTimeDays: cleanNumber(data.leadTimeDays),
      supplierCode: data.supplierCode || undefined,
      csarCode: data.csarCode || undefined,
      chinaRmName: data.chinaRmName || undefined,
    }
    await onSubmit(requestData)
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[600px]">
        <DialogHeader>
          <DialogTitle>
            {isEditing ? "Edit Alternative Supplier" : "Add Alternative Supplier"}
          </DialogTitle>
          <DialogDescription>
            {isEditing
              ? "Update the alternative supplier details"
              : "Add a new alternative supplier for this raw material"}
          </DialogDescription>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(handleFormSubmit)} className="space-y-4">
            <div className="grid grid-cols-2 gap-4">
              {/* Site */}
              <FormField
                control={form.control}
                name="siteId"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>
                      Site <span className="text-destructive">*</span>
                    </FormLabel>
                    <Select
                      onValueChange={field.onChange}
                      value={field.value}
                      disabled={isEditing}
                    >
                      <FormControl>
                        <SelectTrigger>
                          <SelectValue placeholder="Select site" />
                        </SelectTrigger>
                      </FormControl>
                      <SelectContent>
                        {sites.map((site) => (
                          <SelectItem key={site.id} value={site.id} disabled={site.active === false}>
                            {site.name}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    <FormMessage />
                  </FormItem>
                )}
              />

              {/* Supplier */}
              <FormField
                control={form.control}
                name="supplierId"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>
                      Supplier <span className="text-destructive">*</span>
                    </FormLabel>
                    <Select
                      onValueChange={field.onChange}
                      value={field.value}
                    >
                      <FormControl>
                        <SelectTrigger>
                          <SelectValue placeholder="Select supplier" />
                        </SelectTrigger>
                      </FormControl>
                      <SelectContent>
                        {suppliers.map((company) => (
                          <SelectItem key={company.id} value={company.id}>
                            {company.name}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    <FormMessage />
                  </FormItem>
                )}
              />
            </div>

            {/* Trade Name */}
            <FormField
              control={form.control}
              name="tradeName"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>
                    Trade Name <span className="text-destructive">*</span>
                  </FormLabel>
                  <FormControl>
                    <Input {...field} placeholder="Enter trade name" />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

            <div className="grid grid-cols-3 gap-4">
              {/* MOQ */}
              <FormField
                control={form.control}
                name="moq"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>MOQ</FormLabel>
                    <FormControl>
                      <Input
                        type="number"
                        step="0.01"
                        placeholder="Min order qty"
                        value={field.value ?? ""}
                        onChange={(e) => field.onChange(e.target.valueAsNumber)}
                        onBlur={field.onBlur}
                        name={field.name}
                        ref={field.ref}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              {/* Average Price */}
              <FormField
                control={form.control}
                name="averagePrice"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Price (EUR)</FormLabel>
                    <FormControl>
                      <Input
                        type="number"
                        step="0.01"
                        placeholder="Average price"
                        value={field.value ?? ""}
                        onChange={(e) => field.onChange(e.target.valueAsNumber)}
                        onBlur={field.onBlur}
                        name={field.name}
                        ref={field.ref}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              {/* Lead Time */}
              <FormField
                control={form.control}
                name="leadTimeDays"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Lead Time (days)</FormLabel>
                    <FormControl>
                      <Input
                        type="number"
                        step="1"
                        placeholder="Days"
                        value={field.value ?? ""}
                        onChange={(e) => field.onChange(e.target.valueAsNumber)}
                        onBlur={field.onBlur}
                        name={field.name}
                        ref={field.ref}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
            </div>

            <div className="grid grid-cols-2 gap-4">
              {/* Supplier Code */}
              <FormField
                control={form.control}
                name="supplierCode"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Supplier Code</FormLabel>
                    <FormControl>
                      <Input {...field} placeholder="Internal code" />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              {/* Status */}
              <FormField
                control={form.control}
                name="status"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Status</FormLabel>
                    <Select onValueChange={field.onChange} value={field.value}>
                      <FormControl>
                        <SelectTrigger>
                          <SelectValue placeholder="Select status" />
                        </SelectTrigger>
                      </FormControl>
                      <SelectContent>
                        <SelectItem value="ACTIVE">Active</SelectItem>
                        <SelectItem value="INACTIVE">Inactive</SelectItem>
                        <SelectItem value="PENDING">Pending</SelectItem>
                      </SelectContent>
                    </Select>
                    <FormMessage />
                  </FormItem>
                )}
              />
            </div>

            {/* China-specific fields */}
            <div className="grid grid-cols-2 gap-4">
              <FormField
                control={form.control}
                name="csarCode"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>CSAR Code</FormLabel>
                    <FormControl>
                      <Input {...field} placeholder="China CSAR code" />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              <FormField
                control={form.control}
                name="chinaRmName"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>China RM Name</FormLabel>
                    <FormControl>
                      <Input {...field} placeholder="China raw material name" />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
            </div>

            <DialogFooter>
              <Button
                type="button"
                variant="outline"
                onClick={() => onOpenChange(false)}
                disabled={isSubmitting}
              >
                Cancel
              </Button>
              <Button type="submit" disabled={isSubmitting}>
                {isSubmitting ? "Saving..." : isEditing ? "Update" : "Add"}
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
