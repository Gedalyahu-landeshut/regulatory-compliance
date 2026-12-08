"use client"

import * as React from "react"
import { Edit, Save, X, Loader2 } from "lucide-react"

import { useChemicalInfo } from "@/domains/raw-materials/hooks/origin-sustainability"
import { useChemicalInfoForm } from "@/domains/raw-materials/hooks/origin-sustainability/chemical-info-section"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Separator } from "@/shared/ui/separator"
import { Skeleton } from "@/shared/ui/skeleton"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"

import { ChemicalInfoForm } from "./chemical-info-form"

interface ChemicalInfoSectionProps {
  rawMaterialId: string
}

/**
 * Smart component for Chemical Information section
 * Manages data fetching and form state, delegates rendering to dumb component
 */
export function ChemicalInfoSection({ rawMaterialId }: ChemicalInfoSectionProps) {
  // Form ref for triggering submission from header button
  const formRef = React.useRef<HTMLFormElement>(null)

  // Data management hook
  const { chemicalInfo, categories, loading, error, updateChemicalInfo } =
    useChemicalInfo(rawMaterialId)

  // Form state management hook
  const { isEditing, isSubmitting, handleEdit, handleSave, handleCancel } = useChemicalInfoForm(
    rawMaterialId,
    updateChemicalInfo
  )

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
          <Skeleton className="h-6 w-64" />
          <Skeleton className="h-4 w-96 mt-2" />
        </CardHeader>
        <CardContent>
          <div className="space-y-4">
            <Skeleton className="h-10 w-full" />
            <Skeleton className="h-10 w-full" />
            <Skeleton className="h-32 w-full" />
          </div>
        </CardContent>
      </Card>
    )
  }

  if (error && !chemicalInfo) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Chemical Information</CardTitle>
          <CardDescription className="text-destructive">Failed to load chemical information</CardDescription>
        </CardHeader>
      </Card>
    )
  }

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <div>
            <CardTitle>Chemical Information</CardTitle>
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
          <ChemicalInfoForm
            ref={formRef}
            chemicalInfo={chemicalInfo}
            categories={categories}
            isEditing={isEditing}
            onSubmit={handleSave}
          />

          {/* Audit Trail */}
          {!isEditing && (chemicalInfo?.createdDate || chemicalInfo?.createdBy || chemicalInfo?.modifiedDate || chemicalInfo?.modifiedBy) && (
            <>
              <Separator />
              <div className="flex justify-end">
                <AuditInfoPopover
                  createdAt={chemicalInfo?.createdDate}
                  createdBy={chemicalInfo?.createdBy}
                  modifiedAt={chemicalInfo?.modifiedDate}
                  modifiedBy={chemicalInfo?.modifiedBy}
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
