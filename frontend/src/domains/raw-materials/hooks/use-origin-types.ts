"use client"

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  getRawMaterialOrigins,
  createRawMaterialOrigin,
  updateRawMaterialOrigin,
  deleteRawMaterialOrigin,
  getMainOrigins,
  type CreateRawMaterialOriginRequest,
  type UpdateRawMaterialOriginRequest,
} from "@/domains/raw-materials/api/origin-types"
import type { RawMaterialOrigin, MainOrigin } from "@/shared/types"

// ============================================================================
// Types
// ============================================================================

interface UseOriginTypesReturn {
  origins: RawMaterialOrigin[]
  availableMainOrigins: MainOrigin[]
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
  create: (data: CreateRawMaterialOriginRequest) => Promise<void>
  update: (id: string, data: UpdateRawMaterialOriginRequest) => Promise<void>
  remove: (id: string) => Promise<void>
}

// ============================================================================
// Custom Hook
// ============================================================================

/**
 * Custom hook to manage raw material origins (Main Origins)
 */
export function useOriginTypes(rawMaterialId: string): UseOriginTypesReturn {
  const [origins, setOrigins] = useState<RawMaterialOrigin[]>([])
  const [availableMainOrigins, setAvailableMainOrigins] = useState<MainOrigin[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  // Fetch origins from backend
  const fetchData = useCallback(async () => {
    if (!rawMaterialId) {
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)

      const [originsData, mainOriginsData] = await Promise.all([
        getRawMaterialOrigins(rawMaterialId).catch((err: any) => {
          const status = err?.status ?? err?.response?.status
          if (status === 404) {
            return []
          }
          throw err
        }),
        getMainOrigins(0, 100),
      ])

      setOrigins(originsData)
      setAvailableMainOrigins(mainOriginsData)
    } catch (err: any) {
      const status = err?.status ?? err?.response?.status
      if (status === 404) {
        setOrigins([])
        setError(null)
      } else {
        const errorMessage = err?.response?.data?.detail || err?.message || "Failed to fetch origins"
        setError(err instanceof Error ? err : new Error(errorMessage))
        toast.error(errorMessage)
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  // Create origin entry
  const create = useCallback(
    async (data: CreateRawMaterialOriginRequest) => {
      try {
        setLoading(true)
        await createRawMaterialOrigin(rawMaterialId, data)
        toast.success("Origin added successfully")
        await fetchData()
      } catch (err: any) {
        const errorMessage = err?.response?.data?.detail || err?.message || "Failed to add origin"
        toast.error(errorMessage)
        throw err
      } finally {
        setLoading(false)
      }
    },
    [rawMaterialId, fetchData]
  )

  // Update origin entry
  const update = useCallback(
    async (id: string, data: UpdateRawMaterialOriginRequest) => {
      try {
        setLoading(true)
        await updateRawMaterialOrigin(rawMaterialId, id, data)
        toast.success("Origin updated successfully")
        await fetchData()
      } catch (err: any) {
        const errorMessage = err?.response?.data?.detail || err?.message || "Failed to update origin"
        toast.error(errorMessage)
        throw err
      } finally {
        setLoading(false)
      }
    },
    [rawMaterialId, fetchData]
  )

  // Delete origin entry
  const remove = useCallback(
    async (id: string) => {
      try {
        setLoading(true)
        await deleteRawMaterialOrigin(rawMaterialId, id)
        toast.success("Origin removed successfully")
        await fetchData()
      } catch (err: any) {
        const errorMessage = err?.response?.data?.detail || err?.message || "Failed to remove origin"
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
    origins,
    availableMainOrigins,
    loading,
    error,
    refetch: fetchData,
    create,
    update,
    remove,
  }
}
