"use client"

import * as React from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Skeleton } from "@/shared/ui/skeleton"
import type { RawMaterialSite } from "@/domains/raw-materials/api/sites"
import type { Unit } from "@/domains/raw-materials/api/units"
import type { CurrencyResponse } from "@/domains/raw-materials/api/currencies"
import type { PackagingTypeResponse } from "@/domains/raw-materials/api/packaging-types"
import { getUnits } from "@/domains/raw-materials/api/units"
import { getCurrencies } from "@/domains/raw-materials/api/currencies"
import { getActivePackagingTypes } from "@/domains/raw-materials/api/packaging-types"
import { usePricingGridSummaries } from "@/domains/raw-materials/hooks/code-pricing/use-pricing-grid"
import { PerSiteSubBlock } from "./per-site-sub-block"

// ============================================================================
// Types
// ============================================================================

interface DetailedPricingGridCardProps {
  rawmaterialId: string
  /** Already-loaded site associations from the parent container */
  sites: RawMaterialSite[]
}

// ============================================================================
// Component
// ============================================================================

export function DetailedPricingGridCard({ rawmaterialId, sites }: DetailedPricingGridCardProps) {
  const [units, setUnits] = React.useState<Unit[]>([])
  const [currencies, setCurrencies] = React.useState<CurrencyResponse[]>([])
  const [packagingTypes, setPackagingTypes] = React.useState<PackagingTypeResponse[]>([])

  React.useEffect(() => {
    Promise.all([getUnits(), getCurrencies(), getActivePackagingTypes()])
      .then(([u, c, pt]) => {
        setUnits(u)
        setCurrencies(c)
        setPackagingTypes(pt)
      })
      .catch(() => {
        // Reference data failures are non-critical — dropdowns stay empty
      })
  }, [])

  const { summaries, loading, refetch: refetchSummaries } = usePricingGridSummaries(rawmaterialId)

  // Only show sites that have a rawmaterial_site record
  const activeSites = sites.filter((s) => !!s.id)

  if (activeSites.length === 0) {
    return null
  }

  if (loading && summaries.length === 0) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Price Brackets</CardTitle>
          <CardDescription>Volume pricing by packaging type and order quantity</CardDescription>
        </CardHeader>
        <CardContent>
          <div className="space-y-2">
            {[...Array(3)].map((_, i) => (
              <Skeleton key={i} className="h-10 w-full rounded-md" />
            ))}
          </div>
        </CardContent>
      </Card>
    )
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle>Price Brackets</CardTitle>
        <CardDescription>Volume pricing by packaging type and order quantity</CardDescription>
      </CardHeader>
      <CardContent className="space-y-2">
        {activeSites.map((site) => {
          const siteSummary = summaries.find((s) => s.rawmaterialSiteId === site.id)

          return (
            <PerSiteSubBlock
              key={site.id}
              rawmaterialSiteId={site.id}
              siteName={site.siteName}
              rawmaterialCode={site.rawmaterialCode}
              summary={siteSummary}
              units={units}
              currencies={currencies}
              packagingTypes={packagingTypes}
              onSummaryRefetch={refetchSummaries}
            />
          )
        })}
      </CardContent>
    </Card>
  )
}
