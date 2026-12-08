"use client"

/**
 * useNotesEdit — inline edit state for the Notes section of the batch detail panel (§6.4).
 */

import { useEffect, useState } from "react"

const MAX_NOTES = 2000

export function useNotesEdit(current: string, onSave: (notes: string) => Promise<void>) {
  const [isEditing, setIsEditing] = useState(false)
  const [draft, setDraft] = useState(current)
  const [saving, setSaving] = useState(false)

  // Keep the draft in sync when the selected batch changes and we are not editing.
  useEffect(() => {
    if (!isEditing) setDraft(current)
  }, [current, isEditing])

  const start = () => {
    setDraft(current)
    setIsEditing(true)
  }
  const cancel = () => {
    setDraft(current)
    setIsEditing(false)
  }
  const save = async () => {
    if (draft.length > MAX_NOTES) return
    setSaving(true)
    try {
      await onSave(draft)
      setIsEditing(false)
    } finally {
      setSaving(false)
    }
  }

  return { isEditing, draft, setDraft, saving, start, cancel, save, maxLength: MAX_NOTES }
}

export type UseNotesEditResult = ReturnType<typeof useNotesEdit>
