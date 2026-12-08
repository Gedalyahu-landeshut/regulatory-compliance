"use client"

import { useParams } from "next/navigation"
import { DescriptiveInfoCard, InternalStatusCard } from "@/domains/raw-materials/features/description/components"

export default function RawMaterialDescriptionPage() {
  const params = useParams()
  const rawMaterialId = params.id as string

  return (
    <div className="space-y-6">
      <DescriptiveInfoCard rawMaterialId={rawMaterialId} />
      <InternalStatusCard rawMaterialId={rawMaterialId} />
    </div>
  )
}
