"use client"

import { useEffect } from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"

import { impuritySchema, type ImpurityFormSchema } from "../../../lib/validation"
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
import { Button } from "@/shared/ui/button"
import { TagInput } from "@/shared/ui/tag-input"

interface ImpurityDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onSave: (data: ImpurityFormSchema) => void
}

export function ImpurityDialog({
  open,
  onOpenChange,
  onSave,
}: ImpurityDialogProps) {
  const form = useForm<ImpurityFormSchema>({
    resolver: zodResolver(impuritySchema),
    defaultValues: {
      name: "",
      casNumbers: [],
      comment: "",
    },
  })

  // Reset form when dialog opens/closes
  useEffect(() => {
    if (open) {
      form.reset({
        name: "",
        casNumbers: [],
        comment: "",
      })
    }
  }, [open, form])

  // CAS number validation
  const validateCasNumber = (cas: string): string | null => {
    const casPattern = /^\d{2,7}-\d{2}-\d$/
    if (!casPattern.test(cas)) {
      return "Invalid CAS format. Expected: XXXXX-XX-X"
    }
    return null
  }

  const onSubmit = (data: ImpurityFormSchema) => {
    onSave(data)
    onOpenChange(false)
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-2xl">
        <DialogHeader>
          <DialogTitle>Create New Impurity</DialogTitle>
          <DialogDescription>
            Add a new impurity or trace substance to the system.
          </DialogDescription>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-6">
            <div className="space-y-4">
              {/* Impurity Name */}
              <FormField
                control={form.control}
                name="name"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>
                      Impurity / Trace Substance{" "}
                      <span className="text-red-600">*</span>
                    </FormLabel>
                    <FormControl>
                      <Input
                        {...field}
                        placeholder="e.g., Lead, Mercury, Benzene"
                        maxLength={200}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              {/* CAS Numbers */}
              <FormField
                control={form.control}
                name="casNumbers"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>CAS Numbers</FormLabel>
                    <FormControl>
                      <TagInput
                        value={field.value || []}
                        onChange={field.onChange}
                        placeholder="e.g., 7439-92-1 (press Enter to add)"
                        validate={validateCasNumber}
                      />
                    </FormControl>
                    <FormDescription>
                      Format: XXXXX-XX-X (e.g., 7439-92-1). Press Enter or click + to add.
                    </FormDescription>
                    <FormMessage />
                  </FormItem>
                )}
              />

              {/* Comment */}
              <FormField
                control={form.control}
                name="comment"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Comment</FormLabel>
                    <FormControl>
                      <Textarea
                        {...field}
                        value={field.value || ""}
                        placeholder="Additional notes or comments..."
                        maxLength={1000}
                        rows={4}
                        className="resize-none"
                      />
                    </FormControl>
                    <FormDescription className="flex justify-between">
                      <span>Optional, max 1000 characters</span>
                      <span className="text-slate-400">
                        {field.value?.length || 0} / 1000
                      </span>
                    </FormDescription>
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
              >
                Cancel
              </Button>
              <Button type="submit" disabled={form.formState.isSubmitting}>
                Create Impurity
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
