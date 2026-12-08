"use client"

import { useCallback, useState } from "react"
import type { UpdateChemicalInfoData } from "../use-chemical-info"

export interface UseChemicalInfoFormReturn {
  isEditing: boolean
  isSubmitting: boolean
  handleEdit: () => void
  handleSave: (data: UpdateChemicalInfoData) => Promise<void>
  handleCancel: () => void
}

/**
 * Hook for managing chemical info form state (edit/save/cancel)
 * Handles edit mode toggling and form submission
 */
export function useChemicalInfoForm(
  rawMaterialId: string,
  updateChemicalInfo: (data: UpdateChemicalInfoData) => Promise<void>
): UseChemicalInfoFormReturn {
  const [isEditing, setIsEditing] = useState(false)
  const [isSubmitting, setIsSubmitting] = useState(false)

  const handleEdit = useCallback(() => {
    setIsEditing(true)
  }, [])

  const handleCancel = useCallback(() => {
    setIsEditing(false)
  }, [])

  const handleSave = useCallback(
    async (data: UpdateChemicalInfoData) => {
      try {
        setIsSubmitting(true)
        await updateChemicalInfo(data)
        setIsEditing(false)
      } finally {
        setIsSubmitting(false)
      }
    },
    [updateChemicalInfo]
  )

  return {
    isEditing,
    isSubmitting,
    handleEdit,
    handleSave,
    handleCancel,
  }
}
