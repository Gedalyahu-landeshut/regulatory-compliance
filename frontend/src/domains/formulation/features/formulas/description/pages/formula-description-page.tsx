// src/domains/formulation/features/formulas/description/pages/formula-description-page.tsx
"use client"

import * as React from "react"
import { useParams } from "next/navigation"
import { FlaskConical } from "lucide-react"
import { EmptyState } from "@/shared/components/states"
import { cn } from "@/shared/lib/utils"
import type { CompositionSidePanelSelection, SelectedFormula } from "../../types"
import {
  DEFAULT_FORMULA_POSITION,
  type FormulaDescriptionPosition,
} from "../../lib/formula-description-sections"
import { ChangeStatusDialog } from "../../components/change-status-dialog"
import { CreateFormulaDialog } from "../../components/create-formula-dialog"
import { EditFormulaDialog } from "../../components/edit-formula-dialog"
import { PremixImpactAlert } from "../../components/premix-impact-alert"
import { UnlockCompositionDialog } from "../../components/unlock-composition-dialog"
import { useUnlockFormulaPermission } from "../../hooks/use-unlock-formula-permission"
import { useFormulaComposition } from "../hooks/use-formula-composition"
import { useFormulaDescription } from "../hooks/use-formula-description"
import { useFormulaProcedures } from "../hooks/use-formula-procedures"
import { FormulaDescriptionHeader } from "../components/formula-description-header"
import { FormulaDescriptionSkeleton } from "../components/formula-description-skeleton"
import { FormulaDescriptionTabs } from "../components/formula-description-tabs"
import { FormulaNotesCard } from "../components/notes/formula-notes-card"

export function FormulaDescriptionPage() {
  const params = useParams<{ formulaId: string }>()
  const desc = useFormulaDescription(params.formulaId)
  const canUnlock = useUnlockFormulaPermission()

  /**
   * The composition lives on the page, not inside the Composition tab, for two
   * reasons: the header shows the composition's reference weight (the footer's
   * editor writes it, and the response is the composition, not the formula),
   * and Radix unmounts an inactive tab's content — a hook inside the tab would
   * reload the whole grid every time the user came back from History.
   *
   * Called unconditionally, above the early returns, because hooks must be.
   * `params.formulaId` is available from the URL immediately; the site id
   * arrives with the formula, and the hook stays idle until it is real. That
   * dependency is also what reloads every row's code and price when the
   * formula's Industrial Site changes.
   */
  const composition = useFormulaComposition(
    params.formulaId,
    desc.formula?.industrialSiteId ?? "",
  )

  /**
   * MP-723's operating procedures — the general one, each phase's, each line's —
   * and the AC6 phase rename.
   *
   * Called HERE beside the composition, and for the same reason: Radix unmounts
   * an inactive tab's content, so a hook inside the Composition tab would reload
   * on every return from History and discard every open area and collapsed
   * phase. The whole controller travels down as ONE prop, like `composition`.
   *
   * `desc.locked` only WORDS a refusal. The rule is the server's — nothing here
   * derives a second read-only state.
   *
   * THE THIRD ARGUMENT IS WHY BOTH HOOKS HAVE TO LIVE ON THIS PAGE. A phase
   * rename is a procedures concern (it keys on the phase id) whose answer is a
   * composition (it rewrites `FormulaLine.phase` on every line of the phase), so
   * the page is the one place that can hand the one hook's answer to the other.
   * Without it the grid would keep rendering the pre-rename label and send it
   * back with the next line write, which recreates the old phase and deletes the
   * renamed one — operating procedure included.
   */
  const procedures = useFormulaProcedures(
    params.formulaId,
    desc.locked,
    composition.adoptComposition,
  )

  /**
   * What the Composition tab's ONE side-panel slot is showing: a raw material, a
   * formula (MP-691 AC14), or nothing.
   *
   * HELD HERE, two levels above the tab that renders the panel, for two
   * reasons. Radix unmounts an inactive `TabsContent`, so state owned by
   * `CompositionTab` would close the panel on a trip through History and
   * discard everything it had loaded — that is why it was first lifted to
   * `FormulaDescriptionTabs`. And the panel is a drawer fixed to the window, so
   * the width it covers has to be reserved by the element that spans the whole
   * page: this one, which the header and the notes card are inside and the tabs
   * component is not.
   *
   * ONE SELECTION FOR BOTH PANELS (MP-691 D2), not two side by side: opening a
   * formula closes an open raw material and vice versa, which is what keeps the
   * single reservation below correct — two selections could reserve twice the
   * width for one drawer.
   *
   * NOT PERSISTED — no `?param`, no `localStorage` — the same product decision
   * as the grid's read/edit mode: the page opens with no panel every time.
   */
  const [panelSelection, setPanelSelection] =
    React.useState<CompositionSidePanelSelection>(null)

  /**
   * WHERE THE PAGE IS — which SECTION is open and, for a section that has a
   * second row, which sub-tab (MP-741). Held here rather than inside
   * `FormulaDescriptionTabs`, for one reason unchanged since MP-691: the panel
   * lives in Formulation's content, which Radix unmounts while another section
   * is active, and the two triggers above the section bar (the §4.5 alert and
   * the unlock dialog) can be clicked from ANY section. Owning the value is
   * what lets `openFormulaPanel` below bring the panel into existence before
   * pointing it at a formula, instead of setting a selection nothing renders.
   *
   * Still address-synced, and still by `FormulaDescriptionTabs`: the first
   * render is Formulation on the server and the client alike (no hydration
   * mismatch), and that component reads `?section=` and `?tab=` on mount —
   * through the one resolver, which is what makes the three legacy `?tab=`
   * values and any unknown value land correctly (AC8) — while this page writes
   * them back on every change.
   */
  const [position, setPosition] =
    React.useState<FormulaDescriptionPosition>(DEFAULT_FORMULA_POSITION)

  /**
   * Opens a position and records it in `?section=` and `?tab=` (AC7).
   *
   * ONE WRITER FOR THE ADDRESS, as `selectTab` was for the single param, now
   * that two things change the position — either row of the shell and
   * `openFormulaPanel` below — so the address can never disagree with what is
   * on screen. `replaceState` and not `router.push`: the position is a query
   * param on a single page, and a push would cost a needless RSC fetch and
   * remount.
   *
   * `tab` is DELETED, not set, for a section with no second row. Leaving the
   * previous section's sub-tab behind would put a value in the address that the
   * open section cannot use, and the next reader would resolve it as a legacy
   * link.
   */
  const selectPosition = React.useCallback((next: FormulaDescriptionPosition) => {
    setPosition(next)
    if (typeof window === "undefined") return
    const params = new URLSearchParams(window.location.search)
    params.set("section", next.section)
    if (next.subTab === null) {
      params.delete("tab")
    } else {
      params.set("tab", next.subTab)
    }
    window.history.replaceState({}, "", `${window.location.pathname}?${params.toString()}`)
  }, [])

  /**
   * A formula code named anywhere on this page opens that formula in the
   * read-only panel (AC14) — the §4.5 alert's daughters here and inside the
   * unlock dialog. The in-grid triggers reach the same slot through
   * `CompositionTab`, which also records the trigger to return focus to.
   *
   * IT SELECTS THE FORMULATION SECTION FIRST (MP-741 AC10). Both of this page's
   * triggers are visible from Regulatory, Quality and History, and the panel is
   * rendered inside Formulation's content — so opening one from another section
   * used to do nothing at all except reserve the drawer's width beside an empty
   * page. Switching sections is the honest reading of the click: the reader
   * asked to see that formula beside the grid. The address follows, so it shows
   * Formulation too.
   *
   * `useCallback` because it is handed to two components that would otherwise
   * see a new identity on every render of this page.
   */
  const openFormulaPanel = React.useCallback(
    (formula: SelectedFormula) => {
      selectPosition(DEFAULT_FORMULA_POSITION)
      setPanelSelection({ kind: "formula", formula })
    },
    [selectPosition],
  )

  const [statusOpen, setStatusOpen] = React.useState(false)
  const [unlockOpen, setUnlockOpen] = React.useState(false)
  const [editOpen, setEditOpen] = React.useState(false)
  const [createOpen, setCreateOpen] = React.useState(false)

  const variantsById = React.useMemo(
    () => new Map(desc.variants.map((v) => [v.id, v])),
    [desc.variants],
  )

  /**
   * MP-691 AC10's second half, and the only place the two hooks meet.
   *
   * The §4.5 alert's count comes from the pre-mix usage record the backend
   * reconciles on every line write, and the only thing that moves it is a
   * pre-mix line appearing in or disappearing from THIS formula's composition.
   * So the set of pre-mix references is derived during render, and the daughters
   * are re-read only when that set actually changes — a percentage, lot or phase
   * edit re-reads nothing.
   */
  const isPremix = desc.formula?.isPremix === true
  const { refreshPremixUsage } = desc
  const premixReferences = React.useMemo(
    () =>
      composition.lines
        .map((line) => line.premixFormulaId)
        .filter((id): id is string => id !== null)
        .sort()
        .join("|"),
    [composition.lines],
  )
  React.useEffect(() => {
    if (!isPremix) return
    void refreshPremixUsage()
  }, [isPremix, premixReferences, refreshPremixUsage])

  // Opening the create dialog also asks the hook for the project catalog, which
  // its inline "+ Create new variant" needs. The hook fetches it on the first
  // call only, so a detail page that never opens this dialog pays nothing.
  const openCreate = () => {
    setCreateOpen(true)
    void desc.loadProjects()
  }

  if (desc.notFound) {
    return (
      <div className="p-10">
        <EmptyState
          icon={FlaskConical}
          title="Formula not found"
          description="This formula may have been deleted or moved. Go back to the formulas list to see the current formulas."
        />
      </div>
    )
  }
  if (desc.error) {
    return <div className="p-8 text-sm text-red-600">Couldn&apos;t load formula: {desc.error.message}</div>
  }
  /*
    THE LOADING BRANCH RENDERS THE PAGE'S OWN SHAPE, not a line of text: the
    header block, the notes card, the tab bar, the toggle row, the grid card and
    the footer, all at the real radii, hairline and spacing, so nothing jumps
    when the formula lands.

    IT IS STILL AN EARLY RETURN, and deliberately. The rule against early
    returning on a loading state is about a detail LAYOUT whose children fetch
    their own data — unmounting those remounts their hooks and doubles every
    request. This page owns `useFormulaComposition` itself (above, called
    unconditionally), and that hook stays idle until the site id arrives with
    the formula, so there is nothing below this line whose fetching this branch
    can disturb.
  */
  if (desc.loading || !desc.formula) {
    return <FormulaDescriptionSkeleton />
  }

  const formula = desc.formula

  return (
    /*
      THE PAGE IS WHITE, AND DELIBERATELY SO (PO, 2026-10-14). It used to carry
      a `bg-slate-50` wash that every card then sat on as a white rectangle.
      Across this whole `description/` tree separation now comes from hairline
      `border-slate-200` rules and spacing, not from grey fills: the header, the
      notes card, the tabs bar, the grid and the footer are all white on white
      and read apart by their borders. A grey fill survives in exactly two
      places, where it marks something rather than decorating it — the table's
      own header row, and the composition lock banner — plus the small neutral
      chips. Do not "restore" a page-level wash.
    */
    <div
      className={cn(
        "flex flex-1 flex-col bg-white",
        // THE WHOLE PAGE RESERVES THE DRAWER'S WIDTH, not just the grid.
        //
        // ONE RESERVATION FOR THE ONE SLOT, whichever panel is in it (MP-691
        // AC14): the raw-material panel and the formula panel are the same
        // drawer, half the window wide, and `panelSelection` is the union that
        // can only name one of them at a time.
        //
        // The Composition tab's side panel is `position: fixed`
        // against the WINDOW, so it covers everything down the right-hand side
        // — the header's action buttons and the Lab notes card as much as the
        // grid. Reserving the width inside the tab (where it was first done)
        // shifted only the grid and the footer and left those two underneath
        // it. This element is the one that spans every block the drawer
        // overlaps, so the reservation belongs here.
        //
        // TRANSITIONED so the page travels with the drawer rather than
        // snapping a frame ahead of it, and `motion-safe` for the same reason
        // the drawer's own animation is: a reader who asked for no motion gets
        // the new width at once.
        "motion-safe:transition-[padding] motion-safe:duration-200 motion-safe:ease-out",
        // AND ONLY WHILE THE PANEL IS ACTUALLY RENDERED. The drawer lives in
        // a section's content, which Radix unmounts while another section is
        // active; keying the reservation on the selection alone squeezed the
        // whole page into its left half with nothing in the other one.
        // Formulation renders either panel; Regulatory › Screening (MP-727)
        // renders the raw-material panel only — so the second branch checks
        // the sub-tab as well, and Quality and History reserve nothing.
        panelSelection !== null &&
          (position.section === "formulation" ||
            (position.section === "regulatory" &&
              position.subTab === "screening" &&
              panelSelection.kind === "raw-material")) &&
          "xl:pr-[calc(50vw-0.5rem)]",
      )}
    >
      <FormulaDescriptionHeader
        formula={formula}
        referenceWeightG={composition.referenceWeightG}
        variant={desc.variant}
        project={desc.project}
        site={desc.site}
        formulator={desc.formulator}
        locked={desc.locked}
        canUnlock={canUnlock}
        statuses={desc.statuses}
        onChangeStatus={() => setStatusOpen(true)}
        onUnlock={() => setUnlockOpen(true)}
        onEdit={() => setEditOpen(true)}
        onNewFormula={openCreate}
      />

      {/* §4.5: a pre-mix whose composition can still be modified warns about its
          daughters up front, not only at unlock time. */}
      {formula.isPremix && !desc.locked ? (
        <div className="px-7 pt-4">
          <PremixImpactAlert
            daughters={desc.daughters}
            variantsById={variantsById}
            statuses={desc.statuses}
            // MP-691 AC14: a daughter's code opens that formula in the
            // Formulation section's read-only side panel, so "which formulas
            // does this change affect?" is answered without leaving this one.
            // Clickable from every section since MP-741: the handler opens
            // Formulation first (AC10).
            onOpenFormula={openFormulaPanel}
          />
        </div>
      ) : null}

      {/* The lab notebook sits between the header and the sections (MP-741 AC1):
          it is content about the whole formula, not about one section, and a
          formulator must be able to read or add a line without first choosing
          one. Collapsed, it costs one row — the composition grid it precedes
          (MP-690) stays the focus of the page. */}
      <div className="px-7 py-4">
        <FormulaNotesCard notes={formula.notes} onSave={desc.saveNotes} />
      </div>

      <FormulaDescriptionTabs
        formulaId={formula.id}
        composition={composition}
        procedures={procedures}
        locked={desc.locked}
        selection={panelSelection}
        onSelectionChange={setPanelSelection}
        position={position}
        onPositionChange={selectPosition}
        // The advanced raw-material search opens filtered to this formula's
        // site. `desc.site` is the resolved reference row, so this is the only
        // place that holds both the formula and the site CODE the modal filters
        // on — the formula itself carries only the id.
        siteCode={desc.site?.code ?? null}
        // MP-691 §5.3: on a formula that is itself a pre-mix, ticking a line's
        // "Not included" asks where the exclusion applies. The page already owns
        // the loaded formula for the §4.5 alert above, so the flag is threaded
        // from here rather than re-read inside the tab.
        isPremix={formula.isPremix}
        auditEvents={desc.auditEvents}
        auditTotal={desc.auditTotal}
        auditPage={desc.auditPage}
        auditPageSize={desc.auditPageSize}
        onAuditPageChange={desc.setAuditPage}
        onAuditPageSizeChange={(size) => {
          desc.setAuditPageSize(size)
          desc.setAuditPage(0)
        }}
        statuses={desc.statuses}
      />

      <ChangeStatusDialog
        open={statusOpen}
        onOpenChange={setStatusOpen}
        formula={formula}
        transitions={desc.transitions}
        activeSibling={desc.activeSibling}
        statuses={desc.statuses}
        onConfirm={desc.changeStatus}
      />
      <UnlockCompositionDialog
        open={unlockOpen}
        onOpenChange={setUnlockOpen}
        formula={formula}
        daughters={desc.daughters}
        variantsById={variantsById}
        statuses={desc.statuses}
        // The same trigger inside the dialog, which closes itself first (AC14):
        // a modal covers the panel it would otherwise open behind it.
        onOpenFormula={openFormulaPanel}
        onConfirm={desc.unlock}
      />
      <EditFormulaDialog
        open={editOpen}
        onOpenChange={setEditOpen}
        formula={formula}
        sites={desc.sites}
        teamMembers={desc.teamMembers}
        locked={desc.locked}
        onSubmit={desc.save}
      />
      {/* §3.1: opened from a Formula detail page, creation is pre-filled with the
          parent Variant context, which stays read-only. */}
      <CreateFormulaDialog
        open={createOpen}
        onOpenChange={setCreateOpen}
        variants={desc.variants}
        projects={desc.projects}
        sites={desc.sites}
        teamMembers={desc.teamMembers}
        statuses={desc.statuses}
        defaultFormulatorId={desc.currentFormulatorId}
        lockedVariantId={formula.variantId}
        onVariantCreated={desc.addVariant}
        onCreate={desc.create}
      />
    </div>
  )
}
