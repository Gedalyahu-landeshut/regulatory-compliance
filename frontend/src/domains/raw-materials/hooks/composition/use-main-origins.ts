"use client"

import { useState, useEffect, useCallback } from "react"
import { getMainOrigins } from "@/domains/raw-materials/api/origin-types"
import type { MainOrigin } from "@/shared/types"

// ============================================================================
// Types
// ============================================================================

interface UseMainOriginsReturn {
  mainOrigins: MainOrigin[]
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
}

// ============================================================================
// Custom Hook
// ============================================================================

/**
 * Simple hook to fetch main origins reference data for dropdowns
 * This is a lighter version that doesn't require rawMaterialId
 */
export function useMainOrigins(): UseMainOriginsReturn {
  const [mainOrigins, setMainOrigins] = useState<MainOrigin[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const fetchMainOrigins = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const data = await getMainOrigins(0, 100)
      setMainOrigins(data)
    } catch (err: any) {
      const errorMessage = err?.response?.data?.detail || err?.message || "Failed to fetch main origins"
      setError(err instanceof Error ? err : new Error(errorMessage))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchMainOrigins()
  }, [fetchMainOrigins])

  return {
    mainOrigins,
    loading,
    error,
    refetch: fetchMainOrigins,
  }
}
