"use client"

import { useState, useEffect, useCallback, useRef } from "react"
import { toast } from "sonner"
import {
  getRawMaterialSites,
  createRawMaterialSite,
  updateRawMaterialSite,
  deleteRawMaterialSite,
  type RawMaterialSite,
  type Site,
} from "@/domains/raw-materials/api/sites"
import type { SiteCodeSaveInput } from "@/domains/raw-materials/models"

// ============================================================================
// Types
// ============================================================================

interface UseSiteCodesReturn {
  /** Raw material site associations (existing codes) */
  siteCodes: RawMaterialSite[]
  /**
   * True only while there is nothing to render yet: before the first successful load of this
   * raw material, and again after a failed one until a retry succeeds. A refetch that already
   * has codes to fall back on — the one every save and delete triggers — leaves this
   * false and keeps the previous list on screen (MP-656).
   *
   * This is not "a request is in flight". `SiteCodesTable` swaps its whole body for a skeleton
   * while this is true, which unmounts every row along with the react-hook-form instance each
   * editing row owns; flipping it on a refetch silently wipes what a user is typing into any
   * OTHER row while one row saves.
   */
  loading: boolean
  /** Error state */
  error: Error | null
  /** Refetch site codes */
  refetch: () => Promise<void>
  /**
   * Create or update a site code. The supplier is optional; the price is optional, but a
   * currency and a unit are required alongside it (MP-656 — enforced by `siteCodeRowSchema`
   * before this is called, and by the server).
   *
   * Refetches the list before it resolves — a caller that awaits this has fresh codes and must
   * not refetch again.
   */
  saveCode: (input: SiteCodeSaveInput) => Promise<void>
  /** Delete a site code association. Refetches the list before it resolves, as `saveCode` does. */
  deleteCode: (siteId: string) => Promise<void>
  /** Check if a site has an existing code */
  hasCode: (siteId: string) => boolean
  /** Get the existing code for a site */
  getCode: (siteId: string) => RawMaterialSite | undefined
}

// ============================================================================
// Custom Hook
// ============================================================================

/**
 * Hook to manage site-specific raw material codes
 *
 * Provides CRUD operations for site codes, refetching after each one.
 * Handles 404 gracefully (treats as empty list).
 *
 * `loading` covers the first load only — see its doc on `UseSiteCodesReturn`. A refetch over
 * data that is already on screen is deliberately invisible here, because the consumer renders
 * rows that own unsaved form state.
 *
 * @param rawMaterialId - The raw material ID
 * @returns Object with site codes and CRUD operations
 *
 * @example
 * const { siteCodes, loading, saveCode, deleteCode } = useSiteCodes(rawMaterialId)
 */
export function useSiteCodes(rawMaterialId: string): UseSiteCodesReturn {
  const [siteCodes, setSiteCodes] = useState<RawMaterialSite[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  /**
   * The raw material whose codes are currently in `siteCodes`, or null while none have loaded.
   * A fetch counts as the *first* one — the only kind allowed to raise `loading` — whenever it
   * does not match `rawMaterialId`: before any load, after a failed load (nothing was stored,
   * so a retry still has nothing to show), and when the hook is pointed at another material.
   */
  const loadedIdRef = useRef<string | null>(null)

  // Fetch all site codes for this raw material
  const fetchSiteCodes = useCallback(async () => {
    if (!rawMaterialId) {
      setLoading(false)
      return
    }

    // A refetch over codes already on screen keeps them rendered: raising `loading` would
    // unmount every row and destroy the form state of any row open for editing (MP-656).
    const isFirstLoad = loadedIdRef.current !== rawMaterialId

    try {
      if (isFirstLoad) setLoading(true)
      setError(null)

      const data = await getRawMaterialSites(rawMaterialId)
      setSiteCodes(data)
      loadedIdRef.current = rawMaterialId
    } catch (err: any) {
      const status = err?.status ?? err?.response?.status

      // Handle 404 as "no codes exist yet" (not an error)
      if (status === 404) {
        setSiteCodes([])
        setError(null)
        loadedIdRef.current = rawMaterialId
      } else {
        const errorMessage = err?.message || "Failed to fetch site codes"
        setError(err instanceof Error ? err : new Error(errorMessage))
        toast.error(errorMessage)
      }
    } finally {
      if (isFirstLoad) setLoading(false)
    }
  }, [rawMaterialId])

  // Save (create or update) a site code. Price optional; currency and unit mandatory once a
  // price is present (MP-656). On update, `pricePerUnit` replaces (null clears) while the
  // other components are partial — see `SiteCodeSaveInput`.
  const saveCode = useCallback(
    async ({
      siteId,
      code,
      price,
      unitId,
      supplierCompanyId,
      currencyCode,
    }: SiteCodeSaveInput) => {
      const existingAssociation = siteCodes.find((sc) => sc.siteId === siteId)

      try {
        if (existingAssociation) {
          // Update existing - use association ID, not siteId
          await updateRawMaterialSite(rawMaterialId, existingAssociation.id, {
            rawmaterialCode: code,
            pricePerUnit: price,
            unitId: unitId,
            supplierCompanyId: supplierCompanyId,
            currencyCode: currencyCode,
          })
          toast.success("Code updated successfully")
        } else {
          // Create new with all fields
          await createRawMaterialSite(rawMaterialId, {
            siteId,
            rawmaterialCode: code || undefined,
            pricePerUnit: price,
            unitId: unitId,
            supplierCompanyId: supplierCompanyId,
            currencyCode: currencyCode,
          })
          toast.success("Code assigned successfully")
        }

        // Refetch to get latest data
        await fetchSiteCodes()
      } catch (err: any) {
        const errorMessage =
          err?.response?.data?.detail || err?.message || "Failed to save code"
        toast.error(errorMessage)
        throw err
      }
    },
    [rawMaterialId, siteCodes, fetchSiteCodes]
  )

  // Delete a site code association
  const deleteCode = useCallback(
    async (siteId: string) => {
      // Find the association to get its ID
      const association = siteCodes.find((sc) => sc.siteId === siteId)
      if (!association) {
        toast.error("No code association found for this site")
        return
      }

      try {
        // Use the association ID, not siteId
        await deleteRawMaterialSite(rawMaterialId, association.id)
        toast.success("Code removed successfully")

        // Refetch to get latest data
        await fetchSiteCodes()
      } catch (err: any) {
        const errorMessage =
          err?.response?.data?.detail || err?.message || "Failed to remove code"
        toast.error(errorMessage)
        throw err
      }
    },
    [rawMaterialId, siteCodes, fetchSiteCodes]
  )

  // Check if a site has an existing code
  const hasCode = useCallback(
    (siteId: string): boolean => {
      return siteCodes.some((sc) => sc.siteId === siteId)
    },
    [siteCodes]
  )

  // Get the existing code for a site
  const getCode = useCallback(
    (siteId: string): RawMaterialSite | undefined => {
      return siteCodes.find((sc) => sc.siteId === siteId)
    },
    [siteCodes]
  )

  // Initial fetch on mount
  useEffect(() => {
    fetchSiteCodes()
  }, [fetchSiteCodes])

  return {
    siteCodes,
    loading,
    error,
    refetch: fetchSiteCodes,
    saveCode,
    deleteCode,
    hasCode,
    getCode,
  }
}
