"use client"

import { ColumnDef } from "@tanstack/react-table"
import type { ContactResponse } from "@/domains/companies/types"
import { createActionsColumn } from "@/shared/lib/table-utils"
import { TruncatedCell } from "@/shared/components/truncated-cell"

interface CreateContactsColumnsProps {
  onEdit: (entry: ContactResponse) => void
  onDelete: (entry: ContactResponse) => void
}

export function createContactsColumns({
  onEdit,
  onDelete,
}: CreateContactsColumnsProps): ColumnDef<ContactResponse>[] {
  return [
    {
      id: "fullName",
      header: "Name",
      size: 200,
      cell: ({ row }) => {
        const { title, firstName, lastName } = row.original
        const parts = [title, firstName, lastName].filter(Boolean)
        return (
          <TruncatedCell
            value={parts.join(" ")}
            className="text-xs font-medium text-slate-900"
          />
        )
      },
    },
    {
      accessorKey: "jobTitle",
      header: "Job Title",
      size: 200,
      cell: ({ row }) => (
        <TruncatedCell
          value={row.original.jobTitle || "—"}
          className="text-xs text-slate-600"
        />
      ),
    },
    {
      accessorKey: "siteName",
      header: "Site",
      size: 180,
      cell: ({ row }) => (
        <TruncatedCell
          value={row.original.siteName || "—"}
          className="text-xs"
        />
      ),
    },
    {
      accessorKey: "phoneNumber",
      header: "Phone",
      size: 160,
      cell: ({ row }) => (
        <span className="text-xs text-slate-600">
          {row.original.phoneNumber || "—"}
        </span>
      ),
    },
    {
      accessorKey: "email",
      header: "Email",
      size: 220,
      cell: ({ row }) => (
        <span className="text-xs text-slate-600">
          {row.original.email || "—"}
        </span>
      ),
    },
    createActionsColumn<ContactResponse>({
      onEdit,
      onDelete,
      size: 100,
      enableHiding: false,
    }),
  ]
}
