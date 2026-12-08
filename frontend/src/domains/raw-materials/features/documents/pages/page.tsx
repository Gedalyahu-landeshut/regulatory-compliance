"use client"

import { useParams } from "next/navigation"
import { DocumentsTab } from "@/domains/raw-materials/features/documents/components/documents-tab"

export default function RawMaterialDocumentsPage() {
  const params = useParams()
  const rawMaterialId = params.id as string

  return (
    <div className="space-y-6">
      <DocumentsTab rawMaterialId={rawMaterialId} />
    </div>
  )
}
