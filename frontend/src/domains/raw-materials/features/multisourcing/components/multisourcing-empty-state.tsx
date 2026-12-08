"use client"

/**
 * Multisourcing — State A and the two preconditions (MP-701)
 *
 * Pure UI. It renders one of three situations, all of which share the same explanatory body:
 *
 *  1. **No groupable composition** — the section is disabled and says why. This is a
 *     precondition, not an error: the composition is what decides whether two materials are
 *     interchangeable, so there is nothing to group on until it is there and complete. Which of
 *     the three ways it can fail is decided upstream, once, and arrives as `compositionBlocker`.
 *  2. **No manufacturer** — also disabled. The manufacturer is what distinguishes one member of a
 *     group from another; without it a group member means nothing.
 *  3. **Eligible, not in a group** — both actions are offered.
 *
 * The sentences, and which blocker maps to which, come from `lib/multisourcing-messages.ts` — the
 * same module the `api/` layer throws them from, so a refusal reads identically wherever it was
 * produced. Do not re-declare a copy here.
 */

import { Network, Plus, Users } from "lucide-react"

import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Button } from "@/shared/ui/button"
import { EmptyState } from "@/shared/components/states"

import {
  compositionMessageFor,
  MANUFACTURER_REQUIRED_MESSAGE,
} from "@/domains/raw-materials/lib/multisourcing-messages"
import type { CompositionGroupingBlocker } from "@/domains/raw-materials/types/multisourcing"

interface MultisourcingEmptyStateProps {
  /** `null` ⇒ the composition is groupable. Otherwise the single reason it is not. */
  compositionBlocker: CompositionGroupingBlocker | null
  hasManufacturer: boolean
  onAssignClick: () => void
  onCreateClick: () => void
}

export function MultisourcingEmptyState({
  compositionBlocker,
  hasManufacturer,
  onAssignClick,
  onCreateClick,
}: MultisourcingEmptyStateProps) {
  // Precedence is deliberate: the composition reason comes first, the manufacturer second.
  const blockedMessage =
    compositionBlocker !== null
      ? compositionMessageFor(compositionBlocker)
      : !hasManufacturer
        ? MANUFACTURER_REQUIRED_MESSAGE
        : null

  const disabled = blockedMessage !== null

  return (
    <div className="space-y-4">
      {blockedMessage && (
        <Alert className="border-amber-200 bg-amber-50">
          <AlertDescription className="text-amber-900">{blockedMessage}</AlertDescription>
        </Alert>
      )}

      <EmptyState
        icon={Network}
        title="Not part of a Multisourcing group"
        description="Group this raw material with equivalents from other manufacturers — same substances, same percentages — so alternatives stay one click away."
        showAction={false}
      />

      <div className="flex flex-wrap items-center justify-center gap-3">
        <Button variant="outline" onClick={onAssignClick} disabled={disabled}>
          <Users className="mr-2 h-4 w-4" />
          Assign to existing group
        </Button>
        <Button onClick={onCreateClick} disabled={disabled}>
          <Plus className="mr-2 h-4 w-4" />
          Create new group
        </Button>
      </div>
    </div>
  )
}
