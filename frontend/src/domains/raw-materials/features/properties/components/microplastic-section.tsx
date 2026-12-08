"use client"

import * as React from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { AlertCircle } from "lucide-react"

interface MicroplasticSectionProps {
  rawMaterialId: string
}

export function MicroplasticSection({ rawMaterialId }: MicroplasticSectionProps) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Microplastic</CardTitle>
        <CardDescription>
          SPM (Synthetic Polymer Microparticles) status and regulatory classification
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
              <li>SPM Status (Banned, Derogation 4A, Derogation 5B, Exclusion, Non-applicable)</li>
              <li>SPM Status Justification (text area)</li>
              <li>Assessment Method</li>
              <li>Results summary</li>
              <li>Supporting document upload</li>
            </ul>
          </AlertDescription>
        </Alert>
      </CardContent>
    </Card>
  )
}
