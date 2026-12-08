"use client"

import { useParams } from "next/navigation"
import { GHSRiskPhrasesCard } from "../components/ghs-risk-phrases-card"
import { GHSLabelingCard } from "../components/ghs-labeling-card"

export default function GHSRiskPage() {
  const params = useParams()
  const rawMaterialId = params.id as string

  return (
    <div className="space-y-6">
      <GHSRiskPhrasesCard rawMaterialId={rawMaterialId} />
      <GHSLabelingCard rawMaterialId={rawMaterialId} />
    </div>
  )
}
