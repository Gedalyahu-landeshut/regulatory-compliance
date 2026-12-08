"use client"

import * as React from "react"
import { ColumnDef } from "@tanstack/react-table"
import { formatDistanceToNow } from "date-fns"
import {
  TestTube2,
  Beaker,
  AlertTriangle,
  MapPin,
  Globe,
} from "lucide-react"
import type { BlacklistListItem, RuleType } from "../types"
import { Badge } from "@/shared/ui/badge"
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"
import { buildSortableHeader } from "@/shared/lib/table-utils"
import { TruncatedCell } from "@/shared/components/truncated-cell"

// Static icon mapping to avoid dynamic imports causing render loops
const RULE_TYPE_ICONS: Record<RuleType, React.ComponentType<{ className?: string }>> = {
  substance: TestTube2,
  impurity: Beaker,
  warning: AlertTriangle,
  origin: MapPin,
  regulatory: Globe,
}

const RULE_TYPE_LABELS: Record<RuleType, string> = {
  substance: "Substances",
  impurity: "Impurities",
  warning: "RM Warnings",
  origin: "Origins",
  regulatory: "Regulatory",
}

const RULE_TYPE_COLORS: Record<RuleType, string> = {
  substance: "text-blue-600",
  impurity: "text-purple-600",
  warning: "text-amber-600",
  origin: "text-green-600",
  regulatory: "text-slate-600",
}

interface CreateBlacklistColumnsProps {
  searchTerm?: string
  onView?: (blacklist: BlacklistListItem) => void
}

/**
 * Creates column definitions for the blacklist list table
 *
 * Columns:
 * - Name: Clickable name linking to detail view
 * - Brands: Badge chips showing associated brands
 * - Rules: Count badge
 * - Rule Types: Icon indicators for which rule types exist
 * - Last Modified: Relative timestamp
 */
export function createBlacklistColumns({
  searchTerm = "",
  onView,
}: CreateBlacklistColumnsProps): ColumnDef<BlacklistListItem>[] {
  return [
    // Name Column (always visible, sortable)
    {
      accessorKey: "name",
      header: buildSortableHeader("Name"),
      size: Number.MAX_SAFE_INTEGER, // Takes all remaining space
      enableHiding: false, // Always visible
      cell: ({ row }) => {
        const value = row.getValue("name") as string
        return (
          <div
            className="max-w-full cursor-pointer"
            onClick={() => onView?.(row.original)}
          >
            <TruncatedCell
              value={value}
              searchTerm={searchTerm}
              className="text-xs font-semibold text-blue-600 hover:text-blue-700"
            />
          </div>
        )
      },
    },

    // Brands Column
    {
      accessorKey: "brands",
      header: "Brands",
      size: 200,
      enableHiding: true,
      cell: ({ row }) => {
        const brands = row.getValue("brands") as string[]

        if (brands.length === 0) {
          return <span className="text-xs text-slate-400">—</span>
        }

        const displayBrands = brands.slice(0, 2)
        const remainingCount = brands.length - 2

        return (
          <div className="flex flex-wrap gap-1">
            {displayBrands.map((brand, index) => (
              <Badge
                key={index}
                variant="secondary"
                className="text-xs bg-slate-100 text-slate-700 hover:bg-slate-200"
              >
                {brand}
              </Badge>
            ))}
            {remainingCount > 0 && (
              <TooltipProvider>
                <Tooltip>
                  <TooltipTrigger asChild>
                    <Badge
                      variant="secondary"
                      className="text-xs bg-slate-100 text-slate-700 hover:bg-slate-200 cursor-help"
                    >
                      +{remainingCount}
                    </Badge>
                  </TooltipTrigger>
                  <TooltipContent>
                    <div className="max-w-xs">
                      <p className="text-xs font-semibold mb-1">All brands:</p>
                      {brands.map((brand, index) => (
                        <p key={index} className="text-xs">
                          {brand}
                        </p>
                      ))}
                    </div>
                  </TooltipContent>
                </Tooltip>
              </TooltipProvider>
            )}
          </div>
        )
      },
    },

    // Rules Count Column
    {
      accessorKey: "rulesCount",
      header: buildSortableHeader("Rules"),
      size: 100,
      enableHiding: true,
      cell: ({ row }) => {
        const count = row.getValue("rulesCount") as number
        return (
          <Badge
            variant="outline"
            className="text-xs bg-blue-50 text-blue-700 border-blue-200"
          >
            {count} {count === 1 ? "rule" : "rules"}
          </Badge>
        )
      },
    },

    // Rule Types Column
    {
      accessorKey: "ruleTypes",
      header: "Rule Types",
      size: 150,
      enableHiding: true,
      cell: ({ row }) => {
        const ruleTypes = row.getValue("ruleTypes") as RuleType[]

        return (
          <div className="flex gap-1">
            <TooltipProvider>
              {ruleTypes.map((type) => {
                const Icon = RULE_TYPE_ICONS[type]
                const label = RULE_TYPE_LABELS[type]
                const color = RULE_TYPE_COLORS[type]

                if (!Icon) return null

                return (
                  <Tooltip key={type}>
                    <TooltipTrigger asChild>
                      <div
                        className={`flex items-center justify-center w-6 h-6 rounded ${color} bg-opacity-10 cursor-help`}
                      >
                        <Icon className="w-4 h-4" />
                      </div>
                    </TooltipTrigger>
                    <TooltipContent>
                      <p className="text-xs">{label}</p>
                    </TooltipContent>
                  </Tooltip>
                )
              })}
            </TooltipProvider>
          </div>
        )
      },
    },

    // Last Modified Column
    {
      accessorKey: "lastModified",
      header: buildSortableHeader("Last Modified"),
      size: 150,
      enableHiding: true,
      cell: ({ row }) => {
        const dateString = row.getValue("lastModified") as string
        try {
          const date = new Date(dateString)
          const relativeTime = formatDistanceToNow(date, { addSuffix: true })
          return (
            <TooltipProvider>
              <Tooltip>
                <TooltipTrigger asChild>
                  <span className="text-xs text-slate-600 cursor-help">
                    {relativeTime}
                  </span>
                </TooltipTrigger>
                <TooltipContent>
                  <p className="text-xs">
                    {date.toLocaleString("en-US", {
                      dateStyle: "medium",
                      timeStyle: "short",
                    })}
                  </p>
                </TooltipContent>
              </Tooltip>
            </TooltipProvider>
          )
        } catch (error) {
          return <span className="text-xs text-slate-400">—</span>
        }
      },
    },
  ]
}
