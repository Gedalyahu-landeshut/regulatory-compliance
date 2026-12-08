"use client"

import { useMemo, useState, useEffect, useCallback } from "react"
import { useWorkspace } from "../../../../contexts/workspace-context"
import { MOCK_BLACKLISTS } from "../../../../lib/mock-data"
import { calculateBlacklistCompliance, generateComplianceReport } from "../../../../lib/compliance-service"
import { ComplianceSummary } from "../compliance/compliance-summary"
import { ComplianceDetails } from "../compliance/compliance-details"
import type { BlacklistComplianceResult, Blacklist } from "../../../../types"
import {
    Select,
    SelectContent,
    SelectItem,
    SelectTrigger,
    SelectValue,
    SelectGroup,
    SelectLabel,
    SelectSeparator,
} from "@/shared/ui/select"
import { Button } from "@/shared/ui/button"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { Badge } from "@/shared/ui/badge"
import { Card, CardContent } from "@/shared/ui/card"
import {
    Dialog,
    DialogContent,
    DialogDescription,
    DialogHeader,
    DialogTitle,
    DialogFooter,
} from "@/shared/ui/dialog"
import {
    ShieldCheck,
    Download,
    RefreshCw,
    FileCheck,
    Clock,
    Globe,
    Building2,
    Leaf,
    Factory,
    FileText,
    CheckCircle2,
    XCircle,
    AlertTriangle,
    Printer,
    Calendar,
    BarChart3,
    List,
} from "lucide-react"

// Group blacklists by category
// Group blacklists by category
const BLACKLIST_GROUPS = {
    blacklists: {
        label: "Blacklists",
        icon: ShieldCheck,
        ids: ["bl-clarins", "bl-coty", "bl-lvmh-cosmetic", "bl-lvmh-parfums"],
    },
}

const CATEGORY_DISPLAY_NAMES: Record<string, string> = {
    substance: "Substance-based rules",
    impurity: "Impurities-Based Rule",
    raw_material_warning: "Raw Material Warning-Based Rules",
    origin: "Origin-Based Rules",
    regulatory: "Regulatory Restriction Rules",
}

export function ComplianceMainTab() {
    const {
        state: { selectedBlacklistId, trial },
        selectBlacklist,
    } = useWorkspace()

    const [isCalculating, setIsCalculating] = useState(false)
    const [result, setResult] = useState<BlacklistComplianceResult | null>(null)
    const [activeTab, setActiveTab] = useState<"summary" | "details">("summary")
    const [showExportDialog, setShowExportDialog] = useState(false)
    const [isExporting, setIsExporting] = useState(false)

    // Memoize the selected blacklist object
    const selectedBlacklist = useMemo(
        () => MOCK_BLACKLISTS.find((bl) => bl.id === selectedBlacklistId),
        [selectedBlacklistId]
    )

    // Calculate compliance when trial or blacklist changes
    useEffect(() => {
        if (selectedBlacklist && trial) {
            // Simulate calculation delay for realism
            const timer = setTimeout(() => {
                setIsCalculating(true)
            }, 0)
            const timer2 = setTimeout(() => {
                const res = calculateBlacklistCompliance(trial, selectedBlacklist)
                setResult(res)
                setIsCalculating(false)
            }, 600)
            return () => {
                clearTimeout(timer)
                clearTimeout(timer2)
            }
        } else if (!selectedBlacklist) {
            const timer = setTimeout(() => {
                setResult(null)
            }, 0)
            return () => clearTimeout(timer)
        }
    }, [selectedBlacklist, trial])

    // Refresh compliance check
    const handleRefresh = useCallback(() => {
        if (selectedBlacklist && trial) {
            setIsCalculating(true)
            setTimeout(() => {
                const res = calculateBlacklistCompliance(trial, selectedBlacklist)
                setResult(res)
                setIsCalculating(false)
            }, 600)
        }
    }, [selectedBlacklist, trial])

    // Export to PDF
    const handleExport = useCallback(async () => {
        if (!result || !selectedBlacklist || !trial) return

        setIsExporting(true)

        // Generate report data
        const report = generateComplianceReport(trial, selectedBlacklist, result)

        // Simulate export delay
        await new Promise(resolve => setTimeout(resolve, 1500))

        // Create PDF content (in real app, use jsPDF or similar)
        const pdfContent = generatePDFContent(report)

        // Download the file
        const blob = new Blob([pdfContent], { type: 'text/html' })
        const url = URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = `compliance-report-${selectedBlacklist.name.replace(/\s+/g, '-').toLowerCase()}-${new Date().toISOString().split('T')[0]}.html`
        document.body.appendChild(a)
        a.click()
        document.body.removeChild(a)
        URL.revokeObjectURL(url)

        setIsExporting(false)
        setShowExportDialog(false)
    }, [result, selectedBlacklist, trial])

    // Get blacklist by group for the selector
    const getBlacklistsByGroup = (groupId: keyof typeof BLACKLIST_GROUPS) => {
        return MOCK_BLACKLISTS.filter(bl => BLACKLIST_GROUPS[groupId].ids.includes(bl.id))
    }

    return (
        <div className="flex flex-col h-full bg-muted/10 animate-in fade-in duration-500">
            {/* Header Section */}
            <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-4 px-8 py-6 bg-background border-b">
                <div className="flex items-center gap-4">
                    <div className="p-3 bg-primary/10 rounded-xl">
                        <ShieldCheck className="h-8 w-8 text-primary" />
                    </div>
                    <div>
                        <h2 className="text-2xl font-bold tracking-tight">Compliance 360°</h2>
                        <p className="text-muted-foreground">
                            Comprehensive regulatory analysis and blacklist screening
                        </p>
                    </div>
                </div>

                <div className="flex flex-col sm:flex-row items-start sm:items-center gap-3">
                    {/* Blacklist Selector */}
                    <div className="flex items-center gap-2 bg-muted/50 p-1 rounded-lg border w-full sm:w-auto">
                        <FileCheck className="h-4 w-4 text-muted-foreground ml-2" />
                        <Select
                            value={selectedBlacklistId || ""}
                            onValueChange={selectBlacklist}
                        >
                            <SelectTrigger className="w-full sm:w-[320px] border-0 bg-transparent shadow-none focus:ring-0">
                                <SelectValue placeholder="Select a compliance standard..." />
                            </SelectTrigger>
                            <SelectContent className="max-h-[400px]">
                                {Object.entries(BLACKLIST_GROUPS).map(([groupKey, group]) => {
                                    const Icon = group.icon
                                    const blacklists = getBlacklistsByGroup(groupKey as keyof typeof BLACKLIST_GROUPS)
                                    if (blacklists.length === 0) return null

                                    return (
                                        <SelectGroup key={groupKey}>
                                            <SelectLabel className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wide text-muted-foreground">
                                                <Icon className="h-3.5 w-3.5" />
                                                {group.label}
                                            </SelectLabel>
                                            {blacklists.map((bl) => (
                                                <SelectItem key={bl.id} value={bl.id} className="pl-6">
                                                    <div className="flex items-center gap-2">
                                                        <span className="font-medium">{bl.name}</span>
                                                        {bl.version && (
                                                            <Badge variant="outline" className="text-[10px] px-1.5 py-0">
                                                                {bl.version}
                                                            </Badge>
                                                        )}
                                                    </div>
                                                </SelectItem>
                                            ))}
                                            <SelectSeparator />
                                        </SelectGroup>
                                    )
                                })}
                            </SelectContent>
                        </Select>
                    </div>

                    {/* Action Buttons */}
                    <div className="flex items-center gap-2">
                        <Button
                            variant="outline"
                            size="icon"
                            onClick={handleRefresh}
                            disabled={!selectedBlacklist || isCalculating}
                            title="Refresh compliance check"
                        >
                            <RefreshCw className={`h-4 w-4 ${isCalculating ? 'animate-spin' : ''}`} />
                        </Button>
                        <Button
                            variant="outline"
                            className="gap-2"
                            disabled={!result}
                            onClick={() => setShowExportDialog(true)}
                        >
                            <Download className="h-4 w-4" />
                            Export Report
                        </Button>
                    </div>
                </div>
            </div>

            {/* Blacklist Info Banner */}
            {selectedBlacklist && !isCalculating && (
                <div className="px-8 py-3 bg-muted/30 border-b">
                    <div className="flex flex-wrap items-center gap-4 text-sm">

                        <div className="flex items-center gap-2">
                            <FileText className="h-4 w-4 text-muted-foreground" />
                            <span className="text-muted-foreground">Version:</span>
                            <span className="font-medium">{selectedBlacklist.version || 'N/A'}</span>
                        </div>
                        <div className="flex items-center gap-2">
                            <Clock className="h-4 w-4 text-muted-foreground" />
                            <span className="text-muted-foreground">Last Updated:</span>
                            <span className="font-medium">{selectedBlacklist.lastUpdated || 'N/A'}</span>
                        </div>
                        <div className="flex items-center gap-2">
                            <List className="h-4 w-4 text-muted-foreground" />
                            <span className="text-muted-foreground">Rules:</span>
                            <span className="font-medium">{selectedBlacklist.rules.length}</span>
                        </div>
                        {result && (
                            <>
                                <div className="h-4 w-px bg-border" />
                                <div className="flex items-center gap-2">
                                    {result.overallStatus === 'pass' && (
                                        <Badge className="bg-emerald-500 hover:bg-emerald-600 gap-1">
                                            <CheckCircle2 className="h-3 w-3" />
                                            Compliant
                                        </Badge>
                                    )}
                                    {result.overallStatus === 'warning' && (
                                        <Badge className="bg-amber-500 hover:bg-amber-600 gap-1">
                                            <AlertTriangle className="h-3 w-3" />
                                            Incomplete Data
                                        </Badge>
                                    )}
                                    {result.overallStatus === 'fail' && (
                                        <Badge variant="destructive" className="gap-1">
                                            <XCircle className="h-3 w-3" />
                                            Non-Compliant
                                        </Badge>
                                    )}
                                </div>
                            </>
                        )}
                    </div>
                </div>
            )}

            {/* Content Section */}
            <div className="flex-1 overflow-y-auto p-8">
                {!selectedBlacklistId ? (
                    <div className="h-full flex flex-col items-center justify-center text-center space-y-6">
                        <div className="p-6 bg-muted rounded-full animate-pulse">
                            <ShieldCheck className="h-16 w-16 text-muted-foreground/50" />
                        </div>
                        <div className="space-y-2 max-w-md">
                            <h3 className="text-xl font-semibold">Ready to Analyze</h3>
                            <p className="text-muted-foreground">
                                Select a regulatory standard or blacklist from the dropdown above to begin the 360° compliance analysis of your formula.
                            </p>
                        </div>
                        <div className="grid grid-cols-2 md:grid-cols-4 gap-3 mt-4">
                            {Object.entries(BLACKLIST_GROUPS).slice(0, 4).map(([key, group]) => {
                                const Icon = group.icon
                                const count = getBlacklistsByGroup(key as keyof typeof BLACKLIST_GROUPS).length
                                return (
                                    <Card key={key} className="hover:shadow-md transition-shadow cursor-pointer" onClick={() => {
                                        const firstBlacklist = getBlacklistsByGroup(key as keyof typeof BLACKLIST_GROUPS)[0]
                                        if (firstBlacklist) selectBlacklist(firstBlacklist.id)
                                    }}>
                                        <CardContent className="pt-4 pb-3 text-center">
                                            <Icon className="h-6 w-6 mx-auto text-muted-foreground mb-2" />
                                            <p className="text-xs font-medium">{group.label}</p>
                                            <p className="text-xs text-muted-foreground">{count} standards</p>
                                        </CardContent>
                                    </Card>
                                )
                            })}
                        </div>
                    </div>
                ) : isCalculating ? (
                    <div className="h-full flex flex-col items-center justify-center space-y-4">
                        <RefreshCw className="h-10 w-10 animate-spin text-primary" />
                        <p className="text-lg font-medium text-muted-foreground">Analyzing formula composition...</p>
                        <p className="text-sm text-muted-foreground">Checking against {selectedBlacklist?.rules.length} rules</p>
                    </div>
                ) : result && selectedBlacklist ? (
                    <div className="max-w-7xl mx-auto space-y-6">
                        <Tabs value={activeTab} onValueChange={(v) => setActiveTab(v as "summary" | "details")} className="w-full">
                            <div className="flex items-center justify-between mb-6">
                                <TabsList className="grid w-[400px] grid-cols-2">
                                    <TabsTrigger value="summary" className="gap-2">
                                        <BarChart3 className="h-4 w-4" />
                                        Executive Summary
                                    </TabsTrigger>
                                    <TabsTrigger value="details" className="gap-2">
                                        <List className="h-4 w-4" />
                                        Expert Analysis
                                    </TabsTrigger>
                                </TabsList>

                                {/* Quick Stats */}
                                <div className="hidden lg:flex items-center gap-4 text-sm">
                                    <div className="flex items-center gap-1.5">
                                        <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                                        <span className="font-medium">{result.rules.filter(r => r.status === 'pass').length}</span>
                                        <span className="text-muted-foreground">passed</span>
                                    </div>
                                    <div className="flex items-center gap-1.5">
                                        <XCircle className="h-4 w-4 text-red-500" />
                                        <span className="font-medium">{result.rules.filter(r => r.status === 'fail').length}</span>
                                        <span className="text-muted-foreground">failed</span>
                                    </div>
                                    <div className="flex items-center gap-1.5">
                                        <AlertTriangle className="h-4 w-4 text-amber-500" />
                                        <span className="font-medium">{result.rules.filter(r => r.status === 'incomplete').length}</span>
                                        <span className="text-muted-foreground">incomplete</span>
                                    </div>
                                </div>
                            </div>

                            <TabsContent value="summary" className="mt-0 focus-visible:ring-0">
                                <ComplianceSummary result={result} blacklist={selectedBlacklist} />
                            </TabsContent>

                            <TabsContent value="details" className="mt-0 focus-visible:ring-0">
                                <ComplianceDetails result={result} blacklist={selectedBlacklist} />
                            </TabsContent>
                        </Tabs>
                    </div>
                ) : null}
            </div>

            {/* Export Dialog */}
            <Dialog open={showExportDialog} onOpenChange={setShowExportDialog}>
                <DialogContent>
                    <DialogHeader>
                        <DialogTitle className="flex items-center gap-2">
                            <FileText className="h-5 w-5" />
                            Export Compliance Report
                        </DialogTitle>
                        <DialogDescription>
                            Generate a downloadable compliance report with all analysis results.
                        </DialogDescription>
                    </DialogHeader>

                    <div className="space-y-4 py-4">
                        {selectedBlacklist && result && trial && (
                            <div className="space-y-3">
                                <div className="p-4 bg-muted/50 rounded-lg space-y-2">
                                    <div className="flex justify-between text-sm">
                                        <span className="text-muted-foreground">Formula:</span>
                                        <span className="font-medium">{trial.name}</span>
                                    </div>
                                    <div className="flex justify-between text-sm">
                                        <span className="text-muted-foreground">Standard:</span>
                                        <span className="font-medium">{selectedBlacklist.name}</span>
                                    </div>
                                    <div className="flex justify-between text-sm">
                                        <span className="text-muted-foreground">Compliance Score:</span>
                                        <span className="font-medium">{result.score}%</span>
                                    </div>
                                    <div className="flex justify-between text-sm">
                                        <span className="text-muted-foreground">Export Date:</span>
                                        <span className="font-medium flex items-center gap-1">
                                            <Calendar className="h-3.5 w-3.5" />
                                            {new Date().toLocaleDateString('en-US', {
                                                year: 'numeric',
                                                month: 'long',
                                                day: 'numeric',
                                            })}
                                        </span>
                                    </div>
                                </div>

                                <div className="text-sm text-muted-foreground">
                                    The report will include:
                                    <ul className="list-disc list-inside mt-2 space-y-1">
                                        <li>Executive summary with compliance score</li>
                                        <li>Category-by-category breakdown</li>
                                        <li>Detailed rule analysis</li>
                                        <li>List of failed and incomplete checks</li>
                                        <li>Recommendations for non-compliant items</li>
                                    </ul>
                                </div>
                            </div>
                        )}
                    </div>

                    <DialogFooter>
                        <Button variant="outline" onClick={() => setShowExportDialog(false)}>
                            Cancel
                        </Button>
                        <Button onClick={handleExport} disabled={isExporting} className="gap-2">
                            {isExporting ? (
                                <>
                                    <RefreshCw className="h-4 w-4 animate-spin" />
                                    Generating...
                                </>
                            ) : (
                                <>
                                    <Download className="h-4 w-4" />
                                    Download Report
                                </>
                            )}
                        </Button>
                    </DialogFooter>
                </DialogContent>
            </Dialog>
        </div>
    )
}

// Generate HTML content for the PDF report
function generatePDFContent(report: ReturnType<typeof generateComplianceReport>): string {
    const statusColor = {
        pass: '#10b981',
        fail: '#ef4444',
        warning: '#f59e0b',
    }

    const statusLabel = {
        pass: 'COMPLIANT',
        fail: 'NON-COMPLIANT',
        warning: 'INCOMPLETE DATA',
    }

    return `
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Compliance Report - ${report.blacklist.name}</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; color: #1f2937; line-height: 1.5; padding: 40px; max-width: 900px; margin: 0 auto; }
        .header { border-bottom: 2px solid #e5e7eb; padding-bottom: 24px; margin-bottom: 32px; }
        .header h1 { font-size: 28px; font-weight: 700; color: #111827; margin-bottom: 8px; }
        .header .subtitle { color: #6b7280; font-size: 14px; }
        .meta { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 32px; }
        .meta-item { background: #f9fafb; padding: 16px; border-radius: 8px; }
        .meta-item label { font-size: 12px; color: #6b7280; text-transform: uppercase; letter-spacing: 0.05em; display: block; margin-bottom: 4px; }
        .meta-item value { font-size: 16px; font-weight: 600; color: #111827; }
        .score-section { text-align: center; padding: 40px; background: #f9fafb; border-radius: 12px; margin-bottom: 32px; }
        .score { font-size: 72px; font-weight: 700; color: ${statusColor[report.summary.overallStatus]}; }
        .score-label { font-size: 14px; color: #6b7280; text-transform: uppercase; letter-spacing: 0.1em; }
        .status-badge { display: inline-block; padding: 8px 16px; border-radius: 9999px; font-weight: 600; font-size: 14px; color: white; background: ${statusColor[report.summary.overallStatus]}; margin-top: 16px; }
        .section { margin-bottom: 32px; }
        .section h2 { font-size: 18px; font-weight: 600; margin-bottom: 16px; padding-bottom: 8px; border-bottom: 1px solid #e5e7eb; }
        .stats { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; margin-bottom: 24px; }
        .stat { background: #f9fafb; padding: 16px; border-radius: 8px; text-align: center; }
        .stat-value { font-size: 24px; font-weight: 700; }
        .stat-label { font-size: 12px; color: #6b7280; }
        .stat.pass .stat-value { color: #10b981; }
        .stat.fail .stat-value { color: #ef4444; }
        .stat.incomplete .stat-value { color: #f59e0b; }
        .category { background: #f9fafb; padding: 16px; border-radius: 8px; margin-bottom: 12px; display: flex; justify-content: space-between; align-items: center; }
        .category-name { font-weight: 600; text-transform: capitalize; }
        .category-score { font-weight: 700; }
        .rule { padding: 16px; border: 1px solid #e5e7eb; border-radius: 8px; margin-bottom: 12px; border-left-width: 4px; }
        .rule.fail { border-left-color: #ef4444; background: #fef2f2; }
        .rule.incomplete { border-left-color: #f59e0b; background: #fffbeb; }
        .rule-name { font-weight: 600; margin-bottom: 4px; }
        .rule-message { color: #6b7280; font-size: 14px; }
        .rule-items { margin-top: 8px; }
        .rule-item { display: inline-block; background: #fee2e2; color: #991b1b; padding: 2px 8px; border-radius: 4px; font-size: 12px; margin-right: 4px; margin-bottom: 4px; font-family: monospace; }
        .footer { margin-top: 48px; padding-top: 24px; border-top: 1px solid #e5e7eb; text-align: center; color: #9ca3af; font-size: 12px; }
        @media print { body { padding: 20px; } }
    </style>
</head>
<body>
    <div class="header">
        <h1>Compliance Report</h1>
        <div class="subtitle">Generated on ${report.formattedDate}</div>
    </div>

    <div class="meta">
        <div class="meta-item">
            <label>Formula</label>
            <value>${report.trial.code} - ${report.trial.name}</value>
        </div>
        <div class="meta-item">
            <label>Site</label>
            <value>${report.trial.site}</value>
        </div>
        <div class="meta-item">
            <label>Compliance Standard</label>
            <value>${report.blacklist.name}</value>
        </div>
        <div class="meta-item">
            <label>Standard Version</label>
            <value>${report.blacklist.version} (${report.blacklist.market})</value>
        </div>
    </div>

    <div class="score-section">
        <div class="score">${report.summary.score}%</div>
        <div class="score-label">Compliance Score</div>
        <div class="status-badge">${statusLabel[report.summary.overallStatus]}</div>
    </div>

    <div class="section">
        <h2>Summary Statistics</h2>
        <div class="stats">
            <div class="stat pass">
                <div class="stat-value">${report.summary.passedRules}</div>
                <div class="stat-label">Rules Passed</div>
            </div>
            <div class="stat fail">
                <div class="stat-value">${report.summary.failedRules}</div>
                <div class="stat-label">Rules Failed</div>
            </div>
            <div class="stat incomplete">
                <div class="stat-value">${report.summary.incompleteRules}</div>
                <div class="stat-label">Missing Data</div>
            </div>
        </div>
    </div>

    <div class="section">
        <h2>Category Breakdown</h2>
        ${report.categoryBreakdown.map(cat => `
            <div class="category">
                <span class="category-name">${CATEGORY_DISPLAY_NAMES[cat.category] || cat.category.replace(/_/g, ' ')}</span>
                <span class="category-score" style="color: ${cat.failed > 0 ? '#ef4444' : cat.incomplete > 0 ? '#f59e0b' : '#10b981'}">${cat.score}% (${cat.passed}/${cat.total})</span>
            </div>
        `).join('')}
    </div>

    ${report.failedRules.length > 0 ? `
    <div class="section">
        <h2>Failed Rules (${report.failedRules.length})</h2>
        ${report.failedRules.map(rule => `
            <div class="rule fail">
                <div class="rule-name">${rule.name}</div>
                <div class="rule-message">${rule.message}</div>
                ${rule.failingItems.length > 0 ? `
                    <div class="rule-items">
                        ${rule.failingItems.map(item => `<span class="rule-item">${item}</span>`).join('')}
                    </div>
                ` : ''}
            </div>
        `).join('')}
    </div>
    ` : ''}

    ${report.incompleteRules.length > 0 ? `
    <div class="section">
        <h2>Rules Requiring Data (${report.incompleteRules.length})</h2>
        ${report.incompleteRules.map(rule => `
            <div class="rule incomplete">
                <div class="rule-name">${rule.name}</div>
                <div class="rule-message">${rule.message}</div>
            </div>
        `).join('')}
    </div>
    ` : ''}

    <div class="footer">
        <p>This report was generated by Genericsoft Formula Workspace</p>
        <p>Report ID: ${report.generatedAt}</p>
    </div>
</body>
</html>
`
}
