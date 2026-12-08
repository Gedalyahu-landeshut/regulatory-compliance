"use client"

/**
 * Assign to existing group (MP-701)
 *
 * The list holds **compatible groups only**: identical composition, active, and not already
 * containing this raw material. An incompatible group is absent, never greyed out — the filtering
 * happens server-side, so the UI has no way to render one.
 *
 * Dumb by design: the candidate list is fetched by the container (which owns this dialog's `open`
 * flag and passes it as the hook's `enabled`), so nothing about *how* the list is computed — no
 * eligibility, no composition fingerprint — reaches this file. It renders the four states a list
 * can be in: loading, failed, empty, populated.
 *
 * **Why the layout is written the way it is (AC-E7, PO test 2026-10-10).** Assign and Cancel were
 * unclickable with a short candidate list. The list used to sit in the shared `ScrollArea`, whose
 * root carries `h-full`: the box took **its parent's** height instead of its content's, so with one
 * or two rows its empty — and transparent — lower part extended over `DialogFooter` and ate the
 * mouse clicks. Nothing looked wrong, and the keyboard path still worked, which is why it survived
 * review.
 *
 * Two rules keep it fixed, and both must stay:
 *  - the candidate list is a plain block **sized by its content up to a maximum**
 *    (`max-h-72 overflow-y-auto`) — never a box that inherits a height;
 *  - `DialogContent` is a **constrained flex column** (`flex max-h-[90vh] flex-col`) whose body is
 *    the only part allowed to shrink (`min-h-0 flex-1 overflow-y-auto`), so the footer always keeps
 *    its own space. That is the shape this domain's allergen dialog already uses
 *    (`features/composition/components/composition-card/allergen-entry-dialog`).
 *
 * The shared `ScrollArea` is **not** the thing to fix: 16 files outside this feature rely on its
 * fill-the-parent behaviour, which is correct in a pane with a definite height and wrong inside an
 * auto-height dialog body.
 */

import * as React from "react"
import { Loader2, Users } from "lucide-react"
import { toast } from "sonner"

import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Button } from "@/shared/ui/button"
import { Skeleton } from "@/shared/ui/skeleton"
import { SearchInput } from "@/shared/components"
import { EmptyStateInline, ErrorState } from "@/shared/components/states"

import { isMultisourcingRuleError } from "@/domains/raw-materials/lib/multisourcing-rule-error"
import type { MultisourcingGroupSummary } from "@/domains/raw-materials/types/multisourcing"

interface AssignGroupDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  /** Compatible candidates, already filtered by the data layer. */
  groups: MultisourcingGroupSummary[]
  loading: boolean
  error: Error | null
  search: string
  setSearch: (value: string) => void
  refetch: () => Promise<void>
  onAssign: (groupId: string) => Promise<void>
}

export function AssignGroupDialog({
  open,
  onOpenChange,
  groups,
  loading,
  error,
  search,
  setSearch,
  refetch,
  onAssign,
}: AssignGroupDialogProps) {
  const [selectedId, setSelectedId] = React.useState<string | null>(null)
  const [submitting, setSubmitting] = React.useState(false)

  /**
   * **The highlight and the Assign gate must be derived from the same thing, and that thing is
   * `groups` — never the held id on its own.** The candidate list is replaced wholesale by the
   * debounced server-side search (`use-compatible-groups.ts`) and by the `refetch()` on the refusal
   * path below, so the group a user selected can leave the list while `selectedId` still points at
   * it. A gate written as `!selectedId` then stays enabled with nothing highlighted, and the click
   * joins a group that is not on screen: the data layer's `joinGroup` re-checks the preconditions,
   * membership, `active` and the fingerprint — all of which an off-screen *sibling* still passes —
   * so the write succeeds and AC1's "clicking Assign assigns the selected group" is broken.
   *
   * Resolving the id against the rendered rows removes that case: a selection a **successful**
   * re-read dropped is nothing, which is both no highlight and a disabled Assign, from one
   * expression.
   *
   * **What it does not cover, and why the gate below carries `loading` and `error` as well.** This
   * derivation only holds while the *populated* branch renders. `useCompatibleGroups` never clears
   * `groups` on a re-read — `setGroups` is reached on the success path alone and the catch sets
   * `error` by itself — so while the skeletons or the `ErrorState` are on screen, with no rows and
   * no highlight, `selected` still resolves against the **previous** page. The gate has to be false
   * whenever no candidate row is rendered, not only when a successful re-read dropped the
   * selection. Clearing `selectedId` on every re-read is the wrong fix: it would drop the selection
   * on each debounced keystroke and regress AC-E7's ten-candidate walk.
   */
  const selected = React.useMemo(
    () => groups.find((group) => group.id === selectedId) ?? null,
    [groups, selectedId]
  )

  /**
   * Assign is offered only over the branch that actually shows candidates — the same condition the
   * `else` of the render below is reached under. Over the skeletons and over the `ErrorState` there
   * is nothing on screen to assign to, and the stale `selected` above would otherwise send an
   * off-screen group id that `joinGroup` happily accepts (a compatible sibling passes every one of
   * its re-checks), closing the dialog on a group the user cannot see. The error window is
   * permanent until Retry, so this is not a race but a state.
   */
  const canAssign = selected !== null && !loading && error === null

  const handleOpenChange = React.useCallback(
    (nextOpen: boolean) => {
      if (!nextOpen) {
        setSelectedId(null)
        setSearch("")
      }
      onOpenChange(nextOpen)
    },
    [onOpenChange, setSearch]
  )

  const handleAssign = React.useCallback(async () => {
    // Guarded on `canAssign`, the *same* expression the disabled Assign below reads — not on the
    // held id and not on `selected` alone — so no path can send a group id that is not on screen,
    // whichever of the two surfaces is consulted. The `selected === null` half is TypeScript
    // narrowing it to a group for the call, not a second rule: `canAssign` already implies it.
    if (!canAssign || selected === null) return
    setSubmitting(true)
    try {
      await onAssign(selected.id)
      handleOpenChange(false)
    } catch (err) {
      // The hook rethrows rule violations untoasted so the surface that caused them can place
      // them. This dialog has no field to put one on — a refused assignment (an incompatible or
      // just-emptied group, a missing manufacturer) is told here, and the dialog stays open so
      // the user can pick another group.
      if (isMultisourcingRuleError(err)) {
        toast.error(err.message)
        await refetch()
      }
    } finally {
      setSubmitting(false)
    }
  }, [canAssign, selected, onAssign, handleOpenChange, refetch])

  return (
    <Dialog open={open} onOpenChange={handleOpenChange}>
      <DialogContent className="flex max-h-[90vh] flex-col sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>Assign to existing group</DialogTitle>
          <DialogDescription>
            Only groups whose members share this raw material&apos;s exact composition are listed.
          </DialogDescription>
        </DialogHeader>

        {/* The one part of the column allowed to shrink, so `DialogFooter` below always keeps its
            own space however long the candidate list is. */}
        <div className="min-h-0 flex-1 space-y-4 overflow-y-auto">
          <SearchInput
            value={search}
            onChange={setSearch}
            placeholder="Search by group code or name..."
            ariaLabel="Search compatible Multisourcing groups"
          />

          {loading ? (
            <div className="space-y-2">
              <Skeleton className="h-14 w-full rounded-md" />
              <Skeleton className="h-14 w-full rounded-md" />
              <Skeleton className="h-14 w-full rounded-md" />
            </div>
          ) : error ? (
            // Ahead of the empty branch on purpose: a list that failed to load is also `[]`, and
            // "no active group shares this composition" would be a positive claim about data
            // that never arrived.
            <ErrorState
              error={error}
              title="Failed to Load Compatible Groups"
              onRetry={refetch}
              isRetrying={loading}
              retryText="Retry"
            />
          ) : groups.length === 0 ? (
            <EmptyStateInline
              icon={Users}
              // A term narrows the candidates in the data layer, so `[]` under one means "none of
              // the compatible groups matches", not "no compatible group exists".
              title={search.trim() ? "No matching group" : "No compatible group"}
              description={
                search.trim()
                  ? "No compatible group matches this search."
                  : "No active group shares this raw material's exact composition. Create a new group to start one."
              }
            />
          ) : (
            // Sized by its content, up to 18rem, and only then scrollable. It must never be given
            // a height to fill: that is the AC-E7 bug — the box then reaches past the rows and its
            // transparent remainder covers the footer.
            <div className="max-h-72 space-y-2 overflow-y-auto pr-1">
              {groups.map((group) => (
                <Button
                  key={group.id}
                  type="button"
                  variant={selected?.id === group.id ? "secondary" : "ghost"}
                  onClick={() => setSelectedId(group.id)}
                  className="h-auto w-full justify-start border border-slate-200/60 py-3"
                >
                  <span className="flex w-full flex-col items-start gap-0.5 text-left">
                    <span className="text-sm font-semibold text-slate-900">{group.code}</span>
                    {group.name && <span className="text-xs text-slate-600">{group.name}</span>}
                    <span className="text-xs text-slate-500">
                      {group.memberCount === 1
                        ? "1 raw material"
                        : `${group.memberCount} raw materials`}
                    </span>
                  </span>
                </Button>
              ))}
            </div>
          )}
        </div>

        <DialogFooter>
          <Button
            variant="outline"
            onClick={() => handleOpenChange(false)}
            disabled={submitting}
          >
            Cancel
          </Button>
          {/* `canAssign`, never `!selectedId` and never `selected` on its own: a row has to be on
              screen *and* be the one highlighted for this to be enabled, which closes both the
              dropped-selection case and the loading / failed branches where `selected` still
              resolves against the previous page (see the two comments above). */}
          <Button onClick={handleAssign} disabled={!canAssign || submitting}>
            {submitting && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
            Assign
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
