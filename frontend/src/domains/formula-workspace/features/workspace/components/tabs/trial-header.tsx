"use client"

import { useState } from "react"
import { ChevronDown, ChevronUp, FileText, FlaskConical, Target } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { cn } from "@/shared/lib/utils"

export function TrialHeader() {
    const [isCollapsed, setIsCollapsed] = useState(true)

    return (
        <div className="border-b bg-background transition-all duration-300 ease-in-out">
            {/* Header Bar - Always Visible */}
            <div
                className="flex items-center justify-between px-4 py-2 cursor-pointer hover:bg-muted/30 transition-colors"
                onClick={() => setIsCollapsed(!isCollapsed)}
            >
                <div className="flex items-center gap-4">
                    <div className="flex items-center gap-2 text-sm font-medium text-muted-foreground">
                        <FlaskConical className="h-4 w-4" />
                        <span>Operating Instructions & Notes</span>
                    </div>

                    {/* Summary View (Visible when collapsed) */}
                    {isCollapsed && (
                        <div className="flex items-center gap-4 text-xs text-muted-foreground/70 border-l pl-4">
                            <span className="truncate max-w-[300px]">
                                L&apos;émulsion prend de la visco après passage sous silverson...
                            </span>
                            <div className="flex items-center gap-1 bg-purple-50 text-purple-700 px-2 py-0.5 rounded-full">
                                <Target className="h-3 w-3" />
                                <span>2 Objectives</span>
                            </div>
                        </div>
                    )}
                </div>

                <Button variant="ghost" size="sm" className="h-6 w-6 p-0 rounded-full">
                    {isCollapsed ? (
                        <ChevronDown className="h-4 w-4 text-muted-foreground" />
                    ) : (
                        <ChevronUp className="h-4 w-4 text-muted-foreground" />
                    )}
                </Button>
            </div>

            {/* Expanded Content */}
            <div
                className={cn(
                    "grid grid-cols-2 gap-0 overflow-hidden transition-all duration-300 ease-in-out",
                    isCollapsed ? "max-h-0 opacity-0" : "max-h-[300px] opacity-100 border-t"
                )}
            >
                {/* Left: Operating Instructions */}
                <div className="flex flex-col border-r p-4 gap-2 bg-muted/5">
                    <div className="flex items-center gap-2 mb-1">
                        <FileText className="h-3.5 w-3.5 text-purple-600" />
                        <span className="text-xs font-semibold text-purple-900 uppercase tracking-wide">Operating Instructions</span>
                    </div>
                    <textarea
                        className="flex-1 min-h-[120px] resize-none border rounded-md p-3 text-sm bg-background shadow-sm focus:outline-none focus:ring-1 focus:ring-purple-500 transition-shadow"
                        defaultValue="L'émulsion prend de la visco après passage sous silverson en final"
                        placeholder="Enter detailed operating instructions..."
                    />
                </div>

                {/* Right: Notes & Objectives */}
                <div className="flex flex-col p-4 gap-3 bg-muted/5">
                    <div className="flex flex-col gap-2">
                        <div className="flex items-center gap-2 mb-1">
                            <FileText className="h-3.5 w-3.5 text-purple-600" />
                            <span className="text-xs font-semibold text-purple-900 uppercase tracking-wide">Notes</span>
                        </div>
                        <textarea
                            className="w-full h-[60px] resize-none border rounded-md p-3 text-sm bg-background shadow-sm focus:outline-none focus:ring-1 focus:ring-purple-500 transition-shadow"
                            placeholder="Add general notes..."
                        />
                    </div>

                    <div className="space-y-2">
                        <div className="flex items-center gap-2 mb-1">
                            <Target className="h-3.5 w-3.5 text-purple-600" />
                            <span className="text-xs font-semibold text-purple-900 uppercase tracking-wide">Objectives</span>
                        </div>

                        <div className="grid grid-cols-[100px_1fr] gap-2 items-center">
                            <div className="bg-purple-100 text-purple-700 px-2 py-1.5 text-xs font-medium rounded text-center">
                                New formula
                            </div>
                            <input
                                type="text"
                                placeholder="Objective #1"
                                className="border rounded-md px-3 py-1.5 text-xs w-full bg-background shadow-sm focus:outline-none focus:ring-1 focus:ring-purple-500 transition-shadow"
                            />
                        </div>
                        <div className="grid grid-cols-[100px_1fr] gap-2 items-center">
                            <input
                                type="text"
                                placeholder="Type..."
                                className="bg-purple-50 text-purple-700 px-2 py-1.5 text-xs font-medium rounded text-center border-none focus:outline-none focus:ring-1 focus:ring-purple-500 placeholder:text-purple-300"
                            />
                            <input
                                type="text"
                                placeholder="Objective #2"
                                className="border rounded-md px-3 py-1.5 text-xs w-full bg-background shadow-sm focus:outline-none focus:ring-1 focus:ring-purple-500 transition-shadow"
                            />
                        </div>
                    </div>
                </div>
            </div>
        </div>
    )
}
