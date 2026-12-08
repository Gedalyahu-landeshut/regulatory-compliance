/**
 * Custom hook for managing INCI list with server-side pagination
 *
 * Handles data fetching, state management, pagination, and CRUD operations for INCI entries.
 */

"use client"

import { useState, useEffect, useCallback, useRef } from "react"
import * as React from "react"
import { toast } from "sonner"
import {
  getInciEntries,
  createInci,
  updateInci,
  deleteInci,
  type InciSearchCriteriaWithSorting,
} from "../api/inci"
import type { InciResponse, InciSearchCriteria, CreateInciRequest, UpdateInciRequest } from "@/domains/inci/types"

interface UseInciListReturn {
  entries: InciResponse[]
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
  setSort: (field: string, direction: "asc" | "desc") => void
  // CRUD operations
  refetch: () => Promise<void>
  createEntry: (data: CreateInciRequest) => Promise<InciResponse>
  updateEntry: (id: string, data: UpdateInciRequest) => Promise<InciResponse>
  deleteEntry: (id: string) => Promise<void>
}

interface UseInciListOptions {
  criteria?: InciSearchCriteria
  initialPage?: number
  initialPageSize?: number
}

export function useInciList({
  criteria,
  initialPage = 0,
  initialPageSize = 20,
}: UseInciListOptions = {}): UseInciListReturn {
  const [entries, setEntries] = useState<InciResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  // Pagination state
  const [currentPage, setCurrentPage] = useState(initialPage)
  const [pageSize, setPageSizeState] = useState(initialPageSize)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [currentSortField, setCurrentSortField] = useState("name")
  const [currentSortDirection, setCurrentSortDirection] = useState<"asc" | "desc">("asc")

  // Create a stable criteria string for comparison
  const criteriaKey = React.useMemo(
    () =>
      JSON.stringify({
        searchTerm: criteria?.searchTerm,
        textOperator: criteria?.textOperator,
        euInventorySource: criteria?.euInventorySource,
        usInventorySource: criteria?.usInventorySource,
        hasAnnexReference: criteria?.hasAnnexReference,
      }),
    [
      criteria?.searchTerm,
      criteria?.textOperator,
      criteria?.euInventorySource,
      criteria?.usInventorySource,
      criteria?.hasAnnexReference,
    ]
  )

  // Fetch entries from API
  const fetchEntries = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const criteriaObj: InciSearchCriteria = JSON.parse(criteriaKey || '{}')

      const response = await getInciEntries(
        criteriaObj,
        currentPage,
        pageSize,
        currentSortField,
        currentSortDirection
      )

      // Transform backend format to hook state
      setEntries(response.content)
      setTotalPages(response.page.totalPages)
      setTotalElements(response.page.totalElements)
    } catch (err) {
      const error = err instanceof Error ? err : new Error("Failed to fetch INCI entries")
      setError(error)
      setEntries([])
      toast.error(error.message)
    } finally {
      setLoading(false)
    }
  }, [criteriaKey, currentPage, pageSize, currentSortField, currentSortDirection])

  // Fetch when any dependency changes
  useEffect(() => {
    fetchEntries()
  }, [fetchEntries])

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

  const setSort = useCallback((field: string, direction: "asc" | "desc") => {
    setCurrentSortField(field)
    setCurrentSortDirection(direction)
  }, [])

  const createEntry = useCallback(
    async (data: CreateInciRequest): Promise<InciResponse> => {
      try {
        const newEntry = await createInci(data)
        toast.success("INCI created successfully")
        await fetchEntries()
        return newEntry
      } catch (err) {
        const error = err instanceof Error ? err : new Error("Failed to create INCI entry")
        toast.error(error.message)
        throw error
      }
    },
    [fetchEntries]
  )

  const updateEntry = useCallback(
    async (id: string, data: UpdateInciRequest): Promise<InciResponse> => {
      try {
        const updatedEntry = await updateInci(id, data)
        toast.success("INCI updated successfully")
        await fetchEntries()
        return updatedEntry
      } catch (err) {
        const error = err instanceof Error ? err : new Error("Failed to update INCI entry")
        toast.error(error.message)
        throw error
      }
    },
    [fetchEntries]
  )

  const deleteEntry = useCallback(
    async (id: string): Promise<void> => {
      try {
        await deleteInci(id)
        toast.success("INCI deleted successfully")
        await fetchEntries()
      } catch (err) {
        const error = err instanceof Error ? err : new Error("Failed to delete INCI entry")
        toast.error(error.message)
        throw error
      }
    },
    [fetchEntries]
  )

  return {
    entries,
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
    setSort,
    // CRUD operations
    refetch: fetchEntries,
    createEntry,
    updateEntry,
    deleteEntry,
  }
}

