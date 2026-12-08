"use client"

import * as React from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { AlertCircle } from "lucide-react"

interface AnimalTestingSectionProps {
  rawMaterialId: string
}

export function AnimalTestingSection({ rawMaterialId }: AnimalTestingSectionProps) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Animal Testing</CardTitle>
        <CardDescription>
          Compliance with post-March 2009 animal testing bans (EU Cosmetics Regulation)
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
              <li>
                Checkbox: &quot;No Animal Testing After March 11, 2009&quot; (checked = compliant, unchecked
                = non-compliant/unknown)
              </li>
              <li>Comment field for context and clarifications</li>
              <li>Audit trail (Created/Updated by/at)</li>
            </ul>
          </AlertDescription>
        </Alert>
      </CardContent>
    </Card>
  )
}
