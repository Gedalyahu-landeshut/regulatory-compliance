"use client"

import { format } from "date-fns"
import type { SiteResponse } from "@/domains/companies/types"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Separator } from "@/shared/ui/separator"

interface SiteDetailCardProps {
  site: SiteResponse
}

function Field({ label, value }: { label: string; value?: string | null }) {
  if (!value) return null
  return (
    <div className="space-y-1">
      <p className="text-xs text-muted-foreground">{label}</p>
      <p className="text-sm">{value}</p>
    </div>
  )
}

function formatDate(dateStr: string): string {
  try {
    return format(new Date(dateStr), "MMM d, yyyy 'at' HH:mm")
  } catch {
    return dateStr
  }
}

export function SiteDetailCard({ site }: SiteDetailCardProps) {
  return (
    <Card className="border-slate-200 bg-white shadow-sm">
      <CardHeader className="pb-4">
        <CardTitle className="text-lg font-semibold">
          {site.siteName || site.city}
        </CardTitle>
      </CardHeader>
      <CardContent>
        <div className="grid grid-cols-2 gap-x-8 gap-y-4">
          <Field label="Site Name" value={site.siteName} />
          <Field label="Country" value={site.country} />
          <Field label="City" value={site.city} />
          <Field label="ZIP Code" value={site.zipCode} />
          <Field label="Address" value={site.address} />
          <Field label="State / Region" value={site.stateRegion} />
          <Field label="Phone" value={site.phoneNumber} />
          <Field label="Email" value={site.email} />
          <Field label="China Manufacturer" value={site.chinaManufacturer} />
        </div>

        {(site.createdDate || site.modifiedDate) && (
          <>
            <Separator className="my-4" />
            <div className="grid grid-cols-2 gap-x-8 gap-y-2">
              {site.createdDate && (
                <p className="text-xs text-muted-foreground">
                  Created {formatDate(site.createdDate)}
                  {site.createdBy && <> by <span className="font-medium">{site.createdBy}</span></>}
                </p>
              )}
              {site.modifiedDate && (
                <p className="text-xs text-muted-foreground">
                  Last modified {formatDate(site.modifiedDate)}
                  {site.modifiedBy && <> by <span className="font-medium">{site.modifiedBy}</span></>}
                </p>
              )}
            </div>
          </>
        )}
      </CardContent>
    </Card>
  )
}
