"use client"

import { useParams } from "next/navigation"
import { DocumentsTable } from "../components/documents-table"

export default function SubstanceDocumentsPage() {
  const params = useParams()
  const substanceId = params.id as string

  return (
    <div className="space-y-6">
      <DocumentsTable substanceId={substanceId} />
    </div>
  )
}
