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
  FormDescription,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import { Separator } from "@/shared/ui/separator"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"

const schema = z.object({
  density: z.union([z.number().min(0), z.null()]).optional(),
  solubility: z.string().nullable().optional(),
})

type FormData = z.infer<typeof schema>

interface PhysicalPropertiesCardProps {
  conditions: ConditionsOfUseResponse | null
  loading: boolean
  onSave: (data: Partial<FormData>) => Promise<void>
}

export function PhysicalPropertiesCard({
  conditions,
  loading,
  onSave,
}: PhysicalPropertiesCardProps) {
  const [isEditing, setIsEditing] = React.useState(false)
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  const form = useForm<FormData>({
    resolver: zodResolver(schema),
    defaultValues: {
      density: conditions?.density ?? null,
      solubility: conditions?.solubility || "",
    },
  })

  // Update form when conditions change
  React.useEffect(() => {
    if (conditions) {
      form.reset({
        density: conditions.density ?? null,
        solubility: conditions.solubility || "",
      })
    }
  }, [conditions, form])

  const handleSave = async (data: FormData) => {
    try {
      setIsSubmitting(true)
      await onSave(data)
      toast.success("Physical Properties updated")
      setIsEditing(false)
    } catch {
      // Error handled by parent
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleCancel = () => {
    form.reset({
      density: conditions?.density ?? null,
      solubility: conditions?.solubility || "",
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
          <CardTitle>Physical Properties</CardTitle>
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
            <form className="grid gap-4 md:grid-cols-2">
              <FormField
                control={form.control}
                name="density"
                render={({ field }) => (
                  <FormItem>
                    <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3 hover:bg-slate-100/50 transition-colors">
                      <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                        Density
                      </FormLabel>
                      <FormControl>
                        <div className="mt-2">
                          <div className="flex items-center gap-2">
                            <Input
                              type="number"
                              step="0.0001"
                              placeholder="e.g., 1.0234"
                              value={field.value ?? ""}
                              onChange={(e) => {
                                const value = e.target.value
                                field.onChange(value === "" ? null : parseFloat(value))
                              }}
                            />
                          </div>
                        </div>
                      </FormControl>
                      <FormDescription className="mt-1">Max 4 decimals</FormDescription>
                      <FormMessage />
                    </div>
                  </FormItem>
                )}
              />
              <FormField
                control={form.control}
                name="solubility"
                render={({ field }) => (
                  <FormItem>
                    <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3 hover:bg-slate-100/50 transition-colors">
                      <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                        Solubility
                      </FormLabel>
                      <FormControl>
                        <div className="mt-2">
                          <Input
                            {...field}
                            value={field.value || ""}
                            placeholder="e.g., Soluble in water"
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
            <div className="grid gap-4 md:grid-cols-2">
              <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
                <span className="text-xs font-medium uppercase tracking-wide text-slate-600">
                  Density
                </span>
                <p className="mt-2 text-sm font-semibold text-slate-900">
                  {conditions?.density !== null && conditions?.density !== undefined
                    ? `${conditions.density.toFixed(4)}`
                    : "Not specified"}
                </p>
              </div>
              <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
                <span className="text-xs font-medium uppercase tracking-wide text-slate-600">
                  Solubility
                </span>
                <p className="mt-2 text-sm font-semibold text-slate-900">
                  {conditions?.solubility || "Not specified"}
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
