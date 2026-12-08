"use client"

import * as React from "react"
import { useCallback, useMemo, useState } from "react"
import { AlertCircle, FlaskConical, Loader2, Save } from "lucide-react"
import { toast } from "sonner"

import {
  useAllergenSubstances,
  useAllergenEntryForm,
  isAllergenEntryDirty,
} from "@/domains/raw-materials/hooks/composition"
import {
  addSubstance,
  updateAllergen,
  deleteAllergen,
} from "@/domains/raw-materials/api/composition"
import type { AllergenCompositionResponse } from "@/domains/raw-materials/api/composition"

import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { ScrollArea } from "@/shared/ui/scroll-area"
import { Skeleton } from "@/shared/ui/skeleton"
import { Separator } from "@/shared/ui/separator"

import { findAllergenRowViolation } from "../../../lib/percentage-rules"

import { AllergenEntryTable } from "./allergen-entry-table"
import { AllergenGroupSummaryTable } from "./allergen-group-summary-table"

// ============================================================================
// Types
// ============================================================================

interface AllergenEntryDialogProps {
  /** Whether the dialog is open */
  open: boolean
  /** Callback when dialog open state changes */
  onOpenChange: (open: boolean) => void
  /** Raw material ID */
  rawMaterialId: string
  /** Composition ID */
  compositionId: string
  /** Existing allergens in the composition */
  existingAllergens: AllergenCompositionResponse[]
  /** Callback when save completes successfully */
  onSaveComplete: () => void
}

// ============================================================================
// Component
// ============================================================================

export function AllergenEntryDialog({
  open,
  onOpenChange,
  rawMaterialId,
  compositionId,
  existingAllergens,
  onSaveComplete,
}: AllergenEntryDialogProps) {
  const [isSaving, setIsSaving] = useState(false)

  // Fetch all allergen substances from master table
  const {
    substances: allergenSubstances,
    loading: loadingSubstances,
    error: substancesError,
  } = useAllergenSubstances()

  // Form state management
  const {
    entries,
    dirtyCount,
    hasChanges,
    groupSummaries,
    setPercentage,
    setIdentifier,
    resetForm,
    getChangesToSave,
  } = useAllergenEntryForm(allergenSubstances, existingAllergens)

  React.useEffect(() => {
    if (open) {
      // Reset form when dialog opens
      resetForm()
    }
  }, [open, resetForm])

  // MP-731: rows the user has EDITED into a % used that breaks the min <= used <= max rule against
  // the min/max already stored on them. Save is blocked while any row is listed here, so the
  // server's 400 is a backstop rather than the way the user finds out.
  //
  // Dirty is the gate's other half on purpose (AC5). An untouched row is skipped by
  // `getChangesToSave`, so a row saved before this rule is never submitted and so can never be
  // refused — by this screen or by the server. Holding the dialog hostage over it would block
  // edits to unrelated rows for a breach the user did not cause and cannot be asked to fix here.
  // The table still flags every breaching row, touched or not; only the blocking ones count here.
  //
  // The remaining ways out of a breaching row are a % used inside the range, or emptying it —
  // an emptied row is deleted on save, never written, and so never a breach.
  const blockingEntries = useMemo(
    () =>
      entries.filter(
        (entry) => isAllergenEntryDirty(entry) && findAllergenRowViolation(entry) !== null
      ),
    [entries]
  )
  const hasBlockingEntries = blockingEntries.length > 0

  // Handle save operation
  const handleSave = useCallback(async () => {
    if (hasBlockingEntries) return

    if (!hasChanges) {
      onOpenChange(false)
      return
    }

    setIsSaving(true)

    try {
      const { toAdd, toUpdate, toDelete } = getChangesToSave()

      // Execute all operations in parallel
      const operations: Promise<unknown>[] = []

      // Add new allergens
      toAdd.forEach((request) => {
        operations.push(addSubstance(rawMaterialId, compositionId, request))
      })

      // Update existing allergens
      toUpdate.forEach(({ id, request }) => {
        operations.push(updateAllergen(rawMaterialId, compositionId, id, request))
      })

      // Delete allergens
      toDelete.forEach((id) => {
        operations.push(deleteAllergen(rawMaterialId, compositionId, id))
      })

      await Promise.all(operations)

      // Success message
      const changes: string[] = []
      if (toAdd.length > 0) changes.push(`${toAdd.length} added`)
      if (toUpdate.length > 0) changes.push(`${toUpdate.length} updated`)
      if (toDelete.length > 0) changes.push(`${toDelete.length} removed`)

      toast.success(`Allergens saved: ${changes.join(", ")}`)

      // Trigger parent refetch and close dialog
      onSaveComplete()
      onOpenChange(false)
    } catch {
      // Error toast is handled by the api-client interceptor: none of the three calls above passes
      // `suppressToast`, so it has already unwrapped the RFC 7807 body into `ApiError.message`
      // (`errors[0].detail` → `detail` → `title`) and toasted it — a 400 from the percentage rule
      // arrives as "Validation Error" with the server's sentence as the description. Raising a
      // second toast here printed that same sentence twice. The dialog stays open, with the user's
      // rows intact, so the breach can be fixed.
    } finally {
      setIsSaving(false)
    }
  }, [
    hasBlockingEntries,
    hasChanges,
    getChangesToSave,
    rawMaterialId,
    compositionId,
    onSaveComplete,
    onOpenChange,
  ])

  // Handle cancel
  const handleCancel = useCallback(() => {
    resetForm()
    onOpenChange(false)
  }, [resetForm, onOpenChange])

  // Loading state
  const isLoading = loadingSubstances

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="w-[75vw]! max-w-none! max-h-[90vh] flex flex-col">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <FlaskConical className="h-5 w-5 text-orange-600" />
            Allergen Composition Entry
          </DialogTitle>
          <DialogDescription className="flex items-center gap-3">
            <span>
              Enter concentration percentages for allergen substances. Changes
              are saved when you click Save.
            </span>
            {hasChanges && (
              <Badge
                variant="outline"
                className="bg-amber-50 text-amber-700 border-amber-300"
              >
                {dirtyCount} unsaved change{dirtyCount !== 1 ? "s" : ""}
              </Badge>
            )}
          </DialogDescription>
        </DialogHeader>

        {/* Content */}
        <div className="flex-1 overflow-hidden">
          {isLoading ? (
            <div className="space-y-4 p-4">
              <div className="space-y-2">
                {[...Array(8)].map((_, i) => (
                  <Skeleton key={i} className="h-12 w-full" />
                ))}
              </div>
            </div>
          ) : substancesError ? (
            <div className="text-center py-12">
              <p className="text-red-600 mb-2">
                Failed to load allergen substances.
              </p>
              <p className="text-muted-foreground text-sm">
                Please close and try again.
              </p>
            </div>
          ) : (
            <ScrollArea className="h-[calc(90vh-200px)]">
              <div className="space-y-6 pr-4">
                {/* Main Entry Table */}
                <AllergenEntryTable
                  entries={entries}
                  onPercentageChange={setPercentage}
                  onIdentifierChange={setIdentifier}
                />

                <Separator />

                {/* Group Summary Table */}
                <AllergenGroupSummaryTable summaries={groupSummaries} />
              </div>
            </ScrollArea>
          )}
        </div>

        {/* Footer */}
        <DialogFooter className="gap-2 sm:gap-2 sm:justify-between">
          {hasBlockingEntries ? (
            <p className="flex items-center gap-2 text-sm text-red-600">
              <AlertCircle className="h-4 w-4 shrink-0" />
              {blockingEntries.length} edited row{blockingEntries.length !== 1 ? "s" : ""} outside
              the recorded % Min / % Max range. Fix the % Used{" "}
              {blockingEntries.length !== 1 ? "values" : "value"} to save.
            </p>
          ) : (
            <span />
          )}
          <div className="flex gap-2">
            <Button variant="outline" onClick={handleCancel} disabled={isSaving}>
              Cancel
            </Button>
            <Button
              onClick={handleSave}
              disabled={isSaving || isLoading || hasBlockingEntries}
              className="min-w-[100px]"
            >
              {isSaving ? (
                <>
                  <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                  Saving...
                </>
              ) : (
                <>
                  <Save className="mr-2 h-4 w-4" />
                  Save
                </>
              )}
            </Button>
          </div>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
