// src/domains/formulation/features/projects/components/project-status-editor.tsx
"use client"

import * as React from "react"
import { Check, ChevronDown } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Popover, PopoverContent, PopoverTrigger } from "@/shared/ui/popover"
import { Textarea } from "@/shared/ui/textarea"
import { cn } from "@/shared/lib/utils"
import { projectStatusMeta, statusRequiresReason } from "../lib/project-status"
import type { Project, ProjectStatus } from "../types"

interface ProjectStatusEditorProps {
  project: Project
  statuses: ProjectStatus[]
  onChange: (next: ProjectStatus, reason: string | null) => Promise<void>
}

/**
 * Header-only clickable status badge. Opens a popover with the loaded statuses.
 * For statuses that require a reason (On Hold / Cancelled), exposes an optional
 * reason textarea before saving.
 */
export function ProjectStatusEditor({ project, statuses, onChange }: ProjectStatusEditorProps) {
  const [open, setOpen] = React.useState(false)
  const [pending, setPending] = React.useState<ProjectStatus | null>(null)
  const [reason, setReason] = React.useState("")
  const [saving, setSaving] = React.useState(false)

  React.useEffect(() => {
    if (!open) {
      setPending(null)
      setReason("")
      setSaving(false)
    }
  }, [open])

  const meta = projectStatusMeta(project.projectStatusName, statuses)

  // The upstream changeStatus hook already toasts on failure and rethrows.
  // We catch here so the rejection doesn't escape unhandled — and leave the
  // popover open so the user can retry.
  const handlePick = async (next: ProjectStatus) => {
    if (statusRequiresReason(next.name)) {
      setPending(next)
      setReason("")
      return
    }
    setSaving(true)
    try {
      await onChange(next, null)
      setOpen(false)
    } catch {
      // swallow — toast already shown upstream
    } finally {
      setSaving(false)
    }
  }

  const handleConfirm = async () => {
    if (!pending) return
    setSaving(true)
    try {
      await onChange(pending, reason.trim().length > 0 ? reason.trim() : null)
      setOpen(false)
    } catch {
      // swallow — toast already shown upstream
    } finally {
      setSaving(false)
    }
  }

  return (
    <Popover open={open} onOpenChange={setOpen}>
      <PopoverTrigger asChild>
        <button
          type="button"
          className="inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-xs font-semibold whitespace-nowrap transition-opacity hover:opacity-90"
          style={{ backgroundColor: meta.color, color: meta.textColor }}
          aria-label={`Change status (current: ${meta.label})`}
        >
          {meta.label}
          <ChevronDown className="h-3 w-3" aria-hidden />
        </button>
      </PopoverTrigger>
      <PopoverContent align="start" className="w-64 p-2">
        {pending ? (
          <div className="space-y-2">
            <div className="text-xs font-semibold text-slate-700">
              Change to <span className="text-slate-900">{projectStatusMeta(pending.name, statuses).label}</span>
            </div>
            <div className="space-y-1">
              <label htmlFor="status-reason" className="text-[11px] font-medium uppercase tracking-wide text-slate-500">
                Reason (optional)
              </label>
              <Textarea
                id="status-reason"
                value={reason}
                onChange={(e) => setReason(e.target.value)}
                placeholder="Why is this happening?"
                rows={3}
                disabled={saving}
              />
            </div>
            <div className="flex justify-end gap-2 pt-1">
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={() => setPending(null)}
                disabled={saving}
              >
                Back
              </Button>
              <Button type="button" size="sm" onClick={handleConfirm} disabled={saving}>
                {saving ? "Saving…" : "Save"}
              </Button>
            </div>
          </div>
        ) : (
          <ul className="flex flex-col">
            {statuses.map((opt) => {
              const optMeta = projectStatusMeta(opt.name, statuses)
              const isCurrent = opt.id === project.projectStatusId
              const requiresReason = statusRequiresReason(opt.name)
              return (
                <li key={opt.id}>
                  <button
                    type="button"
                    onClick={() => handlePick(opt)}
                    disabled={saving || isCurrent}
                    className={cn(
                      "flex w-full items-center justify-between gap-2 rounded px-2 py-1.5 text-left text-xs transition-colors",
                      isCurrent ? "cursor-default opacity-60" : "hover:bg-slate-100",
                    )}
                  >
                    <span className="flex items-center gap-2">
                      <span
                        className="inline-block h-2 w-2 rounded-full"
                        style={{ backgroundColor: optMeta.color }}
                        aria-hidden
                      />
                      <span>{optMeta.label}</span>
                      {requiresReason ? (
                        <span className="text-[10px] font-normal text-slate-400">· reason optional</span>
                      ) : null}
                    </span>
                    {isCurrent ? <Check className="h-3.5 w-3.5 text-slate-500" aria-hidden /> : null}
                  </button>
                </li>
              )
            })}
          </ul>
        )}
      </PopoverContent>
    </Popover>
  )
}
