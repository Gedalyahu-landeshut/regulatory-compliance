// src/domains/formulation/features/projects/labels/pages/milestone-labels-admin-page.tsx
"use client"

import * as React from "react"
import { Plus } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { SearchInput } from "@/shared/components/search-input"
import { useMilestoneLabels } from "../hooks/use-milestone-labels"
import { MilestoneLabelsTable } from "../components/milestone-labels-table"
import { MilestoneLabelDialog } from "../components/milestone-label-dialog"
import type { MilestoneLabel } from "../../types"

export function MilestoneLabelsAdminPage() {
  const { labels, usageById, loading, error, create, update, remove } = useMilestoneLabels()
  const [search, setSearch] = React.useState("")
  const [dialogOpen, setDialogOpen] = React.useState(false)
  const [editingLabel, setEditingLabel] = React.useState<MilestoneLabel | null>(null)
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  const filtered = React.useMemo(() => {
    const q = search.trim().toLowerCase()
    if (!q) return labels
    return labels.filter((l) => l.name.toLowerCase().includes(q))
  }, [labels, search])

  const openCreate = () => {
    setEditingLabel(null)
    setDialogOpen(true)
  }

  const openEdit = (label: MilestoneLabel) => {
    setEditingLabel(label)
    setDialogOpen(true)
  }

  const handleSubmit = async (data: { name: string; active: boolean }) => {
    setIsSubmitting(true)
    try {
      if (editingLabel) {
        await update(editingLabel.id, data.name, data.active)
      } else {
        await create(data.name, data.active)
      }
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex items-start justify-between gap-4">
        <div className="space-y-1">
          <h1 className="text-xl font-bold tracking-tight text-slate-900">Milestone labels</h1>
          <p className="text-sm text-slate-500">
            Shared library of milestone step names. Renaming a label updates it across templates;
            project milestones keep the text they were created with.
          </p>
        </div>
        <Button onClick={openCreate}>
          <Plus className="mr-1.5 h-4 w-4" /> New label
        </Button>
      </div>

      {error ? (
        <div className="rounded border border-red-200 bg-red-50 p-3 text-sm text-red-700">
          Failed to load labels: {error.message}
        </div>
      ) : null}

      {loading ? (
        <div className="rounded-lg border border-slate-200 bg-white p-10 text-center text-sm text-slate-400">
          Loading…
        </div>
      ) : (
        <div className="space-y-3">
          <SearchInput
            value={search}
            onChange={setSearch}
            placeholder="Search labels…"
            ariaLabel="Search milestone labels"
            className="max-w-sm"
          />
          <MilestoneLabelsTable labels={filtered} usageById={usageById} onEdit={openEdit} onDelete={remove} />
        </div>
      )}

      <MilestoneLabelDialog
        open={dialogOpen}
        onOpenChange={setDialogOpen}
        editingLabel={editingLabel}
        isSubmitting={isSubmitting}
        onSubmit={handleSubmit}
      />
    </div>
  )
}
