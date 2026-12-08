"use client";

import { FormulaHeader } from "@/domains/formula/components/FormulaHeader";
import { FormulaTable } from "@/domains/formula/components/FormulaTable";
import { CompliancePanel } from "@/domains/formula/components/CompliancePanel";
import { Formula } from "@/domains/formula/types";

const MOCK_FORMULA: Formula = {
    id: "MASV8775-1.01",
    name: "MASCARA VOLUME BLUE",
    status: "In Development",
    totalPercentage: 99.50,
    batchSize: 100,
    costPerKg: 12.45,
    trialCost: 1.25,
    items: [
        // Phase A
        {
            id: "1",
            phase: "A",
            rawMaterial: {
                id: "rm1",
                code: "RM001",
                name: "DEIONIZED WATER",
                inciName: "AQUA",
                costPerKg: 0.05,
            },
            percentage: 65.00,
            specificGravity: 1.0,
            alert: undefined,
        },
        {
            id: "2",
            phase: "A",
            rawMaterial: {
                id: "rm2",
                code: "RM045",
                name: "GLYCERIN VEG",
                inciName: "GLYCERIN",
                costPerKg: 2.50,
            },
            percentage: 5.00,
            specificGravity: 1.26,
            alert: undefined,
        },
        {
            id: "3",
            phase: "A",
            rawMaterial: {
                id: "rm3",
                code: "RM102",
                name: "XANTHAN GUM",
                inciName: "XANTHAN GUM",
                costPerKg: 15.00,
            },
            percentage: 0.50,
            specificGravity: 1.5,
            alert: undefined,
        },
        // Phase B
        {
            id: "4",
            phase: "B",
            rawMaterial: {
                id: "rm4",
                code: "RM230",
                name: "CETEARYL ALCOHOL",
                inciName: "CETEARYL ALCOHOL",
                costPerKg: 4.20,
            },
            percentage: 4.00,
            specificGravity: 0.8,
            alert: undefined,
        },
        {
            id: "5",
            phase: "B",
            rawMaterial: {
                id: "rm5",
                code: "RM555",
                name: "IRON OXIDE BLACK",
                inciName: "CI 77499",
                costPerKg: 12.00,
                restrictions: "Max 15% in eye products",
            },
            percentage: 10.00,
            specificGravity: 4.0,
            alert: "warning",
        },
        {
            id: "6",
            phase: "B",
            rawMaterial: {
                id: "rm6",
                code: "RM888",
                name: "BEESWAX SYNTHETIC",
                inciName: "SYNTHETIC BEESWAX",
                costPerKg: 6.50,
            },
            percentage: 8.00,
            specificGravity: 0.95,
            alert: undefined,
        },
        // Phase C
        {
            id: "7",
            phase: "C",
            rawMaterial: {
                id: "rm7",
                code: "RM999",
                name: "PRESERVATIVE X",
                inciName: "PARABEN MIX",
                costPerKg: 25.00,
                cmrSubstance: true,
                restrictions: "CMR Substance",
            },
            percentage: 0.80,
            alert: "error",
        },
        {
            id: "8",
            phase: "C",
            rawMaterial: {
                id: "rm8",
                code: "RM332",
                name: "TOCOPHEROL",
                inciName: "TOCOPHEROL",
                costPerKg: 45.00,
            },
            percentage: 0.20,
            specificGravity: 0.9,
            alert: undefined,
        },
        {
            id: "9",
            phase: "C",
            rawMaterial: {
                id: "rm9",
                code: "RM000",
                name: "FRAGRANCE ROSE",
                inciName: "PARFUM",
                costPerKg: 30.00,
                allergen: true,
                restrictions: "Allergens",
            },
            percentage: 6.00,
            specificGravity: 0.9,
            alert: undefined,
        },
    ],
};

export default function FormulaPage() {
    return (
        <div className="flex flex-col h-full w-full bg-background">
            <FormulaHeader
                formulaName={MOCK_FORMULA.name}
                formulaId={MOCK_FORMULA.id}
                status={MOCK_FORMULA.status}
            />

            <div className="flex flex-1 overflow-hidden">
                <div className="flex-1 flex flex-col min-w-0 overflow-hidden">
                    <FormulaTable formula={MOCK_FORMULA} />
                </div>

                <CompliancePanel />
            </div>
        </div>
    );
}
