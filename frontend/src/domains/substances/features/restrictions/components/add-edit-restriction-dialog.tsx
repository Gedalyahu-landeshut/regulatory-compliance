"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { CalendarIcon } from "lucide-react"
import { format } from "date-fns"
import * as z from "zod"

import type { RestrictionData } from "@/domains/substances/api/restrictions"
import { Button } from "@/shared/ui/button"
import { Separator } from "@/shared/ui/separator"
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
import { Input } from "@/shared/ui/input"
import { Textarea } from "@/shared/ui/textarea"
import { Combobox } from "@/shared/ui/combobox"
import { MultiCombobox } from "@/shared/ui/multi-combobox"
import { Popover, PopoverContent, PopoverTrigger } from "@/shared/ui/popover"
import { Calendar } from "@/shared/ui/calendar"
import { cn } from "@/shared/lib/utils"

const restrictionSchema = z.object({
  geographicArea: z.string().min(1, "Geographic area is required"),
  restrictionType: z.string().min(1, "Restriction type is required"),
  maxPercentage: z.string().optional(),
  applicationsAndUses: z.array(z.string()),
  applicationAndUseNotes: z.string().optional(),
  observations: z.string().optional(),
  internalComment: z.string().optional(),
  labelingRequirements: z.string().optional(),
  regulatoryReference: z.string().optional(),
  dateOfRevision: z.date().optional(),
})

type RestrictionFormValues = z.infer<typeof restrictionSchema>

interface AddEditRestrictionDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  editingRestriction: RestrictionData | null
  mode: "add" | "edit" | "duplicate"
  countries: Array<{ label: string; value: string }>
  restrictionTypes: Array<{ label: string; value: string }>
  applicationsAndUses: Array<{ label: string; value: string }>
  onSubmit: (data: RestrictionFormValues) => Promise<void>
  isSubmitting: boolean
}

export function AddEditRestrictionDialog({
  open,
  onOpenChange,
  editingRestriction,
  mode,
  countries,
  restrictionTypes,
  applicationsAndUses,
  onSubmit,
  isSubmitting,
}: AddEditRestrictionDialogProps) {
  const form = useForm<RestrictionFormValues>({
    resolver: zodResolver(restrictionSchema),
    defaultValues: {
      // Map backend field names to form field names
      geographicArea: editingRestriction?.country?.code || "",
      restrictionType: editingRestriction?.substanceRestrictionType || "",
      maxPercentage: editingRestriction?.maximumPercentage?.toString() || "",
      applicationsAndUses: editingRestriction?.applications?.map((app) => app.id) || [],
      applicationAndUseNotes: editingRestriction?.applicationAndUseNotes || "",
      observations: editingRestriction?.observations || "",
      internalComment: editingRestriction?.internalComment || "",
      labelingRequirements: editingRestriction?.labelingRequirements || "",
      regulatoryReference: editingRestriction?.regulatoryReference || "",
      dateOfRevision: editingRestriction?.dateOfRevision
        ? new Date(editingRestriction.dateOfRevision)
        : undefined,
    },
  })

  // Update form when dialog opens or editingRestriction changes
  React.useEffect(() => {
    if (!open) return

    if (editingRestriction && (mode === "edit" || mode === "duplicate")) {
      form.reset({
        // Map backend field names to form field names
        geographicArea: editingRestriction.country?.code || "",
        restrictionType: editingRestriction.substanceRestrictionType || "",
        maxPercentage: editingRestriction.maximumPercentage?.toString() || "",
        applicationsAndUses: editingRestriction.applications?.map((app) => app.id) || [],
        applicationAndUseNotes: editingRestriction.applicationAndUseNotes || "",
        observations: editingRestriction.observations || "",
        internalComment: editingRestriction.internalComment || "",
        labelingRequirements: editingRestriction.labelingRequirements || "",
        regulatoryReference: editingRestriction.regulatoryReference || "",
        dateOfRevision: editingRestriction.dateOfRevision
          ? new Date(editingRestriction.dateOfRevision)
          : undefined,
      })
    } else {
      form.reset({
        geographicArea: "",
        restrictionType: "",
        maxPercentage: "",
        applicationsAndUses: [],
        applicationAndUseNotes: "",
        observations: "",
        internalComment: "",
        labelingRequirements: "",
        regulatoryReference: "",
        dateOfRevision: undefined,
      })
    }
  }, [open, editingRestriction, mode, form])

  const handleSubmit = async (data: RestrictionFormValues) => {
    await onSubmit(data)
    form.reset()
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-5xl max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle>
            {mode === "edit"
              ? "Edit Restriction"
              : mode === "duplicate"
                ? "Duplicate Restriction"
                : "Add New Restriction"}
          </DialogTitle>
          <DialogDescription>
            {mode === "duplicate"
              ? "Create a copy of this restriction with the same details. You can modify the values before saving."
              : "Define regulatory requirements for this substance in a specific market."}
          </DialogDescription>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(handleSubmit)} className="space-y-6">
            <div className="grid gap-4 md:grid-cols-2">
              {/* Geographic Area */}
              <FormField
                control={form.control}
                name="geographicArea"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Geographic Area / Country *</FormLabel>
                    <FormControl>
                      <Combobox
                        options={countries}
                        value={field.value}
                        onValueChange={field.onChange}
                        placeholder="Select country or region"
                        searchPlaceholder="Search countries..."
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              {/* Restriction Type */}
              <FormField
                control={form.control}
                name="restrictionType"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Restriction Type *</FormLabel>
                    <FormControl>
                      <Combobox
                        options={restrictionTypes}
                        value={field.value}
                        onValueChange={field.onChange}
                        placeholder="Select restriction type"
                        searchPlaceholder="Search types..."
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
            </div>

            {/* Maximum Percentage */}
            <FormField
              control={form.control}
              name="maxPercentage"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Maximum Percentage</FormLabel>
                  <FormControl>
                    <Input
                      {...field}
                      type="number"
                      step="0.000001"
                      placeholder="e.g., 0.500000"
                      className="font-mono"
                    />
                  </FormControl>
                  <FormDescription className="text-xs">
                    Up to 6 decimal places
                  </FormDescription>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Application  */}
            <FormField
              control={form.control}
              name="applicationsAndUses"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Application</FormLabel>
                  <FormControl>
                    <MultiCombobox
                      options={applicationsAndUses}
                      value={field.value}
                      onValueChange={field.onChange}
                      placeholder="Select applications"
                      searchPlaceholder="Search applications..."
                    />
                  </FormControl>
                  <FormDescription className="text-xs">
                    Product form, target area, age group, etc.
                  </FormDescription>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Application and Use Notes */}
            <FormField
              control={form.control}
              name="applicationAndUseNotes"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Application & Use Notes</FormLabel>
                  <FormControl>
                    <Textarea
                      {...field}
                      placeholder="Additional notes about application and use..."
                      className="min-h-[80px]"
                    />
                  </FormControl>
                  <FormDescription className="text-xs">
                    Free-text notes for application and use details
                  </FormDescription>
                  <FormMessage />
                </FormItem>
              )}
            />

            <Separator />

            {/* Observations */}
            <FormField
              control={form.control}
              name="observations"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Observations</FormLabel>
                  <FormControl>
                    <Textarea
                      {...field}
                      placeholder="Add any relevant observations..."
                      className="min-h-[80px]"
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Internal Comment */}
            <FormField
              control={form.control}
              name="internalComment"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Internal Comment</FormLabel>
                  <FormControl>
                    <Textarea
                      {...field}
                      placeholder="Internal notes (not visible to external users)..."
                      className="min-h-[80px]"
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Labeling Requirements */}
            <FormField
              control={form.control}
              name="labelingRequirements"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Labeling Requirements</FormLabel>
                  <FormControl>
                    <Textarea
                      {...field}
                      placeholder="Specify any labeling requirements..."
                      className="min-h-[80px]"
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Regulatory Reference */}
            <FormField
              control={form.control}
              name="regulatoryReference"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Regulatory Reference</FormLabel>
                  <FormControl>
                    <Input
                      {...field}
                      placeholder="e.g., EU Reg 1223/2009 Annex III"
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Date of Revision */}
            <FormField
              control={form.control}
              name="dateOfRevision"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Date of Revision</FormLabel>
                  <Popover>
                    <PopoverTrigger asChild>
                      <FormControl>
                        <Button
                          variant="outline"
                          className={cn(
                            "w-full justify-start text-left font-normal",
                            !field.value && "text-muted-foreground"
                          )}
                        >
                          <CalendarIcon className="mr-2 h-4 w-4" />
                          {field.value ? format(field.value, "PPP") : "Pick a date"}
                        </Button>
                      </FormControl>
                    </PopoverTrigger>
                    <PopoverContent className="w-auto p-0" align="start">
                      <Calendar
                        mode="single"
                        selected={field.value}
                        onSelect={field.onChange}
                        initialFocus
                      />
                    </PopoverContent>
                  </Popover>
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
                    ? "Update Restriction"
                    : mode === "duplicate"
                      ? "Duplicate Restriction"
                      : "Add Restriction"}
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
