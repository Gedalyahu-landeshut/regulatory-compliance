"use client"

import {
  CheckCircle2,
  XCircle,
  AlertTriangle,
  Info,
  ExternalLink,
  Loader2,
} from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Progress } from "@/shared/ui/progress"
import { cn } from "@/shared/lib/utils"
import { useWorkspace } from "../../../../contexts/workspace-context"
import type { ComplianceStatus, ComplianceCheck, ComplianceAlert } from "../../../../types"

const statusConfig: Record<
  ComplianceStatus,
  { icon: React.ReactNode; color: string; bgColor: string }
> = {
  pass: {
    icon: <CheckCircle2 className="h-4 w-4" />,
    color: "text-green-600",
    bgColor: "bg-green-50",
  },
  fail: {
    icon: <XCircle className="h-4 w-4" />,
    color: "text-red-600",
    bgColor: "bg-red-50",
  },
  warning: {
    icon: <AlertTriangle className="h-4 w-4" />,
    color: "text-amber-600",
    bgColor: "bg-amber-50",
  },
  incomplete: {
    icon: <Loader2 className="h-4 w-4" />,
    color: "text-gray-500",
    bgColor: "bg-gray-50",
  },
  disabled: {
    icon: <Info className="h-4 w-4" />,
    color: "text-gray-400",
    bgColor: "bg-gray-50 opacity-60",
  },
}

export function ComplianceTab() {
  const { state, openComplianceModal } = useWorkspace()

  if (!state.trial) return null

  const { complianceChecks, complianceAlerts } = state.trial

  return (
    <div className="p-4 space-y-6">
      {/* Compliance Checks */}
      <section className="space-y-3">
        <h3 className="text-xs font-semibold text-muted-foreground uppercase tracking-wider">
          Regulatory Checks
        </h3>

        <div className="space-y-2">
          {complianceChecks.map((check) => (
            <ComplianceCheckCard
              key={check.id}
              check={check}
              onOpenDetails={check.type === 'blacklist' ? openComplianceModal : undefined}
            />
          ))}
        </div>
      </section>

      {/* Alerts */}
      {complianceAlerts.length > 0 && (
        <section className="space-y-3">
          <h3 className="text-xs font-semibold text-muted-foreground uppercase tracking-wider">
            Active Alerts
          </h3>

          <div className="space-y-2">
            {complianceAlerts.map((alert) => (
              <AlertCard key={alert.id} alert={alert} />
            ))}
          </div>
        </section>
      )}

      {/* Run Check Button */}
      <Button variant="outline" className="w-full" size="sm">
        <Loader2 className="h-4 w-4 mr-2" />
        Run All Checks
      </Button>
    </div>
  )
}

interface ComplianceCheckCardProps {
  check: ComplianceCheck
  onOpenDetails?: () => void
}

function ComplianceCheckCard({ check, onOpenDetails }: ComplianceCheckCardProps) {
  const config = statusConfig[check.status]

  return (
    <div
      onClick={onOpenDetails}
      className={cn(
        "rounded-lg border p-3 transition-colors",
        config.bgColor,
        onOpenDetails && "cursor-pointer hover:bg-opacity-80 hover:border-opacity-50"
      )}
    >
      <div className="flex items-start justify-between gap-2">
        <div className="flex items-start gap-2">
          <span className={cn("mt-0.5", config.color)}>{config.icon}</span>
          <div className="flex flex-col">
            <span className="text-sm font-medium">{check.label}</span>
            {check.message && (
              <span className="text-xs text-muted-foreground">
                {check.message}
              </span>
            )}
          </div>
        </div>

        {check.score !== undefined && (
          <span className={cn("text-sm font-semibold tabular-nums", config.color)}>
            {check.score}%
          </span>
        )}
      </div>

      {/* Progress bar for score-based checks */}
      {check.score !== undefined && check.threshold !== undefined && (
        <div className="mt-2">
          <Progress
            value={check.score}
            className="h-1.5"
          />
          <div className="flex justify-between mt-1 text-[10px] text-muted-foreground">
            <span>Current: {check.score}%</span>
            <span>Required: {check.threshold}%</span>
          </div>
        </div>
      )}

      {/* Missing data items */}
      {check.missingDataItems && check.missingDataItems.length > 0 && (
        <div className="mt-2 pt-2 border-t border-gray-200">
          <span className="text-[10px] font-medium text-muted-foreground uppercase">
            Missing Data:
          </span>
          <ul className="mt-1 space-y-1">
            {check.missingDataItems.slice(0, 3).map((item) => (
              <li
                key={item.rawMaterialId}
                className="flex items-center justify-between text-xs"
              >
                <span className="truncate">{item.rawMaterialName}</span>
                <Button
                  variant="ghost"
                  size="sm"
                  className="h-5 px-1 text-primary"
                  asChild
                >
                  <a href={item.linkToComplete} target="_blank" rel="noopener">
                    <ExternalLink className="h-3 w-3" />
                  </a>
                </Button>
              </li>
            ))}
            {check.missingDataItems.length > 3 && (
              <li className="text-[10px] text-muted-foreground">
                +{check.missingDataItems.length - 3} more...
              </li>
            )}
          </ul>
        </div>
      )}
    </div>
  )
}

interface AlertCardProps {
  alert: ComplianceAlert
}

function AlertCard({ alert }: AlertCardProps) {
  const config =
    alert.severity === "error"
      ? statusConfig.fail
      : alert.severity === "warning"
        ? statusConfig.warning
        : statusConfig.incomplete

  return (
    <div
      className={cn(
        "rounded-lg border p-3",
        alert.severity === "error"
          ? "border-red-200 bg-red-50"
          : alert.severity === "warning"
            ? "border-amber-200 bg-amber-50"
            : "border-blue-200 bg-blue-50"
      )}
    >
      <div className="flex items-start gap-2">
        <span className={cn("mt-0.5", config.color)}>{config.icon}</span>
        <div className="flex flex-col gap-1">
          <span className="text-sm font-medium">{alert.title}</span>
          <span className="text-xs text-muted-foreground">
            {alert.description}
          </span>
          {alert.regulation && (
            <span className="text-[10px] text-muted-foreground font-mono">
              {alert.regulation}
            </span>
          )}
          {alert.actionRequired && (
            <span className="text-xs text-primary font-medium mt-1">
              Action: {alert.actionRequired}
            </span>
          )}
        </div>
      </div>
    </div>
  )
}
