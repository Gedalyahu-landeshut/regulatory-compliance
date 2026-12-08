"use client"

import * as React from "react"
import { ColumnDef } from "@tanstack/react-table"
import { format } from "date-fns"
import { Edit, Trash2, Files } from "lucide-react"

import type { RestrictionData } from "@/domains/substances/api/restrictions"
import { Badge } from "@/shared/ui/badge"
import { Button } from "@/shared/ui/button"
import { Checkbox } from "@/shared/ui/checkbox"
import { createAuditColumn } from "@/shared/lib/table-utils"

/**
 * Create column definitions for the restrictions table
 * This function takes action handlers as parameters to maintain separation of concerns
 */
export function createRestrictionsColumns(
  onEdit: (restriction: RestrictionData) => void,
  onDuplicate: (restriction: RestrictionData) => void,
  onDelete: (restriction: RestrictionData) => void
): ColumnDef<RestrictionData>[] {
  return [
    // Selection column
    {
      id: "select",
      header: ({ table }) => (
        <div className="w-min">
          <Checkbox
            checked={
              table.getIsAllPageRowsSelected() ||
              (table.getIsSomePageRowsSelected() && "indeterminate")
            }
            onCheckedChange={(value) => table.toggleAllPageRowsSelected(!!value)}
            aria-label="Select all"
          />
        </div>
      ),
      cell: ({ row }) => (
        <div className="w-min">
          <Checkbox
            checked={row.getIsSelected()}
            onCheckedChange={(value) => row.toggleSelected(!!value)}
            aria-label="Select row"
          />
        </div>
      ),
      enableSorting: false,
      enableHiding: false,
    },

    // Geographic Area column
    {
      accessorKey: "country",
      header: "Geographic Area",
      enableHiding: false,
      cell: ({ row }) => {
        const country = row.getValue("country") as { code: string; name: string } | undefined
        if (!country) return <span className="text-xs text-muted-foreground">-</span>

        return (
          <span className="text-xs font-medium whitespace-nowrap">
            {country.name} ({country.code})
          </span>
        )
      },
      filterFn: (row, id, value) => {
        const country = row.getValue(id) as { code: string; name: string } | undefined
        if (!country) return false
        return country.code === value || country.name === value
      },
    },

    // Applications column
    {
      accessorKey: "applications",
      header: "Application",
      enableHiding: false,
      cell: ({ row }) => {
        // Backend returns applications as array of objects with { id, name, ... }
        const apps = row.getValue("applications") as Array<{ name: string }> | undefined
        if (!apps || apps.length === 0) {
          return <span className="text-xs text-muted-foreground">-</span>
        }
        return (
          <div className="flex flex-wrap gap-1 -ml-1">
            {apps.slice(0, 2).map((app) => (
              <Badge key={app.name} variant="secondary" className="text-xs">
                {app.name}
              </Badge>
            ))}
            {apps.length > 2 && (
              <Badge variant="secondary" className="text-xs">
                +{apps.length - 2}
              </Badge>
            )}
          </div>
        )
      },
      filterFn: (row, id, value) => {
        const apps = row.getValue(id) as Array<{ name: string }> | undefined
        if (!apps) return false
        return apps.some((app) => app.name === value)
      },
    },

    // Restriction Type column
    {
      accessorKey: "substanceRestrictionType",
      header: "Type",
      enableHiding: false,
      cell: ({ row }) => (
        <Badge variant="outline" className="text-xs whitespace-nowrap">
          {row.getValue("substanceRestrictionType")}
        </Badge>
      ),
    },

    // Maximum Percentage column
    {
      accessorKey: "maximumPercentage",
      header: "Max %",
      enableHiding: false,
      cell: ({ row }) => {
        const value = row.getValue("maximumPercentage") as number | undefined
        return (
          <span className="font-mono text-xs whitespace-nowrap">
            {value != null ? `${value.toFixed(6)}%` : "—"}
          </span>
        )
      },
    },

    // Application and Use Notes column
    {
      accessorKey: "applicationAndUseNotes",
      header: "Application & Use Notes",
      enableHiding: true,
      cell: ({ row }) => {
        const notes = row.getValue("applicationAndUseNotes") as string | undefined
        return (
          <span className="text-xs">
            {notes || "—"}
          </span>
        )
      },
    },

    // Regulatory Reference column
    {
      accessorKey: "regulatoryReference",
      header: "Reference",
      enableHiding: true,
      cell: ({ row }) => {
        const ref = row.getValue("regulatoryReference") as string | undefined
        return (
          <span className="text-xs">
            {ref || "—"}
          </span>
        )
      },
    },

    // Observations column
    {
      accessorKey: "observations",
      header: "Observations",
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.getValue("observations") as string | undefined
        return (
          <span className="text-xs">
            {value || "—"}
          </span>
        )
      },
    },

    // Internal Comment column
    {
      accessorKey: "internalComment",
      header: "Internal Comment",
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.getValue("internalComment") as string | undefined
        return (
          <span className="text-xs">
            {value || "—"}
          </span>
        )
      },
    },

    // Labeling Requirements column
    {
      accessorKey: "labelingRequirements",
      header: "Labeling Requirements",
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.getValue("labelingRequirements") as string | undefined
        return (
          <span className="text-xs">
            {value || "—"}
          </span>
        )
      },
    },

    // Date of Revision column
    {
      accessorKey: "dateOfRevision",
      header: "Revised",
      enableHiding: true,
      cell: ({ row }) => {
        const date = row.getValue("dateOfRevision") as string | undefined
        return (
          <span className="text-xs whitespace-nowrap">
            {date ? format(new Date(date), "MMM dd, yyyy") : "—"}
          </span>
        )
      },
    },

    // Source column
    {
      accessorKey: "source",
      header: "Source",
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.getValue("source") as string | undefined
        return (
          <span className="text-xs">
            {value || "—"}
          </span>
        )
      },
    },

    // Regulatory Category column
    {
      accessorKey: "regulatoryCategory",
      header: "Regulatory Category",
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.getValue("regulatoryCategory") as string | undefined
        return (
          <span className="text-xs">
            {value || "—"}
          </span>
        )
      },
    },

    // Safety Concern column
    {
      accessorKey: "safetyConcern",
      header: "Safety Concern",
      enableHiding: true,
      cell: ({ row }) => {
        const value = row.getValue("safetyConcern") as string | undefined
        return (
          <span className="text-xs">
            {value || "—"}
          </span>
        )
      },
    },

    // Initial Listing Date column
    {
      accessorKey: "initialListingDate",
      header: "Initial Listing",
      enableHiding: true,
      cell: ({ row }) => {
        const date = row.getValue("initialListingDate") as string | undefined
        return (
          <span className="text-xs whitespace-nowrap">
            {date ? format(new Date(date), "MMM dd, yyyy") : "—"}
          </span>
        )
      },
    },

    // Allowed Until column
    {
      accessorKey: "allowedUntil",
      header: "Allowed Until",
      enableHiding: true,
      cell: ({ row }) => {
        const date = row.getValue("allowedUntil") as string | undefined
        return (
          <span className="text-xs whitespace-nowrap">
            {date ? format(new Date(date), "MMM dd, yyyy") : "—"}
          </span>
        )
      },
    },

    // Last Modified column (audit trail with tooltip)
    createAuditColumn<RestrictionData>({}),

    // Actions column
    {
      id: "actions",
      header: "Actions",
      enableSorting: false,
      enableHiding: false,
      cell: ({ row }) => {
        const restriction = row.original
        return (
          <div className="flex items-center gap-1">
            <Button
              variant="ghost"
              size="sm"
              onClick={() => onEdit(restriction)}
              className="h-8 w-8 p-0"
              title="Edit restriction"
            >
              <Edit className="h-4 w-4" />
            </Button>
            <Button
              variant="ghost"
              size="sm"
              onClick={() => onDuplicate(restriction)}
              className="h-8 w-8 p-0"
              title="Duplicate restriction"
            >
              <Files className="h-4 w-4" />
            </Button>
            <Button
              variant="ghost"
              size="sm"
              onClick={() => onDelete(restriction)}
              className="h-8 w-8 p-0 text-destructive hover:text-destructive"
              title="Delete restriction"
            >
              <Trash2 className="h-4 w-4" />
            </Button>
          </div>
        )
      },
    },
  ]
}
