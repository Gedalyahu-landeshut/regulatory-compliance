"use client"

import { useCallback, useEffect, useState } from "react"
import { toast } from "sonner"
import {
  createReferenceDataItem,
  deleteReferenceDataItem,
  fetchReferenceDataList,
  updateReferenceDataItem,
} from "../api/reference-data"
import { EntityConfig, ReferenceDataItem, ReferenceDataSearchCriteria } from "../types"

export interface UseReferenceDataListResult {
  items: ReferenceDataItem[]
  loading: boolean
  error: string | null
  currentPage: number
  totalPages: number
  pageSize: number
  totalElements: number
  refetch: () => Promise<void>
  createItem: (payload: Partial<ReferenceDataItem>) => Promise<ReferenceDataItem>
  updateItem: (id: string, payload: Partial<ReferenceDataItem>) => Promise<ReferenceDataItem>
  deleteItem: (id: string) => Promise<void>
}

/**
 * Generic hook for managing reference data lists with pagination and CRUD operations
 */
export function useReferenceDataList(
  config: EntityConfig,
  criteria: ReferenceDataSearchCriteria,
  enabled: boolean = true
): UseReferenceDataListResult {
  const [items, setItems] = useState<ReferenceDataItem[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [pageInfo, setPageInfo] = useState({
    size: 0,
    number: 0,
    totalElements: 0,
    totalPages: 0,
  })

  // Use JSON.stringify to avoid stale closure issues with dependency array
  const criteriaKey = JSON.stringify(criteria)

  const refetch = useCallback(async () => {
    if (!enabled) return

    setLoading(true)
    setError(null)

    try {
      const response = await fetchReferenceDataList(config, criteria)
      setItems(response.content)
      setPageInfo(response.page)
    } catch (err) {
      const message =
        err instanceof Error ? err.message : "Failed to fetch reference data"
      setError(message)
    } finally {
      setLoading(false)
    }
  }, [config, criteria, enabled])

  useEffect(() => {
    refetch()
  }, [criteriaKey, refetch])

  const createItem = useCallback(
    async (payload: Partial<ReferenceDataItem>) => {
      try {
        const result = await createReferenceDataItem(config, payload)
        toast.success(`${config.label} created successfully`)
        await refetch()
        return result
      } catch (err) {
        const message =
          err instanceof Error ? err.message : `Failed to create ${config.label}`
        toast.error(message)
        throw err
      }
    },
    [config, refetch]
  )

  const updateItem = useCallback(
    async (id: string, payload: Partial<ReferenceDataItem>) => {
      try {
        const result = await updateReferenceDataItem(config, id, payload)
        toast.success(`${config.label} updated successfully`)
        await refetch()
        return result
      } catch (err) {
        const message =
          err instanceof Error ? err.message : `Failed to update ${config.label}`
        toast.error(message)
        throw err
      }
    },
    [config, refetch]
  )

  const deleteItem = useCallback(
    async (id: string) => {
      try {
        await deleteReferenceDataItem(config, id)
        toast.success(`${config.label} deleted successfully`)
        await refetch()
      } catch (err) {
        const message =
          err instanceof Error ? err.message : `Failed to delete ${config.label}`
        toast.error(message)
        throw err
      }
    },
    [config, refetch]
  )

  return {
    items,
    loading,
    error,
    currentPage: pageInfo.number,
    totalPages: pageInfo.totalPages,
    pageSize: pageInfo.size,
    totalElements: pageInfo.totalElements,
    refetch,
    createItem,
    updateItem,
    deleteItem,
  }
}
