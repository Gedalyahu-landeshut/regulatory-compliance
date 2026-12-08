"use client"

import * as React from "react"
import { FlaskConical } from "lucide-react"

import type { AllergenGroupSummary } from "@/domains/raw-materials/hooks/composition"

import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { Badge } from "@/shared/ui/badge"

// ============================================================================
// Types
// ============================================================================

interface AllergenGroupSummaryTableProps {
  /** Allergen group summaries to display */
  summaries: AllergenGroupSummary[]
}

// ============================================================================
// Component
// ============================================================================

export function AllergenGroupSummaryTable({
  summaries,
}: AllergenGroupSummaryTableProps) {
  // Calculate total across all groups
  const totalConcentration = summaries.reduce(
    (sum, group) => sum + group.totalConcentration,
    0
  )

  return (
    <div className="space-y-3">
      {/* Header */}
      <div className="flex items-center gap-2">
        <FlaskConical className="h-4 w-4 text-orange-600" />
        <h3 className="text-sm font-semibold text-slate-900">
          Allergen Group Summary
        </h3>
        <Badge
          variant="outline"
          className="bg-orange-50 text-orange-700 border-orange-200"
        >
          {summaries.length} group{summaries.length !== 1 ? "s" : ""}
        </Badge>
      </div>

      {/* Summary Table */}
      <div className="rounded-md border">
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead className="w-[250px]">Group Name</TableHead>
              <TableHead className="w-[150px] text-right">Total %</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {summaries.length === 0 ? (
              <TableRow>
                <TableCell
                  colSpan={2}
                  className="text-center py-6 text-muted-foreground"
                >
                  No allergens with concentrations entered.
                </TableCell>
              </TableRow>
            ) : (
              <>
                {summaries.map((group) => (
                  <TableRow key={group.name}>
                    <TableCell>
                      <div className="flex items-center gap-2">
                        <Badge
                          variant="outline"
                          className="bg-orange-50 text-orange-700 border-orange-200"
                        >
                          {group.name}
                        </Badge>
                      </div>
                    </TableCell>
                    <TableCell className="text-right font-mono text-sm">
                      {group.totalConcentration.toFixed(6)}%
                    </TableCell>
                  </TableRow>
                ))}

                {/* Total row */}
                <TableRow className="bg-slate-50 font-semibold">
                  <TableCell>Total Allergen Concentration</TableCell>
                  <TableCell className="text-right font-mono">
                    {totalConcentration.toFixed(6)}%
                  </TableCell>
                </TableRow>
              </>
            )}
          </TableBody>
        </Table>
      </div>

      {/* Info note */}
      <p className="text-xs text-muted-foreground">
        This summary shows real-time totals based on your changes. After saving,
        the composition will be recalculated including any allergens in the main
        ingredient table.
      </p>
    </div>
  )
}
