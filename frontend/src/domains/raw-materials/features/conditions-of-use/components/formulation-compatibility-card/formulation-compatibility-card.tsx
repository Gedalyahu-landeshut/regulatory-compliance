"use client"

import * as React from "react"
import { Edit, Save, X, Loader2 } from "lucide-react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { toast } from "sonner"

import type { ConditionsOfUseResponse } from "@/domains/raw-materials/api/conditions-of-use"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Skeleton } from "@/shared/ui/skeleton"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import { Textarea } from "@/shared/ui/textarea"
import { Separator } from "@/shared/ui/separator"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"

const schema = z.object({
  incompatibility: z.string().nullable().optional(),
  formulationGuidance: z.string().nullable().optional(),
})

type FormData = z.infer<typeof schema>

interface FormulationCompatibilityCardProps {
  conditions: ConditionsOfUseResponse | null
  loading: boolean
  onSave: (data: Partial<FormData>) => Promise<void>
}

export function FormulationCompatibilityCard({
  conditions,
  loading,
  onSave,
}: FormulationCompatibilityCardProps) {
  const [isEditing, setIsEditing] = React.useState(false)
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  const form = useForm<FormData>({
    resolver: zodResolver(schema),
    defaultValues: {
      incompatibility: conditions?.incompatibility || "",
      formulationGuidance: conditions?.formulationGuidance || "",
    },
  })

  // Update form when conditions change
  React.useEffect(() => {
    if (conditions) {
      form.reset({
        incompatibility: conditions.incompatibility || "",
        formulationGuidance: conditions.formulationGuidance || "",
      })
    }
  }, [conditions, form])

  const handleSave = async (data: FormData) => {
    try {
      setIsSubmitting(true)
      await onSave(data)
      toast.success("Formulation & Compatibility updated")
      setIsEditing(false)
    } catch {
      // Error handled by parent
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleCancel = () => {
    form.reset({
      incompatibility: conditions?.incompatibility || "",
      formulationGuidance: conditions?.formulationGuidance || "",
    })
    setIsEditing(false)
  }

  if (loading) {
    return (
      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-48" />
        </CardHeader>
        <CardContent>
          <Skeleton className="h-32 w-full" />
        </CardContent>
      </Card>
    )
  }

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <CardTitle>Formulation & Compatibility</CardTitle>
          <div className="flex items-center gap-2">
            {isEditing ? (
              <>
                <Button variant="outline" size="sm" onClick={handleCancel}>
                  <X className="h-4 w-4 mr-2" />
                  Cancel
                </Button>
                <Button
                  size="sm"
                  disabled={isSubmitting}
                  onClick={form.handleSubmit(handleSave)}
                >
                  {isSubmitting && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                  <Save className="h-4 w-4 mr-2" />
                  Save
                </Button>
              </>
            ) : (
              <Button size="sm" onClick={() => setIsEditing(true)}>
                <Edit className="h-4 w-4 mr-2" />
                Edit
              </Button>
            )}
          </div>
        </div>
      </CardHeader>
      <CardContent>
        {isEditing ? (
          <Form {...form}>
            <form className="space-y-4">
              <FormField
                control={form.control}
                name="incompatibility"
                render={({ field }) => (
                  <FormItem>
                    <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3 hover:bg-slate-100/50 transition-colors">
                      <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                        Incompatibility
                      </FormLabel>
                      <FormControl>
                        <div className="mt-2">
                          <Textarea
                            {...field}
                            value={field.value || ""}
                            placeholder="Describe any known incompatibilities with other ingredients or materials..."
                            rows={4}
                            className="resize-y"
                          />
                        </div>
                      </FormControl>
                      <FormMessage />
                    </div>
                  </FormItem>
                )}
              />
              <FormField
                control={form.control}
                name="formulationGuidance"
                render={({ field }) => (
                  <FormItem>
                    <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3 hover:bg-slate-100/50 transition-colors">
                      <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                        Formulation Guidance
                      </FormLabel>
                      <FormControl>
                        <div className="mt-2">
                          <Textarea
                            {...field}
                            value={field.value || ""}
                            placeholder="Notes for formulators on how to best use the raw material..."
                            rows={4}
                            className="resize-y"
                          />
                        </div>
                      </FormControl>
                      <FormMessage />
                    </div>
                  </FormItem>
                )}
              />
            </form>
          </Form>
        ) : (
          <>
            <div className="space-y-4">
              <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
                <span className="text-xs font-medium uppercase tracking-wide text-slate-600">
                  Incompatibility
                </span>
                <p className="mt-2 text-sm text-slate-600 whitespace-pre-wrap">
                  {conditions?.incompatibility || "Not specified"}
                </p>
              </div>
              <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
                <span className="text-xs font-medium uppercase tracking-wide text-slate-600">
                  Formulation Guidance
                </span>
                <p className="mt-2 text-sm text-slate-600 whitespace-pre-wrap">
                  {conditions?.formulationGuidance || "Not specified"}
                </p>
              </div>
            </div>

            {/* Audit Trail */}
            {(conditions?.createdDate || conditions?.createdBy || conditions?.modifiedDate || conditions?.modifiedBy) && (
              <>
                <Separator className="my-4" />
                <div className="flex justify-end">
                  <AuditInfoPopover
                    createdAt={conditions?.createdDate}
                    createdBy={conditions?.createdBy}
                    modifiedAt={conditions?.modifiedDate}
                    modifiedBy={conditions?.modifiedBy}
                    align="end"
                  />
                </div>
              </>
            )}
          </>
        )}
      </CardContent>
    </Card>
  )
}
