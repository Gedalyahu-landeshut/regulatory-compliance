"use client"

import * as React from "react"
import { ChevronRight, MapPin, Pencil, Trash2 } from "lucide-react"
import type { SiteResponse } from "@/domains/companies/types"
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from "@/shared/ui/collapsible"
import { ScrollArea } from "@/shared/ui/scroll-area"
import { Badge } from "@/shared/ui/badge"
import { Button } from "@/shared/ui/button"
import { cn } from "@/shared/lib/utils"

interface SitesTreeProps {
  sites: SiteResponse[]
  selectedSiteId: string | null
  onSelect: (siteId: string) => void
  onEdit: (site: SiteResponse) => void
  onDelete: (site: SiteResponse) => void
}

interface CountryGroup {
  country: string
  sites: SiteResponse[]
}

export function SitesTree({
  sites,
  selectedSiteId,
  onSelect,
  onEdit,
  onDelete,
}: SitesTreeProps) {
  const groups = React.useMemo<CountryGroup[]>(() => {
    const map = new Map<string, SiteResponse[]>()
    for (const site of sites) {
      const country = site.country || "Unknown"
      const list = map.get(country)
      if (list) {
        list.push(site)
      } else {
        map.set(country, [site])
      }
    }
    return Array.from(map.entries())
      .sort(([a], [b]) => a.localeCompare(b))
      .map(([country, countrySites]) => ({ country, sites: countrySites }))
  }, [sites])

  if (sites.length === 0) {
    return (
      <p className="text-sm text-muted-foreground text-center py-8">
        No sites yet. Click &quot;Add Site&quot; to create one.
      </p>
    )
  }

  return (
    <ScrollArea className="h-[400px]">
      <div className="space-y-1 pr-3">
        {groups.map((group) => (
          <Collapsible key={group.country} defaultOpen>
            <CollapsibleTrigger className="flex w-full items-center gap-1.5 rounded-md px-2 py-1.5 text-sm font-medium hover:bg-slate-100 group/trigger">
              <ChevronRight className="h-4 w-4 shrink-0 transition-transform duration-200 group-data-[state=open]/trigger:rotate-90" />
              <span className="truncate">{group.country}</span>
              <Badge
                variant="secondary"
                className="ml-auto h-5 min-w-[20px] px-1.5 text-[10px]"
              >
                {group.sites.length}
              </Badge>
            </CollapsibleTrigger>
            <CollapsibleContent>
              <div className="ml-3 border-l border-slate-200 pl-2 space-y-0.5">
                {group.sites.map((site) => (
                  <div
                    key={site.id}
                    className={cn(
                      "group/site flex items-center gap-1.5 rounded-md px-2 py-1.5 text-sm cursor-pointer hover:bg-slate-100",
                      selectedSiteId === site.id &&
                        "bg-primary/10 text-primary font-medium"
                    )}
                    onClick={() => onSelect(site.id)}
                    role="button"
                    tabIndex={0}
                    onKeyDown={(e) => {
                      if (e.key === "Enter" || e.key === " ") {
                        e.preventDefault()
                        onSelect(site.id)
                      }
                    }}
                  >
                    <MapPin className="h-3.5 w-3.5 shrink-0 text-muted-foreground" />
                    <span className="truncate">
                      {site.siteName || site.city}
                    </span>
                    <div className="ml-auto flex items-center gap-0.5 opacity-0 group-hover/site:opacity-100 transition-opacity">
                      <Button
                        variant="ghost"
                        size="icon"
                        className="h-6 w-6"
                        onClick={(e) => {
                          e.stopPropagation()
                          onEdit(site)
                        }}
                        aria-label={`Edit ${site.siteName || site.city}`}
                      >
                        <Pencil className="h-3 w-3" />
                      </Button>
                      <Button
                        variant="ghost"
                        size="icon"
                        className="h-6 w-6 text-destructive hover:text-destructive"
                        onClick={(e) => {
                          e.stopPropagation()
                          onDelete(site)
                        }}
                        aria-label={`Delete ${site.siteName || site.city}`}
                      >
                        <Trash2 className="h-3 w-3" />
                      </Button>
                    </div>
                  </div>
                ))}
              </div>
            </CollapsibleContent>
          </Collapsible>
        ))}
      </div>
    </ScrollArea>
  )
}
