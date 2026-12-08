"use client"

import { cn } from "@/shared/lib/utils"

interface Props {
  /** 6-digit hex like "#1a1a1a"; "" (or falsy) renders nothing. */
  colourHex: string
  className?: string
}

/**
 * Small decorative colour chip shown next to a Variant's Shade / Colour text.
 * Returns null when there is no colour, so callers can render it unconditionally.
 * The adjacent shade/hex text carries the meaning — the swatch is aria-hidden.
 */
export function ColourSwatch({ colourHex, className }: Props) {
  if (!colourHex) return null
  return (
    <span
      aria-hidden
      title={colourHex}
      className={cn(
        "inline-block h-3.5 w-3.5 shrink-0 rounded-sm border border-slate-300",
        className,
      )}
      style={{ backgroundColor: colourHex }}
    />
  )
}
