"use client"

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  getRawMaterialNaturalIndex,
  createOrUpdateRawMaterialNaturalIndex,
  type CreateRawMaterialNaturalIndexRequest,
} from "@/domains/raw-materials/api/natural-index"
import type { RawMaterialNaturalIndex } from "@/shared/types"

// ============================================================================
// Types
// ============================================================================

interface UseNaturalIndexReturn {
  naturalIndex: RawMaterialNaturalIndex | null
  loading: boolean
  error: Error | null
  exists: boolean
  refetch: () => Promise<void>
  saveNaturalIndex: (data: CreateRawMaterialNaturalIndexRequest) => Promise<void>
}

// ============================================================================
// Custom Hook
// ============================================================================

/**
 * Custom hook to manage raw material natural index (1:1 relationship)
 */
export function useNaturalIndex(rawMaterialId: string): UseNaturalIndexReturn {
  const [naturalIndex, setNaturalIndex] = useState<RawMaterialNaturalIndex | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [exists, setExists] = useState(false)

  // Fetch natural index from backend
  const fetchData = useCallback(async () => {
    if (!rawMaterialId) {
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)

      const data = await getRawMaterialNaturalIndex(rawMaterialId)
      setNaturalIndex(data)
      setExists(data !== null)
    } catch (err: any) {
      // Handle 404 as "no natural index exists yet"
      // Check both error.response.status and error.status (different error formats)
      const status = err?.response?.status || err?.status
      if (status === 404) {
        setNaturalIndex(null)
        setExists(false)
        setError(null) // Don't treat 404 as an error
      } else {
        const errorMessage = err?.response?.data?.detail || err?.message || "Failed to fetch natural index"
        setError(err instanceof Error ? err : new Error(errorMessage))
        toast.error(errorMessage)
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  // Create or update natural index
  const saveNaturalIndex = useCallback(
    async (data: CreateRawMaterialNaturalIndexRequest) => {
      try {
        setLoading(true)
        const result = await createOrUpdateRawMaterialNaturalIndex(rawMaterialId, data)
        setNaturalIndex(result)
        setExists(true)
        toast.success("Natural index saved successfully")
        await fetchData()
      } catch (err: any) {
        const errorMessage = err?.response?.data?.detail || err?.message || "Failed to save natural index"
        toast.error(errorMessage)
        throw err
      } finally {
        setLoading(false)
      }
    },
    [rawMaterialId, fetchData]
  )

  // Initial fetch
  useEffect(() => {
    fetchData()
  }, [fetchData])

  return {
    naturalIndex,
    loading,
    error,
    exists,
    refetch: fetchData,
    saveNaturalIndex,
  }
}
