// src/domains/formulation/features/formulas/description/components/composition/phase-procedure-row.tsx
"use client"

import { TableCell, TableRow } from "@/shared/ui/table"
import { useFormulaNotesEdit } from "../../hooks/use-formula-notes-edit"
import { FormulaNotesForm } from "../notes/formula-notes-form"

interface PhaseProcedureRowProps {
  /** The phase's displayed name, which the area's copy names. */
  label: string
  text: string
  /** The grid's one read-only boolean: the area is READABLE either way (AC10). */
  readOnly: boolean
  /**
   * How many columns the grid is currently rendering — this full-width row's
   * `colSpan`.
   *
   * A PROP SINCE MP-733, where it was `COMPOSITION_COLUMN_COUNT`: the count is
   * now the VISIBLE count, which only the grid knows. A constant here would span
   * the wrong number of cells on any grid whose columns the user has changed.
   */
  columnCount: number
  /** Resolves FALSE on a refusal — the editor keeps the typed draft. */
  onSave: (text: string) => Promise<boolean>
}

/**
 * AC2 — one phase's operating procedure, directly under its header row and above
 * that phase's lines.
 *
 * A SIBLING `TableRow` spanning every column, in the grid's ONE FLAT KEYED LIST
 * — not a wrapper around the phase's rows. The flat list is what makes a row's
 * React identity its own id, which the grid's keyboard model and its focus
 * handling depend on; a wrapper per group is exactly what MP-690 removed.
 *
 * The editor is the shared one (`useFormulaNotesEdit` + `FormulaNotesForm`), so
 * this feature still has exactly one inline text editor, and there is no
 * character cap (AC13).
 */
export function PhaseProcedureRow({
  label,
  text,
  readOnly,
  columnCount,
  onSave,
}: PhaseProcedureRowProps) {
  const edit = useFormulaNotesEdit(text, onSave)

  return (
    <TableRow className="hover:bg-transparent">
      <TableCell colSpan={columnCount} className="px-2 pt-0 pb-3">
        <div className="rounded-lg border border-slate-200 bg-white px-3 py-2">
          <div className="flex items-center gap-2 pb-1">
            <span className="text-[10.5px] font-semibold uppercase tracking-[0.1em] text-slate-600">
              Operating procedure — phase {label}
            </span>
            {/* A bare `<button>` for the reason this tree's table cells already
                give: inside a line of table text, the shared `Button`'s height,
                padding, centring and type scale would all have to be overridden
                to become one. */}
            {!readOnly && !edit.isEditing ? (
              <button
                type="button"
                className="text-[11.5px] font-medium text-slate-600 underline decoration-slate-300 underline-offset-2 hover:text-slate-900"
                aria-label={`Edit the operating procedure of phase ${label}`}
                onClick={edit.start}
              >
                Edit
              </button>
            ) : null}
          </div>
          <FormulaNotesForm
            notes={text}
            {...edit}
            placeholder={`How phase ${label} is prepared: the order, the heating, the mixing…`}
            saveLabel="Save procedure"
            emptyText="Not set."
          />
        </div>
      </TableCell>
    </TableRow>
  )
}
