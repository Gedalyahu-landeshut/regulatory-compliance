"use client"

import { ColumnDef } from "@tanstack/react-table"
import type { CompanyRawMaterialEntry } from "@/domains/companies/types"
import {
  buildSortableHeader,
  formatFullDate,
} from "@/shared/lib/table-utils"
import { TruncatedCell } from "@/shared/components/truncated-cell"

export function createCompanyRawMaterialsColumns(): ColumnDef<CompanyRawMaterialEntry>[] {
  return [
    {
      accessorKey: "commercialName",
      header: buildSortableHeader("Raw Material Name"),
      size: Number.MAX_SAFE_INTEGER,
      enableHiding: false,
      cell: ({ row }) => (
        <TruncatedCell
          value={row.getValue("commercialName") as string}
          className="text-xs font-semibold text-slate-900"
        />
      ),
    },
    {
      accessorKey: "manufacturerName",
      header: buildSortableHeader("Manufacturer"),
      size: 200,
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.original.manufacturerName
        return (
          <span className="text-xs text-slate-600">{value || "—"}</span>
        )
      },
    },
    {
      accessorKey: "supplierName",
      header: buildSortableHeader("Supplier"),
      size: 200,
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.original.supplierName
        return (
          <span className="text-xs text-slate-600">{value || "—"}</span>
        )
      },
    },
    {
      accessorKey: "siteName",
      header: buildSortableHeader("Site"),
      size: 160,
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.original.siteName
        return (
          <span className="text-xs text-slate-600">{value || "—"}</span>
        )
      },
    },
    {
      accessorKey: "rawMaterialCode",
      header: buildSortableHeader("RM Code"),
      size: 140,
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.original.rawMaterialCode
        return (
          <span className="text-xs text-slate-600">{value || "—"}</span>
        )
      },
    },
    {
      accessorKey: "productTypeName",
      header: "Product Type",
      size: 160,
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.original.productTypeName
        return (
          <span className="text-xs text-slate-600">{value || "—"}</span>
        )
      },
    },
    {
      accessorKey: "createdDate",
      header: buildSortableHeader("Created"),
      size: 180,
      enableHiding: true,
      cell: ({ row }) => {
        const { createdDate, createdBy } = row.original
        return (
          <span className="text-xs text-slate-600">
            {formatFullDate(createdDate)}
            {createdBy ? ` • ${createdBy}` : ""}
          </span>
        )
      },
    },
    {
      accessorKey: "modifiedDate",
      header: buildSortableHeader("Updated"),
      size: 180,
      enableHiding: true,
      cell: ({ row }) => {
        const { modifiedDate, modifiedBy } = row.original
        return (
          <span className="text-xs text-slate-600">
            {formatFullDate(modifiedDate)}
            {modifiedBy ? ` • ${modifiedBy}` : ""}
          </span>
        )
      },
    },
  ]
}
