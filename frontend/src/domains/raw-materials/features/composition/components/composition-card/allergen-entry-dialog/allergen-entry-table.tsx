"use client"

import * as React from "react"
import { useMemo, useState } from "react"
import { Search } from "lucide-react"

import type { SubstanceIdentifier } from "@/domains/substances/types"
import { formatIdentifierLabel } from "@/domains/raw-materials/models"
import { isAllergenEntryDirty } from "@/domains/raw-materials/hooks/composition"
import { findAllergenRowViolation } from "../../../lib/percentage-rules"

import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { Input } from "@/shared/ui/input"
import { Badge } from "@/shared/ui/badge"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { cn } from "@/shared/lib/utils"

// ============================================================================
// Types
// ============================================================================

interface AllergenEntry {
  substanceId: string
  percentageUsed: string
  originalPercentage: string
  /** Stored min/max of an existing row — not editable here, but the typed % used is checked against them (MP-731). */
  percentageMin?: number
  percentageMax?: number
  isExisting: boolean
  identifiers: SubstanceIdentifier[]
  selectedIdentifierId: string | null
  inciNameEu?: string
  inciNameUs?: string
  allergenGroupNames?: string[]
}

interface AllergenEntryTableProps {
  /** All allergen entries to display */
  entries: AllergenEntry[]
  /** Callback when percentage changes */
  onPercentageChange: (substanceId: string, value: string) => void
  /** Callback when identifier changes */
  onIdentifierChange: (substanceId: string, identifierId: string) => void
}

type EntryStatus = "new" | "existing" | "modified" | "to-remove"

// ============================================================================
// Helper Functions
// ============================================================================

/**
 * Validate percentage value
 */
function validatePercentage(value: string): string | null {
  if (!value.trim()) return null
  const num = parseFloat(value)
  if (isNaN(num)) return "Must be a valid number"
  if (num < 0) return "Must be non-negative"
  if (num > 100) return "Cannot exceed 100%"
  return null
}

// ============================================================================
// Helper Functions
// ============================================================================

/**
 * Determine the visual status of an entry for badge display.
 */
function getEntryStatus(entry: AllergenEntry): EntryStatus {
  const currentValue = entry.percentageUsed.trim()
  const currentNum = parseFloat(currentValue) || 0
  // The hook's definition, so the badge, the save gate and what is actually submitted agree.
  const hasChanged = isAllergenEntryDirty(entry)

  if (!entry.isExisting) {
    return currentNum > 0 ? "new" : "existing" // "existing" = no change needed for non-existing
  }

  if (hasChanged) {
    return currentNum <= 0 ? "to-remove" : "modified"
  }

  return "existing"
}

/**
 * Get status badge styling.
 */
function getStatusBadge(status: EntryStatus): { label: string; className: string } {
  switch (status) {
    case "new":
      return {
        label: "New",
        className: "bg-green-100 text-green-800 border-green-300",
      }
    case "modified":
      return {
        label: "Modified",
        className: "bg-amber-100 text-amber-800 border-amber-300",
      }
    case "to-remove":
      return {
        label: "To Remove",
        className: "bg-red-100 text-red-800 border-red-300",
      }
    case "existing":
    default:
      return {
        label: "Existing",
        className: "bg-slate-100 text-slate-600 border-slate-300",
      }
  }
}

/**
 * Get flattened CAS numbers from identifiers for search purposes.
 */
function getCasNumbersFromIdentifiers(identifiers: SubstanceIdentifier[]): string[] {
  return identifiers.flatMap((id) => id.casNumbers || [])
}

// ============================================================================
// Component
// ============================================================================

export function AllergenEntryTable({
  entries,
  onPercentageChange,
  onIdentifierChange,
}: AllergenEntryTableProps) {
  const [searchTerm, setSearchTerm] = useState("")

  // Filter entries by search term
  const filteredEntries = useMemo(() => {
    if (!searchTerm.trim()) return entries

    const term = searchTerm.toLowerCase()
    return entries.filter(
      (entry) =>
        (entry.inciNameEu?.toLowerCase().includes(term) ?? false) ||
        (entry.inciNameUs?.toLowerCase().includes(term) ?? false) ||
        getCasNumbersFromIdentifiers(entry.identifiers).some((cas) => cas.toLowerCase().includes(term)) ||
        ((entry.allergenGroupNames ?? []).some((group) =>
          group.toLowerCase().includes(term)
        ))
    )
  }, [entries, searchTerm])

  // Stats for display
  const stats = useMemo(() => {
    const withPercentage = entries.filter(
      (e) => parseFloat(e.percentageUsed) > 0
    ).length
    const changed = entries.filter(isAllergenEntryDirty).length
    return { total: entries.length, withPercentage, changed }
  }, [entries])

  return (
    <div className="space-y-3">
      {/* Search and stats row */}
      <div className="flex items-center justify-between gap-4">
        <div className="relative flex-1 max-w-sm">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
          <Input
            placeholder="Search allergens..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="pl-9"
          />
        </div>
        <div className="flex items-center gap-3 text-sm text-muted-foreground">
          <span>{stats.total} allergens</span>
          <span className="text-slate-300">|</span>
          <span>{stats.withPercentage} with %</span>
          {stats.changed > 0 && (
            <>
              <span className="text-slate-300">|</span>
              <span className="text-amber-600 font-medium">
                {stats.changed} unsaved
              </span>
            </>
          )}
        </div>
      </div>

      {/* Table */}
      <div className="rounded-md border">
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead className="w-[250px]">INCI Name (EU)</TableHead>
              <TableHead className="w-[180px]">Identifier</TableHead>
              <TableHead className="w-[180px]">Allergen Group(s)</TableHead>
              <TableHead className="w-[130px]">% Used</TableHead>
              <TableHead className="w-[100px]">Status</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {filteredEntries.length === 0 ? (
              <TableRow>
                <TableCell
                  colSpan={5}
                  className="text-center py-8 text-muted-foreground"
                >
                  {searchTerm
                    ? "No allergens match your search."
                    : "No allergen substances available."}
                </TableCell>
              </TableRow>
            ) : (
              filteredEntries.map((entry) => {
                const status = getEntryStatus(entry)
                const statusBadge = getStatusBadge(status)
                // The per-cell bounds check first, then MP-731's cross-field rule against the
                // row's stored min/max. One message at a time, on the only editable cell there is.
                const boundsError = validatePercentage(entry.percentageUsed)
                const ruleMessage = findAllergenRowViolation(entry)?.message ?? null
                const validationError = boundsError ?? ruleMessage
                // A breach the user has not touched is reported but does NOT block Save (AC5 — it
                // is not submitted, so it cannot be refused), so it is flagged in amber as a
                // standing warning instead of red for "fix this before you can save".
                const isStaleBreach =
                  boundsError === null && ruleMessage !== null && !isAllergenEntryDirty(entry)
                const showStatus = isAllergenEntryDirty(entry)

                return (
                  <TableRow
                    key={entry.substanceId}
                    className={cn(
                      status === "new" && "bg-green-50/50",
                      status === "modified" && "bg-amber-50/50",
                      status === "to-remove" && "bg-red-50/50"
                    )}
                  >
                    {/* INCI Name */}
                    <TableCell>
                      <div className="font-medium text-slate-900">
                        {entry.inciNameEu}
                      </div>
                      {entry.inciNameUs !== entry.inciNameEu && (
                        <div className="text-xs text-muted-foreground">
                          US: {entry.inciNameUs}
                        </div>
                      )}
                    </TableCell>

                    {/* Identifier Selection */}
                    <TableCell>
                      {entry.identifiers.length <= 1 ? (
                        <span className="font-mono text-sm">
                          {entry.identifiers.length === 1
                            ? formatIdentifierLabel(entry.identifiers[0])
                            : "—"}
                        </span>
                      ) : (
                        <Select
                          value={entry.selectedIdentifierId ?? undefined}
                          onValueChange={(value) =>
                            onIdentifierChange(entry.substanceId, value)
                          }
                        >
                          <SelectTrigger className="h-8 w-[160px] text-sm">
                            <SelectValue />
                          </SelectTrigger>
                          <SelectContent>
                            {entry.identifiers.map((identifier) => (
                              <SelectItem key={identifier.id} value={identifier.id}>
                                {formatIdentifierLabel(identifier)}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                      )}
                    </TableCell>

                    {/* Allergen Groups */}
                    <TableCell>
                      <div className="flex flex-wrap gap-1">
                        {entry.allergenGroupNames && entry.allergenGroupNames.length > 0 ? (
                          entry.allergenGroupNames.map((group) => (
                            <Badge
                              key={group}
                              variant="outline"
                              className="bg-orange-50 text-orange-700 border-orange-200 text-xs"
                            >
                              {group}
                            </Badge>
                          ))
                        ) : (
                          <span className="text-muted-foreground text-sm">—</span>
                        )}
                      </div>
                    </TableCell>

                    {/* Percentage Input */}
                    <TableCell>
                      <div className="relative">
                        <Input
                          type="number"
                          step="0.000001"
                          min="0"
                          max="100"
                          placeholder="0.000000"
                          value={entry.percentageUsed}
                          onChange={(e) =>
                            onPercentageChange(entry.substanceId, e.target.value)
                          }
                          className={cn(
                            "h-8 w-[110px] pr-6 font-mono text-sm",
                            validationError &&
                              (isStaleBreach
                                ? "border-amber-500 focus-visible:ring-amber-500"
                                : "border-red-500 focus-visible:ring-red-500")
                          )}
                        />
                        <span className="absolute right-2 top-1/2 -translate-y-1/2 text-muted-foreground text-sm">
                          %
                        </span>
                      </div>
                      {validationError && (
                        <p
                          className={cn(
                            "text-xs mt-1",
                            isStaleBreach ? "text-amber-600" : "text-red-500"
                          )}
                        >
                          {validationError}
                        </p>
                      )}
                    </TableCell>

                    {/* Status Badge */}
                    <TableCell>
                      {showStatus || entry.isExisting ? (
                        <Badge
                          variant="outline"
                          className={cn("text-xs", statusBadge.className)}
                        >
                          {statusBadge.label}
                        </Badge>
                      ) : (
                        <span className="text-muted-foreground text-sm">—</span>
                      )}
                    </TableCell>
                  </TableRow>
                )
              })
            )}
          </TableBody>
        </Table>
      </div>
    </div>
  )
}
