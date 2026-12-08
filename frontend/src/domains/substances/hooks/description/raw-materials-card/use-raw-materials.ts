"use client"

import { useState, useEffect, useCallback } from "react"
import { getRawMaterials, type RawMaterialItem } from "../../../api/raw-materials"
import type { ApiError } from "@/shared/lib/api-client"

export function useRawMaterials(substanceId: string) {
  const [data, setData] = useState<RawMaterialItem[]>([])
  const [count, setCount] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const isNewSubstance = substanceId === "new"

  const fetchData = useCallback(async () => {
    // Skip fetching for new substances
    if (isNewSubstance) {
      setData([])
      setCount(0)
      setLoading(false)
      setError(null)
      return
    }

    try {
      setLoading(true)
      setError(null)
      const materials = await getRawMaterials(substanceId)
      setData(materials)
      setCount(materials.length)
    } catch (err) {
      // 404 means no raw materials - this is normal, not an error
      const apiError = err as ApiError
      if (apiError.status === 404) {
        setData([])
        setCount(0)
        setError(null)
      } else {
        setError(err instanceof Error ? err : new Error("Failed to fetch raw materials"))
        setData([])
        setCount(0)
      }
    } finally {
      setLoading(false)
    }
  }, [substanceId, isNewSubstance])

  useEffect(() => {
    fetchData()
  }, [fetchData])

  return {
    data,
    count,
    loading,
    error,
    refetch: fetchData,
  }
}
