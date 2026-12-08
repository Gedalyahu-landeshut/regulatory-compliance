"use client"

import { useState, useCallback } from "react"
import { useRouter } from "next/navigation"
import { toast } from "sonner"

/**
 * useClassificationForm Hook
 *
 * Manages all form-related logic for the ClassificationCard:
 * - Edit/view toggle mode
 * - Form submission with classification selection
 * - Navigation on creation
 * - Mounted state for hydration
 */
export function useClassificationForm(
  substanceId: string,
  onUpdate: (classificationId: string) => Promise<any>,
) {
  const router = useRouter()
  const isNewSubstance = substanceId === "new"

  // UI state
  const [isEditing, setIsEditing] = useState(isNewSubstance)
  const [isSubmitting, setIsSubmitting] = useState(false)

  /**
   * Handle form submission with selected classification ID
   */
  const handleSave = useCallback(
    async (classificationId: string | null) => {
      if (!classificationId) {
        toast.error("Please select a classification")
        return
      }

      try {
        setIsSubmitting(true)

        const response = await onUpdate(classificationId)

        // If new substance, redirect to description page with the new ID
        if (isNewSubstance && response?.substanceId) {
          toast.success("Classification assigned successfully")
          router.push(`/substances/${response.substanceId}/description`)
        } else {
          toast.success("Classification updated successfully")
          setIsEditing(false)
        }
      } catch (error) {
        const message = error instanceof Error ? error.message : "Failed to save classification"
        toast.error(message)
        console.error(error)
      } finally {
        setIsSubmitting(false)
      }
    },
    [isNewSubstance, onUpdate, router]
  )

  const handleCancel = useCallback(() => {
    setIsEditing(false)
  }, [])

  return {
    // UI state
    isEditing,
    setIsEditing,
    isSubmitting,

    // Handlers
    handleSave,
    handleCancel,
  }
}
