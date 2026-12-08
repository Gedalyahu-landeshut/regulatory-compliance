// src/domains/formulation/features/formulas/description/components/notes/formula-notes-card.tsx
"use client"

import * as React from "react"
import { ChevronDown, NotebookPen, Pencil } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Collapsible, CollapsibleContent, CollapsibleTrigger } from "@/shared/ui/collapsible"
import { cn } from "@/shared/lib/utils"
import { useFormulaNotesEdit } from "../../hooks/use-formula-notes-edit"
import { FormulaNotesForm } from "./formula-notes-form"

interface FormulaNotesCardProps {
  /** The saved lab notebook. "" when the formulator has not written anything yet. */
  notes: string
  /**
   * Persists the notebook. Resolves FALSE when the write was refused or the
   * formula vanished, in which case the card keeps the typed draft and stays in
   * edit mode — see `useFormulaNotesEdit`.
   */
  onSave: (notes: string) => Promise<boolean>
}

/**
 * The formula's lab notebook (`Formula.notes`) — a prominent, collapsible,
 * inline-editable card. Smart wrapper: owns the edit state via
 * `useFormulaNotesEdit` and the open/closed state, and renders the body through
 * the dumb `FormulaNotesForm`.
 *
 * This is the ONLY place `notes` is edited. It is deliberately not in the Edit
 * attributes dialog: the notebook is written continuously as the formula
 * evolves, so recording a line must not cost opening a modal and saving every
 * attribute. The dialog's one-line "Reason for this version"
 * (`Formula.versionReason`) is the separate field.
 *
 * Notes stay editable while the composition is locked, and the card takes no
 * `locked` prop by design: §4.4's lock freezes the COMPOSITION, and §2.1 freezes
 * exactly one attribute with it (the Industrial Site, the only field the backend
 * refuses on a locked formula). Lab observations about a validated formula are
 * still worth recording — often more so.
 */
export function FormulaNotesCard({ notes, onSave }: FormulaNotesCardProps) {
  const edit = useFormulaNotesEdit(notes, onSave)
  const [open, setOpen] = React.useState(true)

  const handleEdit = () => {
    // Editing a collapsed card would put the textarea behind the fold.
    setOpen(true)
    edit.start()
  }

  const preview = notes.split("\n")[0]

  return (
    <Collapsible
      open={open}
      // An in-progress edit must not be collapsed out of sight, draft and all.
      onOpenChange={(next) => { if (!edit.isEditing) setOpen(next) }}
      className="rounded-xl border border-slate-200 bg-white shadow-xs"
    >
      <div className="flex items-center gap-2 px-4 py-3">
        <CollapsibleTrigger
          disabled={edit.isEditing}
          className={cn(
            "flex min-w-0 flex-1 items-center gap-2 text-left",
            edit.isEditing ? "cursor-default" : "cursor-pointer",
          )}
        >
          <NotebookPen className="h-4 w-4 shrink-0 text-slate-400" aria-hidden />
          <span className="text-sm font-semibold text-slate-900">Lab notes</span>
          {/* Collapsed, the card still has to say whether there is anything in
              it — otherwise it reads as an empty header. */}
          {!open ? (
            <span className="min-w-0 flex-1 truncate text-[12.5px] text-slate-600">
              {preview || "No notes yet"}
            </span>
          ) : null}
          {!edit.isEditing ? (
            <ChevronDown
              className={cn(
                "ml-auto h-4 w-4 shrink-0 text-slate-400 transition-transform",
                open && "rotate-180",
              )}
              aria-hidden
            />
          ) : null}
        </CollapsibleTrigger>
        {!edit.isEditing ? (
          <Button variant="outline" size="sm" className="h-7 shrink-0 gap-1" onClick={handleEdit}>
            <Pencil className="h-3.5 w-3.5" aria-hidden />
            Edit
          </Button>
        ) : null}
      </div>

      <CollapsibleContent>
        <div className="border-t border-slate-200 px-4 py-3">
          <FormulaNotesForm notes={notes} {...edit} />
        </div>
      </CollapsibleContent>
    </Collapsible>
  )
}
