// src/domains/formulation/features/formulas/lib/formula-audit-columns.tsx
import type { ColumnDef } from "@tanstack/react-table"
import { TruncatedCell } from "@/shared/components"
import { formatFullDate } from "@/shared/lib/table-utils"
import { auditEventLabel, describeAuditEvent } from "./formula-audit"
import type { FormulaAuditEvent, FormulaStatusRef } from "../types"

/**
 * History tab columns (§6.3): Date · Event · User · Detail. Read-only — the
 * audit trail cannot be modified or deleted, so there is no actions column.
 * Rows arrive already sorted date-descending from the server.
 *
 * `statuses` resolves the status CODES an entry stores into their current
 * labels for the Detail column.
 */
export function buildAuditColumns(
  statuses: readonly FormulaStatusRef[],
): ColumnDef<FormulaAuditEvent>[] {
  return [
    {
      accessorKey: "at",
      id: "at",
      header: "Date",
      cell: ({ row }) => (
        <span className="whitespace-nowrap text-[12px] text-slate-600">
          {formatFullDate(row.original.at)}
        </span>
      ),
    },
    {
      accessorKey: "type",
      id: "type",
      header: "Event",
      cell: ({ row }) => (
        <span className="whitespace-nowrap text-sm font-medium text-slate-800">
          {auditEventLabel(row.original)}
        </span>
      ),
    },
    {
      accessorKey: "by",
      id: "by",
      header: "User",
      cell: ({ row }) => <span className="text-sm text-slate-700">{row.original.by}</span>,
    },
    {
      id: "detail",
      header: "Detail",
      cell: ({ row }) => (
        <TruncatedCell
          value={describeAuditEvent(row.original, statuses)}
          className="max-w-[420px]"
        />
      ),
    },
  ]
}
