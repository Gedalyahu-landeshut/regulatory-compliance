"use client"

import React, { useState, useEffect } from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { Pencil } from "lucide-react"
import { toast } from "sonner"

import type { Impurity } from "../types"
import { impuritySchema, type ImpurityFormSchema } from "../lib/validation"
import { FieldDisplay } from "@/shared/components/field-display"
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/shared/ui/card"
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
import { Badge } from "@/shared/ui/badge"

interface IdentificationCardProps {
  impurity: Impurity | null
  onUpdate?: (data: ImpurityFormSchema) => void
  loading?: boolean
}

export function IdentificationCard({
  impurity,
  onUpdate,
  loading = false,
}: IdentificationCardProps) {
  const [isEditing, setIsEditing] = useState(false)

  const form = useForm<ImpurityFormSchema>({
    resolver: zodResolver(impuritySchema),
    defaultValues: {
      name: impurity?.name || "",
      casNumbers: impurity?.casNumbers || [],
      comment: impurity?.comment || "",
    },
  })

  // Reset form when impurity prop changes
  useEffect(() => {
    if (impurity) {
       
      form.reset({
        name: impurity.name,
        casNumbers: impurity.casNumbers || [],
        comment: impurity.comment || "",
      })
    }
  }, [impurity, form])

  // CAS number validation
  const validateCasNumber = (cas: string): string | null => {
    const casPattern = /^\d{2,7}-\d{2}-\d$/
    if (!casPattern.test(cas)) {
      return "Invalid CAS format. Expected: XXXXX-XX-X"
    }
    return null
  }

  const onSubmit = async (data: ImpurityFormSchema) => {
    if (onUpdate) {
      try {
        await onUpdate(data)
        setIsEditing(false)
      } catch (error) {
        // Error is already handled in parent component
        // Keep edit mode active so user can retry
      }
    }
  }

  const handleCancel = () => {
    form.reset()
    setIsEditing(false)
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle>Identification</CardTitle>
      </CardHeader>
      <CardContent>
        {!isEditing ? (
          <div className="space-y-6">
            {/* Row 1: Name and CAS Number - inline with gap */}
            <div className="flex gap-12 flex-wrap">
              <FieldDisplay
                label="Impurity / Trace Substance"
                value={impurity?.name}
                loading={loading}
                skeletonClassName="h-5 w-48"
                containerClassName="min-w-[250px]"
              />
              <div className="min-w-[180px]">
                <label className="text-sm font-medium text-slate-700">
                  CAS Numbers
                </label>
                {impurity?.casNumbers && impurity.casNumbers.length > 0 ? (
                  <div className="flex flex-wrap gap-1.5 mt-1">
                    {impurity.casNumbers.map((cas, idx) => (
                      <Badge
                        key={idx}
                        variant="outline"
                        className="text-xs font-mono"
                      >
                        {cas}
                      </Badge>
                    ))}
                  </div>
                ) : (
                  <p className="text-sm text-slate-400 mt-1">—</p>
                )}
              </div>
            </div>

            {/* Row 2: Comment (full width) */}
            <FieldDisplay
              label="Comment"
              value={impurity?.comment}
              loading={loading}
              placeholder="No comment"
              valueClassName="text-sm text-slate-900 whitespace-pre-wrap"
              multiline
            />

            {/* Edit Button */}
            <div className="flex justify-end">
              <Button
                variant="outline"
                size="sm"
                onClick={() => setIsEditing(true)}
                disabled={loading}
              >
                <Pencil className="h-4 w-4 mr-2" />
                Edit
              </Button>
            </div>
          </div>
        ) : (
          <Form {...form}>
            <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
              {/* Row 1: Name and CAS Number - inline with gap */}
              <div className="flex gap-12 flex-wrap">
                <FormField
                  control={form.control}
                  name="name"
                  render={({ field }) => (
                    <FormItem className="min-w-[250px]">
                      <FormLabel>
                        Impurity / Trace Substance{" "}
                        <span className="text-red-600">*</span>
                      </FormLabel>
                      <FormControl>
                        <Input {...field} maxLength={200} className="w-[250px]" />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                <FormField
                  control={form.control}
                  name="casNumbers"
                  render={({ field }) => (
                    <FormItem className="min-w-[250px] flex-1">
                      <FormLabel>CAS Numbers</FormLabel>
                      <FormControl>
                        <TagInput
                          value={field.value || []}
                          onChange={field.onChange}
                          placeholder="e.g., 7439-92-1 (press Enter to add)"
                          validate={validateCasNumber}
                        />
                      </FormControl>
                      <FormDescription className="text-xs">
                        Format: XXXXX-XX-X. Press Enter or click + to add.
                      </FormDescription>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              </div>

              {/* Row 2: Comment (full width) */}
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
                        placeholder="Additional notes..."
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

              <div className="flex justify-end gap-2">
                <Button
                  type="button"
                  variant="outline"
                  onClick={handleCancel}
                >
                  Cancel
                </Button>
                <Button type="submit">Save Changes</Button>
              </div>
            </form>
          </Form>
        )}
      </CardContent>
    </Card>
  )
}
