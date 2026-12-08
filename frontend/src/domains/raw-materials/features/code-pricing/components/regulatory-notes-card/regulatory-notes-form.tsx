"use client"

import * as React from "react"
import { forwardRef, useEffect } from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { Loader2, Trash2 } from "lucide-react"

import { Button } from "@/shared/ui/button"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import { Textarea } from "@/shared/ui/textarea"
import type { RegulatoryNotes } from "@/domains/raw-materials/api/regulatory-notes"

// ============================================================================
// Validation Schema
// ============================================================================

const codeNotesSchema = z.object({
  notes: z.string().min(1, "Notes cannot be empty").max(2000, "Notes must be less than 2000 characters"),
})

type CodeNotesFormData = z.infer<typeof codeNotesSchema>

// ============================================================================
// Types
// ============================================================================

interface CodeNotesFormProps {
  /** Whether in edit mode */
  isEditing: boolean
  /** Whether form is submitting */
  isSubmitting: boolean
  /** Current notes data */
  notes: RegulatoryNotes | null
  /** Save handler */
  onSave: (data: CodeNotesFormData) => Promise<boolean>
  /** Delete handler */
  onDelete: () => Promise<void>
}

// ============================================================================
// Component
// ============================================================================

/**
 * Code Notes Form (Dumb Component)
 *
 * Pure presentation component that renders the code notes form.
 * All business logic is handled by the parent component.
 * Uses forwardRef to allow parent to trigger form submission.
 *
 * @see CLAUDE.md: Card Components with Forms pattern
 */
export const CodeNotesForm = forwardRef<HTMLFormElement, CodeNotesFormProps>(
  function CodeNotesForm(
    { isEditing, isSubmitting, notes, onSave, onDelete }: CodeNotesFormProps,
    ref
  ) {
    const [isDeleting, setIsDeleting] = React.useState(false)

    const form = useForm<CodeNotesFormData>({
      resolver: zodResolver(codeNotesSchema),
      defaultValues: {
        notes: notes?.notes || "",
      },
    })

    // Update form values when notes change
    useEffect(() => {
      form.reset({
        notes: notes?.notes || "",
      })
    }, [notes, form])

    const handleSubmit = async (data: CodeNotesFormData) => {
      const success = await onSave(data)
      if (success) {
        form.reset(data)
      }
    }

    const handleDelete = async () => {
      if (confirm("Are you sure you want to delete these notes?")) {
        setIsDeleting(true)
        try {
          await onDelete()
          form.reset({ notes: "" })
        } finally {
          setIsDeleting(false)
        }
      }
    }

    // View mode - just show the content
    if (!isEditing) {
      return (
        <div>
          {notes ? (
            <div className="space-y-4">
              <div className="bg-slate-50 rounded-lg p-4 border border-slate-200 whitespace-pre-wrap break-words min-h-[100px]">
                <p className="text-slate-700 text-sm">{notes.notes}</p>
              </div>
              {/* Delete button in view mode */}
              <div className="flex justify-end">
                <Button
                  type="button"
                  variant="ghost"
                  size="sm"
                  onClick={handleDelete}
                  disabled={isDeleting}
                  className="text-red-600 hover:text-red-700 hover:bg-red-50"
                >
                  {isDeleting ? <Loader2 className="h-4 w-4 animate-spin mr-2" /> : <Trash2 className="h-4 w-4 mr-2" />}
                  Delete
                </Button>
              </div>
            </div>
          ) : (
            <div className="bg-slate-50 rounded-lg p-4 border border-dashed border-slate-300 min-h-[100px] flex items-center justify-center">
              <p className="text-slate-500 text-sm italic">No notes added yet. Click &quot;Add&quot; to create notes.</p>
            </div>
          )}
        </div>
      )
    }

    // Edit mode
    return (
      <Form {...form}>
        <form ref={ref} onSubmit={form.handleSubmit(handleSubmit)} className="space-y-4">
          <FormField
            control={form.control}
            name="notes"
            render={({ field }) => (
              <FormItem>
                <FormLabel>Notes</FormLabel>
                <FormControl>
                  <Textarea
                    placeholder="Add notes or comments related to raw material codes and pricing..."
                    rows={6}
                    {...field}
                    disabled={isSubmitting}
                    maxLength={2000}
                    className="resize-none"
                  />
                </FormControl>
                <div className="flex justify-between items-center mt-2">
                  <FormMessage />
                  <span className="text-xs text-slate-400">
                    {field.value?.length || 0} / 2000 characters
                  </span>
                </div>
              </FormItem>
            )}
          />
        </form>
      </Form>
    )
  }
)
