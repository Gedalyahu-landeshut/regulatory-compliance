/**
 * Custom hook for managing Raw Material list
 *
 * Handles data fetching, state management, and CRUD operations for Raw Material entries.
 */

"use client"

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  getRawMaterials,
  createRawMaterial,
  updateRawMaterial,
  deleteRawMaterial,
  type CreateRawMaterialRequest,
  type UpdateRawMaterialRequest,
} from "@/domains/raw-materials/api/raw-materials"
import type { RawMaterial } from "@/domains/raw-materials/models"

export interface RawMaterialSearchCriteria {
  searchTerm?: string
  page?: number
  size?: number
  sort?: string
  siteCode?: string | null
  supplierCode?: string | null
  rawMaterialCode?: string | null
  status?: string | "all"
  internalStatusCode?: string | null
}

// Re-export types for convenience
export type { CreateRawMaterialRequest, UpdateRawMaterialRequest }

interface UseRawMaterialListReturn {
  materials: RawMaterial[]
  loading: boolean
  error: Error | null
  // Pagination metadata
  currentPage: number
  totalPages: number
  pageSize: number
  totalElements: number
  refetch: () => Promise<void>
  createEntry: (data: CreateRawMaterialRequest) => Promise<RawMaterial>
  updateEntry: (id: string, data: UpdateRawMaterialRequest) => Promise<RawMaterial>
  deleteEntry: (id: string) => Promise<void>
}

export function useRawMaterialList(criteria?: RawMaterialSearchCriteria): UseRawMaterialListReturn {
  const [materials, setMaterials] = useState<RawMaterial[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  // Pagination state
  const [currentPage, setCurrentPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [pageSize, setPageSize] = useState(50)
  const [totalElements, setTotalElements] = useState(0)

  const fetchMaterials = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      const page = criteria?.page ?? 0
      const size = criteria?.size ?? 50
      const searchTerm = criteria?.searchTerm?.trim() || undefined

      // Determine which status filter to use (prefer internalStatusCode from dropdown)
      const statusFilter = criteria?.internalStatusCode?.trim() ||
        (criteria?.status !== "all" ? criteria?.status : undefined)

      // Use unified search endpoint with all supported filter parameters
      const response = await getRawMaterials(
        searchTerm,
        page,
        size,
        criteria?.sort,
        criteria?.siteCode,
        criteria?.supplierCode,
        criteria?.rawMaterialCode,
        statusFilter
      )

      // Extract data and pagination metadata from Spring Page response
      setMaterials(response.content)
      setCurrentPage(response.page.number)
      setTotalPages(response.page.totalPages)
      setPageSize(response.page.size)
      setTotalElements(response.page.totalElements)
    } catch (err) {
      const error = err instanceof Error ? err : new Error("Failed to fetch raw materials")
      setError(error)
      setMaterials([])
      toast.error(error.message)
    } finally {
      setLoading(false)
    }
  }, [criteria?.page, criteria?.size, criteria?.searchTerm, criteria?.sort, criteria?.siteCode, criteria?.supplierCode, criteria?.rawMaterialCode, criteria?.status, criteria?.internalStatusCode])

  useEffect(() => {
    fetchMaterials()
  }, [fetchMaterials])

  const createEntry = useCallback(
    async (data: CreateRawMaterialRequest): Promise<RawMaterial> => {
      try {
        const newMaterial = await createRawMaterial(data)
        toast.success("Raw material created successfully")
        // Refetch from backend to get the complete updated list
        await fetchMaterials()
        return newMaterial
      } catch (err) {
        const error = err instanceof Error ? err : new Error("Failed to create raw material")
        toast.error(error.message)
        throw error
      }
    },
    [fetchMaterials]
  )

  const updateEntry = useCallback(
    async (id: string, data: UpdateRawMaterialRequest): Promise<RawMaterial> => {
      try {
        const updatedMaterial = await updateRawMaterial(id, data)
        toast.success("Raw material updated successfully")
        // Refetch from backend to get the complete updated list
        await fetchMaterials()
        return updatedMaterial
      } catch (err) {
        const error = err instanceof Error ? err : new Error("Failed to update raw material")
        toast.error(error.message)
        throw error
      }
    },
    [fetchMaterials]
  )

  const deleteEntry = useCallback(async (id: string): Promise<void> => {
    try {
      await deleteRawMaterial(id)
      toast.success("Raw material deleted successfully")
      // Refetch from backend to get the complete updated list
      await fetchMaterials()
    } catch (err) {
      const error = err instanceof Error ? err : new Error("Failed to delete raw material")
      toast.error(error.message)
      throw error
    }
  }, [fetchMaterials])

  return {
    materials,
    loading,
    error,
    currentPage,
    totalPages,
    pageSize,
    totalElements,
    refetch: fetchMaterials,
    createEntry,
    updateEntry,
    deleteEntry,
  }
}
