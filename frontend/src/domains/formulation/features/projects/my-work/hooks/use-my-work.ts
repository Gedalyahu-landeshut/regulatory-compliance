// src/domains/formulation/features/projects/my-work/hooks/use-my-work.ts
"use client"

import * as React from "react"
import { listPendingActions, listRecentActivity } from "../../api/projects"
import type { ActionItem, ActivityItem } from "../lib/types"

interface UseMyWorkReturn {
  actions: ActionItem[]
  activity: ActivityItem[]
  loading: boolean
  error: Error | null
}

/**
 * Pending Actions and Recent Activity are now computed server-side by
 * `MyWorkController` (MP-605) directly from live project state — the
 * client-side provider-registry aggregation this used to do is gone. The
 * projects list itself (the "My projects" section) is a separate,
 * independently paginated/filtered fetch — see `my-work-tab.tsx`.
 */
export function useMyWork(): UseMyWorkReturn {
  const [actions, setActions] = React.useState<ActionItem[]>([])
  const [activity, setActivity] = React.useState<ActivityItem[]>([])
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)

  React.useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError(null)
    Promise.all([listPendingActions(), listRecentActivity()])
      .then(([a, act]) => {
        if (cancelled) return
        setActions(a)
        setActivity(act)
      })
      .catch((err: unknown) => {
        if (cancelled) return
        setError(err instanceof Error ? err : new Error("Failed to load My Work"))
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [])

  return { actions, activity, loading, error }
}
