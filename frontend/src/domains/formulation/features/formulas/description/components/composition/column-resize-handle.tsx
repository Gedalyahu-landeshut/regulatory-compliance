// src/domains/formulation/features/formulas/description/components/composition/column-resize-handle.tsx
"use client"

import * as React from "react"
import { cn } from "@/shared/lib/utils"
import {
  clampCompositionColumnWidth,
  type CompositionColumn,
} from "../../../lib/composition-columns"

/** One arrow-key step, in px. Shift multiplies it — see `COARSE_STEP_FACTOR`. */
const KEYBOARD_STEP_PX = 16

/** Shift+Arrow moves this many steps at once, for crossing a column quickly. */
const COARSE_STEP_FACTOR = 4

interface ColumnResizeHandleProps {
  column: CompositionColumn
  /** The column's current width, so the drag and the arrow keys start from it. */
  width: number
  onWidthChange: (width: number) => void
}

/**
 * The draggable right-hand border of one composition-grid column — Excel-style.
 *
 * HAND-ROLLED, and deliberately so. The grid composes shadcn `Table` directly
 * because TanStack Table cannot express what it needs (an input in every cell,
 * phase header rows interleaved with data rows, drag-reorderable rows, a keyboard
 * model that claims Tab and Enter) — see the note at the top of
 * `composition-grid.tsx`. Pulling in TanStack's column-sizing model for this one
 * need would mean adopting the table instance the grid exists without.
 *
 * IT IS KEYBOARD-OPERABLE, not mouse-only. This grid's whole premise is that a
 * formulator can work it without reaching for the mouse, so a mouse-only control
 * would be out of place here in a way it would not be elsewhere: the handle is a
 * focusable `role="separator"` with `aria-valuenow`/`min`/`max`, resized with
 * ←/→ (Shift for a coarse step) and returned to its default with Home. Its
 * tooltip states all of it.
 *
 * IT IS VISIBLE AT REST, in three steps. The grip used to be painted
 * `transparent` until hovered, which made a resizable grid look like a fixed
 * one. Now: at rest a 1px `slate-200` hairline — the page's one border value —
 * inset top and bottom so it reads as a short grip; on hover 2px at
 * `slate-400`, the faint text value, the whole height of the label; while
 * dragging (or while focused, since ←/→ is the same operation) 2px of the
 * grid's own resize blue, full height. Only the RESIZABLE columns carry a
 * handle at all — `#` and the row-actions column are sized to their glyphs —
 * so the header shows eight of these, and every step is a weight and a grey
 * rather than a band of colour.
 *
 * POINTER CAPTURE, NOT WINDOW LISTENERS. `setPointerCapture` routes every
 * subsequent move and the release to this element even once the cursor has left
 * it, so there is no document-level listener to attach, no effect to keep in step
 * with a re-render on every frame of the drag, and nothing to leak if the
 * component unmounts mid-gesture.
 *
 * IT CANNOT START A ROW DRAG. The row drag-and-drop is armed from a row's grip
 * (`dragArmed` in `composition-row.tsx`) and lives in the table BODY; this
 * handle is in the header, and its `pointerdown` stops propagating and prevents
 * the default text selection besides. The phase-group ↑/↓ buttons are body rows
 * too, and the INCI header's name selector sits at the left of its cell while
 * this sits on the right edge.
 */
export function ColumnResizeHandle({ column, width, onWidthChange }: ColumnResizeHandleProps) {
  /** The gesture in progress: where it started and the width it started from. */
  const [drag, setDrag] = React.useState<{ pointerX: number; width: number } | null>(null)

  // A resize starts from the column's RENDERED width, read off the header cell
  // this handle sits in — not from the stored `width`. They differ for the fill
  // column (`FILL_COLUMN_ID`), which renders wider than its stored width when
  // the card has room to spare; starting from the stored value there would make
  // the first part of every drag change nothing on screen. For every other
  // column the two are equal.
  const renderedWidth = (handle: HTMLSpanElement) =>
    Math.max(width, handle.parentElement?.getBoundingClientRect().width ?? width)

  const step = (handle: HTMLSpanElement, delta: number) => {
    onWidthChange(clampCompositionColumnWidth(column, renderedWidth(handle) + delta))
  }

  const handleKeyDown = (event: React.KeyboardEvent<HTMLSpanElement>) => {
    const coarse = event.shiftKey ? COARSE_STEP_FACTOR : 1
    if (event.key === "ArrowLeft") {
      event.preventDefault()
      step(event.currentTarget, -KEYBOARD_STEP_PX * coarse)
      return
    }
    if (event.key === "ArrowRight") {
      event.preventDefault()
      step(event.currentTarget, KEYBOARD_STEP_PX * coarse)
      return
    }
    if (event.key === "Home") {
      event.preventDefault()
      onWidthChange(column.defaultWidth)
    }
  }

  return (
    <span
      role="separator"
      aria-orientation="vertical"
      aria-label={`Resize the ${column.label} column`}
      aria-valuenow={width}
      aria-valuemin={column.minWidth}
      aria-valuemax={column.maxWidth}
      tabIndex={0}
      title={`Drag to resize the ${column.label} column. Arrow keys adjust it, Shift+Arrow faster, Home or a double-click restores the default.`}
      className={cn(
        // Sits ON the column's right border, half in each neighbour, so the whole
        // border reads as the grab target. `touch-none` stops a touch drag from
        // scrolling the grid instead of resizing. The 6px hit area is the
        // control; what follows only changes what is PAINTED inside it, so
        // making the grip visible never makes it harder to grab.
        "absolute -right-[3px] top-0 z-10 h-full w-[6px] cursor-col-resize touch-none select-none",
        // AT REST IT IS VISIBLE (PO, 2026-10-14) — it used to be
        // `after:bg-transparent`, which left nothing on screen until the cursor
        // happened to cross it, so a formulator had no way to know the columns
        // could be dragged at all. It is a 1px `border-slate-200` grip, the ONE
        // hairline value this page uses, inset top and bottom so it reads as a
        // short grip between two labels rather than as a full column rule: ten
        // of them across the header row have to stay a hint, not a striped
        // ruler.
        "after:absolute after:inset-y-1.5 after:left-[2px] after:w-px after:rounded-full after:bg-slate-200 after:transition-colors",
        "focus-visible:outline-none",
        // STEP 2, HOVER: 2px at the faint text value — "this is grabbable now".
        // STEP 3, DRAG: full height in the grid's own resize blue. The two are
        // mutually exclusive branches rather than a `hover:` class plus a
        // drag class, because a drag keeps the pointer over the handle and
        // which of two equally specific rules won would then come down to the
        // order Tailwind happened to emit them in.
        drag === null
          ? "hover:after:inset-y-1 hover:after:w-[2px] hover:after:bg-slate-400"
          : "after:inset-y-0 after:w-[2px] after:bg-blue-500",
        // Keyboard resizing is the same operation, so it gets the same paint as
        // a drag — and it must be legible, since a focused handle is the only
        // thing on screen telling the user which column ←/→ will move.
        "focus-visible:after:inset-y-0 focus-visible:after:w-[2px] focus-visible:after:bg-blue-500",
      )}
      onPointerDown={(event: React.PointerEvent<HTMLSpanElement>) => {
        // Only the primary button resizes; and the default action here is a text
        // selection across the header, which a drag must not start.
        if (event.button !== 0) return
        event.preventDefault()
        event.stopPropagation()
        event.currentTarget.setPointerCapture(event.pointerId)
        setDrag({ pointerX: event.clientX, width: renderedWidth(event.currentTarget) })
      }}
      onPointerMove={(event: React.PointerEvent<HTMLSpanElement>) => {
        if (drag === null) return
        // From the GESTURE's starting width, never from the current one: reading
        // the live width and adding a per-event delta accumulates rounding and
        // drifts away from the cursor over a long drag.
        onWidthChange(clampCompositionColumnWidth(column, drag.width + (event.clientX - drag.pointerX)))
      }}
      onPointerUp={(event: React.PointerEvent<HTMLSpanElement>) => {
        event.currentTarget.releasePointerCapture(event.pointerId)
        setDrag(null)
      }}
      onPointerCancel={() => setDrag(null)}
      // The Excel gesture for "I have made a mess of this column".
      onDoubleClick={() => onWidthChange(column.defaultWidth)}
      onKeyDown={handleKeyDown}
    />
  )
}
