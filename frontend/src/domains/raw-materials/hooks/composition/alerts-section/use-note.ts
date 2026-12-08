/**
 * useNote Hook
 *
 * Manages raw material note data fetching and CRUD operations.
 * Each raw material has at most one note (singleton pattern).
 */

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  getNote,
  createNote,
  updateNote,
  deleteNote,
  type RawMaterialNoteResponse,
  type CreateNoteRequest,
  type UpdateNoteRequest,
} from "@/domains/raw-materials/api/raw-material-note"

// ============================================================================
// Types
// ============================================================================

export interface UseNoteReturn {
  /** The note (null if not exists) */
  note: RawMaterialNoteResponse | null
  /** Whether the note exists */
  exists: boolean
  /** Whether data is loading */
  loading: boolean
  /** Error if any occurred */
  error: Error | null
  /** Refetch note */
  refetch: () => Promise<void>
  /** Create or update note */
  saveNote: (noteText: string) => Promise<boolean>
  /** Delete note */
  removeNote: () => Promise<boolean>
}

// ============================================================================
// Hook
// ============================================================================

/**
 * useNote Hook
 *
 * Manages data fetching and CRUD operations for raw material note.
 *
 * @param rawMaterialId - The raw material ID
 * @returns Note state and operations
 */
export function useNote(rawMaterialId: string): UseNoteReturn {
  const [note, setNote] = useState<RawMaterialNoteResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  // Fetch note
  const fetchNote = useCallback(async () => {
    if (!rawMaterialId) {
      setNote(null)
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)
      const data = await getNote(rawMaterialId)
      setNote(data)
    } catch (err: unknown) {
      setError(err instanceof Error ? err : new Error("Failed to fetch note"))
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  useEffect(() => {
    fetchNote()
  }, [fetchNote])

  // Save note (create or update)
  const saveNote = useCallback(
    async (noteText: string): Promise<boolean> => {
      try {
        if (note) {
          // Update existing
          const updated = await updateNote(rawMaterialId, { noteText })
          setNote(updated)
          toast.success("Note updated successfully")
        } else {
          // Create new
          const created = await createNote(rawMaterialId, { noteText })
          setNote(created)
          toast.success("Note saved successfully")
        }
        return true
      } catch {
        return false
      }
    },
    [rawMaterialId, note]
  )

  // Delete note
  const removeNote = useCallback(async (): Promise<boolean> => {
    try {
      await deleteNote(rawMaterialId)
      setNote(null)
      toast.success("Note deleted successfully")
      return true
    } catch {
      return false
    }
  }, [rawMaterialId])

  return {
    note,
    exists: !!note,
    loading,
    error,
    refetch: fetchNote,
    saveNote,
    removeNote,
  }
}
