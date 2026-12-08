// src/domains/formulation/features/formulas/lib/screening-verdict.ts
//
// The verdict of one alert over the screened raw materials (MP-727, AC7), and
// the counts behind the single-alert sentence (AC8).
//
// PURE FUNCTIONS ONLY, kept out of the components because the later
// Compliance ticket reads the same verdict. Unlike the row aggregation, which
// the screening endpoint applies server-side, this rule runs on the client over
// the served rows and warnings.
//
// THERE IS NO VERDICT ACROSS SEVERAL ALERTS, deliberately and by product
// decision (MP-727, "Points to discuss"): a formula that is red on palm oil and
// green on GMO has no single colour, and inventing one would say something the
// data does not support. Hence a function that takes the statuses of ONE alert
// and nothing wider.

import type { ScreeningCellStatus } from "../types/screening"

export type AlertVerdict = "RED" | "ORANGE" | "GREEN"

/**
 * One alert's verdict over every screened raw material (AC7):
 * - **red** if at least one material is RED;
 * - otherwise **orange** if at least one is QUESTION or has nothing entered;
 * - otherwise **green**.
 *
 * TWO CONSEQUENCES WORTH STATING, because both are easy to get wrong:
 * - `NOT_ENTERED` counts as ORANGE. "Not entered" is not "OK" (MP-727): a raw
 *   material nobody has assessed for palm oil cannot make the formula green.
 * - `NA` counts as GREEN. The status means the alert does not apply to that
 *   material — someone looked and recorded that — so it is settled, not pending.
 *
 * An alert no material has any status for is therefore ORANGE, and an alert over
 * an empty formula is GREEN (there is nothing to object to).
 */
export function alertVerdict(statuses: readonly ScreeningCellStatus[]): AlertVerdict {
  let orange = false
  for (const status of statuses) {
    if (status === "RED") return "RED"
    if (status === "QUESTION" || status === "NOT_ENTERED") orange = true
  }
  return orange ? "ORANGE" : "GREEN"
}

export interface AlertSummary {
  /** Materials whose status is RED. */
  red: number
  /** Materials to check — QUESTION only; "not entered" is counted separately. */
  toCheck: number
  /** Materials with no status entered for this alert. */
  notEntered: number
  /** Materials screened, i.e. every row of the table. */
  total: number
  /** The same verdict `alertVerdict` returns, so the sentence can take its colour. */
  verdict: AlertVerdict
}

/**
 * The counts behind AC8's sentence — "Palm oil: 2 red, 1 to check, 2 not entered
 * out of 9 raw materials" — together with the verdict that colours it.
 *
 * `toCheck` and `notEntered` are kept apart even though AC7 folds both into
 * orange: the sentence names them separately, and they are different jobs for
 * the formulator ("someone flagged a doubt" vs "nobody has looked").
 */
export function summariseAlert(statuses: readonly ScreeningCellStatus[]): AlertSummary {
  let red = 0
  let toCheck = 0
  let notEntered = 0
  for (const status of statuses) {
    if (status === "RED") red += 1
    else if (status === "QUESTION") toCheck += 1
    else if (status === "NOT_ENTERED") notEntered += 1
  }
  return {
    red,
    toCheck,
    notEntered,
    total: statuses.length,
    verdict: alertVerdict(statuses),
  }
}
