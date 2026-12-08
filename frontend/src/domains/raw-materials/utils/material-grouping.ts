/**
 * Material Grouping Utilities
 *
 * Helper functions for grouping raw materials by commercial name
 * and calculating site counts for expansion logic.
 */

import type { RawMaterial } from "@/domains/raw-materials/models"

/**
 * Count how many sites have a specific material
 *
 * Performs case-insensitive comparison on commercial name.
 *
 * @param commercialName - The commercial name to search for
 * @param allMaterials - All available materials
 * @returns Count of materials with matching commercial name
 *
 * @example
 * countSitesForMaterial("Material A", materials) // → 3
 */
export function countSitesForMaterial(
  commercialName: string,
  allMaterials: RawMaterial[]
): number {
  return allMaterials.filter(
    (m) => m.commercialName.toLowerCase() === commercialName.toLowerCase()
  ).length
}

/**
 * Get all materials for a specific commercial name
 *
 * Performs case-insensitive comparison and returns all matching materials
 * (all sites where this material is available).
 *
 * @param commercialName - The commercial name to search for
 * @param allMaterials - All available materials
 * @returns Array of materials with matching commercial name
 *
 * @example
 * getMaterialsByName("Material A", materials) // → [material1, material2, material3]
 */
export function getMaterialsByName(
  commercialName: string,
  allMaterials: RawMaterial[]
): RawMaterial[] {
  return allMaterials.filter(
    (m) => m.commercialName.toLowerCase() === commercialName.toLowerCase()
  )
}

/**
 * Group materials by commercial name
 *
 * Returns a map where:
 * - Key: commercial name (lowercase for consistency)
 * - Value: array of all materials with that name across all sites
 *
 * Useful for: displaying grouped statistics, bulk operations, etc.
 *
 * @param materials - All materials to group
 * @returns Map of grouped materials
 *
 * @example
 * const grouped = groupMaterialsByName(materials)
 * grouped.get("material a")?.length // → 3 (three sites)
 */
export function groupMaterialsByName(
  materials: RawMaterial[]
): Map<string, RawMaterial[]> {
  const grouped = new Map<string, RawMaterial[]>()

  materials.forEach((material) => {
    const key = material.commercialName.toLowerCase()
    if (!grouped.has(key)) {
      grouped.set(key, [])
    }
    grouped.get(key)!.push(material)
  })

  return grouped
}

/**
 * Get unique material names (deduplicated)
 *
 * Returns array of unique commercial names from all materials.
 * Useful for filtering, dropdown options, etc.
 *
 * @param materials - All materials
 * @returns Array of unique commercial names (sorted)
 *
 * @example
 * getUniqueMaterialNames(materials) // → ["Material A", "Material B", "Material C"]
 */
export function getUniqueMaterialNames(materials: RawMaterial[]): string[] {
  const names = new Set<string>()

  materials.forEach((material) => {
    names.add(material.commercialName)
  })

  return Array.from(names).sort()
}

/**
 * Filter to get only one material per commercial name (grouped view)
 *
 * Returns first occurrence of each commercial name.
 * Used when displaying grouped materials - shows one row per material
 * with total site count in badge.
 *
 * @param materials - All materials
 * @returns Array with one material per unique commercial name
 *
 * @example
 * const original = [
 *   { id: "1", commercialName: "Material A", siteCode: "PAR-..." },
 *   { id: "2", commercialName: "Material A", siteCode: "NJ-..." },
 *   { id: "3", commercialName: "Material B", siteCode: "PAR-..." },
 * ]
 *
 * groupedMaterials(original) // →
 * [
 *   { id: "1", commercialName: "Material A", siteCode: "PAR-..." },
 *   { id: "3", commercialName: "Material B", siteCode: "PAR-..." },
 * ]
 */
export function getGroupedMaterials(materials: RawMaterial[]): RawMaterial[] {
  const seen = new Set<string>()
  const grouped: RawMaterial[] = []

  materials.forEach((material) => {
    const key = material.commercialName.toLowerCase()
    if (!seen.has(key)) {
      seen.add(key)
      grouped.push(material)
    }
  })

  return grouped
}

/**
 * Check if a material has multiple sites
 *
 * Convenience function to determine if row should be expandable.
 *
 * @param material - The material to check
 * @param allMaterials - All materials for counting
 * @returns true if more than one site has this material
 *
 * @example
 * hasMultipleSites(material, allMaterials) // → true
 */
export function hasMultipleSites(
  material: RawMaterial,
  allMaterials: RawMaterial[]
): boolean {
  return countSitesForMaterial(material.commercialName, allMaterials) > 1
}

/**
 * Get all unique site codes from materials
 *
 * Useful for site filter dropdowns, statistics, etc.
 *
 * @param materials - All materials
 * @returns Array of unique site codes (sorted)
 *
 * @example
 * getUniqueSiteCodes(materials) // → ["LYO-2025", "NJ-2025", "PAR-2025"]
 */
export function getUniqueSiteCodes(materials: RawMaterial[]): string[] {
  const siteCodes = new Set<string>()

  materials.forEach((material) => {
    if (material.siteCode) {
      // Extract site code pattern (first part before dash)
      const siteCodePattern = material.siteCode.split("-").slice(0, 1).join("-")
      siteCodes.add(siteCodePattern)
    }
  })

  return Array.from(siteCodes).sort()
}

/**
 * Get statistics about material grouping
 *
 * Returns summary stats: total materials, unique names, average sites per material, etc.
 *
 * @param materials - All materials
 * @returns Statistics object
 *
 * @example
 * const stats = getMaterialStats(materials)
 * stats.totalMaterials // → 42
 * stats.uniqueMaterials // → 15
 * stats.averageSitesPerMaterial // → 2.8
 * stats.materialsWithMultipleSites // → 8
 */
export function getMaterialStats(materials: RawMaterial[]) {
  const grouped = groupMaterialsByName(materials)
  const materialsWithMultipleSites = Array.from(grouped.values()).filter(
    (group) => group.length > 1
  ).length

  const totalSitesForMultiSite = Array.from(grouped.values())
    .filter((group) => group.length > 1)
    .reduce((sum, group) => sum + group.length, 0)

  return {
    totalMaterials: materials.length,
    uniqueMaterials: grouped.size,
    materialsWithMultipleSites,
    averageSitesPerMaterial: grouped.size > 0 ? materials.length / grouped.size : 0,
    totalSitesForMultiSite,
  }
}
