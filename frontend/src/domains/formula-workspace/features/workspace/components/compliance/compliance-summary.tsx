"use client"

import {
    CheckCircle2,
    AlertTriangle,
    XCircle,
    HelpCircle,
    FlaskConical,
    ShieldAlert,
    Globe,
    Scale,
    Beaker,
    AlertOctagon,
    FileWarning,
    TrendingUp,
    TrendingDown,
    Minus,
    Target,
    Award,
    BarChart3,
} from "lucide-react"
import type { BlacklistComplianceResult, BlacklistRuleCategory, Blacklist } from "../../../../types"
import { cn } from "@/shared/lib/utils"
import { Badge } from "@/shared/ui/badge"
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from "@/shared/ui/card"
import { Progress } from "@/shared/ui/progress"
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/shared/ui/tooltip"

interface ComplianceSummaryProps {
    result: BlacklistComplianceResult
    blacklist?: Blacklist
}

const CATEGORY_CONFIG: Record<BlacklistRuleCategory, {
    label: string
    icon: typeof FlaskConical
    description: string
    color: string
}> = {
    substance: {
        label: "Substance-based rules",
        icon: FlaskConical,
        description: "Forbidden ingredient checks",
        color: "blue",
    },
    impurity: {
        label: "Impurities-Based Rule",
        icon: ShieldAlert,
        description: "Heavy metals & contaminants",
        color: "purple",
    },
    raw_material_warning: {
        label: "Raw Material Warning-Based Rules",
        icon: FileWarning,
        description: "Documentation & compliance",
        color: "amber",
    },
    origin: {
        label: "Origin-Based Rules",
        icon: Globe,
        description: "Sourcing & certifications",
        color: "teal",
    },
    regulatory: {
        label: "Regulatory Restriction Rules",
        icon: Scale,
        description: "Concentration limits & regulations",
        color: "rose",
    },
}

export function ComplianceSummary({ result, blacklist }: ComplianceSummaryProps) {
    const passedRules = result.rules.filter(r => r.status === "pass").length
    const failedRules = result.rules.filter(r => r.status === "fail").length
    const incompleteRules = result.rules.filter(r => r.status === "incomplete").length
    const totalRules = result.rules.length

    return (
        <TooltipProvider>
            <div className="space-y-8 animate-in fade-in slide-in-from-bottom-4 duration-500">
                {/* Executive Summary Card */}
                <Card className="bg-gradient-to-br from-background to-muted/30 border-2">
                    <CardContent className="pt-6">
                        <div className="flex flex-col lg:flex-row items-center lg:items-start gap-8">
                            {/* Main Score Circle */}
                            <div className="flex flex-col items-center">
                                <div className="relative flex items-center justify-center w-52 h-52">
                                    <svg className="w-full h-full transform -rotate-90">
                                        {/* Background circle */}
                                        <circle
                                            cx="104"
                                            cy="104"
                                            r="92"
                                            stroke="currentColor"
                                            strokeWidth="14"
                                            fill="transparent"
                                            className="text-muted/20"
                                        />
                                        {/* Progress circle */}
                                        <circle
                                            cx="104"
                                            cy="104"
                                            r="92"
                                            stroke="currentColor"
                                            strokeWidth="14"
                                            fill="transparent"
                                            strokeLinecap="round"
                                            strokeDasharray={2 * Math.PI * 92}
                                            strokeDashoffset={
                                                2 * Math.PI * 92 * (1 - result.score / 100)
                                            }
                                            className={cn(
                                                "transition-all duration-1000 ease-out",
                                                result.score === 100
                                                    ? "text-emerald-500"
                                                    : result.score >= 80
                                                        ? "text-amber-500"
                                                        : result.score >= 50
                                                            ? "text-orange-500"
                                                            : "text-red-500"
                                            )}
                                        />
                                    </svg>
                                    <div className="absolute flex flex-col items-center">
                                        <span className="text-6xl font-bold tracking-tighter">
                                            {result.score}
                                        </span>
                                        <span className="text-sm text-muted-foreground uppercase tracking-widest mt-1">
                                            Score
                                        </span>
                                    </div>
                                </div>
                                <div className="mt-4 flex items-center gap-2">
                                    {result.overallStatus === 'pass' && (
                                        <Badge className="bg-emerald-500 hover:bg-emerald-600 px-4 py-1.5 text-sm gap-2">
                                            <Award className="h-4 w-4" />
                                            COMPLIANT
                                        </Badge>
                                    )}
                                    {result.overallStatus === 'warning' && (
                                        <Badge className="bg-amber-500 hover:bg-amber-600 px-4 py-1.5 text-sm gap-2">
                                            <AlertTriangle className="h-4 w-4" />
                                            INCOMPLETE DATA
                                        </Badge>
                                    )}
                                    {result.overallStatus === 'fail' && (
                                        <Badge variant="destructive" className="px-4 py-1.5 text-sm gap-2">
                                            <AlertOctagon className="h-4 w-4" />
                                            NON-COMPLIANT
                                        </Badge>
                                    )}
                                </div>
                            </div>

                            {/* Stats Grid */}
                            <div className="flex-1 grid grid-cols-1 sm:grid-cols-3 gap-4 w-full lg:w-auto">
                                <StatCard
                                    label="Rules Passed"
                                    value={passedRules}
                                    total={totalRules}
                                    icon={CheckCircle2}
                                    color="emerald"
                                    trend={passedRules === totalRules ? "perfect" : undefined}
                                />
                                <StatCard
                                    label="Rules Failed"
                                    value={failedRules}
                                    total={totalRules}
                                    icon={XCircle}
                                    color="red"
                                    alert={failedRules > 0}
                                />
                                <StatCard
                                    label="Missing Data"
                                    value={incompleteRules}
                                    total={totalRules}
                                    icon={HelpCircle}
                                    color="amber"
                                    warning={incompleteRules > 0}
                                />
                            </div>
                        </div>
                    </CardContent>
                </Card>

                {/* Category Progress Section */}
                <div className="space-y-4">
                    <div className="flex items-center gap-3">
                        <BarChart3 className="h-5 w-5 text-primary" />
                        <h3 className="text-lg font-semibold">Category Breakdown</h3>
                        <span className="text-sm text-muted-foreground">
                            ({result.categoryStats.length} categories evaluated)
                        </span>
                    </div>

                    <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
                        {result.categoryStats.map((stat) => {
                            const config = CATEGORY_CONFIG[stat.category]
                            const Icon = config.icon
                            const status = stat.failed > 0 ? "fail" : stat.incomplete > 0 ? "warning" : "pass"

                            return (
                                <CategoryCard
                                    key={stat.category}
                                    title={config.label}
                                    description={config.description}
                                    icon={Icon}
                                    status={status}
                                    score={stat.score}
                                    passed={stat.passed}
                                    failed={stat.failed}
                                    incomplete={stat.incomplete}
                                    total={stat.total}
                                    color={config.color}
                                />
                            )
                        })}
                    </div>

                    {/* Empty state if no category stats */}
                    {result.categoryStats.length === 0 && (
                        <Card className="border-dashed">
                            <CardContent className="py-12 text-center">
                                <Target className="h-12 w-12 mx-auto text-muted-foreground/50 mb-4" />
                                <h4 className="text-lg font-medium">No Rules to Evaluate</h4>
                                <p className="text-muted-foreground mt-1">
                                    This blacklist has no rules defined for compliance checking.
                                </p>
                            </CardContent>
                        </Card>
                    )}
                </div>

                {/* Quick Actions for Issues */}
                {(failedRules > 0 || incompleteRules > 0) && (
                    <Card className="border-amber-200 bg-amber-50/50 dark:bg-amber-950/10 dark:border-amber-800">
                        <CardHeader className="pb-3">
                            <CardTitle className="text-base flex items-center gap-2 text-amber-700 dark:text-amber-400">
                                <AlertTriangle className="h-5 w-5" />
                                Action Required
                            </CardTitle>
                        </CardHeader>
                        <CardContent className="space-y-3">
                            {failedRules > 0 && (
                                <div className="flex items-start gap-3 p-3 bg-red-50 dark:bg-red-950/20 rounded-lg border border-red-200 dark:border-red-800">
                                    <XCircle className="h-5 w-5 text-red-500 mt-0.5 flex-shrink-0" />
                                    <div>
                                        <p className="font-medium text-red-700 dark:text-red-400">
                                            {failedRules} Rule{failedRules !== 1 ? 's' : ''} Failed
                                        </p>
                                        <p className="text-sm text-red-600/80 dark:text-red-400/80">
                                            Review the Detailed Analysis tab to identify forbidden ingredients and reformulation options.
                                        </p>
                                    </div>
                                </div>
                            )}
                            {incompleteRules > 0 && (
                                <div className="flex items-start gap-3 p-3 bg-amber-50 dark:bg-amber-950/20 rounded-lg border border-amber-200 dark:border-amber-800">
                                    <HelpCircle className="h-5 w-5 text-amber-500 mt-0.5 flex-shrink-0" />
                                    <div>
                                        <p className="font-medium text-amber-700 dark:text-amber-400">
                                            {incompleteRules} Rule{incompleteRules !== 1 ? 's' : ''} Require Data
                                        </p>
                                        <p className="text-sm text-amber-600/80 dark:text-amber-400/80">
                                            Missing certifications or documentation. Check raw material records to complete verification.
                                        </p>
                                    </div>
                                </div>
                            )}
                        </CardContent>
                    </Card>
                )}
            </div>
        </TooltipProvider>
    )
}

function StatCard({
    label,
    value,
    total,
    icon: Icon,
    color,
    trend,
    alert,
    warning,
}: {
    label: string
    value: number
    total: number
    icon: typeof CheckCircle2
    color: string
    trend?: "perfect"
    alert?: boolean
    warning?: boolean
}) {
    const colorClasses = {
        emerald: "text-emerald-600 bg-emerald-50 dark:bg-emerald-950/30 border-emerald-200 dark:border-emerald-800",
        red: "text-red-600 bg-red-50 dark:bg-red-950/30 border-red-200 dark:border-red-800",
        amber: "text-amber-600 bg-amber-50 dark:bg-amber-950/30 border-amber-200 dark:border-amber-800",
    }

    return (
        <Card className={cn(
            "border transition-all",
            alert && "border-red-300 bg-red-50/50 dark:bg-red-950/20",
            warning && "border-amber-300 bg-amber-50/50 dark:bg-amber-950/20",
            !alert && !warning && "border-muted"
        )}>
            <CardContent className="pt-4 pb-3">
                <div className="flex items-center justify-between">
                    <span className="text-sm text-muted-foreground">{label}</span>
                    <div className={cn(
                        "p-1.5 rounded-md",
                        colorClasses[color as keyof typeof colorClasses]
                    )}>
                        <Icon className="h-4 w-4" />
                    </div>
                </div>
                <div className="mt-2 flex items-baseline gap-2">
                    <span className="text-3xl font-bold">{value}</span>
                    <span className="text-sm text-muted-foreground">/ {total}</span>
                    {trend === "perfect" && (
                        <Badge variant="secondary" className="ml-2 text-xs bg-emerald-100 text-emerald-700">
                            100%
                        </Badge>
                    )}
                </div>
            </CardContent>
        </Card>
    )
}

function CategoryCard({
    title,
    description,
    icon: Icon,
    status,
    score,
    passed,
    failed,
    incomplete,
    total,
    color,
}: {
    title: string
    description: string
    icon: typeof FlaskConical
    status: "pass" | "fail" | "warning"
    score: number
    passed: number
    failed: number
    incomplete: number
    total: number
    color: string
}) {
    const borderColor = {
        pass: "border-l-emerald-500",
        fail: "border-l-red-500",
        warning: "border-l-amber-500",
    }

    const progressColor = {
        pass: "bg-emerald-100 [&>div]:bg-emerald-500",
        fail: "bg-red-100 [&>div]:bg-red-500",
        warning: "bg-amber-100 [&>div]:bg-amber-500",
    }

    return (
        <Card className={cn(
            "border-l-4 transition-all hover:shadow-md group",
            borderColor[status]
        )}>
            <CardHeader className="pb-2">
                <div className="flex items-center justify-between">
                    <CardTitle className="text-sm font-medium flex items-center gap-2">
                        <div className="p-1.5 rounded-md bg-muted/50 group-hover:bg-muted transition-colors">
                            <Icon className="h-4 w-4 text-muted-foreground" />
                        </div>
                        {title}
                    </CardTitle>
                    <Tooltip>
                        <TooltipTrigger>
                            {status === "pass" && <CheckCircle2 className="h-5 w-5 text-emerald-500" />}
                            {status === "fail" && <XCircle className="h-5 w-5 text-red-500" />}
                            {status === "warning" && <AlertTriangle className="h-5 w-5 text-amber-500" />}
                        </TooltipTrigger>
                        <TooltipContent>
                            {status === "pass" && "All rules passed"}
                            {status === "fail" && `${failed} rule(s) failed`}
                            {status === "warning" && `${incomplete} rule(s) need data`}
                        </TooltipContent>
                    </Tooltip>
                </div>
                <CardDescription className="text-xs">{description}</CardDescription>
            </CardHeader>
            <CardContent className="space-y-3">
                <div className="flex items-baseline justify-between">
                    <span className="text-3xl font-bold">{score}%</span>
                    <span className="text-xs text-muted-foreground">
                        {passed}/{total} passed
                    </span>
                </div>

                <Progress
                    value={score}
                    className={cn("h-2", progressColor[status])}
                />

                {/* Detailed breakdown on hover */}
                <div className="flex items-center gap-3 text-xs pt-1">
                    <span className="flex items-center gap-1 text-emerald-600">
                        <CheckCircle2 className="h-3 w-3" />
                        {passed}
                    </span>
                    {failed > 0 && (
                        <span className="flex items-center gap-1 text-red-600">
                            <XCircle className="h-3 w-3" />
                            {failed}
                        </span>
                    )}
                    {incomplete > 0 && (
                        <span className="flex items-center gap-1 text-amber-600">
                            <HelpCircle className="h-3 w-3" />
                            {incomplete} missing
                        </span>
                    )}
                </div>
            </CardContent>
        </Card>
    )
}
