"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { Loader2, GitBranch } from "lucide-react"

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
import { Textarea } from "@/shared/ui/textarea"
import { Alert, AlertDescription } from "@/shared/ui/alert"

// ============================================================================
// Validation Schema
// ============================================================================

const buildCreateVersionSchema = (isFirstVersion: boolean) =>
  z.object({
    versionComment: isFirstVersion
      ? z
          .string()
          .max(500, "Comment must be less than 500 characters")
          .optional()
      : z
          .string()
          .min(10, "Comment must be at least 10 characters")
          .max(500, "Comment must be less than 500 characters"),
  })

type FormData = { versionComment: string | undefined }

// ============================================================================
// Types
// ============================================================================

interface CreateVersionDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onSubmit: (comment: string) => Promise<boolean>
  currentVersion?: number
  isFirstVersion: boolean
}

// ============================================================================
// Component
// ============================================================================

export function CreateVersionDialog({
  open,
  onOpenChange,
  onSubmit,
  currentVersion,
  isFirstVersion,
}: CreateVersionDialogProps) {
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  const schema = React.useMemo(
    () => buildCreateVersionSchema(isFirstVersion),
    [isFirstVersion]
  )

  const form = useForm<FormData>({
    resolver: zodResolver(schema),
    defaultValues: {
      versionComment: "",
    },
  })

  // Reset form when dialog opens
  React.useEffect(() => {
    if (open) {
      form.reset({ versionComment: "" })
    }
  }, [open, form])

  // Submit handler
  const handleSubmit = async (data: FormData) => {
    setIsSubmitting(true)
    try {
      const success = await onSubmit(data.versionComment ?? "")
      if (success) {
        onOpenChange(false)
      }
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-lg">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <GitBranch className="h-5 w-5" />
            {isFirstVersion ? "Create Composition" : "Create New Version"}
          </DialogTitle>
          <DialogDescription>
            {isFirstVersion
              ? "Create the first composition version for this raw material. This will be created as a draft that you can edit before activating."
              : "Create a new version of this composition. All current entries will be copied to the new version."}
          </DialogDescription>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(handleSubmit)} className="space-y-4">
            {/* Version Comment */}
            <FormField
              control={form.control}
              name="versionComment"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>
                    Version Comment{isFirstVersion ? "" : " *"}
                  </FormLabel>
                  <FormControl>
                    <Textarea
                      placeholder={
                        isFirstVersion
                          ? "Optional — e.g., Initial composition based on supplier specification..."
                          : "e.g., Updated supplier specification, Regulatory compliance adjustment..."
                      }
                      rows={4}
                      {...field}
                    />
                  </FormControl>
                  <FormDescription>
                    {isFirstVersion
                      ? "Optional for the first version. You can add context for this initial composition."
                      : "This comment is mandatory and will be permanently associated with this version. Explain the reason for the changes."}
                  </FormDescription>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Version Info */}
            <Alert className="bg-slate-50">
              <AlertDescription>
                {isFirstVersion ? (
                  <>
                    <strong>New Version:</strong> 1 (Draft)
                  </>
                ) : (
                  <>
                    <strong>Current Version:</strong> {currentVersion}
                    <br />
                    <strong>New Version:</strong> {(currentVersion ?? 0) + 1} (Draft)
                  </>
                )}
              </AlertDescription>
            </Alert>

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
                {isSubmitting ? (
                  <>
                    <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                    Creating...
                  </>
                ) : isFirstVersion ? (
                  "Create Composition"
                ) : (
                  "Create Version"
                )}
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
