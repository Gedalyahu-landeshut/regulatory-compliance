"use client"

import { AlertTriangle } from "lucide-react"
import type { RegulatoryAlert } from "../../../types"
import { cn } from "@/shared/lib/utils"

interface RegulatoryAlertsBannerProps {
  alerts: RegulatoryAlert[]
}

const SEVERITY_STYLES: Record<RegulatoryAlert["severity"], string> = {
  critical: "border-red-200 bg-red-50 text-red-900",
  warning: "border-amber-200 bg-amber-50 text-amber-900",
}

export function RegulatoryAlertsBanner({ alerts }: RegulatoryAlertsBannerProps) {
  if (alerts.length === 0) return null
  return (
    <div id="regulatory-alerts-banner" className="space-y-1.5">
      {alerts.map((a) => (
        <div
          key={a.id}
          className={cn(
            "flex items-start gap-2 rounded-md border px-3 py-2 text-sm",
            SEVERITY_STYLES[a.severity],
          )}
        >
          <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0" />
          <span>{a.message}</span>
        </div>
      ))}
    </div>
  )
}
