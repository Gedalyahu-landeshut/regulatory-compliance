"use client"

import { Pencil } from "lucide-react"

import type { UseNotesEditResult } from "@/domains/raw-materials/hooks/batches-stock/use-notes-edit"
import { Button } from "@/shared/ui/button"
import { Textarea } from "@/shared/ui/textarea"

interface NotesFormProps extends UseNotesEditResult {
  /** The saved notes value, shown in read mode. */
  notes: string
}

/**
 * Notes section body (§6.4) — dumb component. Renders the read text and the inline edit textarea
 * purely from props; all state lives in `useNotesEdit` in the smart wrapper.
 */
export function NotesForm({
  notes,
  isEditing,
  draft,
  setDraft,
  saving,
  start,
  cancel,
  save,
  maxLength,
}: NotesFormProps) {
  return (
    <section className="space-y-3">
      <div className="flex items-center justify-between">
        <h3 className="text-sm font-semibold text-slate-700">Notes</h3>
        {!isEditing && (
          <Button variant="outline" size="sm" className="h-7 gap-1" onClick={start}>
            <Pencil className="h-3.5 w-3.5" />
            Edit
          </Button>
        )}
      </div>

      {!isEditing ? (
        <p className="whitespace-pre-wrap text-sm text-slate-600">
          {notes || "No notes recorded."}
        </p>
      ) : (
        <div className="space-y-2">
          <Textarea
            rows={4}
            maxLength={maxLength}
            value={draft}
            onChange={(e) => setDraft(e.target.value)}
          />
          <div className="flex items-center justify-between">
            <span className="text-xs text-slate-400">
              {draft.length}/{maxLength}
            </span>
            <div className="flex gap-2">
              <Button variant="outline" size="sm" onClick={cancel} disabled={saving}>
                Cancel
              </Button>
              <Button size="sm" onClick={save} disabled={saving}>
                {saving ? "Saving…" : "Save"}
              </Button>
            </div>
          </div>
        </div>
      )}
    </section>
  )
}
