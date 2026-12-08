// src/domains/formulation/features/formulas/description/components/composition/raw-material-panel-origin.tsx
"use client"

import { ChemicalInfoSection } from "@/domains/raw-materials/features/origin-sustainability/components/chemical-info-section/chemical-info-section"
import { CountryOriginsTable } from "@/domains/raw-materials/features/origin-sustainability/components/country-origins-table"
import { NaturalIndexSection } from "@/domains/raw-materials/features/origin-sustainability/components/natural-index-section/natural-index-section"
import { OriginTypesTable } from "@/domains/raw-materials/features/origin-sustainability/components/origin-types-table"
import { SustainabilityComponentsTable } from "@/domains/raw-materials/features/origin-sustainability/components/sustainability-components-table"

interface RawMaterialPanelOriginProps {
  rawMaterialId: string
}

/**
 * The raw material's Origin & Sustainability section, as the side panel shows
 * it: the same five sections the raw-material route's own page composes, in the
 * same order. Each takes a `rawMaterialId` and loads its own data.
 *
 * WHAT IS DELIBERATELY NOT REUSED is that route's `pages/page.tsx`: it reads
 * the id from `useParams()` and gates the five sections behind
 * `useRawMaterial()`, the raw-material detail layout's context. Neither exists
 * on a formula page — the material's identity arrives from the grid row as
 * props — so the context guard would throw and the gate would have nothing to
 * gate. The sections themselves touch neither.
 */
export function RawMaterialPanelOrigin({ rawMaterialId }: RawMaterialPanelOriginProps) {
  return (
    <div className="space-y-6">
      <ChemicalInfoSection rawMaterialId={rawMaterialId} />
      <OriginTypesTable rawMaterialId={rawMaterialId} />
      <CountryOriginsTable rawMaterialId={rawMaterialId} />
      <NaturalIndexSection rawMaterialId={rawMaterialId} />
      <SustainabilityComponentsTable rawMaterialId={rawMaterialId} />
    </div>
  )
}
