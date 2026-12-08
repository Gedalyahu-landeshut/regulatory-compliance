"use client"

import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"

interface Props {
  /** "" = no colour; else a 6-digit hex. */
  value: string
  onChange: (value: string) => void
}

/**
 * Dumb, controlled colour picker for the edit form: a native colour input
 * (picker + live swatch), a hex text input, and a Clear button. Validation and
 * error display stay in the edit form (zod schema); this only reads/writes the
 * hex string. Native `<input type="color">` is used because shadcn/ui has no
 * colour-picker primitive.
 */
export function ColourField({ value, onChange }: Props) {
  return (
    <div className="flex items-center gap-2">
      <input
        type="color"
        aria-label="Pick colour"
        // Native colour inputs cannot be empty; show a neutral swatch for display
        // only when unset — the model stays "" until the user picks.
        value={value || "#000000"}
        onChange={(e) => onChange(e.target.value.toLowerCase())}
        className="h-9 w-10 shrink-0 cursor-pointer rounded-md border border-slate-200 bg-white p-1"
      />
      <Input
        value={value}
        // lower-case to match the native picker + the "stored lower-case" contract
        onChange={(e) => onChange(e.target.value.toLowerCase())}
        placeholder="#1A1A1A"
        className="font-mono text-[12px]"
      />
      {value ? (
        <Button
          type="button"
          variant="ghost"
          size="sm"
          onClick={() => onChange("")}
          className="shrink-0 text-slate-500"
        >
          Clear
        </Button>
      ) : null}
    </div>
  )
}
