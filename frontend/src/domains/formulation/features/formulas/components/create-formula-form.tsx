// src/domains/formulation/features/formulas/components/create-formula-form.tsx
"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { Copy, Sparkles } from "lucide-react"
import type { ProjectSummary, TeamMember } from "@/domains/formulation/features/projects/types"
import type { Variant } from "@/domains/formulation/features/variants/types"
import { Button } from "@/shared/ui/button"
import { Combobox } from "@/shared/ui/combobox"
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import { RadioGroup, RadioGroupItem } from "@/shared/ui/radio-group"
import { cn } from "@/shared/lib/utils"
import { DuplicateSourceDialog } from "./duplicate-source-dialog"
import { InlineCreateVariantDialog } from "./inline-create-variant-dialog"
import { suggestFormulaCode } from "../api/formulas"
import { useFormulaCodeAvailability } from "../hooks/use-formula-code-availability"
import { useFormulaSearch } from "../hooks/use-formula-search"
import { buildCreateFormulaSchema } from "../lib/formula-schema"
import type {
  CreateFormulaInput,
  Formula,
  FormulaCreationSource,
  FormulaStatusRef,
  IndustrialSite,
} from "../types"

interface CreateFormulaFormProps {
  variants: Variant[]
  projects: ProjectSummary[]
  sites: IndustrialSite[]
  teamMembers: TeamMember[]
  /** The loaded status reference rows — passed to the duplicate-source picker. */
  statuses: readonly FormulaStatusRef[]
  defaultFormulatorId: string
  /**
   * Which Source option starts selected. Defaults to `duplicate-last` (§3.3).
   * A caller that already knows the selected Variant has no formula may pass
   * `"blank"` to start there directly; the form's own auto-switch (see the
   * effect below) reaches the same state for a variant the user picks in the
   * dialog, so the two compose rather than compete — with `"blank"` already
   * selected the auto-switch has nothing to do.
   */
  defaultSource?: FormulaCreationSource
  /** Set when opened from a formula detail page — the Variant is fixed (§3.1). */
  lockedVariantId: string | null
  onVariantCreated: (variant: Variant) => void
  /**
   * Resolves the server's message when creation was refused because the code is
   * already taken, so the form can render it on the `code` field; resolves null
   * on success. Every other failure throws.
   */
  onSubmit: (input: CreateFormulaInput) => Promise<string | null>
  onCancel: () => void
}

const LABEL_CLASS = "text-[11px] font-bold uppercase tracking-wide text-slate-500"

/** `hint` says what the option *does*. "Duplicate from last" carries none: its label
 *  is already exact, and its hint slot is used by the disabled-state message below. */
const SOURCE_OPTIONS: { value: FormulaCreationSource; label: string; hint?: string }[] = [
  { value: "duplicate-last", label: "Duplicate from last formula of this Variant" },
  { value: "blank", label: "Blank formula", hint: "Empty composition grid. Build the formula from scratch." },
  { value: "duplicate-other", label: "Duplicate from another formula", hint: "Search any formula across all projects and variants." },
]

export function CreateFormulaForm({
  variants, projects, sites, teamMembers, statuses, defaultFormulatorId,
  defaultSource = "duplicate-last", lockedVariantId, onVariantCreated, onSubmit, onCancel,
}: CreateFormulaFormProps) {
  const schema = React.useMemo(() => buildCreateFormulaSchema(), [])
  const codeManuallyEdited = React.useRef(false)
  /**
   * Set the moment the user picks a Source themselves. The auto-switch below
   * reads it so a deliberate choice is never overwritten — same guard shape as
   * `codeManuallyEdited`, and for the same reason.
   */
  const sourceManuallyChosen = React.useRef(false)
  const [pickerOpen, setPickerOpen] = React.useState(false)
  const [inlineVariantOpen, setInlineVariantOpen] = React.useState(false)
  const [submitting, setSubmitting] = React.useState(false)

  const form = useForm<CreateFormulaInput>({
    resolver: zodResolver(schema),
    defaultValues: {
      variantId: lockedVariantId ?? "",
      code: "",
      externalCode: "",
      name: "",
      industrialSiteId: "",
      formulatorId: defaultFormulatorId,
      versionReason: "",
      source: defaultSource,
      sourceFormulaId: null,
    },
  })

  const watchedVariantId = form.watch("variantId")
  const watchedSource = form.watch("source")
  const watchedSourceFormulaId = form.watch("sourceFormulaId")

  const variantsById = React.useMemo(() => new Map(variants.map((v) => [v.id, v])), [variants])
  const selectedVariant = watchedVariantId ? variantsById.get(watchedVariantId) ?? null : null

  /**
   * §3.1 asks the modal to select "Project and Variant". A Variant already
   * belongs to exactly one Project, so rather than a second field that could
   * disagree with it, the project name rides on each option's `description`:
   * the shared Combobox searches and renders that field, which makes the single
   * Variant field filterable by project.
   */
  const variantOptions = React.useMemo(() => {
    const projectNameById = new Map(projects.map((p) => [p.id, p.name]))
    return variants.map((v) => ({
      value: v.id,
      label: `${v.code} · ${v.name}`,
      description: projectNameById.get(v.projectId) ?? undefined,
    }))
  }, [variants, projects])

  /**
   * The most recently created formula of the selected variant (§3.2), fetched as
   * a one-row server query scoped to that variant — `createdDate,DESC` is the
   * endpoint's own default ordering, so "newest first, take one" needs no
   * client-side sort over a whole-table snapshot.
   */
  const { formulas: lastOfVariant, loading: lastOfVariantLoading } = useFormulaSearch({
    variantId: watchedVariantId || null,
    size: 1,
    enabled: !!watchedVariantId,
  })
  const lastFormulaOfVariant = watchedVariantId ? lastOfVariant[0] ?? null : null
  /**
   * Whether we KNOW this Variant has no formula, as opposed to not having asked
   * yet. `useFormulaSearch` starts at `[]` and debounces 300ms before its first
   * request, so `lastFormulaOfVariant === null` is also what an in-flight lookup
   * looks like — for a Variant that does have formulas just as much as for one
   * that does not. Anything that acts on "has no formula" must wait for the
   * answer; anything that merely disables a control may use the raw null.
   */
  const variantHasNoFormula =
    !!watchedVariantId && !lastOfVariantLoading && lastFormulaOfVariant === null

  /**
   * The picked duplication source. The picker hands back the whole `Formula`, so
   * it is held in local state rather than looked up in a loaded list — the form
   * never has every formula to look one up in.
   */
  const [pickedSourceFormula, setPickedSourceFormula] = React.useState<Formula | null>(null)

  // Keep the chosen source in step with `duplicate-last`, whose source is
  // resolved from the variant rather than picked.
  const displayedSourceFormula =
    watchedSource === "duplicate-last" ? lastFormulaOfVariant : pickedSourceFormula

  // Keep the code suggestion in step with the chosen variant, unless the user has
  // typed in the field. The suggestion is computed SERVER-SIDE against every
  // existing formula (`GET /v1/formulas/suggest-code`), so it is a fetch, not a
  // derivation — which is what this effect synchronises. The ref stops it
  // fighting manual input; `cancelled` stops a slow response from a
  // previously-selected variant overwriting a newer one.
  React.useEffect(() => {
    if (codeManuallyEdited.current) return
    if (!selectedVariant) {
      form.setValue("code", "", { shouldValidate: false })
      return
    }
    let cancelled = false
    // `suggestFormulaCode` never rejects — it resolves "" on any failure, which
    // simply leaves the field for the user to fill.
    void suggestFormulaCode(selectedVariant.id).then((code) => {
      if (!cancelled && !codeManuallyEdited.current) {
        form.setValue("code", code, { shouldValidate: false })
      }
    })
    return () => { cancelled = true }
  }, [selectedVariant, form])

  /**
   * Server-side, debounced uniqueness check on the typed code (§2.1). Global
   * uniqueness cannot be answered from anything this form has loaded, and the
   * server's comparison is case-insensitive — the same one `POST /v1/formulas`
   * makes, which is also the backstop when a code is taken between the check and
   * the save.
   */
  const watchedCode = form.watch("code")
  const codeAvailability = useFormulaCodeAvailability({ code: watchedCode })

  // `duplicate-last` resolves its source from the selected variant, so it has to
  // follow the variant selection.
  React.useEffect(() => {
    if (form.getValues("source") !== "duplicate-last") return
    form.setValue("sourceFormulaId", lastFormulaOfVariant?.id ?? null, { shouldValidate: false })
  }, [lastFormulaOfVariant, form])

  /**
   * Selecting a Variant with no formula strands the default `duplicate-last`:
   * the radio is disabled (so it cannot be changed) AND the schema rejects it,
   * so Create failed with an error anchored to a control the user cannot click.
   * Fall back to `blank` instead — there is nothing to duplicate, so no real
   * choice is being taken away, and the disabled option stays visible with its
   * "This Variant has no formula to duplicate yet." explanation.
   *
   * Only the auto-selected `duplicate-last` is replaced: `sourceManuallyChosen`
   * fences a deliberate pick (including `duplicate-other`, which IS valid for a
   * formula-less variant — it is how you start one from an existing recipe), and
   * the value check leaves `blank`/`duplicate-other` alone regardless.
   *
   * It gates on `variantHasNoFormula`, NOT on `lastFormulaOfVariant === null`.
   * Since MP-682 the lookup is an asynchronous, debounced server query, so a
   * null source is also what "we haven't asked yet" looks like — for a Variant
   * that HAS formulas just as much as for one that does not. Firing on the raw
   * null would switch every Variant to Blank during that window and silently
   * defeat §3.3's `duplicate-last` default.
   *
   * It does NOT switch back: a variant that HAS formulas keeps whatever is
   * selected, so the §3.3 `duplicate-last` default survives for those, and a
   * user who chose Blank and then moved to such a variant stays on Blank.
   */
  React.useEffect(() => {
    if (sourceManuallyChosen.current) return
    if (!variantHasNoFormula) return
    if (form.getValues("source") !== "duplicate-last") return
    form.setValue("source", "blank", { shouldValidate: false })
    form.setValue("sourceFormulaId", null, { shouldValidate: false })
  }, [variantHasNoFormula, form])

  const handleAutoCode = async () => {
    if (!selectedVariant) return
    codeManuallyEdited.current = false
    // Resolves "" rather than rejecting on any failure (see the api function), so
    // a failed suggestion clears the field back to "type it yourself" instead of
    // leaving a stale value the user did not choose.
    const code = await suggestFormulaCode(selectedVariant.id)
    form.setValue("code", code, { shouldValidate: true })
  }

  const handleSourceChange = (value: string) => {
    const source = value as FormulaCreationSource
    // The user's own pick — from here on the auto-switch above leaves Source alone.
    sourceManuallyChosen.current = true
    form.setValue("source", source, { shouldValidate: false })
    if (source === "blank") {
      setPickedSourceFormula(null)
      form.setValue("sourceFormulaId", null, { shouldValidate: false })
    }
    if (source === "duplicate-last") {
      setPickedSourceFormula(null)
      form.setValue("sourceFormulaId", lastFormulaOfVariant?.id ?? null, { shouldValidate: false })
    }
    if (source === "duplicate-other") {
      setPickedSourceFormula(null)
      form.setValue("sourceFormulaId", null, { shouldValidate: false })
      setPickerOpen(true)
    }
  }

  const handleSubmit = form.handleSubmit(async (values) => {
    setSubmitting(true)
    try {
      // The pre-submit availability check reserves nothing, so the server can
      // still refuse the code. Show that refusal on the field the user can fix,
      // and keep the dialog open with their input intact.
      const duplicateCodeMessage = await onSubmit(values)
      if (duplicateCodeMessage) {
        form.setError("code", { type: "server", message: duplicateCodeMessage })
      }
    } finally {
      setSubmitting(false)
    }
  })

  return (
    <Form {...form}>
      <form onSubmit={handleSubmit} className="space-y-4">
        {/* ── Source (§3.2) ── */}
        <FormField
          control={form.control}
          name="source"
          render={({ field }) => (
            <FormItem>
              <FormLabel className={LABEL_CLASS}>
                Source <span className="ml-1 text-red-500">*</span>
              </FormLabel>
              <RadioGroup value={field.value} onValueChange={handleSourceChange} className="gap-2">
                {SOURCE_OPTIONS.map((option) => {
                  const disabled = option.value === "duplicate-last" && !lastFormulaOfVariant
                  return (
                    <label
                      key={option.value}
                      className={cn(
                        "flex cursor-pointer items-start gap-2.5 rounded-md border border-slate-200 p-2.5",
                        field.value === option.value && "border-slate-400 bg-slate-50",
                        disabled && "cursor-not-allowed opacity-50",
                      )}
                    >
                      <RadioGroupItem value={option.value} disabled={disabled} className="mt-0.5" />
                      <span className="min-w-0">
                        <span className="block text-[13px] font-semibold text-slate-800">{option.label}</span>
                        {(() => {
                          const sub = disabled
                            ? selectedVariant
                              ? "This Variant has no formula to duplicate yet."
                              : "Select a Variant first."
                            : option.hint
                          return sub ? (
                            <span className="block text-[11.5px] text-slate-500">{sub}</span>
                          ) : null
                        })()}
                      </span>
                    </label>
                  )
                })}
              </RadioGroup>
              <FormMessage />
            </FormItem>
          )}
        />

        {watchedSource === "duplicate-other" ? (
          <FormField
            control={form.control}
            name="sourceFormulaId"
            render={() => (
              <FormItem>
                <div className="flex items-center gap-2 rounded-md border border-slate-200 bg-slate-50 px-3 py-2">
                  <Copy className="h-3.5 w-3.5 shrink-0 text-slate-500" />
                  <span className="min-w-0 flex-1 text-[12px] text-slate-700">
                    {displayedSourceFormula ? (
                      <span className="font-mono font-semibold">{displayedSourceFormula.code}</span>
                    ) : (
                      "No source formula chosen yet"
                    )}
                  </span>
                  <Button type="button" variant="outline" size="sm" onClick={() => setPickerOpen(true)}>
                    {displayedSourceFormula ? "Change…" : "Choose formula…"}
                  </Button>
                </div>
                <FormMessage />
              </FormItem>
            )}
          />
        ) : null}

        {/* ── Variant (§3.3) ── */}
        <FormField
          control={form.control}
          name="variantId"
          render={({ field }) => (
            <FormItem>
              <div className="flex items-center justify-between">
                <FormLabel className={LABEL_CLASS}>
                  Project · Variant <span className="ml-1 text-red-500">*</span>
                </FormLabel>
                {!lockedVariantId ? (
                  <Button
                    type="button"
                    variant="link"
                    size="sm"
                    className="h-auto p-0 text-[11.5px]"
                    onClick={() => setInlineVariantOpen(true)}
                  >
                    + Create new variant
                  </Button>
                ) : null}
              </div>
              <Combobox
                value={field.value}
                onValueChange={(v) => field.onChange(v)}
                className="w-full"
                placeholder="— select a Variant, searchable by Project —"
                searchPlaceholder="Search by project, variant code or name…"
                emptyText="No variants"
                disabled={!!lockedVariantId}
                options={variantOptions}
              />
              <FormMessage />
            </FormItem>
          )}
        />

        {/* ── Codes ── */}
        <div className="grid grid-cols-2 gap-3">
          <FormField
            control={form.control}
            name="code"
            render={({ field }) => (
              <FormItem>
                <FormLabel className={LABEL_CLASS}>
                  Formula Code <span className="ml-1 text-red-500">*</span>
                </FormLabel>
                <div className="relative">
                  <FormControl>
                    <Input
                      {...field}
                      onChange={(e) => { field.onChange(e); codeManuallyEdited.current = true }}
                      className="pr-16 font-mono text-[12px]"
                      placeholder="e.g. PRJ5234MA-1.04"
                    />
                  </FormControl>
                  <button
                    type="button"
                    onClick={handleAutoCode}
                    className="absolute right-1.5 top-1/2 -translate-y-1/2 inline-flex items-center gap-1 rounded bg-slate-100 px-2 py-1 text-[10.5px] font-semibold text-slate-700 hover:bg-slate-200"
                  >
                    <Sparkles className="h-3 w-3" /> Auto
                  </button>
                </div>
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

        {/* ── Site + formulator ── */}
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
                  options={sites.map((s) => ({ value: s.id, label: s.name, active: s.active }))}
                />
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

        {/* One line by definition — it is the "why does this version exist"
            explanation MP-687 renders as a version-history column, not the lab
            notebook. The notebook (`notes`) is not offered here: it accumulates
            over the formula's life and is written inline from the detail page. */}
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

        <div className="rounded-md border border-blue-200 bg-blue-50 px-3 py-2 text-[12px] text-blue-900">
          ℹ️ The new formula always starts in <strong>Development</strong>, whichever source is used,
          and the source formula is never modified. Its composition is entered in the composition grid.
        </div>

        <div className="flex justify-end gap-2 border-t border-slate-200 pt-3">
          <Button type="button" variant="outline" onClick={onCancel} disabled={submitting}>
            Cancel
          </Button>
          {/* A code the server has already reported as taken cannot succeed, so
              submitting is blocked rather than round-tripping a certain 409. */}
          <Button type="submit" disabled={submitting || codeAvailability === "taken"}>
            {submitting ? "Creating…" : "Create Formula"}
          </Button>
        </div>
      </form>

      <DuplicateSourceDialog
        open={pickerOpen}
        onOpenChange={setPickerOpen}
        variantsById={variantsById}
        statuses={statuses}
        onPick={(f) => {
          setPickedSourceFormula(f)
          form.setValue("sourceFormulaId", f.id, { shouldValidate: true })
        }}
      />
      <InlineCreateVariantDialog
        open={inlineVariantOpen}
        onOpenChange={setInlineVariantOpen}
        projects={projects}
        existingVariants={variants}
        onCreated={(variant) => {
          onVariantCreated(variant)
          codeManuallyEdited.current = false
          form.setValue("variantId", variant.id, { shouldValidate: true })
        }}
      />
    </Form>
  )
}
