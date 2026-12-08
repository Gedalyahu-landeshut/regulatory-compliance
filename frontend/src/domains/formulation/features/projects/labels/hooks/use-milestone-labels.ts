// src/domains/formulation/features/projects/labels/hooks/use-milestone-labels.ts
"use client"

import * as React from "react"
import { toast } from "sonner"
import {
  createMilestoneLabel,
  deleteMilestoneLabel,
  getMilestoneLabelUsage,
  listMilestoneLabels,
  renameMilestoneLabel,
} from "../../api/projects"
import type { MilestoneLabel } from "../../types"

interface UseMilestoneLabelsReturn {
  labels: MilestoneLabel[]
  /** Map of labelId → number of active templates referencing it. New labels get 0. */
  usageById: Record<string, number>
  loading: boolean
  error: Error | null
  create: (name: string, active: boolean) => Promise<MilestoneLabel>
  update: (id: string, name: string, active: boolean) => Promise<MilestoneLabel>
  remove: (id: string) => Promise<void>
}

/**
 * Admin hook for the /admin/milestone-labels page: full library CRUD plus
 * active-template usage (drives the "used in N active template(s)" subline and
 * the guarded delete). Mirrors `useMilestoneTemplates`.
 */
export function useMilestoneLabels(): UseMilestoneLabelsReturn {
  const [labels, setLabels] = React.useState<MilestoneLabel[]>([])
  const [usageById, setUsageById] = React.useState<Record<string, number>>({})
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)

  React.useEffect(() => {
    let cancelled = false
    Promise.all([listMilestoneLabels(), getMilestoneLabelUsage()])
      .then(([l, usage]) => {
        if (cancelled) return
        setLabels(l)
        setUsageById(usage)
      })
      .catch((e: unknown) => {
        if (cancelled) return
        setError(e instanceof Error ? e : new Error(String(e)))
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [])

  const create = React.useCallback(async (name: string, active: boolean) => {
    try {
      // POST is find-or-create by name only and always yields active=true;
      // a follow-up PATCH is needed when the form's Active checkbox was unchecked.
      let created = await createMilestoneLabel({ name })
      if (!active && created.active) {
        created = await renameMilestoneLabel(created.id, { name: created.name, active: false })
      }
      // create-if-absent: only add when it's genuinely new to the local list.
      setLabels((prev) => (prev.some((l) => l.id === created.id) ? prev : [created, ...prev]))
      setUsageById((prev) => (created.id in prev ? prev : { ...prev, [created.id]: 0 }))
      toast.success("Label created")
      return created
    } catch (e: unknown) {
      toast.error(e instanceof Error ? e.message : "Could not create label")
      throw e
    }
  }, [])

  const update = React.useCallback(async (id: string, name: string, active: boolean) => {
    try {
      const updated = await renameMilestoneLabel(id, { name, active })
      setLabels((prev) => prev.map((l) => (l.id === id ? updated : l)))
      toast.success("Label updated")
      return updated
    } catch (e: unknown) {
      toast.error(e instanceof Error ? e.message : "Could not update label")
      throw e
    }
  }, [])

  const remove = React.useCallback(async (id: string) => {
    try {
      await deleteMilestoneLabel(id)
      setLabels((prev) => prev.filter((l) => l.id !== id))
      setUsageById((prev) => {
        const next = { ...prev }
        delete next[id]
        return next
      })
      toast.success("Label deleted")
    } catch (e: unknown) {
      toast.error(e instanceof Error ? e.message : "Could not delete label")
      throw e
    }
  }, [])

  return { labels, usageById, loading, error, create, update, remove }
}

interface UseMilestoneLabelPickerReturn {
  labels: MilestoneLabel[]
  loading: boolean
  /** Creates the label if absent and returns its name (for the combobox). */
  createLabel: (name: string) => Promise<string>
}

/**
 * Lightweight read+create hook for the two autocomplete surfaces (the milestone
 * template editor and the project milestone table). Never exposes rename/delete —
 * those live only on the admin page.
 */
export function useMilestoneLabelPicker(): UseMilestoneLabelPickerReturn {
  const [labels, setLabels] = React.useState<MilestoneLabel[]>([])
  const [loading, setLoading] = React.useState(true)
  // Mirror of `labels` for synchronous new-vs-existing checks in createLabel
  // (avoids reading state inside a setState updater for side effects).
  const labelsRef = React.useRef<MilestoneLabel[]>([])

  React.useEffect(() => {
    let cancelled = false
    listMilestoneLabels({ activeOnly: true })
      .then((l) => {
        if (cancelled) return
        labelsRef.current = l
        setLabels(l)
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [])

  const createLabel = React.useCallback(async (name: string): Promise<string> => {
    const created = await createMilestoneLabel({ name })
    // create-if-absent: a case-insensitive hit on an existing label just selects
    // it silently; only a genuinely new label is added and announced.
    const wasNew = !labelsRef.current.some((l) => l.id === created.id)
    if (wasNew) {
      labelsRef.current = [created, ...labelsRef.current]
      setLabels(labelsRef.current)
      toast.success("New label added to the library.")
    }
    return created.name
  }, [])

  return { labels, loading, createLabel }
}
