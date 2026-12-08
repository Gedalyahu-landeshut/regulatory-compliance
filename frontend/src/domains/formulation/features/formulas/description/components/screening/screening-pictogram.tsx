// src/domains/formulation/features/formulas/description/components/screening/screening-pictogram.tsx
"use client"

import * as React from "react"
import { CircleAlert, CircleHelp, Minus, Smile } from "lucide-react"
import { format, parseISO } from "date-fns"
import { Tooltip, TooltipContent, TooltipTrigger } from "@/shared/ui/tooltip"
import { cn } from "@/shared/lib/utils"
import type { ScreeningCellStatus } from "../../../types/screening"

/**
 * What one cell of the matrix says in words — for the tooltip and the
 * accessible label, never on screen (AC6 asks for a pictogram "with no word").
 */
const STATUS_LABEL: Record<ScreeningCellStatus, string> = {
  GREEN: "OK",
  RED: "Alert",
  QUESTION: "To check",
  NA: "Not applicable",
  NOT_ENTERED: "Not entered",
}

interface ScreeningPictogramProps {
  status: ScreeningCellStatus
  /** The alert this cell belongs to — read out, not drawn. */
  alertName: string
  /** The raw material this cell belongs to — read out, not drawn. */
  rawMaterialName: string
  /** The warning's notes, or `""`. */
  notes: string
  /**
   * The warning's last update, ISO. Null when nothing was entered, and also for
   * an entered warning that has no audit date.
   */
  lastUpdatedAt: string | null
}

/**
 * One cell of the raw materials × alerts matrix: a pictogram and nothing else
 * (AC6).
 *
 * A NEW COMPONENT RATHER THAN THE RAW-MATERIAL PAGE'S HELPER, deliberately.
 * `warnings-table.tsx`'s `getPictogramDisplay` prints a WORD beside its emoji
 * ("🟢 OK"), which a 6-column matrix has no room for and which AC6 rules out,
 * and it has no fifth state — on that page a warning row always has a status,
 * while here most pairs have none. Nothing on the raw-material page is changed.
 *
 * `NOT_ENTERED` IS DRAWN AS A DASHED OUTLINE, which is the one thing about this
 * component that must not be "tidied up". "Not entered" is not "to check"
 * (nobody has looked vs someone recorded a doubt) and not "OK" — AC7 counts it
 * as orange precisely so an unassessed material cannot make a formula green —
 * so it shares QUESTION's colour while differing in SHAPE: a dashed ring, which
 * reads as "nothing here" where the solid question mark reads as "a question
 * was raised". Colour alone would make the two indistinguishable to a reader
 * who cannot separate those ambers.
 */
export function ScreeningPictogram({
  status,
  alertName,
  rawMaterialName,
  notes,
  lastUpdatedAt,
}: ScreeningPictogramProps) {
  const label = `${alertName} for ${rawMaterialName}: ${STATUS_LABEL[status]}`

  return (
    <Tooltip>
      <TooltipTrigger asChild>
        {/*
          A focusable SPAN, not a Button: the cell triggers nothing and must not
          promise that it does (alerts are edited on the raw material's own page,
          never here — AC1). It is still in the tab order, because the tooltip
          carries the notes and the date, and hover is not the only way a
          formulator reads a table.
        */}
        <span
          tabIndex={0}
          role="img"
          aria-label={label}
          className="inline-flex size-6 items-center justify-center rounded outline-none focus-visible:ring-[3px] focus-visible:ring-ring/50"
        >
          <ScreeningPictogramGlyph status={status} />
        </span>
      </TooltipTrigger>
      <TooltipContent side="top" className="max-w-64">
        <p className="font-medium">{STATUS_LABEL[status]}</p>
        <p className="mt-0.5 opacity-90">
          {notes.trim().length > 0 ? notes : "No notes"}
        </p>
        <p className="mt-0.5 opacity-75">
          {status === "NOT_ENTERED"
            ? "Never entered"
            : lastUpdatedAt === null
              ? "Last update unknown"
              : `Last updated ${formatUpdated(lastUpdatedAt)}`}
        </p>
      </TooltipContent>
    </Tooltip>
  )
}

/** The five glyphs. Separated out so the trigger above stays readable. */
function ScreeningPictogramGlyph({ status }: { status: ScreeningCellStatus }) {
  switch (status) {
    case "GREEN":
      return <Smile className="size-4 text-emerald-600" aria-hidden />
    case "RED":
      return <CircleAlert className="size-4 text-red-600" aria-hidden />
    case "QUESTION":
      return <CircleHelp className="size-4 text-amber-600" aria-hidden />
    case "NA":
      // The one glyph that IS a word, because AC6 names it: `NA` = a green
      // "N/A". It is a recorded decision ("this alert does not apply"), which is
      // why it is green rather than neutral.
      return (
        <span className="text-[10px] font-semibold tracking-tight text-emerald-700" aria-hidden>
          N/A
        </span>
      )
    case "NOT_ENTERED":
      return (
        <span
          className={cn(
            "inline-flex size-4 items-center justify-center rounded-full",
            "border border-dashed border-amber-500 text-amber-600",
          )}
          aria-hidden
        >
          <Minus className="size-2.5" />
        </span>
      )
  }
}

/**
 * The date as the tooltip shows it.
 *
 * A served date that cannot be parsed is shown as it arrived rather than as
 * "Invalid Date": the point of the line is the audit trail, and the raw value
 * is more use than a parser's complaint.
 */
function formatUpdated(value: string): string {
  const parsed = parseISO(value)
  return Number.isNaN(parsed.getTime()) ? value : format(parsed, "d MMM yyyy")
}
