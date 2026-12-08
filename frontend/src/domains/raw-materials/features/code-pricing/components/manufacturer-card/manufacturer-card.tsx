"use client"

import * as React from "react"
import { Building2, Edit, Save, X, Loader2, AlertTriangle, Trash2 } from "lucide-react"

import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Skeleton } from "@/shared/ui/skeleton"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Separator } from "@/shared/ui/separator"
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
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"

import {
  useManufacturer,
  useManufacturerForm,
} from "@/domains/raw-materials/hooks/code-pricing/manufacturer-card"
import { ManufacturerForm } from "./manufacturer-form"

// ============================================================================
// Types
// ============================================================================

interface ManufacturerCardProps {
  rawMaterialId: string
}

// ============================================================================
// Component
// ============================================================================

/**
 * Manufacturer Card (Smart Component)
 *
 * Displays and edits the manufacturer assignment for a raw material.
 * Manufacturer is a global property — it does not vary by site.
 *
 * Fields:
 *  - Manufacturer Name: select from Companies (type: Manufacturer)
 *  - Manufacturer Site: cascading select, only sites of the chosen manufacturer
 *
 * ⚠️  Manufacturer is strongly recommended (not mandatory) — it is the key
 * criterion for determining true interchangeability in alternative RM groups.
 *
 * @see CLAUDE.md: Card Components with Forms pattern
 */
export function ManufacturerCard({ rawMaterialId }: ManufacturerCardProps) {
  const formRef = React.useRef<HTMLFormElement>(null)

  const {
    assignment,
    manufacturers,
    sites,
    loading,
    sitesLoading,
    error,
    fetchSitesForManufacturer,
    saveAssignment,
    deleteAssignment,
    refetch,
  } = useManufacturer(rawMaterialId)

  const [isDeleting, setIsDeleting] = React.useState(false)
  const [deleteDialogOpen, setDeleteDialogOpen] = React.useState(false)

  const { isEditing, setIsEditing, isSubmitting, handleSave, handleCancel } =
    useManufacturerForm(saveAssignment)

  const handleConfirmDelete = React.useCallback(async () => {
    setIsDeleting(true)
    try {
      await deleteAssignment()
      setDeleteDialogOpen(false)
    } finally {
      setIsDeleting(false)
    }
  }, [deleteAssignment])

  const handleFormSave = React.useCallback(
    async (data: { manufacturerId: string | null; manufacturerSiteId: string | null }) => {
      return handleSave(data)
    },
    [handleSave]
  )

  const handleSaveClick = React.useCallback(() => {
    formRef.current?.requestSubmit()
  }, [])

  const handleEditClick = React.useCallback(() => {
    setIsEditing(true)
  }, [setIsEditing])

  // ── Loading state ──────────────────────────────────────────────────────────
  if (loading) {
    return (
      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-40" />
        </CardHeader>
        <CardContent>
          <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
            <Skeleton className="h-[76px] w-full rounded-md" />
            <Skeleton className="h-[76px] w-full rounded-md" />
          </div>
        </CardContent>
      </Card>
    )
  }

  // ── Error state ────────────────────────────────────────────────────────────
  if (error) {
    return (
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Building2 className="h-5 w-5" />
            Manufacturer
          </CardTitle>
        </CardHeader>
        <CardContent>
          <Alert className="bg-red-50 border-red-200">
            <AlertTriangle className="h-4 w-4 text-red-600" />
            <AlertDescription className="text-red-800">
              Failed to load manufacturer data: {error.message}
            </AlertDescription>
          </Alert>
          <Button
            variant="link"
            onClick={refetch}
            className="mt-4 text-sm text-blue-600 hover:text-blue-700 p-0"
          >
            Retry
          </Button>
        </CardContent>
      </Card>
    )
  }

  // ── Main render ────────────────────────────────────────────────────────────
  return (
    <>
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <CardTitle className="flex items-center gap-2">
            <Building2 className="h-5 w-5" />
            Manufacturer
          </CardTitle>

          <div className="flex items-center gap-2">
            {isEditing ? (
              <>
                <Button
                  variant="outline"
                  size="sm"
                  onClick={handleCancel}
                  disabled={isSubmitting}
                >
                  <X className="h-4 w-4 mr-2" />
                  Cancel
                </Button>
                <Button size="sm" onClick={handleSaveClick} disabled={isSubmitting}>
                  {isSubmitting && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                  <Save className="h-4 w-4 mr-2" />
                  Save
                </Button>
              </>
            ) : (
              <>
                {assignment && (
                  <Button
                    variant="ghost"
                    size="sm"
                    onClick={() => setDeleteDialogOpen(true)}
                    disabled={isDeleting}
                    className="text-red-600 hover:text-red-700 hover:bg-red-50"
                  >
                    {isDeleting ? (
                      <Loader2 className="h-4 w-4 animate-spin mr-2" />
                    ) : (
                      <Trash2 className="h-4 w-4 mr-2" />
                    )}
                    Remove
                  </Button>
                )}
                <Button size="sm" onClick={handleEditClick}>
                  <Edit className="h-4 w-4 mr-2" />
                  {assignment ? "Edit" : "Add"}
                </Button>
              </>
            )}
          </div>
        </div>

      </CardHeader>

      <CardContent>
        <div className="space-y-4">
          <ManufacturerForm
            ref={formRef}
            isEditing={isEditing}
            isSubmitting={isSubmitting}
            assignment={assignment}
            manufacturers={manufacturers}
            sites={sites}
            sitesLoading={sitesLoading}
            onSave={handleFormSave}
            onManufacturerChange={fetchSitesForManufacturer}
          />

          {/* Audit trail — view mode only when assignment exists */}
          {!isEditing && assignment && (
            assignment.createdDate ||
            assignment.createdBy ||
            assignment.modifiedDate ||
            assignment.modifiedBy
          ) && (
            <>
              <Separator />
              <div className="flex justify-end">
                <AuditInfoPopover
                  createdAt={assignment.createdDate}
                  createdBy={assignment.createdBy}
                  modifiedAt={assignment.modifiedDate}
                  modifiedBy={assignment.modifiedBy}
                  align="end"
                />
              </div>
            </>
          )}
        </div>
      </CardContent>
    </Card>

      <AlertDialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Remove Manufacturer</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to remove the manufacturer from this raw material? This action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel disabled={isDeleting}>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleConfirmDelete}
              disabled={isDeleting}
              className="bg-red-600 hover:bg-red-700"
            >
              {isDeleting ? "Removing..." : "Remove"}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </>
  )
}
