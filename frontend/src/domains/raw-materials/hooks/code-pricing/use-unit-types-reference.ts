"use client"

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import { getUnitTypes, type UnitType } from "@/domains/raw-materials/api/unit-types"

// ============================================================================
// Types
// ============================================================================

interface UseUnitTypesReferenceReturn {
  /** All available unit types from reference data */
  unitTypes: UnitType[]
  /** Loading state */
  loading: boolean
  /** Error state */
  error: Error | null
  /** Refetch unit types from server */
  refetch: () => Promise<void>
}

// ============================================================================
// Hook
// ============================================================================

/**
 * useUnitTypesReference Hook
 *
 * Fetches unit type reference data from the backend. Pass `codes` to have the server return only
 * those types — the pricing screens want weight and volume alone, and ask for them rather than
 * pulling every type down to filter here. Omit it for the full list.
 *
 * Consumers, and they are not equally forgiving:
 *
 * 1. `add-edit-specification-dialog` — a UI-only filter that narrows its unit dropdown. The
 *    chosen type is never persisted, so an empty list only costs the filter.
 * 2. `site-codes-card` (MP-656) — narrows the Sites & Suppliers Price Unit dropdown to
 *    weight and volume units, and that dropdown writes `rawmaterial_site.unit_id`. An empty
 *    list there leaves a persisted field with nothing to pick, so the card reports the
 *    failure rather than rendering an unexplained empty dropdown.
 *
 * Both read `error`/`loading`; keep returning them. A non-404 failure leaves `unitTypes` at
 * `[]` AND sets `error` — consumer 2 depends on being able to tell that apart from a
 * legitimately empty list.
 *
 * Handles 404 as an empty list (defensively — `UnitTypeController` maps this path, so a 404
 * is not a route this endpoint currently returns).
 *
 * @returns Unit types data and refetch function
 *
 * @example
 * const { unitTypes, loading, error } = useUnitTypesReference()
 */
export function useUnitTypesReference(codes?: readonly string[]): UseUnitTypesReferenceReturn {
  const [unitTypes, setUnitTypes] = useState<UnitType[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  // Join so a caller can pass an inline array literal without re-fetching on every render.
  const codesKey = codes?.join(",") ?? ""

  const fetchUnitTypes = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      const data = await getUnitTypes(codesKey ? { codes: codesKey.split(",") } : undefined)
      setUnitTypes(data)
    } catch (err: unknown) {
      const apiErr = err as { status?: number; response?: { status?: number }; message?: string }
      const status = apiErr?.status ?? apiErr?.response?.status

      // Handle 404 as "no unit types exist yet" (not an error)
      if (status === 404) {
        setUnitTypes([])
        setError(null)
      } else {
        const errorMessage = apiErr?.message || "Failed to fetch unit types"
        setError(err instanceof Error ? err : new Error(errorMessage))
        toast.error(errorMessage)
      }
    } finally {
      setLoading(false)
    }
  }, [codesKey])

  // Initial fetch on mount
  useEffect(() => {
    fetchUnitTypes()
  }, [fetchUnitTypes])

  return {
    unitTypes,
    loading,
    error,
    refetch: fetchUnitTypes,
  }
}
