"use client"

import * as React from "react"
import { Pencil, Trash2, UserPlus } from "lucide-react"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { AddEditContactDialog } from "./add-edit-contact-dialog"
import type {
  BrandResponse,
  BrandContact,
  CreateContactRequest,
  UpdateContactRequest,
} from "@/domains/formulation/features/brand/types"

interface BrandContactsCardProps {
  brand: BrandResponse
  onAddContact: (data: CreateContactRequest) => Promise<void>
  onUpdateContact: (contactId: string, data: UpdateContactRequest) => Promise<void>
  onDeleteContact: (contactId: string) => Promise<void>
  showAll?: boolean
}

export function BrandContactsCard({
  brand,
  onAddContact,
  onUpdateContact,
  onDeleteContact,
  showAll = false,
}: BrandContactsCardProps) {
  const [dialogOpen, setDialogOpen] = React.useState(false)
  const [editingContact, setEditingContact] = React.useState<BrandContact | null>(null)

  const visibleContacts = showAll ? brand.contacts : brand.contacts.slice(0, 3)
  const hiddenCount = brand.contacts.length - 3

  const handleSubmit = async (data: CreateContactRequest) => {
    if (editingContact) {
      await onUpdateContact(editingContact.id, {
        firstName: data.firstName,
        lastName: data.lastName,
        role: data.role ?? null,
        email: data.email ?? null,
        phone: data.phone ?? null,
      })
    } else {
      await onAddContact(data)
    }
    setDialogOpen(false)
    setEditingContact(null)
  }

  const handleEdit = (contact: BrandContact) => {
    setEditingContact(contact)
    setDialogOpen(true)
  }

  const handleAdd = () => {
    setEditingContact(null)
    setDialogOpen(true)
  }

  return (
    <>
      <Card>
        <CardHeader className="flex flex-row items-center justify-between py-3 px-4">
          <div className="flex items-center gap-2">
            <CardTitle className="text-sm font-semibold">Contacts</CardTitle>
            <Badge variant="secondary" className="text-[10px] px-1.5 py-0">
              {brand.contacts.length}
            </Badge>
          </div>
          <Button size="sm" onClick={handleAdd} className="gap-1.5">
            <UserPlus className="h-3.5 w-3.5" />
            Add Contact
          </Button>
        </CardHeader>
        <CardContent className="px-4 pb-4">
          {brand.contacts.length === 0 ? (
            <p className="text-sm text-slate-400 italic text-center py-4">
              No contacts yet. Add one with the button above.
            </p>
          ) : (
            <div className="space-y-3">
              {visibleContacts.map((contact) => (
                <div
                  key={contact.id}
                  className="border border-slate-200 rounded-md px-3 py-2.5"
                >
                  <div className="flex items-start justify-between">
                    <div>
                      <div className="text-sm font-semibold text-slate-900">
                        {contact.firstName} {contact.lastName}
                      </div>
                      {contact.role && (
                        <div className="text-xs text-slate-500 mt-0.5">{contact.role}</div>
                      )}
                    </div>
                    <div className="flex gap-1">
                      <Button
                        variant="ghost"
                        size="sm"
                        className="h-6 w-6 p-0"
                        onClick={() => handleEdit(contact)}
                      >
                        <Pencil className="h-3 w-3" />
                      </Button>
                      <Button
                        variant="ghost"
                        size="sm"
                        className="h-6 w-6 p-0 text-red-400 hover:text-red-600"
                        onClick={() => onDeleteContact(contact.id)}
                      >
                        <Trash2 className="h-3 w-3" />
                      </Button>
                    </div>
                  </div>
                  <div className="mt-1.5 space-y-0.5 text-xs text-slate-600">
                    {contact.email && (
                      <div>
                        ✉️{" "}
                        <a
                          href={`mailto:${contact.email}`}
                          className="text-blue-600 hover:underline"
                        >
                          {contact.email}
                        </a>
                      </div>
                    )}
                    {contact.phone && <div>📞 {contact.phone}</div>}
                  </div>
                </div>
              ))}
              {!showAll && hiddenCount > 0 && (
                <p className="text-xs text-slate-400 italic text-center pt-1">
                  + {hiddenCount} more contact{hiddenCount !== 1 ? "s" : ""}
                </p>
              )}
            </div>
          )}
        </CardContent>
      </Card>

      <AddEditContactDialog
        open={dialogOpen}
        onOpenChange={(open) => {
          setDialogOpen(open)
          if (!open) setEditingContact(null)
        }}
        editingContact={editingContact}
        onSubmit={handleSubmit}
      />
    </>
  )
}
