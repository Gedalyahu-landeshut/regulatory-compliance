"use client"

import * as React from "react"
import { ColumnDef } from "@tanstack/react-table"
import type { FormulationResponse } from "@/domains/formulation/types"
import {
  buildSortableHeader,
  createActionsColumn,
  createAuditColumn,
} from "@/shared/lib/table-utils"
import { TruncatedCell } from "@/shared/components/truncated-cell"
import { Check } from "lucide-react"

interface CreateFormulationColumnsProps {
  mode: "dashboard" | "selection"
  searchTerm?: string
  selectedFormulation?: string
  onEdit?: (entry: FormulationResponse) => void
  onDelete?: (entry: FormulationResponse) => void
}

/**
 * Column factory for Formulation tables
 *
 * Creates column definitions that adapt based on mode:
 * - Dashboard mode: Includes actions and audit columns
 * - Selection mode: Includes selection indicator, excludes actions/audit
 */
export function createFormulationColumns({
  mode,
  searchTerm = "",
  selectedFormulation,
  onEdit,
  onDelete,
}: CreateFormulationColumnsProps): ColumnDef<FormulationResponse>[] {
  const columns: ColumnDef<FormulationResponse>[] = []

  // Selection indicator column (selection mode only)
  if (mode === "selection") {
    columns.push({
      id: "selected",
      header: "",
      size: 40,
      enableHiding: false,
      cell: ({ row }) => {
        const isSelected = row.getValue("name") === selectedFormulation
        return (
          <div className="flex items-center justify-center">
            {isSelected && <Check className="h-4 w-4 text-blue-600" />}
          </div>
        )
      },
    })
  }

  // Name column (always visible)
  columns.push({
    accessorKey: "name",
    header: buildSortableHeader("Name"),
    size: Number.MAX_SAFE_INTEGER,
    enableHiding: false,
    cell: ({ row }) => {
      const value = row.getValue("name") as string
      const isSelected = mode === "selection" && value === selectedFormulation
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

  // Description column
  columns.push({
    accessorKey: "description",
    header: "Description",
    size: 300,
    enableHiding: true,
    cell: ({ row }) => {
      const value = row.getValue("description") as string | null | undefined
      return (
        <div className="max-w-[300px]">
          <TruncatedCell value={value} searchTerm={searchTerm} className="text-xs" />
        </div>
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
