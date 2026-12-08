"use client"

import { useState, useEffect, useCallback } from "react"
import type { CreateDescriptionRequest, UpdateDescriptionRequest } from "@/domains/raw-materials/api/descriptions"

/**
 * useDescriptiveInfoForm Hook
 *
 * Manages form-related logic for the DescriptiveInfoCard:
 * - Form editing state
 * - Submission state
 * - Save/Cancel handlers
 * - Hydration state for SSR safety
 */
export function useDescriptiveInfoForm(
  rawMaterialId: string,
  exists: boolean,
  onSave: (data: CreateDescriptionRequest | UpdateDescriptionRequest) => Promise<void>,
) {
  // UI state
  const [isEditing, setIsEditing] = useState(!exists) // Start in edit mode if no description exists
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [mounted, setMounted] = useState(false)

  // Mark as mounted for hydration
  useEffect(() => {
    setMounted(true)
  }, [])

  // Handle form submission
  const handleSave = useCallback(
    async (formData: CreateDescriptionRequest | UpdateDescriptionRequest) => {
      try {
        setIsSubmitting(true)
        await onSave(formData)

        // Success toast is handled in the hook
        setIsEditing(false)
      } catch (error) {
        // Error toast is handled in the hook
        console.error("Failed to save description:", error)
      } finally {
        setIsSubmitting(false)
      }
    },
    [onSave]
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
