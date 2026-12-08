"use client"

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  getRawMaterialSustainabilityComponents,
  createRawMaterialSustainabilityComponent,
  updateRawMaterialSustainabilityComponent,
  deleteRawMaterialSustainabilityComponent,
  type CreateRawMaterialSustainabilityComponentRequest,
  type UpdateRawMaterialSustainabilityComponentRequest,
} from "@/domains/raw-materials/api/sustainability-components"
import { getCountries } from "@/domains/raw-materials/api/country-origins"
import type { RawMaterialSustainabilityComponent, Country } from "@/shared/types"

// ============================================================================
// Types
// ============================================================================

interface UseSustainabilityComponentsReturn {
  components: RawMaterialSustainabilityComponent[]
  availableCountries: Country[]
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
  create: (data: CreateRawMaterialSustainabilityComponentRequest) => Promise<void>
  update: (id: string, data: UpdateRawMaterialSustainabilityComponentRequest) => Promise<void>
  remove: (id: string) => Promise<void>
}

// ============================================================================
// Custom Hook
// ============================================================================

/**
 * Custom hook to manage raw material sustainability components
 */
export function useSustainabilityComponents(
  rawMaterialId: string
): UseSustainabilityComponentsReturn {
  const [components, setComponents] = useState<RawMaterialSustainabilityComponent[]>([])
  const [availableCountries, setAvailableCountries] = useState<Country[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  // Fetch sustainability components from backend
  const fetchData = useCallback(async () => {
    if (!rawMaterialId) {
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)

      const [componentsData, countriesData] = await Promise.all([
        getRawMaterialSustainabilityComponents(rawMaterialId).catch((err: any) => {
          const status = err?.status ?? err?.response?.status
          if (status === 404) {
            return []
          }
          throw err
        }),
        getCountries(),
      ])

      setComponents(componentsData)
      setAvailableCountries(countriesData)
    } catch (err: any) {
      const status = err?.status ?? err?.response?.status
      if (status === 404) {
        setComponents([])
        setError(null)
      } else {
        const errorMessage =
          err?.response?.data?.detail || err?.message || "Failed to fetch sustainability components"
        setError(err instanceof Error ? err : new Error(errorMessage))
        toast.error(errorMessage)
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  // Create sustainability component entry
  const create = useCallback(
    async (data: CreateRawMaterialSustainabilityComponentRequest) => {
      try {
        setLoading(true)
        await createRawMaterialSustainabilityComponent(rawMaterialId, data)
        toast.success("Sustainability component added successfully")
        await fetchData()
      } catch (err: any) {
        const errorMessage =
          err?.response?.data?.detail || err?.message || "Failed to add sustainability component"
        toast.error(errorMessage)
        throw err
      } finally {
        setLoading(false)
      }
    },
    [rawMaterialId, fetchData]
  )

  // Update sustainability component entry
  const update = useCallback(
    async (id: string, data: UpdateRawMaterialSustainabilityComponentRequest) => {
      try {
        setLoading(true)
        await updateRawMaterialSustainabilityComponent(rawMaterialId, id, data)
        toast.success("Sustainability component updated successfully")
        await fetchData()
      } catch (err: any) {
        const errorMessage =
          err?.response?.data?.detail || err?.message || "Failed to update sustainability component"
        toast.error(errorMessage)
        throw err
      } finally {
        setLoading(false)
      }
    },
    [rawMaterialId, fetchData]
  )

  // Delete sustainability component entry
  const remove = useCallback(
    async (id: string) => {
      try {
        setLoading(true)
        await deleteRawMaterialSustainabilityComponent(rawMaterialId, id)
        toast.success("Sustainability component removed successfully")
        await fetchData()
      } catch (err: any) {
        const errorMessage =
          err?.response?.data?.detail || err?.message || "Failed to remove sustainability component"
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
    components,
    availableCountries,
    loading,
    error,
    refetch: fetchData,
    create,
    update,
    remove,
  }
}
