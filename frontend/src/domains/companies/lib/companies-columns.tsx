"use client"

import * as React from "react"
import { ColumnDef } from "@tanstack/react-table"
import type { CompaniesResponse } from "@/domains/companies/types"
import {
  buildSortableHeader,
  createActionsColumn,
  createAuditColumn,
} from "@/shared/lib/table-utils"
import { TruncatedCell } from "@/shared/components/truncated-cell"
import { Badge } from "@/shared/ui/badge"
import { Check } from "lucide-react"

interface CreateCompaniesColumnsProps {
  mode: "dashboard" | "selection"
  searchTerm?: string
  selectedCompanies?: string
  onEdit?: (entry: CompaniesResponse) => void
  onDelete?: (entry: CompaniesResponse) => void
}

export function createCompaniesColumns({
  mode,
  searchTerm = "",
  selectedCompanies,
  onEdit,
  onDelete,
}: CreateCompaniesColumnsProps): ColumnDef<CompaniesResponse>[] {
  const columns: ColumnDef<CompaniesResponse>[] = []

  // Selection indicator column (selection mode only)
  if (mode === "selection") {
    columns.push({
      id: "selected",
      header: "",
      size: 40,
      enableHiding: false,
      cell: ({ row }) => {
        const isSelected = row.getValue("name") === selectedCompanies
        return (
          <div className="flex items-center justify-center">
            {isSelected && <Check className="h-4 w-4 text-blue-600" />}
          </div>
        )
      },
    })
  }

  // Name column
  columns.push({
    accessorKey: "name",
    header: buildSortableHeader("Name"),
    size: Number.MAX_SAFE_INTEGER,
    enableHiding: false,
    cell: ({ row }) => {
      const value = row.getValue("name") as string
      const isSelected = mode === "selection" && value === selectedCompanies
      return (
        <div className="max-w-full">
          <TruncatedCell
            value={value}
            searchTerm={searchTerm}
            className={
              isSelected
                ? "text-xs font-semibold text-blue-700"
                : "text-xs font-semibold text-slate-900"
            }
          />
        </div>
      )
    },
  })

  // Company Code column
  columns.push({
    accessorKey: "companyCode",
    header: "Code",
    size: 100,
    enableHiding: true,
    cell: ({ row }) => {
      const value = row.original.companyCode
      return (
        <span className="text-xs text-slate-600 font-mono">
          {value || "—"}
        </span>
      )
    },
  })

  // Company Types column
  columns.push({
    accessorKey: "companyTypes",
    header: "Types",
    size: 220,
    enableHiding: true,
    cell: ({ row }) => {
      const types = row.original.companyTypes
      if (!types?.length) return <span className="text-xs text-slate-400">—</span>
      return (
        <div className="flex flex-wrap gap-1">
          {types.map((t) => (
            <Badge key={t} variant="secondary" className="text-[10px] px-1.5 py-0">
              {t}
            </Badge>
          ))}
        </div>
      )
    },
  })

  // Web column
  columns.push({
    accessorKey: "web",
    header: "Web",
    size: 180,
    enableHiding: true,
    cell: ({ row }) => {
      const value = row.original.web
      if (!value) return <span className="text-xs text-slate-400">—</span>
      return (
        <span
          className="text-xs text-blue-600 truncate block max-w-[160px]"
          title={value}
        >
          {value.replace(/^https?:\/\//, "")}
        </span>
      )
    },
  })

  // Subsidiary Of column
  columns.push({
    accessorKey: "subsidiaryOfName",
    header: "Parent Company",
    size: 180,
    enableHiding: true,
    cell: ({ row }) => {
      const { isSubsidiary, subsidiaryOfName } = row.original
      if (!isSubsidiary) {
        return <span className="text-xs text-slate-400">Independent</span>
      }
      return (
        <TruncatedCell
          value={subsidiaryOfName || "Unknown"}
          className="text-xs"
        />
      )
    },
  })

  // Audit column (dashboard mode only)
  if (mode === "dashboard") {
    columns.push(createAuditColumn({ size: 160 }))
  }

  // Actions column (dashboard mode only)
  if (mode === "dashboard" && onEdit && onDelete) {
    columns.push(
      createActionsColumn({
        onEdit,
        onDelete,
        size: 100,
        enableHiding: false,
      })
    )
  }

  return columns
}
