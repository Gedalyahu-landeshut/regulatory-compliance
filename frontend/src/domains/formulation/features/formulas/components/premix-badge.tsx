// src/domains/formulation/features/formulas/components/premix-badge.tsx

import { cn } from "@/shared/lib/utils"

interface PremixBadgeProps {
  className?: string
}

/**
 * The "Pre-mix" chip — the marker that a formula is reusable as an ingredient
 * (§5).
 *
 * EXTRACTED from the inline span that lived inside `lib/formulas-columns.tsx`,
 * which now renders this. MP-691 puts the same marker in two more places — the
 * composition grid's ingredient suggestions (AC1) and a pre-mix row's Raw
 * material cell — and three copies of one chip is how three chips drift apart.
 *
 * It takes no `isPremix` prop: a caller renders it or does not. The formulas
 * list's `—` fallback for a non-pre-mix stays at the call site, because that
 * column's empty state is a table convention and not part of the badge.
 */
export function PremixBadge({ className }: PremixBadgeProps) {
  return (
    <span
      className={cn(
        "inline-flex rounded-full bg-indigo-100 px-2 py-0.5 text-[11px] font-semibold text-indigo-800",
        className,
      )}
    >
      Pre-mix
    </span>
  )
}
