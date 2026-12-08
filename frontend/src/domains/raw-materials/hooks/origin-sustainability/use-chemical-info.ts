"use client"

import { useCallback, useEffect, useState } from "react"
import { toast } from "sonner"
import { getRawMaterialById, updateRawMaterial } from "@/domains/raw-materials/api/raw-materials"
import { getChemicalCategories } from "@/domains/raw-materials/api/chemical-categories"
import type { ChemicalCategory } from "@/shared/types"

export interface ChemicalInfo {
  chemicalCategoryId: string | null
  chemicalCategoryComposition: string | null
  detailsOfOrigins: string | null
  manufacturingProcess: string | null
  startingCompound: string | null
  // Audit fields from RawMaterial
  createdDate?: string
  modifiedDate?: string
  createdBy?: string
  modifiedBy?: string
}

export interface UpdateChemicalInfoData {
  chemicalCategoryId?: string | null
  chemicalCategoryComposition?: string | null
  detailsOfOrigins?: string | null
  manufacturingProcess?: string | null
  startingCompound?: string | null
}

export interface UseChemicalInfoReturn {
  chemicalInfo: ChemicalInfo | null
  categories: ChemicalCategory[]
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
  updateChemicalInfo: (data: UpdateChemicalInfoData) => Promise<void>
}

/**
 * Hook for managing chemical information for a raw material
 * Fetches chemical data and reference categories
 * Handles 404 gracefully (treats as empty/null data)
 */
export function useChemicalInfo(rawMaterialId: string): UseChemicalInfoReturn {
  const [chemicalInfo, setChemicalInfo] = useState<ChemicalInfo | null>(null)
  const [categories, setCategories] = useState<ChemicalCategory[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  // Fetch raw material and chemical categories
  const fetchChemicalInfo = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      const [rawMaterial, categoryList] = await Promise.all([
        getRawMaterialById(rawMaterialId),
        getChemicalCategories(0, 100),
      ])

      setCategories(categoryList)

      if (rawMaterial) {
        const data = rawMaterial as any
        setChemicalInfo({
          chemicalCategoryId: data.chemicalCategoryId || null,
          chemicalCategoryComposition: data.chemicalCategoryComposition || null,
          detailsOfOrigins: data.detailsOfOrigins || null,
          manufacturingProcess: data.manufacturingProcess || null,
          startingCompound: data.startingCompound || null,
          // Include audit fields
          createdDate: data.createdDate,
          modifiedDate: data.modifiedDate,
          createdBy: data.createdBy,
          modifiedBy: data.modifiedBy,
        })
      } else {
        setChemicalInfo(null)
      }
    } catch (err: any) {
      // Treat 404 as "not found yet" rather than an error
      if (err?.status === 404 || err?.response?.status === 404) {
        setChemicalInfo(null)
        setError(null)
      } else {
        const error = new Error(err?.message || "Failed to load chemical information")
        setError(error)
        toast.error("Failed to load chemical information")
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  // Load data on mount and when rawMaterialId changes
  useEffect(() => {
    fetchChemicalInfo()
  }, [fetchChemicalInfo])

  // Update chemical information
  const updateChemicalInfoData = useCallback(
    async (data: UpdateChemicalInfoData) => {
      try {
        await updateRawMaterial(rawMaterialId, data)
        toast.success("Chemical information updated successfully")
        await fetchChemicalInfo() // Refetch to get updated data
      } catch (err: any) {
        const errorMessage =
          err?.response?.data?.detail || err?.message || "Failed to update chemical information"
        toast.error(errorMessage)
        throw err
      }
    },
    [rawMaterialId, fetchChemicalInfo]
  )

  return {
    chemicalInfo,
    categories,
    loading,
    error,
    refetch: fetchChemicalInfo,
    updateChemicalInfo: updateChemicalInfoData,
  }
}
