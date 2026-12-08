"use client"

import * as React from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { AlertCircle } from "lucide-react"

interface ConditionsOfUseSectionProps {
  rawMaterialId: string
}

export function ConditionsOfUseSection({ rawMaterialId }: ConditionsOfUseSectionProps) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Conditions of Use</CardTitle>
        <CardDescription>
          Storage, handling, formulation guidance, and usage recommendations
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
              <li>Incompatibility warnings</li>
              <li>Formulation guidance</li>
              <li>Storage conditions</li>
              <li>Shelf life (months)</li>
              <li>Density and solubility</li>
              <li>Carbon footprint with units</li>
              <li>Usage percentage min/max</li>
              <li>Disposal information</li>
            </ul>
          </AlertDescription>
        </Alert>
      </CardContent>
    </Card>
  )
}
