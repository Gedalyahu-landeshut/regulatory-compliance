"use client"

import * as React from "react"
import { Badge } from "@/shared/ui/badge"
import { Button } from "@/shared/ui/button"
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/shared/ui/popover"
import { ChevronDown, Building2, MapPin } from "lucide-react"
import type { RawMaterial } from "@/domains/raw-materials/models"
import { useRawMaterialSitesCouples } from "@/domains/raw-materials/hooks/use-raw-material-sites-couples"

interface RawMaterialHeaderInfoProps {
  rawMaterial: RawMaterial | null
  allMaterials?: RawMaterial[]
}

/**
 * RawMaterialHeaderInfo Component
 *
 * Displays manufacturer information and site+code couples in the header.
 * Shows up to 2 site/code couples inline, with a popover for viewing remaining couples.
 *
 * Manufacturer is a global property of the raw material (unlike supplier, which is
 * site-scoped), so it's the meaningful value to surface next to the RM name.
 *
 * Business logic is delegated to useRawMaterialSitesCouples hook for clean separation.
 */
export function RawMaterialHeaderInfo({ rawMaterial, allMaterials }: RawMaterialHeaderInfoProps) {
  // Use hook to extract site/code couples logic - always call hooks unconditionally
  const { displayedCouples, remainingCouples, hasMoreCouples } = useRawMaterialSitesCouples(
    rawMaterial,
    allMaterials
  )

  // Early return after hooks
  if (!rawMaterial) {
    return null
  }

  const manufacturerName = rawMaterial.manufacturerCompanyName || ""

  // Only render if we have data to display
  const hasData = manufacturerName !== "" || displayedCouples.length > 0 || remainingCouples.length > 0

  if (!hasData) {
    return null
  }

  return (
    <div className="flex items-center justify-center gap-6 flex-wrap text-xs max-w-full">
      {/* Manufacturer Section */}
      {manufacturerName !== "" && (
        <div className="flex items-center gap-2">
          <span className="text-slate-700 font-medium">Manufacturer:</span>
          <Badge className="inline-flex items-center gap-1 bg-slate-900 text-white border-slate-900 hover:bg-black transition-colors">
            <Building2 className="h-3 w-3" />
            <span>{manufacturerName}</span>
          </Badge>
        </div>
      )}

      {/* Site/Code Section */}
      {(displayedCouples.length > 0 || remainingCouples.length > 0) && (
        <div className="flex items-center gap-2 flex-wrap">
          <span className="text-slate-700 font-medium">Sites/Codes:</span>
          <div className="flex items-center gap-2 flex-wrap">
            {/* Site/Code Couple Badges - Medium Gray */}
            {displayedCouples.map((couple, idx) => (
              <Badge
                key={idx}
                className="inline-flex items-center gap-1 bg-slate-400 text-white border-slate-400 hover:bg-slate-500 transition-colors"
              >
                <MapPin className="h-3 w-3" />
                <span>
                  {couple.site}/{couple.code}
                </span>
              </Badge>
            ))}

            {/* View More Badge with Popover */}
            {hasMoreCouples && (
              <Popover>
                <PopoverTrigger asChild>
                  <Badge className="inline-flex items-center gap-1 bg-slate-600 text-white border-slate-600 hover:bg-slate-700 transition-colors cursor-pointer">
                    <span>+{remainingCouples.length} more</span>
                    <ChevronDown className="h-3 w-3" />
                  </Badge>
                </PopoverTrigger>
                <PopoverContent className="w-64" align="start">
                  <div className="space-y-3">
                    <div className="text-sm font-semibold text-slate-900">
                      Additional Sites ({remainingCouples.length})
                    </div>
                    <div className="space-y-2">
                      {remainingCouples.map((couple, idx) => (
                        <div
                          key={idx}
                          className="flex items-center gap-2 p-3 border border-slate-300 rounded-lg bg-slate-100 hover:bg-slate-200 transition-colors"
                        >
                          <MapPin className="h-4 w-4 text-slate-700 flex-shrink-0" />
                          <div className="flex-1 min-w-0">
                            <div className="text-xs font-semibold text-slate-900">
                              {couple.site}
                            </div>
                            <div className="text-xs text-slate-700 truncate">
                              {couple.code}
                            </div>
                          </div>
                        </div>
                      ))}
                    </div>
                  </div>
                </PopoverContent>
              </Popover>
            )}
          </div>
        </div>
      )}
    </div>
  )
}
