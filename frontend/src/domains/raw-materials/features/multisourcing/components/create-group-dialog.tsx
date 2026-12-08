"use client"

/**
 * Create new group (MP-701)
 *
 * Group Code is mandatory and unique across all groups; Group Name and Comment are optional.
 * Uniqueness is decided server-side and comes back as a
 * `DUPLICATE_GROUP_CODE` rule error, which is rendered **on the Group Code field** rather than as
 * a toast — a field-level refusal belongs on the field.
 *
 * On success the raw material becomes the group's first member and the tab re-renders in state B
 * without a reload.
 */

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { Loader2 } from "lucide-react"
import { toast } from "sonner"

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
import { Textarea } from "@/shared/ui/textarea"
import { Button } from "@/shared/ui/button"

import {
  groupCodeFieldSchema,
  groupCommentFieldSchema,
  groupNameFieldSchema,
} from "@/domains/raw-materials/lib/multisourcing-identity-schema"
import { isMultisourcingRuleError } from "@/domains/raw-materials/lib/multisourcing-rule-error"
import type { CreateMultisourcingGroupRequest } from "@/domains/raw-materials/types/multisourcing"

// ============================================================================
// Schema
// ============================================================================

// **Nothing is declared here.** All three bounds are shared with the identity card's edit form
// (`lib/multisourcing-identity-schema.ts`), because creation and editing must accept exactly the
// same values — Name and Comment since AC-E3, and `code` since the PO decision of 2026-10-10 made
// Group Code editable too (AC-E2 as replaced). `code` used to be inlined here, when this dialog was
// the only place a code could be entered; re-typing `min(1)` / `max(50)` and their two messages in
// the card would be how the two surfaces start refusing different things.
const createGroupSchema = z.object({
  code: groupCodeFieldSchema,
  name: groupNameFieldSchema.optional(),
  comment: groupCommentFieldSchema.optional(),
})

type CreateGroupFormValues = z.infer<typeof createGroupSchema>

// ============================================================================
// Component
// ============================================================================

interface CreateGroupDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onCreate: (request: CreateMultisourcingGroupRequest) => Promise<void>
}

export function CreateGroupDialog({ open, onOpenChange, onCreate }: CreateGroupDialogProps) {
  const form = useForm<CreateGroupFormValues>({
    resolver: zodResolver(createGroupSchema),
    defaultValues: { code: "", name: "", comment: "" },
  })

  const handleOpenChange = React.useCallback(
    (nextOpen: boolean) => {
      if (!nextOpen) form.reset({ code: "", name: "", comment: "" })
      onOpenChange(nextOpen)
    },
    [form, onOpenChange]
  )

  const onSubmit = async (values: CreateGroupFormValues) => {
    try {
      await onCreate({
        code: values.code,
        name: values.name ? values.name : undefined,
        comment: values.comment ? values.comment : undefined,
      })
      handleOpenChange(false)
    } catch (err) {
      if (isMultisourcingRuleError(err)) {
        if (err.code === "DUPLICATE_GROUP_CODE") {
          form.setError("code", { type: "manual", message: err.message })
          return
        }
        toast.error(err.message)
        return
      }
      // Anything else was already toasted by the hook; keep the dialog open to allow a retry.
    }
  }

  return (
    <Dialog open={open} onOpenChange={handleOpenChange}>
      <DialogContent className="sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>Create new group</DialogTitle>
          <DialogDescription>
            This raw material becomes the group&apos;s first member. Only materials with the same
            composition will be able to join it.
          </DialogDescription>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
            <FormField
              control={form.control}
              name="code"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>
                    Group Code <span className="text-destructive">*</span>
                  </FormLabel>
                  <FormControl>
                    <Input {...field} placeholder="e.g. MSG-0042" autoComplete="off" />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

            <FormField
              control={form.control}
              name="name"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Group Name (optional)</FormLabel>
                  <FormControl>
                    <Input {...field} placeholder="e.g. Glycerin 99.5% equivalents" />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

            <FormField
              control={form.control}
              name="comment"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Comment (optional)</FormLabel>
                  <FormControl>
                    <Textarea {...field} rows={3} className="resize-none" />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

            <DialogFooter>
              <Button
                type="button"
                variant="outline"
                onClick={() => handleOpenChange(false)}
                disabled={form.formState.isSubmitting}
              >
                Cancel
              </Button>
              <Button type="submit" disabled={form.formState.isSubmitting}>
                {form.formState.isSubmitting && (
                  <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                )}
                Create group
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
