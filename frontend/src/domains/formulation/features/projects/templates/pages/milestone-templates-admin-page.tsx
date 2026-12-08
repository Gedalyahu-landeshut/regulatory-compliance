// src/domains/formulation/features/projects/templates/pages/milestone-templates-admin-page.tsx
"use client"

import * as React from "react"
import { Plus } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { useMilestoneTemplates } from "../hooks/use-milestone-templates"
import { useMilestoneLabelPicker } from "../../labels/hooks/use-milestone-labels"
import { TemplateEditorDialog } from "../components/template-editor-dialog"
import { TemplatesTable } from "../components/templates-table"
import type { MilestoneTemplate } from "../../types"

export function MilestoneTemplatesAdminPage() {
  const { templates, usageById, loading, error, create, update, setActive, remove } = useMilestoneTemplates()
  const { labels, createLabel } = useMilestoneLabelPicker()
  const [createOpen, setCreateOpen] = React.useState(false)
  const [editing, setEditing] = React.useState<MilestoneTemplate | null>(null)

  return (
    <div className="space-y-6">
      <div className="flex items-start justify-between gap-4">
        <div className="space-y-1">
          <h1 className="text-xl font-bold tracking-tight text-slate-900">Milestone templates</h1>
          <p className="text-sm text-slate-500">
            Pre-configured sets of milestones that can be applied to a project from its detail page.
          </p>
        </div>
        <Button onClick={() => setCreateOpen(true)}>
          <Plus className="mr-1.5 h-4 w-4" /> New template
        </Button>
      </div>

      {error ? (
        <div className="rounded border border-red-200 bg-red-50 p-3 text-sm text-red-700">
          Failed to load templates: {error.message}
        </div>
      ) : null}

      {loading ? (
        <div className="rounded-lg border border-slate-200 bg-white p-10 text-center text-sm text-slate-400">
          Loading…
        </div>
      ) : (
        <TemplatesTable
          templates={templates}
          usageById={usageById}
          onEdit={(tpl) => setEditing(tpl)}
          onDelete={(tpl) => remove(tpl.id)}
          onToggleActive={(tpl, next) => setActive(tpl.id, next).then(() => undefined)}
        />
      )}

      <TemplateEditorDialog
        open={createOpen}
        onOpenChange={setCreateOpen}
        templates={templates}
        labels={labels}
        onCreateLabel={createLabel}
        onSubmit={async (values) => {
          await create(values)
        }}
      />

      <TemplateEditorDialog
        open={editing !== null}
        onOpenChange={(open) => !open && setEditing(null)}
        templates={templates}
        template={editing ?? undefined}
        labels={labels}
        onCreateLabel={createLabel}
        onSubmit={async (values) => {
          if (!editing) return
          await update(editing.id, values)
        }}
      />
    </div>
  )
}
