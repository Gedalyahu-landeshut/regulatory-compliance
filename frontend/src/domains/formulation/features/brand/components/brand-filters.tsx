"use client"

import * as React from "react"
import { Plus } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import { Switch } from "@/shared/ui/switch"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { getActiveBrandTypes } from "../api/brand"
import type { BrandTypeRef } from "../types"

interface BrandFiltersProps {
  searchTerm: string
  onSearchChange: (v: string) => void
  typeFilter: string | undefined
  onTypeFilterChange: (v: string | undefined) => void
  showArchived: boolean
  onShowArchivedChange: (v: boolean) => void
  totalElements: number
  onCreateClick: () => void
}

export function BrandFilters({
  searchTerm,
  onSearchChange,
  typeFilter,
  onTypeFilterChange,
  showArchived,
  onShowArchivedChange,
  totalElements,
  onCreateClick,
}: BrandFiltersProps) {
  const [brandTypes, setBrandTypes] = React.useState<BrandTypeRef[]>([])

  React.useEffect(() => {
    getActiveBrandTypes().then(setBrandTypes).catch(() => {})
  }, [])

  return (
    <div className="flex flex-wrap items-center gap-3">
      <Input
        value={searchTerm}
        onChange={(e) => onSearchChange(e.target.value)}
        placeholder="Search by name or code…"
        className="h-8 w-[220px]"
      />

      <Select
        value={typeFilter ?? "ALL"}
        onValueChange={(v) => onTypeFilterChange(v === "ALL" ? undefined : v)}
      >
        <SelectTrigger className="h-8 w-[160px]">
          <SelectValue placeholder="All types" />
        </SelectTrigger>
        <SelectContent>
          <SelectItem value="ALL">All types</SelectItem>
          {brandTypes.map((t) => (
            <SelectItem key={t.id} value={t.id}>
              {t.name}
            </SelectItem>
          ))}
        </SelectContent>
      </Select>

      <div className="flex items-center gap-2">
        <Switch
          id="show-archived"
          checked={showArchived}
          onCheckedChange={onShowArchivedChange}
        />
        <Label htmlFor="show-archived" className="text-sm text-slate-600 cursor-pointer">
          Show archived
        </Label>
      </div>

      <div className="ml-auto flex items-center gap-3">
        <span className="text-sm text-slate-500">
          {totalElements} {totalElements === 1 ? "brand" : "brands"}
        </span>
        <Button onClick={onCreateClick} size="sm" className="gap-1.5">
          <Plus className="h-4 w-4" />
          Create
        </Button>
      </div>
    </div>
  )
}
