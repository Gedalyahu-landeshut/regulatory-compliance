"use client"

import * as React from "react"
import { Notebook, AlertTriangle, Edit, Save, X, Loader2 } from "lucide-react"

import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Skeleton } from "@/shared/ui/skeleton"
import { Button } from "@/shared/ui/button"
import { Separator } from "@/shared/ui/separator"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"

import { useCodeNotes, useCodeNotesForm } from "@/domains/raw-materials/hooks/code-pricing/regulatory-notes-card"
import { CodeNotesForm } from "./regulatory-notes-form"

// ============================================================================
// Types
// ============================================================================

interface CodeNotesCardProps {
  rawMaterialId: string
}

// ============================================================================
// Component
// ============================================================================

/**
 * Code Notes Card (Smart Component)
 *
 * Manages code notes data and form state.
 * Orchestrates data fetching and CRUD operations.
 *
 * Layout follows Chemical Information section pattern:
 * - Edit button top right (black)
 * - Audit trail bottom right
 *
 * @see CLAUDE.md: Card Components with Forms pattern
 */
export function CodeNotesCard({ rawMaterialId }: CodeNotesCardProps) {
  // Form ref for triggering submission from header button
  const formRef = React.useRef<HTMLFormElement>(null)

  // Data management hook
  const { notes, loading, error, exists, createOrUpdateNotes, deleteNotesData, refetch } =
    useCodeNotes(rawMaterialId)

  // Form logic hook
  const { isEditing, setIsEditing, isSubmitting, handleSave, handleCancel } = useCodeNotesForm(
    rawMaterialId,
    exists,
    createOrUpdateNotes
  )

  // Handle save from form submission
  const handleFormSave = React.useCallback(
    async (formData: { notes: string }) => {
      const success = await handleSave(formData)
      if (success) {
        setIsEditing(false)
      }
      return success
    },
    [handleSave, setIsEditing]
  )

  // Handle Save button click - submits the form
  const handleSaveClick = React.useCallback(() => {
    if (formRef.current) {
      formRef.current.requestSubmit()
    }
  }, [])

  // Handle Edit button click
  const handleEditClick = React.useCallback(() => {
    setIsEditing(true)
  }, [setIsEditing])

  // Loading state
  if (loading && !notes) {
    return (
      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-32" />
        </CardHeader>
        <CardContent>
          <Skeleton className="h-24 w-full" />
        </CardContent>
      </Card>
    )
  }

  // Error state
  if (error && !notes) {
    return (
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Notebook className="h-5 w-5" />
            Code Notes
          </CardTitle>
        </CardHeader>
        <CardContent>
          <Alert className="bg-red-50 border-red-200">
            <AlertTriangle className="h-4 w-4 text-red-600" />
            <AlertDescription className="text-red-800">
              Failed to load code notes: {error.message}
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

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <CardTitle className="flex items-center gap-2">
            <Notebook className="h-5 w-5" />
            Code Notes
          </CardTitle>
          <div className="flex items-center gap-2">
            {isEditing ? (
              <>
                <Button variant="outline" size="sm" onClick={handleCancel} disabled={isSubmitting}>
                  <X className="h-4 w-4 mr-2" />
                  Cancel
                </Button>
                <Button size="sm" disabled={isSubmitting} onClick={handleSaveClick}>
                  {isSubmitting && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                  <Save className="h-4 w-4 mr-2" />
                  Save
                </Button>
              </>
            ) : (
              <Button size="sm" onClick={handleEditClick}>
                <Edit className="h-4 w-4 mr-2" />
                {exists ? "Edit" : "Add"}
              </Button>
            )}
          </div>
        </div>
      </CardHeader>
      <CardContent>
        <div className="space-y-6">
          <CodeNotesForm
            ref={formRef}
            isEditing={isEditing}
            isSubmitting={isSubmitting}
            notes={notes}
            onSave={handleFormSave}
            onDelete={deleteNotesData}
          />

          {/* Audit Trail - only show in view mode when notes exist */}
          {!isEditing && notes && (notes.createdDate || notes.createdBy || notes.modifiedDate || notes.modifiedBy) && (
            <>
              <Separator />
              <div className="flex justify-end">
                <AuditInfoPopover
                  createdAt={notes.createdDate}
                  createdBy={notes.createdBy}
                  modifiedAt={notes.modifiedDate}
                  modifiedBy={notes.modifiedBy}
                  align="end"
                />
              </div>
            </>
          )}
        </div>
      </CardContent>
    </Card>
  )
}
