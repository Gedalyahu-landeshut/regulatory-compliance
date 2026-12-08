"use client"

import * as React from "react"
import { formatDistanceToNow } from "date-fns"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { ProjectStatusBadge } from "../../../../components/project-status-badge"
import { projectStatusMeta } from "../../../../lib/project-status"
import type { ProjectStatus, StatusHistoryEntry } from "../../../../types"

interface StatusHistoryCardProps {
  history: StatusHistoryEntry[]
  statuses: ProjectStatus[]
}

export function StatusHistoryCard({ history, statuses }: StatusHistoryCardProps) {
  const sorted = React.useMemo(
    () => [...history].sort((a, b) => b.changedAt.localeCompare(a.changedAt)),
    [history],
  )

  return (
    <Card className="border-slate-200 bg-white shadow-sm">
      <CardHeader>
        <CardTitle className="text-base">Status history</CardTitle>
      </CardHeader>
      <CardContent>
        {sorted.length === 0 ? (
          <p className="text-sm text-slate-400">No status changes yet.</p>
        ) : (
          <ul className="space-y-3">
            {sorted.map((entry) => {
              const when = formatDistanceToNow(new Date(entry.changedAt), { addSuffix: true })
              return (
                <li key={entry.id} className="flex items-start gap-3 border-b border-slate-100 pb-3 last:border-0 last:pb-0">
                  <div className="mt-0.5 flex items-center gap-1.5 text-xs text-slate-500">
                    {entry.fromStatusName ? (
                      <>
                        <ProjectStatusBadge statusName={entry.fromStatusName} statuses={statuses} className="text-[10.5px]" />
                        <span aria-hidden>→</span>
                      </>
                    ) : (
                      <span className="text-[10.5px] uppercase tracking-wide text-slate-400">Created</span>
                    )}
                    <ProjectStatusBadge statusName={entry.toStatusName} statuses={statuses} className="text-[10.5px]" />
                  </div>
                  <div className="min-w-0 flex-1 text-xs text-slate-600">
                    <div className="font-medium text-slate-700">
                      {projectStatusMeta(entry.toStatusName, statuses).label}{" "}
                      <span className="font-normal text-slate-500">
                        by {entry.changedBy} · {when}
                      </span>
                    </div>
                    {entry.reason && entry.reason.trim().length > 0 ? (
                      <div className="mt-1 italic text-slate-500">&ldquo;{entry.reason.trim()}&rdquo;</div>
                    ) : null}
                  </div>
                </li>
              )
            })}
          </ul>
        )}
      </CardContent>
    </Card>
  )
}
