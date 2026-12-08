// src/domains/formulation/features/projects/my-work/components/pending-actions-section.tsx
"use client"

import * as React from "react"
import { ActionItem } from "./action-item"
import type { ActionItem as ActionItemType } from "../lib/types"

interface PendingActionsSectionProps {
  actions: ActionItemType[]
}

export function PendingActionsSection({ actions }: PendingActionsSectionProps) {
  return (
    <section className="space-y-2">
      <h2 className="flex items-center gap-3 text-[11px] font-bold uppercase tracking-[0.6px] text-slate-400">
        <span>Pending actions</span>
        <span className="h-px flex-1 bg-slate-200" aria-hidden />
      </h2>

      {actions.length === 0 ? (
        <div className="text-sm text-slate-500">You&apos;re all caught up. ✓</div>
      ) : (
        <div className="flex flex-col gap-1.5">
          {actions.map((a) => (
            <ActionItem key={a.id} action={a} />
          ))}
        </div>
      )}
    </section>
  )
}
