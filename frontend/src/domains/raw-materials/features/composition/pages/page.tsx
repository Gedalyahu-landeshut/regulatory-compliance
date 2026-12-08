"use client"

import { useParams } from "next/navigation"
import * as React from "react"
import { CompositionCard } from "@/domains/raw-materials/features/composition/components/composition-card"
import { ImpuritiesCard } from "@/domains/raw-materials/features/composition/components/impurities-card"
import { AlertsSection } from "@/domains/raw-materials/features/composition/components/alerts-section"
import { Separator } from "@/shared/ui/separator"

export default function RawMaterialCompositionPage() {
  const params = useParams()
  const rawMaterialId = params.id as string

  // Lifted state so ImpuritiesCard reflects composition changes instantly.
  const [activeCompositionId, setActiveCompositionId] = React.useState<string | null>(null)

  return (
    <div className="space-y-8">
      {/* Composition Card with Versioning, Ingredients & Allergens */}
      <CompositionCard
        rawMaterialId={rawMaterialId}
        onActiveCompositionChange={setActiveCompositionId}
      />

      <Separator />

      {/* Impurities and Traces - Connected to backend API */}
      <ImpuritiesCard
        rawMaterialId={rawMaterialId}
        activeCompositionId={activeCompositionId}
      />

      <Separator />

      {/* Alerts Section - Warnings, Notes, and FTO */}
      <AlertsSection rawMaterialId={rawMaterialId} />
    </div>
  )
}
