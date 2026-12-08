// src/domains/formulation/features/formulas/description/components/screening/screening-summary.tsx
"use client"

import * as React from "react"
import { cn } from "@/shared/lib/utils"
import type { AlertSummary, AlertVerdict } from "../../../lib/screening-verdict"

/** The verdict's colour, shared with the column headers' pills. */
const VERDICT_TEXT: Record<AlertVerdict, string> = {
  RED: "text-red-700",
  ORANGE: "text-amber-700",
  GREEN: "text-emerald-700",
}

interface ScreeningSummaryProps {
  alertName: string
  summary: AlertSummary
}

/**
 * AC8's sentence — "Palm oil: 2 red, 1 to check, 2 not entered out of 9 raw
 * materials" — in the verdict's colour.
 *
 * RENDERED ONLY WHEN EXACTLY ONE ALERT IS SELECTED; the caller decides that, so
 * this component always has one alert to name. The reason is AC7's: there is no
 * verdict across several alerts, so there is no sentence across several either —
 * summing two alerts' reds would produce a figure about nothing.
 */
export function ScreeningSummary({ alertName, summary }: ScreeningSummaryProps) {
  const materials = summary.total === 1 ? "raw material" : "raw materials"
  return (
    <p className={cn("text-[13px] font-medium", VERDICT_TEXT[summary.verdict])}>
      {alertName}: {summary.red} red, {summary.toCheck} to check, {summary.notEntered} not
      entered out of {summary.total} {materials}
    </p>
  )
}
