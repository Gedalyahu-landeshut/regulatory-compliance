import { ColumnDef } from "@tanstack/react-table"
import { formatDate, formatConcentration } from "./utils"
import type { ImpurityRestriction, ConcentrationValue } from "../types"
import { Info } from "lucide-react"
import { Tooltip, TooltipTrigger, TooltipContent } from "@/shared/ui/tooltip"
import { formatDistanceToNow, format } from "date-fns"
import { enUS } from "date-fns/locale"
import { buildSortableHeader, createActionsColumn } from "@/shared/lib/table-utils"

// Local English-only date formatters
function formatRelativeDateEnglish(date: string | number | Date) {
  if (!date) return "—"
  try {
    return formatDistanceToNow(new Date(date), {
      addSuffix: true,
      locale: enUS
    })
  } catch (error) {
    console.error("formatRelativeDateEnglish error", error)
    return "—"
  }
}

function formatFullDate(date: string | number | Date, pattern = "dd MMM yyyy HH:mm") {
  if (!date) return "—"
  try {
    return format(new Date(date), pattern, { locale: enUS })
  } catch (error) {
    console.error("formatFullDate error", error)
    return "—"
  }
}

interface RestrictionsColumnsConfig {
  onEdit?: (restriction: ImpurityRestriction) => void
  onDelete?: (restriction: ImpurityRestriction) => void
}

export function createRestrictionsColumns(
  config?: RestrictionsColumnsConfig
): ColumnDef<ImpurityRestriction>[] {
  const columns: ColumnDef<ImpurityRestriction>[] = [
    {
      accessorKey: "restrictionList",
      header: buildSortableHeader("Restriction List"),
      enableSorting: true,
      size: 180,
      cell: ({ row }) => {
        const restriction = row.original
        return <span className="font-medium">{restriction.restrictionList.name}</span>
      },
    },
    {
      accessorKey: "applicationsAndUses",
      header: "Application & Use",
      enableSorting: false,
      size: 200,
      cell: ({ row }) => {
        const restriction = row.original
        const applicationsAndUses = restriction.applicationsAndUses || []
        if (applicationsAndUses.length === 0) {
          return <span className="text-slate-400">—</span>
        }
        const names = applicationsAndUses.map((app) => app.name).join(", ")
        return (
          <Tooltip>
            <TooltipTrigger asChild>
              <div className="truncate cursor-help text-sm max-w-full">
                {names}
              </div>
            </TooltipTrigger>
            <TooltipContent className="max-w-md">
              <p className="text-sm">{names}</p>
            </TooltipContent>
          </Tooltip>
        )
      },
    },
    {
      accessorKey: "maxConcentration",
      header: "Max Concentration",
      enableSorting: false,
      size: 160,
      cell: ({ row }) => {
        const concentration = row.getValue("maxConcentration") as
          | ConcentrationValue
          | null
          | undefined
        return <span>{formatConcentration(concentration)}</span>
      },
    },
    {
      accessorKey: "comment",
      header: "Comment",
      enableSorting: false,
      cell: ({ row }) => {
        const comment = row.getValue("comment") as string | null | undefined
        if (!comment) {
          return <span className="text-slate-400">—</span>
        }
        return (
          <Tooltip>
            <TooltipTrigger asChild>
              <div className="truncate cursor-help text-sm max-w-full">
                {comment}
              </div>
            </TooltipTrigger>
            <TooltipContent className="max-w-md">
              <p className="text-sm whitespace-pre-wrap">{comment}</p>
            </TooltipContent>
          </Tooltip>
        )
      },
    },
    {
      accessorKey: "modifiedDate",
      header: buildSortableHeader("Last Modified"),
      enableSorting: true,
      size: 180,
      cell: ({ row }) => {
        const restriction = row.original
        const relativeDate = formatRelativeDateEnglish(restriction.modifiedDate)
        const displayText = restriction.modifiedBy
          ? `${relativeDate} • ${restriction.modifiedBy}`
          : relativeDate

        return (
          <Tooltip>
            <TooltipTrigger asChild>
              <div className="flex items-center gap-1.5 text-sm text-muted-foreground cursor-help">
                <Info className="h-3 w-3 shrink-0" />
                <span className="truncate">{displayText}</span>
              </div>
            </TooltipTrigger>
            <TooltipContent>
              <div className="space-y-1">
                <div>Created: {formatFullDate(restriction.createdDate, "dd MMM yyyy HH:mm")}{restriction.createdBy ? ` by ${restriction.createdBy}` : ''}</div>
                <div>Modified: {formatFullDate(restriction.modifiedDate, "dd MMM yyyy HH:mm")}{restriction.modifiedBy ? ` by ${restriction.modifiedBy}` : ''}</div>
              </div>
            </TooltipContent>
          </Tooltip>
        )
      },
    },
  ]

  // Add actions column if handlers are provided
  if (config?.onEdit || config?.onDelete) {
    columns.push(
      createActionsColumn({
        onEdit: config.onEdit,
        onDelete: config.onDelete,
        size: 100,
      })
    )
  }

  return columns
}
