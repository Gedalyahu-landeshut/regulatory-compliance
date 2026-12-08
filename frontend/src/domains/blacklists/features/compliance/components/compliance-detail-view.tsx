"use client"

import * as React from "react"
import Link from "next/link"
import { ArrowLeft, Check, X, AlertTriangle, ChevronDown } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Badge } from "@/shared/ui/badge"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from "@/shared/ui/collapsible"
import {
  mockComplianceResults,
  mockRuleResults,
  getBlacklistById,
} from "@/domains/blacklists/lib/mock-data"
import type { RuleResult, ComplianceStatus, RuleType } from "@/domains/blacklists/types"

interface ComplianceDetailViewProps {
  blacklistId: string
  formulaId: string
}

/**
 * Compliance Detail View (Mockup 6)
 *
 * Expert view showing detailed results for each rule with:
 * - Filter controls (by category, by status)
 * - Collapsible accordion sections for each category
 * - Individual rule results with status icons
 * - Expandable failure/incomplete details
 */
export function ComplianceDetailView({
  blacklistId,
  formulaId,
}: ComplianceDetailViewProps) {
  const [categoryFilter, setCategoryFilter] = React.useState<"all" | RuleType>("all")
  const [statusFilter, setStatusFilter] = React.useState<"all" | ComplianceStatus>("all")
  const [expandedCategories, setExpandedCategories] = React.useState<string[]>([
    "substance",
    "impurity",
    "warning",
    "origin",
    "regulatory",
  ])

  // Get mock data
  const complianceResult = mockComplianceResults[0]
  const blacklist = getBlacklistById(blacklistId)
  const allRuleResults = mockRuleResults

  // Filter rule results
  const filteredResults = React.useMemo(() => {
    let results = [...allRuleResults]

    if (categoryFilter !== "all") {
      results = results.filter((r) => r.ruleType === categoryFilter)
    }

    if (statusFilter !== "all") {
      results = results.filter((r) => r.status === statusFilter)
    }

    return results
  }, [allRuleResults, categoryFilter, statusFilter])

  // Group results by category
  const resultsByCategory = React.useMemo(() => {
    const grouped: Record<RuleType, RuleResult[]> = {
      substance: [],
      impurity: [],
      warning: [],
      origin: [],
      regulatory: [],
    }

    filteredResults.forEach((result) => {
      grouped[result.ruleType].push(result)
    })

    return grouped
  }, [filteredResults])

  // Toggle category expansion
  const toggleCategory = (category: string) => {
    setExpandedCategories((prev) =>
      prev.includes(category)
        ? prev.filter((c) => c !== category)
        : [...prev, category]
    )
  }

  // Format date
  const formatDate = (dateString: string) => {
    const date = new Date(dateString)
    return date.toLocaleString("en-US", {
      month: "short",
      day: "numeric",
      year: "numeric",
      hour: "numeric",
      minute: "2-digit",
    })
  }

  // Get status icon
  const StatusIcon = ({ status }: { status: ComplianceStatus }) => {
    switch (status) {
      case "compliant":
        return <Check className="h-5 w-5 text-green-600" />
      case "non_compliant":
        return <X className="h-5 w-5 text-red-600" />
      case "not_verifiable":
        return <AlertTriangle className="h-5 w-5 text-amber-600" />
    }
  }

  // Get status badge
  const getStatusBadge = (status: ComplianceStatus) => {
    const styles = {
      compliant: "bg-green-100 text-green-800",
      non_compliant: "bg-red-100 text-red-800",
      not_verifiable: "bg-amber-100 text-amber-800",
    }
    const labels = {
      compliant: "COMPLIANT",
      non_compliant: "NON-COMPLIANT",
      not_verifiable: "NOT VERIFIABLE",
    }
    return (
      <Badge variant="secondary" className={`text-xs font-medium ${styles[status]}`}>
        {labels[status]}
      </Badge>
    )
  }

  // Category header component
  const CategoryHeader = ({
    type,
    title,
    results,
  }: {
    type: RuleType
    title: string
    results: RuleResult[]
  }) => {
    const passed = results.filter((r) => r.status === "compliant").length
    const failed = results.filter((r) => r.status === "non_compliant").length
    const incomplete = results.filter((r) => r.status === "not_verifiable").length
    const isExpanded = expandedCategories.includes(type)

    if (results.length === 0 && categoryFilter !== "all") return null

    return (
      <Collapsible open={isExpanded} onOpenChange={() => toggleCategory(type)}>
        <CollapsibleTrigger asChild>
          <button className="w-full flex items-center justify-between p-4 bg-slate-50 hover:bg-slate-100 rounded-lg transition-colors">
            <div className="flex items-center gap-3">
              <ChevronDown
                className={`h-5 w-5 text-slate-500 transition-transform ${
                  isExpanded ? "rotate-180" : ""
                }`}
              />
              <span className="font-semibold text-slate-900">{title}</span>
              <span className="text-sm text-slate-500">
                ({passed} Passed, {failed} Failed, {incomplete} Incomplete)
              </span>
            </div>
          </button>
        </CollapsibleTrigger>

        <CollapsibleContent className="mt-2">
          <div className="space-y-2 pl-8">
            {results.map((result) => (
              <RuleResultItem key={result.ruleId} result={result} />
            ))}
            {results.length === 0 && (
              <p className="text-sm text-slate-500 py-2">
                No rules match the current filter.
              </p>
            )}
          </div>
        </CollapsibleContent>
      </Collapsible>
    )
  }

  // Individual rule result component
  const RuleResultItem = ({ result }: { result: RuleResult }) => {
    const [isExpanded, setIsExpanded] = React.useState(
      result.status !== "compliant"
    )

    return (
      <div className="border border-slate-200 rounded-lg overflow-hidden bg-white">
        <div className="flex items-start gap-3 p-3">
          <StatusIcon status={result.status} />
          <div className="flex-1 min-w-0">
            <div className="flex items-center justify-between gap-2">
              <span className="font-medium text-sm text-slate-900">
                {result.ruleName}
              </span>
              {getStatusBadge(result.status)}
            </div>
            <p className="text-sm text-slate-600 mt-0.5">{result.message}</p>
          </div>
        </div>

        {/* Expandable details for failures and incomplete */}
        {result.details &&
          (result.details.failingItems || result.details.missingData) && (
            <Collapsible open={isExpanded} onOpenChange={setIsExpanded}>
              <CollapsibleContent>
                <div className="bg-slate-50 border-t border-slate-200 p-3">
                  {/* Failing items */}
                  {result.details.failingItems &&
                    result.details.failingItems.length > 0 && (
                      <div className="space-y-1">
                        <p className="text-xs font-medium text-slate-700 mb-2">
                          {result.status === "non_compliant"
                            ? "Failing items:"
                            : "Details:"}
                        </p>
                        {result.details.failingItems.map((item, index) => (
                          <div key={index} className="text-sm text-slate-600 pl-3">
                            <span className="font-medium">{item.name}</span>
                            {item.casNumber && (
                              <span className="text-slate-500">
                                {" "}
                                (CAS: {item.casNumber})
                              </span>
                            )}
                            {item.actualValue && (
                              <span> — {item.actualValue}</span>
                            )}
                            {item.source && (
                              <span className="text-slate-500">
                                {" "}
                                {item.source}
                              </span>
                            )}
                            {item.reason && (
                              <p className="text-xs text-slate-500 mt-0.5">
                                {item.reason}
                              </p>
                            )}
                          </div>
                        ))}
                      </div>
                    )}

                  {/* Missing data */}
                  {result.details.missingData &&
                    result.details.missingData.length > 0 && (
                      <div className="space-y-1">
                        <p className="text-xs font-medium text-slate-700 mb-2">
                          Missing data:
                        </p>
                        {result.details.missingData.map((item, index) => (
                          <div key={index} className="text-sm text-slate-600 pl-3">
                            <span className="font-medium">{item.affectedItem}</span>
                            <span className="text-slate-500">
                              {" "}
                              — {item.description}
                            </span>
                          </div>
                        ))}
                      </div>
                    )}
                </div>
              </CollapsibleContent>
            </Collapsible>
          )}
      </div>
    )
  }

  return (
    <div className="flex h-[calc(100vh-1rem)] sm:h-[calc(100vh-1.5rem)] lg:h-[calc(100vh-2rem)] flex-col gap-4">
      {/* Back Navigation */}
      <div className="shrink-0">
        <Link
          href={`/blacklists/${blacklistId}/compliance`}
          className="inline-flex items-center text-sm text-slate-600 hover:text-slate-900 transition-colors"
        >
          <ArrowLeft className="mr-1 h-4 w-4" />
          Back to Summary
        </Link>
      </div>

      {/* Header */}
      <div className="shrink-0">
        <h1 className="text-2xl md:text-3xl font-bold text-slate-900">
          Compliance Check — Detailed Results
        </h1>
      </div>

      {/* Info Card */}
      <Card className="shrink-0 border-slate-200 bg-white shadow-sm">
        <CardContent className="p-4">
          <div className="grid gap-4 sm:grid-cols-3">
            <div>
              <label className="text-xs font-medium text-slate-500 uppercase tracking-wide">
                Formula
              </label>
              <p className="font-semibold text-slate-900">
                {complianceResult.formulaName}
              </p>
            </div>
            <div>
              <label className="text-xs font-medium text-slate-500 uppercase tracking-wide">
                Blacklist
              </label>
              <p className="font-semibold text-slate-900">
                {blacklist?.name || complianceResult.blacklistName}
              </p>
            </div>
            <div>
              <label className="text-xs font-medium text-slate-500 uppercase tracking-wide">
                Checked
              </label>
              <p className="font-semibold text-slate-900">
                {formatDate(complianceResult.lastChecked)}
              </p>
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Filters */}
      <div className="shrink-0 flex flex-wrap gap-3 items-center">
        <div className="flex items-center gap-2">
          <label className="text-sm text-slate-600">Filter:</label>
          <Select
            value={categoryFilter}
            onValueChange={(v) => setCategoryFilter(v as "all" | RuleType)}
          >
            <SelectTrigger className="w-[150px]">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="all">All Categories</SelectItem>
              <SelectItem value="substance">Substances</SelectItem>
              <SelectItem value="impurity">Impurities</SelectItem>
              <SelectItem value="warning">RM Warnings</SelectItem>
              <SelectItem value="origin">Origins</SelectItem>
              <SelectItem value="regulatory">Regulatory</SelectItem>
            </SelectContent>
          </Select>
        </div>

        <div className="flex items-center gap-2">
          <label className="text-sm text-slate-600">Show:</label>
          <Select
            value={statusFilter}
            onValueChange={(v) => setStatusFilter(v as "all" | ComplianceStatus)}
          >
            <SelectTrigger className="w-[150px]">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="all">All Rules</SelectItem>
              <SelectItem value="non_compliant">Failed Only</SelectItem>
              <SelectItem value="not_verifiable">Incomplete Only</SelectItem>
              <SelectItem value="compliant">Passed Only</SelectItem>
            </SelectContent>
          </Select>
        </div>

        <div className="text-sm text-slate-500">
          Showing {filteredResults.length} of {allRuleResults.length} rules
        </div>
      </div>

      {/* Results by Category */}
      <div className="flex-1 min-h-0 overflow-auto space-y-4">
        {categoryFilter === "all" ? (
          <>
            <CategoryHeader
              type="substance"
              title="SUBSTANCES"
              results={resultsByCategory.substance}
            />
            <CategoryHeader
              type="impurity"
              title="IMPURITIES"
              results={resultsByCategory.impurity}
            />
            <CategoryHeader
              type="warning"
              title="RAW MATERIAL WARNINGS"
              results={resultsByCategory.warning}
            />
            <CategoryHeader
              type="origin"
              title="ORIGINS"
              results={resultsByCategory.origin}
            />
            <CategoryHeader
              type="regulatory"
              title="REGULATORY SCOPE"
              results={resultsByCategory.regulatory}
            />
          </>
        ) : (
          <div className="space-y-2">
            {filteredResults.map((result) => (
              <RuleResultItem key={result.ruleId} result={result} />
            ))}
            {filteredResults.length === 0 && (
              <Card className="border-slate-200 bg-white shadow-sm">
                <CardContent className="p-6 text-center text-slate-500">
                  No rules match the current filter criteria.
                </CardContent>
              </Card>
            )}
          </div>
        )}
      </div>
    </div>
  )
}
