import { useCallback, useState } from "react"
import type { RegulatoryNotes, CreateOrUpdateRegulatoryNotesRequest } from "@/domains/raw-materials/api/regulatory-notes"

// ============================================================================
// Types
// ============================================================================

export interface UseCodeNotesFormReturn {
  /** Whether currently in edit mode */
  isEditing: boolean
  /** Set edit mode */
  setIsEditing: (value: boolean) => void
  /** Whether form is currently submitting */
  isSubmitting: boolean
  /** Save the form data */
  handleSave: (formData: CreateOrUpdateRegulatoryNotesRequest) => Promise<boolean>
  /** Cancel editing */
  handleCancel: () => void
}

// ============================================================================
// Hook
// ============================================================================

/**
 * useCodeNotesForm Hook
 *
 * Manages form state and submission logic for regulatory notes.
 *
 * @param rawMaterialId - The raw material ID
 * @param exists - Whether notes already exist
 * @param createOrUpdateNotes - Function to create/update notes
 * @returns Form state and handlers
 */
export function useCodeNotesForm(
  rawMaterialId: string,
  exists: boolean,
  createOrUpdateNotes: (data: CreateOrUpdateRegulatoryNotesRequest) => Promise<RegulatoryNotes | null>
): UseCodeNotesFormReturn {
  const [isEditing, setIsEditing] = useState(!exists)
  const [isSubmitting, setIsSubmitting] = useState(false)

  const handleSave = useCallback(
    async (formData: CreateOrUpdateRegulatoryNotesRequest): Promise<boolean> => {
      try {
        setIsSubmitting(true)
        const result = await createOrUpdateNotes(formData)
        if (result) {
          setIsEditing(false)
          return true
        }
        return false
      } finally {
        setIsSubmitting(false)
      }
    },
    [createOrUpdateNotes]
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
