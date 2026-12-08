// src/domains/formulation/features/formulas/description/components/composition/raw-material-panel.tsx
"use client"

import * as React from "react"
import Link from "next/link"
import { ExternalLink, X } from "lucide-react"
import { DocumentsTab } from "@/domains/raw-materials/features/documents/components/documents-tab"
import { Button } from "@/shared/ui/button"
import { Card } from "@/shared/ui/card"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { cn } from "@/shared/lib/utils"
import { RawMaterialPanelComposition } from "./raw-material-panel-composition"
import { RawMaterialPanelOrigin } from "./raw-material-panel-origin"
import type { SelectedRawMaterial } from "../../../types"

/**
 * The panel's DOM id, which the grid row's trigger points at with
 * `aria-controls` while the panel is open.
 */
export const RAW_MATERIAL_PANEL_ID = "composition-raw-material-panel"

/**
 * How long the exit animation runs, for BOTH side panels — this one and
 * `FormulaSidePanel`, which share the one slot and play the same exit.
 *
 * IT IS THE ONLY PLACE THE FIGURE EXISTS, and `PANEL_EXIT_DURATION_STYLE` below
 * is how it reaches the DOM: that style is applied by the root of this component
 * and by the root of `formula-panel.tsx`, so retuning the exit here retunes both
 * panels. Until MP-691 it was a named constant nothing read at all, while each
 * panel carried its own hardcoded arbitrary `duration-[…]` class — an invariant
 * this javadoc claimed and nothing enforced.
 */
export const RAW_MATERIAL_PANEL_EXIT_MS = 180

/**
 * The exit animation's duration, as an INLINE STYLE, applied to the animating
 * root of both panels while they are leaving.
 *
 * WHY NOT A TAILWIND CLASS. `duration-*` is a utility Tailwind generates by
 * SCANNING SOURCE TEXT for the literal class name, so a class built from a
 * constant (`` `duration-[${RAW_MATERIAL_PANEL_EXIT_MS}ms]` ``) is never
 * generated and the panel would silently fall back to `tw-animate-css`'s 150ms
 * default — the exact failure mode the JIT compiler is known for. An inline
 * `animation-duration` longhand is applied by the browser, needs no build step
 * to know about it, and wins over the `animate-out` shorthand in the stylesheet
 * (inline styles outrank author rules), so one constant really is the single
 * source.
 *
 * APPLIED ONLY WHILE EXITING, so the entrance keeps its own `duration-200`
 * class. It is inert under `prefers-reduced-motion`: the `animate-out` class is
 * behind `motion-safe:`, so with no animation running there is no duration to
 * apply — see `RAW_MATERIAL_PANEL_EXIT_TIMEOUT_MS`.
 *
 * ONE FROZEN OBJECT, not a literal built per render, so neither panel hands the
 * DOM a new style object on every re-render.
 */
export const PANEL_EXIT_DURATION_STYLE: React.CSSProperties = {
  animationDuration: `${RAW_MATERIAL_PANEL_EXIT_MS}ms`,
}

/**
 * The deadline after which the panel is dropped whether or not its
 * `animationend` arrived.
 *
 * `animationend` IS NOT GUARANTEED. Under `prefers-reduced-motion` the
 * animation classes below are not applied at all, so no animation runs and no
 * event is ever raised; a tab backgrounded mid-exit, or a user agent that
 * refuses the animation, produce the same silence. A drawer stuck on screen
 * for ever is a far worse bug than a missing animation, so the event is only
 * the fast path and this is the guarantee. Comfortably longer than
 * `RAW_MATERIAL_PANEL_EXIT_MS`, so a normal exit is always ended by the event.
 */
export const RAW_MATERIAL_PANEL_EXIT_TIMEOUT_MS = 320

/** The three sections the centred nav moves between. */
type PanelSection = "composition" | "origin" | "documents"

interface RawMaterialPanelProps {
  material: SelectedRawMaterial
  /**
   * True once the selection has been dropped and this panel is only still
   * mounted to play its exit. It is rendered inert by its wrapper for that
   * window — see `CompositionTab`.
   */
  exiting: boolean
  /**
   * Reports that the exit animation has finished, so the owner can unmount
   * this panel. Called at most once per exit, and NEVER relied on alone: the
   * owner also runs the `RAW_MATERIAL_PANEL_EXIT_TIMEOUT_MS` deadline above.
   */
  onExited: () => void
  /** Closes the panel: the X button, and Escape while focus is inside it. */
  onClose: () => void
}

/**
 * The raw material a read-mode grid row was clicked on, shown BESIDE the grid
 * rather than in a new tab.
 *
 * THE THREE SECTIONS ARE COMPOSED, NOT NAVIGATED TO. Each of
 * `RawMaterialPanelComposition`, `RawMaterialPanelOrigin` and `DocumentsTab`
 * renders the raw-materials domain's own components, which take a
 * `rawMaterialId` prop and fetch their own data. Their `app`-route page
 * wrappers are the only route-coupled part (`useParams()`, and the origin
 * page's `useRawMaterial()` layout context), and those are deliberately not
 * used here: on a formula page the material's identity comes from the grid row.
 *
 * THE CONTAINER IS A `Card`, so the root is the shared primitive rather than a
 * hand-rolled `<section>`: it already brings `rounded-xl`, a hairline border
 * and a white surface. Its own `gap-6`/`py-6` are cleared because this panel's
 * header, nav and body each own their padding and the body has to be the only
 * scrolling part, and its `shadow-sm` is dropped to `shadow-xs` to match every
 * other in-page surface on this page — stacked under the grid the panel is an
 * in-page surface. Only the `xl` DRAWER keeps a real shadow (see below).
 *
 * FROM `xl` IT IS A RIGHT-EDGE DRAWER, half the WINDOW wide and the full
 * window tall, not a card sitting inside the Composition tab. `CompositionTab`
 * fixes its wrapper to the viewport and reserves the matching width with
 * padding, so the grid is narrowed rather than covered. Below `xl` the panel
 * is an ordinary block stacked under the grid at full width.
 *
 * THE BODY SCROLLS, NOT THE PANEL. The header and the nav stay put while a long
 * composition scrolls under them, which is what the full height and the single
 * scroll container below are for. Both apply from `xl` only — stacked under
 * the grid, a nested scroll container would mean two scrollbars for one column
 * of content.
 *
 * IT ANIMATES BOTH WAYS, and the exit is why it takes `exiting` / `onExited`.
 * A panel whose node is removed the moment the selection is dropped cannot
 * animate out — it is simply gone on the next frame — so `CompositionTab`
 * holds the material through the animation and flips `exiting` instead. Both
 * directions are behind `motion-safe:`, so under `prefers-reduced-motion`
 * there is no slide and no fade; the panel appears and disappears at once, and
 * the owner's timeout is what ends the exit, since no `animationend` is ever
 * raised in that case.
 */
export function RawMaterialPanel({
  material, exiting, onExited, onClose,
}: RawMaterialPanelProps) {
  /**
   * The nav selection is the PANEL's own state, and it resets to Composition
   * whenever a different material is opened. That is intended, not an
   * oversight: `CompositionTab` mounts this component with `key={material.id}`,
   * so another material is a fresh panel. A reader opening a second material
   * starts from its composition, the same place the first one started.
   */
  const [section, setSection] = React.useState<PanelSection>("composition")

  /**
   * Escape closes the panel while focus is anywhere inside it.
   *
   * TWO THINGS KEEP IT FROM STEALING SOMEONE ELSE'S ESCAPE. A dialog, select or
   * popover opened from one of the sections renders in a PORTAL, so its own
   * Escape never bubbles through this subtree — closing such a dialog cannot
   * also close the panel. And an Escape raised inside a FIELD belongs to that
   * field: the sections' cards have inline edit modes, and closing the whole
   * panel would discard a draft the user was cancelling one keystroke of. Same
   * guard, for the same reason, as the grid row's `Delete` shortcut.
   *
   * The propagation is stopped so the keystroke that closed the panel does
   * nothing else on the page.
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
   * `animationend` BUBBLES, and this subtree is full of other animations — the
   * composed raw-material cards' skeletons, their collapsibles, a Radix
   * popover opened from one of them. Only the animation on THIS node is the
   * drawer leaving, so anything raised by a descendant is ignored; without the
   * check the panel would vanish the first time a skeleton finished a pulse.
   */
  const handleAnimationEnd = (event: React.AnimationEvent<HTMLDivElement>) => {
    if (event.target !== event.currentTarget) return
    onExited()
  }

  return (
    <Card
      id={RAW_MATERIAL_PANEL_ID}
      role="region"
      aria-label={`Raw material ${material.name}`}
      onKeyDown={handleKeyDown}
      // Only while leaving: the enter animation ends too, and nothing is
      // waiting for it.
      onAnimationEnd={exiting ? handleAnimationEnd : undefined}
      // The exit's duration, from the one constant that defines it — see
      // `PANEL_EXIT_DURATION_STYLE` for why it is a style and not a class.
      style={exiting ? PANEL_EXIT_DURATION_STYLE : undefined}
      className={cn(
        "gap-0 overflow-hidden py-0 shadow-xs",
        // SYMMETRIC ENTER AND EXIT: the drawer slides in from the right edge
        // and fades up over 200ms on a decelerating curve, and leaves the same
        // way over the slightly shorter `RAW_MATERIAL_PANEL_EXIT_MS` on an
        // accelerating one — the calm pairing, not a spring.
        // `fill-mode-forwards` holds the last frame of
        // the exit so the panel cannot flash back to full opacity in the gap
        // between `animationend` and React removing the node.
        // BOTH ARE `motion-safe:`. `tw-animate-css` has no reduced-motion
        // guard of its own (checked: the stylesheet contains no
        // `prefers-reduced-motion` query), so without the variant a user who
        // asked for no motion would still get both. With it they get neither,
        // which also means no `animationend` — see
        // `RAW_MATERIAL_PANEL_EXIT_TIMEOUT_MS`.
        exiting
          ? "motion-safe:animate-out motion-safe:fade-out-0 motion-safe:slide-out-to-right-4 motion-safe:fill-mode-forwards motion-safe:ease-in"
          : "motion-safe:animate-in motion-safe:fade-in-0 motion-safe:slide-in-from-right-4 motion-safe:duration-200 motion-safe:ease-out",
        // FROM `xl` THIS IS A RIGHT-EDGE DRAWER, not a card inside the tab.
        // Its wrapper is fixed to the viewport, so the panel fills that
        // wrapper's whole height, squares off the three edges that meet the
        // window and keeps the rounded corners only where it faces the page.
        // The heavy shadow is what separates it from the content it covers,
        // and it is the ONE place on this page where elevation is doing real
        // work — every in-page surface is a hairline over white.
        "xl:h-full xl:rounded-none xl:rounded-l-2xl xl:border-l xl:border-slate-200 xl:shadow-2xl",
      )}
    >
      <div className="flex items-start gap-2 border-b border-slate-200 px-5 py-4">
        <div className="min-w-0 flex-1">
          {/* Truncated, with the full name in the title: a commercial name can
              be far longer than half a screen. */}
          <p className="truncate text-sm font-semibold text-slate-900" title={material.name}>
            {material.name}
          </p>
          {material.code.length > 0 ? (
            <span className="mt-1 inline-block rounded-md bg-slate-100 px-1.5 py-0.5 font-mono text-[11px] text-slate-600">
              {material.code}
            </span>
          ) : null}
        </div>
        {/* THE NEW TAB IS KEPT as a secondary affordance, not removed: the
            panel answers "what is in this material", the full page is still
            where you go to work on it. Announced for WCAG 3.2.5, and nothing is
            prefetched — a new-tab link's payload is never used by this tab. */}
        <Button
          asChild
          variant="ghost"
          size="sm"
          className="h-7 shrink-0 gap-1 px-2 text-[11.5px] text-slate-600 hover:text-slate-900"
        >
          <Link
            href={`/raw-materials/${material.id}`}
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
          aria-label="Close raw material panel"
          onClick={onClose}
        >
          <X className="h-4 w-4" />
        </Button>
      </div>

      <Tabs
        value={section}
        onValueChange={(value) => setSection(value as PanelSection)}
        className="flex min-h-0 flex-1 flex-col gap-0"
      >
        <div className="border-b border-slate-200 px-5 py-3">
          {/* CENTRED. `TabsList` is `inline-flex w-fit` by default, and auto
              margins do not centre an inline-level box — hence `flex` here as
              well, which `cn` resolves to the winning display. */}
          <TabsList className="mx-auto flex">
            <TabsTrigger value="composition">Composition</TabsTrigger>
            <TabsTrigger value="origin">Origin &amp; sustainability</TabsTrigger>
            <TabsTrigger value="documents">Documents</TabsTrigger>
          </TabsList>
        </div>

        {/* `overflow-auto`, not `overflow-y-auto`: the composed raw-material
            cards lay their header actions out in ONE non-wrapping row built
            for a full-width page (the Composition card's is ~634px of
            buttons), so just below the `xl` floor — where 50vw is 640px —
            that row is wider than the panel. Scrolling it sideways keeps
            every control reachable; clipping it would hide `Add Substance`
            entirely. Above ~1400px of window nothing overflows and no
            horizontal scrollbar appears. */}
        <div className="min-h-0 flex-1 overflow-auto px-5 py-5">
          <TabsContent value="composition" className="m-0">
            <RawMaterialPanelComposition rawMaterialId={material.id} />
          </TabsContent>
          <TabsContent value="origin" className="m-0">
            <RawMaterialPanelOrigin rawMaterialId={material.id} />
          </TabsContent>
          <TabsContent value="documents" className="m-0">
            <DocumentsTab rawMaterialId={material.id} />
          </TabsContent>
        </div>
      </Tabs>
    </Card>
  )
}
