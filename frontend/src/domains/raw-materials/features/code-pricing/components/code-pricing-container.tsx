"use client"

import * as React from "react"
import { useParams } from "next/navigation"
import { useRawMaterial } from "@/domains/raw-materials/hooks/use-raw-material"
import { useSiteCodes } from "@/domains/raw-materials/hooks"
import { Skeleton } from "@/shared/ui/skeleton"

import { SiteCodesCard } from "./site-codes-card"
import { CodeHistoryCard, type CodeHistoryCardRef } from "./code-history-card"
import { CodeNotesCard } from "./regulatory-notes-card"
import { ManufacturerCard } from "./manufacturer-card"
import { DetailedPricingGridCard } from "./detailed-pricing-grid-card"

// ============================================================================
// Component
// ============================================================================

/**
 * Supply & Pricing Container
 *
 * Main container component for the Supply & Pricing tab.
 * Orchestrates all the cards and manages layout.
 *
 * Layout:
 * 1. Manufacturer (full width)
 * 2. Site-Specific Raw Material Codes (full width)
 * 3. Code History + Code Notes (side by side)
 * 4. Detailed Pricing Grid (full width)
 */
export function CodePricingContainer() {
  const params = useParams()
  const rawMaterialId = params.id as string
  const { rawMaterial, loading } = useRawMaterial()

  // Site codes loaded at container level so both SiteCodesCard and
  // DetailedPricingGridCard can access them without duplicate fetches.
  const { siteCodes, refetch: refetchSiteCodes } = useSiteCodes(rawMaterialId)

  // Ref to CodeHistoryCard for triggering refresh
  const codeHistoryRef = React.useRef<CodeHistoryCardRef>(null)

  // Handler to refresh code history when site codes change
  const handleCodeChange = React.useCallback(() => {
    codeHistoryRef.current?.refetch()
    refetchSiteCodes()
  }, [refetchSiteCodes])

  if (loading) {
    return (
      <div className="space-y-6">
        <Skeleton className="h-[400px] w-full rounded-lg" />
        <div className="grid gap-6 md:grid-cols-2">
          <Skeleton className="h-[250px] w-full rounded-lg" />
          <Skeleton className="h-[250px] w-full rounded-lg" />
        </div>
        <Skeleton className="h-[300px] w-full rounded-lg" />
      </div>
    )
  }

  if (!rawMaterial) {
    return (
      <div className="text-center py-12 text-slate-500">
        Raw material not found
      </div>
    )
  }

  return (
    <div className="space-y-6">
      {/* Section 0: Manufacturer (Full Width) */}
      <ManufacturerCard rawMaterialId={rawMaterialId} />

      {/* Section 1: Site-Specific Raw Material Codes (Full Width) */}
      <SiteCodesCard rawMaterialId={rawMaterialId} onCodeChange={handleCodeChange} />

      {/* Section 2: Detailed Pricing Grid (Full Width) */}
      <DetailedPricingGridCard rawmaterialId={rawMaterialId} sites={siteCodes} />

      {/* Section 3: Code History & Code Notes (Side by Side) */}
      <div className="grid gap-6 md:grid-cols-2">
        <CodeHistoryCard ref={codeHistoryRef} rawMaterialId={rawMaterialId} />
        <CodeNotesCard rawMaterialId={rawMaterialId} />
      </div>
    </div>
  )
}
