import { useState, useEffect, useCallback, useRef } from "react"
import {
  getCarbonFootprintUnits,
  type CarbonFootprintUnitResponse,
} from "@/domains/raw-materials/api/conditions-of-use"

export interface UseCarbonFootprintUnitsParams {
  enabled?: boolean // Only fetch when enabled is true
}

export interface UseCarbonFootprintUnitsReturn {
  units: CarbonFootprintUnitResponse[]
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
}

/**
 * Custom hook to fetch carbon footprint units from the backend with lazy loading
 * @param params - Hook parameters
 * @param params.enabled - If false, the hook will not fetch data automatically (default: false)
 * @returns Hook state with units, loading, error, and refetch function
 *
 * @example
 * // Fetch only when dropdown is opened
 * const { units, loading } = useCarbonFootprintUnits({ enabled: isDropdownOpen })
 */
export function useCarbonFootprintUnits(
  params: UseCarbonFootprintUnitsParams = {}
): UseCarbonFootprintUnitsReturn {
  const { enabled = false } = params
  const [units, setUnits] = useState<CarbonFootprintUnitResponse[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<Error | null>(null)
  const hasFetched = useRef(false) // Track if we've already fetched data

  const fetchUnits = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const data = await getCarbonFootprintUnits(0, 100) // Fetch all units (max 100)
      setUnits(data)
      hasFetched.current = true // Mark as fetched
    } catch (err) {
      const error = err instanceof Error ? err : new Error("Failed to fetch carbon footprint units")
      setError(error)
      // Fallback to empty array on error
      setUnits([])
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    // Only fetch if enabled AND we haven't fetched before
    if (enabled && !hasFetched.current) {
      fetchUnits()
    }
  }, [enabled, fetchUnits])

  return {
    units,
    loading,
    error,
    refetch: fetchUnits,
  }
}
