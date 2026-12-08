import { useCallback, useState } from "react"
import type { SaveManufacturerRequest } from "@/domains/raw-materials/api/manufacturer"
import type { ManufacturerAssignment } from "@/domains/raw-materials/api/manufacturer"

// ============================================================================
// Types
// ============================================================================

export interface UseManufacturerFormReturn {
  isEditing: boolean
  setIsEditing: (value: boolean) => void
  isSubmitting: boolean
  handleSave: (data: SaveManufacturerRequest) => Promise<boolean>
  handleCancel: () => void
}

// ============================================================================
// Hook
// ============================================================================

/**
 * useManufacturerForm Hook
 *
 * Manages form edit state and submission for the manufacturer card.
 *
 * @param saveAssignment - Function to persist the manufacturer assignment
 */
export function useManufacturerForm(
  saveAssignment: (data: SaveManufacturerRequest) => Promise<ManufacturerAssignment | null>
): UseManufacturerFormReturn {
  const [isEditing, setIsEditing] = useState(false)
  const [isSubmitting, setIsSubmitting] = useState(false)

  const handleSave = useCallback(
    async (data: SaveManufacturerRequest): Promise<boolean> => {
      setIsSubmitting(true)
      try {
        const result = await saveAssignment(data)
        if (result) {
          setIsEditing(false)
          return true
        }
        return false
      } finally {
        setIsSubmitting(false)
      }
    },
    [saveAssignment]
  )

  const handleCancel = useCallback(() => {
    setIsEditing(false)
  }, [])

  return {
    isEditing,
    setIsEditing,
    isSubmitting,
    handleSave,
    handleCancel,
  }
}
