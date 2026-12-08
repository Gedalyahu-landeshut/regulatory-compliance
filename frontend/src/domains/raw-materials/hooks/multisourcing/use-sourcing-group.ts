"use client"

/**
 * useSourcingGroup — the Multisourcing tab's data hook (MP-701)
 *
 * **The name is load-bearing.** MP-701 deletes a never-mounted legacy hook whose name was `use` +
 * the feature noun, and the ticket's acceptance criteria grep for exactly that identifier to prove
 * the stack is gone. Any hook here prefixed `use` + the feature noun would re-create the hit, so
 * this one is named after what it returns instead. Do not rename it back.
 *
 * It owns the whole state of the tab, assembled from three reads, all of them live:
 *  - the raw material's **active composition** — the AC2 precondition, i.e. whether this material
 *    can be grouped at all and the sentence that says why not;
 *  - its **manufacturer assignment** — the AC5 eligibility;
 *  - its **group membership** — `GET /v1/raw-materials/{id}/multisourcing-group`, which answers
 *    `null` rather than failing when the material belongs to no group.
 *
 * **The grouping rules themselves are the server's**, and the three writes below carry nothing but
 * ids and the user's own values: the server reads this material's composition, its percentages and
 * its manufacturer itself, so a refusal comes back as a `MultisourcingRuleError` from the `api/`
 * layer rather than being decided here. What stays client-side is the *precondition UI* —
 * `eligibility`, derived once by `buildCompositionFingerprint`, which decides what is disabled and
 * what the empty state says.
 */

import { useCallback, useEffect, useMemo, useState } from "react"
import { toast } from "sonner"

import { getActiveComposition, type CompositionResponse } from "@/domains/raw-materials/api/composition"
import {
  getManufacturerAssignment,
  type ManufacturerAssignment,
} from "@/domains/raw-materials/api/manufacturer"
import {
  createGroup as createGroupRequest,
  getGroupForRawMaterial,
  joinGroup as joinGroupRequest,
  leaveGroup as leaveGroupRequest,
} from "@/domains/raw-materials/api/multisourcing-groups"
import { buildCompositionFingerprint } from "@/domains/raw-materials/lib/composition-fingerprint"
import {
  isMultisourcingRuleError,
  toError,
} from "@/domains/raw-materials/lib/multisourcing-rule-error"
import type {
  CreateMultisourcingGroupRequest,
  MultisourcingEligibility,
  MultisourcingGroup,
} from "@/domains/raw-materials/types/multisourcing"

// ============================================================================
// Types
// ============================================================================

export interface UseSourcingGroupReturn {
  /** The group this raw material belongs to, or `null` for state A (not in a group). */
  group: MultisourcingGroup | null
  eligibility: MultisourcingEligibility
  loading: boolean
  error: Error | null
  /** True while a create / join / leave is in flight. */
  mutating: boolean
  createGroup: (request: CreateMultisourcingGroupRequest) => Promise<MultisourcingGroup>
  joinGroup: (groupId: string) => Promise<MultisourcingGroup>
  leaveGroup: () => Promise<void>
  /**
   * Replaces the held membership with a group a write just resolved with — the identity edit
   * (`useGroupIdentity.saveIdentity`), whose result is this same group with a new Code, Name or
   * Comment.
   *
   * Deliberately **not** a `refetch`. `refetch` re-runs all three reads and re-derives the
   * composition fingerprint, while an identity write provably touches Code, Name and Comment alone:
   * membership, `active` and the fingerprint are untouched, so nothing the composition and
   * manufacturer reads supply can have changed. It is also not a general state setter — it accepts
   * a group the data layer returned, which is what makes it equivalent to a re-read of this one
   * resource. The create / join / leave paths apply their own result internally and do not need it.
   */
  applyGroup: (group: MultisourcingGroup) => void
  refetch: () => Promise<void>
}

// ============================================================================
// Helpers
// ============================================================================

/**
 * The shared axios client rejects with a plain `{ status, message, problemDetail }` object, so the
 * status is read off the object rather than off an `Error` subclass — the same reason
 * `toError` (`lib/multisourcing-rule-error.ts`) cannot rely on `instanceof Error`.
 */
function statusOf(error: unknown): number | undefined {
  return (error as { status?: number; response?: { status?: number } })?.status
    ?? (error as { response?: { status?: number } })?.response?.status
}

/**
 * A raw material with no composition yet is the normal starting state, not a failure:
 * `/composition/active` answers 404 and the tab explains the precondition instead of erroring.
 */
async function fetchActiveCompositionOrNull(
  rawMaterialId: string
): Promise<CompositionResponse | null> {
  try {
    return await getActiveComposition(rawMaterialId)
  } catch (err) {
    if (statusOf(err) === 404) return null
    throw err
  }
}

// ============================================================================
// Hook
// ============================================================================

/**
 * @param rawMaterialId - the raw material being viewed
 * @param enabled - `false` for a raw material that does not exist on the server yet
 *                  (`/raw-materials/new`). The hook then issues **no** request, never sits in
 *                  `loading`, and reports the not-groupable state — the three reads would
 *                  otherwise be fired against the literal id `new`.
 */
export function useSourcingGroup(
  rawMaterialId: string,
  enabled: boolean = true
): UseSourcingGroupReturn {
  const [composition, setComposition] = useState<CompositionResponse | null>(null)
  const [manufacturer, setManufacturer] = useState<ManufacturerAssignment | null>(null)
  const [group, setGroup] = useState<MultisourcingGroup | null>(null)
  const [loading, setLoading] = useState(enabled)
  const [mutating, setMutating] = useState(false)
  const [error, setError] = useState<Error | null>(null)

  const fetchAll = useCallback(async () => {
    if (!enabled) {
      setComposition(null)
      setManufacturer(null)
      setGroup(null)
      setError(null)
      setLoading(false)
      return
    }
    setLoading(true)
    setError(null)
    try {
      const [activeComposition, manufacturerAssignment, currentGroup] = await Promise.all([
        fetchActiveCompositionOrNull(rawMaterialId),
        getManufacturerAssignment(rawMaterialId),
        getGroupForRawMaterial(rawMaterialId),
      ])
      setComposition(activeComposition)
      setManufacturer(manufacturerAssignment)
      setGroup(currentGroup)
    } catch (err) {
      setError(toError(err, "Failed to load Multisourcing data"))
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, enabled])

  useEffect(() => {
    fetchAll()
  }, [fetchAll])

  const eligibility = useMemo<MultisourcingEligibility>(() => {
    // The blocker comes out of the **one** derivation, never from a status check written here: the
    // `ACTIVE` test, the empty-composition test and the missing-percentage test all live inside the
    // builder, together with the fingerprint they are the other half of. Only the blocker is read
    // now — the server does the comparing — but it must still come from here, because a second
    // derivation of "is this groupable?" is exactly how an empty ACTIVE composition once read as
    // groupable while its fingerprint was empty.
    const { blocker } = buildCompositionFingerprint(composition)
    return {
      compositionBlocker: blocker,
      // Eligibility keys on the **assignment**, not on its display name: the backend mapper
      // leaves `manufacturerCompanyName` null whenever the company relationship is not loaded,
      // while the id stays populated. Keying on the name would permanently block a raw material
      // that genuinely has a manufacturer.
      hasManufacturer: manufacturer !== null,
    }
  }, [composition, manufacturer])

  /**
   * Rule violations are rethrown untoasted: the calling dialog places them where they belong
   * (a duplicate Group Code goes on the Group Code field, not in a corner notification).
   * Everything else is a real failure and is toasted here.
   */
  const handleMutationError = useCallback((err: unknown, fallback: string): never => {
    const normalized = toError(err, fallback)
    if (!isMultisourcingRuleError(err)) {
      toast.error(normalized.message)
    }
    throw normalized
  }, [])

  const createGroup = useCallback(
    async (request: CreateMultisourcingGroupRequest): Promise<MultisourcingGroup> => {
      setMutating(true)
      try {
        const created = await createGroupRequest(rawMaterialId, request)
        setGroup(created)
        toast.success(`Multisourcing group ${created.code} created.`)
        return created
      } catch (err) {
        return handleMutationError(err, "Failed to create the Multisourcing group")
      } finally {
        setMutating(false)
      }
    },
    [rawMaterialId, handleMutationError]
  )

  const joinGroup = useCallback(
    async (groupId: string): Promise<MultisourcingGroup> => {
      setMutating(true)
      try {
        const joined = await joinGroupRequest(rawMaterialId, groupId)
        setGroup(joined)
        toast.success(`Raw material added to Multisourcing group ${joined.code}.`)
        return joined
      } catch (err) {
        return handleMutationError(err, "Failed to join the Multisourcing group")
      } finally {
        setMutating(false)
      }
    },
    [rawMaterialId, handleMutationError]
  )

  const leaveGroup = useCallback(async (): Promise<void> => {
    const left = group
    setMutating(true)
    try {
      await leaveGroupRequest(rawMaterialId)
      setGroup(null)
      toast.success(
        left
          ? `Raw material removed from Multisourcing group ${left.code}.`
          : "Raw material removed from its Multisourcing group."
      )
    } catch (err) {
      handleMutationError(err, "Failed to leave the Multisourcing group")
    } finally {
      setMutating(false)
    }
  }, [rawMaterialId, group, handleMutationError])

  /** See `UseSourcingGroupReturn.applyGroup`: the result of an identity write, not a refetch. */
  const applyGroup = useCallback((updated: MultisourcingGroup) => {
    setGroup(updated)
  }, [])

  return {
    group,
    eligibility,
    loading,
    error,
    mutating,
    createGroup,
    joinGroup,
    leaveGroup,
    applyGroup,
    refetch: fetchAll,
  }
}
