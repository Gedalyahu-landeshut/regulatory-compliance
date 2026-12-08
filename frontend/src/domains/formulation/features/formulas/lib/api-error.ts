// src/domains/formulation/features/formulas/lib/api-error.ts
//
// ONE narrowing for the feature's rejections, so no caller has to remember the
// shape of a failure.
//
// `apiClient` rejects with a PLAIN `ApiError` object — `{ status, message,
// problemDetail }` — and NOT with an `Error` (`shared/lib/api-client.ts`), which
// is why `err instanceof Error` is false for every api failure and
// `err.message` must never be read. This feature's own `CLAUDE.md` states the
// rule: narrow with `(err as { status?: number })?.status` and surface
// `problemDetail?.detail`. This file is that narrowing, lifted out of
// `use-formula-composition.ts` when the formula side panel needed the same
// answer (MP-691 AC14) — two copies could disagree about which message a reader
// is shown.
//
// Pure, no React, no api client: a `lib/` rule over a value.

/**
 * The message to show for a failed api call: the server's own, when there is
 * one, and `fallback` otherwise.
 *
 * The api layer suppresses the interceptor's toast precisely so the calling
 * hook is the single error surface, so a discarded `problemDetail.detail` would
 * reach no user at all.
 *
 * The argument is `unknown` and every step is a narrowing, so a rejection of
 * any other shape — a `TypeError` from a dropped connection, a string, null —
 * falls through to `fallback` rather than printing `[object Object]`.
 */
export function apiErrorMessage(error: unknown, fallback: string): string {
  if (typeof error !== "object" || error === null) return fallback
  const { problemDetail } = error as { problemDetail?: { detail?: unknown } }
  const detail = problemDetail?.detail
  if (typeof detail !== "string" || detail.trim().length === 0) return fallback
  return detail
}

/**
 * The same message as an `Error`, for the state components that render one.
 *
 * `ErrorState` takes an `Error` and prints its `message`, so a hook feeding it
 * has to WRAP the rejection rather than pass it through — and wrapping it
 * without this would throw the server's localized reason away, which is exactly
 * the bug this pair exists to prevent.
 *
 * A real `Error` is returned AS IT IS: an api failure is never one (see the
 * header), so anything that does arrive as an `Error` came from the browser or
 * from our own code and its message is the only description of it there is.
 */
export function apiError(error: unknown, fallback: string): Error {
  if (error instanceof Error) return error
  return new Error(apiErrorMessage(error, fallback))
}
