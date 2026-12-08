"use client"

import * as React from "react"
import { Plus, AlertTriangle } from "lucide-react"

import { useWarnings, useAlertLabels } from "@/domains/raw-materials/hooks/composition/alerts-section"
import type {
  RawMaterialWarningResponse,
  CreateWarningRequest,
  UpdateWarningRequest,
} from "@/domains/raw-materials/api/raw-material-warnings"

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Button } from "@/shared/ui/button"
import { Skeleton } from "@/shared/ui/skeleton"

import { WarningsTable } from "./warnings-table"
import { AddEditWarningDialog } from "./add-edit-warning-dialog"

// ============================================================================
// Types
// ============================================================================

interface WarningsCardProps {
  rawMaterialId: string
}

// ============================================================================
// Component
// ============================================================================

/**
 * Smart component for managing alerts on a raw material
 *
 * Features:
 * - Display all alerts with pictogram status
 * - Add new alerts via dialog
 * - Edit existing alerts (pictogram, notes)
 * - Delete alerts with confirmation
 * - Status legend display
 */
export function WarningsCard({ rawMaterialId }: WarningsCardProps) {
  const {
    warnings,
    loading,
    error,
    totalElements,
    refetch,
    createWarningEntry,
    updateWarningEntry,
    deleteWarningEntry,
  } = useWarnings(rawMaterialId)

  const { alertLabels, loading: loadingLabels, refetch: refetchLabels } = useAlertLabels()

  // Dialog state
  const [isDialogOpen, setIsDialogOpen] = React.useState(false)
  const [editingWarning, setEditingWarning] = React.useState<RawMaterialWarningResponse | null>(null)
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  // Handle add new
  const handleAdd = React.useCallback(() => {
    setEditingWarning(null)
    setIsDialogOpen(true)
  }, [])

  // Handle edit
  const handleEdit = React.useCallback((warning: RawMaterialWarningResponse) => {
    setEditingWarning(warning)
    setIsDialogOpen(true)
  }, [])

  // Handle delete
  const handleDelete = React.useCallback(
    async (warningId: string) => {
      return deleteWarningEntry(warningId)
    },
    [deleteWarningEntry]
  )

  // Handle submit (create or update)
  const handleSubmit = React.useCallback(
    async (data: CreateWarningRequest | UpdateWarningRequest): Promise<boolean> => {
      setIsSubmitting(true)
      try {
        if (editingWarning) {
          // Update
          const result = await updateWarningEntry(editingWarning.id, data as UpdateWarningRequest)
          if (result) {
            setIsDialogOpen(false)
            setEditingWarning(null)
          }
          return !!result
        } else {
          // Create
          const result = await createWarningEntry(data as CreateWarningRequest)
          if (result) {
            setIsDialogOpen(false)
          }
          return !!result
        }
      } finally {
        setIsSubmitting(false)
      }
    },
    [editingWarning, createWarningEntry, updateWarningEntry]
  )

  // Loading state
  if (loading && warnings.length === 0) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Alerts</CardTitle>
          <CardDescription>
            Manage quality and compliance alerts for this raw material
          </CardDescription>
        </CardHeader>
        <CardContent>
          <Skeleton className="h-64 w-full" />
        </CardContent>
      </Card>
    )
  }

  // Error state
  if (error) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Alerts</CardTitle>
        </CardHeader>
        <CardContent>
          <Alert className="bg-red-50 border-red-200">
            <AlertTriangle className="h-4 w-4 text-red-600" />
            <AlertDescription className="text-red-800">
              Failed to load alerts: {error.message}
            </AlertDescription>
          </Alert>
          <Button onClick={refetch} variant="outline" className="mt-4">
            Retry
          </Button>
        </CardContent>
      </Card>
    )
  }

  return (
    <>
      <Card>
        <CardHeader>
          <div className="flex items-center justify-between">
            <div>
              <CardTitle>Alerts</CardTitle>
              <CardDescription>
                {totalElements > 0
                  ? `${totalElements} alert${totalElements === 1 ? "" : "s"} configured`
                  : "Manage quality and compliance alerts for this raw material"}
              </CardDescription>
            </div>
            <Button onClick={handleAdd} size="sm">
              <Plus className="h-4 w-4 mr-1" />
              Add Alert
            </Button>
          </div>
        </CardHeader>
        <CardContent className="space-y-4">
          <WarningsTable
            warnings={warnings}
            isLoading={loading}
            onEdit={handleEdit}
            onDelete={handleDelete}
          />

          {/* Status Legend */}
          <div className="flex items-center gap-6 text-sm border-t pt-4">
            <span className="font-medium text-muted-foreground">Status Legend:</span>
            <div className="flex items-center gap-2">
              <span className="text-lg">🟢</span>
              <span className="text-green-700">OK</span>
            </div>
            <div className="flex items-center gap-2">
              <span className="text-lg">⚠️</span>
              <span className="text-yellow-700">Warning</span>
            </div>
            <div className="flex items-center gap-2">
              <span className="text-lg">❓</span>
              <span className="text-orange-700">Uncertain</span>
            </div>
            <div className="flex items-center gap-2">
              <span className="text-lg">⚪</span>
              <span className="text-slate-500">N/A</span>
            </div>
          </div>
        </CardContent>
      </Card>

      <AddEditWarningDialog
        open={isDialogOpen}
        onOpenChange={setIsDialogOpen}
        warning={editingWarning}
        alertLabels={alertLabels}
        loadingLabels={loadingLabels}
        onSubmit={handleSubmit}
        isSubmitting={isSubmitting}
        onRefetchLabels={refetchLabels}
      />
    </>
  )
}
