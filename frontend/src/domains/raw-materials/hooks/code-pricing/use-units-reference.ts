"use client"

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import { getUnits, type Unit } from "@/domains/raw-materials/api/units"

// ============================================================================
// Types
// ============================================================================

interface UseUnitsReferenceReturn {
  /** All available units from reference data */
  units: Unit[]
  /** Loading state */
  loading: boolean
  /** Error state */
  error: Error | null
  /** Refetch units from server */
  refetch: () => Promise<void>
}

// ============================================================================
// Hook
// ============================================================================

/**
 * useUnitsReference Hook
 *
 * Fetches all unit reference data from the backend.
 * Handles 404 gracefully (treats as empty list).
 *
 * @returns Units data and refetch function
 *
 * @example
 * const { units, loading, error } = useUnitsReference()
 */
export function useUnitsReference(): UseUnitsReferenceReturn {
  const [units, setUnits] = useState<Unit[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const fetchUnits = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      const data = await getUnits()
      setUnits(data)
    } catch (err: any) {
      const status = err?.status ?? err?.response?.status

      // Handle 404 as "no units exist yet" (not an error)
      if (status === 404) {
        setUnits([])
        setError(null)
      } else {
        const errorMessage = err?.message || "Failed to fetch units"
        setError(err instanceof Error ? err : new Error(errorMessage))
        toast.error(errorMessage)
      }
    } finally {
      setLoading(false)
    }
  }, [])

  // Initial fetch on mount
  useEffect(() => {
    fetchUnits()
  }, [fetchUnits])

  return {
    units,
    loading,
    error,
    refetch: fetchUnits,
  }
}
