// src/domains/formulation/features/formulas/description/components/composition/suggest-input.tsx
"use client"

import * as React from "react"
import { createPortal } from "react-dom"
import { Input } from "@/shared/ui/input"
import { cn } from "@/shared/lib/utils"

/** `highlight` when no option is selected, which is the state a search resets to. */
const NO_HIGHLIGHT = -1

/** Gap between the cell and its suggestion panel, in px. */
const PANEL_GAP = 4

/** The panel's ceiling height, in px. Mirrors the `max-h-64` it is capped with. */
const MAX_PANEL_HEIGHT = 256

/** Below this much room, opening downwards is not worth it and the panel flips up. */
const MIN_PANEL_HEIGHT = 120

/** Panel width: the old `w-[min(28rem,80vw)]`, now computed because the panel is fixed. */
function panelWidth(): number {
  return Math.min(448, window.innerWidth * 0.8)
}

/**
 * Where the suggestion panel goes, in VIEWPORT coordinates (it is
 * `position: fixed`). Exactly one of `top` / `bottom` is set: `bottom` is what
 * makes the flipped-up panel grow away from the cell without knowing its height.
 */
interface PanelPosition {
  left: number
  width: number
  maxHeight: number
  top?: number
  bottom?: number
}

function computePanelPosition(input: HTMLInputElement): PanelPosition {
  const rect = input.getBoundingClientRect()
  const width = panelWidth()
  // Kept inside the viewport horizontally: a cell in the last column of a
  // horizontally scrolled grid would otherwise hang off the right edge.
  const left = Math.max(8, Math.min(rect.left, window.innerWidth - width - 8))
  const roomBelow = window.innerHeight - rect.bottom - PANEL_GAP
  const roomAbove = rect.top - PANEL_GAP
  const flipUp = roomBelow < MIN_PANEL_HEIGHT && roomAbove > roomBelow
  const maxHeight = Math.min(MAX_PANEL_HEIGHT, Math.max(flipUp ? roomAbove : roomBelow, 0))
  return flipUp
    ? { left, width, maxHeight, bottom: window.innerHeight - rect.top + PANEL_GAP }
    : { left, width, maxHeight, top: rect.bottom + PANEL_GAP }
}

/**
 * A text input with an inline suggestion list, used by every editable cell of
 * the composition grid that offers completions (raw material, RM code, phase,
 * lot).
 *
 * WHY THIS IS NOT A `Popover` OR A `Command`. Both Radix primitives move focus
 * into the overlay when it opens — a `Command` puts focus on its own filter
 * input, and a `Popover` traps focus inside the panel. The grid's keyboard model
 * requires the opposite: focus must stay in the cell the user is typing in, so
 * that Tab continues to walk the grid and the browser keeps owning focus order.
 * The suggestion panel is therefore a plain positioned element with the WAI-ARIA
 * combobox roles applied by hand, and it never takes focus: options are selected
 * with the keyboard through `aria-activedescendant`, and a mouse click on an
 * option cancels its own mousedown so focus never leaves the input.
 *
 * WHY THE PANEL IS PORTALLED TO `document.body`. The composition grid wraps its
 * table in `overflow-x-auto` — a 10-column grid needs the horizontal scroll —
 * and that is a CLIPPING CONTEXT in both axes. An absolutely positioned panel
 * inside it was cut off at the table's own height, so on a grid with one or two
 * rows the results were essentially invisible and the cell read as broken. The
 * panel therefore renders into `document.body` with `position: fixed`, anchored
 * to the input's bounding box, re-anchored on scroll and resize, and flipped
 * above the cell when there is no room below.
 *
 * MOVING IT OUT OF THE INPUT'S SUBTREE CHANGES NOTHING ABOUT FOCUS, which is
 * the whole reason it is a portal and not a Popover: a portal relocates the DOM
 * node and nothing else. `aria-controls` / `aria-activedescendant` are id
 * references and resolve across the whole document, so the combobox
 * relationship survives; nothing in the panel is focusable; and Tab still walks
 * the grid, because the browser's focus order follows the input, not the panel.
 *
 * Arrow keys are handled ONLY while the list is open. When it is closed they do
 * nothing — the grid has no cell-selection model, deliberately.
 */
export interface SuggestInputProps<T> {
  /** DOM id — the grid's focus management addresses cells by id. */
  id: string
  value: string
  onValueChange: (value: string) => void
  /**
   * Called on BLUR only, with the text currently in the input. Enter never
   * routes here: with an option highlighted it selects, and with nothing
   * highlighted it goes to `onUnhandledKeyDown`, whose handler owns the commit
   * (and must guard against the blur that its own focus move then fires).
   */
  onCommit: (value: string) => void
  getSuggestions: (query: string) => Promise<T[]>
  getKey: (item: T) => string
  /** The text written into the input when the item is chosen. */
  getLabel: (item: T) => string
  renderSuggestion: (item: T, active: boolean) => React.ReactNode
  onSelect: (item: T) => void
  /** Minimum characters before the list opens. 0 means "open on focus". */
  minChars?: number
  /**
   * Whether the first result is highlighted as soon as a search returns.
   *
   * DEFAULT FALSE, and that is the safe default: with nothing highlighted,
   * Enter is NOT claimed by the list and falls through to `onUnhandledKeyDown`,
   * so a cell whose free text is meaningful (Phase, Lot) commits what the user
   * actually typed. Highlighting by default is what made a Phase cell reading
   * `A` commit into `AQUEOUS` when both labels existed, and swallowed the Enter
   * that continues the keyboard walk into the Raw Material cell.
   *
   * Set it only where free text is NOT a valid value and Enter has no other
   * meaning — the Raw Material cell and the RM code cell beside it, whose
   * uncommitted text is rolled back and whose documented Enter is "select the
   * highlighted result".
   */
  autoHighlightFirst?: boolean
  /** Shown when a search returned nothing. When omitted the panel stays closed. */
  emptyText?: string
  placeholder?: string
  /**
   * Caps what can be typed into the cell. Set it wherever the value is STORED
   * free text, so the cell cannot produce a string the api layer's own bound
   * refuses. Omitted on the two search cells (raw material, RM code), whose
   * text is a search term that is never written.
   */
  maxLength?: number
  disabled?: boolean
  className?: string
  "aria-label": string
  /** Key handling for keys this component does not claim (Enter with the list closed, Tab, …). */
  onUnhandledKeyDown?: (event: React.KeyboardEvent<HTMLInputElement>) => void
}

export function SuggestInput<T>({
  id,
  value,
  onValueChange,
  onCommit,
  getSuggestions,
  getKey,
  getLabel,
  renderSuggestion,
  onSelect,
  minChars = 1,
  emptyText,
  placeholder,
  maxLength,
  disabled = false,
  className,
  "aria-label": ariaLabel,
  onUnhandledKeyDown,
  autoHighlightFirst = false,
}: SuggestInputProps<T>) {
  const [open, setOpen] = React.useState(false)
  const [items, setItems] = React.useState<T[]>([])
  /** Index of the highlighted option, or -1 for "nothing is selected". */
  const [highlight, setHighlight] = React.useState(NO_HIGHLIGHT)
  /** The term the list is being built for. Null means no search is wanted. */
  const [query, setQuery] = React.useState<string | null>(null)

  // Synchronising with an async source: debounce, then fetch, then drop the
  // result if the term moved on. Nothing here derives state that render could.
  React.useEffect(() => {
    if (query === null) return
    if (query.trim().length < minChars) {
      setItems([])
      return
    }
    let cancelled = false
    const timer = window.setTimeout(() => {
      getSuggestions(query)
        .then((result) => {
          if (cancelled) return
          setItems(result)
          // A fresh result set selects nothing unless this input opted in:
          // the user has not chosen an option, so Enter must not act as if
          // they had.
          setHighlight(autoHighlightFirst && result.length > 0 ? 0 : NO_HIGHLIGHT)
        })
        .catch(() => {
          if (!cancelled) setItems([])
        })
    }, 200)
    return () => {
      cancelled = true
      window.clearTimeout(timer)
    }
  }, [query, minChars, getSuggestions, autoHighlightFirst])

  const close = () => {
    setOpen(false)
    setQuery(null)
    setHighlight(NO_HIGHLIGHT)
  }

  const choose = (item: T) => {
    onValueChange(getLabel(item))
    close()
    onSelect(item)
  }

  const listVisible = open && (items.length > 0 || emptyText !== undefined)
  const listId = `${id}-listbox`

  /**
   * The panel's viewport position. Null until it has been measured, which is
   * also what keeps the portal off the server render — `document` does not
   * exist there, and an effect never runs there.
   */
  const inputRef = React.useRef<HTMLInputElement>(null)
  const [panel, setPanel] = React.useState<PanelPosition | null>(null)

  // Anchoring a fixed element to a moving box is synchronising with the DOM,
  // which is what an effect is for. `items.length` is a dependency because the
  // panel's height changes with the result count, and with it the decision to
  // flip above the cell.
  //
  // The scroll listener is in the CAPTURE phase: the scroll that actually moves
  // this cell is the grid's own `overflow-x-auto` container (and the page), and
  // scroll events from an element do not bubble to the document.
  React.useEffect(() => {
    if (!listVisible) {
      setPanel(null)
      return
    }
    const reposition = () => {
      const input = inputRef.current
      if (input) setPanel(computePanelPosition(input))
    }
    reposition()
    window.addEventListener("scroll", reposition, true)
    window.addEventListener("resize", reposition)
    return () => {
      window.removeEventListener("scroll", reposition, true)
      window.removeEventListener("resize", reposition)
    }
  }, [listVisible, items.length])
  // Only advertised once an option really is highlighted — otherwise a screen
  // reader announces a selection the user never made.
  const activeId = open && highlight >= 0 ? `${id}-option-${highlight}` : undefined

  const handleKeyDown = (event: React.KeyboardEvent<HTMLInputElement>) => {
    if (open && items.length > 0) {
      if (event.key === "ArrowDown") {
        event.preventDefault()
        // From "nothing selected" (-1) this lands on the first option.
        setHighlight((h) => (h + 1) % items.length)
        return
      }
      if (event.key === "ArrowUp") {
        event.preventDefault()
        // From "nothing selected" (-1) this lands on the last option.
        setHighlight((h) => (h <= 0 ? items.length - 1 : h - 1))
        return
      }
      // Enter is claimed ONLY when an option is actually highlighted. With
      // nothing selected it falls through to `onUnhandledKeyDown`, which is
      // what lets the Phase cell commit what was typed and continue into the
      // Raw Material cell instead of needing a second Enter.
      if (event.key === "Enter" && highlight >= 0) {
        // Stopped as well as prevented: the row's own Enter handler must not
        // also fire and move focus before the selection has been applied.
        event.preventDefault()
        event.stopPropagation()
        choose(items[highlight])
        return
      }
    }
    if (event.key === "Escape" && open) {
      // Closes the list without selecting, and does not bubble — otherwise the
      // surrounding dialog or page would treat it as a dismiss.
      event.preventDefault()
      event.stopPropagation()
      close()
      return
    }
    onUnhandledKeyDown?.(event)
  }

  return (
    <div className="relative">
      <Input
        ref={inputRef}
        id={id}
        role="combobox"
        aria-expanded={listVisible}
        aria-controls={listVisible ? listId : undefined}
        aria-activedescendant={activeId}
        aria-autocomplete="list"
        aria-label={ariaLabel}
        autoComplete="off"
        value={value}
        disabled={disabled}
        maxLength={maxLength}
        placeholder={placeholder}
        className={cn("h-8 rounded-sm px-2 text-[12.5px]", className)}
        onChange={(event: React.ChangeEvent<HTMLInputElement>) => {
          onValueChange(event.target.value)
          setQuery(event.target.value)
          setOpen(true)
        }}
        onFocus={() => {
          if (minChars === 0) {
            setQuery(value)
            setOpen(true)
          }
        }}
        onBlur={() => {
          close()
          onCommit(value)
        }}
        onKeyDown={handleKeyDown}
      />

      {listVisible && panel !== null ? createPortal(
        <ul
          id={listId}
          role="listbox"
          aria-label={`${ariaLabel} suggestions`}
          style={{
            position: "fixed",
            left: panel.left,
            top: panel.top,
            bottom: panel.bottom,
            width: panel.width,
            maxHeight: panel.maxHeight,
          }}
          // A FLOATING surface, so it keeps a real shadow — unlike the in-page
          // cards on this page, which are a hairline over white. It has to
          // read as sitting above the grid it covers.
          className="z-50 overflow-auto rounded-xl border border-slate-200 bg-white py-1 shadow-lg"
        >
          {items.length === 0 ? (
            <li className="px-3 py-2 text-[12px] text-slate-600">{emptyText}</li>
          ) : (
            items.map((item, index) => (
              <li
                key={getKey(item)}
                id={`${id}-option-${index}`}
                role="option"
                aria-selected={index === highlight}
                // Cancelling mousedown keeps focus in the input, so clicking an
                // option does not fire the blur that would close the list first.
                onMouseDown={(event: React.MouseEvent<HTMLLIElement>) => event.preventDefault()}
                onMouseEnter={() => setHighlight(index)}
                onClick={() => choose(item)}
                className={cn(
                  "cursor-pointer px-3 py-1.5 text-[12.5px]",
                  index === highlight ? "bg-slate-100" : "hover:bg-slate-50",
                )}
              >
                {renderSuggestion(item, index === highlight)}
              </li>
            ))
          )}
        </ul>,
        document.body,
      ) : null}
    </div>
  )
}
