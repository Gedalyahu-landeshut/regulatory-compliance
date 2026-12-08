// src/domains/formulation/features/formulas/description/components/composition/formula-panel-composition.tsx
"use client"

import { ErrorState } from "@/shared/components/states"
import { Skeleton } from "@/shared/ui/skeleton"
import { useFormulaPanelComposition } from "../../hooks/use-formula-panel"
import {
  effectivePercent,
  groupByPhase,
  isPremixLine,
  summariseComposition,
} from "../../../lib/composition-math"

interface FormulaPanelCompositionProps {
  formulaId: string
  /**
   * Whether the formula being shown is itself a pre-mix — the ONE thing that
   * decides whether the "proportions are used as entered" sentence below is true
   * of it.
   */
  isPremix: boolean
  /**
   * The grid's pre-mix tree invalidation counter, handed down by the panel. Each
   * bump re-reads this composition, so the panel and the grid cannot show the
   * same pre-mix with different figures — see `use-formula-panel.ts`.
   */
  refreshes: number
}

/**
 * The formula's own composition, as the read-only side panel shows it (MP-691
 * AC14): its total, then phase by phase each line's ingredient and percentage.
 * Nothing else.
 *
 * READ-ONLY WITH NO EXCEPTIONS — no input, no checkbox, no row action, not even a
 * sort or a reorder. The panel answers "what is this formula?"; changing it means
 * opening its own page, which the panel header's "Open full page" link offers in
 * a new tab so the formula being worked on is never lost.
 *
 * A NESTED PRE-MIX IS TEXT, NOT A SECOND TRIGGER. The panel is not a second
 * grid: it states the pre-mix's code and name where the ingredient is and stops
 * there, so a reader cannot walk an unbounded chain of panels out of one line.
 * The (+) detail on the grid itself is where nesting is explored.
 *
 * IT DERIVES THROUGH THE GRID'S OWN PURE FUNCTIONS — `summariseComposition` for
 * the QSP remainder and the total, `groupByPhase` for the phases and their
 * subtotals, `effectivePercent` per line — so a figure read here and the same
 * figure read on that formula's own page cannot disagree. None of them is
 * modified by MP-691's panel; they are read as they stand.
 */
export function FormulaPanelComposition({
  formulaId, isPremix, refreshes,
}: FormulaPanelCompositionProps) {
  const { composition, loading, error, refetch } = useFormulaPanelComposition(formulaId, refreshes)

  // The error tier first, then the loading tier, then the data — the three tiers
  // `frontend/CLAUDE.md` documents, and the same order `CompositionTab` renders
  // them in for the grid.
  if (error !== null) {
    return (
      <ErrorState
        error={error}
        title="Couldn't load this composition"
        onRetry={() => void refetch()}
        isRetrying={loading}
      />
    )
  }
  if (loading || composition === null) {
    return (
      <div className="space-y-2" aria-busy="true" aria-label="Loading composition">
        <Skeleton className="h-4 w-24" />
        <Skeleton className="h-7 w-full" />
        <Skeleton className="h-7 w-full" />
        <Skeleton className="h-7 w-full" />
      </div>
    )
  }

  const summary = summariseComposition(composition.lines)
  const groups = groupByPhase(composition.lines, summary.qspPercent)

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-baseline gap-x-2 gap-y-0.5">
        <span className="text-[12px] text-slate-600">Total</span>
        <span className="text-[12.5px] font-semibold tabular-nums text-slate-900">
          {summary.total.toFixed(2)} %
        </span>
        {/* THE GRID'S OWN SENTENCE, for the same fact and in the same amber
            register — and ONLY for a pre-mix, which is the formula whose
            proportions another formula uses as entered. Said about an ordinary
            formula it would state something that is simply not true of it. */}
        {isPremix && Math.abs(summary.total - 100) > 0.005 ? (
          <span className="text-[11px] font-medium leading-tight text-amber-700">
            Pre-mix total is {summary.total.toFixed(2)} % — its proportions are used as entered
          </span>
        ) : null}
      </div>

      {groups.length === 0 ? (
        <p className="text-[12.5px] text-slate-600">This formula has no ingredient yet.</p>
      ) : (
        groups.map((group) => (
          <div key={group.phase} className="space-y-1">
            <div className="flex items-center gap-2.5">
              <span className="text-[11px] font-semibold uppercase tracking-[0.1em] text-slate-900">
                {group.phase.length > 0 ? `Phase ${group.phase}` : "No phase"}
              </span>
              <span className="text-[11px] font-medium tabular-nums text-slate-600">
                {group.subtotal.toFixed(2)} %
              </span>
            </div>
            <ul className="divide-y divide-slate-200 border-t border-slate-200">
              {group.rows.map((line) => {
                const percent = effectivePercent(line, summary.qspPercent)
                return (
                  <li key={line.id} className="flex items-baseline gap-2 py-1.5">
                    {isPremixLine(line) ? (
                      <span className="flex min-w-0 flex-1 items-center gap-1.5">
                        <span className="rounded-md bg-slate-100 px-1.5 py-0.5 font-mono text-[10.5px] font-semibold text-slate-600">
                          {line.premixCode || "—"}
                        </span>
                        <span className="truncate text-[12px] text-slate-900">
                          {line.premixName || "—"}
                        </span>
                      </span>
                    ) : (
                      <span className="min-w-0 flex-1 truncate text-[12px] text-slate-900">
                        {line.commercialName || "—"}
                      </span>
                    )}
                    {/* The QSP row shows the token and not its derived
                        remainder, exactly as the read-mode grid cell does. */}
                    <span className="shrink-0 text-[12px] font-semibold tabular-nums text-slate-900">
                      {line.isQsp ? "QSP" : percent === null ? "—" : `${percent.toFixed(2)} %`}
                    </span>
                  </li>
                )
              })}
            </ul>
          </div>
        ))
      )}
    </div>
  )
}
