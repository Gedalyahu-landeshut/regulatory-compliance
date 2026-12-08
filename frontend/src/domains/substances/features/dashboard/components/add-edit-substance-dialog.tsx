"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"

import type { Substance } from "@/domains/substances/types"
import type { CreateSubstanceRequest } from "@/domains/substances/api/substances"
import { Button } from "@/shared/ui/button"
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
  FormDescription,
} from "@/shared/ui/form"
import { Checkbox } from "@/shared/ui/checkbox"
import { InciSelector } from "@/domains/inci/components"
import { Textarea } from "@/shared/ui/textarea"

const substanceSchema = z.object({
  euName: z.string().min(1, "EU INCI is required"),
  usName: z.string().min(1, "US INCI is required"),
  allergens26: z.boolean(),
  primaryFunctionId: z.string().optional(),
  inventoryIds: z.array(z.string()).optional(),
  regulatoryNotes: z.string().optional(),
})

type SubstanceFormValues = z.infer<typeof substanceSchema>

interface AddEditSubstanceDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  editingSubstance: Substance | null
  mode: "add" | "edit"
  onSubmit: (data: CreateSubstanceRequest) => Promise<void>
  isSubmitting: boolean
}

/**
 * Get form default values based on mode and editing substance
 */
function getFormDefaults(editingSubstance: Substance | null, mode: "add" | "edit"): SubstanceFormValues {
  if (editingSubstance && mode === "edit") {
    return {
      euName: editingSubstance.euName,
      usName: editingSubstance.usName,
      allergens26: editingSubstance.allergens26 || false,
      primaryFunctionId: "",
      inventoryIds: [],
      regulatoryNotes: "",
    }
  }
  return {
    euName: "",
    usName: "",
    allergens26: false,
    primaryFunctionId: "",
    inventoryIds: [],
    regulatoryNotes: "",
  }
}

export function AddEditSubstanceDialog({
  open,
  onOpenChange,
  editingSubstance,
  mode,
  onSubmit,
  isSubmitting,
}: AddEditSubstanceDialogProps) {
  // Track previous open state to detect dialog opening (Pattern: Ref for transition detection)
  const prevOpenRef = React.useRef(open)

  const form = useForm<SubstanceFormValues>({
    resolver: zodResolver(substanceSchema),
    defaultValues: getFormDefaults(editingSubstance, mode),
  })

  // Reset form when dialog opens (detect open transition)
  React.useEffect(() => {
    const wasOpen = prevOpenRef.current
    prevOpenRef.current = open

    // Only reset when transitioning from closed to open
    if (open && !wasOpen) {
      form.reset(getFormDefaults(editingSubstance, mode))
    }
  }, [open, editingSubstance, mode, form])

  const handleSubmit = async (data: SubstanceFormValues) => {
    await onSubmit(data)
    onOpenChange(false)
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-2xl">
        <DialogHeader>
          <DialogTitle>
            {mode === "edit" ? "Edit Substance" : "Add New Substance"}
          </DialogTitle>
          <DialogDescription>
            {mode === "edit"
              ? "Update the substance details"
              : "Add a new substance to the inventory"}
          </DialogDescription>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(handleSubmit)} className="space-y-4">
            {/* Row 1: EU Name and US Name (Required) */}
            <div className="grid gap-4 md:grid-cols-2">
              <FormField
                control={form.control}
                name="euName"
                render={({ field }) => (
                  <FormItem className="flex flex-col">
                    <FormLabel>EU INCI *</FormLabel>
                    <FormControl>
                      <InciSelector
                        value={field.value}
                        onValueChange={field.onChange}
                        valueType="name"
                        placeholder="Select EU INCI..."
                        disabled={isSubmitting}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
              <FormField
                control={form.control}
                name="usName"
                render={({ field }) => (
                  <FormItem className="flex flex-col">
                    <FormLabel>US INCI *</FormLabel>
                    <FormControl>
                      <InciSelector
                        value={field.value}
                        onValueChange={field.onChange}
                        valueType="name"
                        placeholder="Select US INCI..."
                        disabled={isSubmitting}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
            </div>

            {/* Row 2: Allergens */}
            <FormField
              control={form.control}
              name="allergens26"
              render={({ field }) => (
                <FormItem className="flex items-center space-x-2">
                  <FormControl>
                    <Checkbox
                      checked={field.value}
                      onCheckedChange={field.onChange}
                      disabled={isSubmitting}
                    />
                  </FormControl>
                  <FormLabel className="font-medium cursor-pointer">
                    Contains 26 Allergens
                  </FormLabel>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Row 3: Regulatory Notes */}
            <FormField
              control={form.control}
              name="regulatoryNotes"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Regulatory Notes</FormLabel>
                  <FormControl>
                    <Textarea
                      {...field}
                      placeholder="Optional regulatory notes or comments"
                      disabled={isSubmitting}
                      className="min-h-[80px]"
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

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
                {isSubmitting
                  ? "Saving..."
                  : mode === "edit"
                  ? "Update Substance"
                  : "Create Substance"}
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
