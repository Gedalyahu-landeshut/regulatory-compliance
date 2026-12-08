"use client"

import { Badge } from "@/shared/ui/badge"
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"
import {
  FileQuestion,
  FileSearch,
  FileCheck,
  FileWarning,
  FileClock,
  FileX,
} from "lucide-react"
import type { MaterialLifecycleStatus } from "@/shared/types"

interface LifecycleStatusBadgeProps {
  status: MaterialLifecycleStatus
  showIcon?: boolean
  showTooltip?: boolean
  size?: "sm" | "md" | "lg"
}

export function LifecycleStatusBadge({
  status,
  showIcon = true,
  showTooltip = true,
  size = "md",
}: LifecycleStatusBadgeProps) {
  const config = getStatusConfig(status)
  const Icon = config.icon

  const sizeClasses = {
    sm: "text-xs px-2 py-0.5",
    md: "text-sm px-2.5 py-1",
    lg: "text-base px-3 py-1.5",
  }

  const iconSizes = {
    sm: "h-3 w-3",
    md: "h-3.5 w-3.5",
    lg: "h-4 w-4",
  }

  const badge = (
    <Badge className={`${config.className} ${sizeClasses[size]} font-medium`}>
      {showIcon && <Icon className={`${iconSizes[size]} mr-1.5`} />}
      {config.label}
    </Badge>
  )

  if (!showTooltip) {
    return badge
  }

  return (
    <TooltipProvider>
      <Tooltip>
        <TooltipTrigger asChild>{badge}</TooltipTrigger>
        <TooltipContent className="max-w-xs">
          <div className="space-y-2">
            <div className="font-semibold">{config.label}</div>
            <div className="text-sm">{config.description}</div>
            {config.nextSteps && (
              <div className="text-xs text-slate-400 mt-2">
                <span className="font-medium">Next:</span> {config.nextSteps}
              </div>
            )}
          </div>
        </TooltipContent>
      </Tooltip>
    </TooltipProvider>
  )
}

function getStatusConfig(status: MaterialLifecycleStatus) {
  const configs: Record<
    MaterialLifecycleStatus,
    {
      label: string
      description: string
      className: string
      icon: any
      nextSteps?: string
    }
  > = {
    draft: {
      label: "Draft",
      description:
        "Material is in draft state and not ready for use. Complete all required fields and upload critical documents.",
      className: "bg-slate-100 text-slate-800 border-slate-200",
      icon: FileQuestion,
      nextSteps: "Complete data entry → Submit for review",
    },
    under_review: {
      label: "Under Review",
      description:
        "Material is being reviewed by regulatory team. Awaiting approval before use in formulas.",
      className: "bg-blue-100 text-blue-800 border-blue-200",
      icon: FileSearch,
      nextSteps: "Regulatory approval required",
    },
    approved: {
      label: "Approved",
      description:
        "Material is approved and ready for use in formulas. All regulatory and quality checks passed.",
      className: "bg-green-100 text-green-800 border-green-200",
      icon: FileCheck,
    },
    restricted: {
      label: "Restricted",
      description:
        "Material has conditional restrictions. Can only be used in specific product types or concentrations. Review restrictions before use.",
      className: "bg-orange-100 text-orange-800 border-orange-200",
      icon: FileWarning,
      nextSteps: "Check restriction conditions before use",
    },
    sunset: {
      label: "Sunset",
      description:
        "Material is being phased out. Use is discouraged. Find alternative materials for new formulas.",
      className: "bg-yellow-100 text-yellow-800 border-yellow-200",
      icon: FileClock,
      nextSteps: "Transition to alternative materials",
    },
    archived: {
      label: "Archived",
      description:
        "Material is no longer available and cannot be used. Kept for historical reference only.",
      className: "bg-red-100 text-red-800 border-red-200",
      icon: FileX,
    },
  }

  return configs[status]
}

// Export for use in other components
export { getStatusConfig }
