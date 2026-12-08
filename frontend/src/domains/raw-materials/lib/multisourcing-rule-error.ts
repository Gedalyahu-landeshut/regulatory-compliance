/**
 * Multisourcing failures (MP-701)
 *
 * Two kinds, and this module owns the distinction:
 *
 *  - a **rule violation** — a duplicate Group Code, a missing manufacturer, an incompatible
 *    composition. These are refusals, not crashes: answers the user has to see, each on the
 *    surface that caused it. `MultisourcingRuleError` carries the code so the caller can place it.
 *  - **everything else** — an HTTP failure on one of the two real reads. `toError` normalises
 *    those into an `Error` *without* losing what the server said.
 *
 * The server refuses with an RFC 7807 ProblemDetail carrying a `messageKey`, and the `api/` layer
 * maps that key onto this class (`RULE_CODE_BY_MESSAGE_KEY` in `api/multisourcing-groups.ts`, the
 * one place either half of this module's distinction is drawn) — so hooks and components read one
 * failure shape whatever the server did.
 */

import type { MultisourcingRuleCode } from "@/domains/raw-materials/types/multisourcing"

export class MultisourcingRuleError extends Error {
  readonly code: MultisourcingRuleCode

  constructor(code: MultisourcingRuleCode, message: string) {
    super(message)
    this.name = "MultisourcingRuleError"
    this.code = code
  }
}

export function isMultisourcingRuleError(error: unknown): error is MultisourcingRuleError {
  return error instanceof MultisourcingRuleError
}

/**
 * Normalises anything thrown on the Multisourcing data path into a real `Error`, keeping the
 * server's own message whenever there is one.
 *
 * **Why `err instanceof Error` alone is not enough, and why that is a defect rather than a style
 * point.** The shared axios client's response interceptor rejects with a *plain object* shaped
 * `{ status, message, problemDetail }` — not an `Error` subclass — so an `instanceof` test is
 * false for **every** HTTP failure. A hook relying on it would replace a 403's or a 500's
 * localized `detail` with a hard-coded English fallback; and because every read in this feature
 * passes `suppressToast: true` (an inline `ErrorState` with a retry is rendered instead), the
 * interceptor's own toast is off too, so the real reason would reach no surface at all. The
 * `statusOf` helpers in `use-sourcing-group.ts` and `api/multisourcing-groups.ts` read `status` off
 * that same plain object — this reads the message half of it, and the api layer's rule mapping
 * reads `problemDetail.messageKey` off it.
 *
 * Preference order: the ProblemDetail `detail` (the field the backend localizes), then the
 * client's pre-flattened `message`, then the caller's fallback. The shape is read **structurally**
 * because the value is not a `ProblemDetail`: the interceptor rejects with a plain object that
 * *carries* one under `problemDetail`, with no guarantee beyond that, so the two fields are probed
 * rather than asserted. Probing also covers the one field that is *not* on the interface:
 * `messageKey` is a ProblemDetail **property** set by `GlobalExceptionHandler`, which is why the
 * api layer reads it the same way.
 */
export function toError(error: unknown, fallback: string): Error {
  if (error instanceof Error) return error

  if (typeof error === "object" && error !== null) {
    const rejection = error as { message?: unknown; problemDetail?: { detail?: unknown } }
    const detail = rejection.problemDetail?.detail
    if (typeof detail === "string" && detail.trim() !== "") return new Error(detail)
    if (typeof rejection.message === "string" && rejection.message.trim() !== "") {
      return new Error(rejection.message)
    }
  }

  return new Error(fallback)
}
