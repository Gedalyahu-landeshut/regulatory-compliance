"use client"

import { useParams } from "next/navigation"
import { useCompanyRawMaterials } from "@/domains/companies/hooks/use-company-raw-materials"
import { RawMaterialsTableView } from "../components/raw-materials-table-view"

export default function CompanyRawMaterialsPage() {
  const params = useParams()
  const companyId = params.id as string

  const { rawMaterials, loading } = useCompanyRawMaterials(companyId)

  return (
    <RawMaterialsTableView rawMaterials={rawMaterials} loading={loading} />
  )
}
