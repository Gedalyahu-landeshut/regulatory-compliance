"use client"

import * as React from "react"
import { ColumnDef } from "@tanstack/react-table"
import type { InciResponse } from "@/domains/inci/types"
import { buildSortableHeader, createActionsColumn, createAuditColumn } from "@/shared/lib/table-utils"
import { TruncatedCell } from "@/shared/components/truncated-cell"
import { Check } from "lucide-react"

interface CreateInciColumnsProps {
  mode: "dashboard" | "selection"
  searchTerm?: string
  selectedInci?: string
  onEdit?: (entry: InciResponse) => void
  onDelete?: (entry: InciResponse) => void
}

/**
 * Unified column factory for INCI tables
 *
 * Creates column definitions that adapt based on mode:
 * - Dashboard mode: Includes actions and audit columns
 * - Selection mode: Includes selection indicator, excludes actions/audit
 *
 * @param mode - "dashboard" for CRUD operations, "selection" for INCI selector dialog
 * @param searchTerm - Search term for highlighting matches
 * @param selectedInci - Currently selected INCI name (selection mode only)
 * @param onEdit - Edit handler (dashboard mode only)
 * @param onDelete - Delete handler (dashboard mode only)
 */
export function createInciColumns({
  mode,
  searchTerm = "",
  selectedInci,
  onEdit,
  onDelete,
}: CreateInciColumnsProps): ColumnDef<InciResponse>[] {
  const columns: ColumnDef<InciResponse>[] = []

  // Selection indicator column (selection mode only)
  if (mode === "selection") {
    columns.push({
      id: "selected",
      header: "",
      size: 40,
      enableHiding: false,
      cell: ({ row }) => {
        const isSelected = row.getValue("name") === selectedInci
        return (
          <div className="flex items-center justify-center">
            {isSelected && <Check className="h-4 w-4 text-blue-600" />}
          </div>
        )
      },
    })
  }

  // INCI Name column (always visible)
  columns.push({
    accessorKey: "name",
    header: buildSortableHeader("INCI Name"),
    size: Number.MAX_SAFE_INTEGER, // Takes all remaining space (shadcn pattern)
    enableHiding: false, // Always visible - essential column
    cell: ({ row }) => {
      const value = row.getValue("name") as string
      const isSelected = mode === "selection" && value === selectedInci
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

  // Data columns (shared by both modes)
  columns.push(
    {
      accessorKey: "annexReference",
      header: "Annex Reference",
      size: 150,
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.getValue("annexReference") as string | null | undefined
        return (
          <div className="max-w-[150px]">
            <TruncatedCell value={value} searchTerm={searchTerm} className="text-xs" />
          </div>
        )
      },
    },
    {
      accessorKey: "usMonograph",
      header: "US Monograph",
      size: 150,
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.getValue("usMonograph") as string | null | undefined
        return (
          <div className="max-w-[150px]">
            <TruncatedCell value={value} searchTerm={searchTerm} className="text-xs" />
          </div>
        )
      },
    },
    {
      accessorKey: "euInventorySource",
      header: "EU Inventory Source",
      size: 180,
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.getValue("euInventorySource") as string
        return (
          <div className="max-w-[180px]">
            <TruncatedCell value={value} searchTerm={searchTerm} className="text-xs" />
          </div>
        )
      },
    },
    {
      accessorKey: "usInventorySource",
      header: "US Inventory Source",
      size: 180,
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.getValue("usInventorySource") as string
        return (
          <div className="max-w-[180px]">
            <TruncatedCell value={value} searchTerm={searchTerm} className="text-xs" />
          </div>
        )
      },
    },
    {
      accessorKey: "comment",
      header: "Comment",
      size: 200,
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.getValue("comment") as string | null | undefined
        return (
          <div className="max-w-[200px]">
            <TruncatedCell value={value} searchTerm={searchTerm} className="text-xs" />
          </div>
        )
      },
    }
  )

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
