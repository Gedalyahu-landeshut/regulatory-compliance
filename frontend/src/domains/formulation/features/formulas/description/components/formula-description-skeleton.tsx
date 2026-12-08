// src/domains/formulation/features/formulas/description/components/formula-description-skeleton.tsx
"use client"

import { Skeleton } from "@/shared/ui/skeleton"
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/shared/ui/table"
import { cn } from "@/shared/lib/utils"
import {
  DEFAULT_COMPOSITION_COLUMN_VISIBILITY,
  DEFAULT_COMPOSITION_COLUMN_WIDTHS,
  FILL_COLUMN_ID,
  compositionTableWidth,
  visibleCompositionColumns,
  type CompositionColumnId,
} from "../../lib/composition-columns"

/**
 * The placeholder rows the grid card shows, as phase groups.
 *
 * Each row carries its OWN id rather than being a count rendered by index: a
 * keyed list keys on a stable id here as it does everywhere else in this tree.
 * Two headers and five rows is the shape a small formula actually has, which is
 * the whole point of this component — see the note below.
 */
const SKELETON_PHASES: readonly { label: string; rowIds: readonly string[] }[] = [
  { label: "a", rowIds: ["a1", "a2", "a3"] },
  { label: "b", rowIds: ["b1", "b2"] },
]

/**
 * How wide the bar in each grid cell is, per column — chosen to read like that
 * column's content ("PAR-AQ01" in RM code, three `·`-joined names in INCI), and
 * right-aligned in the three columns whose real cells are right-aligned figures.
 */
const CELL_BAR_CLASS: Record<CompositionColumnId, string> = {
  index: "w-4",
  phase: "w-8",
  rawMaterial: "w-3/4",
  rmCode: "w-16",
  percent: "ml-auto w-10",
  quantity: "ml-auto w-14",
  price: "ml-auto w-16",
  inci: "w-5/6",
  lot: "w-12",
  // The real cell is a checkbox in edit mode and a short "—" / "Yes" / level
  // label in read mode, so a narrow bar in the same place reads like both.
  notIncluded: "w-8",
  actions: "ml-auto w-14",
  // MP-733's six. Hidden by default, so these are drawn only for a user who has
  // shown them — but the record is exhaustive over `CompositionColumnId`, which
  // is what keeps a new column from silently reaching the grid with no
  // placeholder.
  supplier: "w-2/3",
  // A company name over its site: the widest of the six.
  manufacturer: "w-3/4",
  cas: "w-2/3",
  functions: "w-3/4",
  // A short chip, like "Not included" above.
  internalStatus: "w-12",
  origins: "w-1/2",
}

/**
 * The columns the skeleton draws: the DEFAULTS, never the user's stored choice —
 * for the same reason this file's header gives about the widths. This component
 * renders on the server AND on the first client pass, and reading `localStorage`
 * here would make the two disagree. A user who has hidden a column therefore
 * sees the default strip for one frame and then their own, which is the same
 * trade the widths already make.
 */
const SKELETON_COLUMNS = visibleCompositionColumns(DEFAULT_COMPOSITION_COLUMN_VISIBILITY)

/**
 * What the formula detail page renders while the formula itself is loading.
 *
 * IT MIRRORS THE REAL PAGE'S SHAPE, BLOCK FOR BLOCK — the header (breadcrumb
 * line, title, status pill, meta line), the Lab notes card, the
 * Composition/History tab bar, the mode-toggle row, the grid card and the
 * footer card — because what it replaced was one line of text, which made the
 * whole page jump into place when the data landed. Every surface here declares
 * the same radii, the same ONE hairline (`border-slate-200`) and the same
 * spacing as the component it stands in for, so the swap moves as little as
 * possible.
 *
 * THE GRID CARD COMPOSES THE REAL `Table` PRIMITIVES AND THE REAL `<colgroup>`,
 * at `DEFAULT_COMPOSITION_COLUMN_WIDTHS`. That is what puts the column strip
 * where the grid's own will land: a hand-rolled div grid would have to restate
 * ten widths that already have a single source of truth
 * (`lib/composition-columns.ts`). The DEFAULTS, not the user's stored widths —
 * reading `localStorage` here would make the server render and the first client
 * render disagree, and this component renders in both.
 *
 * It gates nothing itself: the page's `desc.loading` branch renders it instead
 * of the page, and that gating is unchanged. The page owns the composition
 * hook, so there is no child fetching its own data to unmount here — the
 * "always render the data-fetching children" rule is about detail LAYOUTS, and
 * this page is not one.
 */
export function FormulaDescriptionSkeleton() {
  return (
    <div
      className="flex flex-1 flex-col bg-white"
      aria-busy="true"
      aria-label="Loading formula"
    >
      {/* The §2.1 header: `border-b` + `px-7 py-4`, actions on the right. */}
      <div className="border-b border-slate-200 bg-white px-7 py-4">
        <div className="flex items-start justify-between gap-3">
          <div className="min-w-0 flex-1">
            {/* Project · Variant · code · external code. */}
            <div className="flex flex-wrap items-center gap-2">
              <Skeleton className="h-3 w-32" />
              <Skeleton className="h-3 w-24" />
              <Skeleton className="h-3 w-20" />
            </div>
            {/* The `text-2xl` title. */}
            <Skeleton className="mt-1 h-8 w-80" />
            {/* The status pill, `rounded-full` like the real one. */}
            <div className="mt-2 flex flex-wrap items-center gap-2">
              <Skeleton className="h-5 w-28 rounded-full" />
            </div>
            {/* Site · formulator · reference weight · created. */}
            <div className="mt-2 flex flex-wrap items-center gap-2">
              <Skeleton className="h-3.5 w-28" />
              <Skeleton className="h-3.5 w-36" />
              <Skeleton className="h-3.5 w-32" />
              <Skeleton className="h-3.5 w-44" />
            </div>
          </div>
          {/* Change status · Edit attributes · New Formula — all `size="sm"`, so `h-8`. */}
          <div className="flex shrink-0 flex-wrap justify-end gap-2">
            <Skeleton className="h-8 w-28" />
            <Skeleton className="h-8 w-32" />
            <Skeleton className="h-8 w-28" />
          </div>
        </div>
      </div>

      {/* The Lab notes card, open as it opens for real: its header row, then the
          notebook body behind the same `border-t`. */}
      <div className="px-7 py-4">
        <div className="rounded-xl border border-slate-200 bg-white shadow-xs">
          <div className="flex items-center gap-2 px-4 py-3">
            <Skeleton className="h-4 w-4" />
            <Skeleton className="h-4 w-20" />
            <Skeleton className="ml-auto h-4 w-4" />
            <Skeleton className="h-7 w-16" />
          </div>
          <div className="space-y-2 border-t border-slate-200 px-4 py-3">
            <Skeleton className="h-3.5 w-full max-w-xl" />
            <Skeleton className="h-3.5 w-full max-w-md" />
          </div>
        </div>
      </div>

      {/* The Composition / History bar. The real `TabsList` is `h-9` with
          `-mb-px` on this same hairline, so one bar of that height and offset
          leaves the rule below it exactly where it will stay. */}
      <div className="border-b border-slate-200 bg-white px-7">
        <Skeleton className="-mb-px h-9 w-56 rounded-lg" />
      </div>

      {/* The Composition tab's body: `p-6`, then the toggle row, the grid and
          the footer at `space-y-4`. */}
      <div className="p-6">
        <div className="space-y-4">
          {/* MP-723's Operating procedure panel, COLLAPSED as it opens for real:
              one row, so the toggle row, the grid and the footer below it do not
              jump when the formula lands. */}
          <div className="rounded-xl border border-slate-200 bg-white shadow-xs">
            <div className="flex items-center gap-2 px-4 py-3">
              <Skeleton className="h-4 w-4" />
              <Skeleton className="h-4 w-36" />
              <Skeleton className="h-3.5 w-64" />
              <Skeleton className="ml-auto h-4 w-4" />
            </div>
          </div>

          {/* The Edit-composition toggle and the note that explains it. The
              Reset-column-widths button that shares this row appears only once
              a column has been moved, so it has no placeholder here. */}
          <div className="flex items-center gap-3">
            <Skeleton className="h-8 w-40" />
            <Skeleton className="h-3 w-80" />
          </div>

          <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-xs">
            <Table
              className="table-fixed [&_tr]:border-slate-200"
              style={{
                width: "100%",
                minWidth: compositionTableWidth(
                  DEFAULT_COMPOSITION_COLUMN_WIDTHS,
                  DEFAULT_COMPOSITION_COLUMN_VISIBILITY,
                ),
              }}
            >
              <colgroup>
                {SKELETON_COLUMNS.map((column) => (
                  <col
                    key={column.id}
                    style={
                      column.id === FILL_COLUMN_ID
                        ? undefined
                        : { width: DEFAULT_COMPOSITION_COLUMN_WIDTHS[column.id] }
                    }
                  />
                ))}
              </colgroup>
              <TableHeader>
                {/* `bg-slate-50`: the same chrome fill the real header row
                    carries, one of the only two grey fills on this page. */}
                <TableRow className="bg-slate-50 hover:bg-transparent">
                  {SKELETON_COLUMNS.map((column) => (
                    <TableHead key={column.id} className="px-1">
                      {/* `#` and the row-actions column have no label to stand in for. */}
                      {column.resizable ? <Skeleton className="h-2.5 w-2/3" /> : null}
                    </TableHead>
                  ))}
                </TableRow>
              </TableHeader>
              <TableBody>
                {SKELETON_PHASES.flatMap((phase) => [
                  // A phase header is space, a label and the row's own rule —
                  // `pt-5` and no `border-t`, exactly as the grid renders it.
                  <TableRow key={`phase:${phase.label}`} className="hover:bg-transparent">
                    <TableCell colSpan={SKELETON_COLUMNS.length} className="px-2 pt-5 pb-2">
                      <div className="flex items-center gap-2.5">
                        <Skeleton className="h-2.5 w-20" />
                        <Skeleton className="h-2.5 w-12" />
                      </div>
                    </TableCell>
                  </TableRow>,
                  ...phase.rowIds.map((rowId) => (
                    <TableRow key={rowId} className="hover:bg-transparent">
                      {SKELETON_COLUMNS.map((column) => (
                        <TableCell key={column.id} className="px-1 py-2">
                          <Skeleton className={cn("h-4", CELL_BAR_CLASS[column.id])} />
                        </TableCell>
                      ))}
                    </TableRow>
                  )),
                ])}
              </TableBody>
            </Table>
          </div>

          {/* The footer's three blocks: Total, Estimated cost, Reference weight. */}
          <div className="flex flex-wrap items-start gap-x-10 gap-y-4 rounded-xl border border-slate-200 bg-white px-5 py-4 shadow-xs">
            <div className="min-w-[180px]">
              <Skeleton className="h-2.5 w-14" />
              <Skeleton className="mt-1.5 h-6 w-28" />
            </div>
            <div className="min-w-[240px] flex-1">
              <Skeleton className="h-2.5 w-24" />
              <Skeleton className="mt-1.5 h-6 w-40" />
            </div>
            <div className="min-w-[180px]">
              <Skeleton className="h-2.5 w-28" />
              <Skeleton className="mt-1.5 h-6 w-24" />
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
