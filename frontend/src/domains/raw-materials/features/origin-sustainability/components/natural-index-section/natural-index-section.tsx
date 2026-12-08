"use client"

import * as React from "react"
import { Edit, Save, X, Loader2 } from "lucide-react"

import { useNaturalIndex } from "@/domains/raw-materials/hooks/use-natural-index"
import { useNaturalIndexForm } from "@/domains/raw-materials/hooks/origin-sustainability/natural-index-section"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Separator } from "@/shared/ui/separator"
import { Skeleton } from "@/shared/ui/skeleton"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"

import { NaturalIndexForm } from "./natural-index-form"

interface NaturalIndexSectionProps {
  rawMaterialId: string
}

/**
 * Smart component for Natural Index section
 * Manages data fetching and form state, delegates rendering to dumb component
 */
export function NaturalIndexSection({ rawMaterialId }: NaturalIndexSectionProps) {
  // Form ref for triggering submission from header button
  const formRef = React.useRef<HTMLFormElement>(null)

  // Data management hook (already exists)
  const { naturalIndex, loading, saveNaturalIndex } = useNaturalIndex(rawMaterialId)

  // Form state management hook
  const { isEditing, isSubmitting, modifiedFields, handleEdit, handleSave, handleCancel, handleFieldChange } =
    useNaturalIndexForm(rawMaterialId, saveNaturalIndex)

  // Handle Save button click - submits the form
  const handleSaveClick = React.useCallback(() => {
    if (formRef.current) {
      formRef.current.requestSubmit()
    }
  }, [])

  if (loading) {
    return (
      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-48" />
          <Skeleton className="h-4 w-96 mt-2" />
        </CardHeader>
        <CardContent>
          <Skeleton className="h-64 w-full" />
        </CardContent>
      </Card>
    )
  }

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <div>
            <CardTitle>Natural Index</CardTitle>
          </div>
          <div className="flex items-center gap-2">
            {isEditing ? (
              <>
                <Button variant="outline" size="sm" onClick={handleCancel}>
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
              <Button size="sm" onClick={handleEdit}>
                <Edit className="h-4 w-4 mr-2" />
                Edit
              </Button>
            )}
          </div>
        </div>
      </CardHeader>
      <CardContent>
        <div className="space-y-6">
          <NaturalIndexForm
            ref={formRef}
            naturalIndex={naturalIndex}
            isEditing={isEditing}
            modifiedFields={modifiedFields}
            onSubmit={handleSave}
            onFieldChange={handleFieldChange}
          />

          {/* Audit Trail */}
          {!isEditing && (naturalIndex?.createdDate || naturalIndex?.createdBy || naturalIndex?.modifiedDate || naturalIndex?.modifiedBy) && (
            <>
              <Separator />
              <div className="flex justify-end">
                <AuditInfoPopover
                  createdAt={naturalIndex?.createdDate}
                  createdBy={naturalIndex?.createdBy}
                  modifiedAt={naturalIndex?.modifiedDate}
                  modifiedBy={naturalIndex?.modifiedBy}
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
