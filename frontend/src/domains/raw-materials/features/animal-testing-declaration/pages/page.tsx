"use client"

import { useParams } from "next/navigation"
import { AnimalTestingDeclarationCard } from "../components/animal-testing-declaration-card"

export default function AnimalTestingDeclarationPage() {
  const params = useParams()
  const rawMaterialId = params.id as string

  return (
    <div className="space-y-6">
      <AnimalTestingDeclarationCard rawMaterialId={rawMaterialId} />
    </div>
  )
}
