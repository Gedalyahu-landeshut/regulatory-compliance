"use client"

import { useState, useMemo, useCallback } from "react"
import {
  AlertTriangle,
  XCircle,
  Beaker,
  DollarSign,
  Building2,
} from "lucide-react"
import {
  CommandDialog,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
  CommandSeparator,
} from "@/shared/ui/command"
import { Badge } from "@/shared/ui/badge"
import { cn } from "@/shared/lib/utils"
import { useWorkspace } from "../../../../contexts/workspace-context"
import {
  searchRawMaterials,
  MOCK_RAW_MATERIALS_DB,
} from "../../../../lib/mock-data"
import type { RawMaterialSearchResult } from "../../../../types"

export function SearchDialog() {
  const { state, closeSearch, addItem } = useWorkspace()
  const [search, setSearch] = useState("")

  const currentItemIds = useMemo(() => {
    return state.trial?.items.map((item) => item.rawMaterialId) || []
  }, [state.trial])

  const searchResults = useMemo(() => {
    if (!search.trim()) {
      // Show recent/popular items when no search
      return MOCK_RAW_MATERIALS_DB.slice(0, 10)
    }

    return searchRawMaterials(search, {
      textOperator: "CONTAINS",
      excludeIds: currentItemIds,
    })
  }, [search, currentItemIds])

  const handleSelect = useCallback(
    (rawMaterial: RawMaterialSearchResult) => {
      const targetPhase = state.searchTargetPhase || "A"

      addItem({
        rawMaterial,
        phase: targetPhase,
        percentage: 1.0,
      })

      setSearch("")
      closeSearch()
    },
    [state.searchTargetPhase, addItem, closeSearch]
  )

  const handleOpenChange = (open: boolean) => {
    if (!open) {
      setSearch("")
      closeSearch()
    }
  }

  return (
    <CommandDialog open={state.isSearchOpen} onOpenChange={handleOpenChange}>
      <CommandInput
        placeholder="Search by code, name, or INCI..."
        value={search}
        onValueChange={setSearch}
      />
      <CommandList>
        <CommandEmpty>No ingredients found.</CommandEmpty>

        {state.searchTargetPhase && (
          <div className="px-4 py-2 text-xs text-muted-foreground">
            Adding to <span className="font-medium">Phase {state.searchTargetPhase}</span>
          </div>
        )}

        <CommandGroup heading="Raw Materials">
          {searchResults.map((rm) => (
            <SearchResultItem
              key={rm.id}
              rawMaterial={rm}
              isAlreadyUsed={currentItemIds.includes(rm.id)}
              onSelect={() => handleSelect(rm)}
            />
          ))}
        </CommandGroup>

        <CommandSeparator />

        <CommandGroup heading="Quick Actions">
          <CommandItem className="text-muted-foreground">
            <Beaker className="mr-2 h-4 w-4" />
            <span>Create new raw material...</span>
          </CommandItem>
        </CommandGroup>
      </CommandList>
    </CommandDialog>
  )
}

interface SearchResultItemProps {
  rawMaterial: RawMaterialSearchResult
  isAlreadyUsed: boolean
  onSelect: () => void
}

function SearchResultItem({
  rawMaterial,
  isAlreadyUsed,
  onSelect,
}: SearchResultItemProps) {
  return (
    <CommandItem
      value={`${rawMaterial.code} ${rawMaterial.name} ${rawMaterial.inciName}`}
      onSelect={onSelect}
      disabled={isAlreadyUsed}
      className={cn(
        "flex items-center justify-between py-3",
        isAlreadyUsed && "opacity-50"
      )}
    >
      <div className="flex items-center gap-3 min-w-0 flex-1">
        {/* Indicators */}
        <div className="flex flex-col gap-1">
          {rawMaterial.isBlacklisted && (
            <XCircle className="h-4 w-4 text-red-500" />
          )}
          {rawMaterial.isCmr && <XCircle className="h-4 w-4 text-red-500" />}
          {rawMaterial.hasRestrictions && !rawMaterial.isBlacklisted && (
            <AlertTriangle className="h-4 w-4 text-amber-500" />
          )}
          {rawMaterial.isAllergen && (
            <AlertTriangle className="h-4 w-4 text-amber-500" />
          )}
        </div>

        {/* Main Info */}
        <div className="flex flex-col min-w-0">
          <div className="flex items-center gap-2">
            <span className="font-mono text-xs text-muted-foreground">
              {rawMaterial.code}
            </span>
            <span className="font-medium text-sm truncate">
              {rawMaterial.name}
            </span>
          </div>
          <span className="text-xs text-muted-foreground truncate">
            {rawMaterial.inciName}
          </span>
        </div>
      </div>

      {/* Right side info */}
      <div className="flex items-center gap-4 flex-shrink-0">
        {/* Supplier */}
        {rawMaterial.supplierName && (
          <div className="flex items-center gap-1 text-xs text-muted-foreground">
            <Building2 className="h-3 w-3" />
            <span className="max-w-[100px] truncate">
              {rawMaterial.supplierName}
            </span>
          </div>
        )}

        {/* Cost */}
        <div className="flex items-center gap-1 text-xs">
          <DollarSign className="h-3 w-3 text-muted-foreground" />
          {rawMaterial.costPerKg !== null ? (
            <span className="tabular-nums">{rawMaterial.costPerKg.toFixed(2)} €</span>
          ) : (
            <span className="text-amber-600">N/A</span>
          )}
        </div>

        {/* Status Badges */}
        <div className="flex items-center gap-1">
          {rawMaterial.isBlacklisted && (
            <Badge variant="destructive" className="text-[10px] h-5">
              BLACKLIST
            </Badge>
          )}
          {rawMaterial.isCmr && (
            <Badge variant="destructive" className="text-[10px] h-5">
              CMR
            </Badge>
          )}
          {isAlreadyUsed && (
            <Badge variant="secondary" className="text-[10px] h-5">
              In Formula
            </Badge>
          )}
        </div>
      </div>
    </CommandItem>
  )
}
