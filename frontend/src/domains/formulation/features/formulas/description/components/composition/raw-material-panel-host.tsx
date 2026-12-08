// src/domains/formulation/features/formulas/description/components/composition/raw-material-panel-host.tsx
"use client"

import * as React from "react"
import { cn } from "@/shared/lib/utils"
import { RAW_MATERIAL_PANEL_EXIT_TIMEOUT_MS, RawMaterialPanel } from "./raw-material-panel"
import type { SelectedRawMaterial } from "../../../types"

interface RawMaterialPanelHostProps {
  /**
   * The raw material the panel is OPEN on, or null when it is closed.
   *
   * It is the SELECTION, owned by `FormulaDescriptionPage` and threaded through
   * `FormulaDescriptionTabs` — not "whatever is on screen". A panel playing its
   * exit is already null here and is rendered from this component's own
   * `exitingMaterial` for those last ~180 ms.
   */
  selected: SelectedRawMaterial | null
  /**
   * The panel asked to be closed — its X button, or Escape inside it.
   *
   * The OWNER is what closes it: it drops the selection (which is what "closed"
   * means, and what the page's reserved drawer width keys on) and moves focus
   * back to whatever opened the panel. The two tabs restore focus to different
   * things — the grid's raw-material cell, the screening row's name button — so
   * that part cannot live here.
   */
  onClosed?: () => void
}

/**
 * The raw-material side panel's mount, its exit lifecycle and its drawer
 * `<aside>`, for the SCREENING tab (MP-727, AC9).
 *
 * EXTRACTED FROM `CompositionTab`, WHERE IT WAS BUILT (MP-690). The Composition
 * tab no longer renders this host: since MP-691 its slot shows a raw material
 * OR a formula (`CompositionSidePanelSelection`), so it keeps its own exit
 * lifecycle over that union. The two lifecycles share
 * `RAW_MATERIAL_PANEL_EXIT_TIMEOUT_MS` and the panel's own exit duration, so
 * they cannot drift apart on timing. Folding both into one host that takes the
 * union is a possible follow-up. `RawMaterialPanel` itself is untouched.
 *
 * THE CLOSE IS DETECTED FROM THE `selected` PROP GOING `material → null`, by
 * comparing it with the previous value during render. `CompositionTab` used to
 * do this with a `beginPanelExit()` that set the exiting material and dropped
 * the selection in the same handler; a host whose only inputs are `selected`
 * and `onClosed` cannot be handed that function, and the transition says
 * exactly the same thing. It also covers every path at once — the X button,
 * Escape, and the selection being dropped from elsewhere — so no caller has to
 * remember to announce a close. React re-renders a `set` during render before committing,
 * so the exiting panel appears in the same paint the selection disappears in,
 * as it did when both were set in one handler.
 */
export function RawMaterialPanelHost({ selected, onClosed }: RawMaterialPanelHostProps) {
  /**
   * The material the side panel is ANIMATING OUT with, or null.
   *
   * THIS IS WHAT GIVES THE DRAWER AN EXIT. The selection itself is owned by the
   * page and that ownership is not moved: dropping it is still what "closed"
   * means, and the page's reserved width keys on it. But a node removed in the
   * same commit cannot animate, so the material is kept HERE for the length of
   * the animation and the panel is rendered from `selected ?? exitingMaterial`
   * — present, inert, and on its way out.
   *
   * It is never set while another material is open: a selection going from one
   * material straight to another is not a close, and `key={material.id}` makes
   * that a fresh panel that plays the ENTRANCE, not an exit followed by an
   * entrance.
   */
  const [exitingMaterial, setExitingMaterial] = React.useState<SelectedRawMaterial | null>(null)

  /**
   * The previous `selected`, so the transition to null can be spotted during
   * render instead of in an effect.
   *
   * An effect would run AFTER the commit that already removed the panel — one
   * painted frame with no drawer, then a drawer sliding out of nowhere.
   */
  const [previousSelected, setPreviousSelected] = React.useState<SelectedRawMaterial | null>(
    selected,
  )
  if (selected !== previousSelected) {
    setPreviousSelected(selected)
    // Only a CLOSE starts an exit. Opening a material, or swapping one for
    // another, must not.
    if (selected === null && previousSelected !== null) {
      setExitingMaterial(previousSelected)
    }
  }

  /**
   * THE DEADLINE THAT GUARANTEES THE PANEL GOES AWAY.
   *
   * `animationend` is the fast path and nothing more: it never fires under
   * `prefers-reduced-motion` (the animation classes are behind `motion-safe:`,
   * so no animation runs at all), and a user agent that refuses the animation
   * for any other reason is silent in the same way. This timer clears the state
   * regardless, so the worst case is a drawer that disappears without sliding —
   * never one that stays on screen for ever.
   *
   * Owned by the EFFECT rather than by a ref written in the close handler, so
   * React cleans it up on its own: `animationend` landing first sets
   * `exitingMaterial` to null, which re-runs this and clears the pending
   * timeout, and an unmount mid-exit clears it too. Re-running on a new exit
   * restarts the window, which is what a new exit wants. A timer is outside
   * React, which is what this effect is synchronising with.
   */
  React.useEffect(() => {
    if (exitingMaterial === null) return
    const timer = window.setTimeout(() => setExitingMaterial(null), RAW_MATERIAL_PANEL_EXIT_TIMEOUT_MS)
    return () => window.clearTimeout(timer)
  }, [exitingMaterial])

  /**
   * What the panel slot renders, and whether it is leaving.
   *
   * Derived during render rather than held as a third piece of state: both
   * answers follow from the selection and the exiting material, and an effect
   * mirroring them would only be a slower copy that can disagree.
   */
  const panelMaterial = selected ?? exitingMaterial
  const panelExiting = selected === null && exitingMaterial !== null

  if (panelMaterial === null) return null

  return (
    /* The raw material a read-mode row was clicked on — or, for the length of
       the exit animation, the one that has just been closed.
       Rendered OUTSIDE its tab's loading / error gate on purpose: a refetch of
       the tab's own data says nothing about the material being read, and
       unmounting the panel for it would throw away — and then re-issue — every
       request its three sections made.
       `key` makes another material a FRESH panel, which is what resets its nav
       back to Composition and replays the entrance animation. */
    <aside
      className={cn(
        "xl:fixed xl:inset-y-0 xl:right-0 xl:z-40 xl:w-[50vw]",
        // Already closed as far as the page is concerned: it is only still here
        // to finish moving, so it must not swallow the click that lands where it
        // used to be.
        panelExiting && "pointer-events-none",
      )}
      // Out of the accessibility tree for the same window. Focus has already
      // been moved back to the trigger by the owner's close handler, so nothing
      // focused is being hidden.
      aria-hidden={panelExiting || undefined}
    >
      <RawMaterialPanel
        key={panelMaterial.id}
        material={panelMaterial}
        exiting={panelExiting}
        onExited={() => setExitingMaterial(null)}
        onClose={() => onClosed?.()}
      />
    </aside>
  )
}
