// src/domains/formulation/features/formulas/description/components/composition/raw-material-panel-composition.tsx
"use client"

import * as React from "react"
import { AlertsSection } from "@/domains/raw-materials/features/composition/components/alerts-section"
import { CompositionCard } from "@/domains/raw-materials/features/composition/components/composition-card"
import { ImpuritiesCard } from "@/domains/raw-materials/features/composition/components/impurities-card"
import { Separator } from "@/shared/ui/separator"

interface RawMaterialPanelCompositionProps {
  rawMaterialId: string
}

/**
 * The raw material's Composition section, as the side panel shows it.
 *
 * IT COMPOSES THE SAME THREE CARDS the raw-material route's own Composition
 * page composes, in the same order and with the same wiring — they each take a
 * `rawMaterialId` and fetch their own data, so they need nothing from that
 * route. What is NOT reused is that route's `pages/page.tsx` wrapper, which
 * reads the id from `useParams()`: on a formula page the id comes from the grid
 * row, and there is no `[id]` segment to read.
 *
 * `activeCompositionId` IS LIFTED HERE, exactly as it is there:
 * `CompositionCard` reports the composition it has made active (created,
 * activated or switched) and `ImpuritiesCard` renders against that id instead of
 * fetching it again, so the impurities follow a version switch immediately.
 */
export function RawMaterialPanelComposition({
  rawMaterialId,
}: RawMaterialPanelCompositionProps) {
  const [activeCompositionId, setActiveCompositionId] = React.useState<string | null>(null)

  return (
    <div className="space-y-6">
      <CompositionCard
        rawMaterialId={rawMaterialId}
        onActiveCompositionChange={setActiveCompositionId}
      />

      <Separator />

      <ImpuritiesCard rawMaterialId={rawMaterialId} activeCompositionId={activeCompositionId} />

      <Separator />

      <AlertsSection rawMaterialId={rawMaterialId} />
    </div>
  )
}
