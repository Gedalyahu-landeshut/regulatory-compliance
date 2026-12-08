// src/domains/formulation/features/projects/templates/hooks/use-milestone-templates.ts
"use client"

import * as React from "react"
import { toast } from "sonner"
import {
  createMilestoneTemplate,
  deleteMilestoneTemplate,
  getMilestoneTemplateUsage,
  listMilestoneTemplates,
  updateMilestoneTemplate,
} from "../../api/projects"
import type {
  CreateMilestoneTemplateInput,
  MilestoneTemplate,
  UpdateMilestoneTemplateInput,
} from "../../types"

interface UseMilestoneTemplatesReturn {
  templates: MilestoneTemplate[]
  /** Map of templateId → number of projects referencing it. New templates get 0. */
  usageById: Record<string, number>
  loading: boolean
  error: Error | null
  create: (input: CreateMilestoneTemplateInput) => Promise<MilestoneTemplate>
  update: (id: string, input: UpdateMilestoneTemplateInput) => Promise<MilestoneTemplate>
  setActive: (id: string, active: boolean) => Promise<MilestoneTemplate>
  remove: (id: string) => Promise<void>
}

export function useMilestoneTemplates(): UseMilestoneTemplatesReturn {
  const [templates, setTemplates] = React.useState<MilestoneTemplate[]>([])
  const [usageById, setUsageById] = React.useState<Record<string, number>>({})
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)

  React.useEffect(() => {
    let cancelled = false
    Promise.all([listMilestoneTemplates(), getMilestoneTemplateUsage()])
      .then(([t, usage]) => {
        if (cancelled) return
        setTemplates(t)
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

  const create = React.useCallback(
    async (input: CreateMilestoneTemplateInput) => {
      const created = await createMilestoneTemplate(input)
      setTemplates((prev) => [created, ...prev])
      // New templates have zero usage by definition; keep the map dense so consumers don't see `undefined`.
      setUsageById((prev) => ({ ...prev, [created.id]: 0 }))
      toast.success("Template created")
      return created
    },
    [],
  )

  const update = React.useCallback(
    async (id: string, input: UpdateMilestoneTemplateInput) => {
      const updated = await updateMilestoneTemplate(id, input)
      setTemplates((prev) => prev.map((t) => (t.id === id ? updated : t)))
      toast.success("Template updated")
      return updated
    },
    [],
  )

  const setActive = React.useCallback(
    async (id: string, active: boolean) => {
      const current = templates.find((t) => t.id === id)
      if (!current) throw new Error(`Template ${id} not found`)
      const updated = await updateMilestoneTemplate(id, {
        name: current.name,
        milestoneLabels: current.milestoneLabels,
        active,
      })
      setTemplates((prev) => prev.map((t) => (t.id === id ? updated : t)))
      toast.success(active ? "Template activated" : "Template deactivated")
      return updated
    },
    [templates],
  )

  const remove = React.useCallback(async (id: string) => {
    try {
      await deleteMilestoneTemplate(id)
      setTemplates((prev) => prev.filter((t) => t.id !== id))
      setUsageById((prev) => {
        const next = { ...prev }
        delete next[id]
        return next
      })
      toast.success("Template deleted")
    } catch (e: unknown) {
      const msg = e instanceof Error ? e.message : "Could not delete template"
      toast.error(msg)
      throw e
    }
  }, [])

  return { templates, usageById, loading, error, create, update, setActive, remove }
}
