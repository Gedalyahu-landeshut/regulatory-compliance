/**
 * useRestrictions Hook
 *
 * Manages regulatory restrictions data and operations for a substance
 * Handles pagination, filtering, and CRUD operations with optimistic updates
 */
"use client"

import { useState, useEffect, useCallback } from "react"
import {
  getSubstanceRestrictions,
  createSubstanceRestriction,
  updateSubstanceRestriction,
  deleteSubstanceRestriction,
  type SubstanceRestrictionResponse,
  type CreateSubstanceRestrictionRequest,
  type UpdateSubstanceRestrictionRequest,
} from "../../api/restrictions"

interface UseRestrictionsOptions {
  page?: number
  size?: number
  country?: string
  substanceRestrictionType?: string
}

interface UseRestrictionsReturn {
  restrictions: SubstanceRestrictionResponse[]
  total: number
  totalPages: number
  currentPage: number
  pageSize: number
  loading: boolean
  error: Error | null
  create: (data: CreateSubstanceRestrictionRequest) => Promise<SubstanceRestrictionResponse>
  update: (restrictionId: string, data: UpdateSubstanceRestrictionRequest) => Promise<SubstanceRestrictionResponse>
  remove: (restrictionId: string) => Promise<void>
  refetch: (options?: Partial<UseRestrictionsOptions>) => Promise<void>
}

export function useRestrictions(
  substanceId: string,
  options: UseRestrictionsOptions = {}
): UseRestrictionsReturn {
  const [restrictions, setRestrictions] = useState<SubstanceRestrictionResponse[]>([])
  const [pagination, setPagination] = useState({
    total: 0,
    totalPages: 0,
    currentPage: options.page || 0,
    pageSize: options.size || 20,
  })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [filterOptions, setFilterOptions] = useState(options)

  // Fetch restrictions with current pagination and filters
  const fetchRestrictions = useCallback(
    async (fetchOptions?: Partial<UseRestrictionsOptions>) => {
      if (!substanceId || substanceId === "new") {
        setRestrictions([])
        setLoading(false)
        return
      }

      try {
        setLoading(true)
        setError(null)

        const opts = fetchOptions ? { ...filterOptions, ...fetchOptions } : filterOptions
        setFilterOptions(opts)

        const response = await getSubstanceRestrictions(
          substanceId,
          opts.page || 0,
          opts.size || 20,
          opts.country,
          opts.substanceRestrictionType
        )

        setRestrictions(response.content)
        setPagination({
          total: (response as any).page?.totalElements || response.totalElements || 0,
          totalPages: (response as any).page?.totalPages || response.totalPages || 0,
          currentPage: (response as any).page?.number ?? response.number ?? 0,
          pageSize: (response as any).page?.size || response.size || 20,
        })
      } catch (err) {
        setError(err instanceof Error ? err : new Error("Failed to fetch restrictions"))
        setRestrictions([])
      } finally {
        setLoading(false)
      }
    },
    [substanceId, filterOptions]
  )

  // Initial fetch
  useEffect(() => {
    fetchRestrictions()
  }, [fetchRestrictions])

  // Create restriction and refetch
  const create = useCallback(
    async (data: CreateSubstanceRestrictionRequest) => {
      const response = await createSubstanceRestriction(substanceId, data)
      // Refetch to update list (could also optimistically add)
      await fetchRestrictions()
      return response
    },
    [substanceId, fetchRestrictions]
  )

  // Update restriction and refetch
  const update = useCallback(
    async (restrictionId: string, data: UpdateSubstanceRestrictionRequest) => {
      const response = await updateSubstanceRestriction(substanceId, restrictionId, data)
      // Optimistically update in list
      setRestrictions((prev) =>
        prev.map((r) => (r.id === restrictionId ? response : r))
      )
      return response
    },
    [substanceId]
  )

  // Delete restriction and refetch
  const remove = useCallback(
    async (restrictionId: string) => {
      await deleteSubstanceRestriction(substanceId, restrictionId)
      // Optimistically remove from list
      setRestrictions((prev) => prev.filter((r) => r.id !== restrictionId))
      setPagination((prev) => ({
        ...prev,
        total: prev.total - 1,
      }))
    },
    [substanceId]
  )

  return {
    restrictions,
    total: pagination.total,
    totalPages: pagination.totalPages,
    currentPage: pagination.currentPage,
    pageSize: pagination.pageSize,
    loading,
    error,
    create,
    update,
    remove,
    refetch: fetchRestrictions,
  }
}
