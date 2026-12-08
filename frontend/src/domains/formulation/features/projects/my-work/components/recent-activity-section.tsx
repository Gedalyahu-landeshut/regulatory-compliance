// src/domains/formulation/features/projects/my-work/components/recent-activity-section.tsx
"use client"

import * as React from "react"
import { ActivityItem } from "./activity-item"
import type { ActivityItem as ActivityItemType } from "../lib/types"

interface RecentActivitySectionProps {
  activity: ActivityItemType[]
}

export function RecentActivitySection({ activity }: RecentActivitySectionProps) {
  return (
    <section className="space-y-2">
      <h2 className="flex items-center gap-3 text-[11px] font-bold uppercase tracking-[0.6px] text-slate-400">
        <span>Recent activity</span>
        <span className="h-px flex-1 bg-slate-200" aria-hidden />
      </h2>

      {activity.length === 0 ? (
        <div className="text-sm text-slate-500">No recent activity.</div>
      ) : (
        <div className="flex flex-col gap-1.5">
          {activity.map((a) => (
            <ActivityItem key={a.id} activity={a} />
          ))}
        </div>
      )}
    </section>
  )
}
