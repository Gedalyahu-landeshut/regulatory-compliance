import { Button } from "@/shared/ui/button";
import { Badge } from "@/shared/ui/badge";
import { Plus, Save, LayoutPanelLeft, ArrowLeftRight } from "lucide-react";

interface FormulaHeaderProps {
    formulaName: string;
    formulaId: string;
    status: string;
}

export function FormulaHeader({ formulaName, formulaId, status }: FormulaHeaderProps) {
    return (
        <div className="flex items-center justify-between p-4 border-b bg-background">
            <div className="flex items-center gap-4">
                <h1 className="text-xl font-bold text-foreground">
                    {formulaId} <span className="text-muted-foreground font-normal">({formulaName})</span>
                </h1>
                <Badge variant="secondary" className="bg-yellow-100 text-yellow-800 hover:bg-yellow-100">
                    {status}
                </Badge>
            </div>
            <div className="flex items-center gap-2">
                <Button variant="outline" size="sm">
                    <ArrowLeftRight className="mr-2 h-4 w-4" />
                    Compare
                </Button>
                <Button size="sm" className="bg-purple-600 hover:bg-purple-700 text-white">
                    <Plus className="mr-2 h-4 w-4" />
                    New Trial
                </Button>
                <Button variant="outline" size="sm">
                    <Save className="mr-2 h-4 w-4" />
                    Save
                </Button>
                <Button variant="outline" size="sm">
                    <LayoutPanelLeft className="mr-2 h-4 w-4" />
                    Panel
                </Button>
            </div>
        </div>
    );
}
