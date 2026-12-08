// src/domains/formulation/features/projects/labels/components/milestone-label-dialog.tsx
"use client"

import { useEffect, useMemo } from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { Input } from "@/shared/ui/input"
import { Checkbox } from "@/shared/ui/checkbox"
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/shared/ui/form"
import { DialogFormWrapper, AuditInfo } from "@/shared/components/dialog-form/dialog-form-wrapper"
import type { MilestoneLabel } from "../../types"

const labelSchema = z.object({
  name: z.string().min(1, "Label name is required"),
  active: z.boolean(),
})

type LabelFormValues = z.infer<typeof labelSchema>

interface MilestoneLabelDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  editingLabel: MilestoneLabel | null
  isSubmitting: boolean
  onSubmit: (data: LabelFormValues) => Promise<void>
}

export function MilestoneLabelDialog({
  open,
  onOpenChange,
  editingLabel,
  isSubmitting,
  onSubmit,
}: MilestoneLabelDialogProps) {
  const isEdit = editingLabel != null

  const form = useForm<LabelFormValues>({
    resolver: zodResolver(labelSchema),
    defaultValues: { name: editingLabel?.name ?? "", active: editingLabel?.active ?? true },
  })

  useEffect(() => {
    form.reset({ name: editingLabel?.name ?? "", active: editingLabel?.active ?? true })
  }, [editingLabel, form])

  const handleSubmit = async (data: LabelFormValues) => {
    await onSubmit(data)
    form.reset()
    onOpenChange(false)
  }

  const handleCancel = () => {
    form.reset()
    onOpenChange(false)
  }

  const auditInfo: AuditInfo | undefined = useMemo(
    () =>
      isEdit && editingLabel
        ? {
            createdDate: editingLabel.createdAt,
            createdBy: editingLabel.createdBy,
            modifiedDate: editingLabel.updatedAt,
            modifiedBy: editingLabel.updatedBy,
          }
        : undefined,
    [isEdit, editingLabel],
  )

  return (
    <DialogFormWrapper
      open={open}
      onOpenChange={onOpenChange}
      title={isEdit ? "Edit Milestone Label" : "Add Milestone Label"}
      description={isEdit ? "Update details for this milestone label" : "Create a new milestone label"}
      isSubmitting={isSubmitting}
      onSubmit={form.handleSubmit(handleSubmit)}
      onCancel={handleCancel}
      submitText={isEdit ? "Update" : "Create"}
      auditInfo={auditInfo}
    >
      <Form {...form}>
        <div className="space-y-4">
          <FormField
            control={form.control}
            name="name"
            render={({ field }) => (
              <FormItem>
                <FormLabel>Label Name</FormLabel>
                <FormControl>
                  <Input placeholder="e.g., Brief Received" {...field} />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />
          <FormField
            control={form.control}
            name="active"
            render={({ field }) => (
              <FormItem className="flex items-center gap-3 space-y-0">
                <FormControl>
                  <Checkbox checked={field.value} onCheckedChange={field.onChange} />
                </FormControl>
                <FormLabel className="!mt-0">Active</FormLabel>
                <FormMessage />
              </FormItem>
            )}
          />
        </div>
      </Form>
    </DialogFormWrapper>
  )
}
