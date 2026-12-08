"use client"

import { cn } from "@/shared/lib/utils"

interface StockBarProps {
  qtyAvailable: number | null
  qtyInitial: number | null
  /** Short display form (e.g. "kg") — read directly from `batch.unitCode`, resolved server-side. */
  unit: string | null
}

/**
 * Stock bar (§6.3): "{available} {unit} remaining" / "Initial: {initial} {unit}", fill
 * proportional to available/initial. Green >50%, orange 20–50%, red <20%.
 */
export function StockBar({ qtyAvailable, qtyInitial, unit }: StockBarProps) {
  const unitLabel = unit ?? ""
  const hasData = qtyAvailable != null && qtyInitial != null && qtyInitial > 0
  const ratio = hasData ? Math.min(1, Math.max(0, qtyAvailable! / qtyInitial!)) : 0
  const pct = Math.round(ratio * 100)

  const fillColor =
    ratio > 0.5 ? "bg-green-500" : ratio >= 0.2 ? "bg-orange-500" : "bg-red-500"

  return (
    <div className="space-y-1">
      <div className="flex items-center justify-between text-xs">
        <span className="font-semibold text-slate-900">
          {qtyAvailable != null ? `${qtyAvailable} ${unitLabel}`.trim() : "—"} remaining
        </span>
        <span className="text-slate-500">
          Initial: {qtyInitial != null ? `${qtyInitial} ${unitLabel}`.trim() : "—"}
        </span>
      </div>
      <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100">
        <div
          className={cn("h-full rounded-full transition-all", fillColor)}
          style={{ width: `${hasData ? pct : 0}%` }}
        />
      </div>
    </div>
  )
}
