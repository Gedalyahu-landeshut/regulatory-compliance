"use client"

/**
 * All groups — the catalog section of the Multisourcing tab (MP-701, AC-E4 … AC-E6)
 *
 * Every group the system holds, **active and inactive, with members or none**. Selecting a row
 * opens that group's identity card, which is where Code, Name and Comment can be edited.
 *
 * **This is not the join list, and must never be read as one.** The assign dialog offers only
 * groups whose composition is identical to this raw material's, that are active, and that do not
 * already hold it — AC4, enforced in the data layer. The catalog answers a different question
 * ("which groups exist") for a different purpose (consultation and identity editing), filters
 * nothing, and does not even know which raw material is being viewed. A row here is not an offer to
 * join: there is no join action on this card or in the dialog it opens.
 *
 * **A collapsible section, closed when the tab opens, counted in its own title** (AC-E5). The count
 * is `totalElements` — every group matching the current search, across every page — and never the
 * rows on screen, which would read "All groups (50)" for a 120-group catalog. That is also why the
 * container fetches the first page while this section is still collapsed: the title has to be
 * right before anything is expanded. It is the **last** section of the tab, which is where MP-703's
 * comparative table of a group's members will land above it.
 *
 * **The count is dropped whenever the total is not yet known: while the read has failed, and while
 * the first read is still in flight.** A number over a read that failed is a claim the data never
 * supported, and a `0` over a read that has not arrived is the same claim — `totalElements`
 * initialises to 0 — while the only thing that would explain either (the `ErrorState`, the table)
 * is inside `CollapsibleContent`, rendered not at all while the section is closed. The header says
 * so for the failure; for the in-flight case it simply says nothing it cannot support. See the
 * comment on the title itself.
 *
 * **Paging is the application's standard paging** (AC-E6): the page state arrives as props and goes
 * straight to `SimpleDataTable`, which renders the shared `TablePagination`. No global filter is
 * passed to the table — the search already narrowed the whole catalog in the data layer, and
 * filtering the page again in the browser would hide rows the server counted.
 *
 * **The four headers are plain text, with no sort control, for that same reason.** The catalog's
 * order is the data layer's contract — Group Code ascending, case-insensitive, and total
 * (`lib/multisourcing-catalog.ts`) — and no AC asks for a user-chosen one. A sortable header here
 * would advertise an ordering that nothing threads through to the query, and TanStack v8's
 * client-side sorted row model would reorder the current page alone under server-side paging: a
 * sort that silently lies about every other page.
 *
 * Dumb by design: the page, its search term, its totals and its failure all arrive as props from the
 * container, which owns the hook.
 */

import * as React from "react"
import { ChevronDown, ChevronRight } from "lucide-react"
import type { ColumnDef } from "@tanstack/react-table"

import { Badge } from "@/shared/ui/badge"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Collapsible, CollapsibleContent, CollapsibleTrigger } from "@/shared/ui/collapsible"
import { SearchInput, SimpleDataTable } from "@/shared/components"
import { ErrorState } from "@/shared/components/states"

import type { MultisourcingGroupCatalogEntry } from "@/domains/raw-materials/types/multisourcing"

interface AllGroupsCardProps {
  /** One page of rows, already ordered and already narrowed by the search, in the data layer. */
  groups: MultisourcingGroupCatalogEntry[]
  loading: boolean
  error: Error | null
  search: string
  setSearch: (value: string) => void
  /** 0-indexed. */
  currentPage: number
  pageSize: number
  totalPages: number
  /** Every matching group across all pages — the number in this section's title (AC-E5). */
  totalElements: number
  onPreviousPage: () => void
  onNextPage: () => void
  onPageSizeChange: (size: number) => void
  refetch: () => Promise<void>
  onSelect: (entry: MultisourcingGroupCatalogEntry) => void
}

/** The repo's `statusStyles` map pattern — one place, two states. */
const statusStyles = {
  active: "bg-green-100 text-green-800",
  inactive: "bg-slate-100 text-slate-600",
} as const

export function AllGroupsCard({
  groups,
  loading,
  error,
  search,
  setSearch,
  currentPage,
  pageSize,
  totalPages,
  totalElements,
  onPreviousPage,
  onNextPage,
  onPageSizeChange,
  refetch,
  onSelect,
}: AllGroupsCardProps) {
  // AC-E5: closed when the tab opens. Local, because nothing outside this card has an opinion about
  // it — the data it holds is fetched by the container either way.
  const [open, setOpen] = React.useState(false)

  /**
   * Closing the section also clears its search term, because the title counts `totalElements` —
   * the **filtered** total. Radix `CollapsibleContent` renders no children when closed, so a term
   * left in place would take the `SearchInput` off screen while the number it produced stayed in
   * the title: "All groups (1)" with nothing visible to explain the 1. Clearing it puts the hook
   * back on page 0 of the unfiltered catalog, so a closed section always states the number of
   * groups (AC3 / AC-E5). A term typed while the section stays open is untouched.
   */
  const handleOpenChange = React.useCallback(
    (next: boolean) => {
      setOpen(next)
      if (!next && search !== "") setSearch("")
    },
    [search, setSearch]
  )

  const columns = React.useMemo<ColumnDef<MultisourcingGroupCatalogEntry>[]>(
    () => [
      {
        accessorKey: "code",
        header: "Group Code",
        cell: ({ row }) => (
          <span className="font-semibold text-slate-900">{row.original.code}</span>
        ),
      },
      {
        accessorKey: "name",
        header: "Group Name",
        // AC-E3: an unset name renders as nothing in its place, here as much as on the card.
        cell: ({ row }) =>
          row.original.name ? (
            <span className="text-slate-700">{row.original.name}</span>
          ) : null,
      },
      {
        accessorKey: "memberCount",
        header: "Members",
        cell: ({ row }) => <span className="text-slate-700">{row.original.memberCount}</span>,
      },
      {
        accessorKey: "active",
        header: "Status",
        cell: ({ row }) =>
          row.original.active ? (
            <Badge className={statusStyles.active}>Active</Badge>
          ) : (
            <Badge className={statusStyles.inactive}>Inactive</Badge>
          ),
      },
    ],
    []
  )

  // Inactive rows are dimmed rather than hidden: AC-E4 requires them to be listed and openable.
  // There is no "show inactive" toggle for the same reason — a group that lost its last member is
  // kept on purpose, and the catalog is where it stays reachable.
  const rowClassName = React.useCallback(
    (row: MultisourcingGroupCatalogEntry) => (row.active ? "" : "opacity-60"),
    []
  )

  return (
    <Collapsible open={open} onOpenChange={handleOpenChange}>
      <Card>
        {/* The whole header is the toggle, as on the batch analysis card. A `<button>` rather than
            a clickable `<div>`: it has to be reachable and operable from the keyboard. */}
        <CardHeader className="px-0">
          <CollapsibleTrigger asChild>
            <button
              type="button"
              className="flex w-full items-center justify-between gap-3 px-6 py-1 text-left hover:bg-slate-50"
            >
              {/* The count is a positive claim about the catalog, so it is **dropped whenever the
                  total is not yet known** — which is two cases, not one:
                   - **the last read failed.** It is dropped on a *later* failure too: a stale total
                     beside an error is the same claim. The word below is the failure's only surface
                     while the section is collapsed; the retry is the `ErrorState` an expand away.
                   - **the first read is still in flight.** `totalElements` initialises to 0
                     (`use-all-groups.ts`), so until a page has arrived "All groups (0)" states that
                     the system holds no group — and the only thing that could contradict it (the
                     table, the `ErrorState`) lives inside `CollapsibleContent`, which Radix renders
                     not at all while the section is closed. The condition is
                     `loading && totalElements === 0`, so a *re-*read (a search, a page change)
                     **whose previous total was non-zero** keeps the number it already has rather
                     than flickering the title. It cannot tell "no page has ever arrived" from "the
                     last page legitimately said 0", so a re-read issued while the title reads
                     "All groups (0)" — change the term after a search that matched nothing, or
                     collapse the section, which clears the term (`handleOpenChange` below) — does
                     drop the count for that one round trip. That is the harmless direction and the
                     reason the condition is left as it is: an absent count asserts nothing, which
                     is the false claim this exists to prevent, and a `hasLoadedOnce` flag would
                     reach `UseAllGroupsReturn`, the barrel and the container for a 150 ms
                     cosmetic transient.
                  Both windows are reachable on real data: the **loading** one on every tab open,
                  which is the first thing the tab shows, and the **error** one on any failure of
                  `GET /v1/multisourcing-groups` (the read passes `suppressToast`, so this card is
                  the only surface that reports it). */}
              <span className="flex items-center gap-2">
                <CardTitle>
                  {error || (loading && totalElements === 0)
                    ? "All groups"
                    : `All groups (${totalElements})`}
                </CardTitle>
                {error && (
                  <span className="text-sm font-medium text-destructive">Unavailable</span>
                )}
              </span>
              {open ? (
                <ChevronDown className="h-4 w-4 shrink-0 text-slate-400" />
              ) : (
                <ChevronRight className="h-4 w-4 shrink-0 text-slate-400" />
              )}
            </button>
          </CollapsibleTrigger>
        </CardHeader>

        <CollapsibleContent>
          <CardContent className="space-y-4">
            <SearchInput
              value={search}
              onChange={setSearch}
              placeholder="Search by group code, name or comment..."
              ariaLabel="Search all Multisourcing groups"
            />

            {error ? (
              // Ahead of the table on purpose: a list that failed to load is also `[]`, and the
              // table's own empty message would be a positive claim about data that never arrived.
              <ErrorState
                error={error}
                title="Failed to Load Multisourcing Groups"
                onRetry={refetch}
                isRetrying={loading}
                retryText="Retry"
              />
            ) : (
              <SimpleDataTable
                columns={columns}
                data={groups}
                loading={loading}
                onRowClick={onSelect}
                rowClassName={rowClassName}
                // The search narrows the list in the data layer, so `[]` under a term means "nothing
                // matches", not "nothing exists" — the unconditional sentence would be false then.
                emptyMessage={
                  search.trim()
                    ? "No group matches this search."
                    : "No Multisourcing group has been created yet."
                }
                // Server-side paging (AC-E6). All five are required together for the shared
                // `TablePagination` to render at all; no `globalFilter`, so the page the server
                // sent is the page shown.
                //
                // `pageSize` is **two** things in `SimpleDataTable`: the number the pagination bar
                // shows and the number of skeleton rows its loading branch renders
                // (`Array.from({ length: pageSize || 20 })`). There is no separate skeleton prop and
                // the shared component may not be changed from here, so 50 (or 100) skeleton rows
                // re-flow this card — which has no definite height — on every catalog load. **Still
                // open**, not fixed by the flip: both remedies (a skeleton prop on the shared
                // component, or a pane with a definite height) are outside the flip's contract. The
                // reasoning and the two rejected alternatives are in `lib/multisourcing-catalog.ts`.
                currentPage={currentPage}
                totalPages={totalPages}
                pageSize={pageSize}
                totalElements={totalElements}
                onPreviousPage={onPreviousPage}
                onNextPage={onNextPage}
                onPageSizeChange={onPageSizeChange}
              />
            )}
          </CardContent>
        </CollapsibleContent>
      </Card>
    </Collapsible>
  )
}
