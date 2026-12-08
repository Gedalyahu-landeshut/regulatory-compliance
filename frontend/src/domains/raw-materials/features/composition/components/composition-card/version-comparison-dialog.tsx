"use client"

import * as React from "react"
import { useCallback, useEffect, useState } from "react"
import { format } from "date-fns"
import { GitCompareArrows, Loader2, Plus, Minus, Equal } from "lucide-react"

import { getCompositionVersion } from "@/domains/raw-materials/api/composition"
import type {
  CompositionResponse,
  CompositionVersionHistoryResponse,
  IngredientCompositionResponse,
  AllergenCompositionResponse,
} from "@/domains/raw-materials/api/composition"
import { getSelectedIdentifierDisplay } from "@/domains/raw-materials/models"

import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { Badge } from "@/shared/ui/badge"
import { Skeleton } from "@/shared/ui/skeleton"
import { ScrollArea } from "@/shared/ui/scroll-area"
import { cn } from "@/shared/lib/utils"

// ============================================================================
// Types
// ============================================================================

interface VersionComparisonDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  rawMaterialId: string
  versionToCompare: CompositionVersionHistoryResponse | null
  latestVersion: CompositionVersionHistoryResponse | null
}

type ChangeType = "added" | "removed" | "modified" | "unchanged"

interface ComparisonIngredient {
  substanceId: string
  inciNameEu: string
  identifierDisplay: string
  oldPercentage?: number
  newPercentage?: number
  changeType: ChangeType
}

// ============================================================================
// Helper Functions
// ============================================================================

function formatDate(dateString: string): string {
  try {
    return format(new Date(dateString), "MMM d, yyyy")
  } catch {
    return dateString
  }
}

function formatPercentage(value?: number): string {
  if (value === undefined || value === null) return "—"
  return `${value.toFixed(4)}%`
}

function getChangeIcon(changeType: ChangeType) {
  switch (changeType) {
    case "added":
      return <Plus className="h-4 w-4 text-green-600" />
    case "removed":
      return <Minus className="h-4 w-4 text-red-600" />
    case "modified":
      return <GitCompareArrows className="h-4 w-4 text-amber-600" />
    case "unchanged":
      return <Equal className="h-4 w-4 text-slate-400" />
  }
}

function getRowClassName(changeType: ChangeType): string {
  switch (changeType) {
    case "added":
      return "bg-green-50"
    case "removed":
      return "bg-red-50"
    case "modified":
      return "bg-amber-50"
    default:
      return ""
  }
}

function compareCompositions(
  oldComposition: CompositionResponse | null,
  newComposition: CompositionResponse | null
): ComparisonIngredient[] {
  if (!oldComposition && !newComposition) return []

  const oldIngredients = oldComposition?.ingredients ?? []
  const newIngredients = newComposition?.ingredients ?? []
  const oldAllergens = oldComposition?.allergens ?? []
  const newAllergens = newComposition?.allergens ?? []

  // Combine ingredients and allergens, using substanceId as key
  const oldMap = new Map<string, IngredientCompositionResponse | AllergenCompositionResponse>()
  const newMap = new Map<string, IngredientCompositionResponse | AllergenCompositionResponse>()

  oldIngredients.forEach((ing) => oldMap.set(ing.substanceId, ing))
  oldAllergens.forEach((alg) => oldMap.set(alg.substanceId, alg))
  newIngredients.forEach((ing) => newMap.set(ing.substanceId, ing))
  newAllergens.forEach((alg) => newMap.set(alg.substanceId, alg))

  const allSubstanceIds = new Set([...oldMap.keys(), ...newMap.keys()])
  const result: ComparisonIngredient[] = []

  allSubstanceIds.forEach((substanceId) => {
    const oldEntry = oldMap.get(substanceId)
    const newEntry = newMap.get(substanceId)

    if (!oldEntry && newEntry) {
      // Added in new version
      result.push({
        substanceId,
        inciNameEu: newEntry.inciNameEu,
        identifierDisplay: getSelectedIdentifierDisplay(newEntry.identifiers, newEntry.selectedIdentifierId),
        newPercentage: newEntry.percentageUsed,
        changeType: "added",
      })
    } else if (oldEntry && !newEntry) {
      // Removed in new version
      result.push({
        substanceId,
        inciNameEu: oldEntry.inciNameEu,
        identifierDisplay: getSelectedIdentifierDisplay(oldEntry.identifiers, oldEntry.selectedIdentifierId),
        oldPercentage: oldEntry.percentageUsed,
        changeType: "removed",
      })
    } else if (oldEntry && newEntry) {
      // Check if modified
      const isModified = oldEntry.percentageUsed !== newEntry.percentageUsed
      result.push({
        substanceId,
        inciNameEu: newEntry.inciNameEu,
        identifierDisplay: getSelectedIdentifierDisplay(newEntry.identifiers, newEntry.selectedIdentifierId),
        oldPercentage: oldEntry.percentageUsed,
        newPercentage: newEntry.percentageUsed,
        changeType: isModified ? "modified" : "unchanged",
      })
    }
  })

  // Sort: changes first (added, removed, modified), then unchanged
  const changeOrder: Record<ChangeType, number> = {
    added: 0,
    removed: 1,
    modified: 2,
    unchanged: 3,
  }

  return result.sort((a, b) => changeOrder[a.changeType] - changeOrder[b.changeType])
}

// ============================================================================
// Component
// ============================================================================

export function VersionComparisonDialog({
  open,
  onOpenChange,
  rawMaterialId,
  versionToCompare,
  latestVersion,
}: VersionComparisonDialogProps) {
  const [oldComposition, setOldComposition] = useState<CompositionResponse | null>(null)
  const [newComposition, setNewComposition] = useState<CompositionResponse | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<Error | null>(null)

  const fetchCompositions = useCallback(async () => {
    if (!versionToCompare || !latestVersion) return

    setLoading(true)
    setError(null)

    try {
      const [oldData, newData] = await Promise.all([
        getCompositionVersion(rawMaterialId, versionToCompare.id),
        getCompositionVersion(rawMaterialId, latestVersion.id),
      ])
      setOldComposition(oldData)
      setNewComposition(newData)
    } catch (err) {
      setError(err instanceof Error ? err : new Error("Failed to load compositions"))
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, versionToCompare, latestVersion])

  useEffect(() => {
    if (open && versionToCompare && latestVersion) {
      fetchCompositions()
    }
  }, [open, fetchCompositions, versionToCompare, latestVersion])

  // Reset state when dialog closes
  useEffect(() => {
    if (!open) {
      setOldComposition(null)
      setNewComposition(null)
      setError(null)
    }
  }, [open])

  const comparisonData = compareCompositions(oldComposition, newComposition)
  const changesCount = comparisonData.filter((c) => c.changeType !== "unchanged").length

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="w-[70vw]! max-w-none! max-h-[85vh] flex flex-col">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <GitCompareArrows className="h-5 w-5" />
            Version Comparison
          </DialogTitle>
          <DialogDescription>
            {versionToCompare && latestVersion && (
              <>
                Comparing V{versionToCompare.versionNumber} ({formatDate(versionToCompare.createdDate)}) with V{latestVersion.versionNumber} ({formatDate(latestVersion.createdDate)})
              </>
            )}
          </DialogDescription>
        </DialogHeader>

        <div className="flex-1 overflow-hidden">
          {loading ? (
            <div className="space-y-2 p-4">
              {[...Array(8)].map((_, i) => (
                <Skeleton key={i} className="h-12 w-full" />
              ))}
            </div>
          ) : error ? (
            <div className="text-center py-8 text-red-600">
              Failed to load compositions for comparison.
            </div>
          ) : (
            <div className="space-y-4">
              {/* Summary */}
              <div className="flex items-center gap-4 px-1">
                <Badge variant="outline" className="bg-green-50 text-green-700 border-green-300">
                  <Plus className="h-3 w-3 mr-1" />
                  {comparisonData.filter((c) => c.changeType === "added").length} Added
                </Badge>
                <Badge variant="outline" className="bg-red-50 text-red-700 border-red-300">
                  <Minus className="h-3 w-3 mr-1" />
                  {comparisonData.filter((c) => c.changeType === "removed").length} Removed
                </Badge>
                <Badge variant="outline" className="bg-amber-50 text-amber-700 border-amber-300">
                  <GitCompareArrows className="h-3 w-3 mr-1" />
                  {comparisonData.filter((c) => c.changeType === "modified").length} Modified
                </Badge>
                <Badge variant="outline" className="bg-slate-50 text-slate-600 border-slate-300">
                  <Equal className="h-3 w-3 mr-1" />
                  {comparisonData.filter((c) => c.changeType === "unchanged").length} Unchanged
                </Badge>
              </div>

              {/* Comparison Table */}
              <ScrollArea className="h-[50vh]">
                <div className="rounded-md border">
                  <Table>
                    <TableHeader>
                      <TableRow>
                        <TableHead className="w-[50px]">Change</TableHead>
                        <TableHead>INCI Name (EU)</TableHead>
                        <TableHead className="w-[150px]">CAS Number</TableHead>
                        <TableHead className="w-[120px] text-right">
                          V{versionToCompare?.versionNumber} %
                        </TableHead>
                        <TableHead className="w-[120px] text-right">
                          V{latestVersion?.versionNumber} %
                        </TableHead>
                        <TableHead className="w-[100px] text-right">Difference</TableHead>
                      </TableRow>
                    </TableHeader>
                    <TableBody>
                      {comparisonData.length === 0 ? (
                        <TableRow>
                          <TableCell colSpan={6} className="text-center py-8 text-muted-foreground">
                            No ingredients to compare.
                          </TableCell>
                        </TableRow>
                      ) : (
                        comparisonData.map((item) => {
                          const diff =
                            item.newPercentage !== undefined && item.oldPercentage !== undefined
                              ? item.newPercentage - item.oldPercentage
                              : null

                          return (
                            <TableRow
                              key={item.substanceId}
                              className={cn(getRowClassName(item.changeType))}
                            >
                              <TableCell>{getChangeIcon(item.changeType)}</TableCell>
                              <TableCell className="font-medium">{item.inciNameEu}</TableCell>
                              <TableCell className="font-mono text-sm">
                                {item.identifierDisplay}
                              </TableCell>
                              <TableCell className="text-right font-mono">
                                {item.changeType === "added" ? (
                                  <span className="text-slate-400">—</span>
                                ) : (
                                  formatPercentage(item.oldPercentage)
                                )}
                              </TableCell>
                              <TableCell className="text-right font-mono">
                                {item.changeType === "removed" ? (
                                  <span className="text-slate-400">—</span>
                                ) : (
                                  formatPercentage(item.newPercentage)
                                )}
                              </TableCell>
                              <TableCell className="text-right font-mono">
                                {diff !== null && item.changeType === "modified" ? (
                                  <span
                                    className={cn(
                                      diff > 0 ? "text-green-600" : "text-red-600"
                                    )}
                                  >
                                    {diff > 0 ? "+" : ""}
                                    {diff.toFixed(4)}%
                                  </span>
                                ) : (
                                  <span className="text-slate-400">—</span>
                                )}
                              </TableCell>
                            </TableRow>
                          )
                        })
                      )}
                    </TableBody>
                  </Table>
                </div>
              </ScrollArea>

              {/* Totals Comparison */}
              {oldComposition && newComposition && (
                <div className="grid grid-cols-2 gap-4 pt-2 border-t">
                  <div className="p-3 rounded-lg bg-slate-50">
                    <div className="text-sm text-muted-foreground mb-1">
                      V{versionToCompare?.versionNumber} Total
                    </div>
                    <div className="text-lg font-semibold font-mono">
                      {(oldComposition.validationSummary?.totalPercentage ?? 0).toFixed(4)}%
                    </div>
                  </div>
                  <div className="p-3 rounded-lg bg-slate-50">
                    <div className="text-sm text-muted-foreground mb-1">
                      V{latestVersion?.versionNumber} Total
                    </div>
                    <div className="text-lg font-semibold font-mono">
                      {(newComposition.validationSummary?.totalPercentage ?? 0).toFixed(4)}%
                    </div>
                  </div>
                </div>
              )}
            </div>
          )}
        </div>
      </DialogContent>
    </Dialog>
  )
}
