"use client"

import React from "react"
import { Lock } from "lucide-react"
import { toast } from "sonner"

import { useSubstanceAliases } from "@/domains/substances/hooks/description/use-substance-aliases"
import { useAliasesForm } from "@/domains/substances/hooks/description/aliases-card/use-aliases-form"
import { CardSkeleton } from "@/domains/substances/components/card-skeleton"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { LockedCardOverlay } from "../locked-card-overlay"
import { AliasesForm } from "./aliases-form"

interface AliasesCardProps {
  substanceId: string
}

/**
 * AliasesCard Component (Smart Component)
 *
 * Redesigned aliases card displaying substance aliases in a 2-column grid layout,
 * similar to the identification card. Each alias type gets its own field with an
 * InciSelector for editing.
 *
 * Features:
 * - Display all alias types (including empty ones) in 2-column grid
 * - Edit/View mode toggle
 * - InciSelector for each alias type (allows one INCI per type)
 * - Smart operation detection (create/delete/update)
 * - Inline form submission with operation batching
 *
 * Architecture:
 * - Smart component pattern: Handles business logic and data fetching
 * - useSubstanceAliases: Fetches grouped alias data
 * - useAliasesForm: Manages form state and operation transformation
 * - AliasesForm: Renders grouped data in edit/view mode
 *
 * @example
 * ```tsx
 * <AliasesCard substanceId="uuid-123" />
 * ```
 */
export function AliasesCard({ substanceId }: AliasesCardProps) {
  const isNewSubstance = substanceId === "new"

  // Data management hooks
  const { data, loading, updateAliases } = useSubstanceAliases(substanceId)

  // Form state and operations hook
  const { form, getOperations } = useAliasesForm(
    substanceId,
    data?.content || []
  )

  // UI state
  const [isEditing, setIsEditing] = React.useState(false)
  const [isSaving, setIsSaving] = React.useState(false)
  const [mounted, setMounted] = React.useState(false)

  // Client-side mounting check
  React.useEffect(() => {
    setMounted(true)
  }, [])


  // Extract preloaded INCI entries from loaded data for display
  const preloadedIncis = React.useMemo(() => {
    if (!data?.content) return []
    const inciMap = new Map<string, { id: string; name: string }>()
    data.content.forEach((item) => {
      item.values.forEach((value) => {
        inciMap.set(value.inci.id, { id: value.inci.id, name: value.inci.name })
      })
    })
    return Array.from(inciMap.values())
  }, [data?.content])

  // Reset form with loaded alias data
  React.useEffect(() => {
    if (data?.content && mounted) {
      const initialValues: Record<string, string> = {}
      for (const item of data.content) {
        const firstValue = item.values[0]
        initialValues[item.aliasType.id] = firstValue ? firstValue.inci.id : ""
      }
      form.reset(initialValues)
    }
  }, [data?.content, form, mounted])

  // Handle save
  const handleSave = async () => {
    try {
      setIsSaving(true)

      const { assignments } = getOperations(form.getValues())

      // Single PUT call to update all aliases atomically
      await updateAliases(substanceId, assignments)

      setIsEditing(false)
    } catch (error) {
      // Error handling is done in hooks via toast notifications
      console.error("Error saving aliases:", error)
    } finally {
      setIsSaving(false)
    }
  }

  // Handle cancel
  const handleCancel = () => {
    form.reset()
    setIsEditing(false)
  }

  // Loading state
  if (loading && !mounted) {
    return <CardSkeleton />
  }

  return (
    <LockedCardOverlay isLocked={isNewSubstance}>
      <Card className="border-slate-200 bg-white shadow-sm">
        <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-3">
          <div className="flex items-center gap-2">
            {isNewSubstance && <Lock className="h-4 w-4 text-slate-400" />}
          </div>
          {!isEditing && (
            <Button
              variant="outline"
              size="sm"
              onClick={() => setIsEditing(true)}
              className="h-8"
              disabled={isNewSubstance}
            >
              Edit
            </Button>
          )}
        </CardHeader>

      <CardContent>
        <AliasesForm
          isEditing={isEditing}
          aliasesData={data?.content || []}
          form={form}
          isLoading={loading}
          mounted={mounted}
          isSubmitting={isSaving}
          onSave={handleSave}
          onCancel={handleCancel}
          preloadedIncis={preloadedIncis}
        />
      </CardContent>
    </Card>
    </LockedCardOverlay>
  )
}
