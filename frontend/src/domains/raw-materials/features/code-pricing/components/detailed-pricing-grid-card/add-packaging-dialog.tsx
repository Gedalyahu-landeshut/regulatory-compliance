"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogFooter,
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
import type { PackagingTypeResponse } from "@/domains/raw-materials/api/packaging-types"
import type { Packaging, CreatePackagingInput } from "@/domains/raw-materials/api/price-brackets"

// ============================================================================
// Schema
// ============================================================================

/**
 * The pack-size unit is deliberately absent: a packaging inherits the unit from its parent
 * offer's price unit, so it is displayed rather than chosen. See `packSizeUnitId` in
 * `handleSubmit`, which reads it from the `offerPriceUnit` prop.
 */
const schema = z.object({
  packagingTypeId: z.string().min(1, "Packaging type is required"),
  packSize: z.string().min(1, "Pack size is required"),
})

type FormValues = z.infer<typeof schema>

// ============================================================================
// Component
// ============================================================================

interface AddPackagingDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  packagingTypes: PackagingTypeResponse[]
  /**
   * The parent offer's price unit, inherited as the pack-size unit. Rendered read-only —
   * a packaging is always sized in the unit its offer is priced in.
   */
  offerPriceUnitId: string
  offerPriceUnitCode: string | null
  /** The row being edited, or `undefined` to create a new packaging. */
  packaging?: Packaging
  onSubmit: (input: CreatePackagingInput) => Promise<void>
}

export function AddPackagingDialog({
  open,
  onOpenChange,
  packagingTypes,
  offerPriceUnitId,
  offerPriceUnitCode,
  packaging,
  onSubmit,
}: AddPackagingDialogProps) {
  const [saving, setSaving] = React.useState(false)
  const isEditing = !!packaging

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      packagingTypeId: packaging?.packagingTypeId ?? "",
      packSize: packaging?.packSize != null ? String(packaging.packSize) : "",
    },
  })

  React.useEffect(() => {
    if (open) {
      form.reset({
        packagingTypeId: packaging?.packagingTypeId ?? "",
        packSize: packaging?.packSize != null ? String(packaging.packSize) : "",
      })
    }
  }, [open, packaging, form])

  const handleSubmit = async (values: FormValues) => {
    setSaving(true)
    try {
      await onSubmit({
        packagingTypeId: values.packagingTypeId,
        packSize: Number(values.packSize),
        // Inherited from the offer, never chosen by the user.
        packSizeUnitId: offerPriceUnitId,
      })
      onOpenChange(false)
    } finally {
      setSaving(false)
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-md">
        <DialogHeader>
          <DialogTitle>{isEditing ? "Edit Packaging" : "Add Packaging"}</DialogTitle>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(handleSubmit)} className="space-y-4">
            {/* Packaging type */}
            <FormField
              control={form.control}
              name="packagingTypeId"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Packaging type</FormLabel>
                  <Select value={field.value} onValueChange={field.onChange}>
                    <FormControl>
                      <SelectTrigger>
                        <SelectValue placeholder="Select type…" />
                      </SelectTrigger>
                    </FormControl>
                    <SelectContent>
                      {packagingTypes.map((pt) => (
                        <SelectItem key={pt.id} value={pt.id} disabled={!pt.active}>
                          {pt.label}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Pack size + unit side by side */}
            <div className="grid grid-cols-2 gap-3">
              <FormField
                control={form.control}
                name="packSize"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Pack size</FormLabel>
                    <FormControl>
                      <Input
                        type="number"
                        step="0.0001"
                        placeholder="e.g. 25"
                        {...field}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              {/* Inherited from the offer's price unit — display only, never an input. */}
              <FormItem>
                <FormLabel>Unit</FormLabel>
                <div className="mt-2 flex h-9 items-center rounded-md border border-slate-200/60 bg-slate-50/50 px-3 text-sm font-semibold text-slate-900">
                  {offerPriceUnitCode ?? "—"}
                </div>
                <p className="text-xs text-slate-500">Inherited from the offer.</p>
              </FormItem>
            </div>

            <DialogFooter>
              <Button
                type="button"
                variant="outline"
                onClick={() => onOpenChange(false)}
                disabled={saving}
              >
                Cancel
              </Button>
              <Button type="submit" disabled={saving}>
                {saving ? "Saving…" : isEditing ? "Save" : "Add"}
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
