import { useCallback, useEffect, useState } from "react"
import { toast } from "sonner"
import {
  getRegulatoryNotes,
  createRegulatoryNotes,
  updateRegulatoryNotes,
  deleteRegulatoryNotes,
  type RegulatoryNotes,
  type CreateOrUpdateRegulatoryNotesRequest,
} from "@/domains/raw-materials/api/regulatory-notes"

// ============================================================================
// Types
// ============================================================================

export interface UseCodeNotesReturn {
  /** The regulatory notes data */
  notes: RegulatoryNotes | null
  /** Whether data is loading */
  loading: boolean
  /** Error if any occurred */
  error: Error | null
  /** Whether notes exist */
  exists: boolean
  /** Refetch notes from server */
  refetch: () => Promise<void>
  /** Create or update notes */
  createOrUpdateNotes: (data: CreateOrUpdateRegulatoryNotesRequest) => Promise<RegulatoryNotes | null>
  /** Delete notes */
  deleteNotesData: () => Promise<void>
}

// ============================================================================
// Hook
// ============================================================================

/**
 * useCodeNotes Hook
 *
 * Manages data fetching and CRUD operations for regulatory notes.
 * Handles 404s gracefully (treats as "not created yet").
 *
 * @param rawMaterialId - The raw material ID
 * @returns Regulatory notes state and operations
 */
export function useCodeNotes(rawMaterialId: string): UseCodeNotesReturn {
  const [notes, setNotes] = useState<RegulatoryNotes | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [exists, setExists] = useState(false)

  // Fetch notes from server
  const fetchNotes = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const data = await getRegulatoryNotes(rawMaterialId)
      setNotes(data)
      setExists(!!data)
    } catch (err: any) {
      setError(err)
      toast.error("Failed to load regulatory notes")
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  // Load notes on mount and when rawMaterialId changes
  useEffect(() => {
    fetchNotes()
  }, [fetchNotes])

  // Create or update notes
  const createOrUpdateNotesData = useCallback(
    async (data: CreateOrUpdateRegulatoryNotesRequest): Promise<RegulatoryNotes | null> => {
      try {
        if (exists && notes) {
          // Update existing - need to pass notesId
          const updated = await updateRegulatoryNotes(rawMaterialId, notes.id, data)
          setNotes(updated)
          setExists(true)
          toast.success("Regulatory notes updated successfully")
          return updated
        } else {
          // Create new
          const created = await createRegulatoryNotes(rawMaterialId, data)
          setNotes(created)
          setExists(true)
          toast.success("Regulatory notes created successfully")
          return created
        }
      } catch (err: any) {
        setError(err)
        toast.error(err?.message || "Failed to save regulatory notes")
        return null
      }
    },
    [rawMaterialId, exists, notes]
  )

  // Delete notes
  const deleteNotesData = useCallback(async () => {
    try {
      await deleteRegulatoryNotes(rawMaterialId)
      setNotes(null)
      setExists(false)
      toast.success("Regulatory notes deleted successfully")
    } catch (err: any) {
      setError(err)
      toast.error(err?.message || "Failed to delete regulatory notes")
    }
  }, [rawMaterialId])

  return {
    notes,
    loading,
    error,
    exists,
    refetch: fetchNotes,
    createOrUpdateNotes: createOrUpdateNotesData,
    deleteNotesData,
  }
}
