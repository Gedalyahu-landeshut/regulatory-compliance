"use client"

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  getRawMaterialInternalStatus,
  createRawMaterialInternalStatus,
  deleteRawMaterialInternalStatus,
  type RawMaterialInternalStatus,
} from "@/domains/raw-materials/api/raw-material-internal-status"

// ============================================================================
// Types
// ============================================================================

interface UseRawMaterialInternalStatusReturn {
  internalStatus: RawMaterialInternalStatus | null
  loading: boolean
  error: Error | null
  exists: boolean
  refetch: () => Promise<void>
  setInternalStatus: (internalStatusId: string) => Promise<void>
  removeInternalStatus: () => Promise<void>
}

// ============================================================================
// Custom Hook
// ============================================================================

/**
 * Custom hook to manage raw material internal status
 * Handles loading states, error states, and CRUD operations
 *
 * @param rawMaterialId - The ID of the raw material
 * @returns Object with internal status data and operations
 */
export function useRawMaterialInternalStatus(
  rawMaterialId: string
): UseRawMaterialInternalStatusReturn {
  const [internalStatus, setInternalStatusState] = useState<RawMaterialInternalStatus | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [exists, setExists] = useState(false)

  // Fetch internal status from backend
  const fetchInternalStatus = useCallback(async () => {
    if (!rawMaterialId) {
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)

      const data = await getRawMaterialInternalStatus(rawMaterialId)
      setInternalStatusState(data)
      setExists(!!data)
    } catch (err: any) {
      const status = err?.status ?? err?.response?.status

      // Handle 404 as "no internal status assigned yet"
      if (status === 404) {
        setInternalStatusState(null)
        setExists(false)
        setError(null) // Don't treat 404 as an error
      } else {
        setError(err instanceof Error ? err : new Error("Failed to fetch internal status"))
        setInternalStatusState(null)
        setExists(false)
        // Show error toast for non-404 errors
        toast.error(err?.message || "Failed to fetch internal status")
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  // Set or update internal status
  const setInternalStatus = useCallback(
    async (internalStatusId: string) => {
      try {
        setLoading(true)
        setError(null)

        let result: RawMaterialInternalStatus

        if (exists && internalStatus) {
          // Delete old status and create new one (safer than update)
          // Note: Use the association 'id', NOT the 'internalStatusId'
          await deleteRawMaterialInternalStatus(rawMaterialId, internalStatus.id)
          result = await createRawMaterialInternalStatus(rawMaterialId, internalStatusId)
          toast.success("Internal status updated successfully")
        } else {
          // Create new internal status assignment
          result = await createRawMaterialInternalStatus(rawMaterialId, internalStatusId)
          toast.success("Internal status assigned successfully")
          setExists(true)
        }

        setInternalStatusState(result)

        // Refetch to ensure we have the latest data
        await fetchInternalStatus()
      } catch (err: any) {
        const errorMessage =
          err?.response?.data?.detail || err?.message || "Failed to set internal status"
        setError(err instanceof Error ? err : new Error(errorMessage))
        toast.error(errorMessage)
        throw err // Re-throw to allow component to handle if needed
      } finally {
        setLoading(false)
      }
    },
    [rawMaterialId, exists, internalStatus, fetchInternalStatus]
  )

  // Remove internal status
  const removeInternalStatus = useCallback(async () => {
    if (!internalStatus) return

    try {
      setLoading(true)
      setError(null)

      // Note: Use the association 'id', NOT the 'internalStatusId'
      await deleteRawMaterialInternalStatus(rawMaterialId, internalStatus.id)

      setInternalStatusState(null)
      setExists(false)
      toast.success("Internal status removed successfully")
    } catch (err: any) {
      const errorMessage =
        err?.response?.data?.detail || err?.message || "Failed to remove internal status"
      setError(err instanceof Error ? err : new Error(errorMessage))
      toast.error(errorMessage)
      throw err
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, internalStatus])

  // Initial fetch on mount or when rawMaterialId changes
  useEffect(() => {
    fetchInternalStatus()
  }, [fetchInternalStatus])

  return {
    internalStatus,
    loading,
    error,
    exists,
    refetch: fetchInternalStatus,
    setInternalStatus,
    removeInternalStatus,
  }
}
