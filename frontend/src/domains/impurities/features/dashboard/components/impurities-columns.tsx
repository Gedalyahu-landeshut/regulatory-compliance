import { ColumnDef } from "@tanstack/react-table"
import type { Impurity } from "../../../types"
import { buildSortableHeader, createActionsColumn, createAuditColumn } from "@/shared/lib/table-utils"
import { HighlightText } from "@/shared/components/highlight-text"
import { TruncatedCell } from "@/shared/components/truncated-cell"
import { Popover, PopoverContent, PopoverTrigger } from "@/shared/ui/popover"
import { Badge } from "@/shared/ui/badge"
import { ScrollArea } from "@/shared/ui/scroll-area"

interface ImpuritiesColumnsProps {
  onView: (impurity: Impurity) => void
  onDelete: (impurity: Impurity) => void
  searchTerm?: string
}

export function createImpuritiesColumns({
  onView,
  onDelete,
  searchTerm = "",
}: ImpuritiesColumnsProps): ColumnDef<Impurity>[] {
  const columns: ColumnDef<Impurity>[] = [
    {
      accessorKey: "name",
      header: buildSortableHeader("Impurity / Trace Substance"),
      size: Number.MAX_SAFE_INTEGER, // Takes all remaining space (shadcn pattern)
      enableHiding: false, // Always visible - primary identifier
      cell: ({ row }) => (
        <TruncatedCell
          value={row.original.name}
          searchTerm={searchTerm}
          className="text-xs font-semibold text-slate-900"
        />
      ),
    },
    {
      accessorKey: "casNumbers",
      header: "CAS Numbers",
      size: 200,
      enableHiding: true, // Enable TanStack Table visibility control
      cell: ({ row }) => {
        const casNumbers = row.original.casNumbers || []

        if (casNumbers.length === 0) {
          return <span className="text-slate-400">—</span>
        }

        // Show first 2 CAS numbers
        const visibleCasNumbers = casNumbers.slice(0, 2)
        const remainingCount = casNumbers.length - 2

        return (
          <div className="flex flex-wrap gap-1 items-center">
            {visibleCasNumbers.map((cas, idx) => (
              <Badge
                key={idx}
                variant="outline"
                className="text-xs font-mono"
              >
                <HighlightText
                  text={cas}
                  searchTerm={searchTerm}
                />
              </Badge>
            ))}

            {remainingCount > 0 && (
              <Popover>
                <PopoverTrigger asChild onClick={(e) => e.stopPropagation()}>
                  <Badge
                    variant="outline"
                    className="cursor-pointer text-xs hover:bg-slate-100"
                  >
                    +{remainingCount} more
                  </Badge>
                </PopoverTrigger>
                <PopoverContent
                  className="w-80"
                  align="start"
                  onClick={(e) => e.stopPropagation()}
                >
                  <div className="space-y-2">
                    <h4 className="font-medium text-sm">
                      All CAS Numbers ({casNumbers.length})
                    </h4>
                    <ScrollArea className="h-[200px]">
                      <div className="flex flex-col gap-1.5">
                        {casNumbers.map((cas, idx) => (
                          <Badge
                            key={idx}
                            variant="outline"
                            className="text-xs font-mono w-fit"
                          >
                            <HighlightText
                              text={cas}
                              searchTerm={searchTerm}
                            />
                          </Badge>
                        ))}
                      </div>
                    </ScrollArea>
                  </div>
                </PopoverContent>
              </Popover>
            )}
          </div>
        )
      },
    },
    {
      accessorKey: "restrictionLists",
      header: "Restriction Lists",
      size: 300,
      enableHiding: true,
      cell: ({ row }) => {
        const restrictions = row.original.restrictionLists || []

        if (restrictions.length === 0) {
          return <span className="text-slate-400">—</span>
        }

        // Show first 2 restrictions
        const visibleRestrictions = restrictions.slice(0, 2)
        const remainingCount = restrictions.length - 2

        return (
          <div className="flex flex-wrap gap-1 items-center">
            {visibleRestrictions.map((restriction) => (
              <Badge
                key={restriction.id}
                variant="secondary"
                className="text-xs"
              >
                <HighlightText
                  text={restriction.name}
                  searchTerm={searchTerm}
                />
              </Badge>
            ))}

            {remainingCount > 0 && (
              <Popover>
                <PopoverTrigger asChild onClick={(e) => e.stopPropagation()}>
                  <Badge
                    variant="outline"
                    className="cursor-pointer text-xs hover:bg-slate-100"
                  >
                    +{remainingCount} more
                  </Badge>
                </PopoverTrigger>
                <PopoverContent
                  className="w-80"
                  align="start"
                  onClick={(e) => e.stopPropagation()}
                >
                  <div className="space-y-2">
                    <h4 className="font-medium text-sm">
                      All Restriction Lists ({restrictions.length})
                    </h4>
                    <ScrollArea className="h-[200px]">
                      <div className="flex flex-col gap-1.5">
                        {restrictions.map((restriction) => (
                          <Badge
                            key={restriction.id}
                            variant="secondary"
                            className="text-xs w-fit"
                          >
                            <HighlightText
                              text={restriction.name}
                              searchTerm={searchTerm}
                            />
                          </Badge>
                        ))}
                      </div>
                    </ScrollArea>
                  </div>
                </PopoverContent>
              </Popover>
            )}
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
        const comment = row.original.comment
        return (
          <div className="max-w-[200px]">
            <TruncatedCell
              value={comment}
              searchTerm={searchTerm}
              className="text-xs text-slate-700"
            />
          </div>
        )
      },
    },
    // Last Modified column with audit trail (using shared utility)
    createAuditColumn({ size: 180 }),
  ]

  // Add actions column (always visible)
  columns.push(
    createActionsColumn({
      onView,
      onDelete,
      size: 100,
      enableHiding: false,
    })
  )

  return columns
}
