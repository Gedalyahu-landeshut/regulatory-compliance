/**
 * Site Sub-Grid Component
 *
 * Displays all production sites for a raw material in an expandable grid.
 * Rendered in the expanded row of the raw materials table.
 *
 * @example
 * <SiteSubGrid
 *   commercialName="Material A"
 *   allMaterials={materials}
 * />
 */

import { useRouter } from "next/navigation"
import { ChevronRight } from "lucide-react"
import { Badge } from "@/shared/ui/badge"
import { CountryFlag } from "./country-flag"
import type { RawMaterial } from "@/domains/raw-materials/models"

interface SiteSubGridProps {
  /**
   * Commercial name to filter materials
   * Used to find all sites with this material
   */
  commercialName: string

  /**
   * All materials to filter from
   * Needed to find all variants of this material across sites
   */
  allMaterials: RawMaterial[]
}

/**
 * SiteSubGrid Component
 *
 * Shows all production sites where a material is available.
 * Rendered as a grid of cards when a row is expanded in the raw materials table.
 *
 * Features:
 * - Grid layout (responsive: 1 col mobile, 2 tablet, 3-4 desktop)
 * - Country flags for visual identification
 * - Clickable cards to navigate to material description page
 * - Site code and raw material code display
 */
export function SiteSubGrid({ commercialName, allMaterials }: SiteSubGridProps) {
  const router = useRouter()

  // Filter materials with matching commercial name (case-insensitive)
  const siteMaterials = allMaterials.filter(
    (m) => m.commercialName.toLowerCase() === commercialName.toLowerCase()
  )

  const handleCardClick = (materialId: string) => {
    router.push(`/raw-materials/${materialId}/description`)
  }

  return (
    <div className="bg-slate-50/50 rounded-lg p-4">
      {/* Header */}
      <div className="flex items-center gap-3 mb-4">
        <span className="text-xs font-semibold text-slate-600 uppercase tracking-wider">
          Available Sites
        </span>
        <Badge variant="secondary" className="text-xs px-2 py-0.5">
          {siteMaterials.length}
        </Badge>
      </div>

      {/* Grid of site cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-2">
        {siteMaterials.map((material) => (
          <button
            key={`${material.rawMaterialId}-${material.siteCode || "no-site"}`}
            onClick={() => handleCardClick(material.rawMaterialId)}
            className="group relative bg-white border border-slate-200 rounded-md p-3 hover:border-blue-400 hover:shadow-sm transition-all cursor-pointer text-left hover:bg-blue-50/30"
            type="button"
          >
            <div className="flex flex-col gap-2">
              {/* Top row: Flag, Site Code, Arrow */}
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <CountryFlag siteCode={material.siteCode || undefined} size={18} />
                  <span className="text-xs font-semibold text-slate-700 uppercase tracking-wide">
                    {material.siteCode || "N/A"}
                  </span>
                </div>
                <ChevronRight className="h-3 w-3 text-slate-400 group-hover:text-blue-500 transition-colors" />
              </div>

              {/* Raw Material Code */}
              <div className="ml-7">
                <span className="font-mono text-xs text-slate-600 font-medium truncate block">
                  {material.rawMaterialCode || (
                    <span className="text-slate-400 italic">No code</span>
                  )}
                </span>
              </div>
            </div>
          </button>
        ))}
      </div>

      {/* Empty state (shouldn't happen, but handle gracefully) */}
      {siteMaterials.length === 0 && (
        <div className="text-center py-4 text-sm text-slate-500 italic">
          No sites found for this material
        </div>
      )}
    </div>
  )
}
