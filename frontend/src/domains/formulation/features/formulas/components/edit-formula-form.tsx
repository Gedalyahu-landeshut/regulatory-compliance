// src/domains/formulation/features/formulas/components/edit-formula-form.tsx
"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import type { TeamMember } from "@/domains/formulation/features/projects/types"
import { Button } from "@/shared/ui/button"
import { Combobox } from "@/shared/ui/combobox"
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import { Switch } from "@/shared/ui/switch"
import { useFormulaCodeAvailability } from "../hooks/use-formula-code-availability"
import { buildEditFormulaSchema } from "../lib/formula-schema"
import type { Formula, IndustrialSite, UpdateFormulaInput } from "../types"

interface EditFormulaFormProps {
  formula: Formula
  sites: IndustrialSite[]
  teamMembers: TeamMember[]
  /** Composition locked (§4.4) — the Industrial Site cannot be changed (§2.1). */
  locked: boolean
  /**
   * Resolves the server's message when the write was refused because of the
   * `code` field, so the form can render it there; resolves null otherwise (a
   * success, or a refusal already reported on another field as a toast).
   */
  onSubmit: (input: UpdateFormulaInput) => Promise<string | null>
  onCancel: () => void
}

const LABEL_CLASS = "text-[11px] font-bold uppercase tracking-wide text-slate-500"

/** The seven §6.2-audited attributes edited here; the eighth (`notes`, the lab
 *  notebook) is edited inline from the detail page and passed through untouched. */
export function EditFormulaForm({
  formula, sites, teamMembers, locked, onSubmit, onCancel,
}: EditFormulaFormProps) {
  const schema = React.useMemo(() => buildEditFormulaSchema(), [])
  const [submitting, setSubmitting] = React.useState(false)

  const form = useForm<UpdateFormulaInput>({
    resolver: zodResolver(schema),
    defaultValues: {
      code: formula.code,
      externalCode: formula.externalCode,
      name: formula.name,
      industrialSiteId: formula.industrialSiteId,
      formulatorId: formula.formulatorId,
      versionReason: formula.versionReason,
      // Not rendered by this dialog — it belongs to the Notes card. Seeded with
      // the current value so submitting the dialog resubmits the notebook
      // unchanged rather than clearing it.
      notes: formula.notes,
      isPremix: formula.isPremix,
    },
  })

  /**
   * Server-side, debounced uniqueness check on the typed code (§2.1). The
   * formula's OWN code is excluded — typing it back is not a conflict with
   * itself, though the server would rightly report it as taken.
   */
  const watchedCode = form.watch("code")
  const codeAvailability = useFormulaCodeAvailability({
    code: watchedCode,
    ownCode: formula.code,
  })

  const handleSubmit = form.handleSubmit(async (values) => {
    setSubmitting(true)
    try {
      // The pre-submit availability check reserves nothing, so the server can
      // still refuse the code. Show that refusal on the field the user can fix,
      // and keep the dialog open with their edits intact.
      const codeErrorMessage = await onSubmit(values)
      if (codeErrorMessage) {
        form.setError("code", { type: "server", message: codeErrorMessage })
      }
    } finally {
      setSubmitting(false)
    }
  })

  return (
    <Form {...form}>
      <form onSubmit={handleSubmit} className="space-y-4">
        <div className="grid grid-cols-2 gap-3">
          <FormField
            control={form.control}
            name="code"
            render={({ field }) => (
              <FormItem>
                <FormLabel className={LABEL_CLASS}>
                  Formula Code <span className="ml-1 text-red-500">*</span>
                </FormLabel>
                <FormControl>
                  <Input {...field} className="font-mono text-[12px]" />
                </FormControl>
                {/* The server's verdict on the typed code. Rendered only when the
                    field has no format error of its own, so one message shows at
                    a time and the actionable one wins. */}
                {!form.formState.errors.code && codeAvailability === "taken" ? (
                  <p className="text-[11px] font-medium leading-snug text-red-600">
                    This formula code is already in use.
                  </p>
                ) : null}
                {!form.formState.errors.code && codeAvailability === "checking" ? (
                  <p className="text-[11px] leading-snug text-slate-500">Checking availability…</p>
                ) : null}
                <FormMessage />
              </FormItem>
            )}
          />
          <FormField
            control={form.control}
            name="externalCode"
            render={({ field }) => (
              <FormItem>
                <FormLabel className={LABEL_CLASS}>
                  External Code <span className="ml-1 font-normal text-slate-400">(optional)</span>
                </FormLabel>
                <FormControl>
                  <Input {...field} className="font-mono text-[12px]" placeholder="ERP code" />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />
        </div>

        <FormField
          control={form.control}
          name="name"
          render={({ field }) => (
            <FormItem>
              <FormLabel className={LABEL_CLASS}>
                Formula Name <span className="ml-1 font-normal text-slate-400">(optional)</span>
              </FormLabel>
              <FormControl>
                <Input {...field} placeholder="e.g. Volume boost v4" />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <div className="grid grid-cols-2 gap-3">
          <FormField
            control={form.control}
            name="industrialSiteId"
            render={({ field }) => (
              <FormItem>
                <FormLabel className={LABEL_CLASS}>
                  Industrial Site <span className="ml-1 text-red-500">*</span>
                </FormLabel>
                <Combobox
                  value={field.value}
                  onValueChange={(v) => field.onChange(v)}
                  className="w-full"
                  placeholder="— select a site —"
                  emptyText="No sites"
                  disabled={locked}
                  options={sites.map((s) => ({ value: s.id, label: s.name, active: s.active }))}
                />
                {/* §2.1: the site may only change on an unlocked formula — it
                    determines which site-specific raw material codes and prices
                    the composition uses. The api layer refuses the change too. */}
                {locked ? (
                  <p className="text-[11px] leading-snug text-slate-500">
                    Fixed while the composition is locked: the site determines the raw material
                    codes and prices of this composition. Unlock the composition to change it.
                  </p>
                ) : null}
                <FormMessage />
              </FormItem>
            )}
          />
          <FormField
            control={form.control}
            name="formulatorId"
            render={({ field }) => (
              <FormItem>
                <FormLabel className={LABEL_CLASS}>
                  Formulator <span className="ml-1 text-red-500">*</span>
                </FormLabel>
                <Combobox
                  value={field.value}
                  onValueChange={(v) => field.onChange(v)}
                  className="w-full"
                  placeholder="— select a formulator —"
                  emptyText="No users"
                  options={teamMembers.map((m) => ({ value: m.id, label: m.name }))}
                />
                <FormMessage />
              </FormItem>
            )}
          />
        </div>

        {/* The lab notebook (`notes`) is deliberately NOT in this dialog: writing
            an observation must not cost opening a modal and saving every
            attribute. It is edited inline from the detail page's Notes card, and
            carried through this form untouched (see `defaultValues`). */}
        <FormField
          control={form.control}
          name="versionReason"
          render={({ field }) => (
            <FormItem>
              <FormLabel className={LABEL_CLASS}>
                Reason for this version{" "}
                <span className="ml-1 font-normal text-slate-400">(optional)</span>
              </FormLabel>
              <FormControl>
                <Input
                  {...field}
                  maxLength={255}
                  placeholder="e.g. Reduced fragrance after the stability run"
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="isPremix"
          render={({ field }) => (
            <FormItem>
              <div className="flex items-center justify-between rounded-md border border-slate-200 px-3 py-2.5">
                <div className="min-w-0">
                  <FormLabel className={LABEL_CLASS}>Pre-mix</FormLabel>
                  <p className="mt-0.5 text-[11.5px] text-slate-500">
                    Can be used as an ingredient in other formulas.
                  </p>
                </div>
                <FormControl>
                  <Switch checked={field.value} onCheckedChange={field.onChange} />
                </FormControl>
              </div>
              <FormMessage />
            </FormItem>
          )}
        />

        <div className="flex justify-end gap-2 border-t border-slate-200 pt-3">
          <Button type="button" variant="outline" onClick={onCancel} disabled={submitting}>
            Cancel
          </Button>
          {/* A code the server has already reported as taken cannot succeed, so
              submitting is blocked rather than round-tripping a certain 409. */}
          <Button type="submit" disabled={submitting || codeAvailability === "taken"}>
            {submitting ? "Saving…" : "Save changes"}
          </Button>
        </div>
      </form>
    </Form>
  )
}
