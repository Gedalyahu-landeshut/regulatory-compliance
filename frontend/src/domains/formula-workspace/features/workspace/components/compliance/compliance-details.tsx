"use client"

import { useState, useMemo } from "react"
import {
    CheckCircle2,
    XCircle,
    AlertTriangle,
    HelpCircle,
    Search,
    ExternalLink,
    Filter,
    ChevronDown,
    ChevronRight,
    Eye,
    FileWarning,
    FlaskConical,
    Globe,
    Scale,
    ShieldAlert,
    Info,
    AlertOctagon,
    Lightbulb,
    ArrowRight,
    Copy,
    Clipboard,
} from "lucide-react"
import type {
    BlacklistComplianceResult,
    Blacklist,
    BlacklistRuleResult,
    BlacklistRule,
    BlacklistRuleCategory,
} from "../../../../types"
import { cn } from "@/shared/lib/utils"
import { Input } from "@/shared/ui/input"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from "@/shared/ui/card"
import {
    Collapsible,
    CollapsibleContent,
    CollapsibleTrigger,
} from "@/shared/ui/collapsible"
import {
    Tooltip,
    TooltipContent,
    TooltipProvider,
    TooltipTrigger,
} from "@/shared/ui/tooltip"
import {
    Select,
    SelectContent,
    SelectItem,
    SelectTrigger,
    SelectValue,
} from "@/shared/ui/select"

interface ComplianceDetailsProps {
    result: BlacklistComplianceResult
    blacklist: Blacklist
}

const CATEGORY_CONFIG: Record<BlacklistRuleCategory, {
    label: string
    icon: typeof FlaskConical
    color: string
}> = {
    substance: {
        label: "Substance",
        icon: FlaskConical,
        color: "blue",
    },
    impurity: {
        label: "Impurity",
        icon: ShieldAlert,
        color: "purple",
    },
    raw_material_warning: {
        label: "RM Warning",
        icon: FileWarning,
        color: "amber",
    },
    origin: {
        label: "Origin",
        icon: Globe,
        color: "teal",
    },
    regulatory: {
        label: "Regulatory",
        icon: Scale,
        color: "rose",
    },
}

type StatusFilter = "all" | "fail" | "incomplete" | "pass"
type CategoryFilter = "all" | BlacklistRuleCategory

export function ComplianceDetails({ result, blacklist }: ComplianceDetailsProps) {
    const [searchTerm, setSearchTerm] = useState("")
    const [statusFilter, setStatusFilter] = useState<StatusFilter>("all")
    const [categoryFilter, setCategoryFilter] = useState<CategoryFilter>("all")
    const [expandedRules, setExpandedRules] = useState<Set<string>>(new Set())

    // Merge result with rule definition
    const detailedRules = useMemo(() => {
        return result.rules.map((r: BlacklistRuleResult) => {
            const ruleDef = blacklist.rules.find((def: BlacklistRule) => def.id === r.ruleId)
            return {
                ...r,
                name: ruleDef?.name || "Unknown Rule",
                category: r.category || ruleDef?.category || "regulatory",
                description: ruleDef?.description || "",
                severity: r.severity || ruleDef?.severity || "error",
                forbiddenInci: ruleDef?.forbiddenInci || [],
                maxConcentration: ruleDef?.maxConcentration,
                requiredOrigin: ruleDef?.requiredOrigin,
            }
        })
    }, [result.rules, blacklist.rules])

    // Filter rules
    const filteredRules = useMemo(() => {
        return detailedRules.filter((rule) => {
            const matchesSearch =
                rule.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
                rule.description.toLowerCase().includes(searchTerm.toLowerCase()) ||
                rule.message.toLowerCase().includes(searchTerm.toLowerCase())

            const matchesStatus =
                statusFilter === "all" ||
                (statusFilter === "fail" && rule.status === "fail") ||
                (statusFilter === "incomplete" && rule.status === "incomplete") ||
                (statusFilter === "pass" && rule.status === "pass")

            const matchesCategory =
                categoryFilter === "all" || rule.category === categoryFilter

            return matchesSearch && matchesStatus && matchesCategory
        })
    }, [detailedRules, searchTerm, statusFilter, categoryFilter])

    // Count by status for filter badges
    const statusCounts = useMemo(() => ({
        all: detailedRules.length,
        fail: detailedRules.filter(r => r.status === "fail").length,
        incomplete: detailedRules.filter(r => r.status === "incomplete").length,
        pass: detailedRules.filter(r => r.status === "pass").length,
    }), [detailedRules])

    const toggleRule = (ruleId: string) => {
        setExpandedRules(prev => {
            const next = new Set(prev)
            if (next.has(ruleId)) {
                next.delete(ruleId)
            } else {
                next.add(ruleId)
            }
            return next
        })
    }

    const expandAll = () => {
        setExpandedRules(new Set(filteredRules.map(r => r.ruleId)))
    }

    const collapseAll = () => {
        setExpandedRules(new Set())
    }

    return (
        <TooltipProvider>
            <div className="space-y-6 animate-in fade-in slide-in-from-bottom-4 duration-500">
                {/* Filters Section */}
                <Card>
                    <CardContent className="pt-4 pb-3">
                        <div className="flex flex-col lg:flex-row gap-4">
                            {/* Search */}
                            <div className="relative flex-1">
                                <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                                <Input
                                    placeholder="Search rules, descriptions, or messages..."
                                    value={searchTerm}
                                    onChange={(e) => setSearchTerm(e.target.value)}
                                    className="pl-10"
                                />
                            </div>

                            {/* Status Filter */}
                            <div className="flex items-center gap-2 flex-wrap">
                                <span className="text-sm text-muted-foreground">Status:</span>
                                <div className="flex gap-1">
                                    <FilterButton
                                        active={statusFilter === "all"}
                                        onClick={() => setStatusFilter("all")}
                                        count={statusCounts.all}
                                    >
                                        All
                                    </FilterButton>
                                    <FilterButton
                                        active={statusFilter === "fail"}
                                        onClick={() => setStatusFilter("fail")}
                                        count={statusCounts.fail}
                                        variant="destructive"
                                    >
                                        Failed
                                    </FilterButton>
                                    <FilterButton
                                        active={statusFilter === "incomplete"}
                                        onClick={() => setStatusFilter("incomplete")}
                                        count={statusCounts.incomplete}
                                        variant="warning"
                                    >
                                        Incomplete
                                    </FilterButton>
                                    <FilterButton
                                        active={statusFilter === "pass"}
                                        onClick={() => setStatusFilter("pass")}
                                        count={statusCounts.pass}
                                        variant="success"
                                    >
                                        Passed
                                    </FilterButton>
                                </div>
                            </div>

                            {/* Category Filter */}
                            <Select value={categoryFilter} onValueChange={(v) => setCategoryFilter(v as CategoryFilter)}>
                                <SelectTrigger className="w-[180px]">
                                    <SelectValue placeholder="All Categories" />
                                </SelectTrigger>
                                <SelectContent>
                                    <SelectItem value="all">All Categories</SelectItem>
                                    <SelectItem value="substance">Substances</SelectItem>
                                    <SelectItem value="regulatory">Regulatory</SelectItem>
                                    <SelectItem value="origin">Origin & Ethics</SelectItem>
                                    <SelectItem value="impurity">Impurities</SelectItem>
                                    <SelectItem value="raw_material_warning">RM Warnings</SelectItem>
                                </SelectContent>
                            </Select>
                        </div>

                        {/* Expand/Collapse controls */}
                        <div className="flex items-center justify-between mt-4 pt-3 border-t">
                            <span className="text-sm text-muted-foreground">
                                Showing {filteredRules.length} of {detailedRules.length} rules
                            </span>
                            <div className="flex gap-2">
                                <Button variant="ghost" size="sm" onClick={expandAll}>
                                    <ChevronDown className="h-4 w-4 mr-1" />
                                    Expand All
                                </Button>
                                <Button variant="ghost" size="sm" onClick={collapseAll}>
                                    <ChevronRight className="h-4 w-4 mr-1" />
                                    Collapse All
                                </Button>
                            </div>
                        </div>
                    </CardContent>
                </Card>

                {/* Rules List */}
                <div className="space-y-3">
                    {filteredRules.length === 0 ? (
                        <Card className="border-dashed">
                            <CardContent className="py-12 text-center">
                                <Search className="h-12 w-12 mx-auto text-muted-foreground/50 mb-4" />
                                <h4 className="text-lg font-medium">No Rules Found</h4>
                                <p className="text-muted-foreground mt-1">
                                    No rules match your current filters. Try adjusting your search or filters.
                                </p>
                            </CardContent>
                        </Card>
                    ) : (
                        filteredRules.map((rule) => (
                            <RuleCard
                                key={rule.ruleId}
                                rule={rule}
                                expanded={expandedRules.has(rule.ruleId)}
                                onToggle={() => toggleRule(rule.ruleId)}
                            />
                        ))
                    )}
                </div>

                {/* Legend */}
                <Card className="bg-muted/30">
                    <CardContent className="pt-4 pb-3">
                        <div className="flex flex-wrap items-center gap-6 text-sm">
                            <span className="font-medium text-muted-foreground">Legend:</span>
                            <div className="flex items-center gap-2">
                                <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                                <span>Compliant</span>
                            </div>
                            <div className="flex items-center gap-2">
                                <XCircle className="h-4 w-4 text-red-500" />
                                <span>Non-Compliant</span>
                            </div>
                            <div className="flex items-center gap-2">
                                <HelpCircle className="h-4 w-4 text-amber-500" />
                                <span>Not Verifiable (Missing Data)</span>
                            </div>
                        </div>
                    </CardContent>
                </Card>
            </div>
        </TooltipProvider>
    )
}

function FilterButton({
    active,
    onClick,
    count,
    variant,
    children,
}: {
    active: boolean
    onClick: () => void
    count: number
    variant?: "destructive" | "warning" | "success"
    children: React.ReactNode
}) {
    const variantClasses = {
        destructive: active
            ? "bg-red-100 text-red-700 border-red-300 hover:bg-red-200"
            : "hover:bg-red-50 hover:text-red-600 hover:border-red-200",
        warning: active
            ? "bg-amber-100 text-amber-700 border-amber-300 hover:bg-amber-200"
            : "hover:bg-amber-50 hover:text-amber-600 hover:border-amber-200",
        success: active
            ? "bg-emerald-100 text-emerald-700 border-emerald-300 hover:bg-emerald-200"
            : "hover:bg-emerald-50 hover:text-emerald-600 hover:border-emerald-200",
    }

    return (
        <Button
            variant="outline"
            size="sm"
            onClick={onClick}
            className={cn(
                "gap-1.5 transition-colors",
                active && !variant && "bg-primary text-primary-foreground hover:bg-primary/90",
                variant && variantClasses[variant]
            )}
        >
            {children}
            <Badge
                variant="secondary"
                className={cn(
                    "h-5 px-1.5 text-xs",
                    active && !variant && "bg-primary-foreground/20 text-primary-foreground"
                )}
            >
                {count}
            </Badge>
        </Button>
    )
}

interface RuleCardProps {
    rule: BlacklistRuleResult & {
        name: string
        category: BlacklistRuleCategory
        description: string
        severity: "error" | "warning" | "info"
        forbiddenInci: string[]
        maxConcentration?: { inciName: string; max: number }
        requiredOrigin?: string
    }
    expanded: boolean
    onToggle: () => void
}

function RuleCard({ rule, expanded, onToggle }: RuleCardProps) {
    const categoryConfig = CATEGORY_CONFIG[rule.category as BlacklistRuleCategory] || CATEGORY_CONFIG.regulatory
    const CategoryIcon = categoryConfig.icon

    const statusConfig = {
        pass: {
            icon: CheckCircle2,
            color: "text-emerald-500",
            bgColor: "bg-emerald-50 dark:bg-emerald-950/30",
            borderColor: "border-l-emerald-500",
            label: "Compliant",
        },
        fail: {
            icon: XCircle,
            color: "text-red-500",
            bgColor: "bg-red-50 dark:bg-red-950/30",
            borderColor: "border-l-red-500",
            label: "Non-Compliant",
        },
        incomplete: {
            icon: HelpCircle,
            color: "text-amber-500",
            bgColor: "bg-amber-50 dark:bg-amber-950/30",
            borderColor: "border-l-amber-500",
            label: "Not Verifiable",
        },
    }

    const config = statusConfig[rule.status]
    const StatusIcon = config.icon

    const severityBadge = {
        error: <Badge variant="destructive" className="text-xs">Critical</Badge>,
        warning: <Badge className="bg-amber-100 text-amber-700 hover:bg-amber-100 text-xs">Warning</Badge>,
        info: <Badge variant="secondary" className="text-xs">Info</Badge>,
    }

    return (
        <Collapsible open={expanded} onOpenChange={onToggle}>
            <Card className={cn(
                "border-l-4 transition-all hover:shadow-md",
                config.borderColor
            )}>
                <CollapsibleTrigger asChild>
                    <CardHeader className="cursor-pointer hover:bg-muted/30 transition-colors py-4">
                        <div className="flex items-center gap-4">
                            {/* Status Icon */}
                            <div className={cn("p-2 rounded-lg", config.bgColor)}>
                                <StatusIcon className={cn("h-5 w-5", config.color)} />
                            </div>

                            {/* Rule Info */}
                            <div className="flex-1 min-w-0">
                                <div className="flex items-center gap-2 flex-wrap">
                                    <CardTitle className="text-base font-medium">
                                        {rule.name}
                                    </CardTitle>
                                    <Badge variant="outline" className="text-xs capitalize gap-1">
                                        <CategoryIcon className="h-3 w-3" />
                                        {categoryConfig.label}
                                    </Badge>
                                    {severityBadge[rule.severity]}
                                </div>
                                <CardDescription className="mt-1 line-clamp-1">
                                    {rule.message}
                                </CardDescription>
                            </div>

                            {/* Expand indicator */}
                            <div className="flex items-center gap-2">
                                {rule.status === "fail" && rule.failingItems && rule.failingItems.length > 0 && (
                                    <Badge variant="destructive" className="text-xs">
                                        {rule.failingItems.length} item{rule.failingItems.length !== 1 ? 's' : ''}
                                    </Badge>
                                )}
                                {rule.missingData && (
                                    <Badge className="bg-amber-100 text-amber-700 hover:bg-amber-100 text-xs gap-1">
                                        <AlertTriangle className="h-3 w-3" />
                                        Missing Data
                                    </Badge>
                                )}
                                <ChevronDown className={cn(
                                    "h-5 w-5 text-muted-foreground transition-transform",
                                    expanded && "rotate-180"
                                )} />
                            </div>
                        </div>
                    </CardHeader>
                </CollapsibleTrigger>

                <CollapsibleContent>
                    <CardContent className="pt-0 pb-4 space-y-4">
                        {/* Divider */}
                        <div className="border-t" />

                        {/* Rule Definition */}
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                            <div className="space-y-3">
                                <h4 className="text-sm font-medium flex items-center gap-2">
                                    <Info className="h-4 w-4 text-muted-foreground" />
                                    Rule Definition
                                </h4>
                                <p className="text-sm text-muted-foreground">
                                    {rule.description}
                                </p>

                                {/* Show rule criteria */}
                                {rule.forbiddenInci && rule.forbiddenInci.length > 0 && (
                                    <div className="space-y-1">
                                        <span className="text-xs font-medium text-muted-foreground uppercase tracking-wide">
                                            Forbidden INCI:
                                        </span>
                                        <div className="flex flex-wrap gap-1">
                                            {rule.forbiddenInci.slice(0, 5).map((inci) => (
                                                <Badge key={inci} variant="outline" className="text-xs font-mono">
                                                    {inci}
                                                </Badge>
                                            ))}
                                            {rule.forbiddenInci.length > 5 && (
                                                <Badge variant="secondary" className="text-xs">
                                                    +{rule.forbiddenInci.length - 5} more
                                                </Badge>
                                            )}
                                        </div>
                                    </div>
                                )}

                                {rule.maxConcentration && (
                                    <div className="space-y-1">
                                        <span className="text-xs font-medium text-muted-foreground uppercase tracking-wide">
                                            Max Concentration:
                                        </span>
                                        <p className="text-sm">
                                            <span className="font-mono">{rule.maxConcentration.inciName}</span>
                                            {" "}≤ <span className="font-semibold">{rule.maxConcentration.max}%</span>
                                        </p>
                                    </div>
                                )}

                                {rule.requiredOrigin && (
                                    <div className="space-y-1">
                                        <span className="text-xs font-medium text-muted-foreground uppercase tracking-wide">
                                            Required Certification:
                                        </span>
                                        <Badge variant="outline" className="text-xs">
                                            {rule.requiredOrigin}
                                        </Badge>
                                    </div>
                                )}
                            </div>

                            {/* Result Details */}
                            <div className="space-y-3">
                                <h4 className="text-sm font-medium flex items-center gap-2">
                                    {rule.status === "fail" && <AlertOctagon className="h-4 w-4 text-red-500" />}
                                    {rule.status === "incomplete" && <AlertTriangle className="h-4 w-4 text-amber-500" />}
                                    {rule.status === "pass" && <CheckCircle2 className="h-4 w-4 text-emerald-500" />}
                                    Result Details
                                </h4>

                                <div className={cn(
                                    "p-3 rounded-lg border",
                                    config.bgColor,
                                    rule.status === "fail" && "border-red-200 dark:border-red-800",
                                    rule.status === "incomplete" && "border-amber-200 dark:border-amber-800",
                                    rule.status === "pass" && "border-emerald-200 dark:border-emerald-800"
                                )}>
                                    <p className={cn(
                                        "text-sm font-medium",
                                        rule.status === "fail" && "text-red-700 dark:text-red-400",
                                        rule.status === "incomplete" && "text-amber-700 dark:text-amber-400",
                                        rule.status === "pass" && "text-emerald-700 dark:text-emerald-400"
                                    )}>
                                        {rule.message}
                                    </p>

                                    {/* Concentration violation details */}
                                    {rule.currentValue !== undefined && rule.maxAllowed !== undefined && (
                                        <div className="mt-2 text-sm">
                                            <span className="text-muted-foreground">Current: </span>
                                            <span className="font-mono font-semibold text-red-600">{rule.currentValue.toFixed(2)}%</span>
                                            <span className="text-muted-foreground"> / Max: </span>
                                            <span className="font-mono">{rule.maxAllowed}%</span>
                                            <span className="text-muted-foreground"> (exceeds by </span>
                                            <span className="font-mono text-red-600">{(rule.currentValue - rule.maxAllowed).toFixed(2)}%</span>
                                            <span className="text-muted-foreground">)</span>
                                        </div>
                                    )}
                                </div>

                                {/* Failing items */}
                                {rule.failingItems && rule.failingItems.length > 0 && (
                                    <div className="space-y-2">
                                        <span className="text-xs font-medium text-muted-foreground uppercase tracking-wide">
                                            Affected Ingredients:
                                        </span>
                                        <div className="flex flex-wrap gap-1">
                                            {rule.failingItems.map((item) => (
                                                <Badge
                                                    key={item}
                                                    variant="destructive"
                                                    className="text-xs font-mono"
                                                >
                                                    {item}
                                                </Badge>
                                            ))}
                                        </div>
                                    </div>
                                )}

                                {/* Actions */}
                                {(rule.status === "fail" || rule.missingData) && (
                                    <div className="pt-2 flex gap-2">
                                        {rule.missingData && (
                                            <Button size="sm" variant="outline" className="gap-1.5 text-amber-600 border-amber-200 hover:bg-amber-50">
                                                <ExternalLink className="h-3.5 w-3.5" />
                                                Complete Data
                                            </Button>
                                        )}
                                        {rule.status === "fail" && rule.affectedItemIds && (
                                            <Button size="sm" variant="outline" className="gap-1.5 text-red-600 border-red-200 hover:bg-red-50">
                                                <Eye className="h-3.5 w-3.5" />
                                                View in Formula
                                            </Button>
                                        )}
                                    </div>
                                )}
                            </div>
                        </div>

                        {/* Recommendation (for failures) */}
                        {rule.status === "fail" && (
                            <div className="p-3 bg-blue-50 dark:bg-blue-950/30 rounded-lg border border-blue-200 dark:border-blue-800">
                                <div className="flex items-start gap-2">
                                    <Lightbulb className="h-4 w-4 text-blue-500 mt-0.5 flex-shrink-0" />
                                    <div>
                                        <p className="text-sm font-medium text-blue-700 dark:text-blue-400">
                                            Recommendation
                                        </p>
                                        <p className="text-sm text-blue-600/80 dark:text-blue-400/80 mt-1">
                                            {rule.maxConcentration
                                                ? `Reduce ${rule.maxConcentration.inciName} concentration to ${rule.maxConcentration.max}% or below, or consider alternative ingredients.`
                                                : rule.forbiddenInci && rule.forbiddenInci.length > 0
                                                    ? "Remove or replace the forbidden ingredients with compliant alternatives. Check the Alternative Raw Materials feature for suggestions."
                                                    : "Review the rule requirements and update the formula accordingly."
                                            }
                                        </p>
                                    </div>
                                </div>
                            </div>
                        )}
                    </CardContent>
                </CollapsibleContent>
            </Card>
        </Collapsible>
    )
}
