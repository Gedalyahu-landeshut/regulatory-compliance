// src/domains/formulation/features/formulas/description/components/composition/formula-panel.tsx
"use client"

import * as React from "react"
import Link from "next/link"
import { ExternalLink, X } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card } from "@/shared/ui/card"
import { Skeleton } from "@/shared/ui/skeleton"
import { cn } from "@/shared/lib/utils"
import { FormulaPanelComposition } from "./formula-panel-composition"
// The ONE import from the other panel, and it is deliberately not its shell: the
// exit duration both panels animate for, as the style that carries it. §4.3's
// "copied rather than shared" is about the chrome, not about a figure that has
// to be the same number in two places and in `CompositionTab`'s deadline.
import { PANEL_EXIT_DURATION_STYLE } from "./raw-material-panel"
import { useFormulaPanelFormula } from "../../hooks/use-formula-panel"
import { FormulaStatusBadge } from "../../../components/formula-status-badge"
import { formulaHref } from "../../../lib/formula-routes"
import type { FormulaStatusRef, SelectedFormula } from "../../../types"

/**
 * The panel's DOM id, which every AC14 trigger points at with `aria-controls`
 * while the panel is open.
 *
 * ONE ID FOR ONE SLOT, beside `RAW_MATERIAL_PANEL_ID`: a raw material and a
 * formula can never be shown at the same time
 * (`CompositionSidePanelSelection` is a union), so the two ids can never both be
 * in the document.
 */
export const FORMULA_PANEL_ID = "composition-formula-panel"

interface FormulaSidePanelProps {
  /**
   * The identity the trigger handed up. Three of its five fields may be `""` —
   * see `SelectedFormula` — and the read below is what fills them.
   */
  formula: SelectedFormula
  /** The loaded status rows: the status pill's label and its admin-set colour. */
  statuses: readonly FormulaStatusRef[]
  /**
   * The grid's pre-mix tree invalidation counter (`premixTreeRefreshes`).
   *
   * THE PANEL SUBSCRIBES TO THE SAME SIGNAL THE GRID DOES, and it has to: the
   * round trip that signal exists for is this panel's own "Open full page" link.
   * Both reads below take it, so coming back from editing this pre-mix in the
   * other tab leaves the panel body and the line it was opened from agreeing on
   * that pre-mix's composition and total.
   */
  refreshes: number
  /**
   * True once the selection has been dropped and this panel is only still
   * mounted to play its exit. Its wrapper renders it inert for that window —
   * see `CompositionTab`.
   */
  exiting: boolean
  /**
   * Reports that the exit animation has finished so the owner can unmount this
   * panel. NEVER relied on alone: the owner also runs the exit deadline, for the
   * reason `RAW_MATERIAL_PANEL_EXIT_TIMEOUT_MS` documents.
   */
  onExited: () => void
  /** Closes the panel: the X button, and Escape while focus is inside it. */
  onClose: () => void
}

/**
 * A FORMULA named by a code somewhere on this page, shown READ-ONLY beside the
 * grid (MP-691 AC14).
 *
 * Three triggers open it, and they are the three places a formula page names
 * another formula: the §4.5 pre-mix impact alert's daughter codes (on the page
 * and inside the unlock dialog), the pre-mix code on a composition line, and a
 * nested pre-mix's NAME in the (+) detail, down to the fifth level — the name
 * and not the code, because those rows have never carried a code chip and a
 * `PremixIngredientNode` holds no code to render one from.
 *
 * IT CARRIES NO EDITABLE CONTROL OF ANY KIND. Its only two buttons are its own
 * close button and "Open full page" — which is where editing happens, in a NEW
 * TAB, so the formula being worked on is never lost to a detour.
 *
 * IT IS NOT THE RAW-MATERIAL PANEL WITH ANOTHER ID, AND IT HAS NO TAB NAV. That
 * panel's three sections are the raw-materials domain's own components, each
 * keyed on a `rawMaterialId`, which a formula does not have; and a formula has
 * exactly ONE section worth showing here — its own composition — so a nav
 * between one destination would be chrome for nothing.
 *
 * THE SHELL IS THE RAW-MATERIAL PANEL'S, COPIED RATHER THAN SHARED: the same
 * `Card` with its own `gap`/`py` cleared, the same symmetric enter/exit
 * animation behind `motion-safe:`, the same `xl:` right-edge drawer treatment,
 * the same Escape guard for fields and the same `animationend` target check. One
 * `exiting` flag and one deadline therefore drive EITHER panel identically from
 * `CompositionTab`. Copied and not extracted because the two bodies have nothing
 * in common: sharing the chrome would mean a third component whose only job is
 * to own four class strings.
 *
 * THE HEADER RENDERS BEFORE ITS READ RESOLVES. `formula` is what the trigger
 * already held, so the name — and, from a line or the alert, the code — is on
 * screen immediately; `useFormulaPanelFormula` then supplies what the trigger
 * could not know: the status, the industrial site, and the code for a nested
 * node. A formula that no longer resolves keeps the identity's header and says
 * so plainly, with NO TOAST: it is "not there any more", not a failure of this
 * page.
 */
export function FormulaSidePanel({
  formula, statuses, refreshes, exiting, onExited, onClose,
}: FormulaSidePanelProps) {
  const { formula: loaded, loading, error } = useFormulaPanelFormula(formula.id, refreshes)

  // THE IDENTITY IS THE FALLBACK, THE READ IS THE AUTHORITY — one `||` per field
  // rather than a branch on `loaded`, because `""` is exactly what "the trigger
  // did not know this" looks like and the read fills precisely those gaps.
  const name = loaded?.name || formula.name
  const code = loaded?.code || formula.code
  const status = loaded?.status || formula.status
  const siteName = loaded?.industrialSiteName || formula.industrialSiteName
  /** False while the read is in flight: no claim about the formula is made early. */
  const isPremix = loaded?.isPremix === true
  /** Loaded, no error, and nothing came back: a 404, i.e. "not there any more". */
  const unresolved = !loading && error === null && loaded === null

  /**
   * Escape closes the panel while focus is anywhere inside it.
   *
   * The guard is the raw-material panel's, for the same two reasons: an Escape
   * raised inside a FIELD belongs to that field, and anything portalled (a
   * dialog or popover) never bubbles through this subtree at all. This panel has
   * no field of its own today — the guard stays because the rule is about where
   * the keystroke came from, not about what this panel happens to render now.
   */
  const handleKeyDown = (event: React.KeyboardEvent<HTMLDivElement>) => {
    if (event.key !== "Escape") return
    const target = event.target
    if (target instanceof HTMLInputElement || target instanceof HTMLTextAreaElement) return
    event.stopPropagation()
    onClose()
  }

  /**
   * The exit animation has finished, so the owner can drop this panel.
   *
   * `animationend` BUBBLES, and this subtree animates in its own right — the
   * body's skeletons pulse while the composition loads. Only the animation on
   * THIS node is the drawer leaving, so anything raised by a descendant is
   * ignored; without the check the panel would vanish the first time a skeleton
   * finished a pulse.
   */
  const handleAnimationEnd = (event: React.AnimationEvent<HTMLDivElement>) => {
    if (event.target !== event.currentTarget) return
    onExited()
  }

  return (
    <Card
      id={FORMULA_PANEL_ID}
      role="region"
      aria-label={`Formula ${code || name}`}
      onKeyDown={handleKeyDown}
      // Only while leaving: the enter animation ends too, and nothing is waiting
      // for it.
      onAnimationEnd={exiting ? handleAnimationEnd : undefined}
      // THE EXIT'S DURATION COMES FROM THE SAME CONSTANT THE OTHER PANEL USES
      // and from the same style object — `RAW_MATERIAL_PANEL_EXIT_MS`, which is
      // also what `CompositionTab`'s exit deadline is measured against. This file
      // used to carry its own arbitrary `duration-[…]` class, which is how the
      // figure came to exist in two files with nothing keeping them in step. See
      // `PANEL_EXIT_DURATION_STYLE` for why it is a style rather than a class.
      style={exiting ? PANEL_EXIT_DURATION_STYLE : undefined}
      className={cn(
        "gap-0 overflow-hidden py-0 shadow-xs",
        // The raw-material panel's pairing, unchanged: in from the right over
        // 200ms on a decelerating curve, out the same way over the shorter
        // `RAW_MATERIAL_PANEL_EXIT_MS` on an accelerating one,
        // `fill-mode-forwards` holding the last frame so the
        // panel cannot flash back to full opacity between `animationend` and
        // React removing the node. Both behind `motion-safe:`, which is also why
        // the owner's deadline exists: with no animation there is no event.
        exiting
          ? "motion-safe:animate-out motion-safe:fade-out-0 motion-safe:slide-out-to-right-4 motion-safe:fill-mode-forwards motion-safe:ease-in"
          : "motion-safe:animate-in motion-safe:fade-in-0 motion-safe:slide-in-from-right-4 motion-safe:duration-200 motion-safe:ease-out",
        // From `xl` this is a right-edge drawer whose wrapper is fixed to the
        // viewport, so it fills that wrapper's height, squares off the three
        // edges meeting the window and keeps rounded corners only where it faces
        // the page. The heavy shadow is the one place on this page where
        // elevation does real work.
        "xl:h-full xl:rounded-none xl:rounded-l-2xl xl:border-l xl:border-slate-200 xl:shadow-2xl",
      )}
    >
      <div className="flex items-start gap-2 border-b border-slate-200 px-5 py-4">
        <div className="min-w-0 flex-1">
          {/* Truncated with the full value in the title: a formula name can be
              longer than half a screen. A formula with no name leads with its
              code, which it always has. */}
          <p className="truncate text-sm font-semibold text-slate-900" title={name || code}>
            {name || code || "—"}
          </p>
          {code.length > 0 ? (
            <span className="mt-1 inline-block rounded-md bg-slate-100 px-1.5 py-0.5 font-mono text-[11px] text-slate-600">
              {code}
            </span>
          ) : null}
        </div>
        {/* THE FULL PAGE IS THE SECONDARY AFFORDANCE, and the only way to CHANGE
            this formula: the panel answers "what is this?", the page is where you
            work on it. Announced for WCAG 3.2.5, and nothing is prefetched — a
            new tab's payload is never used by this one. */}
        <Button
          asChild
          variant="ghost"
          size="sm"
          className="h-7 shrink-0 gap-1 px-2 text-[11.5px] text-slate-600 hover:text-slate-900"
        >
          <Link
            href={formulaHref(formula.id)}
            target="_blank"
            rel="noopener noreferrer"
            prefetch={false}
          >
            Open full page
            <ExternalLink className="h-3 w-3" aria-hidden />
            <span className="sr-only">(opens in a new tab)</span>
          </Link>
        </Button>
        <Button
          type="button"
          variant="ghost"
          size="icon"
          className="h-7 w-7 shrink-0 text-slate-400 hover:text-slate-900"
          aria-label="Close formula panel"
          onClick={onClose}
        >
          <X className="h-4 w-4" />
        </Button>
      </div>

      {/* THE BODY SCROLLS, NOT THE PANEL — the header stays put while a long
          composition scrolls under it. Capped from `xl` only: stacked under the
          grid, a nested scroll container would mean two scrollbars for one
          column of content. */}
      <div className="min-h-0 flex-1 space-y-5 overflow-auto px-5 py-5 xl:max-h-[calc(100vh-5.5rem)]">
        <div className="flex flex-wrap items-center gap-x-3 gap-y-1.5">
          {loading ? (
            <Skeleton className="h-5 w-28" />
          ) : error !== null ? (
            /* THE HEADER SAYS SO WHEN ITS OWN READ FAILED, exactly as the body
               below says so when the composition read did. Without this branch
               a failure isolated to `GET /v1/formulas/{id}` left a panel that
               looked COMPLETE — no status pill, no site, and the pre-mix total
               sentence silently absent because `isPremix` defaults to false —
               while the body, whose read succeeded, said nothing was wrong.
               The message is the server's own localized `detail` (see
               `use-formula-panel.ts`), since the api layer suppressed the toast
               that would otherwise have carried it. */
            <p className="text-[12px] text-red-600" role="status">
              {error.message}
            </p>
          ) : (
            <>
              {/* The status pill IS `FormulaStatusBadge` — the colour is
                  admin-managed runtime data, so a local chip here would be a
                  second renderer of the same reference row. Absent only while
                  the read has not yet supplied a status and the trigger held
                  none. */}
              {status.length > 0 ? (
                <FormulaStatusBadge status={status} statuses={statuses} className="text-[10.5px]" />
              ) : null}
              {siteName.length > 0 ? (
                <span className="text-[12px] text-slate-600">{siteName}</span>
              ) : null}
            </>
          )}
        </div>

        {unresolved ? (
          <p className="text-[12.5px] text-slate-600">
            This formula could not be loaded — it may have been deleted.
          </p>
        ) : (
          <FormulaPanelComposition
            formulaId={formula.id}
            isPremix={isPremix}
            refreshes={refreshes}
          />
        )}
      </div>
    </Card>
  )
}
