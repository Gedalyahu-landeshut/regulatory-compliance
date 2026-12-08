"use client"

import { RefreshCw, Search, ArrowRight, Check, AlertCircle } from "lucide-react"
import { useWorkspace } from "../../../../contexts/workspace-context"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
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
 * AlternativeRmTab - Alternative Raw Materials
 *
 * Find and compare alternative raw materials:
 * - Search for alternatives by function/family
 * - Compare costs, compliance status
 * - Suggest natural/organic alternatives
 * - One-click substitution
 */
export function AlternativeRmTab() {
  const { state } = useWorkspace()

  // Mock alternatives data
  const alternativesData = [
    {
      currentId: "rm-011",
      currentCode: "RM425",
      currentName: "PHENOXYETHANOL & ETHYLHEXYLGLYCERIN",
      currentInci: "PHENOXYETHANOL",
      reason: "Synthetic preservative - not COSMOS approved",
      alternatives: [
        {
          id: "alt-001",
          code: "RM460",
          name: "SODIUM BENZOATE & POTASSIUM SORBATE",
          inci: "SODIUM BENZOATE",
          costPerKg: 15.0,
          costDiff: -46,
          cosmosApproved: true,
          naturalOrigin: 100,
        },
        {
          id: "alt-002",
          code: "RM461",
          name: "BENZISOTHIAZOLINONE",
          inci: "BENZISOTHIAZOLINONE",
          costPerKg: 22.0,
          costDiff: -21,
          cosmosApproved: false,
          naturalOrigin: 0,
        },
      ],
    },
    {
      currentId: "rm-016",
      currentCode: "RM599",
      currentName: "CARBON BLACK CI 77266 (NANO)",
      currentInci: "CI 77266 [NANO]",
      reason: "Restricted colorant - consider alternatives",
      alternatives: [
        {
          id: "alt-003",
          code: "RM556",
          name: "IRON OXIDE BLACK CI 77499 (MICRONIZED)",
          inci: "CI 77499",
          costPerKg: 28.0,
          costDiff: -38,
          cosmosApproved: true,
          naturalOrigin: 100,
        },
      ],
    },
  ]

  return (
    <div className="flex-1 overflow-auto p-6">
      <div className="max-w-5xl mx-auto space-y-6">
        {/* Header */}
        <div className="flex items-center justify-between">
          <div>
            <h2 className="text-2xl font-bold flex items-center gap-2">
              <RefreshCw className="h-6 w-6 text-blue-600" />
              Alternative Raw Materials
            </h2>
            <p className="text-muted-foreground">
              Find and compare alternative ingredients for your formula
            </p>
          </div>
          <div className="flex items-center gap-2">
            <div className="relative">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
              <Input
                placeholder="Search alternatives..."
                className="pl-9 w-64"
              />
            </div>
            <Button variant="outline">
              <RefreshCw className="h-4 w-4 mr-2" />
              Find All Alternatives
            </Button>
          </div>
        </div>

        {/* Suggested Alternatives */}
        {alternativesData.map((item) => (
          <Card key={item.currentId}>
            <CardHeader>
              <div className="flex items-start justify-between">
                <div>
                  <CardTitle className="flex items-center gap-2">
                    <Badge variant="outline" className="font-mono">
                      {item.currentCode}
                    </Badge>
                    {item.currentName}
                  </CardTitle>
                  <CardDescription className="mt-1">
                    INCI: {item.currentInci}
                  </CardDescription>
                </div>
                <Badge variant="secondary" className="flex items-center gap-1">
                  <AlertCircle className="h-3 w-3" />
                  {item.reason}
                </Badge>
              </div>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead className="w-10"></TableHead>
                    <TableHead>Alternative</TableHead>
                    <TableHead>INCI</TableHead>
                    <TableHead className="text-right">Cost/kg</TableHead>
                    <TableHead className="text-right">Cost Diff</TableHead>
                    <TableHead>COSMOS</TableHead>
                    <TableHead className="text-right">NOI</TableHead>
                    <TableHead></TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {item.alternatives.map((alt) => (
                    <TableRow key={alt.id}>
                      <TableCell>
                        <ArrowRight className="h-4 w-4 text-muted-foreground" />
                      </TableCell>
                      <TableCell>
                        <div>
                          <span className="font-mono text-xs text-muted-foreground">
                            {alt.code}
                          </span>
                          <p className="font-medium">{alt.name}</p>
                        </div>
                      </TableCell>
                      <TableCell className="text-muted-foreground">
                        {alt.inci}
                      </TableCell>
                      <TableCell className="text-right font-mono">
                        {alt.costPerKg.toFixed(2)} €
                      </TableCell>
                      <TableCell className="text-right">
                        <Badge
                          variant="outline"
                          className={
                            alt.costDiff < 0
                              ? "text-green-600 border-green-200"
                              : "text-red-600 border-red-200"
                          }
                        >
                          {alt.costDiff > 0 ? "+" : ""}{alt.costDiff}%
                        </Badge>
                      </TableCell>
                      <TableCell>
                        {alt.cosmosApproved ? (
                          <Badge className="bg-green-100 text-green-700 hover:bg-green-100">
                            <Check className="h-3 w-3 mr-1" />
                            Yes
                          </Badge>
                        ) : (
                          <Badge variant="secondary">No</Badge>
                        )}
                      </TableCell>
                      <TableCell className="text-right">
                        <span
                          className={
                            alt.naturalOrigin === 100
                              ? "text-green-600 font-medium"
                              : ""
                          }
                        >
                          {alt.naturalOrigin}%
                        </span>
                      </TableCell>
                      <TableCell>
                        <Button size="sm" variant="outline">
                          Substitute
                        </Button>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        ))}

        {/* No More Suggestions */}
        <Card className="border-dashed">
          <CardContent className="flex flex-col items-center justify-center py-12 text-center">
            <RefreshCw className="h-12 w-12 text-muted-foreground/30 mb-4" />
            <p className="text-muted-foreground">
              No more alternative suggestions
            </p>
            <p className="text-sm text-muted-foreground/70">
              Other ingredients in your formula don&apos;t have flagged issues
            </p>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
