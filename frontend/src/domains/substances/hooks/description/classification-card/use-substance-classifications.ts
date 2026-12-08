"use client"

import { useState, useEffect, useCallback } from "react"
import {
  getAvailableSubstanceClasses,
  type SubstanceClass,
} from "../../../api/classification"

/**
 * useSubstanceClassifications Hook
 *
 * Manages available classifications reference data.
 * - Fetches all available classifications from backend
 * - Handles loading and error states
 *
 * Note: Classifications are read-only reference data managed by the backend
 */
export function useSubstanceClassifications() {
  const [classifications, setClassifications] = useState<SubstanceClass[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  // Fetch available classifications
  const fetchClassifications = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const data = await getAvailableSubstanceClasses()
      setClassifications(data)
    } catch (err) {
      const message = err instanceof Error ? err.message : "Failed to fetch classifications"
      setError(new Error(message))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchClassifications()
  }, [fetchClassifications])

  return {
    classifications,
    loading,
    error,
    refetch: fetchClassifications,
  }
}
