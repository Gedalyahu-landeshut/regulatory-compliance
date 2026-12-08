// src/domains/formulation/features/formulas/description/components/composition/line-instruction-row.tsx
"use client"

import { TableCell, TableRow } from "@/shared/ui/table"
import { useFormulaNotesEdit } from "../../hooks/use-formula-notes-edit"
import { FormulaNotesForm } from "../notes/formula-notes-form"

interface LineInstructionRowProps {
  /** The line's raw material, so the area says which line it belongs to. */
  materialName: string
  text: string
  /** The grid's one read-only boolean: the area is READABLE either way (AC10). */
  readOnly: boolean
  /**
   * How many columns the grid is currently rendering — this full-width row's
   * `colSpan`.
   *
   * A PROP SINCE MP-733, where it was `COMPOSITION_COLUMN_COUNT`: the count is
   * now the VISIBLE count, which only the grid knows.
   */
  columnCount: number
  /** Resolves FALSE on a refusal — the editor keeps the typed draft. */
  onSave: (text: string) => Promise<boolean>
}

/**
 * AC3 — one composition line's instruction ("add below 35 °C"), in a sibling row
 * directly under its line.
 *
 * It takes NO COLUMN of its own: this is a `colSpan` row, opened by the compact
 * trigger in the row-actions cell. Since MP-733 the span is the count of VISIBLE
 * columns, handed down by the grid — `lib/composition-columns.ts` declares
 * seventeen possible columns and the user chooses which of them render.
 *
 * The instruction is keyed by the LINE's id, which is why nothing has to follow
 * it around: a reorder, a move to another phase (phase cell or drag) and a phase
 * rename all leave it on its line for free.
 */
export function LineInstructionRow({
  materialName,
  text,
  readOnly,
  columnCount,
  onSave,
}: LineInstructionRowProps) {
  const edit = useFormulaNotesEdit(text, onSave)
  const name = materialName || "this line"

  return (
    <TableRow className="hover:bg-transparent">
      <TableCell colSpan={columnCount} className="px-2 pt-0 pb-2">
        <div className="rounded-lg border border-slate-200 bg-white px-3 py-2">
          <div className="flex items-center gap-2 pb-1">
            <span className="text-[10.5px] font-semibold uppercase tracking-[0.1em] text-slate-600">
              Instruction — {name}
            </span>
            {!readOnly && !edit.isEditing ? (
              <button
                type="button"
                className="text-[11.5px] font-medium text-slate-600 underline decoration-slate-300 underline-offset-2 hover:text-slate-900"
                aria-label={`Edit the instruction of ${name}`}
                onClick={edit.start}
              >
                Edit
              </button>
            ) : null}
          </div>
          <FormulaNotesForm
            notes={text}
            {...edit}
            placeholder="A short instruction for this line, for example “add below 35 °C”."
            saveLabel="Save instruction"
            emptyText="Not set."
          />
        </div>
      </TableCell>
    </TableRow>
  )
}
