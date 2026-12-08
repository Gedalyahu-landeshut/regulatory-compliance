"use client"

import * as React from "react"
import { Edit, Save, X, Trash2, AlertTriangle, FileText } from "lucide-react"

import { useNote } from "@/domains/raw-materials/hooks/composition/alerts-section"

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

interface NoteCardProps {
  rawMaterialId: string
}

// ============================================================================
// Component
// ============================================================================

/**
 * Smart component for managing notes on a raw material
 *
 * Features:
 * - Display note content
 * - Inline edit mode
 * - Create/Update note (upsert pattern)
 * - Delete note with confirmation
 */
export function NoteCard({ rawMaterialId }: NoteCardProps) {
  const {
    note,
    exists,
    loading,
    error,
    refetch,
    saveNote,
    removeNote,
  } = useNote(rawMaterialId)

  // Edit state
  const [isEditing, setIsEditing] = React.useState(false)
  const [editText, setEditText] = React.useState("")
  const [isSaving, setIsSaving] = React.useState(false)
  const [showDeleteDialog, setShowDeleteDialog] = React.useState(false)
  const [isDeleting, setIsDeleting] = React.useState(false)

  // Initialize edit text when entering edit mode
  const handleEdit = React.useCallback(() => {
    setEditText(note?.noteText || "")
    setIsEditing(true)
  }, [note])

  // Cancel edit
  const handleCancel = React.useCallback(() => {
    setEditText("")
    setIsEditing(false)
  }, [])

  // Save note
  const handleSave = React.useCallback(async () => {
    if (!editText.trim()) {
      return
    }

    setIsSaving(true)
    try {
      const success = await saveNote(editText.trim())
      if (success) {
        setIsEditing(false)
        setEditText("")
      }
    } finally {
      setIsSaving(false)
    }
  }, [editText, saveNote])

  // Delete note
  const handleDelete = React.useCallback(async () => {
    setIsDeleting(true)
    try {
      const success = await removeNote()
      if (success) {
        setShowDeleteDialog(false)
      }
    } finally {
      setIsDeleting(false)
    }
  }, [removeNote])

  // Loading state
  if (loading) {
    return (
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <FileText className="h-5 w-5" />
            Notes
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
            <FileText className="h-5 w-5" />
            Notes
          </CardTitle>
        </CardHeader>
        <CardContent>
          <Alert className="bg-red-50 border-red-200">
            <AlertTriangle className="h-4 w-4 text-red-600" />
            <AlertDescription className="text-red-800">
              Failed to load notes: {error.message}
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
                <FileText className="h-5 w-5" />
                Notes
              </CardTitle>
              <CardDescription>
                Contextual information and explanations
              </CardDescription>
            </div>
            {!isEditing && (
              <div className="flex gap-2">
                <Button onClick={handleEdit} variant="outline" size="sm">
                  <Edit className="h-4 w-4 mr-1" />
                  {exists ? "Edit" : "Add Note"}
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
                placeholder="Add contextual information or explanations..."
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
                {note?.noteText || "No notes added yet. Click 'Add Note' to add contextual information."}
              </div>
              {note && (
                <>
                  <Separator className="my-4" />
                  <div className="flex justify-end">
                    <AuditInfoPopover
                      createdAt={note.createdDate}
                      createdBy={note.createdBy}
                      modifiedAt={note.modifiedDate}
                      modifiedBy={note.modifiedBy}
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
            <AlertDialogTitle>Delete Note</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete this note? This action cannot be undone.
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
