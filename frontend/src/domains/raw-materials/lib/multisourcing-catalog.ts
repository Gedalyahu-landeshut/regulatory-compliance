/**
 * All groups catalog — paging contract (MP-701, AC-E4 / AC-E6)
 *
 * The catalog is read as **one page at a time, ordered by Group Code ascending,
 * case-insensitively**, through the application's standard paging controls. Both halves are stated
 * here once and used by both layers:
 *
 *  - `api/multisourcing-groups.ts` — `listAllGroups` always sends `page` **and** `size`, so the
 *    catalog is never silently shortened to Spring's `@PageableDefault(size = 20)` while the
 *    control claims 50. It sends no `sort`: the order is pinned server-side (`ORDER BY LOWER(code)`
 *    in the catalog query, with the request's `Sort` discarded), so it is a contract rather than a
 *    client choice;
 *  - `hooks/multisourcing/use-all-groups.ts` — starts at page 0 of `ALL_GROUPS_DEFAULT_PAGE_SIZE`;
 *  - `features/multisourcing/components/all-groups-card.tsx` — hands the page state to
 *    `SimpleDataTable`, which renders the shared `TablePagination`.
 *
 * **AC-E6, and why the default is 50 rather than the repo's more common 20.** The PO replaced the
 * earlier "first 200 groups, search to narrow" cap with the application's standard paging: a page
 * size and real page controls. The sizes a user can pick from are the shared control's own —
 * `TablePagination`'s `pageSizeOptions`, which default to **50 and 100**
 * (`shared/components/table-pagination.tsx`) — and a default that is **not** one of them would
 * leave that control's `Select` showing an empty value on first paint. Hence 50: the first size the
 * control offers. The options are deliberately **not** re-declared here as a second list; the
 * control owns them, and the only thing this module has to guarantee is that the default is one of
 * them.
 *
 * **The second consumer of this number, and why 50 skeleton rows is accepted here.** The page size
 * the card passes to `SimpleDataTable` is also that component's **skeleton-row count** while a page
 * is loading (`Array.from({ length: pageSize || 20 })`, `shared/components/simple-data-table.tsx`).
 * The catalog is the first caller in the repo to pass 50 — every other paged list passes 20 and sits
 * in a height-constrained pane, while this table is in a `CardContent` with no definite height — and
 * the shared control offers 100, so each catalog search or page change re-flows the card by 50 or
 * 100 skeleton rows. **Still open after the mock→real flip**, which could not take it: the flip's
 * contract excludes shared-component and layout work, and both remedies are one or the other. The
 * reasons it is deferred rather than papered over are structural, not a preference:
 *
 *  - it is **observable**, not deferred for being invisible: an expanded catalog shows the skeleton
 *    for the duration of each search or page change round trip;
 *  - **the skeleton count cannot be capped at the call site.** `SimpleDataTable` exposes no skeleton
 *    prop, and `pageSize` is the same prop the pagination bar reports as "Rows per page" and the one
 *    that (with the other three) switches the table into server-side paging — so passing a smaller
 *    number would make the control lie about the page it is on. Adding a skeleton prop is a
 *    **shared-component change**, which neither this stage's nor the flip's contract allows (16
 *    base files import that module's siblings);
 *  - **bounding the table's height at the call site trades the defect for a worse one.** The
 *    component's root is `flex h-full flex-col` over an `overflow-hidden` border box: a `max-h-*`
 *    wrapper leaves `h-full` resolving against an indefinite height (so it does not constrain the
 *    50 rows, it only clips the pagination bar), and a *definite* `h-[32rem]` wrapper would work but
 *    would impose that height permanently — an empty 32rem box around however few groups a tenant
 *    actually has.
 *
 * So the number stays 50 and the re-flow is still owned by whoever may change the shared component
 * or the card's layout: either a skeleton prop on `SimpleDataTable`, or a pane with a definite
 * height. That is why the flash ships rather than being papered over here.
 *
 * Search narrows the **whole** catalog rather than one page: the server filters before cutting the
 * page, and the card passes no client-side global filter, so a page is never narrowed twice.
 *
 * The order is total: Group Code is unique case- and whitespace-insensitively (the
 * `DUPLICATE_GROUP_CODE` rule), so no two groups share a sort key and the same data always lists in
 * the same order.
 */

/** Page size the catalog opens on — the first size the shared pagination control offers. */
export const ALL_GROUPS_DEFAULT_PAGE_SIZE = 50
