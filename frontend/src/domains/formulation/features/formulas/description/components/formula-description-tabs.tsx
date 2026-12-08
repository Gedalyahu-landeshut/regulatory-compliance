// src/domains/formulation/features/formulas/description/components/formula-description-tabs.tsx
"use client"

import * as React from "react"
import { EmptyState } from "@/shared/components/states"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import {
  FORMULA_SECTIONS,
  findFormulaSection,
  firstSubTabOf,
  openingSubTabOf,
  resolveFormulaPosition,
  type FormulaDescriptionPosition,
  type FormulaSection,
  type FormulaSectionId,
} from "../../lib/formula-description-sections"
import { CompositionTab } from "./composition/composition-tab"
import type { CompositionMode } from "./composition/composition-tab"
import { ScreeningTab } from "./screening/screening-tab"
import { HistoryTab } from "./history/history-tab"
import type { UseFormulaCompositionResult } from "../hooks/use-formula-composition"
import type { UseFormulaProceduresResult } from "../hooks/use-formula-procedures"
import type {
  CompositionSidePanelSelection,
  FormulaAuditEvent,
  FormulaStatusRef,
} from "../../types"

/**
 * A SECTION'S SECOND ROW (MP-741 AC4), derived from the section's declaration
 * and NEVER branched on its id: a section with no `subTabs` renders nothing
 * here, which is how Formulation and History get no second row (AC2, AC3) and
 * how Quality will grow one from a single array entry.
 *
 * It must be rendered INSIDE the section's inner `Tabs`, whose context its
 * `TabsList` reads.
 *
 * A LIGHTER REGISTER OF THE SAME BAR, not a new surface: the shared Radix
 * primitive at `h-8` with `text-xs` triggers, on plain `bg-white` with the
 * section bar's `px-7` gutter and no border of its own, so it reads as the
 * white surface continuing under the one `border-slate-200` hairline instead of
 * stacking a second rule or a grey strip beneath it.
 */
function FormulaSubTabRow({ section }: { section: FormulaSection }) {
  if (section.subTabs.length === 0) return null
  return (
    <div className="bg-white px-7 pt-1">
      <TabsList className="h-8">
        {section.subTabs.map((subTab) => (
          <TabsTrigger key={subTab.id} value={subTab.id} className="text-xs">
            {subTab.label}
          </TabsTrigger>
        ))}
      </TabsList>
    </div>
  )
}

/**
 * The declared section, for the two places that need the whole row: the second
 * row and the inner `Tabs` value. Non-null by construction — these ids are
 * literals from `FORMULA_SECTIONS` — but read through the finder rather than
 * indexed, so a reordering of the array cannot silently mis-key a second row.
 */
function sectionOrThrow(id: FormulaSectionId): FormulaSection {
  const section = findFormulaSection(id)
  if (section === null) throw new Error(`Unknown formula section: ${id}`)
  return section
}

interface FormulaDescriptionTabsProps {
  /**
   * The formula being shown.
   *
   * Needed because the Screening tab loads its own data (MP-727): its
   * aggregated raw-material list is keyed on the formula, and unlike the
   * composition it is NOT hoisted to the page — nothing outside that tab reads
   * it, and the tab is read-only, so there is no state a remount could discard.
   */
  formulaId: string
  /**
   * The §4.4 composition lock (the formula's served `locksComposition`), passed
   * straight through to `CompositionTab`.
   *
   * It is NOT the grid's read/edit mode — which this component also holds (see
   * `mode` below) — and the two are deliberately kept apart: `locked` drives
   * only the lock banner's message and whether the Edit toggle is available,
   * while the two meet in the single `readOnly` boolean derived inside
   * `CompositionTab` and nowhere else.
   */
  locked: boolean
  /**
   * The composition controller, owned by the page.
   *
   * It is passed through rather than created here because the header reads
   * its reference weight, and an inactive tab's content is unmounted — a hook
   * created here would reload the grid on every return from History.
   */
  composition: UseFormulaCompositionResult
  /**
   * MP-723's operating-procedures controller, owned by the page and passed
   * straight through to the Composition tab — the same shape and the same reason
   * as `composition` above.
   *
   * It is NOT held here: the three procedures, the collapse state and the phase
   * rename belong to the composition surface, and the page already owns the
   * sibling controller they are read beside.
   */
  procedures: UseFormulaProceduresResult
  /**
   * The CODE of the formula's industrial site — what the advanced raw-material
   * search filters on, since that modal's Site filter is a code and the formula
   * carries only the site's id. Null while the site is not resolved, in which
   * case the modal opens unfiltered exactly as it used to.
   */
  siteCode: string | null
  /**
   * What the Composition tab's ONE side-panel slot is showing — a raw material,
   * a formula (MP-691 AC14) or nothing — owned by `FormulaDescriptionPage` and
   * passed straight through.
   *
   * It is NOT held here, unlike `mode` below, even though both have to outlive
   * a tab switch. The panel is a drawer fixed to the window, and the page has
   * to reserve the width it covers for the header and the notes card as well
   * as for the grid — so the page is the lowest element that both spans
   * everything the drawer overlaps and survives a tab change. The page is also
   * where the §4.5 alert's own formula triggers live.
   */
  selection: CompositionSidePanelSelection
  /** Reports the Composition tab's panel choice to the page. */
  onSelectionChange: (selection: CompositionSidePanelSelection) => void
  /**
   * WHERE THE PAGE IS — the open section and, for a section with a second row,
   * its open sub-tab. OWNED BY THE PAGE since MP-691, unlike `mode` below.
   *
   * The side panel renders inside `TabsContent value="formulation"`, which
   * Radix UNMOUNTS while another section is active, and two of MP-691 AC14's
   * triggers (the §4.5 alert and the unlock dialog) sit above the section bar
   * and are clickable from EVERY section. Held here, this value was private
   * state the page could not reach, so those triggers set a selection whose
   * panel did not exist: a dead click that only reserved the drawer's width.
   * The page now switches to Formulation as it opens the panel (MP-741 AC10),
   * and keys its reservation on this.
   */
  position: FormulaDescriptionPosition
  onPositionChange: (position: FormulaDescriptionPosition) => void
  /**
   * Whether the loaded formula is itself a pre-mix (MP-691 §5.3).
   *
   * Threaded through from the page rather than re-read here: the Composition tab
   * asks for the "Not included" level only on a pre-mix formula (AC11), and the
   * page already owns the loaded formula for the §4.5 alert beside these tabs.
   */
  isPremix: boolean
  /** One SERVER page of audit entries. */
  auditEvents: FormulaAuditEvent[]
  auditTotal: number
  auditPage: number
  auditPageSize: number
  onAuditPageChange: (page: number) => void
  onAuditPageSizeChange: (size: number) => void
  statuses: readonly FormulaStatusRef[]
}

export function FormulaDescriptionTabs({
  formulaId, locked, composition, procedures, siteCode, selection, onSelectionChange, position,
  onPositionChange, isPremix,
  auditEvents, auditTotal, auditPage, auditPageSize,
  onAuditPageChange, onAuditPageSizeChange, statuses,
}: FormulaDescriptionTabsProps) {
  // The page starts on Formulation for both SSR and the first client render to
  // avoid a hydration mismatch; this syncs from the address after mount. The
  // position is a pair of query params on a single page, so `replaceState` —
  // done by the page, the one writer — is correct; `router.push` would trigger
  // a needless RSC fetch and remount. The params are read from
  // `window.location.search` and NOT from `useSearchParams`, which would need a
  // `<Suspense>` boundary or the production build fails.
  //
  // It resolves and reports UNCONDITIONALLY, unlike the single-param version it
  // replaces: `resolveFormulaPosition` answers for every address, including the
  // three legacy `?tab=` values and anything unknown (AC8), so the page records
  // the resolved position and the address is normalised to the section and
  // sub-tab actually on screen.
  React.useEffect(() => {
    const params = new URLSearchParams(window.location.search)
    onPositionChange(resolveFormulaPosition(params.get("section"), params.get("tab")))
    // Effectively mount-only: the page's setter is stable, and the address is
    // written from the handlers below afterwards.
  }, [onPositionChange])

  /**
   * The COMPOSITION GRID's read/edit mode, held HERE and not in the tab.
   *
   * Same reason the `composition` controller above is passed in rather than
   * created in the tab: Radix unmounts an inactive `TabsContent`, so
   * Formulation → History → Formulation remounts `CompositionTab`. State held
   * there was reset to `"read"` on the way back, silently discarding the
   * formulator's switch to Edit. This component is not unmounted by a section
   * change, so the choice survives one (MP-741 AC9).
   *
   * IT IS STILL NOT PERSISTED, by product decision: the grid opens in Read mode
   * on every page load, so this is plain `useState("read")` — no `?mode=` param
   * and no `localStorage` key, unlike the grid's INCI name type and column
   * widths, which ARE persisted display preferences. Lifting it buys exactly
   * one thing: surviving a section switch inside one page view.
   */
  const [compositionMode, setCompositionMode] = React.useState<CompositionMode>("read")

  /**
   * THE SUB-TAB EACH SECTION WAS LAST LEFT ON (MP-741 AC9's second sentence),
   * held HERE beside `compositionMode` and for the same reason: a section's
   * inner `Tabs` lives inside a `TabsContent` that Radix unmounts on every
   * section switch, so a memory kept there would be gone exactly when it is
   * needed.
   *
   * ALSO NOT PERSISTED, like the read/edit mode: AC9 asks only for "within one
   * page view", and a cold load answers from the address instead.
   */
  const [lastSubTabBySection, setLastSubTabBySection] = React.useState<
    Partial<Record<FormulaSectionId, string>>
  >({})

  // The page records the choice in `?section=`/`?tab=` — one writer for the
  // address, since `openFormulaPanel` changes the position too (MP-691 AC14).
  // Opening a section opens the sub-tab it was last left on, else its first
  // (AC4), else none at all.
  const handleSectionChange = (value: string) => {
    const section = findFormulaSection(value)
    if (section === null) return
    onPositionChange({
      section: section.id,
      subTab: openingSubTabOf(section.id, lastSubTabBySection[section.id]),
    })
  }

  // A click on a second row: remember it for this section, and report it.
  const handleSubTabChange = (sectionId: FormulaSectionId, value: string) => {
    setLastSubTabBySection((previous) => ({ ...previous, [sectionId]: value }))
    onPositionChange({ section: sectionId, subTab: value })
  }

  // The sub-tab the open section's inner `Tabs` shows. `position.subTab` is
  // null only for a section with no second row, where no inner `Tabs` renders,
  // so the `""` fallback is unreachable in practice — it is there because the
  // declaration types a first sub-tab as nullable, and an `undefined` value
  // would quietly make the inner `Tabs` uncontrolled.
  const subTabValueFor = (sectionId: FormulaSectionId) =>
    position.section === sectionId && position.subTab !== null
      ? position.subTab
      : (firstSubTabOf(sectionId) ?? "")

  return (
    <Tabs value={position.section} onValueChange={handleSectionChange} className="flex-1">
      {/* THE SAME ONE BAR AS THE SINGLE ROW BEFORE IT — `bg-white` with the one
          `border-slate-200` hairline, no grey wash. The second row (below, per
          section) is a lighter register under this rule, not a new surface. */}
      <div className="border-b border-slate-200 bg-white px-7">
        <TabsList className="-mb-px">
          {/* MAPPED, NOT SPELLED OUT: `FORMULA_SECTIONS` is the one place the
              four sections and their order live (MP-741 AC1), so a later ticket
              adds a screen by editing that array rather than this row. */}
          {FORMULA_SECTIONS.map((section) => (
            <TabsTrigger key={section.id} value={section.id}>
              {section.label}
            </TabsTrigger>
          ))}
        </TabsList>
      </div>

      {/* FORMULATION (AC2): exactly what the Composition tab showed — the grid,
          its read/edit mode and lock banner, the raw-material side panel and
          MP-723's operating procedures. NO SECOND ROW: the composition and the
          procedures stay on ONE page and are deliberately not split into two
          sub-tabs (ticket, "Points to discuss"). */}
      <TabsContent value="formulation" className="m-0">
        <CompositionTab
          composition={composition}
          procedures={procedures}
          locked={locked}
          mode={compositionMode}
          onModeChange={setCompositionMode}
          selection={selection}
          onSelectionChange={onSelectionChange}
          siteCode={siteCode}
          isPremix={isPremix}
          // MP-691 AC14: the formula side panel's status pill is
          // `FormulaStatusBadge`, which renders from the loaded reference rows —
          // the very array this component already hands to the History tab.
          statuses={statuses}
        />
      </TabsContent>
      {/* REGULATORY (AC5): a second row, and Screening under it. Screening is
          the only regulatory screen on main at this ticket — MP-730
          (Ingredients) is not merged — so it is also the section's first
          sub-tab, which is what opening the section opens. */}
      <TabsContent value="regulatory" className="m-0">
        <Tabs
          value={subTabValueFor("regulatory")}
          onValueChange={(value) => handleSubTabChange("regulatory", value)}
          // `gap-0`: the row's own `pt-1` sets the distance below the hairline,
          // and each sub-tab's body brings its own `p-6` below the row.
          className="gap-0"
        >
          <FormulaSubTabRow section={sectionOrThrow("regulatory")} />
          <TabsContent value="screening" className="m-0">
            {/* NO `mode` AND NO `locked` PROP, on purpose: the Screening view is
                read-only in every mode and every status (MP-727 AC1). The
                composition's read/edit mode held above is the GRID's, and means
                nothing here. It opens raw materials only, into the SAME
                page-owned slot the composition uses (MP-691), so a material
                open in one is still open in the other. A formula in the slot is
                not shown here: the formula panel belongs to Formulation. */}
            <ScreeningTab
              formulaId={formulaId}
              selectedRawMaterial={selection?.kind === "raw-material" ? selection.material : null}
              onSelectRawMaterial={(material) =>
                onSelectionChange(material === null ? null : { kind: "raw-material", material })
              }
            />
          </TabsContent>
        </Tabs>
      </TabsContent>

      {/* QUALITY (AC6): declared with NO sub-tab, so no second row renders and
          the section says so in the shared `EmptyState` — the same component
          every other absence in this feature uses, not a bespoke "coming soon"
          div. The section is shown anyway, and deliberately: the user sees from
          the start where Specifications, Analyses and Tests will appear. */}
      <TabsContent value="quality" className="m-0">
        <EmptyState
          title="Coming soon"
          description="Specifications, analyses and tests will appear in this section. Nothing to show here yet."
          showAction={false}
        />
      </TabsContent>

      {/* HISTORY (AC3): the same server-paged audit list as before, no second
          row. */}
      <TabsContent value="history" className="m-0">
        <HistoryTab
          events={auditEvents}
          totalElements={auditTotal}
          page={auditPage}
          pageSize={auditPageSize}
          onPageChange={onAuditPageChange}
          onPageSizeChange={onAuditPageSizeChange}
          statuses={statuses}
        />
      </TabsContent>
    </Tabs>
  )
}
