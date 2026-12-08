"use client"

import * as React from "react"
import { Edit, Save, X, Trash2, AlertTriangle, Scale } from "lucide-react"

import { useFto } from "@/domains/raw-materials/hooks/composition/alerts-section"

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Separator } from "@/shared/ui/separator"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Button } from "@/shared/ui/button"
import { Textarea } from "@/shared/ui/textarea"
import { Skeleton } from "@/shared/ui/skeleton"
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

// ============================================================================
// Types
// ============================================================================

interface FtoCardProps {
  rawMaterialId: string
}

// ============================================================================
// Component
// ============================================================================

/**
 * Smart component for managing FTO (Freedom to Operate) on a raw material
 *
 * Features:
 * - Display FTO content
 * - Inline edit mode
 * - Create/Update FTO (upsert pattern)
 * - Delete FTO with confirmation
 */
export function FtoCard({ rawMaterialId }: FtoCardProps) {
  const {
    fto,
    exists,
    loading,
    error,
    refetch,
    saveFto,
    removeFto,
  } = useFto(rawMaterialId)

  // Edit state
  const [isEditing, setIsEditing] = React.useState(false)
  const [editText, setEditText] = React.useState("")
  const [isSaving, setIsSaving] = React.useState(false)
  const [showDeleteDialog, setShowDeleteDialog] = React.useState(false)
  const [isDeleting, setIsDeleting] = React.useState(false)

  // Initialize edit text when entering edit mode
  const handleEdit = React.useCallback(() => {
    setEditText(fto?.ftoText || "")
    setIsEditing(true)
  }, [fto])

  // Cancel edit
  const handleCancel = React.useCallback(() => {
    setEditText("")
    setIsEditing(false)
  }, [])

  // Save FTO
  const handleSave = React.useCallback(async () => {
    if (!editText.trim()) {
      return
    }

    setIsSaving(true)
    try {
      const success = await saveFto(editText.trim())
      if (success) {
        setIsEditing(false)
        setEditText("")
      }
    } finally {
      setIsSaving(false)
    }
  }, [editText, saveFto])

  // Delete FTO
  const handleDelete = React.useCallback(async () => {
    setIsDeleting(true)
    try {
      const success = await removeFto()
      if (success) {
        setShowDeleteDialog(false)
      }
    } finally {
      setIsDeleting(false)
    }
  }, [removeFto])

  // Loading state
  if (loading) {
    return (
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Scale className="h-5 w-5" />
            Freedom to Operate (FTO)
          </CardTitle>
        </CardHeader>
        <CardContent>
          <Skeleton className="h-24 w-full" />
        </CardContent>
      </Card>
    )
  }

  // Error state
  if (error) {
    return (
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Scale className="h-5 w-5" />
            Freedom to Operate (FTO)
          </CardTitle>
        </CardHeader>
        <CardContent>
          <Alert className="bg-red-50 border-red-200">
            <AlertTriangle className="h-4 w-4 text-red-600" />
            <AlertDescription className="text-red-800">
              Failed to load FTO: {error.message}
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
              <CardTitle className="flex items-center gap-2">
                <Scale className="h-5 w-5" />
                Freedom to Operate (FTO)
              </CardTitle>
              <CardDescription>
                Patent restrictions and licensing information
              </CardDescription>
            </div>
            {!isEditing && (
              <div className="flex gap-2">
                <Button onClick={handleEdit} variant="outline" size="sm">
                  <Edit className="h-4 w-4 mr-1" />
                  {exists ? "Edit" : "Add FTO"}
                </Button>
                {exists && (
                  <Button
                    onClick={() => setShowDeleteDialog(true)}
                    variant="outline"
                    size="sm"
                    className="text-red-600 hover:text-red-700"
                  >
                    <Trash2 className="h-4 w-4" />
                  </Button>
                )}
              </div>
            )}
          </div>
        </CardHeader>
        <CardContent>
          {isEditing ? (
            <div className="space-y-3">
              <Textarea
                value={editText}
                onChange={(e) => setEditText(e.target.value)}
                rows={4}
                placeholder="Enter patent restrictions, licensing requirements, or other FTO-related information..."
                className="w-full"
              />
              <div className="flex gap-2">
                <Button onClick={handleSave} size="sm" disabled={isSaving || !editText.trim()}>
                  <Save className="h-4 w-4 mr-1" />
                  {isSaving ? "Saving..." : "Save"}
                </Button>
                <Button variant="outline" size="sm" onClick={handleCancel} disabled={isSaving}>
                  <X className="h-4 w-4 mr-1" />
                  Cancel
                </Button>
              </div>
            </div>
          ) : (
            <>
              <div className="text-sm text-muted-foreground p-4 bg-slate-50 rounded-md min-h-[80px] whitespace-pre-wrap">
                {fto?.ftoText || "No FTO information added yet. Click 'Add FTO' to document patent restrictions or licensing requirements."}
              </div>
              {fto && (
                <>
                  <Separator className="my-4" />
                  <div className="flex justify-end">
                    <AuditInfoPopover
                      createdAt={fto.createdDate}
                      createdBy={fto.createdBy}
                      modifiedAt={fto.modifiedDate}
                      modifiedBy={fto.modifiedBy}
                      align="end"
                    />
                  </div>
                </>
              )}
            </>
          )}
        </CardContent>
      </Card>

      {/* Delete Confirmation Dialog */}
      <AlertDialog open={showDeleteDialog} onOpenChange={setShowDeleteDialog}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete FTO Information</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete this FTO information? This action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel disabled={isDeleting}>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDelete}
              disabled={isDeleting}
              className="bg-red-600 hover:bg-red-700"
            >
              {isDeleting ? "Deleting..." : "Delete"}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </>
  )
}
