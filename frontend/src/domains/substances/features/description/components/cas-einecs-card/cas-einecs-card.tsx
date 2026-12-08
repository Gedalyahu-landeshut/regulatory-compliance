"use client"

import React from "react"
import { useFieldArray, useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { Edit, Lock } from "lucide-react"
import * as z from "zod"

import { useCasEinecs } from "@/domains/substances/hooks/description/cas-einecs-card/use-cas-einecs"
import { useCasEinecsForm } from "@/domains/substances/hooks/description/cas-einecs-card/use-cas-einecs-form"
import type { SubstanceIdentifier } from "@/domains/substances/api/cas-einecs"
import { CardSkeleton } from "@/domains/substances/components/card-skeleton"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { LockedCardOverlay } from "../locked-card-overlay"
import { CasEinecsForm } from "./cas-einecs-form"

/**
 * Validation schema for CAS/EINECS identifier pairs
 *
 * Rules:
 * - At least one CAS or EINECS number per pair (backend validation)
 * - Source is optional
 * - At least one pair is required
 */
const casEinecsPairSchema = z
  .object({
    id: z.string(),
    cas: z.array(z.string()),
    einecs: z.array(z.string()).optional(),
    source: z.string().optional(),
  })
  .refine((pair) => (pair.cas && pair.cas.length > 0) || (pair.einecs && pair.einecs.length > 0), {
    message: "At least one CAS or EINECS number is required",
    path: ["cas"], // Show error on cas field
  })

const casEinecsSchema = z.object({
  casEinecsPairs: z.array(casEinecsPairSchema).min(1, "At least one CAS/EINECS pair is required"),
})

type CasEinecsFormValues = z.infer<typeof casEinecsSchema>

interface CasEinecsCardProps {
  substanceId: string
}

/**
 * CasEinecsCard Component (Smart Component)
 *
 * Manages all business logic, data fetching, and form state.
 * Delegates UI rendering to CasEinecsForm component.
 */
export function CasEinecsCard({ substanceId }: CasEinecsCardProps) {
  // Data management hook
  const { data, audit, loading, error, update } = useCasEinecs(substanceId)

  // Form and UI management hook
  const {
    isEditing,
    setIsEditing,
    isSubmitting,
    mounted,
    handleSave: onSaveHandler,
    handleCancel,
    handleAddPair,
  } = useCasEinecsForm(substanceId, update)

  const isNewSubstance = substanceId === "new"

  // Form state
  const form = useForm<CasEinecsFormValues>({
    resolver: zodResolver(casEinecsSchema),
    defaultValues: {
      casEinecsPairs: data?.casEinecsPairs && data.casEinecsPairs.length > 0
        ? data.casEinecsPairs.map((pair: SubstanceIdentifier) => ({
          id: pair.id,
          cas: Array.isArray(pair.casNumbers) ? pair.casNumbers : pair.casNumbers ? [pair.casNumbers] : [],
          einecs: Array.isArray(pair.einecsNumbers) ? pair.einecsNumbers : pair.einecsNumbers ? [pair.einecsNumbers] : [],
          source: pair.source ?? "",
        }))
        : [{ id: crypto.randomUUID(), cas: [], einecs: [], source: "" }],
    },
  })

  const { fields, append, remove } = useFieldArray({
    control: form.control,
    name: "casEinecsPairs",
  })

  // Update form when data loads
  React.useEffect(() => {
    if (data) {
      form.reset({
        casEinecsPairs: data.casEinecsPairs && data.casEinecsPairs.length > 0
          ? data.casEinecsPairs.map((pair: SubstanceIdentifier) => ({
            id: pair.id,
            cas: Array.isArray(pair.casNumbers) ? pair.casNumbers : pair.casNumbers ? [pair.casNumbers] : [],
            einecs: Array.isArray(pair.einecsNumbers) ? pair.einecsNumbers : pair.einecsNumbers ? [pair.einecsNumbers] : [],
            source: pair.source ?? "",
          }))
          : [{ id: crypto.randomUUID(), cas: [], einecs: [], source: "" }],
      })
    }
  }, [data, form])

  // Handle form submission
  const handleSave = async (formData: CasEinecsFormValues) => {
    await onSaveHandler(formData)
    if (!substanceId.includes("new")) {
      form.reset()
    }
  }

  // Handle adding new pair
  const handleAddNewPair = () => {
    const newPair = handleAddPair()
    append(newPair)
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
    <LockedCardOverlay isLocked={isNewSubstance}>
      <Card>
        <CardHeader>
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              {isNewSubstance && <Lock className="h-4 w-4 text-slate-400" />}
              <CardTitle className="text-base">CAS/EINECS Identifiers</CardTitle>
            </div>
            {!isEditing && (
              <Button
                variant="outline"
                size="sm"
                onClick={() => setIsEditing(true)}
                className="gap-2"
                disabled={isNewSubstance}
              >
                <Edit className="h-4 w-4" />
                Edit
              </Button>
            )}
          </div>
        </CardHeader>
        <CardContent>
          <CasEinecsForm
            form={form}
            fields={fields}
            isEditing={isEditing}
            isSubmitting={isSubmitting}
            mounted={mounted}
            audit={audit}
            onEdit={() => setIsEditing(true)}
            onSave={handleSave}
            onCancel={handleCancel}
            onAddPair={handleAddNewPair}
            onRemovePair={remove}
          />
        </CardContent>
      </Card>
    </LockedCardOverlay>
  )
}
