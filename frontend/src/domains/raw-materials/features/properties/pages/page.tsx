"use client"

import { useParams } from "next/navigation"
import { Separator } from "@/shared/ui/separator"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { NatureOriginsSection } from "@/domains/raw-materials/features/properties/components/nature-origins-section"
import { SpecificationsSection } from "@/domains/raw-materials/features/properties/components/specifications-section"
import { ConditionsOfUseSection } from "@/domains/raw-materials/features/properties/components/conditions-of-use-section"
import { GHSRiskPhrasesCard, GHSLabelingCard } from "@/domains/raw-materials/features/ghs-risk/components"
import { MicroplasticSection } from "@/domains/raw-materials/features/properties/components/microplastic-section"
import { AnimalTestingSection } from "@/domains/raw-materials/features/properties/components/animal-testing-section"

export default function RawMaterialPropertiesPage() {
  const params = useParams()
  const rawMaterialId = params.id as string

  return (
    <Tabs defaultValue="nature" className="w-full">
      <TabsList className="grid w-full grid-cols-6">
        <TabsTrigger value="nature">Nature & Origins</TabsTrigger>
        <TabsTrigger value="specifications">Specifications</TabsTrigger>
        <TabsTrigger value="conditions">Conditions of Use</TabsTrigger>
        <TabsTrigger value="ghs">GHS Risk</TabsTrigger>
        <TabsTrigger value="microplastic">Microplastic</TabsTrigger>
        <TabsTrigger value="animal-testing">Animal Testing</TabsTrigger>
      </TabsList>

      <div className="mt-6">
        <TabsContent value="nature">
          <NatureOriginsSection rawMaterialId={rawMaterialId} />
        </TabsContent>

        <TabsContent value="specifications">
          <SpecificationsSection rawMaterialId={rawMaterialId} />
        </TabsContent>

        <TabsContent value="conditions">
          <ConditionsOfUseSection rawMaterialId={rawMaterialId} />
        </TabsContent>

        <TabsContent value="ghs">
          <div className="space-y-6">
            <GHSRiskPhrasesCard rawMaterialId={rawMaterialId} />
            <GHSLabelingCard rawMaterialId={rawMaterialId} />
          </div>
        </TabsContent>

        <TabsContent value="microplastic">
          <MicroplasticSection rawMaterialId={rawMaterialId} />
        </TabsContent>

        <TabsContent value="animal-testing">
          <AnimalTestingSection rawMaterialId={rawMaterialId} />
        </TabsContent>
      </div>
    </Tabs>
  )
}
