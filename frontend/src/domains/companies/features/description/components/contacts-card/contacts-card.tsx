"use client"

import * as React from "react"
import { toast } from "sonner"
import { Plus } from "lucide-react"
import type {
  SiteResponse,
  ContactResponse,
  CreateContactRequest,
  UpdateContactRequest,
} from "@/domains/companies/types"
import {
  createContact,
  updateContact,
  deleteContact,
} from "@/domains/companies/api/companies"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import { ContactsTable } from "./contacts-table"
import { AddEditContactDialog } from "./add-edit-contact-dialog"

interface ContactsCardProps {
  companyId: string
  sites: SiteResponse[]
  contacts: ContactResponse[]
  onUpdate: () => Promise<void>
  siteId?: string | null
}

const ALL_SITES = "__all__"

interface ContactGroup {
  siteId: string
  siteName: string
  contacts: ContactResponse[]
}

function sortContacts(contacts: ContactResponse[]): ContactResponse[] {
  return [...contacts].sort((a, b) => {
    const lastCmp = (a.lastName ?? "").localeCompare(b.lastName ?? "")
    if (lastCmp !== 0) return lastCmp
    return (a.firstName ?? "").localeCompare(b.firstName ?? "")
  })
}

export function ContactsCard({
  companyId,
  sites,
  contacts,
  onUpdate,
  siteId,
}: ContactsCardProps) {
  const [siteFilter, setSiteFilter] = React.useState<string>(ALL_SITES)
  const [isAddEditOpen, setIsAddEditOpen] = React.useState(false)
  const [isDeleteOpen, setIsDeleteOpen] = React.useState(false)
  const [editingContact, setEditingContact] = React.useState<ContactResponse | null>(null)
  const [deletingContact, setDeletingContact] = React.useState<ContactResponse | null>(null)

  const effectiveFilter = siteId ?? siteFilter
  const filteredContacts = React.useMemo(
    () =>
      effectiveFilter === ALL_SITES
        ? contacts
        : contacts.filter((c) => c.siteId === effectiveFilter),
    [contacts, effectiveFilter]
  )

  const showGrouped = !siteId && effectiveFilter === ALL_SITES

  const groupedContacts = React.useMemo<ContactGroup[]>(() => {
    if (!showGrouped) return []

    const groups = new Map<string, ContactResponse[]>()
    for (const contact of filteredContacts) {
      const key = contact.siteId
      if (!groups.has(key)) groups.set(key, [])
      groups.get(key)!.push(contact)
    }

    return Array.from(groups.entries())
      .map(([groupSiteId, groupContacts]) => {
        const site = sites.find((s) => s.id === groupSiteId)
        return {
          siteId: groupSiteId,
          siteName: site?.siteName || site?.city || "Unknown Site",
          contacts: sortContacts(groupContacts),
        }
      })
      .sort((a, b) => a.siteName.localeCompare(b.siteName))
  }, [filteredContacts, sites, showGrouped])

  const sortedContacts = React.useMemo(
    () => (showGrouped ? [] : sortContacts(filteredContacts)),
    [filteredContacts, showGrouped]
  )

  const dialogSites = React.useMemo(
    () => (siteId ? sites.filter((s) => s.id === siteId) : sites),
    [sites, siteId]
  )

  const handleCreate = () => {
    setEditingContact(null)
    setIsAddEditOpen(true)
  }

  const handleEdit = React.useCallback((contact: ContactResponse) => {
    setEditingContact(contact)
    setIsAddEditOpen(true)
  }, [])

  const handleDeleteRequest = React.useCallback((contact: ContactResponse) => {
    setDeletingContact(contact)
    setIsDeleteOpen(true)
  }, [])

  const handleSubmit = async (
    data: CreateContactRequest | UpdateContactRequest
  ) => {
    try {
      if (editingContact) {
        await updateContact(companyId, editingContact.id, data as UpdateContactRequest)
        toast.success("Contact updated successfully")
      } else {
        await createContact(companyId, data as CreateContactRequest)
        toast.success("Contact created successfully")
      }
      setIsAddEditOpen(false)
      setEditingContact(null)
      await onUpdate()
    } catch {
      toast.error(
        editingContact ? "Failed to update contact" : "Failed to create contact"
      )
    }
  }

  const handleDeleteConfirm = async () => {
    if (!deletingContact) return
    try {
      await deleteContact(companyId, deletingContact.id)
      toast.success("Contact deleted successfully")
      setIsDeleteOpen(false)
      setDeletingContact(null)
      await onUpdate()
    } catch {
      toast.error("Failed to delete contact")
    }
  }

  return (
    <>
      <Card className="border-slate-200 bg-white shadow-sm">
        <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-4">
          <div className="flex items-center gap-4">
            <CardTitle className="text-lg font-semibold">
              Contacts ({filteredContacts.length})
            </CardTitle>
            {!siteId && sites.length > 0 && (
              <Select value={siteFilter} onValueChange={setSiteFilter}>
                <SelectTrigger className="w-[220px] h-8 text-xs">
                  <SelectValue placeholder="Filter by site" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value={ALL_SITES}>All sites</SelectItem>
                  {sites.map((s) => (
                    <SelectItem key={s.id} value={s.id}>
                      {s.siteName || s.city}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            )}
          </div>
          <Button
            size="sm"
            onClick={handleCreate}
            disabled={sites.length === 0}
            className="gap-1.5"
          >
            <Plus className="h-3.5 w-3.5" />
            Add Contact
          </Button>
        </CardHeader>
        <CardContent>
          {sites.length === 0 ? (
            <p className="text-sm text-muted-foreground text-center py-8">
              Create a site first before adding contacts.
            </p>
          ) : filteredContacts.length === 0 ? (
            <p className="text-sm text-muted-foreground text-center py-8">
              No contacts yet. Click &quot;Add Contact&quot; to create one.
            </p>
          ) : showGrouped ? (
            <div className="space-y-6">
              {groupedContacts.map((group) => (
                <div key={group.siteId}>
                  <p className="text-xs font-semibold text-slate-500 uppercase tracking-wide mb-2">
                    {group.siteName}
                  </p>
                  <ContactsTable
                    contacts={group.contacts}
                    onEdit={handleEdit}
                    onDelete={handleDeleteRequest}
                  />
                </div>
              ))}
            </div>
          ) : (
            <ContactsTable
              contacts={sortedContacts}
              onEdit={handleEdit}
              onDelete={handleDeleteRequest}
            />
          )}
        </CardContent>
      </Card>

      <AddEditContactDialog
        open={isAddEditOpen}
        onOpenChange={setIsAddEditOpen}
        editingContact={editingContact}
        sites={dialogSites}
        onSubmit={handleSubmit}
      />

      <DeleteConfirmationDialog
        open={isDeleteOpen}
        onOpenChange={setIsDeleteOpen}
        entry={deletingContact}
        onConfirm={handleDeleteConfirm}
        getEntityName={(c) =>
          [c.firstName, c.lastName].filter(Boolean).join(" ")
        }
        getEntityType={() => "Contact"}
        warningMessage="This will permanently remove this contact."
      />
    </>
  )
}
