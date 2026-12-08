"use client"

import { Award, CheckCircle2, XCircle, AlertTriangle, Info } from "lucide-react"
import { useWorkspace } from "../../../../contexts/workspace-context"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Badge } from "@/shared/ui/badge"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"

/**
 * CosmosTab - COSMOS Certification Status
 *
 * Displays COSMOS (Cosmetic Organic and Natural Standard) compliance:
 * - COSMOS NATURAL eligibility
 * - COSMOS ORGANIC eligibility
 * - Ingredient compliance status
 * - Non-compliant ingredients list
 */
export function CosmosTab() {
  const { state } = useWorkspace()

  // Mock COSMOS compliance data
  const cosmosData = {
    naturalEligible: false,
    organicEligible: false,
    organicPercentage: 12.8,
    requiredOrganic: 20,
    nonCompliantCount: 3,
    status: "not_compliant" as const,
  }

  // Get items with mock COSMOS status
  const itemsWithCosmos = state.trial?.items.map((item) => {
    // Synthetic preservatives and some colorants are typically not COSMOS approved
    const notApproved = ["RM425", "RM599", "RM440"].includes(item.rawMaterialCode)
    const restricted = ["RM580"].includes(item.rawMaterialCode)

    return {
      ...item,
      cosmosStatus: notApproved ? "not_approved" : restricted ? "restricted" : "approved",
      cosmosNote: notApproved
        ? "Not approved under COSMOS standard"
        : restricted
        ? "Restricted use - check limits"
        : null,
    }
  }) || []

  const nonCompliantItems = itemsWithCosmos.filter(
    (i) => i.cosmosStatus === "not_approved" || i.cosmosStatus === "restricted"
  )

  return (
    <div className="flex-1 overflow-auto p-6">
      <div className="max-w-5xl mx-auto space-y-6">
        {/* Header */}
        <div>
          <h2 className="text-2xl font-bold flex items-center gap-2">
            <Award className="h-6 w-6 text-emerald-600" />
            COSMOS Certification
          </h2>
          <p className="text-muted-foreground">
            Cosmetic Organic and Natural Standard compliance analysis
          </p>
        </div>

        {/* Eligibility Cards */}
        <div className="grid gap-4 md:grid-cols-2">
          <Card className={cosmosData.naturalEligible ? "border-green-200" : "border-red-200"}>
            <CardHeader>
              <div className="flex items-center justify-between">
                <CardTitle className="flex items-center gap-2">
                  {cosmosData.naturalEligible ? (
                    <CheckCircle2 className="h-5 w-5 text-green-500" />
                  ) : (
                    <XCircle className="h-5 w-5 text-red-500" />
                  )}
                  COSMOS NATURAL
                </CardTitle>
                <Badge variant={cosmosData.naturalEligible ? "default" : "destructive"}>
                  {cosmosData.naturalEligible ? "Eligible" : "Not Eligible"}
                </Badge>
              </div>
              <CardDescription>
                Natural cosmetic certification
              </CardDescription>
            </CardHeader>
            <CardContent>
              {cosmosData.naturalEligible ? (
                <p className="text-sm text-green-700">
                  All ingredients meet COSMOS NATURAL requirements
                </p>
              ) : (
                <p className="text-sm text-red-700">
                  {cosmosData.nonCompliantCount} ingredient(s) not COSMOS approved
                </p>
              )}
            </CardContent>
          </Card>

          <Card className={cosmosData.organicEligible ? "border-green-200" : "border-amber-200"}>
            <CardHeader>
              <div className="flex items-center justify-between">
                <CardTitle className="flex items-center gap-2">
                  {cosmosData.organicEligible ? (
                    <CheckCircle2 className="h-5 w-5 text-green-500" />
                  ) : (
                    <AlertTriangle className="h-5 w-5 text-amber-500" />
                  )}
                  COSMOS ORGANIC
                </CardTitle>
                <Badge variant={cosmosData.organicEligible ? "default" : "secondary"}>
                  {cosmosData.organicEligible ? "Eligible" : "Not Eligible"}
                </Badge>
              </div>
              <CardDescription>
                Organic cosmetic certification
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="space-y-2">
                <div className="flex justify-between text-sm">
                  <span>Organic content:</span>
                  <span className="font-medium">{cosmosData.organicPercentage}%</span>
                </div>
                <div className="flex justify-between text-sm">
                  <span>Required minimum:</span>
                  <span className="font-medium">{cosmosData.requiredOrganic}%</span>
                </div>
                <p className="text-xs text-muted-foreground mt-2">
                  COSMOS ORGANIC requires minimum 20% organic content (95% for rinse-off)
                </p>
              </div>
            </CardContent>
          </Card>
        </div>

        {/* Non-Compliant Ingredients Warning */}
        {nonCompliantItems.length > 0 && (
          <Card className="border-red-200 bg-red-50">
            <CardHeader>
              <CardTitle className="flex items-center gap-2 text-red-800">
                <XCircle className="h-5 w-5" />
                Non-Compliant Ingredients
              </CardTitle>
              <CardDescription className="text-red-700">
                These ingredients prevent COSMOS certification
              </CardDescription>
            </CardHeader>
            <CardContent>
              <ul className="space-y-2">
                {nonCompliantItems.map((item) => (
                  <li key={item.id} className="flex items-center gap-2 text-sm">
                    <span className="w-20 font-mono text-red-600">{item.rawMaterialCode}</span>
                    <span className="font-medium">{item.rawMaterialName}</span>
                    <span className="text-red-600">— {item.cosmosNote}</span>
                  </li>
                ))}
              </ul>
            </CardContent>
          </Card>
        )}

        {/* Full Ingredient Status */}
        <Card>
          <CardHeader>
            <CardTitle>Ingredient COSMOS Status</CardTitle>
            <CardDescription>
              Compliance status for each ingredient
            </CardDescription>
          </CardHeader>
          <CardContent>
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Code</TableHead>
                  <TableHead>Ingredient</TableHead>
                  <TableHead>INCI</TableHead>
                  <TableHead className="text-right">%</TableHead>
                  <TableHead>Status</TableHead>
                  <TableHead>Notes</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {itemsWithCosmos.map((item) => (
                  <TableRow key={item.id}>
                    <TableCell className="font-mono text-sm">
                      {item.rawMaterialCode}
                    </TableCell>
                    <TableCell className="font-medium">
                      {item.rawMaterialName}
                    </TableCell>
                    <TableCell className="text-muted-foreground">
                      {item.inciName}
                    </TableCell>
                    <TableCell className="text-right">
                      {item.percentage.toFixed(2)}%
                    </TableCell>
                    <TableCell>
                      {item.cosmosStatus === "approved" ? (
                        <Badge className="bg-green-100 text-green-700 hover:bg-green-100">
                          <CheckCircle2 className="h-3 w-3 mr-1" />
                          Approved
                        </Badge>
                      ) : item.cosmosStatus === "restricted" ? (
                        <Badge className="bg-amber-100 text-amber-700 hover:bg-amber-100">
                          <AlertTriangle className="h-3 w-3 mr-1" />
                          Restricted
                        </Badge>
                      ) : (
                        <Badge className="bg-red-100 text-red-700 hover:bg-red-100">
                          <XCircle className="h-3 w-3 mr-1" />
                          Not Approved
                        </Badge>
                      )}
                    </TableCell>
                    <TableCell className="text-sm text-muted-foreground">
                      {item.cosmosNote || "—"}
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </CardContent>
        </Card>

        {/* Info Box */}
        <Card className="bg-blue-50 border-blue-200">
          <CardContent className="flex items-start gap-3 py-4">
            <Info className="h-5 w-5 text-blue-600 mt-0.5" />
            <div className="text-sm text-blue-800">
              <p className="font-medium">About COSMOS Certification</p>
              <p className="mt-1">
                COSMOS is the international standard for organic and natural cosmetics.
                Products must use approved ingredients and meet minimum thresholds for
                natural and organic content to qualify for certification.
              </p>
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
