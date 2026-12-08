// src/domains/formulation/features/formulas/description/components/notes/formula-notes-form.tsx
"use client"

import type { ChangeEvent } from "react"
import { Button } from "@/shared/ui/button"
import { Textarea } from "@/shared/ui/textarea"
import type { UseFormulaNotesEditResult } from "../../hooks/use-formula-notes-edit"

interface FormulaNotesFormProps extends UseFormulaNotesEditResult {
  /** The saved notes value, shown in read mode. */
  notes: string
  /**
   * THREE OPTIONAL PROPS, so ONE dumb editor body serves the Lab notes card and
   * all three of MP-723's operating-procedure editors instead of being copied
   * four times over.
   *
   * Every default below is the Notes card's own existing text, so that card
   * behaves exactly as it did when they are omitted.
   */
  placeholder?: string
  saveLabel?: string
  emptyText?: string
}

/**
 * Notes card body — dumb component. Renders the saved notebook text or the
 * inline editor purely from props; every piece of state lives in
 * `useFormulaNotesEdit` in the smart wrapper.
 *
 * The counter shows a plain character count with no maximum: `notes` is
 * unbounded server-side, unlike the 255-char "Reason for this version".
 */
export function FormulaNotesForm({
  notes,
  isEditing,
  draft,
  setDraft,
  saving,
  cancel,
  save,
  placeholder = "Observations, trials, deviations… anything worth recording as this formula evolves.",
  saveLabel = "Save notes",
  emptyText = "No notes yet. Use Edit to start this formula's lab notebook.",
}: FormulaNotesFormProps) {
  if (!isEditing) {
    return (
      <p className="whitespace-pre-wrap text-[13px] leading-relaxed text-slate-900">
        {notes || emptyText}
      </p>
    )
  }

  return (
    <div className="space-y-2">
      <Textarea
        rows={8}
        value={draft}
        onChange={(e: ChangeEvent<HTMLTextAreaElement>) => setDraft(e.target.value)}
        placeholder={placeholder}
        className="text-[13px]"
      />
      <div className="flex items-center justify-between">
        <span className="text-xs text-slate-600">{draft.length} characters</span>
        <div className="flex gap-2">
          <Button variant="outline" size="sm" onClick={cancel} disabled={saving}>
            Cancel
          </Button>
          <Button size="sm" onClick={save} disabled={saving}>
            {saving ? "Saving…" : saveLabel}
          </Button>
        </div>
      </div>
    </div>
  )
}
