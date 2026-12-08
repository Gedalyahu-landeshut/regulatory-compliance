"use client"

import { useState } from "react"

import type { BatchStatusId, BatchView } from "@/domains/raw-materials/types/batches"
import {
  STATUS_REJECTED,
  getAllowedTransitions,
  getStatus,
} from "@/domains/raw-materials/lib/batches-reference-data"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/shared/ui/alert-dialog"

interface StatusChangeDropdownProps {
  batch: BatchView
  onChangeStatus: (statusId: BatchStatusId) => Promise<void>
}

/**
 * Status change dropdown in the detail panel header (§6.6). Shows only allowed transitions
 * (§4.3); disabled when the batch is expired (Expired is terminal). Selecting Rejected asks
 * for confirmation; all other changes apply immediately.
 */
export function StatusChangeDropdown({ batch, onChangeStatus }: StatusChangeDropdownProps) {
  const [pendingReject, setPendingReject] = useState(false)
  const transitions = getAllowedTransitions(batch.effectiveStatus)
  const disabled = batch.isExpired || transitions.length === 0

  const handleSelect = (value: string) => {
    if (value === batch.effectiveStatus) return
    if (value === STATUS_REJECTED) {
      setPendingReject(true)
      return
    }
    void onChangeStatus(value)
  }

  return (
    <>
      <Select value={batch.effectiveStatus} onValueChange={handleSelect} disabled={disabled}>
        <SelectTrigger className="w-40" aria-label="Change status">
          <SelectValue>{getStatus(batch.effectiveStatus).label}</SelectValue>
        </SelectTrigger>
        <SelectContent>
          {/* Current status shown (disabled) so the trigger has a matching item. */}
          <SelectItem value={batch.effectiveStatus} disabled>
            {getStatus(batch.effectiveStatus).label}
          </SelectItem>
          {transitions.map((s) => (
            <SelectItem key={s.id} value={s.id}>
              {s.label}
            </SelectItem>
          ))}
        </SelectContent>
      </Select>

      <AlertDialog open={pendingReject} onOpenChange={setPendingReject}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Mark batch as Rejected?</AlertDialogTitle>
            <AlertDialogDescription>
              You are marking this batch as Rejected. This batch will no longer be available
              for use. Continue?
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={(e) => {
                e.preventDefault()
                setPendingReject(false)
                void onChangeStatus(STATUS_REJECTED)
              }}
            >
              Continue
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </>
  )
}
