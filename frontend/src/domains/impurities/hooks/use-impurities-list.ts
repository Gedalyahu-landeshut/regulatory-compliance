/**
 * Custom hook for managing impurities list
 *
 * Handles data fetching, state management, and CRUD operations for impurity entries.
 */

"use client"

import { useState, useEffect, useCallback } from "react"
import * as React from "react"
import { toast } from "sonner"
import {
  getImpurityEntries,
  createImpurity,
  updateImpurity,
  deleteImpurity,
  type ImpuritySearchCriteria,
  type CreateImpurityRequest,
  type UpdateImpurityRequest,
} from "../api/impurities"
import type { Impurity } from "@/domains/impurities/types"

interface UseImpuritiesListReturn {
  impurities: Impurity[]
  loading: boolean
  error: Error | null
  // Pagination state from backend
  totalElements: number
  totalPages: number
  currentPage: number
  pageSize: number
  setPageSize: (size: number) => void
  // Functions
  refetch: (sort?: { field: string; direction: "asc" | "desc" }) => Promise<void>
  nextPage: () => void
  previousPage: () => void
  createEntry: (data: CreateImpurityRequest) => Promise<Impurity>
  updateEntry: (id: string, data: UpdateImpurityRequest) => Promise<Impurity>
  deleteEntry: (id: string) => Promise<void>
}

interface UseImpuritiesListOptions {
  searchTerm?: string
  textOperator?: "STARTS_WITH" | "CONTAINS"
  sort?: { field: string; direction: "asc" | "desc" }
  initialPageSize?: number
}

export function useImpuritiesList(
  options?: UseImpuritiesListOptions
): UseImpuritiesListReturn {
  const [impurities, setImpurities] = useState<Impurity[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [currentSort, setCurrentSort] = useState<{ field: string; direction: "asc" | "desc" } | undefined>(options?.sort)

  // Pagination state
  const [currentPage, setCurrentPage] = useState(0)
  const [pageSize, setPageSize] = useState(options?.initialPageSize || 20)
  const [totalElements, setTotalElements] = useState(0)
  const [totalPages, setTotalPages] = useState(0)

  // Convert generic searchTerm to structured criteria
  // The backend supports searching by text (matches name, casNumber, or comment)
  const criteria: ImpuritySearchCriteria | undefined = React.useMemo(() => {
    if (!options?.searchTerm?.trim()) return undefined
    return {
      text: options.searchTerm,
      textOperator: options.textOperator,
    }
  }, [options?.searchTerm, options?.textOperator])

  // Create a stable criteria string for comparison
  const criteriaKey = React.useMemo(
    () => `${criteria?.text || ""}|${criteria?.textOperator || ""}`,
    [criteria?.text, criteria?.textOperator]
  )

  // Ref to store the current sort to avoid stale closures
  const currentSortRef = React.useRef(currentSort)
  currentSortRef.current = currentSort

  const fetchEntries = useCallback(async (
    page: number,
    size: number,
    searchCriteria: ImpuritySearchCriteria | undefined,
    sort?: { field: string; direction: "asc" | "desc" }
  ) => {
    try {
      setLoading(true)
      setError(null)

      let sortToUse: { field: string; direction: "asc" | "desc" } | undefined

      if (sort !== undefined) {
        // Explicit sort parameter provided
        sortToUse = sort
        setCurrentSort(sort)
      } else {
        // No sort provided, use current sort from ref
        sortToUse = currentSortRef.current
      }

      const response = await getImpurityEntries(searchCriteria, page, size, sortToUse)

      // Extract the content array and pagination info
      setImpurities(response.content)
      setTotalElements(response.page.totalElements)
      setTotalPages(response.page.totalPages)
      setCurrentPage(response.page.number)
    } catch (err) {
      const error =
        err instanceof Error ? err : new Error("Failed to fetch impurities")
      setError(error)
      setImpurities([])
      setTotalElements(0)
      setTotalPages(0)
      toast.error(error.message)
    } finally {
      setLoading(false)
    }
  }, [])

  // Effect to fetch when criteria changes - reset to page 0
  useEffect(() => {
    setCurrentPage(0)
    fetchEntries(0, pageSize, criteria)
  }, [criteriaKey, fetchEntries, pageSize, criteria])

  // Track previous pageSize to detect changes
  const prevPageSizeRef = React.useRef(pageSize)
  useEffect(() => {
    // Only reset to page 0 when pageSize actually changes (not on initial mount)
    if (prevPageSizeRef.current !== pageSize) {
      prevPageSizeRef.current = pageSize
      setCurrentPage(0)
      fetchEntries(0, pageSize, criteria)
    }
  }, [pageSize, fetchEntries, criteria])

  // Pagination functions
  const nextPage = useCallback(() => {
    if (currentPage < totalPages - 1) {
      const newPage = currentPage + 1
      setCurrentPage(newPage)
      fetchEntries(newPage, pageSize, criteria)
    }
  }, [currentPage, totalPages, fetchEntries, pageSize, criteria])

  const previousPage = useCallback(() => {
    if (currentPage > 0) {
      const newPage = currentPage - 1
      setCurrentPage(newPage)
      fetchEntries(newPage, pageSize, criteria)
    }
  }, [currentPage, fetchEntries, pageSize, criteria])

  const createEntry = useCallback(
    async (data: CreateImpurityRequest): Promise<Impurity> => {
      try {
        // Sanitize data: trim whitespace from CAS numbers and comment
        const sanitizedData = {
          ...data,
          casNumbers: data.casNumbers?.map(cas => cas.trim()).filter(cas => cas.length > 0) || [],
          comment: data.comment?.trim() || null,
        }
        const newEntry = await createImpurity(sanitizedData)
        toast.success("Impurity created successfully")
        // Refetch from backend to get the complete updated list
        await fetchEntries(currentPage, pageSize, criteria)
        return newEntry
      } catch (err) {
        // Re-throw the original error to preserve ApiError structure with problemDetail
        // The form dialog will handle field-level validation errors (400)
        // The api-client interceptor already showed a toast, so don't show duplicate
        throw err
      }
    },
    [fetchEntries, currentPage, pageSize, criteria]
  )

  const updateEntry = useCallback(
    async (id: string, data: UpdateImpurityRequest): Promise<Impurity> => {
      try {
        // Only send fields that should be updated (Optional semantics)
        const sanitizedData: UpdateImpurityRequest = {}

        if (data.name !== undefined) {
          sanitizedData.name = data.name
        }

        if (data.casNumbers !== undefined) {
          // Sanitize: trim whitespace and filter empty strings
          sanitizedData.casNumbers = data.casNumbers
            .map(cas => cas.trim())
            .filter(cas => cas.length > 0)
        }

        if (data.comment !== undefined) {
          sanitizedData.comment = data.comment?.trim() || null
        }

        const updatedEntry = await updateImpurity(id, sanitizedData)
        toast.success("Impurity updated successfully")
        // Refetch from backend to get the complete updated list
        await fetchEntries(currentPage, pageSize, criteria)
        return updatedEntry
      } catch (err) {
        // Re-throw the original error to preserve ApiError structure with problemDetail
        // The form dialog will handle field-level validation errors (400)
        // The api-client interceptor already showed a toast, so don't show duplicate
        throw err
      }
    },
    [fetchEntries, currentPage, pageSize, criteria]
  )

  const deleteEntry = useCallback(
    async (id: string): Promise<void> => {
      try {
        await deleteImpurity(id)
        toast.success("Impurity deleted successfully")
        // Refetch from backend to get the complete updated list
        await fetchEntries(currentPage, pageSize, criteria)
      } catch (err) {
        const error =
          err instanceof Error ? err : new Error("Failed to delete impurity")
        toast.error(error.message)
        throw error
      }
    },
    [fetchEntries, currentPage, pageSize, criteria]
  )

  // Create a stable refetch function that uses current state
  const refetch = useCallback((sort?: { field: string; direction: "asc" | "desc" }) => {
    return fetchEntries(currentPage, pageSize, criteria, sort)
  }, [fetchEntries, currentPage, pageSize, criteria])

  return {
    impurities,
    loading,
    error,
    totalElements,
    totalPages,
    currentPage,
    pageSize,
    setPageSize,
    refetch,
    nextPage,
    previousPage,
    createEntry,
    updateEntry,
    deleteEntry,
  }
}
