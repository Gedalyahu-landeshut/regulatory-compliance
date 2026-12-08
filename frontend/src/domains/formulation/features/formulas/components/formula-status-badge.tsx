"use client"

import { cn } from "@/shared/lib/utils"
import { formulaStatusMeta } from "../lib/formula-status"
import type { FormulaStatus, FormulaStatusRef } from "../types"

interface FormulaStatusBadgeProps {
  status: FormulaStatus
  /** The loaded status reference rows — supply label and admin-set colour. */
  statuses: readonly FormulaStatusRef[]
  className?: string
}

/**
 * Status pill (§4.1). The background is the admin-settable hex the backend
 * serves, applied as an inline style rather than a Tailwind class: the colour is
 * runtime data, so no static class could cover a status an admin adds later.
 * The foreground is computed for contrast against that background.
 */
export function FormulaStatusBadge({ status, statuses, className }: FormulaStatusBadgeProps) {
  const meta = formulaStatusMeta(status, statuses)
  return (
    <span
      className={cn(
        "inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-semibold whitespace-nowrap",
        className,
      )}
      style={{ backgroundColor: meta.color, color: meta.textColor }}
    >
      {meta.label}
    </span>
  )
}
