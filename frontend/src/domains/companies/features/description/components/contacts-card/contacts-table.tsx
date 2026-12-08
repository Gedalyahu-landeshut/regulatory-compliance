"use client"

import * as React from "react"
import type { ContactResponse } from "@/domains/companies/types"
import { createContactsColumns } from "@/domains/companies/lib/contacts-columns"
import { SimpleDataTable } from "@/shared/components"

interface ContactsTableProps {
  contacts: ContactResponse[]
  onEdit: (contact: ContactResponse) => void
  onDelete: (contact: ContactResponse) => void
}

export function ContactsTable({ contacts, onEdit, onDelete }: ContactsTableProps) {
  const columns = React.useMemo(
    () => createContactsColumns({ onEdit, onDelete }),
    [onEdit, onDelete]
  )

  return (
    <SimpleDataTable
      columns={columns}
      data={contacts}
      emptyMessage="No contacts found."
    />
  )
}
