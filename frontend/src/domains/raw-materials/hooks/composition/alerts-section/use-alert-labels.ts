/**
 * useAlertLabels Hook
 *
 * Fetches and manages alert label reference data for dropdowns.
 */

import { useState, useEffect, useCallback } from "react"
import {
  getAlertLabels,
  type AlertLabelResponse,
} from "@/domains/raw-materials/api/alert-labels"

// ============================================================================
// Types
// ============================================================================

export interface UseAlertLabelsReturn {
  /** List of alert labels */
  alertLabels: AlertLabelResponse[]
  /** Whether data is loading */
  loading: boolean
  /** Error if any occurred */
  error: Error | null
  /** Refetch alert labels */
  refetch: () => Promise<void>
}

// ============================================================================
// Hook
// ============================================================================

/**
 * useAlertLabels Hook
 *
 * Fetches alert label reference data for use in dropdowns.
 *
 * @returns Alert labels state and operations
 */
export function useAlertLabels(): UseAlertLabelsReturn {
  const [alertLabels, setAlertLabels] = useState<AlertLabelResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const fetchAlertLabels = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const response = await getAlertLabels(0, 100)
      setAlertLabels(response.content)
    } catch (err: unknown) {
      setError(err instanceof Error ? err : new Error("Failed to fetch alert labels"))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchAlertLabels()
  }, [fetchAlertLabels])

  return {
    alertLabels,
    loading,
    error,
    refetch: fetchAlertLabels,
  }
}
