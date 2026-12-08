"use client"

import { useState, useEffect, useCallback } from "react"
import { getSubstanceById } from "../../api/substances"

export interface SubstanceHeaderData {
  euName: string
  usName: string
}

/**
 * useSubstanceHeader Hook
 *
 * Manages fetching substance header data for layout display
 * - Handles loading and error states
 * - Skips fetching for new substances
 * - Returns header data with INCI names
 */
export function useSubstanceHeader(substanceId: string) {
  const [headerData, setHeaderData] = useState<SubstanceHeaderData | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const isNewSubstance = substanceId === "new"

  const fetchHeader = useCallback(async () => {
    // Skip fetching for new substances
    if (isNewSubstance) {
      setHeaderData(null)
      setLoading(false)
      setError(null)
      return
    }

    try {
      setLoading(true)
      setError(null)
      const substance = await getSubstanceById(substanceId)
      setHeaderData({
        euName: substance.euName,
        usName: substance.usName,
      })
    } catch (err) {
      setError(err instanceof Error ? err : new Error("Failed to fetch substance header"))
      setHeaderData(null)
    } finally {
      setLoading(false)
    }
  }, [substanceId, isNewSubstance])

  useEffect(() => {
    fetchHeader()
  }, [fetchHeader])

  return {
    headerData,
    loading,
    error,
    refetch: fetchHeader,
  }
}
