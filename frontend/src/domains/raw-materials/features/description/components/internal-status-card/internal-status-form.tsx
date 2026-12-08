"use client"

import React from "react"
import { Save, X, Loader2 } from "lucide-react"

import { Button } from "@/shared/ui/button"
import { Separator } from "@/shared/ui/separator"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import type { InternalStatus } from "@/domains/raw-materials/api/internal-statuses"
import type { RawMaterialInternalStatus } from "@/domains/raw-materials/api/raw-material-internal-status"

interface InternalStatusFormProps {
  internalStatus: RawMaterialInternalStatus | null
  internalStatuses: InternalStatus[]
  loadingStatuses: boolean
  isEditing: boolean
  isSubmitting: boolean
  onSave: (statusId: string | null) => Promise<void>
  onCancel: () => void
}

/**
 * InternalStatusForm Component (Dumb Component)
 *
 * Pure presentation component for internal status selection.
 * Empty selection = no status assigned (remove status).
 */
export function InternalStatusForm({
  internalStatus,
  internalStatuses,
  loadingStatuses,
  isEditing,
  isSubmitting,
  onSave,
  onCancel,
}: InternalStatusFormProps) {
  const [selectedStatusId, setSelectedStatusId] = React.useState<string>(
    internalStatus?.internalStatusId || ""
  )

  // Sync selected status when internalStatus changes (non-edit mode)
  React.useEffect(() => {
    if (!isEditing && internalStatus) {
      setSelectedStatusId(internalStatus.internalStatusId)
    }
  }, [internalStatus, isEditing])

  const handleSave = async () => {
    // If empty string selected = remove status (null)
    const statusToSave = selectedStatusId || null
    await onSave(statusToSave)
  }

  const handleCancel = () => {
    // Reset to previous value
    setSelectedStatusId(internalStatus?.internalStatusId || "")
    onCancel()
  }

  // View mode
  if (!isEditing) {
    return (
      <div>
        {internalStatus ? (
          <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
            <p className="text-xs font-medium uppercase tracking-wide text-slate-600 mb-2">
              Current Status
            </p>
            <div className="flex items-center gap-3">
              <div
                className="w-6 h-6 rounded-md border-2 border-white shadow-sm ring-1 ring-slate-200"
                style={{ backgroundColor: internalStatus.internalStatusColor }}
              />
              <span className="text-sm font-semibold text-slate-900">
                {internalStatus.internalStatusCode}
              </span>
            </div>
          </div>
        ) : (
          <div className="text-center py-6 text-slate-500">
            <p>No internal status assigned yet.</p>
          </div>
        )}
      </div>
    )
  }

  // Find selected status for display
  const selectedStatus = internalStatuses.find((s) => s.id === selectedStatusId)

  // Edit mode
  return (
    <div className="space-y-4">
      <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
        <label className="text-xs font-medium uppercase tracking-wide text-slate-600 block mb-2">
          Select Internal Status
        </label>
        <Select
          value={selectedStatusId}
          onValueChange={setSelectedStatusId}
          disabled={loadingStatuses || isSubmitting}
        >
          <SelectTrigger className="w-full">
            <SelectValue placeholder={loadingStatuses ? "Loading..." : "Select internal status..."}>
              {selectedStatus && (
                <div className="flex items-center gap-2">
                  <div
                    className="w-4 h-4 rounded border border-slate-300"
                    style={{ backgroundColor: selectedStatus.color }}
                  />
                  <span>{selectedStatus.code}</span>
                </div>
              )}
            </SelectValue>
          </SelectTrigger>
          <SelectContent>
            {internalStatuses.map((status) => (
              <SelectItem key={status.id} value={status.id}>
                <div className="flex items-center gap-2">
                  <div
                    className="w-4 h-4 rounded border border-slate-300"
                    style={{ backgroundColor: status.color }}
                  />
                  <span>{status.code}</span>
                </div>
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
        <p className="text-xs text-slate-500 mt-2">
          Leave empty to remove the internal status assignment
        </p>
      </div>

      {/* Action Buttons */}
      <Separator />
      <div className="flex items-center justify-end gap-2">
        <Button
          type="button"
          variant="outline"
          onClick={handleCancel}
          disabled={isSubmitting}
          className="gap-2"
        >
          <X className="h-4 w-4" />
          Cancel
        </Button>
        <Button type="button" onClick={handleSave} disabled={isSubmitting} className="gap-2">
          {isSubmitting ? (
            <Loader2 className="h-4 w-4 animate-spin" />
          ) : (
            <Save className="h-4 w-4" />
          )}
          {isSubmitting ? "Saving..." : "Save Status"}
        </Button>
      </div>
    </div>
  )
}
