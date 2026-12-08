import { useState, useEffect, useMemo } from "react"
import type { BlacklistComplianceResult } from "../../../../types"
import { useWorkspace } from "../../../../contexts/workspace-context"
import { MOCK_BLACKLISTS } from "../../../../lib/mock-data"
import { calculateBlacklistCompliance } from "../../../../lib/compliance-service"
import { ComplianceSummary } from "./compliance-summary"
import { ComplianceDetails } from "./compliance-details"
import {
    Dialog,
    DialogContent,
    DialogHeader,
    DialogTitle,
} from "@/shared/ui/dialog"
import {
    Select,
    SelectContent,
    SelectItem,
    SelectTrigger,
    SelectValue,
} from "@/shared/ui/select"
import { Button } from "@/shared/ui/button"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { ShieldCheck, Download, RefreshCw } from "lucide-react"

export function ComplianceModal() {
    const {
        state: { isComplianceModalOpen, selectedBlacklistId, trial },
        closeComplianceModal,
        selectBlacklist,
    } = useWorkspace()

    const [isCalculating, setIsCalculating] = useState(false)
    const [result, setResult] = useState<BlacklistComplianceResult | null>(null)

    // Memoize the selected blacklist object
    const selectedBlacklist = useMemo(
        () => MOCK_BLACKLISTS.find((bl) => bl.id === selectedBlacklistId),
        [selectedBlacklistId]
    )

    // Calculate compliance when trial or blacklist changes
    useEffect(() => {
        if (isComplianceModalOpen && selectedBlacklist && trial) {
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
    }, [isComplianceModalOpen, selectedBlacklist, trial])

    const handleOpenChange = (open: boolean) => {
        if (!open) closeComplianceModal()
    }

    return (
        <Dialog open={isComplianceModalOpen} onOpenChange={handleOpenChange}>
            <DialogContent className="max-w-5xl h-[90vh] flex flex-col p-0 gap-0">
                <DialogHeader className="px-6 py-4 border-b flex flex-row items-center justify-between space-y-0">
                    <div className="flex items-center gap-2">
                        <div className="p-2 bg-primary/10 rounded-full">
                            <ShieldCheck className="h-6 w-6 text-primary" />
                        </div>
                        <div>
                            <DialogTitle className="text-xl">Compliance Check</DialogTitle>
                            <p className="text-sm text-muted-foreground">
                                Evaluate formula against regulatory blacklists
                            </p>
                        </div>
                    </div>
                    <div className="flex items-center gap-4">
                        <Select
                            value={selectedBlacklistId || ""}
                            onValueChange={selectBlacklist}
                        >
                            <SelectTrigger className="w-[280px]">
                                <SelectValue placeholder="Select a blacklist..." />
                            </SelectTrigger>
                            <SelectContent>
                                {MOCK_BLACKLISTS.map((bl) => (
                                    <SelectItem key={bl.id} value={bl.id}>
                                        {bl.name}
                                    </SelectItem>
                                ))}
                            </SelectContent>
                        </Select>
                        <Button variant="outline" size="icon" disabled={!result}>
                            <Download className="h-4 w-4" />
                        </Button>
                    </div>
                </DialogHeader>

                <div className="flex-1 overflow-y-auto bg-muted/10 p-6">
                    {!selectedBlacklistId ? (
                        <div className="h-full flex flex-col items-center justify-center text-center space-y-4">
                            <div className="p-4 bg-muted rounded-full">
                                <ShieldCheck className="h-12 w-12 text-muted-foreground" />
                            </div>
                            <div className="space-y-2">
                                <h3 className="text-lg font-medium">No Blacklist Selected</h3>
                                <p className="text-muted-foreground max-w-sm">
                                    Please select a blacklist from the dropdown above to start the compliance analysis.
                                </p>
                            </div>
                        </div>
                    ) : isCalculating ? (
                        <div className="h-full flex flex-col items-center justify-center space-y-4">
                            <RefreshCw className="h-8 w-8 animate-spin text-primary" />
                            <p className="text-muted-foreground">Analyzing formula composition...</p>
                        </div>
                    ) : result && selectedBlacklist ? (
                        <Tabs defaultValue="summary" className="h-full flex flex-col">
                            <div className="flex items-center justify-between mb-6">
                                <TabsList>
                                    <TabsTrigger value="summary">Summary View</TabsTrigger>
                                    <TabsTrigger value="details">Detailed View</TabsTrigger>
                                </TabsList>
                                <div className="text-sm text-muted-foreground">
                                    Last checked: {new Date(result.timestamp).toLocaleTimeString()}
                                </div>
                            </div>

                            <TabsContent value="summary" className="flex-1 mt-0">
                                <ComplianceSummary result={result} />
                            </TabsContent>

                            <TabsContent value="details" className="flex-1 mt-0">
                                <ComplianceDetails result={result} blacklist={selectedBlacklist} />
                            </TabsContent>
                        </Tabs>
                    ) : null}
                </div>
            </DialogContent>
        </Dialog>
    )
}
