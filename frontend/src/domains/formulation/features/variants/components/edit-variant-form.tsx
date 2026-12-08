"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { AlertCircle } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { Textarea } from "@/shared/ui/textarea"
import {
  Form, FormControl, FormField, FormItem, FormLabel, FormMessage,
} from "@/shared/ui/form"
import { ColourField } from "./colour-field"
import { buildEditVariantSchema } from "../lib/variant-schema"
import type { UpdateVariantInput, Variant } from "../types"

interface Props {
  variant: Variant
  existing: readonly Variant[]
  onSubmit: (input: UpdateVariantInput) => Promise<void>
  onCancel: () => void
}

const LABEL_CLASS = "text-[11px] font-bold uppercase tracking-wide text-slate-500"

export function EditVariantForm({ variant, existing, onSubmit, onCancel }: Props) {
  const schema = React.useMemo(
    () => buildEditVariantSchema(existing, variant.id, variant.projectId),
    [existing, variant.id, variant.projectId],
  )
  const form = useForm<UpdateVariantInput>({
    resolver: zodResolver(schema),
    defaultValues: {
      name: variant.name,
      code: variant.code,
      description: variant.description,
      shade: variant.shade,
      colourHex: variant.colourHex,
      texture: variant.texture,
      fragrance: variant.fragrance,
    },
  })
  const [submitting, setSubmitting] = React.useState(false)
  const watchedCode = form.watch("code")
  const codeChanged = watchedCode !== variant.code
  const cascadeWarning = codeChanged && variant.totalFormulas > 0

  const handleSubmit = form.handleSubmit(async (values) => {
    setSubmitting(true)
    try { await onSubmit(values) } finally { setSubmitting(false) }
  })

  return (
    <Form {...form}>
      <form onSubmit={handleSubmit} className="space-y-4">
        <div className="grid grid-cols-2 gap-3">
          <FormField
            control={form.control}
            name="name"
            render={({ field }) => (
              <FormItem>
                <FormLabel className={LABEL_CLASS}>Variant Name</FormLabel>
                <FormControl>
                  <Input {...field} />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />
          <FormField
            control={form.control}
            name="code"
            render={({ field }) => (
              <FormItem>
                <FormLabel className={LABEL_CLASS}>Variant Code</FormLabel>
                <FormControl>
                  <Input {...field} className="font-mono text-[12px]" />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />
        </div>

        {cascadeWarning ? (
          <div className="flex items-start gap-2 rounded-md border border-amber-300 bg-amber-50 px-3 py-2 text-[12px] text-amber-900">
            <AlertCircle className="mt-0.5 h-3.5 w-3.5 flex-shrink-0" />
            <span>
              This Variant has existing Formulas. Changing the Variant Code will not
              update Formula codes.
            </span>
          </div>
        ) : null}

        <FormField
          control={form.control}
          name="description"
          render={({ field }) => (
            <FormItem>
              <FormLabel className={LABEL_CLASS}>Description</FormLabel>
              <FormControl>
                <Textarea rows={3} {...field} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <div className="grid grid-cols-2 gap-3">
          <FormField
            control={form.control}
            name="shade"
            render={({ field }) => (
              <FormItem>
                <FormLabel className={LABEL_CLASS}>Shade / Colour</FormLabel>
                <FormControl>
                  <Input {...field} />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />
          <FormField
            control={form.control}
            name="texture"
            render={({ field }) => (
              <FormItem>
                <FormLabel className={LABEL_CLASS}>Texture</FormLabel>
                <FormControl>
                  <Input {...field} />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />
        </div>

        {/* Colour picker for Shade / Colour (MP-631) — its own full-width row so it
            doesn't stack unevenly inside the Shade/Colour grid cell above and throw
            off alignment with the Texture field beside it. */}
        <FormField
          control={form.control}
          name="colourHex"
          render={({ field }) => (
            <FormItem>
              <FormLabel className={LABEL_CLASS}>Colour Swatch</FormLabel>
              <FormControl>
                <ColourField value={field.value} onChange={field.onChange} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="fragrance"
          render={({ field }) => (
            <FormItem>
              <FormLabel className={LABEL_CLASS}>Fragrance</FormLabel>
              <FormControl>
                <Input {...field} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <div className="flex justify-end gap-2 border-t border-slate-200 pt-3">
          <Button type="button" variant="outline" onClick={onCancel} disabled={submitting}>Cancel</Button>
          <Button type="submit" disabled={submitting}>{submitting ? "Saving…" : "Save"}</Button>
        </div>
      </form>
    </Form>
  )
}
