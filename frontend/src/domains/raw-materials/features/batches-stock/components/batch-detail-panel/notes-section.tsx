"use client"

import { useNotesEdit } from "@/domains/raw-materials/hooks/batches-stock/use-notes-edit"
import { NotesForm } from "./notes-form"

interface NotesSectionProps {
  notes: string
  onSave: (notes: string) => Promise<void>
}

/**
 * Notes section of the detail panel (§6.4) — smart wrapper. Owns the edit state (`useNotesEdit`)
 * and renders the UI via the dumb `NotesForm`. Inline edit, max 2000 chars.
 */
export function NotesSection({ notes, onSave }: NotesSectionProps) {
  const edit = useNotesEdit(notes, onSave)

  return <NotesForm notes={notes} {...edit} />
}
