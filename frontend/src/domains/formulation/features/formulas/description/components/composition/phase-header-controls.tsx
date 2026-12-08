// src/domains/formulation/features/formulas/description/components/composition/phase-header-controls.tsx
"use client"

import * as React from "react"
import { ChevronRight, FileText } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { cn } from "@/shared/lib/utils"

interface PhaseHeaderControlsProps {
  /** The phase's displayed name — `""` for the no-phase group. */
  label: string
  /** The group's percentage subtotal, rendered where it always was. */
  subtotal: number
  hasProcedure: boolean
  /** Shown on hover through `title` (AC2). */
  procedureText: string
  procedureOpen: boolean
  collapsed: boolean
  /** How many lines a collapsed phase is hiding (AC4). */
  hiddenLineCount: number
  /** The grid's ONE read-only boolean — `locked || mode === "read"`. */
  readOnly: boolean
  onToggleProcedure: () => void
  onToggleCollapsed: () => void
  /** Resolves the refusal's message (AC7), or null when the rename was applied. */
  onRename: (label: string) => Promise<string | null>
}

/**
 * What a phase header row contains since MP-723: the collapse toggle (AC4), the
 * phase's name — in edit mode a button that becomes an in-place input (AC6,
 * AC7) — the subtotal, and the procedure button (AC2).
 *
 * It renders INSIDE the grid's existing `colSpan` header row and leaves the
 * group ↑/↓ buttons and their edit-mode gate to the grid, exactly where they
 * were. The subtotal is rendered here rather than beside this component so that
 * one file owns the order of the header's parts.
 *
 * EVERY CONTROL IS AN ORDINARY BUTTON. The grid's keyboard model claims Tab and
 * Enter inside the CELLS and its drag-and-drop is armed from a row's grip —
 * nothing here may interfere with either, so there is no key handler on this row
 * and the rename input stops its own Enter and Escape before they can travel.
 *
 * THE NO-PHASE GROUP GETS NO PROCEDURE BUTTON (AC2) but IS renameable: AC6's
 * last rule is that renaming it gives its lines that phase name, so its header
 * offers the same in-place input, starting from an empty draft.
 */
export function PhaseHeaderControls({
  label,
  subtotal,
  hasProcedure,
  procedureText,
  procedureOpen,
  collapsed,
  hiddenLineCount,
  readOnly,
  onToggleProcedure,
  onToggleCollapsed,
  onRename,
}: PhaseHeaderControlsProps) {
  const named = label.trim().length > 0
  const [renaming, setRenaming] = React.useState(false)
  const [draft, setDraft] = React.useState(label)
  const [message, setMessage] = React.useState<string | null>(null)
  const [saving, setSaving] = React.useState(false)

  const startRename = () => {
    setDraft(label)
    setMessage(null)
    setRenaming(true)
  }

  const cancelRename = () => {
    setRenaming(false)
    setMessage(null)
    setDraft(label)
  }

  const commitRename = async () => {
    setSaving(true)
    try {
      const refusal = await onRename(draft)
      // AC7: a refusal keeps the input open with its reason beside it and saves
      // nothing. Only an applied rename closes the editor.
      if (refusal !== null) {
        setMessage(refusal)
        return
      }
      setMessage(null)
      setRenaming(false)
    } finally {
      setSaving(false)
    }
  }

  return (
    <>
      {/* AC4 — the collapse toggle. The header and the subtotal stay whatever it
          does, and it works in Read mode and on a locked formula (AC9, AC10),
          because it changes what is displayed and not the composition. */}
      <Button
        type="button"
        variant="ghost"
        size="icon"
        className="h-6 w-6 shrink-0 text-slate-400 hover:text-slate-900"
        aria-expanded={!collapsed}
        aria-label={
          collapsed
            ? `Show the lines of phase ${label || "(none)"}`
            : `Hide the lines of phase ${label || "(none)"}`
        }
        title={collapsed ? "Show this phase's lines" : "Hide this phase's lines"}
        onClick={onToggleCollapsed}
      >
        <ChevronRight
          className={cn("h-3.5 w-3.5 transition-transform", !collapsed && "rotate-90")}
        />
      </Button>

      {renaming ? (
        <span className="flex min-w-0 items-center gap-2">
          <Input
            autoFocus
            value={draft}
            placeholder="Phase name"
            aria-label={named ? `Rename phase ${label}` : "Name this phase"}
            className="h-7 w-44 rounded-sm px-2 text-[12.5px]"
            disabled={saving}
            onChange={(event: React.ChangeEvent<HTMLInputElement>) => setDraft(event.target.value)}
            onKeyDown={(event: React.KeyboardEvent<HTMLInputElement>) => {
              // Enter saves, Escape cancels (AC6). Both are stopped here so they
              // never reach the grid's own handlers around this row.
              if (event.key === "Enter") {
                event.preventDefault()
                void commitRename()
              } else if (event.key === "Escape") {
                event.preventDefault()
                cancelRename()
              }
            }}
          />
          {message === null ? (
            <span className="text-[11px] text-slate-600">Enter saves · Escape cancels</span>
          ) : (
            <span role="alert" className="text-[11px] font-medium text-amber-700">
              {message}
            </span>
          )}
        </span>
      ) : /* AC6 — in edit mode the NAME ITSELF opens the in-place input, which
             is what "in one action from its header" asks for. In read mode it is
             the plain label it has always been. The no-phase group is renameable
             too: naming it gives its lines that phase name (AC6). */
      readOnly ? (
        <span className="text-[11px] font-semibold uppercase tracking-[0.1em] text-slate-900">
          {named ? `Phase ${label}` : "No phase"}
        </span>
      ) : (
        <button
          type="button"
          className="text-[11px] font-semibold uppercase tracking-[0.1em] text-slate-900 underline decoration-slate-300 underline-offset-4 hover:decoration-slate-600"
          title={named ? "Rename this phase" : "Give these lines a phase name"}
          onClick={startRename}
        >
          {named ? `Phase ${label}` : "No phase"}
        </button>
      )}

      {/* THE SUBTOTAL IS OUTSIDE EVERY BRANCH ABOVE: it stays visible while the
          phase is collapsed (AC4) and while its name is being edited, because it
          describes the phase and not its header's current state. */}
      <span className="text-[11px] font-medium tabular-nums text-slate-600">
        {subtotal.toFixed(2)} %
      </span>

      {/* AC2 — the procedure button, for a NAMED phase only, in read AND edit
          mode. Its two appearances differ by the glyph's fill and the weight of
          its colour; the text itself is the hover. */}
      {named ? (
        <Button
          type="button"
          variant="ghost"
          size="icon"
          className={cn(
            "h-6 w-6 shrink-0",
            hasProcedure ? "text-slate-900" : "text-slate-400 hover:text-slate-900",
          )}
          aria-expanded={procedureOpen}
          aria-label={
            hasProcedure
              ? `Show the operating procedure of phase ${label}`
              : `Add an operating procedure to phase ${label}`
          }
          title={hasProcedure ? procedureText : "No operating procedure for this phase"}
          onClick={onToggleProcedure}
        >
          <FileText className={cn("h-3.5 w-3.5", hasProcedure && "fill-slate-200")} />
        </Button>
      ) : null}

      {/* AC4 — a collapsed phase says how many lines it is hiding. */}
      {collapsed ? (
        <span className="text-[11px] text-slate-600">
          {hiddenLineCount} {hiddenLineCount === 1 ? "line" : "lines"} hidden
        </span>
      ) : null}
    </>
  )
}
