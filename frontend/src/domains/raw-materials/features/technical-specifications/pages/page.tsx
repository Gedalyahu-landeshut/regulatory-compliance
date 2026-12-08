"use client"

import { useParams } from "next/navigation"
import { SpecificationsCard } from "../components/specifications-card/specifications-card"

export default function TechnicalSpecificationsPage() {
  const params = useParams()
  const rawMaterialId = params.id as string

  return (
    <div className="space-y-6">
      <SpecificationsCard rawMaterialId={rawMaterialId} />
    </div>
  )
}
