"use client"

import * as React from "react"
import { NaturalIndexForm } from "@/domains/raw-materials/features/origin-sustainability/components/natural-index-section/natural-index-form"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Sparkles } from "lucide-react"
import { toast } from "sonner"
import { useNaturalIndex } from "@/domains/raw-materials/hooks/use-natural-index"
import { FormActions } from "@/shared/components/forms"
import type { RawMaterialNaturalIndex } from "@/shared/types"

interface NaturalIndexWrapperProps {
  extractedData: {
    isoNaturalContent?: string | number
    isoNaturalOriginContent?: string | number
    isoOrganicContent?: string | number
    isoOrganicOriginContent?: string | number
    cosmosSyntheticGraft?: string | number
    cosmosSynthetic?: string | number
    cosmosPpai?: string | number
    cosmosCpai?: string | number
    cosmosOrganicPpai?: string | number
    cosmosOrganicCpai?: string | number
  }
  rawMaterialId: string
  onDataChange?: () => void
  onDataSaved?: () => void
}

/**
 * Wrapper component for NaturalIndexForm with pre-filled AI data
 * Automatically shows the form in edit mode with extracted data pre-populated
 */
export function NaturalIndexWrapper({ extractedData, rawMaterialId, onDataChange, onDataSaved }: NaturalIndexWrapperProps) {
  console.log("NaturalIndexWrapper received extractedData:", extractedData)

  const [isEditing, setIsEditing] = React.useState(true)
  const [isSubmitting, setIsSubmitting] = React.useState(false)
  const [modifiedFields, setModifiedFields] = React.useState<Set<string>>(new Set())
  const formRef = React.useRef<HTMLFormElement>(null)

  const { naturalIndex, loading, exists, saveNaturalIndex, refetch } = useNaturalIndex(rawMaterialId)
  console.log("NaturalIndexWrapper - naturalIndex:", naturalIndex, "loading:", loading)

  // In edit mode, merge extracted data with existing (extracted values take priority)
  // In view mode, use database values
  const displayNaturalIndex: RawMaterialNaturalIndex | null = isEditing
    ? {
        ...(naturalIndex || {}),
        // Override with extracted values if they're defined (including 0)
        ...(extractedData.isoNaturalContent !== undefined ? { isoNaturalContent: extractedData.isoNaturalContent as number } : {}),
        ...(extractedData.isoNaturalOriginContent !== undefined ? { isoNaturalOriginContent: extractedData.isoNaturalOriginContent as number } : {}),
        ...(extractedData.isoOrganicContent !== undefined ? { isoOrganicContent: extractedData.isoOrganicContent as number } : {}),
        ...(extractedData.isoOrganicOriginContent !== undefined ? { isoOrganicOriginContent: extractedData.isoOrganicOriginContent as number } : {}),
        ...(extractedData.cosmosSyntheticGraft !== undefined ? { cosmosSyntheticGraft: extractedData.cosmosSyntheticGraft as number } : {}),
        ...(extractedData.cosmosSynthetic !== undefined ? { cosmosSynthetic: extractedData.cosmosSynthetic as number } : {}),
        ...(extractedData.cosmosPpai !== undefined ? { cosmosPpai: extractedData.cosmosPpai as number } : {}),
        ...(extractedData.cosmosCpai !== undefined ? { cosmosCpai: extractedData.cosmosCpai as number } : {}),
        ...(extractedData.cosmosOrganicPpai !== undefined ? { cosmosOrganicPpai: extractedData.cosmosOrganicPpai as number } : {}),
        ...(extractedData.cosmosOrganicCpai !== undefined ? { cosmosOrganicCpai: extractedData.cosmosOrganicCpai as number } : {}),
      } as RawMaterialNaturalIndex
    : naturalIndex

  console.log("displayNaturalIndex:", displayNaturalIndex)

  const handleFormSubmit = async (data: any) => {
    try {
      setIsSubmitting(true)
      await saveNaturalIndex({
        isoNaturalContent: data.isoNaturalContent,
        isoNaturalOriginContent: data.isoNaturalOriginContent,
        isoOrganicContent: data.isoOrganicContent,
        isoOrganicOriginContent: data.isoOrganicOriginContent,
        cosmosSyntheticGraft: data.cosmosSyntheticGraft,
        cosmosSynthetic: data.cosmosSynthetic,
        cosmosPpai: data.cosmosPpai,
        cosmosCpai: data.cosmosCpai,
        cosmosOrganicPpai: data.cosmosOrganicPpai,
        cosmosOrganicCpai: data.cosmosOrganicCpai,
      })
      await refetch()
      setIsEditing(false)
      onDataSaved?.()
    } catch (error) {
      toast.error("Failed to save natural index")
      console.error("Error saving natural index:", error)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleButtonSubmit = () => {
    // Trigger form submission via ref
    if (formRef.current) {
      formRef.current.requestSubmit()
    }
  }

  const handleCancel = () => {
    // Reset to AI-extracted data
    setModifiedFields(new Set())
  }

  const handleFieldChange = (fieldName: string, value: number | undefined) => {
    setModifiedFields(prev => {
      const newSet = new Set(prev)
      newSet.add(fieldName)
      return newSet
    })
    onDataChange?.()
  }

  if (loading) {
    return <div>Loading...</div>
  }

  return (
    <>
      <Alert className="border-primary/50 bg-primary/5 mb-4">
        <Sparkles className="h-4 w-4 text-primary" />
        <AlertDescription>
          <strong>AI Extracted Data:</strong> Review and save the pre-filled natural index data below
        </AlertDescription>
      </Alert>

      <Card>
        <CardHeader>
          <div className="flex items-start justify-between">
            <div>
              <CardTitle>ISO 16128 Natural Index</CardTitle>
            </div>
            <FormActions
              isEditing={isEditing}
              isSubmitting={isSubmitting}
              exists={exists}
              onEdit={() => setIsEditing(true)}
              onCancel={handleCancel}
              onSubmit={handleButtonSubmit}
            />
          </div>
        </CardHeader>
        <CardContent>
          <NaturalIndexForm
            ref={formRef}
            naturalIndex={displayNaturalIndex}
            isEditing={isEditing}
            modifiedFields={modifiedFields}
            onSubmit={handleFormSubmit}
            onFieldChange={handleFieldChange}
          />
        </CardContent>
      </Card>
    </>
  )
}
