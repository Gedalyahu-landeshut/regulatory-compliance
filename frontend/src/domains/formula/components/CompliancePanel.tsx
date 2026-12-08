import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs";
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card";
import { AlertTriangle, XCircle, CheckCircle2, ChevronLeft, ChevronRight } from "lucide-react";
import { useState } from "react";

export function CompliancePanel() {
    const [isCollapsed, setIsCollapsed] = useState(true);

    return (
        <div
            className={`h-full border-l bg-background flex flex-col transition-all duration-300 ease-in-out relative ${isCollapsed ? "w-12" : "w-[350px]"
                }`}
        >
            <button
                onClick={() => setIsCollapsed(!isCollapsed)}
                className="absolute -left-3 top-6 bg-background border rounded-full p-0.5 shadow-sm hover:bg-muted z-10"
            >
                {isCollapsed ? (
                    <ChevronLeft className="h-4 w-4 text-muted-foreground" />
                ) : (
                    <ChevronRight className="h-4 w-4 text-muted-foreground" />
                )}
            </button>

            {!isCollapsed && (
                <Tabs defaultValue="compliance" className="w-full flex-1 flex flex-col">
                    <div className="p-4 border-b">
                        <TabsList className="w-full grid grid-cols-2">
                            <TabsTrigger value="compliance">Compliance</TabsTrigger>
                            <TabsTrigger value="opmode">Op. Mode</TabsTrigger>
                        </TabsList>
                    </div>

                    <TabsContent value="compliance" className="flex-1 p-4 space-y-6 overflow-auto">
                        {/* Regulatory Status */}
                        <div className="space-y-4">
                            <h3 className="text-xs font-semibold text-muted-foreground uppercase tracking-wider">Regulatory Status</h3>

                            <div className="space-y-2">
                                <div className="flex items-center justify-between p-3 rounded-lg border bg-muted/20">
                                    <div className="flex flex-col">
                                        <span className="font-medium text-sm">ISO 16128</span>
                                        <span className="text-xs text-muted-foreground">Natural Origin Incomplete (99.5%)</span>
                                    </div>
                                    <div className="h-2 w-2 rounded-full bg-yellow-400" />
                                </div>

                                <div className="flex items-center justify-between p-3 rounded-lg border bg-muted/20 opacity-50">
                                    <div className="flex flex-col">
                                        <span className="font-medium text-sm">COSMOS</span>
                                        <span className="text-xs text-muted-foreground">Incomplete (99.5%)</span>
                                    </div>
                                    <div className="h-2 w-2 rounded-full bg-gray-300" />
                                </div>
                            </div>
                        </div>

                        {/* Safety Check */}
                        <div className="space-y-4">
                            <h3 className="text-xs font-semibold text-muted-foreground uppercase tracking-wider">Safety Check</h3>

                            <div className="space-y-3">
                                <div className="p-3 rounded-lg border border-red-200 bg-red-50 dark:bg-red-900/20 flex gap-3">
                                    <XCircle className="h-5 w-5 text-red-500 shrink-0" />
                                    <div className="flex flex-col gap-1">
                                        <span className="font-medium text-sm text-red-900 dark:text-red-200">Blacklisted Ingredient</span>
                                        <span className="text-xs text-red-700 dark:text-red-300">Row 7 contains CMR substance.</span>
                                    </div>
                                </div>

                                <div className="p-3 rounded-lg border border-orange-200 bg-orange-50 dark:bg-orange-900/20 flex gap-3">
                                    <AlertTriangle className="h-5 w-5 text-orange-500 shrink-0" />
                                    <div className="flex flex-col gap-1">
                                        <span className="font-medium text-sm text-orange-900 dark:text-orange-200">Restricted Use</span>
                                        <span className="text-xs text-orange-700 dark:text-orange-300">Review concentration for Row 5.</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </TabsContent>

                    <TabsContent value="opmode" className="p-4">
                        <div className="text-sm text-muted-foreground text-center mt-10">
                            Operating mode content goes here.
                        </div>
                    </TabsContent>
                </Tabs>
            )}

            {isCollapsed && (
                <div className="flex flex-col items-center py-4 gap-4">
                    <div className="writing-vertical-rl text-xs font-medium text-muted-foreground tracking-wider uppercase rotate-180">
                        Compliance & Instructions
                    </div>
                </div>
            )}
        </div>
    );
}
