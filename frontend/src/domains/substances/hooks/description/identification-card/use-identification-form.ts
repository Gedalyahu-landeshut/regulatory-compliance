"use client"

import { useState, useEffect, useCallback } from "react"
import { useRouter } from "next/navigation"
import { toast } from "sonner"
import type { IdentificationData } from "../../../api/substances"
import { useSubstancePageContext } from "../../../contexts/substance-page-context"

/**
 * useIdentificationForm Hook
 *
 * Manages form-related logic for the IdentificationCard:
 * - Form state and reset
 * - Submission and redirect logic
 * - Edit mode management
 *
 * Note: INCI selection is now handled by AsyncCombobox with backend search
 */
export function useIdentificationForm(
  substanceId: string,
  identificationData: IdentificationData | null,
  onSave: (data: IdentificationData) => Promise<{ substanceId?: string }>,
) {
  const router = useRouter()
  const { setSubstanceId } = useSubstancePageContext()
  const isNewSubstance = substanceId === "new"

  // UI state
  const [isEditing, setIsEditing] = useState(isNewSubstance)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [mounted, setMounted] = useState(false)

  // Mark as mounted for hydration
  useEffect(() => {
    setMounted(true)
  }, [])

  // Handle form submission
  const handleSave = useCallback(
    async (formData: IdentificationData) => {
      try {
        setIsSubmitting(true)
        const response = await onSave(formData)

        if (isNewSubstance) {
          // For new substances, update context state and URL without page reload
          toast.success("Substance created successfully")
          const newId = response.substanceId
          if (newId) {
            // Update context state first (triggers re-render with new ID)
            setSubstanceId(newId)
            // Update URL cosmetically without reloading the page
            router.replace(`/substances/${newId}/description`)
          }
        } else {
          // For existing substances, stay in edit mode
          toast.success("Identification updated successfully")
          setIsEditing(false)
        }
      } catch (error) {
        toast.error("Failed to save identification")
        console.error(error)
      } finally {
        setIsSubmitting(false)
      }
    },
    [isNewSubstance, onSave, router, setSubstanceId]
  )

  const handleCancel = useCallback(() => {
    setIsEditing(false)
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
  }
}
