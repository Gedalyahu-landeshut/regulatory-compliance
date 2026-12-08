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
import { Textarea } from "@/shared/ui/textarea"
import { Separator } from "@/shared/ui/separator"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"

const schema = z.object({
  usagePercentageMin: z.union([z.number().min(0).max(100), z.null()]).optional(),
  usagePercentageMax: z.union([z.number().min(0).max(100), z.null()]).optional(),
  disposalInformation: z.string().nullable().optional(),
}).refine(
  (data) => {
    const min = data.usagePercentageMin
    const max = data.usagePercentageMax
    if (min !== null && min !== undefined && max !== null && max !== undefined) {
      return min <= max
    }
    return true
  },
  {
    message: "Minimum percentage cannot be greater than maximum",
    path: ["usagePercentageMin"],
  }
)

type FormData = z.infer<typeof schema>

interface UsageDisposalCardProps {
  conditions: ConditionsOfUseResponse | null
  loading: boolean
  onSave: (data: Partial<FormData>) => Promise<void>
}

export function UsageDisposalCard({
  conditions,
  loading,
  onSave,
}: UsageDisposalCardProps) {
  const [isEditing, setIsEditing] = React.useState(false)
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  const form = useForm<FormData>({
    resolver: zodResolver(schema),
    defaultValues: {
      usagePercentageMin: conditions?.usagePercentageMin ?? null,
      usagePercentageMax: conditions?.usagePercentageMax ?? null,
      disposalInformation: conditions?.disposalInformation || "",
    },
  })

  // Update form when conditions change
  React.useEffect(() => {
    if (conditions) {
      form.reset({
        usagePercentageMin: conditions.usagePercentageMin ?? null,
        usagePercentageMax: conditions.usagePercentageMax ?? null,
        disposalInformation: conditions.disposalInformation || "",
      })
    }
  }, [conditions, form])

  const handleSave = async (data: FormData) => {
    try {
      setIsSubmitting(true)
      await onSave(data)
      toast.success("Usage & Disposal updated")
      setIsEditing(false)
    } catch {
      // Error handled by parent
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleCancel = () => {
    form.reset({
      usagePercentageMin: conditions?.usagePercentageMin ?? null,
      usagePercentageMax: conditions?.usagePercentageMax ?? null,
      disposalInformation: conditions?.disposalInformation || "",
    })
    setIsEditing(false)
  }

  const formatPercentageRange = () => {
    const min = conditions?.usagePercentageMin
    const max = conditions?.usagePercentageMax

    if (min !== null && min !== undefined && max !== null && max !== undefined) {
      return `${min}% - ${max}%`
    }
    if (min !== null && min !== undefined) {
      return `Min: ${min}%`
    }
    if (max !== null && max !== undefined) {
      return `Max: ${max}%`
    }
    return "Not specified"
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
          <CardTitle>Usage & Disposal</CardTitle>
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
              <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3 hover:bg-slate-100/50 transition-colors">
                <span className="text-xs font-medium uppercase tracking-wide text-slate-600">
                  Usage Percentage Range
                </span>
                <div className="mt-2 grid gap-4 md:grid-cols-2">
                  <FormField
                    control={form.control}
                    name="usagePercentageMin"
                    render={({ field }) => (
                      <FormItem>
                        <FormLabel className="text-xs text-slate-500">Minimum</FormLabel>
                        <FormControl>
                          <div className="flex items-center gap-2">
                            <Input
                              type="number"
                              step="0.01"
                              min="0"
                              max="100"
                              placeholder="e.g., 0.5"
                              value={field.value ?? ""}
                              onChange={(e) => {
                                const value = e.target.value
                                field.onChange(value === "" ? null : parseFloat(value))
                              }}
                            />
                            <span className="text-sm text-slate-500">%</span>
                          </div>
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                  <FormField
                    control={form.control}
                    name="usagePercentageMax"
                    render={({ field }) => (
                      <FormItem>
                        <FormLabel className="text-xs text-slate-500">Maximum</FormLabel>
                        <FormControl>
                          <div className="flex items-center gap-2">
                            <Input
                              type="number"
                              step="0.01"
                              min="0"
                              max="100"
                              placeholder="e.g., 5.0"
                              value={field.value ?? ""}
                              onChange={(e) => {
                                const value = e.target.value
                                field.onChange(value === "" ? null : parseFloat(value))
                              }}
                            />
                            <span className="text-sm text-slate-500">%</span>
                          </div>
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                </div>
                <FormDescription className="mt-2">
                  Recommended usage percentage range in formulations
                </FormDescription>
              </div>
              <FormField
                control={form.control}
                name="disposalInformation"
                render={({ field }) => (
                  <FormItem>
                    <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3 hover:bg-slate-100/50 transition-colors">
                      <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                        Disposal Information
                      </FormLabel>
                      <FormControl>
                        <div className="mt-2">
                          <Textarea
                            {...field}
                            value={field.value || ""}
                            placeholder="Guidelines for proper disposal of the raw material..."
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
                  Usage Percentage Range
                </span>
                <p className="mt-2 text-sm font-semibold text-slate-900">
                  {formatPercentageRange()}
                </p>
              </div>
              <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
                <span className="text-xs font-medium uppercase tracking-wide text-slate-600">
                  Disposal Information
                </span>
                <p className="mt-2 text-sm text-slate-600 whitespace-pre-wrap">
                  {conditions?.disposalInformation || "Not specified"}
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
