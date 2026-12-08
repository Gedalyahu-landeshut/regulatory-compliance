"use client"

/**
 * useCompatibleGroups — the candidate list behind "Assign to existing group" (MP-701)
 *
 * Only groups whose members share this raw material's exact composition are ever returned, and
 * **the server decides that**: `GET …/multisourcing-group/candidates` computes this material's
 * composition identity, applies the identity rule, excludes inactive groups and the ones already
 * holding it, and caps the answer. Nothing is filtered here, so an incompatible group cannot reach
 * the UI even to be greyed out — and a composition the server considers not groupable yields an
 * empty list rather than a failure.
 *
 * The dialog passes its `open` flag as `enabled`, so a closed dialog fetches nothing. It takes no
 * eligibility: the action that opens the dialog is already disabled when the composition or the
 * manufacturer is missing (`multisourcing-empty-state.tsx`, from the one derivation in
 * `buildCompositionFingerprint`), and re-deciding groupability here would be the second derivation
 * `CompositionGroupingBlocker` exists to prevent.
 *
 * **One surface per failure.** A failed load is stored and rendered inline by the dialog as an
 * `ErrorState` with a retry (ahead of its empty branch — a failed load is also `[]`, and "no
 * compatible group" would be a positive claim about data that never arrived). It is *not* toasted:
 * the sibling `useSourcingGroup` and the `manufacturer-card` this feature is modelled on both show
 * a load failure in exactly one place, and `listCompatibleGroups` passes `suppressToast: true` so
 * the interceptor does not add a second surface to the same failure.
 */

import { useCallback, useEffect, useRef, useState } from "react"

import { listCompatibleGroups } from "@/domains/raw-materials/api/multisourcing-groups"
import { toError } from "@/domains/raw-materials/lib/multisourcing-rule-error"
import type { MultisourcingGroupSummary } from "@/domains/raw-materials/types/multisourcing"

const SEARCH_DEBOUNCE_MS = 300

export interface UseCompatibleGroupsReturn {
  groups: MultisourcingGroupSummary[]
  loading: boolean
  error: Error | null
  search: string
  setSearch: (value: string) => void
  refetch: () => Promise<void>
}

export function useCompatibleGroups(
  rawMaterialId: string,
  enabled: boolean
): UseCompatibleGroupsReturn {
  const [groups, setGroups] = useState<MultisourcingGroupSummary[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<Error | null>(null)
  const [search, setSearch] = useState("")
  const [debouncedSearch, setDebouncedSearch] = useState("")

  /**
   * Monotonic request id. Only the newest request is allowed to write state, so a slow earlier
   * response can never overwrite a newer one: type `gly`, then `glycerin`, and the `gly` response
   * arriving second would otherwise win.
   */
  const requestSeq = useRef(0)

  /**
   * Whether the previous render was one in which a read would be issued. `loading` is raised from
   * inside `fetchGroups`, i.e. from a passive effect, and is set back to `false` (with `groups`
   * cleared) every time the dialog closes — so without this the **first committed frame of every
   * opening** reports `loading: false, groups: []`, which the dialog renders as "No compatible
   * group" before the skeletons arrive one frame later. The sibling `use-all-groups.ts` avoids it by
   * seeding `loading` from `enabled`; this hook cannot (its `enabled` is the dialog's `open` flag,
   * false on mount), so the rising edge is caught during render instead.
   */
  const readWasPending = useRef(false)

  // Synchronising a value with a timer is exactly what an effect is for; the cleanup makes it
  // Strict-Mode safe (the pending timeout is cleared before the effect runs again).
  //
  // An **emptied** box takes effect immediately rather than 300 ms later. The debounce exists to
  // spare the server a request per keystroke; a cleared term is not a keystroke. It also closes a
  // real hole: the assign dialog resets `search` to `""` when it closes, so a reopen inside the
  // debounce window would otherwise fetch the previous term under a visibly empty box.
  useEffect(() => {
    if (search === "") {
      setDebouncedSearch("")
      return
    }
    const timeout = setTimeout(() => setDebouncedSearch(search), SEARCH_DEBOUNCE_MS)
    return () => clearTimeout(timeout)
  }, [search])

  // A read is pending from the frame the dialog opens in, not from the effect that issues it:
  // adjusting state during render makes React re-render before committing, so the dialog's first
  // painted frame is already the loading one. No loop — the ref is equal on the re-render.
  if (enabled && !readWasPending.current && !loading) setLoading(true)
  readWasPending.current = enabled

  const fetchGroups = useCallback(async () => {
    const requestId = (requestSeq.current += 1)
    setLoading(true)
    setError(null)
    try {
      const results = await listCompatibleGroups(rawMaterialId, debouncedSearch)
      if (requestId !== requestSeq.current) return
      setGroups(results)
    } catch (err) {
      if (requestId !== requestSeq.current) return
      // `toError`, not `err instanceof Error`: the shared client rejects with a plain object, so
      // an instanceof test would discard the server's message on every HTTP failure.
      setError(toError(err, "Failed to load compatible groups"))
    } finally {
      if (requestId === requestSeq.current) setLoading(false)
    }
  }, [rawMaterialId, debouncedSearch])

  useEffect(() => {
    if (!enabled) {
      // `error` and `loading` are cleared too, not just `groups`: the dialog is reopened with the
      // same hook instance, and a surviving `error` would greet the next opening with a stale
      // `ErrorState` for a request that is no longer being made. Bumping the sequence discards
      // whatever was in flight when the dialog closed.
      requestSeq.current += 1
      setGroups([])
      setError(null)
      setLoading(false)
      return
    }
    fetchGroups()
  }, [enabled, fetchGroups])

  return { groups, loading, error, search, setSearch, refetch: fetchGroups }
}
