// src/domains/formulation/features/formulas/lib/formula-description-sections.ts

/**
 * THE FORMULA DETAIL PAGE'S TWO LEVELS OF NAVIGATION (MP-741), declared ONCE.
 *
 * The page used to carry one flat row — Composition, Screening, History —
 * declared inline in `FormulaDescriptionTabs`. Five more screens are coming
 * (Ingredients, Compliance, Specifications, Analyses, Tests), so the PO grouped
 * them (2026-10-23) into four SECTIONS, two of which show their screens on a
 * SECOND ROW of sub-tabs.
 *
 * This file is the single source of truth for three things: the first row's
 * order and labels, WHETHER A SECOND ROW RENDERS AT ALL (derived from a
 * section's `subTabs` length — never branched on a section id), and which
 * sub-tab a section opens on. It is a pure declaration: no React, no JSX, no
 * data access — the feature's `lib/` is where those live, as
 * `lib/composition-columns.ts` is the one source of truth for the grid's
 * columns.
 *
 * NOTHING HERE IS MOCKED AND NOTHING IS FETCHED. MP-741 is navigation only:
 * the sections carry no data of their own, so there is no `api/` function, no
 * hook and no `types/` entry behind them.
 */

/** The four sections, in the AC1 order. */
export type FormulaSectionId = "formulation" | "regulatory" | "quality" | "history"

/** One screen on a section's second row. */
export interface FormulaSubTab {
  /** The `?tab=` value. */
  id: string
  label: string
}

export interface FormulaSection {
  /** The `?section=` value. */
  id: FormulaSectionId
  label: string
  /**
   * The section's screens, in the order the second row lists them. EMPTY means
   * "no second row": Formulation and History show their one surface directly,
   * and Quality — which has no screen yet — shows the coming-soon `EmptyState`
   * (AC6). Giving Quality its first screen is one entry here plus that screen's
   * own `TabsContent`.
   */
  subTabs: readonly FormulaSubTab[]
}

/**
 * THE FIRST ROW, IN THE AC1 ORDER: Formulation, Regulatory, Quality, History.
 *
 * REGULATORY HAS EXACTLY ONE SUB-TAB TODAY, and deliberately. AC5 moves under
 * Regulatory "every regulatory tab present on main when this ticket is built",
 * and at this branch's base that is Screening alone — MP-730 (Ingredients) is
 * not merged. Compliance, Specifications, Analyses and Tests each arrive with
 * their own ticket; their absence is exactly what AC6's empty Quality section
 * is about, so none of them is declared here ahead of time.
 */
export const FORMULA_SECTIONS: readonly FormulaSection[] = [
  { id: "formulation", label: "Formulation", subTabs: [] },
  {
    id: "regulatory",
    label: "Regulatory",
    subTabs: [{ id: "screening", label: "Screening" }],
  },
  { id: "quality", label: "Quality", subTabs: [] },
  { id: "history", label: "History", subTabs: [] },
]

/**
 * WHERE THE PAGE IS: a section, and its open sub-tab when it has one.
 *
 * `subTab` is `null` for a section that declares none — Formulation, Quality and
 * History today — which is also what makes the address writer delete `?tab=`
 * rather than leave a stale value beside a section that cannot use it.
 */
export interface FormulaDescriptionPosition {
  section: FormulaSectionId
  subTab: string | null
}

/**
 * Where an address that names nothing we know lands (AC8's last sentence), and
 * the first render on the server and the client alike, so there is no hydration
 * mismatch. It is also where `openFormulaPanel` goes: the formula side panel is
 * rendered inside Formulation (AC10).
 */
export const DEFAULT_FORMULA_POSITION: FormulaDescriptionPosition = {
  section: "formulation",
  subTab: null,
}

/**
 * The three values the single `?tab=` param could take before MP-741 — the
 * whole of the old `FormulaDescriptionTabValue` union, kept rather than deleted
 * because these three strings are exactly the live links AC8 must keep working.
 */
export type LegacyFormulaTabValue = "composition" | "screening" | "history"

/** AC8: an old link resolves to the section that now shows what it asked for. */
export const LEGACY_TAB_POSITIONS: Readonly<
  Record<LegacyFormulaTabValue, FormulaDescriptionPosition>
> = {
  composition: { section: "formulation", subTab: null },
  screening: { section: "regulatory", subTab: "screening" },
  history: { section: "history", subTab: null },
}

function isLegacyTabValue(value: string): value is LegacyFormulaTabValue {
  // Spelled out rather than an `in` check so adding a section id can never
  // silently widen the legacy set: these three strings are a closed, historical
  // list and the compiler holds them to the union above.
  return value === "composition" || value === "screening" || value === "history"
}

/** The declared section with this id, or null for anything else. */
export function findFormulaSection(id: string | null): FormulaSection | null {
  return FORMULA_SECTIONS.find((section) => section.id === id) ?? null
}

/**
 * The sub-tab a section opens on when nothing else is asked for (AC4:
 * "opening a section opens its first sub-tab"), or null when it declares none.
 */
export function firstSubTabOf(sectionId: FormulaSectionId): string | null {
  return findFormulaSection(sectionId)?.subTabs[0]?.id ?? null
}

/**
 * AC9's second sentence: coming back to a section reopens the sub-tab last used
 * there, and falls back to its first when there is no memory of one — or when
 * the remembered value is no longer declared.
 */
export function openingSubTabOf(
  sectionId: FormulaSectionId,
  remembered: string | undefined,
): string | null {
  const section = findFormulaSection(sectionId)
  if (section === null) return null
  const kept = section.subTabs.find((subTab) => subTab.id === remembered)
  return kept?.id ?? section.subTabs[0]?.id ?? null
}

/**
 * THE ONE RESOLVER from the address to a position, read once on mount.
 *
 * - A known `section` takes that section, with `tab` as its sub-tab when the
 *   section declares it, otherwise that section's first sub-tab (AC4),
 *   otherwise null.
 * - No `section` at all falls back to the legacy map, so `?tab=composition`,
 *   `?tab=history` and `?tab=screening` still land where they used to (AC8).
 * - Anything else, and the no-param case, is Formulation.
 */
export function resolveFormulaPosition(
  sectionParam: string | null,
  tabParam: string | null,
): FormulaDescriptionPosition {
  const section = findFormulaSection(sectionParam)
  if (section !== null) {
    const declared = section.subTabs.find((subTab) => subTab.id === tabParam)
    return {
      section: section.id,
      subTab: declared?.id ?? section.subTabs[0]?.id ?? null,
    }
  }
  if (tabParam !== null && isLegacyTabValue(tabParam)) {
    return LEGACY_TAB_POSITIONS[tabParam]
  }
  return DEFAULT_FORMULA_POSITION
}
