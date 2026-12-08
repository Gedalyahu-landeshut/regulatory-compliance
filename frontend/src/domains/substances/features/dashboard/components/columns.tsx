"use client"

import { ColumnDef } from "@tanstack/react-table"
import type { Substance } from "@/domains/substances/types"
import { Badge } from "@/shared/ui/badge"
import { ScrollArea } from "@/shared/ui/scroll-area"
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/shared/ui/popover"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { HighlightText } from "@/shared/components/highlight-text"
import { TruncatedCell } from "@/shared/components/truncated-cell"
import { buildSortableHeader, createActionsColumn, createAuditColumn } from "@/shared/lib/table-utils"

interface SubstancesColumnsProps {
  onView: (substance: Substance) => void
  onDelete: (substance: Substance) => void
  searchTerm?: string
}

export function createColumns({
  onView,
  onDelete,
  searchTerm = "",
}: SubstancesColumnsProps): ColumnDef<Substance>[] {
  const columns: ColumnDef<Substance>[] = [
  {
    accessorKey: "euName",
    header: "EU INCI",
    size: 250,
    enableHiding: false, // Always visible - primary identifier
    cell: ({ row }) => {
      const value = row.getValue("euName") as string
      return (
        <div className="max-w-[250px]">
          <TruncatedCell
            value={value}
            searchTerm={searchTerm}
            className="text-xs font-semibold text-slate-900"
          />
        </div>
      )
    },
  },
  {
    accessorKey: "usName",
    header: "US INCI",
    size: 250,
    enableHiding: false, // Always visible - primary identifier
    cell: ({ row }) => {
      const value = row.getValue("usName") as string
      return (
        <div className="max-w-[250px]">
          <TruncatedCell
            value={value}
            searchTerm={searchTerm}
            className="text-xs font-semibold text-slate-900"
          />
        </div>
      )
    },
  },
  {
    accessorKey: "identifiers",
    header: "CAS / EINECS",
    size: 100,
    enableHiding: false, // Always visible - essential identifier
    cell: ({ row }) => {
      const identifiers = row.original.identifiers

      if (!identifiers || identifiers.length === 0) {
        return <span className="text-slate-400">—</span>
      }

      const firstPair = identifiers[0]
      const firstCas = firstPair.casNumbers && firstPair.casNumbers.length > 0 ? firstPair.casNumbers[0] : null
      const firstEinecs = firstPair.einecsNumbers && firstPair.einecsNumbers.length > 0 ? firstPair.einecsNumbers[0] : null

      return (
        <div className="flex flex-col gap-1">
            {firstCas && (
              <code className="rounded bg-slate-100 px-2 py-1 text-xs font-mono">
                <HighlightText text={firstCas} searchTerm={searchTerm} />
              </code>
            )}
            {firstEinecs && (
              <code className="rounded bg-slate-50 px-2 py-1 text-xs font-mono text-slate-500">
                <HighlightText text={firstEinecs} searchTerm={searchTerm} />
              </code>
            )}
          {identifiers.length > 1 && (
            <Popover>
              <PopoverTrigger asChild onClick={(e) => e.stopPropagation()}>
                <Badge
                  variant="secondary"
                  className="cursor-pointer text-xs w-fit hover:bg-slate-200"
                >
                  +{identifiers.length - 1} more
                </Badge>
              </PopoverTrigger>
              <PopoverContent
                className="w-96"
                align="start"
                onClick={(e) => e.stopPropagation()}
              >
                <div className="space-y-2">
                  <h4 className="font-semibold text-sm">All CAS / EINECS</h4>
                  <ScrollArea className="h-[200px]">
                    <Table>
                      <TableHeader>
                        <TableRow>
                          <TableHead className="text-xs">CAS</TableHead>
                          <TableHead className="text-xs">EINECS</TableHead>
                          <TableHead className="text-xs">Source</TableHead>
                        </TableRow>
                      </TableHeader>
                      <TableBody>
                        {identifiers.map((identifier, idx) => (
                          <TableRow key={identifier.id || idx}>
                            <TableCell className="text-xs">
                              <code className="rounded bg-slate-100 px-2 py-1 font-mono">
                                {identifier.casNumbers && identifier.casNumbers.length > 0 ? (
                                  <HighlightText text={identifier.casNumbers[0]} searchTerm={searchTerm} />
                                ) : (
                                  <span className="text-slate-400">—</span>
                                )}
                              </code>
                            </TableCell>
                            <TableCell className="text-xs">
                              {identifier.einecsNumbers && identifier.einecsNumbers.length > 0 ? (
                                <code className="rounded bg-slate-50 px-2 py-1 font-mono text-slate-500">
                                  <HighlightText text={identifier.einecsNumbers[0]} searchTerm={searchTerm} />
                                </code>
                              ) : (
                                <span className="text-slate-400">—</span>
                              )}
                            </TableCell>
                            <TableCell className="text-xs text-slate-600">
                              {identifier.source || <span className="text-slate-400">—</span>}
                            </TableCell>
                          </TableRow>
                        ))}
                      </TableBody>
                    </Table>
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
    accessorKey: "substanceClass",
    header: "Class",
    size: 100,
    enableHiding: true, // User can hide this column
    cell: ({ row }) => {
      const substanceClass = row.original.substanceClass
      const className = substanceClass?.substanceClass?.name || null

      return (
        <div className="max-w-[180px]">
          {className ? (
            <TruncatedCell
              value={className}
              searchTerm={searchTerm}
              className="text-xs text-slate-600"
            />
          ) : (
            <span className="text-slate-400">—</span>
          )}
        </div>
      )
    },
  },
  {
    accessorKey: "families",
    header: "Families",
    size: 220,
    enableHiding: true, // User can hide this column (breaks at 900px)
    cell: ({ row }) => {
      const families = row.original.families || []
      // Extract family names from assignment objects
      const familyNames = families.map(f =>
        typeof f === 'string' ? f : f.substanceFamily?.name || ''
      ).filter(Boolean)

      return (
        <div className="max-w-[220px]">
          <div className="flex flex-wrap gap-1">
          {familyNames.length === 0 ? (
            <span className="text-slate-400">—</span>
          ) : (
            <>
              {familyNames.slice(0, 2).map((familyName, idx) => (
                <Badge key={idx} variant="outline" className="text-xs">
                  <HighlightText text={familyName} searchTerm={searchTerm} />
                </Badge>
              ))}
              {familyNames.length > 2 && (
                <Popover>
                  <PopoverTrigger asChild onClick={(e) => e.stopPropagation()}>
                    <Badge
                      variant="secondary"
                      className="cursor-pointer text-xs w-fit hover:bg-slate-200"
                    >
                      +{familyNames.length - 2} more
                    </Badge>
                  </PopoverTrigger>
                  <PopoverContent
                    className="w-80"
                    align="start"
                    onClick={(e) => e.stopPropagation()}
                  >
                    <div className="space-y-2">
                      <p className="text-sm font-semibold text-slate-900">
                        All Families ({familyNames.length})
                      </p>
                      <div className="flex flex-wrap gap-1 max-h-48 overflow-y-auto">
                        {familyNames.map((familyName, idx) => (
                          <Badge key={idx} variant="outline" className="text-xs">
                            {familyName}
                          </Badge>
                        ))}
                      </div>
                    </div>
                  </PopoverContent>
                </Popover>
              )}
            </>
          )}
          </div>
        </div>
      )
    },
    filterFn: (row, id, filterValue) => {
      const families = row.original.families || []
      const selectedFamilies = filterValue as string[]

      // If any selected family is in the substance's families, show the row
      return selectedFamilies.some((selectedFamily) =>
        families.some(f => {
          // Handle both string and object formats defensively
          const familyName = typeof f === 'string' ? f : f.substanceFamily?.name
          return familyName === selectedFamily
        })
      )
    },
  },
  {
    accessorKey: "functions",
    header: "Functions",
    size: 240,
    enableHiding: true, // User can hide this column
    cell: ({ row }) => {
      const primaryFunction = row.original.function
      const functionInventories = row.original.functionInventories || []

      // Extract primary function name
      const primaryFunctionName = primaryFunction
        ? (typeof primaryFunction === 'string'
            ? primaryFunction
            : primaryFunction.substanceFunction?.name || '')
        : null

      // Extract function inventory names
      const inventoryNames = functionInventories.map(fi =>
        typeof fi === 'string' ? fi : fi.substanceFunctionInventory?.name || ''
      ).filter(Boolean)

      // Combine all functions with total count
      const totalCount = (primaryFunctionName ? 1 : 0) + inventoryNames.length

      return (
        <div className="max-w-[240px]">
          <div className="flex flex-wrap gap-1">
          {totalCount === 0 ? (
            <span className="text-slate-400">—</span>
          ) : (
            <>
              {/* Primary Function - Blue Badge */}
              {primaryFunctionName && (
                <Badge className="text-xs bg-blue-100 text-blue-800 hover:bg-blue-200 border-blue-200">
                  <HighlightText text={primaryFunctionName} searchTerm={searchTerm} />
                </Badge>
              )}

              {/* First Function Inventory - Slate Badge */}
              {inventoryNames.length > 0 && (
                <Badge className="text-xs bg-slate-100 text-slate-800 hover:bg-slate-200 border-slate-200">
                  <HighlightText text={inventoryNames[0]} searchTerm={searchTerm} />
                </Badge>
              )}

              {/* "+N more" for remaining inventories */}
              {inventoryNames.length > 1 && (
                <Popover>
                  <PopoverTrigger asChild onClick={(e) => e.stopPropagation()}>
                    <Badge
                      variant="secondary"
                      className="cursor-pointer text-xs w-fit hover:bg-slate-200"
                    >
                      +{inventoryNames.length - 1} more
                    </Badge>
                  </PopoverTrigger>
                  <PopoverContent
                    className="w-80"
                    align="start"
                    onClick={(e) => e.stopPropagation()}
                  >
                    <div className="space-y-2">
                      <p className="text-sm font-semibold text-slate-900">
                        All Functions ({totalCount})
                      </p>
                      <div className="flex flex-wrap gap-1 max-h-48 overflow-y-auto">
                        {/* Primary Function */}
                        {primaryFunctionName && (
                          <Badge className="text-xs bg-blue-100 text-blue-800 border-blue-200">
                            {primaryFunctionName}
                          </Badge>
                        )}
                        {/* All Function Inventories */}
                        {inventoryNames.map((name, idx) => (
                          <Badge key={idx} className="text-xs bg-slate-100 text-slate-800 border-slate-200">
                            {name}
                          </Badge>
                        ))}
                      </div>
                    </div>
                  </PopoverContent>
                </Popover>
              )}
            </>
          )}
          </div>
        </div>
      )
    },
    filterFn: (row, id, filterValue) => {
      const primaryFunction = row.original.function
      const functionInventories = row.original.functionInventories || []
      const selectedFunctions = filterValue as string[]

      // Extract primary function name
      const primaryFunctionName = primaryFunction
        ? (typeof primaryFunction === 'string'
            ? primaryFunction
            : primaryFunction.substanceFunction?.name || '')
        : null

      // Extract function inventory names
      const inventoryNames = functionInventories.map(fi =>
        typeof fi === 'string' ? fi : fi.substanceFunctionInventory?.name || ''
      ).filter(Boolean)

      // Combine all function names
      const allFunctionNames = primaryFunctionName
        ? [primaryFunctionName, ...inventoryNames]
        : inventoryNames

      // If any selected function is in the substance's functions, show the row
      return selectedFunctions.some((selectedFunction) =>
        allFunctionNames.includes(selectedFunction)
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
