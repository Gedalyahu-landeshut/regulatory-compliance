/**
 * useFto Hook
 *
 * Manages raw material FTO (Freedom to Operate) data fetching and CRUD operations.
 * Each raw material has at most one FTO entry (singleton pattern).
 */

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  getFto,
  createFto,
  updateFto,
  deleteFto,
  type RawMaterialFtoResponse,
  type CreateFtoRequest,
  type UpdateFtoRequest,
} from "@/domains/raw-materials/api/raw-material-fto"

// ============================================================================
// Types
// ============================================================================

export interface UseFtoReturn {
  /** The FTO (null if not exists) */
  fto: RawMaterialFtoResponse | null
  /** Whether the FTO exists */
  exists: boolean
  /** Whether data is loading */
  loading: boolean
  /** Error if any occurred */
  error: Error | null
  /** Refetch FTO */
  refetch: () => Promise<void>
  /** Create or update FTO */
  saveFto: (ftoText: string) => Promise<boolean>
  /** Delete FTO */
  removeFto: () => Promise<boolean>
}

// ============================================================================
// Hook
// ============================================================================

/**
 * useFto Hook
 *
 * Manages data fetching and CRUD operations for raw material FTO.
 *
 * @param rawMaterialId - The raw material ID
 * @returns FTO state and operations
 */
export function useFto(rawMaterialId: string): UseFtoReturn {
  const [fto, setFto] = useState<RawMaterialFtoResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  // Fetch FTO
  const fetchFto = useCallback(async () => {
    if (!rawMaterialId) {
      setFto(null)
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)
      const data = await getFto(rawMaterialId)
      setFto(data)
    } catch (err: unknown) {
      setError(err instanceof Error ? err : new Error("Failed to fetch FTO"))
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  useEffect(() => {
    fetchFto()
  }, [fetchFto])

  // Save FTO (create or update)
  const saveFto = useCallback(
    async (ftoText: string): Promise<boolean> => {
      try {
        if (fto) {
          // Update existing
          const updated = await updateFto(rawMaterialId, { ftoText })
          setFto(updated)
          toast.success("FTO updated successfully")
        } else {
          // Create new
          const created = await createFto(rawMaterialId, { ftoText })
          setFto(created)
          toast.success("FTO saved successfully")
        }
        return true
      } catch {
        return false
      }
    },
    [rawMaterialId, fto]
  )

  // Delete FTO
  const removeFto = useCallback(async (): Promise<boolean> => {
    try {
      await deleteFto(rawMaterialId)
      setFto(null)
      toast.success("FTO deleted successfully")
      return true
    } catch {
      return false
    }
  }, [rawMaterialId])

  return {
    fto,
    exists: !!fto,
    loading,
    error,
    refetch: fetchFto,
    saveFto,
    removeFto,
  }
}
