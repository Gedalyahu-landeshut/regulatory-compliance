"use client"

import { Pencil } from "lucide-react"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { ColourSwatch } from "../../../components/colour-swatch"
import type { Variant } from "../../../types"

interface Props {
  variant: Variant
  onEdit: () => void
}

export function VariantAttributesCard({ variant, onEdit }: Props) {
  return (
    <Card className="border-slate-200 bg-white">
      <CardHeader className="flex flex-row items-center justify-between">
        <CardTitle className="text-base">Variant attributes</CardTitle>
        <Button variant="ghost" size="sm" onClick={onEdit} className="gap-1.5">
          <Pencil className="h-3.5 w-3.5" /> Edit
        </Button>
      </CardHeader>
      <CardContent className="space-y-3">
        <Field label="Description">
          {variant.description
            ? <p className="text-slate-700">{variant.description}</p>
            : <span className="text-slate-400">—</span>}
        </Field>
        <Field label="Shade / Colour">
          {variant.shade || variant.colourHex ? (
            <div className="flex items-center gap-2">
              <ColourSwatch colourHex={variant.colourHex} />
              <span className="text-slate-700">{variant.shade || variant.colourHex}</span>
            </div>
          ) : <span className="text-slate-400">—</span>}
        </Field>
        <Field label="Texture">
          {variant.texture ? (
            <div className="flex flex-wrap gap-1.5">
              {variant.texture.split(/[·,]/).map((s) => s.trim()).filter(Boolean).map((chip) => (
                <span key={chip} className="inline-flex rounded-full bg-slate-100 px-2 py-0.5 text-[11.5px] font-medium text-slate-700">
                  {chip}
                </span>
              ))}
            </div>
          ) : <span className="text-slate-400">—</span>}
        </Field>
        <Field label="Fragrance">
          {variant.fragrance
            ? <span className="text-slate-700">{variant.fragrance}</span>
            : <span className="text-slate-400">—</span>}
        </Field>
      </CardContent>
    </Card>
  )
}

function Field({ label, children }: { label: string; children: React.ReactNode }) {
  return (
    <div>
      <div className="text-[10.5px] font-bold uppercase tracking-wider text-slate-400">{label}</div>
      <div className="mt-0.5 text-[13px]">{children}</div>
    </div>
  )
}
