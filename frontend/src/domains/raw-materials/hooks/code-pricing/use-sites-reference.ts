"use client"

import { useState, useEffect, useCallback, useRef } from "react"
import { toast } from "sonner"
import { getSites, type Site } from "@/domains/raw-materials/api/sites"

// ============================================================================
// Types
// ============================================================================

interface UseSitesReferenceReturn {
  /** All available sites */
  sites: Site[]
  /** Loading state */
  loading: boolean
  /** Error state */
  error: Error | null
  /** Refetch sites data */
  refetch: () => Promise<void>
}

// ============================================================================
// Custom Hook
// ============================================================================

/**
 * Hook to fetch and cache sites reference data
 *
 * Fetches all production sites from the reference data API.
 * Uses useRef to prevent duplicate fetches on re-renders.
 *
 * @returns Object with sites data and loading state
 *
 * @example
 * const { sites, loading, error } = useSitesReference()
 */
export function useSitesReference(): UseSitesReferenceReturn {
  const [sites, setSites] = useState<Site[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  // Prevent duplicate fetches
  const hasFetchedRef = useRef(false)
  const isFetchingRef = useRef(false)

  const fetchSites = useCallback(async (force = false) => {
    // Skip if already fetching or already have data (unless forced)
    if (isFetchingRef.current) return
    if (!force && hasFetchedRef.current && sites.length > 0) return

    try {
      isFetchingRef.current = true
      setLoading(true)
      setError(null)

      // Fetch all sites (using large page size to get all)
      const data = await getSites(0, 100, "name,asc")

      setSites(data)
      hasFetchedRef.current = true
    } catch (err: any) {
      const errorMessage = err?.message || "Failed to fetch sites"
      setError(err instanceof Error ? err : new Error(errorMessage))
      toast.error(errorMessage)
    } finally {
      setLoading(false)
      isFetchingRef.current = false
    }
  }, [sites.length])

  // Refetch function (forces a new fetch)
  const refetch = useCallback(async () => {
    hasFetchedRef.current = false
    await fetchSites(true)
  }, [fetchSites])

  // Initial fetch on mount
  useEffect(() => {
    fetchSites()
  }, [fetchSites])

  return {
    sites,
    loading,
    error,
    refetch,
  }
}
