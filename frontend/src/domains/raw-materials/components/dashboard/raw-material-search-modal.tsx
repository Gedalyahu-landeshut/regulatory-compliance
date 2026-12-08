"use client"

import * as React from "react"
import { useRouter } from "next/navigation"
import {
  useReactTable,
  getCoreRowModel,
  getSortedRowModel,
  type ColumnDef,
  type SortingState,
} from "@tanstack/react-table"
import { ArrowUpDown, Loader2 } from "lucide-react"

import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { useRawMaterialList } from "@/domains/raw-materials/hooks/dashboard/use-raw-material-list"
import { RawMaterialFilters } from "@/domains/raw-materials/features/dashboard/components/raw-material-filters"
import type { RawMaterial, RawMaterialFilterCriteria } from "@/domains/raw-materials/models"

interface RawMaterialSearchModalProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  currentMaterialId?: string
  /**
   * Turns the modal into a PICKER. When provided, clicking a row calls this with
   * the chosen material and closes the modal instead of navigating to the
   * material's page. Callers that omit it keep the original navigation
   * behaviour, which is what the raw-material detail layout relies on.
   *
   * Added for the formula composition grid's advanced search (MP-690), which
   * needs to pick a material into a grid row rather than leave the page.
   *
   * RETURN `false` TO REFUSE THE PICK: the modal then stays open with the
   * search and filters the user typed still in place, so they can choose
   * another material. A caller that applies its own rule to the chosen material
   * (the composition grid refuses a material whose status is not usable in formulas)
   * needs this — closing on a refusal resets every filter through the effect
   * below and costs the user the search that found the row.
   *
   * Returning `void` — what every existing caller does — closes the modal, so
   * this is additive and no consumer changes.
   *
   * IT MAY BE ASYNCHRONOUS, and is awaited. The composition grid's refusal is
   * not only its own status pre-check: the write it then issues can itself be
   * refused by the server (the §4.4 composition lock, or the eligibility rule
   * the pre-check only mirrors). A synchronous signature made that verdict unreachable — a returned promise is
   * never `=== false`, so the modal closed on every write it fired.
   */
  onSelect?: (material: RawMaterial) => boolean | void | Promise<boolean | void>
  /**
   * Opens the modal with its Site filter already set to this code.
   *
   * Added for the formula composition grid (MP-690): a formulator picking a
   * raw material for a formula line wants that formula's industrial site, not a list
   * spanning every site. It is only a DEFAULT — the user can clear or change
   * the Site field like any other filter, and closing the modal restores this
   * value rather than clearing it.
   *
   * Omitted by every other caller, which keeps the unfiltered behaviour.
   */
  defaultSiteCode?: string | null
}

export function RawMaterialSearchModal({
  open,
  onOpenChange,
  currentMaterialId,
  onSelect,
  defaultSiteCode = null,
}: RawMaterialSearchModalProps) {
  const router = useRouter()
  const [filters, setFilters] = React.useState<RawMaterialFilterCriteria>({
    searchTerm: "",
    siteCode: defaultSiteCode,
    supplierCode: null,
    rawMaterialCode: null,
    status: "all",
    internalStatusCode: null,
  })
  const [sorting, setSorting] = React.useState<SortingState>([
    { id: "commercialName", desc: false },
  ])

  /**
   * Whether rows are collapsed to one per commercial name.
   *
   * OFF while a raw-material code filter is active, because that code is
   * per-site: see the grouping block below. It also decides how the Site and
   * Code MP columns render — grouped, they summarise ("3 sites", "Cliquer pour
   * voir"); ungrouped, each row shows its own site and its own code, which is
   * the whole point of having searched for one.
   */
  const groupByName = !filters.rawMaterialCode?.trim()

  // Use custom hook for data management.
  //
  // EVERY CRITERION THIS MODAL CAN ACTUALLY COLLECT GOES TO THE SERVER. Only
  // `searchTerm` and `siteCode` used to be passed, so the panel's Supplier and
  // Raw Material Code fields were written into `filters` and read by nothing:
  // "Apply Filters" did nothing at all for either. `useRawMaterialList` already
  // forwards both to `getRawMaterials`, which maps each onto a request param —
  // the modal was the only broken link.
  //
  // SERVER-SIDE IS THE ONLY CORRECT LAYER for them. The hook fetches ONE page of
  // 50 rows, so a criterion applied to that window alone returns zero results for
  // a code that exists beyond it — the trap the Site filter already hit.
  //
  // STATUS IS DELIBERATELY NOT A CRITERION HERE, and the two status fields are
  // reconciled by neither being read. `RawMaterialFilterCriteria` carries both a
  // deprecated free-text `status` and the `internalStatusCode` the panel's
  // dropdown writes; this modal passes no `internalStatuses` to the panel, so
  // that dropdown has no options and the field can never be set — which is the
  // PO's ruling (MP-690 DELTA 2: no status/eligibility filter on this shared
  // modal). What was here instead was a client-side comparison of
  // `material.internalStatusName` against `filters.status` — a NAME against a
  // field only the code dropdown can write — so it could never match and was
  // removed rather than repaired. Both fields stay on the state object below
  // because the shared panel reads them (its active-filter count, its Clear All).
  const { materials, loading } = useRawMaterialList({
    searchTerm: filters.searchTerm,
    siteCode: filters.siteCode,
    supplierCode: filters.supplierCode,
    rawMaterialCode: filters.rawMaterialCode,
  })

  // Apply the client-side backstop and the name grouping.
  const filteredMaterials = React.useMemo(() => {
    const siteCodeNeedle = filters.siteCode?.trim().toLowerCase() ?? null
    const filtered = materials.filter((material) => {
      // Site Code filter. A backstop for the server-side one above — hence the
      // case-INSENSITIVE comparison: an exact `!==` against a server that
      // echoes a different casing would empty a list the server had already
      // narrowed correctly.
      if (siteCodeNeedle && material.siteCode?.trim().toLowerCase() !== siteCodeNeedle) {
        return false
      }

      return true
    })

    // Group by commercial name, so a material carried by several sites is one
    // row — EXCEPT while a raw-material code filter is active.
    //
    // A RAW-MATERIAL CODE IS PER SITE, and the grouping keeps the FIRST row per
    // name. Filtering by a code and then grouping can therefore drop the very
    // row that matched and keep another site's row of the same material, which
    // is the search silently answering a different question. The modal used to
    // group unconditionally regardless.
    //
    // THIS IS THE ONLY DECIDER, which is why the modal passes
    // `enableGrouping={false}` to the filter panel below: its "Group by
    // Material" switch is a real user control on the dashboard, and offering it
    // here would let the user ask for grouping that this rule then overrides.
    if (!groupByName) {
      return filtered
    }

    const seenNames = new Set<string>()
    return filtered.filter((material) => {
      const nameLower = material.commercialName.toLowerCase()
      if (seenNames.has(nameLower)) {
        return false
      }
      seenNames.add(nameLower)
      return true
    })
  }, [materials, filters, groupByName])

  // Table columns - enriched with all available backend data (matching dashboard)
  const columns = React.useMemo<ColumnDef<RawMaterial>[]>(
    () => [
      {
        accessorKey: "commercialName",
        header: ({ column }) => (
          <Button
            variant="ghost"
            size="sm"
            onClick={() => column.toggleSorting(column.getIsSorted() === "asc")}
            className="-ml-3"
          >
            Nom Commercial
            <ArrowUpDown className="ml-2 h-4 w-4" />
          </Button>
        ),
        cell: ({ row }) => {
          // Count how many sites have this material. Only meaningful while rows
          // ARE grouped — ungrouped, each row is already one site.
          const siteCount = materials.filter(
            (m) => m.commercialName.toLowerCase() === row.original.commercialName.toLowerCase()
          ).length

          return (
            <div className="flex items-center gap-2">
              <span className="font-medium text-slate-900">{row.original.commercialName}</span>
              {groupByName && siteCount > 1 && (
                <Badge variant="secondary" className="text-xs px-2 py-0.5">
                  {siteCount} sites
                </Badge>
              )}
            </div>
          )
        },
      },
      {
        accessorKey: "siteCode",
        header: ({ column }) => (
          <Button
            variant="ghost"
            size="sm"
            onClick={() => column.toggleSorting(column.getIsSorted() === "asc")}
            className="-ml-3"
          >
            Site
            <ArrowUpDown className="ml-2 h-4 w-4" />
          </Button>
        ),
        cell: ({ row }) => {
          // Count sites for this material. Ungrouped (a code search), the row IS
          // one site and must name it rather than summarise a group it no longer
          // stands for.
          const siteCount = materials.filter(
            (m) => m.commercialName.toLowerCase() === row.original.commercialName.toLowerCase()
          ).length

          // Single site: show it inline
          if (!groupByName || siteCount === 1) {
            return (
              <span className="text-sm text-slate-700 font-medium">{row.original.siteCode}</span>
            )
          }

          // Multiple sites: show summary
          return (
            <div className="flex items-center gap-1.5">
              <Badge variant="outline" className="text-xs px-2 py-0.5 font-normal text-slate-600">
                {siteCount} sites
              </Badge>
            </div>
          )
        },
      },
      {
        accessorKey: "rawMaterialCode",
        header: ({ column }) => (
          <Button
            variant="ghost"
            size="sm"
            onClick={() => column.toggleSorting(column.getIsSorted() === "asc")}
            className="-ml-3"
          >
            Code MP
            <ArrowUpDown className="ml-2 h-4 w-4" />
          </Button>
        ),
        cell: ({ row }) => {
          // Count sites for this material. Ungrouped (a code search), show the
          // row's OWN code — hiding it behind "Cliquer pour voir" would hide the
          // very value the user searched for.
          const siteCount = materials.filter(
            (m) => m.commercialName.toLowerCase() === row.original.commercialName.toLowerCase()
          ).length

          // Single site: show code inline
          if (!groupByName || siteCount === 1) {
            return (
              <span className="text-sm font-mono text-slate-700">
                {row.original.rawMaterialCode}
              </span>
            )
          }

          // Multiple sites: show placeholder
          return (
            <span className="text-xs text-slate-400 italic">
              Cliquer pour voir
            </span>
          )
        },
      },
      {
        accessorKey: "internalStatusName",
        header: ({ column }) => (
          <Button
            variant="ghost"
            size="sm"
            onClick={() => column.toggleSorting(column.getIsSorted() === "asc")}
            className="-ml-3"
          >
            Statut
            <ArrowUpDown className="ml-2 h-4 w-4" />
          </Button>
        ),
        cell: ({ row }) => {
          const statusName = row.original.internalStatusName
          // No status assigned: neutral badge. Such a material is not usable in formulas (MP-706),
          // so it must not borrow the label or colour of a real status.
          if (!statusName) {
            return (
              <Badge variant="outline" className="font-semibold text-slate-500">
                No status
              </Badge>
            )
          }
          const statusColor = row.original.internalStatusColorCode || "#10b981"

          return (
            <Badge
              style={{
                backgroundColor: statusColor,
                color: "#FFFFFF",
                borderRadius: "6px",
                fontWeight: "600",
                fontSize: "0.75rem",
                padding: "4px 12px",
                textTransform: "capitalize",
                boxShadow: "0 1px 2px rgba(0, 0, 0, 0.05)",
              }}
            >
              {statusName}
            </Badge>
          )
        },
      },
    ],
    [materials, groupByName]
  )

  // Table instance
  const table = useReactTable({
    data: filteredMaterials,
    columns,
    state: { sorting },
    getCoreRowModel: getCoreRowModel(),
    getSortedRowModel: getSortedRowModel(),
    onSortingChange: setSorting,
  })

  // Handle row click. In picker mode the caller consumes the material and the
  // modal closes — unless the caller REFUSED the pick by returning false, in
  // which case it stays open with the search intact so another row can be
  // chosen. Anything else, `undefined` included, closes as before.
  //
  // The verdict is AWAITED, so a caller whose refusal depends on a write it has
  // to issue first can report it. A promise is never `=== false`, so comparing
  // without awaiting closed the modal on every such pick.
  const handleRowClick = async (material: RawMaterial) => {
    if (onSelect) {
      if ((await onSelect(material)) === false) return
      onOpenChange(false)
      return
    }
    router.push(`/raw-materials/${material.rawMaterialId}`)
    onOpenChange(false)
  }

  // Reset filters when modal closes — back to the caller's DEFAULT site, not to
  // "every site". A picker opened for one formula must reopen on that formula's
  // site; clearing to null would make the default a one-shot.
  React.useEffect(() => {
    if (!open) {
      setFilters({
        searchTerm: "",
        siteCode: defaultSiteCode,
        supplierCode: null,
        rawMaterialCode: null,
        status: "all",
        internalStatusCode: null,
      })
    }
  }, [open, defaultSiteCode])

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="!w-screen h-[90vh] !max-w-none max-h-[90vh] overflow-hidden flex flex-col !p-0">
        <div className="p-6 flex flex-col h-full overflow-hidden">
        <DialogHeader>
          <DialogTitle>Search Raw Material</DialogTitle>
          <DialogDescription>
            {onSelect
              ? "Click on a raw material to add it to the row"
              : "Click on a raw material to view details"}
          </DialogDescription>
        </DialogHeader>

        {/* Filters.
            NO "Group by Material" SWITCH HERE (`enableGrouping={false}`). This
            modal decides grouping from its own criteria — `groupByName` above is
            off while a raw-material code filter is active, because that code is
            per-site — so a user control would be a second source of truth for
            the same decision, and one that could contradict what the table
            actually does. The shared panel's switch is a real, wired control on
            the dashboard, where grouping genuinely is the user's choice. */}
        <RawMaterialFilters
          filters={filters}
          onFiltersChange={setFilters}
          defaultShowAdvanced={true}
          enableGrouping={false}
        />

        {/* Results Count */}
        <div className="flex items-center justify-between border-b border-slate-200 pb-2">
          <div className="flex items-center gap-2">
            {loading ? (
              <div className="flex items-center gap-2 text-sm text-slate-600">
                <Loader2 className="h-4 w-4 animate-spin" />
                Loading...
              </div>
            ) : (
              <p className="text-sm text-slate-600">
                <span className="font-semibold text-slate-900">{filteredMaterials.length}</span>{" "}
                result{filteredMaterials.length !== 1 ? "s" : ""}
              </p>
            )}
          </div>
        </div>

        {/* Table */}
        <div className="flex-1 overflow-auto">
          <div className="rounded-lg border border-slate-200 bg-white">
            <Table>
              <TableHeader>
                {table.getHeaderGroups().map((headerGroup) => (
                  <TableRow key={headerGroup.id} className="bg-slate-50">
                    {headerGroup.headers.map((header) => (
                      <TableHead key={header.id} className="font-semibold text-slate-700">
                        {header.isPlaceholder
                          ? null
                          : header.column.columnDef.header
                            ? typeof header.column.columnDef.header === "function"
                              ? header.column.columnDef.header(header.getContext())
                              : header.column.columnDef.header
                            : null}
                      </TableHead>
                    ))}
                  </TableRow>
                ))}
              </TableHeader>
              <TableBody>
                {table.getRowModel().rows.length === 0 ? (
                  <TableRow>
                    <TableCell
                      colSpan={columns.length}
                      className="h-32 text-center text-slate-500"
                    >
                      {loading ? "Loading..." : "No raw materials found"}
                    </TableCell>
                  </TableRow>
                ) : (
                  table.getRowModel().rows.map((row) => {
                    const isCurrent = currentMaterialId && row.original.rawMaterialId === currentMaterialId
                    return (
                      <TableRow
                        key={row.id}
                        onClick={() => void handleRowClick(row.original)}
                        className={`cursor-pointer transition-colors hover:bg-slate-100 ${
                          isCurrent ? "bg-blue-50 border-l-4 border-l-blue-500" : ""
                        }`}
                      >
                        {row.getVisibleCells().map((cell) => (
                          <TableCell key={cell.id}>
                            {typeof cell.column.columnDef.cell === "function"
                              ? cell.column.columnDef.cell(cell.getContext())
                              : null}
                          </TableCell>
                        ))}
                      </TableRow>
                    )
                  })
                )}
              </TableBody>
            </Table>
          </div>
        </div>
        </div>
      </DialogContent>
    </Dialog>
  )
}
