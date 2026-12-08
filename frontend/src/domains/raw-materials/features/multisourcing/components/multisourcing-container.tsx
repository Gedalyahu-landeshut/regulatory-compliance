"use client"

/**
 * Multisourcing Container (MP-701)
 *
 * The tab's orchestrator. It wires the hooks to two sections and owns nothing but the dialogs' open
 * flags and the catalog's selected row.
 *
 * **Section 1 — this raw material's membership**, in one of two states:
 *  - **State A** — not in a group: an explanation and the two actions (disabled, with the reason,
 *    when the composition or the manufacturer is missing).
 *  - **State B** — in a group: the group identity card, editable, and Leave Group.
 *
 * **Section 2 — the All groups catalog** (AC-E4): every group, active and inactive, selectable into
 * an identity dialog. It is material-independent, which is why it renders even while the membership
 * reads are loading or have failed — the membership section carries its own skeleton and its own
 * `ErrorState` instead of this component early-returning, so a failed membership read cannot take
 * the catalog down with it. (That is also why there is no doubled fetch here: every hook lives in
 * this component, which never unmounts, and the sections below it are dumb.)
 *
 * `onCreate` and `onAssign` deliberately do **not** swallow failures: a rule violation has to reach
 * the dialog that caused it so a duplicate Group Code can be rendered on its field.
 */

import * as React from "react"
import { useParams } from "next/navigation"
import { Network } from "lucide-react"

import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Skeleton } from "@/shared/ui/skeleton"
import { ErrorState } from "@/shared/components/states"

import { useRawMaterial } from "@/domains/raw-materials/hooks/use-raw-material"
import {
  useAllGroups,
  useCompatibleGroups,
  useGroupIdentity,
  useSourcingGroup,
} from "@/domains/raw-materials/hooks/multisourcing"
import type {
  CreateMultisourcingGroupRequest,
  MultisourcingGroupCatalogEntry,
  UpdateGroupIdentityRequest,
} from "@/domains/raw-materials/types/multisourcing"

import { MultisourcingEmptyState } from "./multisourcing-empty-state"
import { MultisourcingGroupCard } from "./multisourcing-group-card"
import { AssignGroupDialog } from "./assign-group-dialog"
import { CreateGroupDialog } from "./create-group-dialog"
import { LeaveGroupDialog } from "./leave-group-dialog"
import { AllGroupsCard } from "./all-groups-card"
import { GroupIdentityDialog } from "./group-identity-dialog"

function MultisourcingShell({ children }: { children: React.ReactNode }) {
  return (
    <Card>
      <CardHeader>
        <CardTitle className="flex items-center gap-2">
          <Network className="h-5 w-5" />
          Multisourcing
        </CardTitle>
      </CardHeader>
      <CardContent>{children}</CardContent>
    </Card>
  )
}

export function MultisourcingContainer() {
  const params = useParams()
  const rawMaterialId = params.id as string

  // Same call `code-pricing-container.tsx` makes — the detail page's single fetch, reused.
  const { rawMaterial } = useRawMaterial()
  // **The material's own code, or nothing — never a label standing in for one.** Nullable because
  // `RawMaterial.rawMaterialCode` is, and its one consumer is the leave confirmation, which pairs
  // it with the commercial name to address the user: `leave-group-dialog.tsx` composes that label
  // itself, where the sentence is written. The *member* code the group stores is no longer passed
  // from here — the server records the member it resolves from the request's raw material id.
  const rawMaterialCode = rawMaterial?.rawMaterialCode ?? null

  // A raw material that has not been saved yet has no id to read anything against: the hook is
  // disabled rather than guarded after the fact, so nothing is ever requested for the literal
  // id "new". The flag does two things and no more: it disables the hooks (`useSourcingGroup`
  // here, `useAllGroups` below) and it leaves out the All groups section. A disabled
  // `useSourcingGroup` already reports `loading: false`, `error: null`, `group: null` and the
  // `NO_ACTIVE_COMPOSITION` eligibility, so the normal render path below produces the precondition
  // state by itself. Do not add an early return that re-states the blocker here: a status check in
  // a component is exactly the second derivation `CompositionGroupingBlocker` exists to prevent.
  const isNewRawMaterial = rawMaterialId === "new"

  const {
    group,
    eligibility,
    loading,
    error,
    mutating,
    createGroup,
    joinGroup,
    leaveGroup,
    applyGroup,
    refetch,
  } = useSourcingGroup(rawMaterialId, !isNewRawMaterial)

  const [assignOpen, setAssignOpen] = React.useState(false)
  const [createOpen, setCreateOpen] = React.useState(false)
  const [leaveOpen, setLeaveOpen] = React.useState(false)
  const [identityOpen, setIdentityOpen] = React.useState(false)
  const [selectedEntry, setSelectedEntry] =
    React.useState<MultisourcingGroupCatalogEntry | null>(null)

  // The candidate list lives here, not in the dialog: it is the container that owns `assignOpen`,
  // which is the hook's `enabled`, so a closed dialog fetches nothing. The hook takes the raw
  // material and the flag and nothing else — which groups are compatible is the server's answer.
  const {
    groups: compatibleGroups,
    loading: compatibleLoading,
    error: compatibleError,
    search: compatibleSearch,
    setSearch: setCompatibleSearch,
    refetch: refetchCompatible,
  } = useCompatibleGroups(rawMaterialId, assignOpen)

  // The catalog takes no raw material and no eligibility — it lists every group that exists, which
  // is a different question from "which may this material join" (AC4, the assign dialog). It is
  // still not shown on an unsaved raw material: the tab there is the precondition state and nothing
  // else, so the hook is disabled and the section below is not rendered. Gating only the hook would
  // leave the card claiming that no group has ever been created.
  const {
    groups: allGroups,
    loading: allGroupsLoading,
    error: allGroupsError,
    search: allGroupsSearch,
    setSearch: setAllGroupsSearch,
    currentPage: allGroupsPage,
    pageSize: allGroupsPageSize,
    totalPages: allGroupsTotalPages,
    totalElements: allGroupsTotal,
    nextPage: allGroupsNextPage,
    previousPage: allGroupsPreviousPage,
    setPageSize: setAllGroupsPageSize,
    refetch: refetchAllGroups,
  } = useAllGroups(!isNewRawMaterial)

  // One write path for both identity surfaces, so the Group Code uniqueness rule is applied in one
  // place. Its `saving` and `error` are keyed by group id, and each surface below is handed **only
  // its own**: a refusal on the state-B card has to survive a save in the catalog dialog, and the
  // other way round, because both can be on screen at once.
  const { savingGroupId, errors: identityErrors, saveIdentity } = useGroupIdentity()

  const handleAssign = React.useCallback(
    async (groupId: string) => {
      await joinGroup(groupId)
      // The catalog shows member counts and an active flag, both of which this just changed.
      await refetchAllGroups()
    },
    [joinGroup, refetchAllGroups]
  )

  const handleCreate = React.useCallback(
    async (request: CreateMultisourcingGroupRequest) => {
      await createGroup(request)
      await refetchAllGroups()
    },
    [createGroup, refetchAllGroups]
  )

  const handleLeave = React.useCallback(async () => {
    await leaveGroup()
    // A leave can flip the group to inactive and always changes its member count.
    await refetchAllGroups()
  }, [leaveGroup, refetchAllGroups])

  const handleSelectGroup = React.useCallback((entry: MultisourcingGroupCatalogEntry) => {
    setSelectedEntry(entry)
    setIdentityOpen(true)
  }, [])

  /**
   * Saves the identity of the group opened from the catalog, then refreshes every surface that
   * could be showing it **from the group the write resolved with**: the dialog's own card, the
   * catalog list, and — only when the edited group *is* this raw material's — the membership
   * section above, through `applyGroup`. The catalog is the one surface that still has to be
   * re-read: a new code can move the row to another page of the code-ordered list.
   */
  const handleSaveSelectedIdentity = React.useCallback(
    async (request: UpdateGroupIdentityRequest) => {
      if (!selectedEntry) return
      const updated = await saveIdentity(selectedEntry.id, request)
      setSelectedEntry((current) =>
        current && current.id === updated.id
          ? { ...current, code: updated.code, name: updated.name, comment: updated.comment }
          : current
      )
      await refetchAllGroups()
      if (group && group.id === updated.id) applyGroup(updated)
    },
    [selectedEntry, saveIdentity, refetchAllGroups, group, applyGroup]
  )

  /**
   * The same write from state B, where the group being edited is this material's own.
   *
   * The result is applied, not refetched: an identity write touches Code, Name and Comment alone,
   * so `refetch()` would re-read the active composition and the manufacturer assignment — and
   * re-derive the composition fingerprint — to refresh three strings this call already returned.
   * `refetchAllGroups` stays for the reason above. A refused save rejects out of here, which is how
   * the card keeps its form open on the user's values.
   */
  const handleSaveOwnIdentity = React.useCallback(
    async (request: UpdateGroupIdentityRequest) => {
      if (!group) return
      const updated = await saveIdentity(group.id, request)
      applyGroup(updated)
      await refetchAllGroups()
    },
    [group, saveIdentity, applyGroup, refetchAllGroups]
  )

  return (
    <div className="space-y-6">
      <MultisourcingShell>
        {/* Leaf section, not a layout: the catalog below has its own card and its own hook in this
            component, so gating this section does not unmount anything that fetches. */}
        {loading ? (
          <div className="space-y-3">
            <Skeleton className="h-20 w-full rounded-md" />
            <Skeleton className="h-10 w-64 rounded-md" />
          </div>
        ) : error ? (
          <ErrorState
            error={error}
            title="Failed to Load Multisourcing Data"
            onRetry={refetch}
            isRetrying={loading}
            retryText="Retry"
          />
        ) : group ? (
          <MultisourcingGroupCard
            group={group}
            onLeaveClick={() => setLeaveOpen(true)}
            leaving={mutating}
            editable
            // This card's own save state, never the catalog dialog's.
            saving={savingGroupId === group.id}
            saveError={identityErrors[group.id] ?? null}
            onSaveIdentity={handleSaveOwnIdentity}
          />
        ) : (
          <MultisourcingEmptyState
            compositionBlocker={eligibility.compositionBlocker}
            hasManufacturer={eligibility.hasManufacturer}
            onAssignClick={() => setAssignOpen(true)}
            onCreateClick={() => setCreateOpen(true)}
          />
        )}
      </MultisourcingShell>

      {/* Last section of the tab (AC-E5), so MP-703's comparative table can land above it. */}
      {!isNewRawMaterial && (
        <AllGroupsCard
          groups={allGroups}
          loading={allGroupsLoading}
          error={allGroupsError}
          search={allGroupsSearch}
          setSearch={setAllGroupsSearch}
          currentPage={allGroupsPage}
          pageSize={allGroupsPageSize}
          totalPages={allGroupsTotalPages}
          totalElements={allGroupsTotal}
          onPreviousPage={allGroupsPreviousPage}
          onNextPage={allGroupsNextPage}
          onPageSizeChange={setAllGroupsPageSize}
          refetch={refetchAllGroups}
          onSelect={handleSelectGroup}
        />
      )}

      <AssignGroupDialog
        open={assignOpen}
        onOpenChange={setAssignOpen}
        groups={compatibleGroups}
        loading={compatibleLoading}
        error={compatibleError}
        search={compatibleSearch}
        setSearch={setCompatibleSearch}
        refetch={refetchCompatible}
        onAssign={handleAssign}
      />

      <CreateGroupDialog
        open={createOpen}
        onOpenChange={setCreateOpen}
        onCreate={handleCreate}
      />

      {group && (
        <LeaveGroupDialog
          open={leaveOpen}
          onOpenChange={setLeaveOpen}
          rawMaterialCode={rawMaterialCode}
          rawMaterialName={rawMaterial?.commercialName ?? null}
          groupCode={group.code}
          onConfirm={handleLeave}
        />
      )}

      <GroupIdentityDialog
        open={identityOpen}
        onOpenChange={setIdentityOpen}
        entry={selectedEntry}
        // The selected group's own save state — so a refusal here is not cleared by a save on the
        // membership card above, and vice versa.
        saving={selectedEntry ? savingGroupId === selectedEntry.id : false}
        saveError={selectedEntry ? identityErrors[selectedEntry.id] ?? null : null}
        onSaveIdentity={handleSaveSelectedIdentity}
      />
    </div>
  )
}
