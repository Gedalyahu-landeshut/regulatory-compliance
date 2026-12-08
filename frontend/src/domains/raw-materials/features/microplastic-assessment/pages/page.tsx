"use client"

import { useParams } from "next/navigation"
import { MicroplasticAssessmentCard } from "../components/microplastic-assessment-card"

export default function MicroplasticAssessmentPage() {
  const params = useParams()
  const rawMaterialId = params.id as string

  return (
    <div className="space-y-6">
      <MicroplasticAssessmentCard rawMaterialId={rawMaterialId} />
    </div>
  )
}
