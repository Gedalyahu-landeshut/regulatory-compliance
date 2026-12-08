"use client"

import { useState, useMemo } from "react"
import { ColumnFiltersState } from "@tanstack/react-table"
import { Package, X, Search, Lock } from "lucide-react"

import { useRawMaterials } from "@/domains/substances/hooks/description/raw-materials-card/use-raw-materials"
import { CardSkeleton } from "@/domains/substances/components/card-skeleton"
import { createRawMaterialsColumns } from "./raw-materials-columns"
import { RawMaterialsTable } from "./raw-materials-table"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Input } from "@/shared/ui/input"
import { Separator } from "@/shared/ui/separator"
import { LockedCardOverlay } from "../locked-card-overlay"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"

interface RawMaterialsTableCardProps {
  substanceId: string
}

export function RawMaterialsTableCard({ substanceId }: RawMaterialsTableCardProps) {
  const isNewSubstance = substanceId === "new"
  const { data: rawMaterials, loading, error } = useRawMaterials(substanceId)

  // Filter states
  const [nameFilter, setNameFilter] = useState("")
  const [codeFilter, setCodeFilter] = useState("")
  const [siteFilter, setSiteFilter] = useState("all")

  // Get unique sites for filter dropdown
  const uniqueSites = useMemo(() => {
    const sites = new Set(rawMaterials.map((rm) => rm.siteCode))
    return Array.from(sites).sort()
  }, [rawMaterials])

  // Derive column filters from filter states (Pattern 3: Derive state)
  const columnFilters = useMemo<ColumnFiltersState>(() => {
    const filters: ColumnFiltersState = []

    if (nameFilter) {
      filters.push({ id: "commercialName", value: nameFilter })
    }
    if (codeFilter) {
      filters.push({ id: "code", value: codeFilter })
    }
    if (siteFilter !== "all") {
      filters.push({ id: "siteCode", value: siteFilter })
    }

    return filters
  }, [nameFilter, codeFilter, siteFilter])

  // Clear all filters
  const clearFilters = () => {
    setNameFilter("")
    setCodeFilter("")
    setSiteFilter("all")
  }

  const columns = useMemo(() => createRawMaterialsColumns(), [])
  const isFiltered = nameFilter || codeFilter || siteFilter !== "all"

  if (loading) return <CardSkeleton />
  if (error) {
    return (
      <Card>
        <CardContent className="pt-6">
          <div className="text-sm text-destructive">Error: {error.message}</div>
        </CardContent>
      </Card>
    )
  }

  return (
    <LockedCardOverlay isLocked={isNewSubstance}>
      <Card>
        <CardHeader>
          <div className="flex items-center gap-2">
            {isNewSubstance && <Lock className="h-4 w-4 text-slate-400" />}
            <CardTitle className="flex items-center gap-2 text-base">
              <Package className="h-5 w-5" />
              Raw Materials
            </CardTitle>
          </div>
        </CardHeader>
      <CardContent className="space-y-3">
        {/* Filters */}
        <div className="space-y-3">
          {/* Filter inputs row */}
          <div className="grid gap-3 grid-cols-1 sm:grid-cols-2 lg:grid-cols-3">
            {/* Name Filter */}
            <div className="space-y-2">
              <label className="text-sm font-medium text-slate-700">
                Raw Material
              </label>
              <div className="relative">
                <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
                <Input
                  placeholder="Search name..."
                  value={nameFilter}
                  onChange={(e) => setNameFilter(e.target.value)}
                  className="pl-10 h-10 text-sm"
                />
              </div>
            </div>

            {/* Code Filter */}
            <div className="space-y-2">
              <label className="text-sm font-medium text-slate-700">
                Code
              </label>
              <div className="relative">
                <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
                <Input
                  placeholder="Search code..."
                  value={codeFilter}
                  onChange={(e) => setCodeFilter(e.target.value)}
                  className="pl-10 h-10 text-sm"
                />
              </div>
            </div>

            {/* Site Filter */}
            {uniqueSites.length > 0 && (
              <div className="space-y-2">
                <label className="text-sm font-medium text-slate-700">
                  Site
                </label>
                <Select value={siteFilter} onValueChange={setSiteFilter}>
                  <SelectTrigger className="h-10 text-sm">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="all">All Sites</SelectItem>
                    {uniqueSites.map((site) => (
                      <SelectItem key={site} value={site}>
                        {site}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
            )}
          </div>

          {/* Clear button - full width */}
          {isFiltered && (
            <Button
              variant="outline"
              onClick={clearFilters}
              className="gap-2 text-sm h-10 w-full"
            >
              <X className="h-4 w-4" />
              Clear Filters
            </Button>
          )}
        </div>

        {/* Separator and Table */}
        <Separator />
        <RawMaterialsTable
          data={rawMaterials}
          columns={columns}
          columnFilters={columnFilters}
        />
      </CardContent>
    </Card>
    </LockedCardOverlay>
  )
}
