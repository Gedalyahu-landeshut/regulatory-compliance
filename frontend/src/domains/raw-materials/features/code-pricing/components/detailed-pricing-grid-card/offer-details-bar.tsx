"use client"

import * as React from "react"
import { AlertTriangle, Pencil } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { cn } from "@/shared/lib/utils"
import type { Offer } from "@/domains/raw-materials/api/price-brackets"

// ============================================================================
// Helpers
// ============================================================================

function isWithin30Days(dateStr: string | null | undefined): boolean {
  if (!dateStr) return false
  const d = new Date(dateStr)
  const now = new Date()
  const diffMs = d.getTime() - now.getTime()
  const diffDays = diffMs / (1000 * 60 * 60 * 24)
  return diffDays >= 0 && diffDays <= 30
}

function formatDate(dateStr: string | null | undefined): string {
  if (!dateStr) return "—"
  try {
    return new Date(dateStr).toLocaleDateString("en-GB", {
      day: "2-digit",
      month: "short",
      year: "numeric",
    })
  } catch {
    return "—"
  }
}

// ============================================================================
// Component
// ============================================================================

interface OfferDetailsBarProps {
  offer: Offer
  onEditClick: () => void
}

export function OfferDetailsBar({ offer, onEditClick }: OfferDetailsBarProps) {
  const validToWarning = isWithin30Days(offer.validTo)

  return (
    <div className="flex flex-wrap items-center gap-x-4 gap-y-1 rounded-md border border-slate-200 bg-slate-50 px-3 py-2 text-sm">
      <span className="font-medium text-slate-700">
        {offer.currencyCode}
        {offer.priceUnitCode ? ` / ${offer.priceUnitCode}` : ""}
      </span>

      <span className="text-slate-500">
        <span className="text-slate-400">Lead time:</span>{" "}
        {/* `!= null` on purpose: 0 is a legitimate same-day lead time, so a truthiness
            check would hide it. Unset renders an em-dash, like the dates alongside. */}
        {offer.leadTimeDays != null ? `${offer.leadTimeDays} days` : "—"}
      </span>

      {offer.validFrom && (
        <span className="text-slate-500">
          <span className="text-slate-400">From:</span> {formatDate(offer.validFrom)}
        </span>
      )}

      <span
        className={cn(
          "flex items-center gap-1",
          validToWarning ? "font-semibold text-amber-600" : "text-slate-500"
        )}
      >
        <span className={validToWarning ? "text-amber-500" : "text-slate-400"}>To:</span>
        {formatDate(offer.validTo)}
        {validToWarning && <AlertTriangle className="h-3.5 w-3.5" />}
      </span>

      <Button
        variant="ghost"
        size="sm"
        className="ml-auto h-7 gap-1 text-xs text-slate-600"
        onClick={onEditClick}
      >
        <Pencil className="h-3 w-3" />
        Edit offer
      </Button>
    </div>
  )
}
