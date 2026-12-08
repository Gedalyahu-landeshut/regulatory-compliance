/**
 * useRestrictionsReferenceData Hook
 *
 * Fetches and caches reference data (lookup lists) for restrictions
 * Data can be manually refreshed using the refetch function
 */
"use client"

import { useState, useEffect, useCallback } from "react"
import {
  getRestrictionsReferenceData,
  type RestrictionsReferenceData,
  type ReferenceDataOption,
} from "../../api/reference-data"

interface UseRestrictionsReferenceDataReturn {
  countries: ReferenceDataOption[]
  restrictionTypes: ReferenceDataOption[]
  applicationsAndUses: ReferenceDataOption[]
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
}

/**
 * Hook to fetch restrictions reference data
 * Data is cached after first fetch but can be manually refreshed
 */
export function useRestrictionsReferenceData(): UseRestrictionsReferenceDataReturn {
  const [data, setData] = useState<RestrictionsReferenceData | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  // Fetch reference data
  const fetchReferenceData = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const referenceData = await getRestrictionsReferenceData()
      setData(referenceData)
    } catch (err) {
      const errorMsg = err instanceof Error ? err.message : "Failed to fetch reference data"
      setError(err instanceof Error ? err : new Error(errorMsg))
    } finally {
      setLoading(false)
    }
  }, [])

  // Initial fetch
  useEffect(() => {
    fetchReferenceData()
  }, [fetchReferenceData])

  return {
    countries: data?.countries || [],
    restrictionTypes: data?.restrictionTypes || [],
    applicationsAndUses: data?.applicationsAndUses || [],
    loading,
    error,
    refetch: fetchReferenceData,
  }
}
