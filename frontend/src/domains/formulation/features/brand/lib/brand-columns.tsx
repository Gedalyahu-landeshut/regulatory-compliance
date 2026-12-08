"use client"

import * as React from "react"
import { ColumnDef } from "@tanstack/react-table"
import { formatDistanceToNow } from "date-fns"
import { Archive, RotateCcw, Pencil, Trash2 } from "lucide-react"
import { Badge } from "@/shared/ui/badge"
import { Button } from "@/shared/ui/button"
import type { BrandSummaryResponse } from "../types"

const ARCHIVED_STATUS = "archived"

interface CreateBrandColumnsProps {
  mode: "dashboard" | "selection"
  onRowClick?: (brand: BrandSummaryResponse) => void
  onEdit?: (brand: BrandSummaryResponse) => void
  onArchive?: (brand: BrandSummaryResponse) => void
  onRestore?: (brand: BrandSummaryResponse) => void
  onDelete?: (brand: BrandSummaryResponse) => void
}

export function createBrandColumns({
  mode,
  onEdit,
  onArchive,
  onRestore,
  onDelete,
}: CreateBrandColumnsProps): ColumnDef<BrandSummaryResponse>[] {
  const columns: ColumnDef<BrandSummaryResponse>[] = []

  columns.push({
    accessorKey: "name",
    header: "Name",
    enableHiding: false,
    cell: ({ row }) => {
      const brand = row.original
      const isArchived = brand.status.name.toLowerCase() === ARCHIVED_STATUS
      return (
        <div className="flex items-center gap-2 min-w-0">
          <span className="font-semibold text-slate-900 truncate">{brand.name}</span>
          {isArchived && (
            <Badge variant="secondary" className="text-[10px] px-1.5 py-0 shrink-0">
              Archived
            </Badge>
          )}
        </div>
      )
    },
  })

  columns.push({
    accessorKey: "brandCode",
    header: "Code",
    cell: ({ row }) => {
      const code = row.original.brandCode
      return code ? (
        <span className="font-mono text-xs text-slate-700">{code}</span>
      ) : (
        <span className="text-slate-400">—</span>
      )
    },
  })

  columns.push({
    id: "brandType",
    header: "Type",
    cell: ({ row }) => {
      const typeName = row.original.brandType.name
      return <Badge variant="outline">{typeName}</Badge>
    },
  })

  if (mode === "dashboard") {
    columns.push({
      accessorKey: "modifiedDate",
      header: "Last Modified",
      cell: ({ row }) => {
        const { modifiedDate, modifiedBy } = row.original
        const relative = formatDistanceToNow(new Date(modifiedDate), { addSuffix: true })
        return (
          <span className="text-slate-500 text-xs whitespace-nowrap">
            {relative} · {modifiedBy}
          </span>
        )
      },
    })
  }

  if (mode === "dashboard") {
    columns.push({
      id: "actions",
      header: "",
      enableHiding: false,
      size: 100,
      cell: ({ row }) => {
        const brand = row.original
        const isArchived = brand.status.name.toLowerCase() === ARCHIVED_STATUS
        return (
          <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
            {isArchived ? (
              <Button
                variant="ghost"
                size="sm"
                className="h-7 px-2 text-xs"
                onClick={(e) => { e.stopPropagation(); onRestore?.(brand) }}
                title="Restore brand"
              >
                <RotateCcw className="h-3.5 w-3.5 mr-1" />
                Restore
              </Button>
            ) : (
              <>
                <Button
                  variant="ghost"
                  size="sm"
                  className="h-7 w-7 p-0"
                  onClick={(e) => { e.stopPropagation(); onEdit?.(brand) }}
                  title="Edit brand"
                >
                  <Pencil className="h-3.5 w-3.5" />
                </Button>
                <Button
                  variant="ghost"
                  size="sm"
                  className="h-7 w-7 p-0 text-slate-500"
                  onClick={(e) => { e.stopPropagation(); onArchive?.(brand) }}
                  title="Archive brand"
                >
                  <Archive className="h-3.5 w-3.5" />
                </Button>
                <Button
                  variant="ghost"
                  size="sm"
                  className="h-7 w-7 p-0 text-red-500 hover:text-red-700"
                  onClick={(e) => { e.stopPropagation(); onDelete?.(brand) }}
                  title="Delete brand"
                >
                  <Trash2 className="h-3.5 w-3.5" />
                </Button>
              </>
            )}
          </div>
        )
      },
    })
  }

  return columns
}
