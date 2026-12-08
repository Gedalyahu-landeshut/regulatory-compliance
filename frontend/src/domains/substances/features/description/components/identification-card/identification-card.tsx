"use client"

import React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { Edit } from "lucide-react"
import * as z from "zod"

import { useIdentification } from "@/domains/substances/hooks/description/identification-card/use-identification"
import { useIdentificationForm } from "@/domains/substances/hooks/description/identification-card/use-identification-form"
import type { IdentificationData } from "@/domains/substances/api/substances"
import { CardSkeleton } from "@/domains/substances/components/card-skeleton"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { IdentificationForm } from "./identification-form"

const identificationSchema = z.object({
  euName: z.string().min(1, "EU INCI is required (must link to INCI Table)"),
  usName: z.string().min(1, "US INCI is required (must link to INCI Table)"),
})

type IdentificationFormValues = z.infer<typeof identificationSchema>

interface IdentificationCardProps {
  substanceId: string
}

/**
 * IdentificationCard Component (Smart Component)
 *
 * Manages all business logic, data fetching, and form state.
 * Delegates UI rendering to IdentificationForm component.
 */
export function IdentificationCard({ substanceId }: IdentificationCardProps) {
  // Data management hook
  const { data, audit, loading, error, update } = useIdentification(substanceId)

  const isNewSubstance = substanceId === "new"

  // Form logic hook
  const {
    isEditing,
    setIsEditing,
    isSubmitting,
    mounted,
    handleSave: onSaveHandler,
    handleCancel,
  } = useIdentificationForm(substanceId, data, update)

  // Form state
  const form = useForm<IdentificationFormValues>({
    resolver: zodResolver(identificationSchema),
    defaultValues: {
      euName: data?.euName || "",
      usName: data?.usName || "",
    },
  })

  // Create preloadedOptions from current data for InciSelector display
  const preloadedIncis = React.useMemo(() => {
    if (!data) return []
    const incis: Array<{ id: string; name: string }> = []

    // Add EU INCI if exists
    if (data.euName) {
      incis.push({ id: data.euName, name: data.euName })
    }

    // Add US INCI if exists (and different from EU)
    if (data.usName && data.usName !== data.euName) {
      incis.push({ id: data.usName, name: data.usName })
    }

    return incis
  }, [data])

  // Track previous data to detect when it changes (Pattern: Ref for change detection)
  const prevDataRef = React.useRef(data)

  // Update form when data loads or changes
  React.useEffect(() => {
    const prevData = prevDataRef.current
    prevDataRef.current = data

    // Only reset form when data actually changes (not on every render)
    if (data && data !== prevData) {
      form.reset({
        euName: data.euName,
        usName: data.usName,
      })
    }
  }, [data, form])

  // Handle form submission
  const handleSave = async (formData: IdentificationFormValues) => {
    await onSaveHandler(formData as IdentificationData)
    // Note: form.reset() is handled by the useEffect that watches 'data'
    // This ensures the form resets with the updated data from the server
  }

  if (loading) return <CardSkeleton />
  if (error) {
    return (
      <Card>
        <CardContent className="pt-6">
          <div className="text-sm text-destructive">Error: {error.message}</div>
        </CardContent>
      </Card>
    )
  }
  // For new substances, show the card even without data
  if (!data && !isNewSubstance) return null

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-end">
          {!isEditing && (
            <Button
              variant="outline"
              size="sm"
              onClick={() => setIsEditing(true)}
              className="gap-2"
            >
              <Edit className="h-4 w-4" />
              Edit
            </Button>
          )}
        </div>
      </CardHeader>
      <CardContent>
        <IdentificationForm
          form={form}
          isEditing={isEditing}
          isSubmitting={isSubmitting}
          mounted={mounted}
          audit={audit}
          onSave={handleSave}
          onCancel={handleCancel}
          preloadedIncis={preloadedIncis}
        />
      </CardContent>
    </Card>
  )
}
