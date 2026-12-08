"use client"

import { useParams } from "next/navigation"

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Skeleton } from "@/shared/ui/skeleton"
import { useRawMaterial } from "@/domains/raw-materials/hooks/use-raw-material"

import { ChemicalInfoSection } from "../components/chemical-info-section/chemical-info-section"
import { OriginTypesTable } from "../components/origin-types-table"
import { CountryOriginsTable } from "../components/country-origins-table"
import { NaturalIndexSection } from "../components/natural-index-section/natural-index-section"
import { SustainabilityComponentsTable } from "../components/sustainability-components-table"

export default function OriginAndSustainabilityPage() {
  const params = useParams()
  const rawMaterialId = params.id as string
  const { rawMaterial, loading } = useRawMaterial()

  if (loading) {
    return (
      <div className="space-y-6">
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
      </div>
    )
  }

  if (!rawMaterial) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Raw Material Not Found</CardTitle>
          <CardDescription>
            The requested raw material could not be found.
          </CardDescription>
        </CardHeader>
      </Card>
    )
  }

  return (
    <div className="space-y-6">
      {/* Chemical Information Section */}
      <ChemicalInfoSection rawMaterialId={rawMaterialId} />

      {/* Origin Section */}
      <OriginTypesTable rawMaterialId={rawMaterialId} />

      {/* Country of Origin Breakdown Section */}
      <CountryOriginsTable rawMaterialId={rawMaterialId} />

      {/* Natural Index Section */}
      <NaturalIndexSection rawMaterialId={rawMaterialId} />

      {/* Sustainability Components Section */}
      <SustainabilityComponentsTable rawMaterialId={rawMaterialId} />
    </div>
  )
}
