"use client"

import { Search } from "lucide-react"

import type { Site } from "@/domains/raw-materials/api/sites"
import { BATCH_STATUSES } from "@/domains/raw-materials/lib/batches-reference-data"
import { Input } from "@/shared/ui/input"
import { Checkbox } from "@/shared/ui/checkbox"
import { Label } from "@/shared/ui/label"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"

const ALL = "__all__"

interface BatchFiltersProps {
  search: string
  onSearchChange: (value: string) => void
  siteId: string
  onSiteChange: (value: string) => void
  statusId: string
  onStatusChange: (value: string) => void
  showExpired: boolean
  onShowExpiredChange: (value: boolean) => void
  totalCount: number
  activeCount: number
  sites: Site[]
}

/** Filter bar above the batch table (§3.1). Dumb component — fully controlled via props. */
export function BatchFilters({
  search,
  onSearchChange,
  siteId,
  onSiteChange,
  statusId,
  onStatusChange,
  showExpired,
  onShowExpiredChange,
  totalCount,
  activeCount,
  sites,
}: BatchFiltersProps) {
  return (
    <div className="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
      <div className="flex flex-1 flex-col gap-3 sm:flex-row sm:items-center">
        <div className="relative w-full sm:max-w-xs">
          <Search className="pointer-events-none absolute left-2.5 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
          <Input
            value={search}
            onChange={(e) => onSearchChange(e.target.value)}
            placeholder="Search lot no…"
            className="pl-8"
            aria-label="Search batches"
          />
        </div>

        <Select value={siteId || ALL} onValueChange={(v) => onSiteChange(v === ALL ? "" : v)}>
          <SelectTrigger className="w-full sm:w-48" aria-label="Filter by site">
            <SelectValue placeholder="All sites" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value={ALL}>All sites</SelectItem>
            {sites.map((s) => (
              <SelectItem key={s.id} value={s.id}>
                {s.name}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>

        <Select
          value={statusId || ALL}
          onValueChange={(v) => onStatusChange(v === ALL ? "" : v)}
        >
          <SelectTrigger className="w-full sm:w-44" aria-label="Filter by status">
            <SelectValue placeholder="All statuses" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value={ALL}>All statuses</SelectItem>
            {BATCH_STATUSES.map((s) => (
              <SelectItem key={s.id} value={s.id}>
                {s.label}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>

        <div className="flex items-center gap-2">
          <Checkbox
            id="show-expired"
            checked={showExpired}
            onCheckedChange={(v) => onShowExpiredChange(v === true)}
          />
          <Label htmlFor="show-expired" className="cursor-pointer text-sm text-slate-600">
            Show expired
          </Label>
        </div>
      </div>

      <div className="whitespace-nowrap text-sm text-slate-500">
        <span className="font-medium text-slate-700">{totalCount}</span>{" "}
        {totalCount === 1 ? "batch" : "batches"} ·{" "}
        <span className="font-medium text-slate-700">{activeCount}</span> active
      </div>
    </div>
  )
}
