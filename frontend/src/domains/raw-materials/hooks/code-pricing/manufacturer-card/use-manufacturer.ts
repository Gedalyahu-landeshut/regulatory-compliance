import { useCallback, useEffect, useState } from "react"
import { toast } from "sonner"
import {
  getManufacturerAssignment,
  getManufacturers,
  getManufacturerSites,
  saveManufacturerAssignment,
  deleteManufacturerAssignment,
  type ManufacturerAssignment,
  type SaveManufacturerRequest,
} from "@/domains/raw-materials/api/manufacturer"
import type { CompaniesResponse, SiteResponse } from "@/domains/companies/types"

// ============================================================================
// Types
// ============================================================================

export interface UseManufacturerReturn {
  assignment: ManufacturerAssignment | null
  manufacturers: CompaniesResponse[]
  sites: SiteResponse[]
  loading: boolean
  sitesLoading: boolean
  error: Error | null
  exists: boolean
  fetchSitesForManufacturer: (manufacturerId: string) => Promise<void>
  saveAssignment: (data: SaveManufacturerRequest) => Promise<ManufacturerAssignment | null>
  deleteAssignment: () => Promise<void>
  refetch: () => Promise<void>
}

// ============================================================================
// Hook
// ============================================================================

/**
 * useManufacturer Hook
 *
 * Manages fetching and saving the manufacturer assignment for a raw material.
 * Also provides the list of manufacturer companies and their sites for dropdowns.
 *
 * @param rawMaterialId - The raw material ID
 */
export function useManufacturer(rawMaterialId: string): UseManufacturerReturn {
  const [assignment, setAssignment] = useState<ManufacturerAssignment | null>(null)
  const [manufacturers, setManufacturers] = useState<CompaniesResponse[]>([])
  const [sites, setSites] = useState<SiteResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [sitesLoading, setSitesLoading] = useState(false)
  const [error, setError] = useState<Error | null>(null)
  const [exists, setExists] = useState(false)

  const fetchData = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const [assignmentData, manufacturerList] = await Promise.all([
        getManufacturerAssignment(rawMaterialId),
        getManufacturers(),
      ])

      setAssignment(assignmentData)
      setExists(!!assignmentData)
      setManufacturers(manufacturerList)

      // If a manufacturer is assigned, pre-load its sites
      if (assignmentData?.manufacturerId) {
        const siteList = await getManufacturerSites(assignmentData.manufacturerId)
        setSites(siteList)
      }
    } catch (err) {
      const error = err instanceof Error ? err : new Error("Failed to load manufacturer data")
      setError(error)
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  useEffect(() => {
    fetchData()
  }, [fetchData])

  const fetchSitesForManufacturer = useCallback(async (manufacturerId: string) => {
    if (!manufacturerId) {
      setSites([])
      return
    }
    setSitesLoading(true)
    try {
      const siteList = await getManufacturerSites(manufacturerId)
      setSites(siteList)
    } catch {
      setSites([])
    } finally {
      setSitesLoading(false)
    }
  }, [])

  const saveAssignment = useCallback(
    async (data: SaveManufacturerRequest): Promise<ManufacturerAssignment | null> => {
      try {
        const saved = await saveManufacturerAssignment(rawMaterialId, data)
        setAssignment(saved)
        setExists(true)
        toast.success("Manufacturer saved successfully")
        return saved
      } catch (err) {
        const error = err instanceof Error ? err : new Error("Failed to save manufacturer")
        setError(error)
        toast.error(error.message)
        return null
      }
    },
    // manufacturers/sites are not read in this callback - they only forced it to be
    // recreated whenever either list changed.
    [rawMaterialId]
  )

  const deleteAssignment = useCallback(async () => {
    try {
      await deleteManufacturerAssignment(rawMaterialId)
      setAssignment(null)
      setExists(false)
      setSites([])
      toast.success("Manufacturer removed")
    } catch (err) {
      const error = err instanceof Error ? err : new Error("Failed to remove manufacturer")
      setError(error)
      toast.error(error.message)
    }
  }, [rawMaterialId])

  return {
    assignment,
    manufacturers,
    sites,
    loading,
    sitesLoading,
    error,
    exists,
    fetchSitesForManufacturer,
    saveAssignment,
    deleteAssignment,
    refetch: fetchData,
  }
}
