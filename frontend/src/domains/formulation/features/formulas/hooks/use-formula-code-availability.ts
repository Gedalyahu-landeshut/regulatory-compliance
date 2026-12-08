// src/domains/formulation/features/formulas/hooks/use-formula-code-availability.ts
"use client"

import * as React from "react"
import { isFormulaCodeAvailable } from "../api/formulas"

/** Debounce before asking the server, matching the search debounce elsewhere. */
const DEBOUNCE_MS = 300

/** What the check currently knows about the typed code. */
export type CodeAvailability = "idle" | "checking" | "available" | "taken"

interface UseFormulaCodeAvailabilityOptions {
  /** The code the user has typed, exactly as entered. */
  code: string
  /**
   * The code that already belongs to the formula being edited, if any. Typing it
   * back is not a conflict with itself, so the check is skipped — the server
   * would correctly report it as taken.
   */
  ownCode?: string
  /**
   * Set false to stop checking entirely — a closed dialog must not poll. Mirrors
   * the `enabled`-from-`open` convention used by the dialog hooks.
   */
  enabled?: boolean
}

/**
 * Debounced server-side check of Formula Code uniqueness against
 * `GET /v1/formulas/code-available` (MP-682).
 *
 * Uniqueness is global, so it cannot be answered from anything the page has
 * loaded — this replaces the closure over a client-side formula snapshot that
 * used to live in `lib/formula-schema.ts`. The comparison is
 * case-INSENSITIVE server-side, which also fixes the old case-sensitive `===`.
 *
 * The result is advisory, not a gate: the endpoint reserves nothing, so a code
 * reported `"available"` can still be taken before the save lands. `createFormula`
 * / `updateFormula` map that 409 back onto the `code` field as the backstop.
 *
 * A failed request resolves to `"idle"`, never `"taken"`: a check that could not
 * run must not block a legitimate code — the submit is still guarded server-side.
 */
export function useFormulaCodeAvailability({
  code,
  ownCode,
  enabled = true,
}: UseFormulaCodeAvailabilityOptions): CodeAvailability {
  const [state, setState] = React.useState<CodeAvailability>("idle")

  const trimmed = code.trim()
  const isOwnCode = !!ownCode && trimmed.toLowerCase() === ownCode.trim().toLowerCase()
  const shouldCheck = enabled && trimmed.length > 0 && !isOwnCode

  React.useEffect(() => {
    if (!shouldCheck) {
      setState("idle")
      return
    }
    let cancelled = false
    setState("checking")
    const handle = setTimeout(() => {
      isFormulaCodeAvailable(trimmed)
        .then((available) => {
          if (!cancelled) setState(available ? "available" : "taken")
        })
        .catch(() => {
          // Deliberately silent: the api layer suppresses the toast because this
          // fires per debounced keystroke. Fall back to "unknown" rather than
          // "taken" so a transient failure cannot lock the user out of a code
          // that is actually free; the create/update call still enforces it.
          if (!cancelled) setState("idle")
        })
    }, DEBOUNCE_MS)
    return () => {
      cancelled = true
      clearTimeout(handle)
    }
  }, [shouldCheck, trimmed])

  return state
}
