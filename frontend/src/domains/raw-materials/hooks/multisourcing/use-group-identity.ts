"use client"

/**
 * useGroupIdentity — the one write path for a group's Code, Name and Comment (MP-701, AC-E1 /
 * AC-E2 as replaced on 2026-10-10)
 *
 * Two surfaces can edit a group's identity: the membership card in state B, and the identity dialog
 * opened from the All groups catalog. They share this hook rather than owning a write each, so the
 * rules that matter — Group Code uniqueness across active and inactive groups, and the
 * blank-clears-the-field mapping (AC-E3) — are enforced in one place, in the api layer below it.
 *
 * Deliberately **not** part of `useSourcingGroup`. That hook is scoped to one raw material's
 * membership: it knows *this* material's group and nothing about any other, while the catalog edits
 * a group the material may well not belong to. Hanging a general group write off it would give it
 * two subjects.
 *
 * **One surface per failure, and the surface is the card that asked.** A refused save is stored here
 * and rendered by the card that issued it, with the form still open on the user's values — a save
 * that failed must not look like a save that worked, and the user's text must not be thrown away.
 * The rejection is rethrown for that reason: the card uses it to stay in edit mode and to place a
 * duplicate Group Code on its own field. The success, conversely, is toasted here, which is where
 * every other successful mutation in this feature is announced.
 *
 * **Why `saving` and `error` are keyed by group id** (the 2026-10-08 mock review's bug). One pair
 * for the whole tab meant the two surfaces shared them: a refusal raised in the catalog dialog
 * disappeared the moment a *different* group was saved from state B, and a spinner raised by one
 * card showed on both. Both surfaces can be mounted at once — the dialog opens over the tab — so
 * the state has to say *which group* it is about, and the container hands each card only its own.
 */

import { useCallback, useState } from "react"
import { toast } from "sonner"

import { updateGroupIdentity } from "@/domains/raw-materials/api/multisourcing-groups"
import { toError } from "@/domains/raw-materials/lib/multisourcing-rule-error"
import type {
  MultisourcingGroup,
  UpdateGroupIdentityRequest,
} from "@/domains/raw-materials/types/multisourcing"

export interface UseGroupIdentityReturn {
  /**
   * The group a save is in flight for, or `null`. A card compares it with its own group's id —
   * `saving={savingGroupId === group.id}` — so only the card that submitted shows the spinner.
   */
  savingGroupId: string | null
  /**
   * The last refusal **per group id**; a group that has not been refused has no entry. A card reads
   * `errors[group.id] ?? null`, so a failure on one group survives a successful save on another.
   */
  errors: Readonly<Record<string, Error>>
  /**
   * Writes Code, Name and Comment for `groupId` and resolves with the updated group, so the caller
   * can refresh what it is showing without a second read.
   *
   * @throws the normalised failure, untoasted, so the editing card can keep its form open and put a
   *         duplicate Group Code on its field.
   */
  saveIdentity: (
    groupId: string,
    request: UpdateGroupIdentityRequest
  ) => Promise<MultisourcingGroup>
}

export function useGroupIdentity(): UseGroupIdentityReturn {
  const [savingGroupId, setSavingGroupId] = useState<string | null>(null)
  const [errors, setErrors] = useState<Record<string, Error>>({})

  const saveIdentity = useCallback(
    async (
      groupId: string,
      request: UpdateGroupIdentityRequest
    ): Promise<MultisourcingGroup> => {
      setSavingGroupId(groupId)
      // Only this group's previous refusal is dropped. Another group's stays: it is still the last
      // thing that happened to the card showing it.
      setErrors((current) => {
        if (!(groupId in current)) return current
        const next = { ...current }
        delete next[groupId]
        return next
      })
      try {
        const updated = await updateGroupIdentity(groupId, request)
        toast.success(`Multisourcing group ${updated.code} updated.`)
        return updated
      } catch (err) {
        const normalized = toError(err, "Failed to update the Multisourcing group")
        setErrors((current) => ({ ...current, [groupId]: normalized }))
        throw normalized
      } finally {
        // Keyed on the group that was being written, so a save on the other surface cannot clear a
        // spinner this one still owns.
        setSavingGroupId((current) => (current === groupId ? null : current))
      }
    },
    []
  )

  return { savingGroupId, errors, saveIdentity }
}
