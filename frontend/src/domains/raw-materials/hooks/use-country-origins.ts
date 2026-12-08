"use client"

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  getRawMaterialCountryOrigins,
  createRawMaterialCountryOrigin,
  updateRawMaterialCountryOrigin,
  deleteRawMaterialCountryOrigin,
  getCountries,
  type CreateRawMaterialCountryOriginRequest,
  type UpdateRawMaterialCountryOriginRequest,
} from "@/domains/raw-materials/api/country-origins"
import type { RawMaterialCountryOrigin, Country } from "@/shared/types"

// ============================================================================
// Types
// ============================================================================

interface UseCountryOriginsReturn {
  countryOrigins: RawMaterialCountryOrigin[]
  availableCountries: Country[]
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
  create: (data: CreateRawMaterialCountryOriginRequest) => Promise<void>
  update: (id: string, data: UpdateRawMaterialCountryOriginRequest) => Promise<void>
  remove: (id: string) => Promise<void>
}

// ============================================================================
// Custom Hook
// ============================================================================

/**
 * Custom hook to manage raw material country origins
 */
export function useCountryOrigins(rawMaterialId: string): UseCountryOriginsReturn {
  const [countryOrigins, setCountryOrigins] = useState<RawMaterialCountryOrigin[]>([])
  const [availableCountries, setAvailableCountries] = useState<Country[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  // Fetch country origins from backend
  const fetchData = useCallback(async () => {
    if (!rawMaterialId) {
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)

      const [originsData, countriesData] = await Promise.all([
        getRawMaterialCountryOrigins(rawMaterialId).catch((err: any) => {
          const status = err?.status ?? err?.response?.status
          if (status === 404) {
            return []
          }
          throw err
        }),
        getCountries(),
      ])

      setCountryOrigins(originsData)
      setAvailableCountries(countriesData)
    } catch (err: any) {
      const status = err?.status ?? err?.response?.status
      if (status === 404) {
        setCountryOrigins([])
        setError(null)
      } else {
        const errorMessage = err?.response?.data?.detail || err?.message || "Failed to fetch country origins"
        setError(err instanceof Error ? err : new Error(errorMessage))
        toast.error(errorMessage)
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  // Create country origin entry
  const create = useCallback(
    async (data: CreateRawMaterialCountryOriginRequest) => {
      try {
        setLoading(true)
        await createRawMaterialCountryOrigin(rawMaterialId, data)
        toast.success("Country origin added successfully")
        await fetchData()
      } catch (err: any) {
        const errorMessage = err?.response?.data?.detail || err?.message || "Failed to add country origin"
        toast.error(errorMessage)
        throw err
      } finally {
        setLoading(false)
      }
    },
    [rawMaterialId, fetchData]
  )

  // Update country origin entry
  const update = useCallback(
    async (id: string, data: UpdateRawMaterialCountryOriginRequest) => {
      try {
        setLoading(true)
        await updateRawMaterialCountryOrigin(rawMaterialId, id, data)
        toast.success("Country origin updated successfully")
        await fetchData()
      } catch (err: any) {
        const errorMessage = err?.response?.data?.detail || err?.message || "Failed to update country origin"
        toast.error(errorMessage)
        throw err
      } finally {
        setLoading(false)
      }
    },
    [rawMaterialId, fetchData]
  )

  // Delete country origin entry
  const remove = useCallback(
    async (id: string) => {
      try {
        setLoading(true)
        await deleteRawMaterialCountryOrigin(rawMaterialId, id)
        toast.success("Country origin removed successfully")
        await fetchData()
      } catch (err: any) {
        const errorMessage = err?.response?.data?.detail || err?.message || "Failed to remove country origin"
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
    countryOrigins,
    availableCountries,
    loading,
    error,
    refetch: fetchData,
    create,
    update,
    remove,
  }
}
