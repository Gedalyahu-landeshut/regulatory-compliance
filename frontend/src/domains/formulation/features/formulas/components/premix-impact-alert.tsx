// src/domains/formulation/features/formulas/components/premix-impact-alert.tsx
"use client"

import { AlertTriangle } from "lucide-react"
import type { Variant } from "@/domains/formulation/features/variants/types"
import { cn } from "@/shared/lib/utils"
import { FormulaStatusBadge } from "./formula-status-badge"
import { FORMULA_STATUS_CODES } from "../types"
import type { Formula, FormulaStatusRef, SelectedFormula } from "../types"

interface PremixImpactAlertProps {
  /** Formulas that use this formula as a pre-mix ingredient. */
  daughters: readonly Formula[]
  variantsById: Map<string, Variant>
  /** The loaded status reference rows — supply each daughter pill's label and colour. */
  statuses: readonly FormulaStatusRef[]
  /**
   * A daughter's code opens that formula in the read-only side panel beside the
   * grid (MP-691 AC14).
   *
   * OPTIONAL, so no caller is forced to change: without it each code renders
   * exactly the plain `<span>` it always did, and this alert keeps working
   * anywhere it is dropped. The daughter rows are whole `Formula`s, so this is
   * the ONE trigger that can hand up all five fields of the identity and give
   * the panel a complete header before it has read anything.
   */
  onOpenFormula?: (formula: SelectedFormula) => void
  className?: string
}

/**
 * The §4.5 pre-mix impact alert. Informational and NON-BLOCKING by design: it
 * warns, lists the affected daughter formulas, and offers no action — the user
 * may always proceed. Renders nothing when there are no daughters.
 *
 * §4.5's heightened-urgency case (at least one daughter in active production) is
 * derived from `daughters` here rather than passed in, so every call site states
 * the rule the same way.
 */
export function PremixImpactAlert({
  daughters, variantsById, statuses, onOpenFormula, className,
}: PremixImpactAlertProps) {
  const heightened = daughters.some(
    (d) => d.status === FORMULA_STATUS_CODES.VALIDATED_ACTIVE,
  )

  if (daughters.length === 0) return null

  return (
    <div
      className={cn(
        "rounded-md border px-3.5 py-3",
        heightened ? "border-red-300 bg-red-50" : "border-amber-300 bg-amber-50",
        className,
      )}
    >
      <div className="flex items-start gap-2">
        <AlertTriangle
          className={cn("mt-0.5 h-4 w-4 shrink-0", heightened ? "text-red-600" : "text-amber-600")}
          aria-hidden
        />
        <div className="min-w-0 flex-1">
          <p className={cn("text-[13px] font-semibold", heightened ? "text-red-900" : "text-amber-900")}>
            This formula is used as a pre-mix in {daughters.length} daughter formula
            {daughters.length === 1 ? "" : "s"}. Modifying its composition will affect their INCI
            listing, regulatory analysis and estimated cost.
          </p>
          {heightened ? (
            <p className="mt-1 text-[12.5px] font-semibold text-red-800">
              One or more daughter formulas using this pre-mix are currently in active production.
              Proceed with extreme caution.
            </p>
          ) : null}

          <ul className="mt-2 space-y-1">
            {daughters.map((d) => {
              const variant = variantsById.get(d.variantId)
              return (
                <li key={d.id} className="flex items-center gap-2 text-[12px]">
                  {/* THE CODE IS A TRIGGER ONLY WHEN THE CALLER ASKED FOR ONE
                      (MP-691 AC14): a daughter code opens that formula in the
                      read-only panel beside the grid, so "which formulas does
                      this change affect?" can be answered without leaving the
                      page. Without the prop this is the plain `<span>` it has
                      always been — the alert is also rendered inside a modal,
                      and a caller with no panel to open must not grow a dead
                      button.

                      A bare `<button>`, not the shared `Button`: this is a line
                      of text in a list, and `Button`'s height, padding, radius
                      and type scale would all have to be overridden away. */}
                  {onOpenFormula ? (
                    <button
                      type="button"
                      title={`Open ${d.code} (read-only)`}
                      onClick={() =>
                        onOpenFormula({
                          id: d.id,
                          name: d.name,
                          code: d.code,
                          status: d.status,
                          industrialSiteName: d.industrialSiteName,
                        })
                      }
                      className="rounded font-mono font-semibold text-slate-800 underline decoration-slate-400 underline-offset-2 hover:text-blue-700 hover:decoration-blue-400"
                    >
                      {d.code}
                    </button>
                  ) : (
                    <span className="font-mono font-semibold text-slate-800">{d.code}</span>
                  )}
                  {variant ? <span className="text-slate-500">· {variant.name}</span> : null}
                  <FormulaStatusBadge
                    status={d.status}
                    statuses={statuses}
                    className="ml-auto text-[10.5px]"
                  />
                </li>
              )
            })}
          </ul>
        </div>
      </div>
    </div>
  )
}
