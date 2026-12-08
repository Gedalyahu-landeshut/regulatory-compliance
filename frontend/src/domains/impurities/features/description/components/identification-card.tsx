"use client"

import React, { useState, useEffect } from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { Pencil } from "lucide-react"
import { toast } from "sonner"

import type { Impurity } from "../../../types"
import { impuritySchema, type ImpurityFormSchema } from "../../../lib/validation"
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
  impurity: Impurity
  onUpdate?: (data: ImpurityFormSchema) => void
}

export function IdentificationCard({
  impurity,
  onUpdate,
}: IdentificationCardProps) {
  const [isEditing, setIsEditing] = useState(false)

  const form = useForm<ImpurityFormSchema>({
    resolver: zodResolver(impuritySchema),
    defaultValues: {
      name: impurity.name,
      casNumbers: impurity.casNumbers || [],
      comment: impurity.comment || "",
    },
  })

  // Reset form when impurity prop changes
  useEffect(() => {
     
    form.reset({
      name: impurity.name,
      casNumbers: impurity.casNumbers || [],
      comment: impurity.comment || "",
    })
  }, [impurity, form])

  // CAS number validation
  const validateCasNumber = (cas: string): string | null => {
    const casPattern = /^\d{2,7}-\d{2}-\d$/
    if (!casPattern.test(cas)) {
      return "Invalid CAS format. Expected: XXXXX-XX-X"
    }
    return null
  }

  const onSubmit = (data: ImpurityFormSchema) => {
    if (onUpdate) {
      onUpdate(data)
    }
    toast.success("Identification updated successfully")
    setIsEditing(false)
  }

  const handleCancel = () => {
    form.reset()
    setIsEditing(false)
  }

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <div>
            <CardTitle>Identification</CardTitle>
            <CardDescription>
              Basic information about the impurity
            </CardDescription>
          </div>
          {!isEditing && (
            <Button
              variant="outline"
              size="sm"
              onClick={() => setIsEditing(true)}
            >
              <Pencil className="h-4 w-4 mr-2" />
              Edit
            </Button>
          )}
        </div>
      </CardHeader>
      <CardContent>
        {!isEditing ? (
          <div className="space-y-4">
            <div>
              <label className="text-sm font-medium text-slate-700">
                Impurity / Trace Substance
              </label>
              <p className="text-sm text-slate-900 mt-1">{impurity.name}</p>
            </div>
            <div>
              <label className="text-sm font-medium text-slate-700">
                CAS Numbers
              </label>
              {impurity.casNumbers && impurity.casNumbers.length > 0 ? (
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
            <div>
              <label className="text-sm font-medium text-slate-700">
                Comment
              </label>
              <p className="text-sm text-slate-900 mt-1 whitespace-pre-wrap">
                {impurity.comment || (
                  <span className="text-slate-400">No comment</span>
                )}
              </p>
            </div>
          </div>
        ) : (
          <Form {...form}>
            <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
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
                      <Input {...field} maxLength={200} />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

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
