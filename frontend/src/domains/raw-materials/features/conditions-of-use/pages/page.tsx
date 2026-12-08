"use client"

import { useParams } from "next/navigation"
import { useConditionsOfUse } from "@/domains/raw-materials/hooks/use-conditions-of-use"
import { FormulationCompatibilityCard } from "../components/formulation-compatibility-card"
import { StorageShelfLifeCard } from "../components/storage-shelf-life-card"
import { PhysicalPropertiesCard } from "../components/physical-properties-card"
import { CarbonFootprintCard } from "../components/carbon-footprint-card"
import { UsageDisposalCard } from "../components/usage-disposal-card"

export default function ConditionsOfUsePage() {
  const params = useParams()
  const rawMaterialId = params.id as string

  const { conditions, loading, createOrUpdateConditions, refetch } =
    useConditionsOfUse(rawMaterialId)

  const handleSave = async (data: Record<string, unknown>) => {
    await createOrUpdateConditions({
      // Preserve existing values and merge with new data
      incompatibility: conditions?.incompatibility ?? null,
      formulationGuidance: conditions?.formulationGuidance ?? null,
      storageConditions: conditions?.storageConditions ?? null,
      shelfLifeMonths: conditions?.shelfLifeMonths ?? null,
      density: conditions?.density ?? null,
      solubility: conditions?.solubility ?? null,
      carbonFootprint: conditions?.carbonFootprint ?? null,
      carbonFootprintUnitId: conditions?.carbonFootprintUnitId ?? null,
      usagePercentageMin: conditions?.usagePercentageMin ?? null,
      usagePercentageMax: conditions?.usagePercentageMax ?? null,
      disposalInformation: conditions?.disposalInformation ?? null,
      // Override with the new data from the specific card
      ...data,
    })
    await refetch()
  }

  return (
    <div className="space-y-6">
      <FormulationCompatibilityCard
        conditions={conditions}
        loading={loading}
        onSave={handleSave}
      />
      <StorageShelfLifeCard
        conditions={conditions}
        loading={loading}
        onSave={handleSave}
      />
      <PhysicalPropertiesCard
        conditions={conditions}
        loading={loading}
        onSave={handleSave}
      />
      <CarbonFootprintCard
        conditions={conditions}
        loading={loading}
        onSave={handleSave}
      />
      <UsageDisposalCard
        conditions={conditions}
        loading={loading}
        onSave={handleSave}
      />
    </div>
  )
}
