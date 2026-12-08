import { ColumnDef } from "@tanstack/react-table"
import { Edit, Trash2 } from "lucide-react"
import { Badge } from "@/shared/ui/badge"
import { Button } from "@/shared/ui/button"
import {
  buildSortableHeader,
  createActionsColumn,
  formatRelativeDate,
} from "@/shared/lib/table-utils"
import { TruncatedCell } from "@/shared/components/truncated-cell"
import { EntityConfig, ReferenceDataItem } from "../types"

/**
 * Boolean extra columns rendered as a Yes/No badge. `false` and a missing value both
 * read "No". Other boolean columns fall through to the generic cell.
 */
const YES_NO_BADGE_KEYS = new Set(["active", "usableInFormula", "defaultForNewRawMaterial"])

/**
 * Generic column factory for reference data tables.
 * Creates columns based on EntityConfig definition.
 */
export function createReferenceDataColumns(
  config: EntityConfig,
  onEdit: (item: ReferenceDataItem) => void,
  onDelete: (item: ReferenceDataItem) => void
): ColumnDef<ReferenceDataItem>[] {
  const columns: ColumnDef<ReferenceDataItem>[] = []

  // Name column (always first)
  const nameField = config.fields.find((f) => f.key === config.nameField)
  if (nameField) {
    columns.push({
      accessorKey: config.nameField,
      header: buildSortableHeader(nameField.label),
      size: 200,
      cell: ({ row }) => {
        const value = row.original[config.nameField as keyof ReferenceDataItem]
        return <TruncatedCell value={String(value)} />
      },
    })
  }

  // Extra columns from config
  if (config.extraColumns) {
    for (const extraCol of config.extraColumns) {
      if (extraCol.key === "colorCode" || extraCol.key === "color") {
        columns.push({
          accessorKey: extraCol.key,
          header: extraCol.label,
          size: extraCol.width ?? 100,
          cell: ({ row }) => {
            const colorValue = row.original[extraCol.key as keyof ReferenceDataItem] as string | undefined
            if (!colorValue) return "—"
            return (
              <div className="flex items-center gap-2">
                <div
                  className="h-6 w-6 rounded border border-slate-200"
                  style={{ backgroundColor: colorValue }}
                />
                <span className="text-xs text-slate-600">{colorValue}</span>
              </div>
            )
          },
        })
      } else if (YES_NO_BADGE_KEYS.has(extraCol.key)) {
        const key = extraCol.key
        columns.push({
          accessorKey: key,
          header: extraCol.label,
          size: extraCol.width ?? 80,
          cell: ({ row }) => {
            const value = row.original[key as keyof ReferenceDataItem] === true
            return (
              <Badge variant={value ? "default" : "secondary"}>
                {value ? "Yes" : "No"}
              </Badge>
            )
          },
        })
      } else if (extraCol.key === "displayOrder") {
        columns.push({
          accessorKey: "displayOrder",
          header: buildSortableHeader(extraCol.label),
          size: extraCol.width ?? 80,
          cell: ({ row }) => {
            const displayOrder = row.original.displayOrder
            return displayOrder !== undefined && displayOrder !== null
              ? String(displayOrder)
              : "—"
          },
        })
      } else if (extraCol.key === "code") {
        columns.push({
          accessorKey: "code",
          header: extraCol.label,
          size: extraCol.width ?? 100,
          cell: ({ row }) => {
            const code = row.original.code
            return code ? <span className="font-mono text-sm">{code}</span> : "—"
          },
        })
      } else if (extraCol.key === "managed") {
        // Config-driven "managed" badge: the entity declares which fields mark a row as
        // system-only vs. standard-managed and the label strings (see EntityConfig.managedBadge).
        // Without that config the column renders nothing entity-specific and stays generic.
        const badge = config.managedBadge
        columns.push({
          accessorKey: "managed",
          header: extraCol.label,
          size: extraCol.width ?? 110,
          enableSorting: false,
          cell: ({ row }) => {
            if (!badge) return null
            const isSystem = Boolean(
              row.original[badge.systemField as keyof ReferenceDataItem]
            )
            const isStandard = Boolean(
              row.original[badge.standardField as keyof ReferenceDataItem]
            )
            if (isSystem) return <Badge variant="secondary">{badge.systemLabel}</Badge>
            if (isStandard) return <Badge variant="secondary">{badge.standardLabel}</Badge>
            return <Badge variant="outline">{badge.customLabel}</Badge>
          },
        })
      } else if (extraCol.key === "type") {
        columns.push({
          accessorKey: "type",
          header: extraCol.label,
          size: extraCol.width ?? 120,
          cell: ({ row }) => {
            const type = row.original.type
            return type ? <TruncatedCell value={String(type)} /> : "—"
          },
        })
      } else if (extraCol.resolvedLabelKey) {
        const labelKey = extraCol.resolvedLabelKey
        columns.push({
          accessorKey: extraCol.key,
          header: extraCol.label,
          size: extraCol.width ?? 150,
          cell: ({ row }) => {
            const resolvedLabel = row.original[labelKey as keyof ReferenceDataItem] as
              | string
              | undefined
            return resolvedLabel ? <TruncatedCell value={resolvedLabel} /> : "—"
          },
        })
      } else if (extraCol.key === "resultType") {
        const field = config.fields.find((f) => f.key === "resultType")
        const options = (field?.type === "select" ? field.options : undefined) ?? []
        columns.push({
          accessorKey: "resultType",
          header: extraCol.label,
          size: extraCol.width ?? 140,
          cell: ({ row }) => {
            const raw = row.original["resultType" as keyof ReferenceDataItem] as string | undefined
            if (!raw) return "—"
            const match = options.find((o) => o.value === raw)
            return <TruncatedCell value={match?.label ?? raw} />
          },
        })
      } else {
        // Generic column for other extra columns
        columns.push({
          accessorKey: extraCol.key,
          header: extraCol.label,
          size: extraCol.width ?? 150,
          cell: ({ row }) => {
            const value = row.original[extraCol.key as keyof ReferenceDataItem]
            return value ? <TruncatedCell value={String(value)} /> : "—"
          },
        })
      }
    }
  }

  // Last Modified column (inline, not using createAuditColumn since fields are optional)
  columns.push({
    accessorKey: "modifiedDate",
    header: buildSortableHeader("Last Modified"),
    size: 180,
    enableHiding: true,
    cell: ({ row }) => {
      const entity = row.original
      const relativeDate = formatRelativeDate(entity.modifiedDate)
      const displayText = entity.modifiedBy
        ? `${relativeDate} • ${entity.modifiedBy}`
        : relativeDate

      return <span className="text-xs text-slate-600">{displayText}</span>
    },
  })

  // Actions column. When the entity marks some rows system-managed (lockedRowField),
  // those rows render read-only (a badge instead of edit/delete). Other entities keep the
  // standard shared actions column unchanged.
  if (config.lockedRowField) {
    const lockedField = config.lockedRowField
    const lockedLabel = config.lockedBadgeLabel ?? "System"
    columns.push({
      id: "actions",
      header: "Actions",
      size: 120,
      enableSorting: false,
      enableHiding: false,
      cell: ({ row }) => {
        const locked = Boolean(row.original[lockedField as keyof ReferenceDataItem])
        if (locked) {
          return (
            <Badge variant="outline" className="text-slate-400">
              {lockedLabel}
            </Badge>
          )
        }
        return (
          <div className="flex gap-2 [&_button]:cursor-pointer">
            <Button
              variant="ghost"
              size="sm"
              onClick={(e) => {
                e.stopPropagation()
                onEdit(row.original)
              }}
              aria-label="Edit"
            >
              <Edit className="h-4 w-4" />
            </Button>
            <Button
              variant="ghost"
              size="sm"
              onClick={(e) => {
                e.stopPropagation()
                onDelete(row.original)
              }}
              aria-label="Delete"
            >
              <Trash2 className="h-4 w-4" />
            </Button>
          </div>
        )
      },
    })
  } else {
    columns.push(
      createActionsColumn({
        onEdit,
        onDelete,
        size: 120,
        enableHiding: false,
      })
    )
  }

  return columns
}
