/**
 * Custom hook for managing impurity restrictions
 *
 * Handles data fetching, state management, and CRUD operations for impurity restrictions.
 */

"use client"

import { useState, useEffect, useCallback } from "react"
import * as React from "react"
import { toast } from "sonner"
import {
  getImpurityRestrictions,
  getImpurityRestrictionById,
  createImpurityRestriction,
  updateImpurityRestriction,
  deleteImpurityRestriction,
  type CreateImpurityRestrictionRequest,
  type UpdateImpurityRestrictionRequest,
} from "../api/impurity-restrictions"
import type { ImpurityRestriction } from "@/domains/impurities/types"

interface UseImpurityRestrictionsReturn {
  restrictions: ImpurityRestriction[]
  loading: boolean
  error: Error | null
  // Pagination state
  currentPage: number
  pageSize: number
  totalPages: number
  totalElements: number
  // Pagination controls
  nextPage: () => void
  previousPage: () => void
  setPageSize: (size: number) => void
  // Data operations
  refetch: (
    filters?: { restrictionListId?: string; search?: string },
    sort?: { field: string; direction: "asc" | "desc" }
  ) => Promise<void>
  createEntry: (data: CreateImpurityRestrictionRequest) => Promise<ImpurityRestriction>
  updateEntry: (id: string, data: UpdateImpurityRestrictionRequest) => Promise<ImpurityRestriction>
  deleteEntry: (id: string) => Promise<void>
}

export function useImpurityRestrictions(
  impurityId: string
): UseImpurityRestrictionsReturn {
  const [restrictions, setRestrictions] = useState<ImpurityRestriction[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  // Pagination state
  const [currentPage, setCurrentPage] = useState(0)
  const [pageSize, setPageSizeState] = useState(20)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)

  const fetchRestrictions = useCallback(
    async (
      filters?: { restrictionListId?: string; search?: string },
      sort?: { field: string; direction: "asc" | "desc" }
    ) => {
      try {
        setLoading(true)
        setError(null)
        const response = await getImpurityRestrictions(
          impurityId,
          filters,
          sort,
          currentPage,
          pageSize
        )
        setRestrictions(response.content)
        setTotalPages(response.page.totalPages)
        setTotalElements(response.page.totalElements)
      } catch (err) {
        const error =
          err instanceof Error ? err : new Error("Failed to fetch restrictions")
        setError(error)
        setRestrictions([])
        toast.error(error.message)
      } finally {
        setLoading(false)
      }
    },
    [impurityId, currentPage, pageSize]
  )

  useEffect(() => {
    if (impurityId) {
      fetchRestrictions()
    }
  }, [impurityId, fetchRestrictions])

  const createEntry = useCallback(
    async (data: CreateImpurityRestrictionRequest): Promise<ImpurityRestriction> => {
      const newEntry = await createImpurityRestriction(impurityId, data)
      // Refetch from backend to get the complete updated list
      await fetchRestrictions()
      // Only show success toast after both create and refetch succeed
      toast.success("Restriction created successfully")
      return newEntry
    },
    [impurityId, fetchRestrictions]
  )

  const updateEntry = useCallback(
    async (id: string, data: UpdateImpurityRestrictionRequest): Promise<ImpurityRestriction> => {
      const updatedEntry = await updateImpurityRestriction(impurityId, id, data)
      // Refetch from backend to get the complete updated list
      await fetchRestrictions()
      // Only show success toast after both update and refetch succeed
      toast.success("Restriction updated successfully")
      return updatedEntry
    },
    [impurityId, fetchRestrictions]
  )

  const deleteEntry = useCallback(
    async (id: string): Promise<void> => {
      try {
        await deleteImpurityRestriction(impurityId, id)
        toast.success("Restriction deleted successfully")
        // Refetch from backend to get the complete updated list
        await fetchRestrictions()
      } catch (err) {
        // Re-throw the original error to preserve ApiError structure with problemDetail
        // The api-client interceptor already showed a toast notification
        throw err
      }
    },
    [impurityId, fetchRestrictions]
  )

  // Pagination controls
  const nextPage = useCallback(() => {
    if (currentPage < totalPages - 1) {
      setCurrentPage((prev) => prev + 1)
    }
  }, [currentPage, totalPages])

  const previousPage = useCallback(() => {
    if (currentPage > 0) {
      setCurrentPage((prev) => prev - 1)
    }
  }, [currentPage])

  const setPageSize = useCallback((size: number) => {
    setPageSizeState(size)
    setCurrentPage(0) // Reset to first page when changing page size
  }, [])

  return {
    restrictions,
    loading,
    error,
    // Pagination state
    currentPage,
    pageSize,
    totalPages,
    totalElements,
    // Pagination controls
    nextPage,
    previousPage,
    setPageSize,
    // Data operations
    refetch: fetchRestrictions,
    createEntry,
    updateEntry,
    deleteEntry,
  }
}
