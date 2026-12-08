// src/domains/formulation/features/formulas/description/hooks/use-formula-notes-edit.ts
"use client"

/**
 * Inline edit state for the Formula's lab-notebook Notes card.
 *
 * Modelled on `raw-materials/hooks/batches-stock/use-notes-edit.ts`, with one
 * deliberate difference: `onSave` here resolves a BOOLEAN rather than void,
 * because the formula update path can be REFUSED server-side (§2.1) and resolve
 * `false` without throwing. On `false` this hook stays in edit mode with the
 * typed draft intact, so a refused write never silently swallows what the
 * formulator wrote.
 *
 * There is no character cap: `notes` is unbounded TEXT server-side by design (it
 * is the notebook). The counter below therefore reports length only.
 */

import * as React from "react"

export function useFormulaNotesEdit(
  current: string,
  onSave: (notes: string) => Promise<boolean>,
) {
  const [isEditing, setIsEditing] = React.useState(false)
  const [draft, setDraft] = React.useState(current)
  const [saving, setSaving] = React.useState(false)

  // Synchronising the draft with a value owned outside this hook (the formula
  // refetched after any mutation) is what an effect is for. Skipped while
  // editing so a concurrent refetch cannot overwrite what is being typed.
  React.useEffect(() => {
    if (!isEditing) setDraft(current)
  }, [current, isEditing])

  const start = React.useCallback(() => {
    setDraft(current)
    setIsEditing(true)
  }, [current])

  const cancel = React.useCallback(() => {
    setDraft(current)
    setIsEditing(false)
  }, [current])

  const save = React.useCallback(async () => {
    setSaving(true)
    try {
      // Only a confirmed write closes the editor. A refusal (false) leaves
      // `isEditing` true and `draft` untouched — the hook shows no success of
      // its own, the caller's toast is the only feedback.
      if (await onSave(draft)) setIsEditing(false)
    } finally {
      setSaving(false)
    }
  }, [draft, onSave])

  return { isEditing, draft, setDraft, saving, start, cancel, save }
}

export type UseFormulaNotesEditResult = ReturnType<typeof useFormulaNotesEdit>
