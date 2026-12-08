"use client"

import { useCallback, useState } from "react"

export interface NaturalIndexFormData {
  isoNaturalContent?: number
  isoNaturalOriginContent?: number
  isoOrganicContent?: number
  isoOrganicOriginContent?: number
  cosmosSyntheticGraft?: number
  cosmosSynthetic?: number
  cosmosPpai?: number
  cosmosCpai?: number
  cosmosOrganicPpai?: number
  cosmosOrganicCpai?: number
}

export interface UseNaturalIndexFormReturn {
  isEditing: boolean
  isSubmitting: boolean
  modifiedFields: Set<string>
  handleEdit: () => void
  handleSave: (data: NaturalIndexFormData) => Promise<void>
  handleCancel: () => void
  handleFieldChange: (fieldName: string, value: number | undefined) => void
}

/**
 * Hook for managing natural index form state (edit/save/cancel)
 * Tracks modified fields for visual feedback (default vs edited styling)
 */
export function useNaturalIndexForm(
  _rawMaterialId: string,
  saveNaturalIndex: (data: NaturalIndexFormData) => Promise<void>
): UseNaturalIndexFormReturn {
  const [isEditing, setIsEditing] = useState(false)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [modifiedFields, setModifiedFields] = useState<Set<string>>(new Set())

  const handleEdit = useCallback(() => {
    setIsEditing(true)
  }, [])

  const handleCancel = useCallback(() => {
    setIsEditing(false)
  }, [])

  const handleFieldChange = useCallback((fieldName: string, value: number | undefined) => {
    if (value !== undefined && value > 0) {
      setModifiedFields((prev) => new Set(prev).add(fieldName))
    } else {
      setModifiedFields((prev) => {
        const next = new Set(prev)
        next.delete(fieldName)
        return next
      })
    }
  }, [])

  const handleSave = useCallback(
    async (data: NaturalIndexFormData) => {
      try {
        setIsSubmitting(true)
        await saveNaturalIndex(data)
        setIsEditing(false)
      } finally {
        setIsSubmitting(false)
      }
    },
    [saveNaturalIndex]
  )

  return {
    isEditing,
    isSubmitting,
    modifiedFields,
    handleEdit,
    handleSave,
    handleCancel,
    handleFieldChange,
  }
}
