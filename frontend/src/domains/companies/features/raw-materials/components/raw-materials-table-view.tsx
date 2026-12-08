"use client"

import { useRouter } from "next/navigation"
import { Package } from "lucide-react"
import type { CompanyRawMaterialEntry } from "@/domains/companies/types"
import { SimpleDataTable } from "@/shared/components"
import { createCompanyRawMaterialsColumns } from "@/domains/companies/lib/raw-materials-columns"

interface RawMaterialsTableViewProps {
  rawMaterials: CompanyRawMaterialEntry[]
  loading: boolean
}

export function RawMaterialsTableView({
  rawMaterials,
  loading,
}: RawMaterialsTableViewProps) {
  const router = useRouter()
  const columns = createCompanyRawMaterialsColumns()

  const handleRowDoubleClick = (row: CompanyRawMaterialEntry) => {
    router.push(`/raw-materials/${row.id}/description`)
  }

  if (!loading && rawMaterials.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center rounded-lg border border-dashed border-slate-300 bg-slate-50 py-16 text-center">
        <Package className="h-10 w-10 text-muted-foreground/40 mb-3" />
        <p className="text-sm font-medium text-muted-foreground">
          No raw materials found
        </p>
        <p className="text-xs text-muted-foreground/70 mt-1">
          This company is not listed as manufacturer or supplier for any raw
          material
        </p>
      </div>
    )
  }

  return (
    <SimpleDataTable
      columns={columns}
      data={rawMaterials}
      onRowDoubleClick={handleRowDoubleClick}
      loading={loading}
      emptyMessage="No raw materials found."
    />
  )
}
