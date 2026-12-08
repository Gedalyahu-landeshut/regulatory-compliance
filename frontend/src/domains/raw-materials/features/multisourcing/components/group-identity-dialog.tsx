"use client"

/**
 * Group identity — the All groups catalog's detail view (MP-701, AC-E4)
 *
 * Opens the identity card of the group selected in the catalog, in read mode with an Edit action
 * that switches it to the Code/Name/Comment form. It works for **any**
 * group, including an inactive one with no members: a group that lost its last member is kept
 * rather than deleted, and this is where it stays reachable and editable.
 *
 * It renders the **same** card state B renders — one identity card in the feature, not two — with
 * one difference that is the whole point of the distinction: **no Leave Group action**. The group
 * shown here is not necessarily one this raw material belongs to, so there is nothing to leave, and
 * no join action either (AC4 governs joining through the assign dialog alone).
 *
 * It owns nothing but its own open/close plumbing; the save handler and the group come from the
 * container.
 */

import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"

import type {
  MultisourcingGroupCatalogEntry,
  UpdateGroupIdentityRequest,
} from "@/domains/raw-materials/types/multisourcing"

import { MultisourcingGroupCard } from "./multisourcing-group-card"

interface GroupIdentityDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  /** `null` before the first selection — the dialog renders nothing rather than an empty card. */
  entry: MultisourcingGroupCatalogEntry | null
  saving: boolean
  saveError: Error | null
  onSaveIdentity: (request: UpdateGroupIdentityRequest) => Promise<void>
}

export function GroupIdentityDialog({
  open,
  onOpenChange,
  entry,
  saving,
  saveError,
  onSaveIdentity,
}: GroupIdentityDialogProps) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>Group identity</DialogTitle>
          <DialogDescription>
            Group Code, Group Name and Comment can be edited. A Group Code already used by another
            group is refused.
          </DialogDescription>
        </DialogHeader>

        {entry && (
          // Keyed by the group: selecting another row mounts a fresh card, so neither the edit mode
          // nor the form values of the previous selection can survive into it.
          <MultisourcingGroupCard
            key={entry.id}
            group={entry}
            editable
            saving={saving}
            saveError={saveError}
            onSaveIdentity={onSaveIdentity}
          />
        )}
      </DialogContent>
    </Dialog>
  )
}
