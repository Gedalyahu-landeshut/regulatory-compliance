"use client"

import * as React from "react"
import { SimpleDataTable } from "@/shared/components"
import { buildAuditColumns } from "../../../lib/formula-audit-columns"
import type { FormulaAuditEvent, FormulaStatusRef } from "../../../types"

interface HistoryTabProps {
  /** One SERVER page of entries, already sorted date-descending (§6.3). */
  events: FormulaAuditEvent[]
  /** Total entries server-side, across every page. */
  totalElements: number
  page: number
  pageSize: number
  onPageChange: (page: number) => void
  onPageSizeChange: (size: number) => void
  /** Resolves the status codes an entry stores into their current labels. */
  statuses: readonly FormulaStatusRef[]
}

/**
 * §6 audit trail. Read-only: it records all significant events on a Formula and
 * cannot be modified or deleted.
 *
 * The trail is append-only and unbounded, so it is paginated SERVER-side — the
 * table controls drive `page` / `size` on `GET /v1/formulas/{id}/audit-events`
 * rather than slicing an in-memory array.
 */
export function HistoryTab({
  events, totalElements, page, pageSize, onPageChange, onPageSizeChange, statuses,
}: HistoryTabProps) {
  const columns = React.useMemo(() => buildAuditColumns(statuses), [statuses])

  const totalPages = Math.max(1, Math.ceil(totalElements / pageSize))

  return (
    <div className="p-4">
      <SimpleDataTable
        columns={columns}
        data={events}
        emptyMessage="No events recorded yet."
        currentPage={page}
        totalPages={totalPages}
        pageSize={pageSize}
        totalElements={totalElements}
        onNextPage={() => onPageChange(Math.min(page + 1, totalPages - 1))}
        onPreviousPage={() => onPageChange(Math.max(page - 1, 0))}
        onPageSizeChange={onPageSizeChange}
      />
    </div>
  )
}
