/**
 * Batches & Stock — date display helpers (MP-604).
 */

import { format } from "date-fns"

/**
 * Parse a batch date at LOCAL midnight, returning null for empty/invalid input.
 *
 * A bare `new Date("2026-08-15")` parses the ISO date as **UTC** midnight, which — compared
 * against a **local**-midnight "today" — shifts the day by one in negative-UTC timezones (a
 * batch expiring today reads expired a day early). Parsing the y-m-d parts as a local date keeps
 * both sides of every comparison in the same calendar frame. Timestamps (with a time component)
 * fall through to the native parser.
 */
export function parseLocalDate(value: string | null | undefined): Date | null {
  if (!value) return null
  const m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(value)
  const d = m ? new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3])) : new Date(value)
  return Number.isNaN(d.getTime()) ? null : d
}

/** Format an ISO date (yyyy-MM-dd) for display, or the em dash when null/empty. */
export function formatBatchDate(value: string | null | undefined): string {
  const d = parseLocalDate(value)
  if (!d) return "—"
  return format(d, "dd MMM yyyy")
}

function startOfToday(): Date {
  const d = new Date()
  d.setHours(0, 0, 0, 0)
  return d
}

/** True when the date is set and within the next 90 days (expiry warning, §3.2/§6.3). */
export function isWithin90Days(value: string | null | undefined): boolean {
  const d = parseLocalDate(value)
  if (!d) return false
  const today = startOfToday()
  const in90 = new Date(today)
  in90.setDate(in90.getDate() + 90)
  return d >= today && d <= in90
}

/** True when the date is set and strictly in the past (passed retest, §6.3). */
export function isDatePast(value: string | null | undefined): boolean {
  const d = parseLocalDate(value)
  if (!d) return false
  return d < startOfToday()
}
