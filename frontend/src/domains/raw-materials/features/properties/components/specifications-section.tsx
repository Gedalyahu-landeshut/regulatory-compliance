"use client"

import * as React from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { AlertCircle } from "lucide-react"

interface SpecificationsSectionProps {
  rawMaterialId: string
}

export function SpecificationsSection({ rawMaterialId }: SpecificationsSectionProps) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Specifications</CardTitle>
        <CardDescription>
          Technical specifications with version control for physical, chemical, and quality
          parameters
        </CardDescription>
      </CardHeader>
      <CardContent>
        <Alert>
          <AlertCircle className="h-4 w-4" />
          <AlertDescription>
            <strong>Component In Development</strong>
            <br />
            This section will include:
            <ul className="mt-2 ml-4 list-disc space-y-1 text-sm">
              <li>Analysis parameters (pH, Viscosity, Color, etc.)</li>
              <li>Specifications with Min/Max ranges</li>
              <li>Reference methods (ISO, USP, Ph. Eur.)</li>
              <li>Version control with snapshots</li>
              <li>Validation: Either specification OR min/max (not both)</li>
            </ul>
          </AlertDescription>
        </Alert>
      </CardContent>
    </Card>
  )
}
