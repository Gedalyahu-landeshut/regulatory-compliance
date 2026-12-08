"use client"

import * as React from "react"
import { Sparkles } from "lucide-react"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { useConditionsOfUse } from "@/domains/raw-materials/hooks/use-conditions-of-use"
import { FormulationCompatibilityCard } from "@/domains/raw-materials/features/conditions-of-use/components/formulation-compatibility-card"
import { StorageShelfLifeCard } from "@/domains/raw-materials/features/conditions-of-use/components/storage-shelf-life-card"
import { PhysicalPropertiesCard } from "@/domains/raw-materials/features/conditions-of-use/components/physical-properties-card"
import { CarbonFootprintCard } from "@/domains/raw-materials/features/conditions-of-use/components/carbon-footprint-card"
import { UsageDisposalCard } from "@/domains/raw-materials/features/conditions-of-use/components/usage-disposal-card"
import type { ConditionsOfUseResponse } from "@/domains/raw-materials/api/conditions-of-use"

interface UsageStorageWrapperProps {
  extractedData: {
    density?: number
    shelfLifeMonths?: number
    solubility?: string
    storageConditions?: string
    incompatibility?: string
    formulationGuidance?: string
    carbonFootprint?: number
    carbonFootprintUnit?: string
    usagePercentageMin?: number
    usagePercentageMax?: number
    disposalInformation?: string
  }
  rawMaterialId: string
  onDataChange?: () => void
  onDataSaved?: () => void
}

/**
 * Wrapper component for Conditions of Use cards with pre-filled AI data
 * Displays all condition cards with extracted data pre-populated
 */
export function UsageStorageWrapper({
  extractedData,
  rawMaterialId,
  onDataChange,
  onDataSaved,
}: UsageStorageWrapperProps) {
  const { conditions, loading, createOrUpdateConditions, refetch } =
    useConditionsOfUse(rawMaterialId)

  // Merge extracted data with existing conditions for display
  const mergedConditions: ConditionsOfUseResponse | null = React.useMemo(() => {
    return {
      id: conditions?.id || "",
      rawMaterialId: rawMaterialId,
      incompatibility: extractedData.incompatibility ?? conditions?.incompatibility ?? null,
      formulationGuidance: extractedData.formulationGuidance ?? conditions?.formulationGuidance ?? null,
      storageConditions: extractedData.storageConditions ?? conditions?.storageConditions ?? null,
      shelfLifeMonths: extractedData.shelfLifeMonths ?? conditions?.shelfLifeMonths ?? null,
      density: extractedData.density ?? conditions?.density ?? null,
      solubility: extractedData.solubility ?? conditions?.solubility ?? null,
      carbonFootprint: extractedData.carbonFootprint ?? conditions?.carbonFootprint ?? null,
      carbonFootprintUnitId: conditions?.carbonFootprintUnitId ?? null,
      carbonFootprintUnitName: conditions?.carbonFootprintUnitName ?? null,
      usagePercentageMin: extractedData.usagePercentageMin ?? conditions?.usagePercentageMin ?? null,
      usagePercentageMax: extractedData.usagePercentageMax ?? conditions?.usagePercentageMax ?? null,
      disposalInformation: extractedData.disposalInformation ?? conditions?.disposalInformation ?? null,
      createdDate: conditions?.createdDate || "",
      modifiedDate: conditions?.modifiedDate || "",
      createdBy: conditions?.createdBy || "",
      modifiedBy: conditions?.modifiedBy || "",
    }
  }, [extractedData, conditions, rawMaterialId])

  const handleSave = async (data: Record<string, unknown>) => {
    await createOrUpdateConditions({
      // Preserve merged values and override with new data
      incompatibility: mergedConditions?.incompatibility ?? null,
      formulationGuidance: mergedConditions?.formulationGuidance ?? null,
      storageConditions: mergedConditions?.storageConditions ?? null,
      shelfLifeMonths: mergedConditions?.shelfLifeMonths ?? null,
      density: mergedConditions?.density ?? null,
      solubility: mergedConditions?.solubility ?? null,
      carbonFootprint: mergedConditions?.carbonFootprint ?? null,
      carbonFootprintUnitId: mergedConditions?.carbonFootprintUnitId ?? null,
      usagePercentageMin: mergedConditions?.usagePercentageMin ?? null,
      usagePercentageMax: mergedConditions?.usagePercentageMax ?? null,
      disposalInformation: mergedConditions?.disposalInformation ?? null,
      // Override with the new data from the specific card
      ...data,
    })
    await refetch()
    onDataChange?.()
    onDataSaved?.()
  }

  return (
    <>
      <Alert className="border-primary/50 bg-primary/5 mb-4">
        <Sparkles className="h-4 w-4 text-primary" />
        <AlertDescription>
          <strong>AI Extracted Data:</strong> Review and save the pre-filled
          conditions of use data below
        </AlertDescription>
      </Alert>

      <div className="space-y-6">
        <FormulationCompatibilityCard
          conditions={mergedConditions}
          loading={loading}
          onSave={handleSave}
        />
        <StorageShelfLifeCard
          conditions={mergedConditions}
          loading={loading}
          onSave={handleSave}
        />
        <PhysicalPropertiesCard
          conditions={mergedConditions}
          loading={loading}
          onSave={handleSave}
        />
        <CarbonFootprintCard
          conditions={mergedConditions}
          loading={loading}
          onSave={handleSave}
        />
        <UsageDisposalCard
          conditions={mergedConditions}
          loading={loading}
          onSave={handleSave}
        />
      </div>
    </>
  )
}
