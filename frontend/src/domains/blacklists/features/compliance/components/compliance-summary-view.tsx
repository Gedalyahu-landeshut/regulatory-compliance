"use client"

import * as React from "react"
import Link from "next/link"
import { ArrowLeft, Download, RefreshCw, ChevronRight, AlertTriangle } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Progress } from "@/shared/ui/progress"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { toast } from "sonner"
import {
  mockBlacklists,
  mockComplianceResults,
  getComplianceResult,
} from "@/domains/blacklists/lib/mock-data"
import type { ComplianceResult, CategoryResult, RuleType } from "@/domains/blacklists/types"
import { RULE_TYPE_INFO } from "@/domains/blacklists/types"

interface ComplianceSummaryViewProps {
  blacklistId: string
  formulaId: string
}

/**
 * Compliance Summary View (Mockup 5)
 *
 * Dashboard showing overall compliance status with:
 * - Formula name display
 * - Blacklist selector dropdown
 * - Overall compliance percentage with progress bar
 * - Category cards showing pass/fail rates
 * - Warning banner for incomplete data
 * - Link to detailed results
 */
export function ComplianceSummaryView({
  blacklistId,
  formulaId,
}: ComplianceSummaryViewProps) {
  const [selectedBlacklistId, setSelectedBlacklistId] = React.useState(blacklistId)
  const [isRefreshing, setIsRefreshing] = React.useState(false)

  // Get compliance result (mock)
  const complianceResult = mockComplianceResults[0] // Using first mock result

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

  const handleRefresh = async () => {
    setIsRefreshing(true)
    try {
      // Mock API call
      await new Promise((resolve) => setTimeout(resolve, 1000))
      toast.success("Compliance check refreshed")
    } catch (error) {
      toast.error("Failed to refresh compliance check")
    } finally {
      setIsRefreshing(false)
    }
  }

  const handleExport = () => {
    toast.info("Export functionality coming soon")
  }

  // Helper to get color class based on percentage
  const getPercentageColor = (percentage: number) => {
    if (percentage >= 80) return "text-green-600"
    if (percentage >= 50) return "text-amber-600"
    return "text-red-600"
  }

  // Helper to get progress bar color
  const getProgressColor = (percentage: number) => {
    if (percentage >= 80) return "bg-green-500"
    if (percentage >= 50) return "bg-amber-500"
    return "bg-red-500"
  }

  // Category card component
  const CategoryCard = ({
    title,
    type,
    result,
  }: {
    title: string
    type: RuleType
    result: CategoryResult
  }) => {
    const info = RULE_TYPE_INFO[type]
    const progressColor = getProgressColor(result.percentage)
    const percentageColor = getPercentageColor(result.percentage)

    return (
      <Card className="border-slate-200 bg-white shadow-sm hover:shadow-md transition-shadow cursor-pointer">
        <CardContent className="p-4">
          <div className="flex items-center justify-between mb-3">
            <h3 className="font-semibold text-slate-900">{title}</h3>
          </div>

          {/* Progress bar */}
          <div className="h-2 bg-slate-100 rounded-full overflow-hidden mb-2">
            <div
              className={`h-full ${progressColor} transition-all duration-500`}
              style={{ width: `${result.percentage}%` }}
            />
          </div>

          {/* Stats */}
          <div className="flex items-center justify-between">
            <span className={`text-lg font-bold ${percentageColor}`}>
              {Math.round(result.percentage)}%
            </span>
            <span className="text-sm text-slate-600">
              ({result.passed}/{result.total})
            </span>
          </div>

          {/* Legend */}
          <div className="flex items-center gap-3 mt-2 text-xs text-slate-600">
            <span className="flex items-center gap-1">
              <span className="w-2 h-2 rounded-full bg-green-500"></span>
              {result.passed} passed
            </span>
            <span className="flex items-center gap-1">
              <span className="w-2 h-2 rounded-full bg-red-500"></span>
              {result.failed} failed
            </span>
            {result.incomplete > 0 && (
              <span className="flex items-center gap-1">
                <span className="w-2 h-2 rounded-full bg-amber-500"></span>
                {result.incomplete} incomplete
              </span>
            )}
          </div>
        </CardContent>
      </Card>
    )
  }

  return (
    <div className="flex h-[calc(100vh-1rem)] sm:h-[calc(100vh-1.5rem)] lg:h-[calc(100vh-2rem)] flex-col gap-4">
      {/* Back Navigation */}
      <div className="shrink-0">
        <Link
          href="/blacklists"
          className="inline-flex items-center text-sm text-slate-600 hover:text-slate-900 transition-colors"
        >
          <ArrowLeft className="mr-1 h-4 w-4" />
          Back to Blacklists
        </Link>
      </div>

      {/* Header */}
      <div className="shrink-0">
        <h1 className="text-2xl md:text-3xl font-bold text-slate-900">
          Compliance Check
        </h1>
      </div>

      {/* Controls Card */}
      <Card className="shrink-0 border-slate-200 bg-white shadow-sm">
        <CardContent className="p-4">
          <div className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
            {/* Formula & Blacklist info */}
            <div className="space-y-3">
              <div>
                <label className="text-xs font-medium text-slate-500 uppercase tracking-wide">
                  Formula
                </label>
                <p className="text-lg font-semibold text-slate-900">
                  {complianceResult.formulaName}
                </p>
              </div>

              <div>
                <label className="text-xs font-medium text-slate-500 uppercase tracking-wide">
                  Select Blacklist
                </label>
                <Select
                  value={selectedBlacklistId}
                  onValueChange={setSelectedBlacklistId}
                >
                  <SelectTrigger className="w-[300px] mt-1">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    {mockBlacklists.map((bl) => (
                      <SelectItem key={bl.id} value={bl.id}>
                        {bl.name}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
            </div>

            {/* Actions */}
            <div className="flex flex-col gap-2 sm:items-end">
              <p className="text-sm text-slate-500">
                Last checked: {formatDate(complianceResult.lastChecked)}
              </p>
              <div className="flex gap-2">
                <Button
                  variant="outline"
                  size="sm"
                  onClick={handleRefresh}
                  disabled={isRefreshing}
                >
                  <RefreshCw
                    className={`h-4 w-4 mr-1 ${isRefreshing ? "animate-spin" : ""}`}
                  />
                  {isRefreshing ? "Refreshing..." : "Refresh"}
                </Button>
                <Button variant="outline" size="sm" onClick={handleExport}>
                  <Download className="h-4 w-4 mr-1" />
                  Export
                </Button>
              </div>
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Overall Compliance Card */}
      <Card className="shrink-0 border-slate-200 bg-white shadow-sm">
        <CardContent className="p-6">
          <div className="text-center">
            <h2 className="text-lg font-semibold text-slate-700 mb-2">
              Overall Compliance
            </h2>
            <div
              className={`text-5xl font-bold mb-4 ${getPercentageColor(
                complianceResult.overallPercentage
              )}`}
            >
              {complianceResult.overallPercentage}%
            </div>

            {/* Full-width progress bar */}
            <div className="h-4 bg-slate-100 rounded-full overflow-hidden mb-2">
              <div
                className={`h-full ${getProgressColor(
                  complianceResult.overallPercentage
                )} transition-all duration-500`}
                style={{ width: `${complianceResult.overallPercentage}%` }}
              />
            </div>

            <p className="text-sm text-slate-600">
              {complianceResult.passedRules}/{complianceResult.totalRules} rules passed
            </p>
          </div>
        </CardContent>
      </Card>

      {/* Category Cards Grid */}
      <div className="flex-1 min-h-0 overflow-auto">
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-5">
          <CategoryCard
            title="Substances"
            type="substance"
            result={complianceResult.categories.substances}
          />
          <CategoryCard
            title="Impurities"
            type="impurity"
            result={complianceResult.categories.impurities}
          />
          <CategoryCard
            title="RM Warnings"
            type="warning"
            result={complianceResult.categories.warnings}
          />
          <CategoryCard
            title="Origins"
            type="origin"
            result={complianceResult.categories.origins}
          />
          <CategoryCard
            title="Regulatory"
            type="regulatory"
            result={complianceResult.categories.regulatory}
          />
        </div>

        {/* Warning Banner */}
        {complianceResult.incompleteRules > 0 && (
          <div className="mt-4 flex items-center gap-3 p-4 bg-amber-50 border border-amber-200 rounded-lg">
            <AlertTriangle className="h-5 w-5 text-amber-600 shrink-0" />
            <p className="text-sm text-amber-800">
              {complianceResult.incompleteRules} rule
              {complianceResult.incompleteRules > 1 ? "s" : ""} could not be verified due
              to missing data
            </p>
          </div>
        )}

        {/* View Detailed Results Link */}
        <div className="mt-6 flex justify-end">
          <Link
            href={`/blacklists/${selectedBlacklistId}/compliance/detail?formula=${formulaId}`}
          >
            <Button variant="default">
              View Detailed Results
              <ChevronRight className="h-4 w-4 ml-1" />
            </Button>
          </Link>
        </div>
      </div>
    </div>
  )
}
