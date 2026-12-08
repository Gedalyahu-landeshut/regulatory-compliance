"use client"

import { Leaf, AlertCircle, CheckCircle2, HelpCircle } from "lucide-react"
import { useWorkspace } from "../../../../contexts/workspace-context"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Progress } from "@/shared/ui/progress"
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
 * Iso16128Tab - Natural Origin Index Calculator
 *
 * Calculates and displays ISO 16128 compliance:
 * - Natural Origin Index (NOI)
 * - Natural Index (NI)
 * - Organic Origin Index (OOI)
 * - Ingredient breakdown by natural origin
 */
export function Iso16128Tab() {
  const { state } = useWorkspace()

  // Mock ISO 16128 calculations
  // In a real implementation, these would be calculated based on the formula items
  const isoData = {
    naturalContent: {
      includingWater: 6.460,
      excludingWater: 6.460
    },
    naturalOriginContent: {
      includingWater: 100.000,
      excludingWater: 100.000
    },
    organicContent: {
      includingWater: 0.000,
      excludingWater: 0.000
    },
    organicOriginContent: {
      includingWater: 0.000,
      excludingWater: 0.000
    }
  }

  // Helper to format numbers like "6,460" or "100,000"
  const formatNumber = (num: number) => {
    return num.toLocaleString('en-US', { minimumFractionDigits: 3, maximumFractionDigits: 3 })
  }

  return (
    <div className="flex-1 overflow-auto p-6">
      <div className="max-w-4xl mx-auto space-y-6">
        {/* Header */}
        <div>
          <h2 className="text-2xl font-bold flex items-center gap-2">
            <Leaf className="h-6 w-6 text-green-600" />
            ISO 16128 Natural Origin
          </h2>
          <p className="text-muted-foreground">
            Natural and organic origin index calculations per ISO 16128 standard
          </p>
        </div>

        {/* Main Table */}
        <Card>
          <CardContent className="p-0">
            <Table>
              <TableHeader>
                <TableRow className="bg-muted/50 hover:bg-muted/50">
                  <TableHead className="w-[300px] font-bold text-zinc-900">ISO 16128</TableHead>
                  <TableHead className="text-right font-bold text-zinc-900">Including Formulation Water</TableHead>
                  <TableHead className="text-right font-bold text-zinc-900">Excluding Formulation Water</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                <TableRow>
                  <TableCell className="font-medium">Natural Content</TableCell>
                  <TableCell className="text-right font-mono">{formatNumber(isoData.naturalContent.includingWater)}</TableCell>
                  <TableCell className="text-right font-mono">{formatNumber(isoData.naturalContent.excludingWater)}</TableCell>
                </TableRow>
                <TableRow>
                  <TableCell className="font-medium">Natural Origin Content</TableCell>
                  <TableCell className="text-right font-mono">{formatNumber(isoData.naturalOriginContent.includingWater)}</TableCell>
                  <TableCell className="text-right font-mono">{formatNumber(isoData.naturalOriginContent.excludingWater)}</TableCell>
                </TableRow>
                <TableRow>
                  <TableCell className="font-medium">Organic Content</TableCell>
                  <TableCell className="text-right font-mono">{formatNumber(isoData.organicContent.includingWater)}</TableCell>
                  <TableCell className="text-right font-mono">{formatNumber(isoData.organicContent.excludingWater)}</TableCell>
                </TableRow>
                <TableRow>
                  <TableCell className="font-medium">Organic Origin Content</TableCell>
                  <TableCell className="text-right font-mono">{formatNumber(isoData.organicOriginContent.includingWater)}</TableCell>
                  <TableCell className="text-right font-mono">{formatNumber(isoData.organicOriginContent.excludingWater)}</TableCell>
                </TableRow>
              </TableBody>
            </Table>
          </CardContent>
        </Card>

        {/* Additional Insights (Bonus) */}
        <div className="grid gap-4 md:grid-cols-2">
          <Card>
            <CardHeader className="pb-2">
              <CardTitle className="text-sm font-medium text-muted-foreground">
                Natural Origin Index (NOI)
              </CardTitle>
            </CardHeader>
            <CardContent>
              <div className="flex items-end gap-2">
                <span className="text-3xl font-bold text-green-600">1.00</span>
                <span className="text-sm text-muted-foreground mb-1">/ 1.00</span>
              </div>
              <Progress value={100} className="mt-2 h-2" />
            </CardContent>
          </Card>

          <Card>
            <CardHeader className="pb-2">
              <CardTitle className="text-sm font-medium text-muted-foreground">
                Organic Origin Index (OOI)
              </CardTitle>
            </CardHeader>
            <CardContent>
              <div className="flex items-end gap-2">
                <span className="text-3xl font-bold text-zinc-900">0.00</span>
                <span className="text-sm text-muted-foreground mb-1">/ 1.00</span>
              </div>
              <Progress value={0} className="mt-2 h-2" />
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  )
}
