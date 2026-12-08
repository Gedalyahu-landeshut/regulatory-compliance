// src/domains/formulation/features/formulas/description/components/composition/composition-row.tsx
"use client"

import * as React from "react"
import {
  ChevronDown,
  ChevronRight,
  ChevronUp,
  GripVertical,
  PanelRight,
  Search,
  StickyNote,
  Trash2,
} from "lucide-react"
import { toast } from "sonner"
import { BatchStatusBadge } from "@/domains/raw-materials/features/batches-stock/components/batch-status-badge"
import { Button } from "@/shared/ui/button"
import { Checkbox } from "@/shared/ui/checkbox"
import { Input } from "@/shared/ui/input"
import { TableCell, TableRow } from "@/shared/ui/table"
import { cn } from "@/shared/lib/utils"
import { PremixBadge } from "../../../components/premix-badge"
import { SuggestInput } from "./suggest-input"
import { InciCell } from "./inci-cell"
import { cellId, rawMaterialTriggerId, visibleCompositionCell } from "./composition-cells"
import { FORMULA_PANEL_ID } from "./formula-panel"
import { RAW_MATERIAL_PANEL_ID } from "./raw-material-panel"
import {
  MAX_TEXT_LENGTH,
  PERCENTAGE_RANGE_MESSAGE,
} from "../../../lib/composition-bounds"
import { effectivePercent, isPremixLine, quantityG } from "../../../lib/composition-math"
import type { CompositionColumnId } from "../../../lib/composition-columns"
import type { PremixLineWarningCause } from "../../../lib/premix-rules"
import { getContrastColor } from "../../../lib/formula-status"
import { inciSummaryText } from "../../../lib/inci-names"
// The two answers to §5.3's level question, in the ONE wording the dialog that
// collects them and the (+) detail rows beneath this row also print.
import { NOT_INCLUDED_LEVEL_LABELS } from "../../../types"
import type {
  CompositionCandidate,
  FormulaLine,
  FormulaLineBatch,
  InciNameTypeId,
  InciNameTypeOption,
  PremixLinePrice,
  RawMaterialSiteData,
  SelectedFormula,
  SelectedRawMaterial,
  UpdateFormulaLinePatch,
} from "../../../types"

/** Shown on a row whose raw material has no association with the formula's site. */
const NO_SITE_CODE_MESSAGE = "No code for this site — price unavailable"

/**
 * AC15's two causes, in the user's words.
 *
 * Declared once as a record keyed by the cause, so the rule that DECIDES
 * (`lib/premix-rules.ts`) and the row that PRINTS cannot drift apart: adding a
 * third cause there is a type error here until it is given a sentence.
 */
const PREMIX_WARNING_MESSAGES: Record<PremixLineWarningCause, string> = {
  "missing-percentage": "An ingredient of this pre-mix has no percentage",
  "over-filled": "This pre-mix is over-filled: its QSP line would be below 0 %",
}

/**
 * The DOM id of a pre-mix line's code trigger (MP-691 AC14).
 *
 * `CompositionTab` focuses it again when the panel it opened closes, exactly as
 * it does the read-mode Raw material cell's trigger — which is why the id is
 * built by a function rather than inlined: the row hands it up with the
 * selection, and only one place may decide what it is.
 */
export function premixCodeTriggerId(rowId: string): string {
  return `ing-${rowId}-premix-code`
}

/** Shown on a row linked to a batch held at another site than the formula's (AC23). */
const LOT_OTHER_SITE_MESSAGE = "Lot from another site"

/** What a formulator types in the % cell to make a row the QSP row. */
const QSP_TOKEN = "QSP"

/**
 * How many functions the MP-733 Functions column prints before a `+N`.
 *
 * Three, the same cap `INCI_VISIBLE_LIMIT` puts on the INCI tail two columns
 * over: the two cells are the same kind of list in the same kind of space, and a
 * reader comparing them must not find one capped and the other not. Declared
 * here rather than imported from `lib/inci-names.ts` because it bounds a
 * different list — coupling them would make an INCI decision silently reshape
 * the Functions column.
 */
const FUNCTIONS_VISIBLE_LIMIT = 3

// `MAX_TEXT_LENGTH` caps the Phase and Lot inputs so the cell cannot produce a
// value the server would have to refuse; the bound is declared once in
// `lib/composition-bounds.ts`.

interface CompositionRowProps {
  row: FormulaLine
  /** 1-based position in the whole grid, recomputed after every reorder. */
  rowNumber: number
  /**
   * Everything the grid shows about this row's raw material — MP-733's six
   * optional columns (Supplier, Manufacturer, CAS, Functions, Internal status,
   * Origins) included — or undefined for a pre-mix line (which has no raw
   * material) and for a material the source does not know.
   */
  siteData: RawMaterialSiteData | undefined
  /**
   * MP-733 — whether a column is currently rendered. EVERY cell below is behind
   * it, so the row always renders exactly the grid's `<colgroup>` columns, in
   * the same order.
   */
  isVisible: (id: CompositionColumnId) => boolean
  referenceWeightG: number
  /** The QSP row's derived percentage, or null when the formula has none. */
  qspPercent: number | null
  /**
   * The label this row's phase is SHOWN under — the local MP-723 rename when
   * there is one, and `row.phase` otherwise.
   *
   * AC6: renaming a phase from its header makes every one of its lines carry the
   * new name, this Phase cell included. It arrives as a prop because the overlay
   * is keyed by phase ID and only the controller above holds it. The WRITE path
   * is unchanged — a commit still sends the typed label through `onPatch`.
   */
  phaseLabel: string
  /** Phase labels already used in this formula, offered as completions. */
  phaseSuggestions: string[]
  /** The INCI name type the column header selects — EU, US or an alias type (AC18). */
  inciNameTypeId: InciNameTypeId
  /** The selector's options, so a muted fallback can name the type it fell back from. */
  inciNameTypeOptions: readonly InciNameTypeOption[]
  /** The formula's industrial site — what a linked batch's site is compared with (AC23). */
  industrialSiteId: string
  /**
   * MP-691: the price verdict of this line when it references a pre-mix — the
   * SAME verdict the cost footer reads, so the Price cell and the footer's
   * excluded list cannot disagree (AC4). Undefined on a raw-material row.
   */
  premixPrice: PremixLinePrice | undefined
  /**
   * The referenced pre-mix's OWN total, as entered. The row warns when it is not
   * 100 % (AC5). Undefined on a raw-material row, or while the tree resolves.
   */
  premixTotalPercent: number | undefined
  /**
   * MP-691 AC15: why this pre-mix line's figures are incomplete — an ingredient
   * with no percentage typed, or an over-filled pre-mix — at ANY level of the
   * tree, or undefined when there is nothing to warn about.
   *
   * Resolved ONCE PER TREE by `CompositionTab` and handed down like
   * `premixPrice` and `premixTotalPercent` beside it, rather than walked here:
   * a row must not re-walk a five-level tree on every render.
   *
   * IT CHANGES NO PRICE. The line is still priced from the figures entered
   * (AC15, AC16); this only names what makes that price unreliable.
   */
  premixWarningCause: PremixLineWarningCause | undefined
  /**
   * Whether the FORMULA BEING EDITED is itself a pre-mix. The only thing that
   * decides whether ticking "Not included" asks for the level (AC11).
   */
  isPremixFormula: boolean
  /** Whether this line's (+) detail is open. */
  expanded: boolean
  /** Whether it has a resolved tree to open at all. */
  canExpand: boolean
  onToggleExpand: (rowId: string) => void
  /**
   * Ticking "Not included" on a pre-mix formula's line: ask the level. The tab
   * owns the dialog and writes only once an answer is given (AC11).
   */
  onRequestNotIncludedLevel: (rowId: string) => void
  /**
   * The row renders values, not inputs: no editable cell, no magnifier, no
   * grip, no ↑/↓/delete buttons and no Delete shortcut.
   *
   * ONE boolean for the TWO independent sources `CompositionTab` collapses —
   * the §4.4 status lock and the tab's Read mode. The row cannot tell them
   * apart and does not need to: every decision below is the same either way,
   * and only the lock carries a MESSAGE, which stays in the tab's banner.
   *
   * Not to be confused with the `readOnlyCell` class below, which styles the
   * cells that are never editable (Qty, Price, INCI) as well as these.
   */
  readOnly: boolean
  canMoveUp: boolean
  canMoveDown: boolean
  /** True while this row is the drag source, for the dimmed styling. */
  dragging: boolean
  /**
   * The side panel is open on THIS row's subject — its raw material, or (MP-691
   * AC14) the pre-mix it references — which the row marks with a quiet tint so
   * it is obvious which line the panel describes.
   *
   * It is matched on the SUBJECT, not on the row that opened the panel: a
   * formula may legitimately hold the same raw material, or the same pre-mix, on
   * two lines, and the panel describes the subject, so both are marked.
   */
  panelOpen: boolean
  /** AC3 — this line carries an instruction, so its trigger is styled for it. */
  hasInstruction: boolean
  /** The instruction itself, shown on hover through the trigger's `title` (AC3). */
  instructionText: string
  /** The instruction area under this row is open. */
  instructionOpen: boolean
  /** Opens or closes this line's instruction area. */
  onToggleInstruction: (rowId: string) => void
  /**
   * Opens the side panel on this row's raw material (read mode only).
   *
   * The ROW ID travels with it so the owner can put focus back on this
   * trigger when the panel closes; the material is passed whole because the row
   * has already resolved all three fields the panel's header needs.
   */
  onOpenRawMaterial: (rowId: string, material: SelectedRawMaterial) => void
  /**
   * Opens the read-only FORMULA panel on this line's pre-mix (MP-691 AC14), in
   * read mode AND in edit mode: the code cell is never an input, so there is
   * nothing for the trigger to displace.
   *
   * The TRIGGER'S OWN DOM ID travels with it, so focus returns to this exact
   * element on close without the owner having to know how the id is built.
   */
  onOpenFormula: (triggerId: string, formula: SelectedFormula) => void
  /** Resolves false when the edit was refused or failed and nothing was written. */
  onPatch: (rowId: string, patch: UpdateFormulaLinePatch) => Promise<boolean>
  /**
   * AC8 — asked BEFORE a phase commit is written. Resolves TRUE when the write
   * may proceed, FALSE when the user cancelled losing a phase that would be left
   * with no line and has an operating procedure. On FALSE the cell is put back
   * and nothing is written.
   */
  onConfirmPhaseChange: (rowId: string, nextPhase: string) => Promise<boolean>
  /** Resolves false when the write was refused — the name draft is put back. */
  onSelectCandidate: (rowId: string, candidate: CompositionCandidate) => Promise<boolean>
  /** Raw materials AND pre-mixes in one list, each marked (AC1). */
  onSearchCandidates: (query: string) => Promise<CompositionCandidate[]>
  /** The batches of a raw material at the formula's site, matching `query` (AC20). */
  onLoadLotOptions: (rawMaterialId: string, query: string) => Promise<FormulaLineBatch[]>
  onOpenAdvancedSearch: (rowId: string) => void
  onRequestDelete: (row: FormulaLine) => void
  onMove: (rowId: string, direction: -1 | 1) => void
  /** Enter / Tab in the % cell: continue to the next row, creating one if needed. */
  onAdvanceFromPercent: (rowId: string) => void
  /**
   * A phase write has LANDED. Reported for every commit path — Enter, blur/Tab
   * and the suggestion click — because a phase change can move the row to
   * another position, and only the tab knows where focus should end up.
   */
  onPhaseCommitted: (rowId: string) => void
  onDragStart: (rowId: string) => void
  onDragEnd: () => void
  onDropOn: (rowId: string) => void
}

export function CompositionRow({
  row,
  rowNumber,
  siteData,
  isVisible,
  referenceWeightG,
  qspPercent,
  phaseLabel,
  phaseSuggestions,
  inciNameTypeId,
  inciNameTypeOptions,
  industrialSiteId,
  premixPrice,
  premixTotalPercent,
  premixWarningCause,
  isPremixFormula,
  expanded,
  canExpand,
  onToggleExpand,
  onRequestNotIncludedLevel,
  readOnly,
  canMoveUp,
  canMoveDown,
  dragging,
  panelOpen,
  hasInstruction,
  instructionText,
  instructionOpen,
  onToggleInstruction,
  onOpenRawMaterial,
  onOpenFormula,
  onPatch,
  onConfirmPhaseChange,
  onSelectCandidate,
  onSearchCandidates,
  onLoadLotOptions,
  onOpenAdvancedSearch,
  onRequestDelete,
  onMove,
  onAdvanceFromPercent,
  onPhaseCommitted,
  onDragStart,
  onDragEnd,
  onDropOn,
}: CompositionRowProps) {
  // Draft state for the four text cells. The row is the source of truth; these
  // hold what the user is typing until it is committed on blur or Enter, so a
  // rejected write can be rolled back to the stored value.
  //
  // The RM-code draft is the one whose stored value does NOT live on the row:
  // a raw material's code is site-dependent, so it is resolved per site into
  // `siteData` and the row only holds the material id. That makes no difference
  // to the drafting model — the cell re-seeds from whatever the store currently
  // says the code is, exactly as the other three re-seed from their row field.
  const storedRmCode = siteData?.rawMaterialSiteCode ?? ""
  // The Lot cell shows the LINKED batch's lot number when there is one (AC21),
  // and the typed lot otherwise. Either way it is the text the cell re-seeds
  // from and compares a commit against.
  const storedLot = lotText(row)
  // THE PHASE CELL DRAFTS FROM `phaseLabel` — the label of the GROUP this row is
  // rendered in, which a rename from the phase header (AC6) has already updated
  // on every one of its lines, this cell included. It is what the cell displays
  // and re-seeds from; the write still sends whatever was typed.
  const [phaseDraft, setPhaseDraft] = React.useState(phaseLabel)
  const [nameDraft, setNameDraft] = React.useState(row.commercialName)
  const [codeDraft, setCodeDraft] = React.useState(storedRmCode)
  const [lotDraft, setLotDraft] = React.useState(storedLot)
  const [percentDraft, setPercentDraft] = React.useState(() => formatPercentInput(row))
  /** Armed by pressing the grip; HTML5 drag only starts from the handle. */
  const [dragArmed, setDragArmed] = React.useState(false)

  /**
   * DISARMS on the mouseup that ends the press, wherever that lands.
   *
   * `dragend` alone is not enough: a plain click on the grip — a natural thing
   * to do, it looks like a handle — never fires one, and the row then stayed
   * `draggable` for the rest of its life. A later press-and-drag anywhere in
   * it, including selecting text in a read-only cell, moved the line AND
   * made it adopt the target row's phase.
   *
   * Listening on the document rather than on the row is what covers a press
   * that is released somewhere else. A real HTML5 drag dispatches no mouseup
   * at all, so this cannot cancel one in progress — `dragend` ends those. The
   * grip's `mouseleave` is deliberately NOT used for this: it can fire on the
   * very move that starts the drag, and disarming there would stop the drag
   * from ever beginning. Attached only while armed.
   */
  React.useEffect(() => {
    if (!dragArmed) return
    const disarm = () => setDragArmed(false)
    document.addEventListener("mouseup", disarm)
    return () => document.removeEventListener("mouseup", disarm)
  }, [dragArmed])

  // The stored row is authoritative: whenever a stored value changes — a save
  // landed, a duplication filled the row, the site was switched — that draft is
  // re-seeded from it. This is React's documented "adjust state when a prop
  // changes" pattern: the comparison and the setState happen during render, so
  // there is no effect and no intermediate frame showing the old value. Deriving
  // this in an effect instead would render one frame of stale text after every
  // write.
  //
  // FIVE INDEPENDENT COMPARISONS, ONE PER CELL, and that is the point. Keying
  // them on a signature of all the stored fields meant a write landing on ANY
  // field reset ALL of them — so a phase committed with Enter, resolving
  // while the formulator had already typed into the same row's Lot cell,
  // discarded those characters once a write took a network round trip. A
  // cell's draft may now only be overwritten by ITS OWN stored value changing.
  //
  // A REFUSED EDIT CHANGES NOTHING STORED, so none of this can roll one back:
  // that is `patchOrRevert`'s job below, which re-seeds the one draft it wrote
  // from.
  const [syncedPhase, setSyncedPhase] = React.useState(phaseLabel)
  if (syncedPhase !== phaseLabel) {
    setSyncedPhase(phaseLabel)
    setPhaseDraft(phaseLabel)
  }
  const [syncedName, setSyncedName] = React.useState(row.commercialName)
  if (syncedName !== row.commercialName) {
    setSyncedName(row.commercialName)
    setNameDraft(row.commercialName)
  }
  const [syncedLot, setSyncedLot] = React.useState(storedLot)
  if (syncedLot !== storedLot) {
    setSyncedLot(storedLot)
    setLotDraft(storedLot)
  }
  // The RM-code cell re-seeds when the RESOLVED code changes, which covers the
  // two ways it can: the row was given a different raw material, or the formula's
  // industrial site changed and every code was re-resolved against it.
  const [syncedRmCode, setSyncedRmCode] = React.useState(storedRmCode)
  if (syncedRmCode !== storedRmCode) {
    setSyncedRmCode(storedRmCode)
    setCodeDraft(storedRmCode)
  }
  // The % cell's stored value is `(percentage, isQsp)` rendered as one string —
  // the same string the input shows — so that clearing a QSP flag is seen as a
  // change even when `percentage` stays null.
  const storedPercent = formatPercentInput(row)
  const [syncedPercent, setSyncedPercent] = React.useState(storedPercent)
  if (syncedPercent !== storedPercent) {
    setSyncedPercent(storedPercent)
    setPercentDraft(storedPercent)
  }

  /**
   * Writes a patch and puts the cell back when the store refuses it.
   *
   * The server refuses a second QSP row, an out-of-range percentage, a write on
   * a locked formula and more. A refusal writes nothing, so without this the
   * cell would keep rendering a value the composition does not contain — and
   * the footer total would contradict it.
   * `row` is the row as it was when the edit started, which is precisely the
   * value to return to.
   */
  const patchOrRevert = (patch: UpdateFormulaLinePatch, revert: () => void) => {
    void onPatch(row.id, patch).then((written) => {
      if (!written) revert()
    })
  }

  const revertPhase = () => setPhaseDraft(phaseLabel)
  const revertLot = () => setLotDraft(storedLot)
  const revertPercent = () => setPercentDraft(formatPercentInput(row))

  /**
   * The value a keyboard commit has just written, per cell.
   *
   * Enter in the Phase and % cells commits and then MOVES FOCUS, and
   * `element.focus()` fires `focusout` on the cell being left synchronously —
   * so its blur handler would commit the very same draft a second time, before
   * the first write has resolved and re-seeded `row`. Two writes, two audit
   * entries, and for a refused edit two identical toasts.
   *
   * `lot` is the same guard for PICKING a Lot suggestion: the pick writes the
   * batch's lot number into the cell and links the batch, and a blur arriving
   * before that write lands would otherwise commit the same text as a TYPED lot
   * — unlinking the batch it had just linked.
   *
   * The value is stored rather than a bare flag: a blur carrying a DIFFERENT
   * value is a genuine second edit and must still commit.
   */
  const committedByKeyRef = React.useRef<{
    phase: string | null
    percent: string | null
    lot: string | null
  }>({
    phase: null,
    percent: null,
    lot: null,
  })

  /**
   * Commits the phase cell, TRIMMED.
   *
   * Grouping and order normalisation key on the raw label, so `A` and `A ` would
   * be two phases: two headers both reading "Phase A", each with a partial
   * subtotal. Case is deliberately NOT folded — whether `a` and `A` are the same
   * phase is a product decision, not this component's.
   *
   * A LANDED WRITE IS REPORTED UP, from here rather than from any one key
   * handler, so that every path that changes the label — Enter, blur/Tab and a
   * suggestion click — is covered by the same single call. A write that moves
   * the row to another position takes its DOM node with it, and the tab uses
   * this to put focus back if the browser dropped it on that move. A refused
   * write moved nothing, so it only reverts.
   */
  const commitPhase = (value: string) => {
    const phase = value.trim()
    setPhaseDraft(phase)
    // Unchanged against the label the cell is SHOWING: re-typing the name the
    // formulator can read is a no-op, not an edit.
    if (phase === phaseLabel) return
    // AC8 — the write is offered to the tab first, which asks for confirmation
    // when it would leave a phase with no line AND that phase has an operating
    // procedure (the server deletes an emptied phase, taking the procedure with
    // it). Cancel leaves everything unchanged: the cell goes back and nothing
    // is written.
    void onConfirmPhaseChange(row.id, phase).then((proceed) => {
      if (!proceed) {
        revertPhase()
        return
      }
      void onPatch(row.id, { phase }).then((written) => {
        if (!written) {
          revertPhase()
          return
        }
        onPhaseCommitted(row.id)
      })
    })
  }

  // The SAME derivation the total, the phase subtotals and the cost use, so a
  // percentage typed into a row with no raw material yet reads as nothing here
  // too instead of quietly showing a quantity nothing else counts.
  const percent = effectivePercent(row, qspPercent)
  const hasMaterial = row.rawMaterialId !== null
  const missingAtSite =
    hasMaterial && siteData !== undefined && siteData.rawMaterialSiteCode === null
  /**
   * MP-691: this line references a pre-mix, so most of its cells read
   * differently — the RM code and INCI cells are empty, the Price comes from the
   * pre-mix's own ingredients, and the Lot takes free text only.
   *
   * Asked of the ONE derivation site the math, the hook and the (+) rows all
   * use, so the row and the cost can never disagree about what a line is.
   */
  const isPremixRow = isPremixLine(row)
  /**
   * AC5: the referenced pre-mix does not total 100 %. Its proportions are used
   * AS ENTERED — nothing is normalised — so the row says so rather than quietly
   * weighing 95 % of what the formulator may expect. Compared with a tolerance,
   * because the total is a stored decimal.
   */
  const premixTotalOff =
    isPremixRow && premixTotalPercent !== undefined && Math.abs(premixTotalPercent - 100) > 0.005
  // AC23: the linked batch is held at a different site from the formula's.
  const lotFromOtherSite =
    row.batch !== null && industrialSiteId.length > 0 && row.batch.siteId !== industrialSiteId

  // These two are MEMOIZED ON PURPOSE. `SuggestInput` re-runs its debounced
  // fetch whenever the supplier function's identity changes; an inline arrow
  // would get a new identity on every render, and every fetch result causes a
  // render — so the two would chase each other in a 200 ms loop for as long as
  // the list stayed open.
  const rawMaterialId = row.rawMaterialId
  const suggestPhases = React.useCallback(
    async (query: string) =>
      phaseSuggestions.filter((p) => p.toLowerCase().includes(query.trim().toLowerCase())),
    [phaseSuggestions],
  )
  const suggestLots = React.useCallback(
    async (query: string): Promise<FormulaLineBatch[]> => {
      // A BATCH BELONGS TO A RAW MATERIAL. A pre-mix line's Lot is free text
      // only (ticket §Other columns), so no supplier is consulted and the
      // suggestion list never opens on such a row — rather than offering the
      // batches of a material this line does not reference.
      if (isPremixRow || !rawMaterialId) return []
      return onLoadLotOptions(rawMaterialId, query)
    },
    [isPremixRow, rawMaterialId, onLoadLotOptions],
  )

  /**
   * What the side panel needs to show this row's material, or null when the row
   * has none to show.
   *
   * Built here so the read-mode cell below does not have to re-narrow
   * `row.rawMaterialId`, and built from values the row ALREADY holds — the id
   * and name from the line, the code as resolved for this formula's industrial
   * site — so opening the panel costs no request. An empty row stays the plain
   * "—" span it has always been.
   */
  const panelMaterial: SelectedRawMaterial | null =
    rawMaterialId !== null && row.commercialName.length > 0
      ? { id: rawMaterialId, name: row.commercialName, code: storedRmCode }
      : null

  /** Blur commit for the % cell: skipped when Enter just committed this exact draft. */
  const commitPercentOnBlur = () => {
    if (committedByKeyRef.current.percent === percentDraft) {
      committedByKeyRef.current.percent = null
      return
    }
    commitPercent()
  }

  const commitPercent = () => {
    const raw = percentDraft.trim()
    if (raw.toUpperCase() === QSP_TOKEN) {
      if (!row.isQsp) patchOrRevert({ isQsp: true, percentage: null }, revertPercent)
      return
    }
    if (raw.length === 0) {
      if (row.percentage !== null || row.isQsp) {
        patchOrRevert({ isQsp: false, percentage: null }, revertPercent)
      }
      return
    }
    const parsed = Number(raw.replace(",", "."))
    // A weight fraction of a formula is a finite number between 0 and 100.
    // `Number.isNaN` alone would let `1e999` (Infinity) and both signs of
    // nonsense through: a negative row cancels a positive one, so the total
    // could read exactly 100.00 on a composition that cannot be weighed. The
    // server enforces the same bound; this check only saves a round trip.
    if (!Number.isFinite(parsed) || parsed < 0 || parsed > 100) {
      // Not a usable percentage and not "QSP": discard the keystrokes rather
      // than storing something the grid cannot total.
      //
      // AND SAY SO. This used to revert in silence, which is indistinguishable
      // from the cell having lost the keystrokes — every server refusal
      // toasts, so a client-side one that does not reads as a bug rather than
      // as a rule.
      toast.error(PERCENTAGE_RANGE_MESSAGE)
      revertPercent()
      return
    }
    if (parsed !== row.percentage || row.isQsp) {
      patchOrRevert({ isQsp: false, percentage: parsed }, revertPercent)
    }
  }

  const handlePercentKeyDown = (event: React.KeyboardEvent<HTMLInputElement>) => {
    // Enter and Tab both continue to the first editable cell the next row really
    // renders — its Phase cell, its Raw material cell when the Phase column is
    // hidden, or its % cell when that next row is also a pre-mix line (MP-733;
    // the tab resolves the target against the columns AND the row) — creating
    // that row when this is the last one. Tab is the one place in the grid where
    // the browser's focus order is overridden, because writing a formula top to
    // bottom must not require reaching for the mouse at the last row.
    if (event.key === "Enter" || (event.key === "Tab" && !event.shiftKey)) {
      event.preventDefault()
      // Recorded BEFORE the move: `onAdvanceFromPercent` can focus the next
      // cell synchronously, and that focus change fires this input's blur
      // handler in the same tick.
      committedByKeyRef.current.percent = percentDraft
      commitPercent()
      onAdvanceFromPercent(row.id)
    }
  }

  /**
   * Delete removes the row — but only when focus is not in a text field, where
   * Delete must keep deleting characters. In practice that means the row action
   * buttons, which are the only Delete-free focus a row has.
   *
   * Inert while the row is `readOnly` (the §4.4 lock, or Read mode), where
   * those buttons are not rendered at all — the guard is kept rather than left
   * to the absent buttons, since the handler sits on the ROW and any focus
   * inside it would otherwise reach this.
   */
  const handleRowKeyDown = (event: React.KeyboardEvent<HTMLTableRowElement>) => {
    if (readOnly || event.key !== "Delete") return
    const target = event.target
    if (target instanceof HTMLInputElement || target instanceof HTMLTextAreaElement) return
    event.preventDefault()
    onRequestDelete(row)
  }

  /**
   * Every read-mode cell's base.
   *
   * PRIMARY, not a mid-grey. The text ramp on this page is three roles —
   * `text-slate-900` for content, `text-slate-600` for labels and captions,
   * `text-slate-400` for placeholders and decoration — and a cell's value is
   * content whichever column it sits in. Emphasis inside a row is carried by
   * WEIGHT (`font-medium` / `font-semibold` on the cells that take it), which
   * is why none of them re-declare a colour any more.
   */
  const readOnlyCell = "px-2 py-1 text-[12px] text-slate-900"

  // NO WIDTH CLASSES ON THESE CELLS. The grid is `table-fixed` and its
  // `<colgroup>` is the single source of truth for every column's width (see
  // `lib/composition-columns.ts`), so the `w-10` / `w-32` / `w-40` / `w-28` /
  // `w-36` / `min-w-[…]` classes these cells used to carry are gone. Under
  // `table-fixed` only the first row can influence a column anyway, and leaving
  // them would reinstate exactly the "declared, then silently overridden" state
  // that made every column look the same.

  return (
    <TableRow
      draggable={dragArmed && !readOnly}
      onDragStart={() => onDragStart(row.id)}
      onDragEnd={() => {
        setDragArmed(false)
        onDragEnd()
      }}
      onDragOver={(event: React.DragEvent<HTMLTableRowElement>) => {
        // A drop target must cancel dragover, or the browser refuses the drop.
        if (!readOnly) event.preventDefault()
      }}
      onDrop={(event: React.DragEvent<HTMLTableRowElement>) => {
        if (readOnly) return
        event.preventDefault()
        onDropOn(row.id)
      }}
      onKeyDown={handleRowKeyDown}
      // THE MARK IS ONE BACKGROUND CLASS, and that is deliberate: it cannot
      // interfere with the drag-and-drop (which reads `draggable` and the drag
      // events, not the class list) and it does not fight the row's own
      // `hover:bg-muted/50`, since a hover variant and a plain background are
      // different declarations rather than a `cn` conflict — hovering a marked
      // row still highlights it as normal.
      className={cn("align-middle", dragging && "opacity-40", panelOpen && "bg-blue-50/70")}
    >
      {/* `#` — NOT HIDEABLE (MP-733, PO 2026-10-24): this cell carries the drag
          grip, so hiding the column would take the mouse reorder with it. The
          `isVisible` guard is kept all the same, so every cell in this row reads
          the same way and a later change of mind is one flag in the column
          table. */}
      {isVisible("index") ? (
        <TableCell className="px-1 py-1 text-center text-[11px] text-slate-400">
          <div className="flex items-center gap-0.5">
            {readOnly ? null : (
              <span
                // The grip arms the drag; the row itself carries the drag events,
                // so the rest of the row stays selectable text.
                onMouseDown={() => setDragArmed(true)}
                className="cursor-grab text-slate-400 hover:text-slate-600"
                aria-hidden
              >
                <GripVertical className="h-3.5 w-3.5" />
              </span>
            )}
            <span>{rowNumber}</span>
          </div>
        </TableCell>
      ) : null}

      {/* Phase */}
      {isVisible("phase") ? (
      <TableCell className="px-1 py-1">
        {readOnly ? (
          <span className={readOnlyCell}>{phaseLabel || "—"}</span>
        ) : (
          <SuggestInput<string>
            id={cellId(row.id, "phase")}
            aria-label={`Phase, row ${rowNumber}`}
            value={phaseDraft}
            minChars={0}
            maxLength={MAX_TEXT_LENGTH}
            placeholder="Phase"
            onValueChange={setPhaseDraft}
            onCommit={(value) => {
              // Blur. Skipped when the Enter below has just committed this
              // exact text and moved focus, which fires this blur in the same
              // tick — before the write has resolved, so `commitPhase`'s own
              // "unchanged" guard cannot see it yet.
              if (committedByKeyRef.current.phase === value.trim()) {
                committedByKeyRef.current.phase = null
                return
              }
              commitPhase(value)
            }}
            getSuggestions={suggestPhases}
            getKey={(p) => p}
            getLabel={(p) => p}
            renderSuggestion={(p) => <span className="font-medium text-slate-900">{p}</span>}
            onSelect={(p) => commitPhase(p)}
            onUnhandledKeyDown={(event) => {
              // Enter continues into the Raw Material cell — the next thing a
              // formulator types when writing a line. It reaches this handler
              // because the phase list highlights nothing until the user picks
              // with ↑/↓: a phase label is free text, so Enter must commit what
              // was typed, not a substring match of it.
              //
              // This placement is made BEFORE the write resolves, and survives
              // it: the grid renders one flat keyed list, so relabelling a row
              // in place no longer rebuilds it. When the label moves the row to
              // a different POSITION the browser does drop focus with the moved
              // node — `commitPhase`'s `onPhaseCommitted` is what puts it back,
              // on this same cell.
              //
              // THE ONE IN-ROW PLACEMENT, and it is resolved exactly as the
              // tab's are (MP-733): this Enter is `preventDefault`ed, so aiming
              // at a cell this row does not render would strand the cursor
              // here. A PRE-MIX line renders no Raw material input (MP-691), so
              // on one of those the walk continues to the % cell; a hidden
              // Raw material column would do the same.
              if (event.key === "Enter") {
                event.preventDefault()
                committedByKeyRef.current.phase = phaseDraft.trim()
                commitPhase(phaseDraft)
                document
                  .getElementById(
                    cellId(row.id, visibleCompositionCell("rm", isVisible, isPremixRow)),
                  )
                  ?.focus()
              }
            }}
          />
        )}
      </TableCell>
      ) : null}

      {/* Raw material — three cells in one. A PRE-MIX line (MP-691) is always
          read-only with the (+) that opens its ingredients; a raw-material line
          is a BUTTON that opens the material in the side panel while the grid is
          read-only, and a search input while it is editable.

          A PRE-MIX LINE OPENS A DIFFERENT PANEL, and that is what `isPremixRow`
          being tested first now selects. The RAW-MATERIAL panel composes the
          raw-materials domain's Composition, Origin & sustainability and
          Documents sections, each of which fetches by `rawMaterialId`; a pre-mix
          is a FORMULA and has no raw-material id (the reference is
          `premixFormulaId`), so those sections would have nothing to fetch and
          raw-material sections shown for a formula would state something false
          about it. That is still true — and it is why MP-691's AC14 added a
          FORMULA panel rather than reusing this one. The pre-mix line's trigger
          is its CODE CHIP below, in both modes, and it opens that formula
          read-only beside the grid; the (+) beside the chip still answers the
          other question, what this pre-mix contributes to THIS formula.

          THE (+) IS OUTSIDE THE `readOnly` GATE, like the column resize handles
          and the INCI name selector: expanding shows what is already stored and
          writes nothing, so it stays available whichever source made the grid
          read-only — the §4.4 status lock or Read mode. What read-only takes
          away on a pre-mix line is the ability to CHANGE the reference, and that
          cell is the `SuggestInput` below, which a pre-mix line never renders
          anyway.

          IT OPENS THE PANEL BESIDE THE GRID; it no longer opens a new tab. The
          grid gives up half its width to a container showing that material's
          Composition, Origin & sustainability and Documents, and the row is
          tinted for as long as the panel describes it. The new-tab route to
          `/raw-materials/{id}` is still offered — from the panel's own "Open
          full page" link — so nothing is taken away, but a reader comparing
          lines no longer loses the formula to do it.

          ONLY IN READ MODE, and that is a product decision, not a limitation:
          in edit mode the cell IS a text input, which cannot also be a button,
          and the PO declined a second icon in a cell that already carries the
          magnifier. A status-locked formula therefore gets the trigger too —
          `readOnly` is the one boolean here — which is the right outcome: a
          validated composition is exactly what a reader reads from. Opening the
          panel changes neither `mode` nor `readOnly`.

          IT KEEPS THE LINK'S PLACE IN THE TAB ORDER: a native button in the
          same cell, so the keyboard reaches it exactly where it reached the
          link. `PanelRight` replaces the external-link glyph, because the
          gesture now opens a side panel rather than leaving the page.

          A BARE `<button>`, not the shared `Button`, for the same reason the
          dialogs in this feature render their option rows that way: the cell is
          a line of table text, and `Button` would have to have its height,
          padding, centring, radius and type scale all overridden to become
          one. */}
      {isVisible("rawMaterial") ? (
      <TableCell className="px-1 py-1">
        {isPremixRow ? (
          <div className="flex items-start gap-1">
            <Button
              type="button"
              variant="ghost"
              size="icon"
              // Out of the tab order for the same reason as the advanced-search
              // magnifier beside it: the documented walk addresses CELLS
              // (Phase -> Raw material -> RM code -> % -> Lot), and a disclosure
              // is not one of them — it would add a stop before this row's Raw
              // material content on every pre-mix row. It is reachable by mouse
              // and keeps its accessible name.
              //
              // THE CODE CHIP BESIDE IT IS A TAB STOP, and deliberately so: it
              // IS this row's Raw material content, inside the very cell the
              // walk's "Raw material" step names, and the RM code cell renders
              // nothing at all on a pre-mix row. So in edit mode a pre-mix row
              // offers FOUR of the walk's stops (Phase, this cell's chip, %,
              // Lot) against a raw-material row's five: the chip occupies a stop
              // the row already had, and nothing was added to the walk. (The
              // "Not included" checkbox and the row actions are native stops on
              // every row and were never part of the cell model — see their own
              // comments below.)
              tabIndex={-1}
              className="mt-0.5 h-6 w-6 shrink-0 text-slate-400 hover:text-slate-900"
              disabled={!canExpand}
              aria-expanded={expanded}
              aria-label={`${expanded ? "Hide" : "Show"} the ingredients of ${
                row.premixCode || "this pre-mix"
              }, row ${rowNumber}`}
              title={
                canExpand
                  ? "Show this pre-mix's ingredients (read-only)"
                  : "Loading this pre-mix's ingredients…"
              }
              onClick={() => onToggleExpand(row.id)}
            >
              {expanded ? (
                <ChevronDown className="h-3.5 w-3.5" />
              ) : (
                <ChevronRight className="h-3.5 w-3.5" />
              )}
            </Button>
            <div className="flex min-w-0 flex-col gap-0.5 py-0.5">
              <span className="flex items-center gap-1.5">
                {/* THE PRE-MIX CODE OPENS THE PRE-MIX (MP-691 AC14), read-only,
                    in the panel beside the grid — and in BOTH modes, because on
                    a pre-mix row this cell is never an input in either of them:
                    the `SuggestInput` below belongs to the raw-material branch,
                    which `isPremixRow` has already taken the row past. There is
                    nothing for the trigger to displace, and no gesture anywhere
                    on this row changes the line's reference — replacing a
                    pre-mix means deleting the line and picking again on an empty
                    one.

                    THAT REVERSES THIS FEATURE'S EARLIER "a pre-mix line is not
                    a panel trigger", and the reason it can be reversed is that
                    the panel is no longer the same panel. The raw-material
                    panel's three sections each fetch by `rawMaterialId`, which
                    a pre-mix has not got; this is a FORMULA's own panel, and
                    what it shows is that formula's own composition — which is
                    exactly what a reader clicking a formula code is asking for.

                    THE (+) BESIDE IT STILL ANSWERS THE OTHER QUESTION. The
                    disclosure shows what this pre-mix contributes to THIS
                    formula, compounded level by level; the panel shows the
                    pre-mix as its own formula. Both are read-only and neither
                    replaces the other.

                    A BARE `<button>`, not the shared `Button`, for the reason
                    the Raw material cell's trigger is one: the cell is a line of
                    table text, and `Button`'s height, padding, centring, radius
                    and type scale would all have to be overridden away. The chip
                    keeps its own classes, so nothing about the cell's size or
                    rhythm moves. */}
                <button
                  type="button"
                  id={premixCodeTriggerId(row.id)}
                  title={`Open ${row.premixName || row.premixCode || "this pre-mix"} (read-only)`}
                  aria-expanded={panelOpen}
                  // Only while the panel is actually rendered: `aria-controls`
                  // pointing at an absent element says nothing true.
                  aria-controls={panelOpen ? FORMULA_PANEL_ID : undefined}
                  onClick={() =>
                    onOpenFormula(premixCodeTriggerId(row.id), {
                      id: row.premixFormulaId ?? "",
                      name: row.premixName,
                      code: row.premixCode,
                      // A LINE CARRIES NEITHER OF THESE. `FormulaLine` holds the
                      // pre-mix's code and name only, so the panel's own
                      // formula-by-id read supplies the status and the site —
                      // which is why `SelectedFormula` documents those fields as
                      // possibly "". Nothing is invented here to fill them.
                      status: "",
                      industrialSiteName: "",
                    })
                  }
                  className="rounded-md bg-slate-100 px-1.5 py-0.5 font-mono text-[10.5px] font-semibold text-slate-600 underline decoration-slate-400 underline-offset-2 hover:text-blue-700 hover:decoration-blue-400"
                >
                  {row.premixCode || "—"}
                </button>
                <span className="truncate text-[12px] font-medium text-slate-900">
                  {row.premixName || "—"}
                </span>
                <PremixBadge className="shrink-0 text-[10px]" />
              </span>
              {premixTotalOff && premixTotalPercent !== undefined ? (
                <span className="text-[11px] font-medium leading-tight text-amber-700">
                  Pre-mix total is {premixTotalPercent.toFixed(2)} % — its proportions are used as
                  entered
                </span>
              ) : null}
              {/* AC15'S CAUSE NOTE: the SAME slot, the SAME amber register and
                  the SAME typography as the "Pre-mix total is … %" note above
                  it, and it JOINS that note rather than replacing it. The two
                  state different facts — how much the pre-mix totals, and that a
                  figure it is priced from is missing or impossible — and both
                  can be true at once, so neither is conditional on the other.

                  THE LINE'S PRICE IS UNTOUCHED (AC15, AC16): it is still
                  computed from the figures entered, and this only names what
                  makes it unreliable. */}
              {premixWarningCause !== undefined ? (
                <span className="text-[11px] font-medium leading-tight text-amber-700">
                  {PREMIX_WARNING_MESSAGES[premixWarningCause]}
                </span>
              ) : null}
            </div>
          </div>
        ) : readOnly ? (
          // An empty row has no material to open: `rawMaterialId` is null until
          // one is chosen, and the panel has nothing to show for it.
          panelMaterial !== null ? (
            <button
              type="button"
              id={rawMaterialTriggerId(row.id)}
              title={row.commercialName}
              aria-expanded={panelOpen}
              // Only while the panel is actually rendered: `aria-controls`
              // pointing at an absent element says nothing true.
              aria-controls={panelOpen ? RAW_MATERIAL_PANEL_ID : undefined}
              onClick={() => onOpenRawMaterial(row.id, panelMaterial)}
              className={cn(
                readOnlyCell,
                "flex w-full items-center gap-1 text-left font-medium underline decoration-slate-400 underline-offset-2 hover:text-blue-700 hover:decoration-blue-400",
              )}
            >
              <span className="truncate">{row.commercialName}</span>
              <PanelRight className="h-3 w-3 shrink-0 text-slate-400" aria-hidden />
            </button>
          ) : (
            <span className={cn(readOnlyCell, "block truncate font-medium")}>
              {row.commercialName || "—"}
            </span>
          )
        ) : (
          <div className="flex items-center gap-1">
            <div className="flex-1">
              <SuggestInput<CompositionCandidate>
                id={cellId(row.id, "rm")}
                aria-label={`Raw material, row ${rowNumber}`}
                value={nameDraft}
                minChars={1}
                // The ONE cell that highlights its first result: free text is
                // not a raw material (it is rolled back below), the list only
                // opens once the user has typed, and Enter has no other job
                // here — §8's "Enter selects the highlighted result".
                autoHighlightFirst
                placeholder="Search a raw material or a pre-mix…"
                emptyText="No raw material or pre-mix matches"
                onValueChange={setNameDraft}
                onCommit={() => {
                  // Free text is not a raw material: an uncommitted name is
                  // rolled back so the row never claims a material it has not got.
                  setNameDraft(row.commercialName)
                }}
                getSuggestions={onSearchCandidates}
                getKey={candidateKey}
                getLabel={(c) => (c.kind === "PREMIX" ? c.name : c.commercialName)}
                renderSuggestion={(candidate) =>
                  renderCandidateSuggestion(candidate, inciNameTypeId)
                }
                onSelect={(candidate) => {
                  // The SAME revert every other cell gets, for the same reason.
                  // `SuggestInput.choose` has already written the candidate's
                  // name into `nameDraft`, and the render-time re-seed above
                  // keys on `row.commercialName` — which a refusal never
                  // changes. Without this the cell keeps naming a material the
                  // composition does not hold, beside a code, an INCI list and
                  // a quantity all reading "—".
                  void onSelectCandidate(row.id, candidate).then((written) => {
                    if (!written) setNameDraft(row.commercialName)
                  })
                }}
              />
            </div>
            <Button
              type="button"
              variant="ghost"
              size="icon"
              // OUT OF THE TAB ORDER, deliberately. The grid's keyboard walk is
              // Phase -> Raw material -> RM code -> % -> Lot
              // (`composition-cells.ts`'s `CompositionCell` is the authority on
              // it), and a native button sitting between the Raw material cell
              // and the RM code cell made Tab stop on this magnifier on every
              // single row. It stays reachable by mouse, and keeps its label for
              // screen readers.
              //
              // The row's OTHER icon buttons (move up/down, delete) are left
              // focusable on purpose: `handleRowKeyDown` implements the Delete
              // shortcut by requiring focus to be somewhere in the row that is
              // NOT a text input, and on a RAW-MATERIAL row they and the "Not
              // included" checkbox are the only such places. (Since MP-691 a
              // pre-mix row has one more — its code chip, which opens the panel;
              // the shortcut works from there too, which is correct: it is still
              // focus inside that row and not inside a field.)
              tabIndex={-1}
              className="h-7 w-7 shrink-0 text-slate-400 hover:text-slate-900"
              title="Advanced search"
              aria-label={`Advanced raw-material search, row ${rowNumber}`}
              onClick={() => onOpenAdvancedSearch(row.id)}
            >
              <Search className="h-3.5 w-3.5" />
            </Button>
          </div>
        )}
      </TableCell>
      ) : null}

      {/* RM code — the raw material's own code AT THIS SITE (`PAR-AQ01`), which
          is what the column has always held; it is labelled "RM code" and not
          "Site code" (PO, 2026-09-30) because repo-wide `siteCode` means the
          SITE's code (`PAR`), and the field behind this cell is
          `RawMaterialSiteData.rawMaterialSiteCode` for that same reason.

          It is also the SECOND ENTRY POINT for choosing the raw material, by
          its code (PO request, 2026-09-30), and a peer of the Raw
          material cell beside it rather than a second search: it calls the SAME
          `onSearchCandidates`, whose ranking already puts code matches first
          (prefix, then substring), and the suggestion line it renders is the
          same one, which already leads with the code. Picking a candidate goes
          through the SAME `onSelectCandidate`, so the row is filled identically
          and focus continues to the % cell.

          A NORMAL TAB STOP, in its column position: the walk is now
          Phase -> Raw material -> RM code -> % -> Lot (`composition-cells.ts`
          is the authority). It costs a fifth stop per row for formulators who
          type by name, and the alternative — clickable but skipped by Tab — was
          rejected because "same as the raw material cell" means a peer, and a
          grid whose headline feature is keyboard-only entry cannot have a cell
          the keyboard never reaches. This deviates from AC2/AC13's "read-only
          columns … are not tab stops" for this one column, which is no longer
          read-only; recorded in the design doc pending a PO amendment.

          AC9 SURVIVES: a material with no association at this site has no code
          to show, so the amber "No code for this site" note renders UNDER the
          input rather than instead of it — the cell stays typeable (that is how
          you replace such a material) and the state is still stated in the same
          amber register the INCI cell's AC19 marker uses. */}
      {isVisible("rmCode") ? (
      <TableCell className="px-2 py-1">
        {/* EMPTY AND NOT EDITABLE ON A PRE-MIX ROW (MP-691). A pre-mix has no
            raw-material code at a site — there is nothing this cell could show —
            and leaving the search in place would let a keystroke here replace
            the pre-mix with a raw material by accident. Nothing else on a
            pre-mix row offers that either: the Raw material cell renders the
            code chip and the (+) rather than a `SuggestInput`, so a stored
            pre-mix line has NO cell from which its reference can be changed.
            The AC7 swap is a rule the server enforces on whatever the client
            sends (`api/formula-composition.ts`), reached from an EMPTY row's own
            search — not a gesture this row offers. */}
        {isPremixRow ? null : readOnly ? (
          missingAtSite ? (
            <span className="text-[11px] font-medium text-amber-700">{NO_SITE_CODE_MESSAGE}</span>
          ) : (
            <span className={cn(readOnlyCell, "font-mono")}>{storedRmCode || "—"}</span>
          )
        ) : (
          <div className="flex flex-col">
            <SuggestInput<CompositionCandidate>
              id={cellId(row.id, "code")}
              aria-label={`RM code, row ${rowNumber}`}
              value={codeDraft}
              minChars={1}
              // Same opt-in as the Raw material cell, for the same reason: a
              // code typed freehand is not a raw material (it is rolled back
              // below), so Enter has no other job here than taking the match.
              autoHighlightFirst
              placeholder="Code"
              emptyText="No raw material or pre-mix matches"
              className="font-mono"
              onValueChange={setCodeDraft}
              onCommit={() => {
                // Free text is not a code: an uncommitted one is rolled back to
                // whatever code the store resolved for this row, exactly as the
                // Raw material cell rolls back to the stored name.
                setCodeDraft(storedRmCode)
              }}
              getSuggestions={onSearchCandidates}
              getKey={candidateKey}
              // The code, not the name — this cell shows codes. A raw material
              // with no code at this site writes "", a pre-mix writes its formula
              // code, and the re-seed below puts the stored value back either way.
              getLabel={(c) => (c.kind === "PREMIX" ? c.code : c.rawMaterialSiteCode ?? "")}
              renderSuggestion={(candidate) =>
                renderCandidateSuggestion(candidate, inciNameTypeId)
              }
              onSelect={(candidate) => {
                // The same refusal thread every other cell has: a refused write
                // changes nothing stored, so the render-time re-seed above can
                // never put this draft back on its own.
                void onSelectCandidate(row.id, candidate).then((written) => {
                  if (!written) setCodeDraft(storedRmCode)
                })
              }}
            />
            {missingAtSite ? (
              <span className="pt-0.5 text-[11px] font-medium leading-tight text-amber-700">
                {NO_SITE_CODE_MESSAGE}
              </span>
            ) : null}
          </div>
        )}
      </TableCell>
      ) : null}

      {/* MP-733 — SUPPLIER AT THE FORMULA'S SITE, read from the site data
          already served, exactly like the RM code before it and the Price after
          it: "The supplier is the one of the formula's site, like the code and
          the price."

          Display-only in BOTH modes, like Qty to weigh / Price / INCI: MP-733
          adds columns to read, not cells to edit. Empty on a pre-mix row (AC4),
          "—" when the material has no supplier at this site. */}
      {isVisible("supplier") ? (
        <TableCell className="px-2 py-1">
          {isPremixRow ? null : (
            <span
              className={cn(readOnlyCell, "block truncate px-0")}
              title={siteData?.supplierName ?? undefined}
            >
              {siteData?.supplierName || "—"}
            </span>
          )}
        </TableCell>
      ) : null}

      {/* MP-733 — THE MANUFACTURER AND ITS SITE, with the site beneath the name
          in the caption register this row already uses for the QSP sub-line and
          the amber notes. Two lines rather than one joined string, because they
          are two facts and the column is sized for both.

          GLOBAL PER MATERIAL, not per formula site ("The manufacturer is the
          same for all sites"): it rides on `siteData` because that is the one
          batched call the grid makes per material, but the server resolves it
          without the site. */}
      {isVisible("manufacturer") ? (
        <TableCell className="px-2 py-1">
          {isPremixRow ? null : siteData?.manufacturerName ? (
            <span className="flex flex-col leading-tight">
              <span
                className={cn(readOnlyCell, "truncate px-0")}
                title={siteData.manufacturerName}
              >
                {siteData.manufacturerName}
              </span>
              {siteData.manufacturerSiteName ? (
                <span
                  className="truncate text-[10.5px] text-slate-600"
                  title={siteData.manufacturerSiteName}
                >
                  {siteData.manufacturerSiteName}
                </span>
              ) : null}
            </span>
          ) : (
            <span className={readOnlyCell}>—</span>
          )}
        </TableCell>
      ) : null}

      {/* Percentage */}
      {isVisible("percent") ? (
      <TableCell className="px-1 py-1 text-right">
        {readOnly ? (
          <span className={cn(readOnlyCell, "font-semibold")}>
            {row.isQsp ? QSP_TOKEN : formatPercent(percent)}
          </span>
        ) : (
          <div className="flex flex-col items-end">
            <Input
              id={cellId(row.id, "pct")}
              aria-label={`Percentage, row ${rowNumber}`}
              value={percentDraft}
              placeholder="% or QSP"
              autoComplete="off"
              className="h-8 rounded-sm px-2 text-right text-[12.5px]"
              onChange={(event: React.ChangeEvent<HTMLInputElement>) =>
                setPercentDraft(event.target.value)
              }
              onBlur={commitPercentOnBlur}
              onKeyDown={handlePercentKeyDown}
            />
            {row.isQsp ? (
              <span className="pr-1 pt-0.5 text-[10px] text-slate-600">
                = {formatPercent(qspPercent)}
              </span>
            ) : null}
          </div>
        )}
      </TableCell>
      ) : null}

      {/* Qty to weigh (read-only) */}
      {isVisible("quantity") ? (
      <TableCell className="px-2 py-1 text-right">
        {/*
          EVERY row shows a weighable figure, the QSP row included. It used to
          render the literal word "QSP" here, which left the one row whose
          quantity a formulator cannot work out in their head as the only row
          without one. No new arithmetic was needed: `percent` is
          `effectivePercent`, which already returns the derived `100 - T`
          remainder for the QSP row.

          An OVERFILLED formula (the other rows already exceed 100) gives a
          negative remainder, so this reads e.g. "-5.000 g". That is deliberate
          and consistent: the % cell beside it already renders "= -5.00 %" for
          the same state, and the footer flags it.
        */}
        <span className={readOnlyCell}>
          {percent === null ? "—" : `${quantityG(percent, referenceWeightG).toFixed(3)} g`}
        </span>
      </TableCell>
      ) : null}

      {/* Price (read-only) */}
      {isVisible("price") ? (
      <TableCell className="px-2 py-1 text-right">
        {/* A PRE-MIX LINE IS PRICED FROM ITS OWN INGREDIENTS, level by level, at
            THIS formula's industrial site — not the pre-mix's own, because that
            is where the product is made (AC2, AC3). It has a price only when
            every ingredient at every level has a price per kg in one same
            currency there; otherwise it reads "—" WITH THE REASON, and the cost
            footer excludes and counts it with that same reason (AC4). Nothing is
            converted, here or anywhere in the product. */}
        {isPremixRow ? (
          premixPrice !== undefined && premixPrice.priced ? (
            <span className={readOnlyCell}>
              {`${premixPrice.pricePerKg.toFixed(2)} ${premixPrice.currencyCode}/kg`}
            </span>
          ) : (
            <span className="flex flex-col items-end">
              <span className={readOnlyCell}>—</span>
              {premixPrice !== undefined ? (
                <span className="text-[11px] font-medium leading-tight text-amber-700">
                  {premixPrice.reason}
                </span>
              ) : null}
            </span>
          )
        ) : (
          <span className={readOnlyCell}>{formatPrice(siteData)}</span>
        )}
      </TableCell>
      ) : null}

      {/* INCI (read-only) */}
      {isVisible("inci") ? (
      <TableCell className="px-2 py-1">
        {/* EMPTY ON A PRE-MIX ROW (AC9). No combined INCI list is calculated for
            a pre-mix: that is a product decision, not a gap — the finished
            product's INCI list is explicitly out of MP-691's scope. The
            ingredients' own INCI names are in the (+) detail, where they belong
            to the ingredient that has them.

            Otherwise: the material's AGGREGATED ACTIVE composition — every
            ingredient plus every allergen, most concentrated first — in the name
            type the column header selects. All of the rendering rules (the
            three-entry cap, the muted fallback, AC19's "not filled in" marker)
            live in `InciCell`. */}
        {isPremixRow ? null : (
          <InciCell
            siteData={siteData}
            nameTypeId={inciNameTypeId}
            nameTypeOptions={inciNameTypeOptions}
            className={readOnlyCell}
          />
        )}
      </TableCell>
      ) : null}

      {/* MP-733 — THE CAS NUMBERS of the material's ACTIVE composition, beside
          the INCI names resolved from the same composition. Already served as
          ONE comma-separated string, ordered most concentrated first
          (`RawMaterialSiteData.casNumber`), so there is nothing to split,
          re-order or re-join here.

          `line-clamp-1` with the whole list on hover, exactly as `InciCell`
          handles its own overflow: the column is resizable down to 110 px and a
          CAS list bleeding into the cell beside it would be worse than an
          ellipsis. */}
      {isVisible("cas") ? (
        <TableCell className="px-2 py-1">
          {isPremixRow ? null : (
            <span
              className={cn(readOnlyCell, "line-clamp-1 px-0 font-mono")}
              title={siteData?.casNumber ?? undefined}
            >
              {siteData?.casNumber || "—"}
            </span>
          )}
        </TableCell>
      ) : null}

      {/* MP-733 — THE FUNCTION INVENTORY ENTRIES of the material's substances,
          EACH LISTED ONCE, in INCI order. The server de-duplicates
          (`RawMaterialSiteData.functions`), so this cell renders a list rather
          than computing one.
          Joined and capped the way the INCI tail is (`·`, then `+N`, whole list
          on hover) because it is the same kind of list in the same kind of
          space.

          MP-732 WILL NARROW IT to the functions selected in the formula. That is
          a change of data source and not of this cell, which is why the list
          arrives as a prop. */}
      {isVisible("functions") ? (
        <TableCell className="px-2 py-1">
          {isPremixRow ? null : siteData !== undefined && siteData.functions.length > 0 ? (
            <span
              className={cn(readOnlyCell, "line-clamp-1 px-0")}
              title={siteData.functions.join(", ")}
            >
              {siteData.functions.slice(0, FUNCTIONS_VISIBLE_LIMIT).join(" · ")}
              {siteData.functions.length > FUNCTIONS_VISIBLE_LIMIT ? (
                <span className="pl-1 font-medium text-slate-400">
                  +{siteData.functions.length - FUNCTIONS_VISIBLE_LIMIT}
                </span>
              ) : null}
            </span>
          ) : (
            <span className={readOnlyCell}>—</span>
          )}
        </TableCell>
      ) : null}

      {/* MP-733 — THE MATERIAL'S INTERNAL STATUS, rendered from the served code
          and the served hex with a contrast foreground: the SAME chip
          `renderCandidateSuggestion` builds from the same pair, below in this
          file. One rendering, because `rm-internal-statuses` is admin-managed
          reference data — the colour is runtime data and there is no class to
          hardcode, and a status renamed or added in the admin console must show
          up here on its own. */}
      {isVisible("internalStatus") ? (
        <TableCell className="px-2 py-1">
          {isPremixRow ? null : siteData?.internalStatusCode ? (
            <span
              className="rounded-md bg-slate-100 px-1.5 py-0.5 text-[10px] font-semibold uppercase text-slate-600"
              style={
                siteData.internalStatusColorCode
                  ? {
                      backgroundColor: siteData.internalStatusColorCode,
                      color: getContrastColor(siteData.internalStatusColorCode),
                    }
                  : undefined
              }
            >
              {siteData.internalStatusCode}
            </span>
          ) : (
            <span className={readOnlyCell}>—</span>
          )}
        </TableCell>
      ) : null}

      {/* MP-733 — THE MAIN ORIGINS WITH THEIR PERCENTAGES, one per line: a
          material is commonly split across two, and a comma-joined line would
          read as one origin carrying two numbers. An origin whose percentage was
          never filled in shows its name alone rather than a "0 %" the source
          never stated. Served in the material's display order. */}
      {isVisible("origins") ? (
        <TableCell className="px-2 py-1">
          {isPremixRow ? null : siteData !== undefined && siteData.origins.length > 0 ? (
            <span className="flex flex-col leading-tight">
              {siteData.origins.map((origin) => (
                <span key={origin.name} className="truncate text-[12px] text-slate-900">
                  {origin.name}
                  {origin.percentage === null ? "" : ` ${origin.percentage.toFixed(0)} %`}
                </span>
              ))}
            </span>
          ) : (
            <span className={readOnlyCell}>—</span>
          )}
        </TableCell>
      ) : null}

      {/* Lot — typed free text (AC22) OR a linked batch of this raw material
          (AC20/AC21). Picking a suggestion links the batch; typing anything
          that was not picked saves free text, even when it matches an existing
          lot number, and editing the text of a linked line unlinks it. A
          linked line shows the batch's lot number and its CURRENT status badge,
          the same badge the Batches & Stock tab renders. */}
      {isVisible("lot") ? (
      <TableCell className="px-1 py-1">
        {readOnly ? (
          <div className="flex flex-col gap-0.5 px-2 py-1">
            <span className="flex items-center gap-1.5 text-[12px] text-slate-900">
              <span className="truncate">{storedLot || "—"}</span>
              {row.batch !== null ? (
                <BatchStatusBadge
                  statusId={row.batch.status.code}
                  className="px-1.5 py-0 text-[10px]"
                />
              ) : null}
            </span>
            {lotFromOtherSite ? (
              <span className="text-[11px] font-medium leading-tight text-amber-700">
                {LOT_OTHER_SITE_MESSAGE}
              </span>
            ) : null}
          </div>
        ) : (
          <div className="flex flex-col">
            <SuggestInput<FormulaLineBatch>
              id={cellId(row.id, "lot")}
              aria-label={`Lot, row ${rowNumber}`}
              value={lotDraft}
              minChars={0}
              maxLength={MAX_TEXT_LENGTH}
              placeholder="Lot"
              onValueChange={(value) => {
                // Typing after a pick is a new edit, not the pick's echo.
                committedByKeyRef.current.lot = null
                setLotDraft(value)
              }}
              onCommit={(value) => {
                // The blur that follows a pick, carrying the picked lot number:
                // the pick's own write links the batch, so this must not also
                // save the same text as a typed lot.
                if (committedByKeyRef.current.lot === value) {
                  committedByKeyRef.current.lot = null
                  return
                }
                // Unchanged text keeps whatever is stored, link included.
                if (value === storedLot) return
                // Anything else is TYPED, so it is saved as free text and any
                // link is dropped (AC22) — the api replaces the lot pair.
                patchOrRevert({ lot: value }, revertLot)
              }}
              getSuggestions={suggestLots}
              getKey={(batch) => batch.id}
              getLabel={batchLotNumber}
              renderSuggestion={(batch) => (
                <span className="flex items-center gap-2">
                  <span className="flex flex-col">
                    <span className="font-mono text-[12px] text-slate-900">
                      {batch.supplierLotNo}
                    </span>
                    <span className="text-[11px] text-slate-600">
                      Internal: <span className="font-mono">{batch.internalLotNo || "—"}</span>
                    </span>
                  </span>
                  <BatchStatusBadge
                    statusId={batch.status.code}
                    className="ml-auto px-1.5 py-0 text-[10px]"
                  />
                </span>
              )}
              onSelect={(batch) => {
                committedByKeyRef.current.lot = batchLotNumber(batch)
                patchOrRevert({ batchId: batch.id }, () => {
                  committedByKeyRef.current.lot = null
                  revertLot()
                })
              }}
            />
            {row.batch !== null || lotFromOtherSite ? (
              <span className="flex flex-wrap items-center gap-1.5 pt-0.5">
                {row.batch !== null ? (
                  <BatchStatusBadge
                    statusId={row.batch.status.code}
                    className="px-1.5 py-0 text-[10px]"
                  />
                ) : null}
                {lotFromOtherSite ? (
                  <span className="text-[11px] font-medium leading-tight text-amber-700">
                    {LOT_OTHER_SITE_MESSAGE}
                  </span>
                ) : null}
              </span>
            ) : null}
          </div>
        )}
      </TableCell>
      ) : null}

      {/* "Not included" (MP-691 §5.3) — the ingredient is weighed in the lab but
          excluded from regulatory documents. Available on EVERY row, raw
          material or pre-mix alike.

          ON A FORMULA THAT IS ITSELF A PRE-MIX, ticking it asks WHERE the
          exclusion applies and writes NOTHING until the choice is made (AC11);
          on any other formula there is no question to ask, and the write goes
          straight through with a null level. Unticking never asks, and it clears
          the level with the flag — re-ticking asks afresh rather than reusing a
          stale answer.

          IT IS REACHED BY NATIVE TAB ORDER and is deliberately NOT added to
          `composition-cells.ts`'s five-cell focus model: that model addresses
          cells by DOM id and focuses only an `HTMLInputElement`, and a checkbox
          has no place in the Phase -> Raw material -> RM code -> % -> Lot walk
          the grid documents. */}
      {isVisible("notIncluded") ? (
      <TableCell className="px-2 py-1">
        {readOnly ? (
          <span className={readOnlyCell}>
            {row.notIncluded
              ? row.notIncludedLevel === null
                ? "Yes"
                : NOT_INCLUDED_LEVEL_LABELS[row.notIncludedLevel]
              : "—"}
          </span>
        ) : (
          <div className="flex flex-col gap-0.5">
            <Checkbox
              id={`ing-${row.id}-not-included`}
              checked={row.notIncluded}
              aria-label={`Not included, row ${rowNumber}`}
              title="Weighed in the lab, excluded from regulatory documents"
              onCheckedChange={(checked) => {
                // `CheckedState` is `boolean | "indeterminate"`; this checkbox is
                // never indeterminate, and anything that is not an explicit tick
                // means "not included is off".
                if (checked !== true) {
                  void onPatch(row.id, { notIncluded: false, notIncludedLevel: null })
                  return
                }
                if (isPremixFormula) {
                  onRequestNotIncludedLevel(row.id)
                  return
                }
                void onPatch(row.id, { notIncluded: true, notIncludedLevel: null })
              }}
            />
            {row.notIncludedLevel !== null ? (
              <span className="text-[10px] leading-tight text-slate-600">
                {NOT_INCLUDED_LEVEL_LABELS[row.notIncludedLevel]}
              </span>
            ) : null}
          </div>
        )}
      </TableCell>
      ) : null}

      {/* Row actions */}
      {isVisible("actions") ? (
      <TableCell className="px-1 py-1">
        <div className="flex items-center justify-end gap-0.5">
          {/* AC3 — THE LINE'S INSTRUCTION TRIGGER, OUTSIDE THE `readOnly` GATE
              BELOW. The instruction is read at any time and edited only in edit
              mode (AC10), so the trigger is present in Read mode and on a
              locked formula — it is the only way to reach the text. It is
              compact and takes NO COLUMN of its own: it lives inside this
              row-actions cell, so MP-733's column choice does not reach it as
              long as the row-actions column itself is shown — and that column is
              not hideable (AC2).
              Out of the tab order for the same reason as the magnifier above:
              the documented walk is Phase -> Raw material -> RM code -> % ->
              Lot, and a focusable button here would add a stop on every row. */}
          <Button
            type="button"
            variant="ghost"
            size="icon"
            tabIndex={-1}
            className={cn(
              "h-7 w-7 shrink-0",
              hasInstruction ? "text-slate-900" : "text-slate-400 hover:text-slate-900",
            )}
            aria-expanded={instructionOpen}
            aria-label={
              hasInstruction
                ? `Show the instruction of row ${rowNumber}`
                : `Add an instruction to row ${rowNumber}`
            }
            title={hasInstruction ? instructionText : "No instruction for this line"}
            onClick={() => onToggleInstruction(row.id)}
          >
            <StickyNote className={cn("h-3.5 w-3.5", hasInstruction && "fill-slate-200")} />
          </Button>
          {readOnly ? null : (
            <>
            <Button
              type="button"
              variant="ghost"
              size="icon"
              className="h-7 w-7 text-slate-400 hover:text-slate-900"
              disabled={!canMoveUp}
              aria-label={`Move row ${rowNumber} up`}
              title="Move up within this phase"
              onClick={() => onMove(row.id, -1)}
            >
              <ChevronUp className="h-3.5 w-3.5" />
            </Button>
            <Button
              type="button"
              variant="ghost"
              size="icon"
              className="h-7 w-7 text-slate-400 hover:text-slate-900"
              disabled={!canMoveDown}
              aria-label={`Move row ${rowNumber} down`}
              title="Move down within this phase"
              onClick={() => onMove(row.id, 1)}
            >
              <ChevronDown className="h-3.5 w-3.5" />
            </Button>
            <Button
              type="button"
              variant="ghost"
              size="icon"
              className="h-7 w-7 text-slate-400 hover:text-red-600"
              aria-label={`Delete row ${rowNumber}`}
              title="Delete row (Delete)"
              onClick={() => onRequestDelete(row)}
            >
              <Trash2 className="h-3.5 w-3.5" />
            </Button>
            </>
          )}
        </div>
      </TableCell>
      ) : null}
    </TableRow>
  )
}

/**
 * A candidate's stable React key. A raw material and a pre-mix can never share
 * an id, but the union needs one function that knows which field to read.
 */
function candidateKey(candidate: CompositionCandidate): string {
  return candidate.kind === "PREMIX" ? candidate.premixFormulaId : candidate.rawMaterialId
}

/**
 * One autocomplete result, rendered the same way for BOTH cells that offer
 * ingredients — the Raw material cell and the RM code cell beside it. One
 * renderer, because the two cells search the same candidates and a formulator
 * comparing results must not be shown two different summaries of the same
 * ingredient depending on which cell they happened to type in.
 *
 * SINCE MP-691 IT RENDERS TWO KINDS. A pre-mix carries the `PremixBadge` so the
 * list states plainly which results are pre-mixes (AC1), and its status chip
 * states the status WITHOUT GATING IT: a pre-mix is usable as an ingredient
 * whatever its status, Development included.
 */
function renderCandidateSuggestion(
  candidate: CompositionCandidate,
  inciNameTypeId: InciNameTypeId,
): React.ReactNode {
  if (candidate.kind === "PREMIX") {
    return (
      <div className="flex flex-col">
        <span className="flex items-center gap-2 font-medium text-slate-900">
          {/* The code leads the line for the same reason it does on a raw
              material: the search matches on it, so a formulator who typed one
              has to be able to see which result carries it. */}
          <span className="rounded-md bg-slate-100 px-1.5 py-0.5 font-mono text-[10.5px] font-semibold text-slate-600">
            {candidate.code}
          </span>
          {candidate.name}
          <PremixBadge className="text-[10px]" />
          {/* Rendered from the served hex with a contrast foreground, the way
              `FormulaStatusBadge` does — the colour is admin-managed runtime
              data, so there is no class to hardcode. */}
          <span
            className="rounded-md px-1.5 py-0.5 text-[10px] font-semibold uppercase"
            style={{
              backgroundColor: candidate.statusColor,
              color: getContrastColor(candidate.statusColor),
            }}
          >
            {candidate.statusLabel}
          </span>
        </span>
        <span className="text-[11px] text-slate-600">
          Pre-mix · total {candidate.premixTotalPercent.toFixed(2)} %
        </span>
      </div>
    )
  }
  return (
    <div className="flex flex-col">
      <span className="flex items-center gap-2 font-medium text-slate-900">
        {/* The code leads the line rather than sitting inside the `·`-joined
            tail below, because the search MATCHES on it and ranks code matches
            first: a formulator who typed a code has to be able to see which
            result carries it. That is also what lets the RM code cell reuse
            this renderer unchanged. */}
        {candidate.rawMaterialSiteCode ? (
          <span className="rounded-md bg-slate-100 px-1.5 py-0.5 font-mono text-[10.5px] font-semibold text-slate-600">
            {candidate.rawMaterialSiteCode}
          </span>
        ) : null}
        {candidate.commercialName}
        {/* The material's INTERNAL STATUS, rendered from the code and colour the
            seam serves rather than from equality with a literal.
            `rm-internal-statuses` is admin-managed reference data with a `code`
            field and no separate label, so a status added or renamed in the
            admin console shows up here on its own — where the old
            `=== "EXPERIMENTAL"` check rendered nothing at all for anything it
            did not name. Absent when the source does not know the status (an
            advanced-search pick). */}
        {candidate.internalStatusCode ? (
          <span
            className="rounded-md bg-slate-100 px-1.5 py-0.5 text-[10px] font-semibold uppercase text-slate-600"
            style={
              candidate.internalStatusColorCode
                ? {
                    backgroundColor: candidate.internalStatusColorCode,
                    color: getContrastColor(candidate.internalStatusColorCode),
                  }
                : undefined
            }
          >
            {candidate.internalStatusCode}
          </span>
        ) : null}
      </span>
      <span className="text-[11px] text-slate-600">
        {[
          inciSummaryText(candidate.inci, inciNameTypeId),
          candidate.supplierName,
          candidate.casNumber,
        ]
          .filter((part): part is string => Boolean(part))
          .join(" · ")}
      </span>
    </div>
  )
}

/**
 * The lot number a batch is shown and offered by: its internal lot number, or
 * the supplier's when the internal one is blank.
 */
function batchLotNumber(batch: FormulaLineBatch): string {
  return batch.internalLotNo || batch.supplierLotNo
}

/** What the Lot cell shows: the linked batch's lot number, or the typed lot. */
function lotText(row: FormulaLine): string {
  return row.batch !== null ? batchLotNumber(row.batch) : row.lot
}

/** What the % input shows for a row: the literal QSP token, or the number. */
function formatPercentInput(row: FormulaLine): string {
  if (row.isQsp) return QSP_TOKEN
  return row.percentage === null ? "" : String(row.percentage)
}

function formatPercent(value: number | null): string {
  return value === null ? "—" : `${value.toFixed(2)} %`
}

/**
 * The price of the raw-material<->site association, with its currency and unit.
 * Renders "—" when any of the three is missing, because a price without its
 * currency or its unit cannot be read correctly.
 */
function formatPrice(siteData: RawMaterialSiteData | undefined): string {
  if (!siteData) return "—"
  const { pricePerUnit, currencyCode, unitCode } = siteData
  if (pricePerUnit === null || currencyCode === null || unitCode === null) return "—"
  return `${pricePerUnit.toFixed(2)} ${currencyCode}/${unitCode}`
}
