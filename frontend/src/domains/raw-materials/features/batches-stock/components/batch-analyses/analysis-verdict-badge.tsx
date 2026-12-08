"use client"

/**
 * Verdict badges for batch analyses (MP-689). Fixed English labels, no i18n.
 */

import type {
  AnalysisVerdict,
  ParameterVerdict,
} from "@/domains/raw-materials/types/batch-analyses"
import {
  ANALYSIS_VERDICT_LABELS,
  AWAITING_RESULT_LABEL,
  PARAMETER_VERDICT_LABELS,
} from "@/domains/raw-materials/lib/batch-analysis-verdict"
import { Badge } from "@/shared/ui/badge"
import { cn } from "@/shared/lib/utils"

const analysisVerdictStyles: Record<AnalysisVerdict, string> = {
  CONFORMING: "bg-green-100 text-green-800 border-green-200",
  NON_CONFORMING: "bg-red-100 text-red-800 border-red-200",
  INCOMPLETE: "bg-yellow-100 text-yellow-800 border-yellow-200",
}

interface AnalysisVerdictBadgeProps {
  verdict: AnalysisVerdict
  className?: string
}

export function AnalysisVerdictBadge({ verdict, className }: AnalysisVerdictBadgeProps) {
  return (
    <Badge className={cn("border font-medium", analysisVerdictStyles[verdict], className)}>
      {ANALYSIS_VERDICT_LABELS[verdict]}
    </Badge>
  )
}

const parameterVerdictStyles: Record<ParameterVerdict, string> = {
  PASS: "text-green-700",
  FAIL: "text-red-700",
  NOT_APPLICABLE: "text-slate-400",
}

interface ParameterVerdictLabelProps {
  /** `null` means the parameter is specified but not measured yet. */
  verdict: ParameterVerdict | null
  className?: string
}

export function ParameterVerdictLabel({ verdict, className }: ParameterVerdictLabelProps) {
  if (verdict === null) {
    return (
      <span className={cn("text-xs italic text-slate-400", className)}>
        {AWAITING_RESULT_LABEL}
      </span>
    )
  }
  return (
    <span className={cn("text-sm font-semibold", parameterVerdictStyles[verdict], className)}>
      {PARAMETER_VERDICT_LABELS[verdict]}
    </span>
  )
}
