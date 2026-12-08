/**
 * Custom hook for extracting and managing raw material site/code couples
 *
 * Handles the business logic of:
 * - Finding all variants of a material across different sites
 * - Extracting unique site/code couples
 * - Dividing couples into displayed and remaining for pagination
 *
 * @see domains/raw-materials/CLAUDE.md - Hook Patterns section
 */

import { useMemo } from "react"
import type { RawMaterial } from "@/domains/raw-materials/models"

export interface SiteCodeCouple {
  site: string
  code: string
}

export interface UseRawMaterialSitesCouplesReturn {
  /** All unique site/code couples found */
  allCouples: SiteCodeCouple[]
  /** First 2 couples for inline display */
  displayedCouples: SiteCodeCouple[]
  /** Remaining couples beyond the first 2 */
  remainingCouples: SiteCodeCouple[]
  /** Whether there are more couples beyond the first 2 */
  hasMoreCouples: boolean
  /** Total count of couples */
  totalCount: number
}

/**
 * Extract site/code couples from a raw material and its variants
 *
 * @param rawMaterial - The current raw material being viewed
 * @param allMaterials - Optional array of all materials to find variants
 * @returns Object containing all, displayed, and remaining couples with metadata
 *
 * @example
 * const { displayedCouples, remainingCouples, hasMoreCouples } = useRawMaterialSitesCouples(
 *   rawMaterial,
 *   allMaterials
 * )
 */
export function useRawMaterialSitesCouples(
  rawMaterial: RawMaterial | null,
  allMaterials?: RawMaterial[]
): UseRawMaterialSitesCouplesReturn {
  return useMemo(() => {
    const couples: SiteCodeCouple[] = []

    if (!rawMaterial) {
      return {
        allCouples: couples,
        displayedCouples: [],
        remainingCouples: [],
        hasMoreCouples: false,
        totalCount: 0,
      }
    }

    // If we have all materials, find all variants of this material across different sites
    if (allMaterials && allMaterials.length > 0) {
      // Find all materials with the same commercial name
      const sameMaterialVariants = allMaterials.filter(
        m => m.commercialName.toLowerCase() === rawMaterial.commercialName.toLowerCase()
      )

      // Extract unique site/code couples - one couple per variant
      const seenSites = new Set<string>()
      sameMaterialVariants.forEach(variant => {
        // Use siteCode as the primary identifier for the site
        if (variant.siteCode && !seenSites.has(variant.siteCode)) {
          couples.push({
            site: variant.siteCode, // Full site code (e.g., "SITE-001")
            code: variant.rawMaterialCode || variant.siteCode, // Use rawMaterialCode if available
          })
          seenSites.add(variant.siteCode)
        }
      })
    } else {
      // Fallback: use only current material data
      if (rawMaterial.siteCode) {
        couples.push({
          site: rawMaterial.siteCode,
          code: rawMaterial.rawMaterialCode || rawMaterial.siteCode,
        })
      }
    }

    // Divide into displayed and remaining
    const displayedCouples = couples.slice(0, 2)
    const remainingCouples = couples.slice(2)

    return {
      allCouples: couples,
      displayedCouples,
      remainingCouples,
      hasMoreCouples: remainingCouples.length > 0,
      totalCount: couples.length,
    }
  }, [rawMaterial, allMaterials])
}
