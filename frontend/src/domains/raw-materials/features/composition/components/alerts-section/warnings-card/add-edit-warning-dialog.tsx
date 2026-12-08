"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { z } from "zod"
import { Loader2 } from "lucide-react"

import type { AlertLabelResponse } from "@/domains/raw-materials/api/alert-labels"
import { createAlertLabel } from "@/domains/raw-materials/api/alert-labels"
import type {
  RawMaterialWarningResponse,
  CreateWarningRequest,
  UpdateWarningRequest,
  Pictogram,
} from "@/domains/raw-materials/api/raw-material-warnings"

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
  FormDescription,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import { Button } from "@/shared/ui/button"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { Textarea } from "@/shared/ui/textarea"
import { Combobox } from "@/shared/ui/combobox"
import { toast } from "sonner"

// ============================================================================
// Schema
// ============================================================================

const warningFormSchema = z.object({
  alertLabelId: z.string().min(1, "Alert is required"),
  pictogram: z.enum(["GREEN", "RED", "QUESTION", "NA"]),
  notes: z.string().max(2000, "Notes must be at most 2000 characters").optional(),
})

type WarningFormData = z.infer<typeof warningFormSchema>

// ============================================================================
// Types
// ============================================================================

interface AddEditWarningDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  warning: RawMaterialWarningResponse | null
  alertLabels: AlertLabelResponse[]
  loadingLabels: boolean
  onSubmit: (data: CreateWarningRequest | UpdateWarningRequest) => Promise<boolean>
  isSubmitting: boolean
  /** Callback to refetch alert labels after creating a new one */
  onRefetchLabels?: () => Promise<void>
}

// ============================================================================
// Helper
// ============================================================================

const PICTOGRAM_OPTIONS: { value: Pictogram; icon: string; label: string; description: string }[] = [
  { value: "GREEN", icon: "🟢", label: "OK", description: "Positive indicator - all clear" },
  { value: "RED", icon: "⚠️", label: "Warning", description: "Warning indicator - requires attention" },
  { value: "QUESTION", icon: "❓", label: "Uncertain", description: "Unknown status - needs review" },
  { value: "NA", icon: "⚪", label: "N/A", description: "Not applicable" },
]

// ============================================================================
// Component
// ============================================================================

export function AddEditWarningDialog({
  open,
  onOpenChange,
  warning,
  alertLabels,
  loadingLabels,
  onSubmit,
  isSubmitting,
  onRefetchLabels,
}: AddEditWarningDialogProps) {
  const isEditing = !!warning
  const [isCreatingLabel, setIsCreatingLabel] = React.useState(false)

  const form = useForm<WarningFormData>({
    resolver: zodResolver(warningFormSchema),
    defaultValues: {
      alertLabelId: "",
      pictogram: "NA",
      notes: "",
    },
  })

  // Reset form when dialog opens/closes or warning changes
  React.useEffect(() => {
    if (open) {
      if (warning) {
        form.reset({
          alertLabelId: warning.alertLabel.id,
          pictogram: warning.pictogram,
          notes: warning.notes || "",
        })
      } else {
        form.reset({
          alertLabelId: "",
          pictogram: "NA",
          notes: "",
        })
      }
    }
  }, [open, warning, form])

  const handleFormSubmit = async (data: WarningFormData) => {
    if (isEditing) {
      // Update - don't include alertLabelId
      const updateData: UpdateWarningRequest = {
        pictogram: data.pictogram as Pictogram,
        notes: data.notes || undefined,
      }
      await onSubmit(updateData)
    } else {
      // Create
      const createData: CreateWarningRequest = {
        alertLabelId: data.alertLabelId,
        pictogram: data.pictogram as Pictogram,
        notes: data.notes || undefined,
      }
      await onSubmit(createData)
    }
  }

  // Handle creating a new alert label
  const handleCreateLabel = React.useCallback(
    async (name: string): Promise<string | void> => {
      try {
        setIsCreatingLabel(true)
        const newLabel = await createAlertLabel({ name })
        toast.success(`Alert "${name}" created`)
        // Refetch labels to include the new one
        if (onRefetchLabels) {
          await onRefetchLabels()
        }
        return newLabel.id
      } catch {
        // Error toast is handled by api-client interceptor
      } finally {
        setIsCreatingLabel(false)
      }
    },
    [onRefetchLabels]
  )

  // Convert alert labels to combobox options
  const labelOptions = React.useMemo(
    () =>
      alertLabels.map((label) => ({
        value: label.id,
        label: label.name,
        active: label.active,
      })),
    [alertLabels]
  )

  // Get selected pictogram for preview
  const selectedPictogram = form.watch("pictogram")
  const pictogramInfo = PICTOGRAM_OPTIONS.find((p) => p.value === selectedPictogram)

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[500px]">
        <DialogHeader>
          <DialogTitle>
            {isEditing ? "Edit Alert" : "Add Alert"}
          </DialogTitle>
          <DialogDescription>
            {isEditing
              ? "Update the alert status and notes"
              : "Add a quality or compliance alert to this raw material"}
          </DialogDescription>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(handleFormSubmit)} className="space-y-4">
            {/* Alert Label Selection */}
            <FormField
              control={form.control}
              name="alertLabelId"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>
                    Alert <span className="text-destructive">*</span>
                  </FormLabel>
                  {isEditing ? (
                    // Show read-only display when editing
                    <div className="rounded-md border bg-muted/50 p-3">
                      <div className="font-medium">{warning?.alertLabel.name}</div>
                    </div>
                  ) : (
                    // Show combobox with create option when creating
                    <FormControl>
                      <Combobox
                        options={labelOptions}
                        value={field.value}
                        onValueChange={field.onChange}
                        placeholder="Select or create alert..."
                        searchPlaceholder="Search or type to create..."
                        emptyText="No alerts found"
                        disabled={loadingLabels || isSubmitting}
                        allowCreate
                        onCreateOption={handleCreateLabel}
                        createOptionText='Create new alert "{value}"'
                        isCreating={isCreatingLabel}
                      />
                    </FormControl>
                  )}
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Pictogram Status */}
            <FormField
              control={form.control}
              name="pictogram"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>
                    Status <span className="text-destructive">*</span>
                  </FormLabel>
                  <Select onValueChange={field.onChange} value={field.value}>
                    <FormControl>
                      <SelectTrigger>
                        <SelectValue placeholder="Select status" />
                      </SelectTrigger>
                    </FormControl>
                    <SelectContent>
                      {PICTOGRAM_OPTIONS.map((option) => (
                        <SelectItem key={option.value} value={option.value}>
                          <div className="flex items-center gap-2">
                            <span>{option.icon}</span>
                            <span>{option.label}</span>
                          </div>
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                  <FormDescription>
                    Status is represented by a standardized visual pictogram
                  </FormDescription>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Status Preview */}
            {pictogramInfo && (
              <div className="p-4 bg-slate-50 rounded-md">
                <div className="text-sm font-medium mb-2">Status Preview:</div>
                <div className="flex items-center gap-2">
                  <span className="text-2xl">{pictogramInfo.icon}</span>
                  <div>
                    <div className="font-medium">{pictogramInfo.label}</div>
                    <div className="text-xs text-muted-foreground">{pictogramInfo.description}</div>
                  </div>
                </div>
              </div>
            )}

            {/* Notes */}
            <FormField
              control={form.control}
              name="notes"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Notes</FormLabel>
                  <FormControl>
                    <Textarea
                      placeholder="Optional notes about this alert..."
                      className="resize-none"
                      rows={3}
                      {...field}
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
                {isSubmitting ? "Saving..." : isEditing ? "Update" : "Add"}
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
