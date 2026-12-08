// src/domains/formulation/features/formulas/description/components/procedures/operating-procedure-card.tsx
"use client"

import { ChevronDown, ListOrdered, Pencil } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Collapsible, CollapsibleContent, CollapsibleTrigger } from "@/shared/ui/collapsible"
import { cn } from "@/shared/lib/utils"
import { useFormulaNotesEdit } from "../../hooks/use-formula-notes-edit"
import { FormulaNotesForm } from "../notes/formula-notes-form"

interface OperatingProcedureCardProps {
  /** The formula's general procedure. `""` when it has not been written yet. */
  text: string
  /**
   * The grid's ONE read-only boolean (`locked || mode === "read"`), derived by
   * `CompositionTab` and passed down unchanged.
   *
   * AC10: the procedure is READ at any time and changed only in edit mode. AC9:
   * a locked composition shows it and refuses the edit. Collapsing and expanding
   * work either way, which is why the trigger below is never gated on it.
   */
  readOnly: boolean
  /**
   * Open / closed, owned by the procedures controller rather than by this card,
   * so AC5's "show all" / "hide all" can drive it from the toolbar.
   */
  open: boolean
  onOpenChange: (open: boolean) => void
  /** Resolves FALSE on a refusal — the editor then keeps the typed draft. */
  onSave: (text: string) => Promise<boolean>
}

/**
 * AC1 — the formula's GENERAL operating procedure, in a panel above the
 * composition grid.
 *
 * It follows the Lab notes card's shape deliberately: the ticket names
 * `FormulaNotesCard` as the live analogue for "edited and saved like the formula
 * Notes card", so this is the same `Collapsible` whose collapsed header shows a
 * one-line preview, with an Edit button opening the same inline editor. The
 * state hook (`useFormulaNotesEdit`) and the dumb body (`FormulaNotesForm`) are
 * REUSED rather than copied — the body took three optional props for it.
 *
 * IT IS NOT THE NOTES CARD, and the two must not be merged: the notebook is the
 * formulator's own record, stays editable while the composition is locked, and
 * lives above the tabs. A procedure is part of the composition, so it takes
 * `readOnly` and sits inside the Composition tab.
 */
export function OperatingProcedureCard({
  text,
  readOnly,
  open,
  onOpenChange,
  onSave,
}: OperatingProcedureCardProps) {
  const edit = useFormulaNotesEdit(text, onSave)

  const handleEdit = () => {
    // Editing a collapsed panel would put the textarea behind the fold.
    onOpenChange(true)
    edit.start()
  }

  const preview = text.split("\n")[0]

  return (
    <Collapsible
      open={open}
      // An in-progress edit must not be folded out of sight, draft and all.
      onOpenChange={(next) => {
        if (!edit.isEditing) onOpenChange(next)
      }}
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
          <ListOrdered className="h-4 w-4 shrink-0 text-slate-400" aria-hidden />
          <span className="text-sm font-semibold text-slate-900">Operating procedure</span>
          {/* COLLAPSED IT IS ONE ROW (AC1), and it still has to say whether
              anything is written — "Not set" rather than an empty header. */}
          {!open ? (
            <span className="min-w-0 flex-1 truncate text-[12.5px] text-slate-600">
              {preview || "Not set"}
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
        {/* AC10 — no Edit at all while the grid is read-only, from either
            source. The text itself stays readable, which is the whole point. */}
        {!readOnly && !edit.isEditing ? (
          <Button variant="outline" size="sm" className="h-7 shrink-0 gap-1" onClick={handleEdit}>
            <Pencil className="h-3.5 w-3.5" aria-hidden />
            Edit
          </Button>
        ) : null}
      </div>

      <CollapsibleContent>
        <div className="border-t border-slate-200 px-4 py-3">
          <FormulaNotesForm
            notes={text}
            {...edit}
            placeholder="How this formula is made: the order of the phases, the heating, the mixing…"
            saveLabel="Save procedure"
            emptyText="Not set. Use Edit to describe how this formula is made."
          />
        </div>
      </CollapsibleContent>
    </Collapsible>
  )
}
