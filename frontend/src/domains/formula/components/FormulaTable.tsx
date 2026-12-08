import {
    Table,
    TableBody,
    TableCell,
    TableHead,
    TableHeader,
    TableRow,
} from "@/shared/ui/table";
import { Badge } from "@/shared/ui/badge";
import { AlertTriangle, XCircle } from "lucide-react";
import { Formula, FormulaItem, Phase } from "../types";

interface FormulaTableProps {
    formula: Formula;
}

export function FormulaTable({ formula }: FormulaTableProps) {
    const groupedItems = formula.items.reduce((acc, item) => {
        if (!acc[item.phase]) {
            acc[item.phase] = [];
        }
        acc[item.phase].push(item);
        return acc;
    }, {} as Record<Phase, FormulaItem[]>);

    const phases = Object.keys(groupedItems).sort() as Phase[];

    return (
        <div className="w-full overflow-auto">
            <Table>
                <TableHeader>
                    <TableRow className="bg-muted/50">
                        <TableHead className="w-[50px]">#</TableHead>
                        <TableHead>RM Code</TableHead>
                        <TableHead>Phase</TableHead>
                        <TableHead>Sp</TableHead>
                        <TableHead>A</TableHead>
                        <TableHead className="w-[300px]">Raw Material</TableHead>
                        <TableHead className="text-right">%</TableHead>
                        <TableHead>INCI Details</TableHead>
                        <TableHead>Restrictions</TableHead>
                        <TableHead className="text-right">Cost/kg (€)</TableHead>
                    </TableRow>
                </TableHeader>
                <TableBody>
                    {phases.map((phase) => (
                        <>
                            <TableRow key={`phase-${phase}`} className="bg-muted/20 hover:bg-muted/20">
                                <TableCell colSpan={10} className="font-semibold text-xs text-muted-foreground py-2">
                                    PHASE {phase}
                                </TableCell>
                            </TableRow>
                            {groupedItems[phase].map((item, index) => (
                                <TableRow key={item.id} className={item.alert === 'error' ? 'bg-red-50 hover:bg-red-100 dark:bg-red-900/10' : ''}>
                                    <TableCell className="text-muted-foreground">⋮⋮</TableCell>
                                    <TableCell className="font-mono text-xs">{item.rawMaterial.code}</TableCell>
                                    <TableCell>{item.phase}</TableCell>
                                    <TableCell>
                                        <div className={`h-2 w-2 rounded-full ${item.specificGravity ? 'bg-green-500' : 'bg-gray-300'}`} />
                                    </TableCell>
                                    <TableCell>
                                        {item.alert === 'warning' && <AlertTriangle className="h-4 w-4 text-orange-500" />}
                                        {item.alert === 'error' && <XCircle className="h-4 w-4 text-red-500" />}
                                    </TableCell>
                                    <TableCell className="font-medium">
                                        {item.rawMaterial.name}
                                        {item.alert === 'error' && (
                                            <Badge variant="destructive" className="ml-2 text-[10px] h-5">BLACKLIST</Badge>
                                        )}
                                    </TableCell>
                                    <TableCell className="text-right font-mono">
                                        {item.percentage.toFixed(2)} %
                                    </TableCell>
                                    <TableCell>
                                        <Badge variant="outline" className="bg-purple-50 text-purple-700 border-purple-200 hover:bg-purple-100">
                                            QA {item.rawMaterial.inciName.substring(0, 10)}...
                                        </Badge>
                                    </TableCell>
                                    <TableCell className="text-xs text-red-500">
                                        {item.rawMaterial.restrictions}
                                    </TableCell>
                                    <TableCell className="text-right font-mono">
                                        {item.rawMaterial.costPerKg.toFixed(2)}
                                    </TableCell>
                                </TableRow>
                            ))}
                        </>
                    ))}
                </TableBody>
            </Table>

            {/* Footer Totals */}
            <div className="flex items-center justify-end gap-8 p-4 bg-muted/10 border-t text-sm">
                <div className="flex flex-col items-end">
                    <span className="text-muted-foreground text-xs uppercase">Total %</span>
                    <span className="font-bold text-lg">{formula.totalPercentage.toFixed(2)}%</span>
                </div>
                <div className="flex flex-col items-end">
                    <span className="text-muted-foreground text-xs uppercase">Batch Size</span>
                    <span className="font-medium">{formula.batchSize}g</span>
                </div>
                <div className="flex flex-col items-end">
                    <span className="text-muted-foreground text-xs uppercase">Cost / kg</span>
                    <span className="font-medium">{formula.costPerKg.toFixed(2)} €</span>
                </div>
                <div className="flex flex-col items-end">
                    <span className="text-muted-foreground text-xs uppercase">Trial Cost</span>
                    <span className="font-bold text-purple-600">{formula.trialCost.toFixed(2)} €</span>
                </div>
            </div>
        </div>
    );
}
