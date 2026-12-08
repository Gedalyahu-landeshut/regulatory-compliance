"use client"

import React, { useMemo } from "react"
import { AlertTriangle, CheckCircle2, XCircle, Info, Shield } from "lucide-react"
import type {
  CompositionEntry,
  RegulatoryRollup,
  RegulatoryRestriction,
} from "@/shared/types"
import {
  mockRegulatoryRestrictions,
  getMostRestrictiveLimit,
} from "@/shared/lib/regulatory-mock-data"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Badge } from "@/shared/ui/badge"
import {
  Accordion,
  AccordionContent,
  AccordionItem,
  AccordionTrigger,
} from "@/shared/ui/accordion"

interface RegulatoryRollupPanelProps {
  entries: CompositionEntry[]
  country?: string
}

/**
 * Live Regulatory Roll-up Panel
 * Automatically calculates regulatory compliance for all substances in composition
 * Killing Feature #3: Instant regulatory calculation showing restrictions
 */
export function RegulatoryRollupPanel({
  entries,
  country = "EU",
}: RegulatoryRollupPanelProps) {
  // Calculate regulatory rollup for all substances
  const rollupResults = useMemo(() => {
    return entries.map((entry): RegulatoryRollup => {
      const substanceId = entry.substanceId
      const percentageInComposition = entry.percentageUsed

      // Get regulatory restrictions
      const regulatoryRestrictions = mockRegulatoryRestrictions.filter(
        (r) => r.inciName === entry.inciNameEU && r.country === country
      )

      // Check if forbidden
      const isForbidden = regulatoryRestrictions.some((r) => r.regulationType === "forbidden")

      // Check if regulated
      const isRegulated = regulatoryRestrictions.some((r) => r.regulationType === "regulated")

      // Get most restrictive limit
      const { limit, source } = getMostRestrictiveLimit(regulatoryRestrictions)

      // Calculate compliance status
      let complianceStatus: RegulatoryRollup["complianceStatus"] = "compliant"
      let complianceMessage = "No restrictions found"

      if (isForbidden) {
        complianceStatus = "non_compliant"
        complianceMessage = "⛔ FORBIDDEN: This substance is prohibited in the selected market"
      } else if (limit !== null && percentageInComposition !== undefined) {
        if (limit === 0) {
          complianceStatus = "non_compliant"
          complianceMessage = `❌ RESTRICTED: Zero tolerance policy - cannot be used`
        } else if (percentageInComposition > limit) {
          complianceStatus = "non_compliant"
          complianceMessage = `❌ EXCEEDS LIMIT: ${percentageInComposition}% > ${limit}% maximum allowed`
        } else if (percentageInComposition > limit * 0.9) {
          complianceStatus = "warning"
          complianceMessage = `⚠️ NEAR LIMIT: ${percentageInComposition}% approaching ${limit}% maximum (${((percentageInComposition / limit) * 100).toFixed(1)}% of limit)`
        } else {
          complianceStatus = "compliant"
          complianceMessage = `✓ COMPLIANT: ${percentageInComposition}% within ${limit}% maximum allowed`
        }
      } else if (isRegulated) {
        complianceStatus = "check_required"
        complianceMessage = `ℹ️ REGULATED: Manual compliance check required`
      }

      // Calculate max percentage in formula
      let maxPercentageInFormula: number | null = null
      if (limit !== null && limit > 0 && percentageInComposition && percentageInComposition > 0) {
        // If raw material can contain X% of substance, and substance is limited to Y% in formula
        // Then raw material can be used at (Y / X) * 100 % in formula
        maxPercentageInFormula = (limit / percentageInComposition) * 100
      }

      return {
        substanceId,
        inciName: entry.inciNameEU,
        casNumber: entry.selectedCasNumber,
        percentageInComposition,
        isForbidden,
        isRegulated,
        regulatoryRestrictions,
        maxPercentageInFormula,
        restrictionSource: source,
        complianceStatus,
        complianceMessage,
      }
    })
  }, [entries, country])

  // Count issues
  const criticalIssues = rollupResults.filter((r) => r.complianceStatus === "non_compliant")
  const warnings = rollupResults.filter((r) => r.complianceStatus === "warning")
  const checksRequired = rollupResults.filter((r) => r.complianceStatus === "check_required")

  // Overall status
  const overallStatus = useMemo(() => {
    if (criticalIssues.length > 0) return "critical"
    if (warnings.length > 0) return "warning"
    if (checksRequired.length > 0) return "check_required"
    return "compliant"
  }, [criticalIssues.length, warnings.length, checksRequired.length])

  if (entries.length === 0) {
    return (
      <Card className="border-slate-200">
        <CardHeader>
          <CardTitle className="flex items-center gap-2 text-lg">
            <Shield className="h-5 w-5" />
            Live Regulatory Roll-up
          </CardTitle>
          <CardDescription>No composition entries to analyze</CardDescription>
        </CardHeader>
      </Card>
    )
  }

  return (
    <Card className="border-slate-200">
      <CardHeader>
        <div className="flex items-start justify-between">
          <div>
            <CardTitle className="flex items-center gap-2 text-lg">
              <Shield className="h-5 w-5" />
              Live Regulatory Roll-up ({country})
            </CardTitle>
            <CardDescription className="mt-1">
              Instant regulatory compliance calculation for all composition substances
            </CardDescription>
          </div>
          <OverallStatusBadge status={overallStatus} />
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        {/* Summary */}
        <div className="grid grid-cols-4 gap-4">
          <SummaryCard
            label="Critical Issues"
            count={criticalIssues.length}
            icon={XCircle}
            colorClass="text-red-600"
          />
          <SummaryCard
            label="Warnings"
            count={warnings.length}
            icon={AlertTriangle}
            colorClass="text-orange-600"
          />
          <SummaryCard
            label="Checks Required"
            count={checksRequired.length}
            icon={Info}
            colorClass="text-blue-600"
          />
          <SummaryCard
            label="Compliant"
            count={rollupResults.filter((r) => r.complianceStatus === "compliant").length}
            icon={CheckCircle2}
            colorClass="text-green-600"
          />
        </div>

        {/* Detailed Results */}
        <Accordion className="space-y-2" defaultValue={[]}>
          {rollupResults.map((result, index) => (
            <RegulatoryRollupItem key={index} result={result} />
          ))}
        </Accordion>
      </CardContent>
    </Card>
  )
}

function OverallStatusBadge({ status }: { status: string }) {
  const config = {
    critical: {
      label: "⛔ Non-Compliant",
      className: "bg-red-100 text-red-800 border-red-200",
    },
    warning: {
      label: "⚠️ Warnings",
      className: "bg-orange-100 text-orange-800 border-orange-200",
    },
    check_required: {
      label: "ℹ️ Checks Required",
      className: "bg-blue-100 text-blue-800 border-blue-200",
    },
    compliant: {
      label: "✓ All Compliant",
      className: "bg-green-100 text-green-800 border-green-200",
    },
  }

  const { label, className } = config[status as keyof typeof config]

  return (
    <Badge variant="outline" className={`${className} px-3 py-1 text-sm font-semibold`}>
      {label}
    </Badge>
  )
}

function SummaryCard({
  label,
  count,
  icon: Icon,
  colorClass,
}: {
  label: string
  count: number
  icon: React.ElementType
  colorClass: string
}) {
  return (
    <div className="rounded-lg border border-slate-200 bg-white p-4">
      <div className="flex items-center gap-2">
        <Icon className={`h-5 w-5 ${colorClass}`} />
        <div>
          <div className={`text-2xl font-bold ${colorClass}`}>{count}</div>
          <div className="text-xs text-slate-600">{label}</div>
        </div>
      </div>
    </div>
  )
}

function RegulatoryRollupItem({ result }: { result: RegulatoryRollup }) {
  const statusConfig = {
    non_compliant: {
      borderClass: "border-red-200 bg-red-50",
      badgeClass: "bg-red-100 text-red-800",
      icon: XCircle,
      iconClass: "text-red-600",
    },
    warning: {
      borderClass: "border-orange-200 bg-orange-50",
      badgeClass: "bg-orange-100 text-orange-800",
      icon: AlertTriangle,
      iconClass: "text-orange-600",
    },
    check_required: {
      borderClass: "border-blue-200 bg-blue-50",
      badgeClass: "bg-blue-100 text-blue-800",
      icon: Info,
      iconClass: "text-blue-600",
    },
    compliant: {
      borderClass: "border-green-200 bg-green-50",
      badgeClass: "bg-green-100 text-green-800",
      icon: CheckCircle2,
      iconClass: "text-green-600",
    },
  }

  const config = statusConfig[result.complianceStatus]
  const Icon = config.icon

  return (
    <AccordionItem value={result.inciName} className={`rounded-lg border ${config.borderClass}`}>
      <AccordionTrigger className="px-4 hover:no-underline">
        <div className="flex items-center gap-3 w-full">
          <Icon className={`h-5 w-5 ${config.iconClass}`} />
          <div className="flex-1 text-left">
            <div className="font-semibold text-slate-900">{result.inciName}</div>
            <div className="text-sm text-slate-600">{result.complianceMessage}</div>
          </div>
          <Badge variant="outline" className={`${config.badgeClass} ml-2`}>
            {result.percentageInComposition?.toFixed(2) ?? '0.00'}%
          </Badge>
        </div>
      </AccordionTrigger>
      <AccordionContent className="px-4 pb-4 pt-2">
        <div className="space-y-3">
          {/* CAS Number */}
          {result.casNumber && (
            <div className="text-sm">
              <span className="font-medium text-slate-700">CAS Number:</span>{" "}
              <span className="text-slate-900">{result.casNumber}</span>
            </div>
          )}

          {/* Status Flags */}
          <div className="flex flex-wrap gap-2">
            {result.isForbidden && (
              <Badge variant="outline" className="bg-red-100 text-red-800 border-red-200">
                Forbidden
              </Badge>
            )}
            {result.isRegulated && (
              <Badge variant="outline" className="bg-blue-100 text-blue-800 border-blue-200">
                Regulated
              </Badge>
            )}
          </div>

          {/* Max percentage in formula */}
          {result.maxPercentageInFormula !== null && (
            <div className="rounded-lg border border-slate-200 bg-slate-50 p-3">
              <div className="text-sm font-medium text-slate-700 mb-1">
                Maximum Raw Material Usage in Formula:
              </div>
              <div className="text-2xl font-bold text-slate-900">
                {result.maxPercentageInFormula.toFixed(2)}%
              </div>
              <div className="text-xs text-slate-600 mt-1">
                Based on {result.percentageInComposition?.toFixed(2) ?? '0.00'}% substance concentration in
                raw material
              </div>
            </div>
          )}

          {/* Regulatory Restrictions */}
          {result.regulatoryRestrictions.length > 0 && (
            <div className="space-y-2">
              <div className="text-sm font-medium text-slate-700">Regulatory Restrictions:</div>
              {result.regulatoryRestrictions.map((restriction, idx) => (
                <RestrictionCard key={idx} restriction={restriction} />
              ))}
            </div>
          )}

          {/* Restriction Source */}
          <div className="text-xs text-slate-600 pt-2 border-t border-slate-200">
            <span className="font-medium">Most Restrictive:</span> {result.restrictionSource}
          </div>
        </div>
      </AccordionContent>
    </AccordionItem>
  )
}

function RestrictionCard({ restriction }: { restriction: RegulatoryRestriction }) {
  return (
    <div className="rounded-lg border border-blue-200 bg-blue-50 p-3 text-sm">
      <div className="flex items-start justify-between mb-2">
        <div className="font-semibold text-blue-900">{restriction.country} Regulation</div>
        <Badge variant="outline" className="bg-blue-100 text-blue-800 border-blue-200">
          {restriction.regulationType}
        </Badge>
      </div>
      {restriction.maxPercentageInFormula !== undefined && (
        <div className="text-blue-900 mb-1">
          <span className="font-medium">Max in Formula:</span>{" "}
          {restriction.maxPercentageInFormula}%
        </div>
      )}
      {restriction.observations && (
        <div className="text-blue-800 text-xs mb-2">{restriction.observations}</div>
      )}
      {restriction.reference && (
        <div className="text-blue-700 text-xs font-mono">{restriction.reference}</div>
      )}
    </div>
  )
}
