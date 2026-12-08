"use client"

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import { extractValidationErrors, isValidationError } from "@/shared/lib/form-utils"
import type { ApiError } from "@/shared/lib/api-client"
import type { SubstanceIdentifier, CasEinecsResponse } from "../../../api/cas-einecs"

export interface CasEinecsPair {
  id: string
  cas: string[]
  einecs?: string[]
  source?: string
}

/**
 * useCasEinecsForm Hook
 *
 * Manages all form-related logic for the CasEinecsCard:
 * - Edit mode state
 * - Form submission with data transformation
 * - Mounted state for hydration
 *
 * Transforms form data from UI format (cas/einecs arrays) to API format (casNumbers/einecsNumbers)
 * and calls the dedicated identifier endpoints via the onSave callback
 */
export function useCasEinecsForm(
  substanceId: string,
  onSave: (data: SubstanceIdentifier[]) => Promise<CasEinecsResponse>,
) {
  const isNewSubstance = substanceId === "new"

  // UI state
  const [isEditing, setIsEditing] = useState(false)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [mounted, setMounted] = useState(false)

  // Mark as mounted for hydration
  useEffect(() => {
    setMounted(true)
  }, [])

  // Handle form submission with data transformation
  const handleSave = useCallback(
    async (formData: { casEinecsPairs: CasEinecsPair[] }) => {
      try {
        setIsSubmitting(true)

        // Validate that at least one CAS or EINECS is provided per pair
        // (Zod should catch this, but belt-and-suspenders validation)
        const invalidPairs = formData.casEinecsPairs.filter(
          (pair) => (!pair.cas || pair.cas.length === 0) && (!pair.einecs || pair.einecs.length === 0)
        )

        if (invalidPairs.length > 0) {
          toast.error("Each identifier pair must have at least one CAS or EINECS number")
          return
        }

        // Transform form data to match backend API format
        // Frontend form format: { id, cas: [], einecs: [], source }
        // Backend API format: { id, casNumbers: [], einecsNumbers: [], source }
        const substanceIdentifiers: SubstanceIdentifier[] = formData.casEinecsPairs.map((pair) => {
          // Extract and normalize arrays (handle both new and existing pairs)
          const casNumbers = Array.isArray(pair.cas) ? pair.cas.filter((c: string) => c && c.trim()) : []
          const einecsNumbers = Array.isArray(pair.einecs) ? pair.einecs.filter((e: string) => e && e.trim()) : []

          // Validate: each pair must have at least one identifier
          if (casNumbers.length === 0 && einecsNumbers.length === 0) {
            throw new Error("Each identifier pair must have at least one CAS or EINECS number")
          }

          return {
            id: pair.id,
            casNumbers: casNumbers.length > 0 ? casNumbers : [],
            einecsNumbers: einecsNumbers.length > 0 ? einecsNumbers : [],
            source: pair.source?.trim() || undefined,
          }
        })

        await onSave(substanceIdentifiers)

        // Show appropriate success message based on operations
        const newPairsCount = substanceIdentifiers.filter((p) => p.id.includes("-")).length
        if (newPairsCount > 0) {
          toast.success(`CAS/EINECS identifiers updated (${newPairsCount} new pair${newPairsCount !== 1 ? "s" : ""})`)
        } else {
          toast.success("CAS/EINECS identifiers updated successfully")
        }

        setIsEditing(false)
      } catch (error) {
        // Check if this is a validation error with field-specific errors
        if (isValidationError(error)) {
          const fieldErrors = extractValidationErrors(error)

          // Build detailed error message with field names
          if (Object.keys(fieldErrors).length > 0) {
            const errorDetails = Object.entries(fieldErrors)
              .map(([field, message]) => `${field}: ${message}`)
              .join("\n")

            toast.error("Validation Failed", {
              description: errorDetails,
              duration: 5000, // Show longer for more details
            })
          } else {
            // Fallback to general message if no field errors extracted
            const message = (error as any).problemDetail?.detail || (error as any).message || "Validation failed"
            toast.error("Validation Failed", {
              description: message,
              duration: 5000,
            })
          }
        } else if (error instanceof Error && error.message.includes("identifier pair must have")) {
          // Frontend validation error - pair has no CAS or EINECS
          toast.error("Validation Error", {
            description: error.message,
          })
        } else {
          // Generic error (non-validation)
          const errorMessage = error instanceof Error ? error.message : "Unknown error"
          toast.error("Failed to update identifiers", {
            description: errorMessage,
          })
        }
      } finally {
        setIsSubmitting(false)
      }
    },
    [onSave]
  )

  const handleCancel = useCallback(() => {
    setIsEditing(false)
  }, [])

  const handleAddPair = useCallback(() => {
    return {
      id: crypto.randomUUID(),
      cas: [],
      einecs: [],
      source: "",
    }
  }, [])

  return {
    // UI state
    isEditing,
    setIsEditing,
    isSubmitting,
    mounted,

    // Handlers
    handleSave,
    handleCancel,
    handleAddPair,
  }
}
