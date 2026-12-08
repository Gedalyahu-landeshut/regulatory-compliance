"use client"

import { useState, useMemo } from "react"
import {
  TestTube2,
  Calendar,
  Camera,
  TrendingUp,
  TrendingDown,
  Minus,
  AlertTriangle,
  CheckCircle2,
  Clock,
  Sparkles,
  Brain,
  Filter,
  Search,
  Plus,
  MoreHorizontal,
  Eye,
  Download,
  ChevronDown,
  ChevronRight,
  Activity,
  Thermometer,
  Droplets,
  Microscope,
  Image as ImageIcon,
  LineChart,
  BarChart3,
  ArrowUpRight,
  X,
  Zap,
  Target,
  Shield,
  Lightbulb,
  FlaskConical,
  Beaker,
  Gauge,
  Timer,
  DollarSign,
  FileWarning,
  Layers,
  GitCompare,
  CircleDot,
  ArrowRight,
  ChevronUp,
  Info,
  Play,
  RefreshCw
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { Progress } from "@/shared/ui/progress"
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/shared/ui/tooltip"
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/shared/ui/dialog"
import { ScrollArea } from "@/shared/ui/scroll-area"
import { cn } from "@/shared/lib/utils"
import { mockTests, mockFormulas } from "../../../lib/mock-data"
import type { Test, TestResult, TestPrediction } from "../../../types"

// ============================================================================
// AI PREDICTIONS INTELLIGENCE CENTER - MOCK DATA
// ============================================================================

interface StabilityPrediction {
  id: string
  formulaCode: string
  formulaName: string
  projectName: string
  testType: string
  parameter: string
  unit: string
  currentTimepoint: string
  currentValue: number
  predictions: {
    timepoint: string
    value: number
    confidence: number
    lowerBound: number
    upperBound: number
  }[]
  specification: {
    target: number
    min: number
    max: number
  }
  riskLevel: "low" | "medium" | "high" | "critical"
  riskScore: number
  degradationRate: number // % per month
  predictedFailureTimepoint: string | null
  rootCauses: {
    factor: string
    impact: number
    description: string
  }[]
  recommendations: {
    action: string
    priority: "low" | "medium" | "high"
    expectedImprovement: string
    effort: string
  }[]
  similarFormulas: {
    code: string
    name: string
    outcome: "passed" | "failed"
    similarity: number
  }[]
  historicalAccuracy: number
  lastUpdated: string
}

interface PortfolioRisk {
  category: string
  formulasAtRisk: number
  totalFormulas: number
  avgRiskScore: number
  potentialRevenueLoss: number
  topRiskFactors: string[]
}

const STABILITY_PREDICTIONS: StabilityPrediction[] = [
  {
    id: "pred-1",
    formulaCode: "ECL-2025-F001",
    formulaName: "Luminous Glow Serum",
    projectName: "Summer Glow Collection",
    testType: "Accelerated Stability (40°C/75%RH)",
    parameter: "pH",
    unit: "",
    currentTimepoint: "T3M",
    currentValue: 5.42,
    predictions: [
      { timepoint: "T6M", value: 5.38, confidence: 0.92, lowerBound: 5.31, upperBound: 5.45 },
      { timepoint: "T12M", value: 5.29, confidence: 0.85, lowerBound: 5.18, upperBound: 5.40 },
      { timepoint: "T24M", value: 5.15, confidence: 0.72, lowerBound: 4.98, upperBound: 5.32 },
    ],
    specification: { target: 5.5, min: 5.0, max: 6.0 },
    riskLevel: "low",
    riskScore: 18,
    degradationRate: 0.8,
    predictedFailureTimepoint: null,
    rootCauses: [
      { factor: "Temperature exposure", impact: 45, description: "Accelerated hydrolysis at elevated temps" },
      { factor: "Citric acid buffer", impact: 30, description: "Buffer capacity decreasing over time" },
    ],
    recommendations: [
      { action: "Consider phosphate buffer co-system", priority: "low", expectedImprovement: "15% slower pH drift", effort: "Low" },
    ],
    similarFormulas: [
      { code: "ECL-2024-F089", name: "Vitamin C Essence", outcome: "passed", similarity: 0.87 },
      { code: "ECL-2024-F045", name: "Hydra Glow Serum", outcome: "passed", similarity: 0.82 },
    ],
    historicalAccuracy: 94,
    lastUpdated: "2025-01-15T14:30:00Z"
  },
  {
    id: "pred-2",
    formulaCode: "ECL-2025-F001",
    formulaName: "Luminous Glow Serum",
    projectName: "Summer Glow Collection",
    testType: "Accelerated Stability (40°C/75%RH)",
    parameter: "Viscosity",
    unit: "mPa·s",
    currentTimepoint: "T3M",
    currentValue: 4850,
    predictions: [
      { timepoint: "T6M", value: 4620, confidence: 0.89, lowerBound: 4450, upperBound: 4790 },
      { timepoint: "T12M", value: 4280, confidence: 0.78, lowerBound: 4020, upperBound: 4540 },
      { timepoint: "T24M", value: 3850, confidence: 0.65, lowerBound: 3480, upperBound: 4220 },
    ],
    specification: { target: 5000, min: 4000, max: 6000 },
    riskLevel: "medium",
    riskScore: 45,
    degradationRate: 2.8,
    predictedFailureTimepoint: "T30M",
    rootCauses: [
      { factor: "Carbomer degradation", impact: 55, description: "Polymer chain scission at elevated pH" },
      { factor: "Electrolyte migration", impact: 25, description: "Salt ions affecting gel network" },
      { factor: "UV exposure during storage", impact: 15, description: "Photo-oxidative degradation" },
    ],
    recommendations: [
      { action: "Increase carbomer concentration by 0.1%", priority: "high", expectedImprovement: "40% reduction in viscosity loss", effort: "Medium" },
      { action: "Add chelating agent (EDTA 0.05%)", priority: "medium", expectedImprovement: "25% improved stability", effort: "Low" },
      { action: "Switch to UV-protective packaging", priority: "low", expectedImprovement: "10% improvement", effort: "High" },
    ],
    similarFormulas: [
      { code: "ECL-2024-F067", name: "Repair Night Gel", outcome: "passed", similarity: 0.79 },
      { code: "ECL-2023-F112", name: "Age Defense Serum", outcome: "failed", similarity: 0.91 },
    ],
    historicalAccuracy: 91,
    lastUpdated: "2025-01-15T14:30:00Z"
  },
  {
    id: "pred-3",
    formulaCode: "ECL-2025-F002",
    formulaName: "Bronze Goddess Body Oil",
    projectName: "Summer Glow Collection",
    testType: "Accelerated Stability (40°C/75%RH)",
    parameter: "Peroxide Value",
    unit: "meq O2/kg",
    currentTimepoint: "T3M",
    currentValue: 8.2,
    predictions: [
      { timepoint: "T6M", value: 12.5, confidence: 0.88, lowerBound: 10.8, upperBound: 14.2 },
      { timepoint: "T12M", value: 18.9, confidence: 0.75, lowerBound: 15.2, upperBound: 22.6 },
      { timepoint: "T24M", value: 28.4, confidence: 0.58, lowerBound: 21.5, upperBound: 35.3 },
    ],
    specification: { target: 5, min: 0, max: 20 },
    riskLevel: "high",
    riskScore: 78,
    degradationRate: 8.5,
    predictedFailureTimepoint: "T9M",
    rootCauses: [
      { factor: "Unsaturated fatty acid oxidation", impact: 70, description: "High linoleic acid content in sweet almond oil" },
      { factor: "Insufficient antioxidant", impact: 20, description: "Tocopherol level below optimal" },
      { factor: "Metal ion catalysis", impact: 10, description: "Trace iron contamination" },
    ],
    recommendations: [
      { action: "Increase tocopherol to 0.5%", priority: "high", expectedImprovement: "60% slower oxidation", effort: "Low" },
      { action: "Add rosemary extract (0.1%)", priority: "high", expectedImprovement: "40% synergistic protection", effort: "Low" },
      { action: "Replace with high-oleic sunflower oil", priority: "medium", expectedImprovement: "80% improved stability", effort: "Medium" },
      { action: "Implement nitrogen blanketing", priority: "medium", expectedImprovement: "30% improvement", effort: "High" },
    ],
    similarFormulas: [
      { code: "ECL-2024-F023", name: "Sunset Body Shimmer", outcome: "failed", similarity: 0.94 },
      { code: "ECL-2024-F056", name: "Nourish Body Elixir", outcome: "passed", similarity: 0.72 },
    ],
    historicalAccuracy: 89,
    lastUpdated: "2025-01-15T14:30:00Z"
  },
  {
    id: "pred-4",
    formulaCode: "DPR-2025-F001",
    formulaName: "Gentle Cleansing Milk",
    projectName: "Sensitive Skin Line",
    testType: "Accelerated Stability (40°C/75%RH)",
    parameter: "Emulsion Stability Index",
    unit: "TSI",
    currentTimepoint: "T3M",
    currentValue: 2.8,
    predictions: [
      { timepoint: "T6M", value: 4.1, confidence: 0.91, lowerBound: 3.6, upperBound: 4.6 },
      { timepoint: "T12M", value: 6.2, confidence: 0.82, lowerBound: 5.3, upperBound: 7.1 },
      { timepoint: "T24M", value: 9.8, confidence: 0.68, lowerBound: 8.1, upperBound: 11.5 },
    ],
    specification: { target: 1, min: 0, max: 10 },
    riskLevel: "medium",
    riskScore: 52,
    degradationRate: 4.2,
    predictedFailureTimepoint: "T26M",
    rootCauses: [
      { factor: "Emulsifier HLB imbalance", impact: 50, description: "Current HLB 11.5, optimal is 12.2" },
      { factor: "Droplet size distribution", impact: 30, description: "Bimodal distribution causing coalescence" },
      { factor: "Phase density differential", impact: 20, description: "Oil phase density too low" },
    ],
    recommendations: [
      { action: "Adjust emulsifier blend HLB to 12.2", priority: "high", expectedImprovement: "45% improved stability", effort: "Low" },
      { action: "Add xanthan gum (0.15%)", priority: "medium", expectedImprovement: "35% slower creaming", effort: "Low" },
    ],
    similarFormulas: [
      { code: "DPR-2024-F089", name: "Soothing Lotion", outcome: "passed", similarity: 0.88 },
      { code: "DPR-2024-F034", name: "Calming Cream", outcome: "passed", similarity: 0.81 },
    ],
    historicalAccuracy: 92,
    lastUpdated: "2025-01-15T14:30:00Z"
  },
  {
    id: "pred-5",
    formulaCode: "SSP-2025-F001",
    formulaName: "Ultra Shield SPF50+ Lotion",
    projectName: "SPF 50+ Reformulation",
    testType: "Photostability (ICH Q1B)",
    parameter: "SPF Retention",
    unit: "%",
    currentTimepoint: "T3M",
    currentValue: 94.2,
    predictions: [
      { timepoint: "T6M", value: 89.5, confidence: 0.93, lowerBound: 87.2, upperBound: 91.8 },
      { timepoint: "T12M", value: 82.1, confidence: 0.86, lowerBound: 78.5, upperBound: 85.7 },
      { timepoint: "T24M", value: 71.8, confidence: 0.71, lowerBound: 66.2, upperBound: 77.4 },
    ],
    specification: { target: 100, min: 80, max: 100 },
    riskLevel: "critical",
    riskScore: 85,
    degradationRate: 3.2,
    predictedFailureTimepoint: "T15M",
    rootCauses: [
      { factor: "Avobenzone photodegradation", impact: 60, description: "Keto-enol tautomerization under UV" },
      { factor: "Octocrylene interaction", impact: 25, description: "Incomplete stabilization of avobenzone" },
      { factor: "TiO2 photocatalysis", impact: 15, description: "Surface hydroxyl radical generation" },
    ],
    recommendations: [
      { action: "Add ethylhexyl methoxycrylene (2%)", priority: "high", expectedImprovement: "70% reduction in avobenzone degradation", effort: "Medium" },
      { action: "Increase octocrylene to 8%", priority: "high", expectedImprovement: "40% improved photostability", effort: "Low" },
      { action: "Use coated TiO2 grade", priority: "medium", expectedImprovement: "25% less photocatalysis", effort: "High" },
      { action: "Add BHT (0.1%) as sacrificial antioxidant", priority: "low", expectedImprovement: "15% improvement", effort: "Low" },
    ],
    similarFormulas: [
      { code: "SSP-2024-F012", name: "Beach Guard SPF50", outcome: "failed", similarity: 0.96 },
      { code: "SSP-2024-F045", name: "Daily Defense SPF30", outcome: "passed", similarity: 0.68 },
    ],
    historicalAccuracy: 88,
    lastUpdated: "2025-01-15T14:30:00Z"
  },
  {
    id: "pred-6",
    formulaCode: "DPR-2025-F003",
    formulaName: "Acne Control Gel",
    projectName: "Acne Treatment Range",
    testType: "Accelerated Stability (40°C/75%RH)",
    parameter: "Salicylic Acid Content",
    unit: "%",
    currentTimepoint: "T3M",
    currentValue: 1.92,
    predictions: [
      { timepoint: "T6M", value: 1.85, confidence: 0.94, lowerBound: 1.80, upperBound: 1.90 },
      { timepoint: "T12M", value: 1.74, confidence: 0.88, lowerBound: 1.66, upperBound: 1.82 },
      { timepoint: "T24M", value: 1.58, confidence: 0.75, lowerBound: 1.45, upperBound: 1.71 },
    ],
    specification: { target: 2.0, min: 1.8, max: 2.2 },
    riskLevel: "high",
    riskScore: 72,
    degradationRate: 1.1,
    predictedFailureTimepoint: "T8M",
    rootCauses: [
      { factor: "Hydrolysis at low pH", impact: 45, description: "Ester hydrolysis accelerated below pH 3.5" },
      { factor: "Oxidative degradation", impact: 35, description: "Phenolic ring oxidation" },
      { factor: "Interaction with aluminum tube", impact: 20, description: "Metal-catalyzed decomposition" },
    ],
    recommendations: [
      { action: "Adjust pH to 3.8-4.0", priority: "high", expectedImprovement: "50% slower degradation", effort: "Low" },
      { action: "Add sodium metabisulfite (0.1%)", priority: "high", expectedImprovement: "35% antioxidant protection", effort: "Low" },
      { action: "Switch to lacquered tube or airless", priority: "medium", expectedImprovement: "25% improvement", effort: "High" },
    ],
    similarFormulas: [
      { code: "DPR-2024-F078", name: "Clear Skin Serum", outcome: "passed", similarity: 0.85 },
      { code: "DPR-2023-F092", name: "Spot Treatment Gel", outcome: "failed", similarity: 0.92 },
    ],
    historicalAccuracy: 93,
    lastUpdated: "2025-01-15T14:30:00Z"
  },
  {
    id: "pred-7",
    formulaCode: "ECL-2025-F003",
    formulaName: "Retinol Night Cream",
    projectName: "Anti-Aging Reformulation",
    testType: "Accelerated Stability (25°C/60%RH)",
    parameter: "Retinol Assay",
    unit: "%",
    currentTimepoint: "T3M",
    currentValue: 0.48,
    predictions: [
      { timepoint: "T6M", value: 0.44, confidence: 0.90, lowerBound: 0.41, upperBound: 0.47 },
      { timepoint: "T12M", value: 0.38, confidence: 0.82, lowerBound: 0.34, upperBound: 0.42 },
      { timepoint: "T24M", value: 0.29, confidence: 0.68, lowerBound: 0.24, upperBound: 0.34 },
    ],
    specification: { target: 0.5, min: 0.4, max: 0.6 },
    riskLevel: "critical",
    riskScore: 88,
    degradationRate: 4.2,
    predictedFailureTimepoint: "T5M",
    rootCauses: [
      { factor: "Light-induced isomerization", impact: 40, description: "Trans-to-cis conversion under light" },
      { factor: "Oxidative degradation", impact: 35, description: "Polyene chain oxidation" },
      { factor: "Ester hydrolysis", impact: 25, description: "Retinyl palmitate hydrolysis" },
    ],
    recommendations: [
      { action: "Encapsulate in cyclodextrin complex", priority: "high", expectedImprovement: "65% improved stability", effort: "High" },
      { action: "Add tocopheryl acetate (1%)", priority: "high", expectedImprovement: "40% antioxidant protection", effort: "Low" },
      { action: "Use airless pump with UV barrier", priority: "high", expectedImprovement: "50% light protection", effort: "Medium" },
      { action: "Overage retinol by 15%", priority: "medium", expectedImprovement: "Extends shelf life 6 months", effort: "Low" },
    ],
    similarFormulas: [
      { code: "ECL-2024-F101", name: "Pro-Retinol Serum", outcome: "passed", similarity: 0.78 },
      { code: "ECL-2023-F156", name: "Night Renewal Cream", outcome: "failed", similarity: 0.89 },
    ],
    historicalAccuracy: 87,
    lastUpdated: "2025-01-15T14:30:00Z"
  },
  {
    id: "pred-8",
    formulaCode: "BGW-2025-F001",
    formulaName: "Baby Gentle Wash",
    projectName: "Baby Care Essentials",
    testType: "Preservative Efficacy (USP <51>)",
    parameter: "Log Reduction (P. aeruginosa)",
    unit: "log CFU",
    currentTimepoint: "Challenge T14",
    currentValue: 2.8,
    predictions: [
      { timepoint: "T28", value: 3.2, confidence: 0.91, lowerBound: 2.9, upperBound: 3.5 },
      { timepoint: "Re-challenge", value: 2.5, confidence: 0.78, lowerBound: 2.1, upperBound: 2.9 },
    ],
    specification: { target: 3.0, min: 2.0, max: 5.0 },
    riskLevel: "medium",
    riskScore: 48,
    degradationRate: 0,
    predictedFailureTimepoint: null,
    rootCauses: [
      { factor: "Low preservative activity at pH 7.2", impact: 50, description: "Phenoxyethanol less effective at high pH" },
      { factor: "Surfactant-preservative binding", impact: 30, description: "Preservative sequestration in micelles" },
      { factor: "High water activity", impact: 20, description: "Promotes microbial growth" },
    ],
    recommendations: [
      { action: "Reduce pH to 5.5-6.0", priority: "high", expectedImprovement: "80% improved efficacy", effort: "Low" },
      { action: "Add caprylyl glycol (0.3%)", priority: "medium", expectedImprovement: "50% synergistic boost", effort: "Low" },
    ],
    similarFormulas: [
      { code: "BGW-2024-F012", name: "Tender Care Bath", outcome: "passed", similarity: 0.91 },
      { code: "BGW-2024-F008", name: "Soft Cleanse Baby", outcome: "passed", similarity: 0.86 },
    ],
    historicalAccuracy: 95,
    lastUpdated: "2025-01-15T14:30:00Z"
  },
]

const PORTFOLIO_RISKS: PortfolioRisk[] = [
  {
    category: "Oxidation Stability",
    formulasAtRisk: 4,
    totalFormulas: 12,
    avgRiskScore: 68,
    potentialRevenueLoss: 2450000,
    topRiskFactors: ["Unsaturated oils", "Insufficient antioxidants", "Air exposure"]
  },
  {
    category: "pH Drift",
    formulasAtRisk: 2,
    totalFormulas: 12,
    avgRiskScore: 35,
    potentialRevenueLoss: 680000,
    topRiskFactors: ["Weak buffer systems", "Ester hydrolysis", "Carbomer instability"]
  },
  {
    category: "Active Degradation",
    formulasAtRisk: 3,
    totalFormulas: 8,
    avgRiskScore: 76,
    potentialRevenueLoss: 3200000,
    topRiskFactors: ["Light sensitivity", "Temperature exposure", "Oxidation"]
  },
  {
    category: "Emulsion Stability",
    formulasAtRisk: 2,
    totalFormulas: 15,
    avgRiskScore: 42,
    potentialRevenueLoss: 890000,
    topRiskFactors: ["HLB imbalance", "Temperature cycling", "Preservative interaction"]
  },
  {
    category: "Preservative Efficacy",
    formulasAtRisk: 1,
    totalFormulas: 18,
    avgRiskScore: 28,
    potentialRevenueLoss: 450000,
    topRiskFactors: ["High pH", "Surfactant binding", "Water activity"]
  },
]

// ============================================================================
// HELPER COMPONENTS FOR AI PREDICTIONS
// ============================================================================

// Mini degradation curve component
function DegradationCurve({ prediction }: { prediction: StabilityPrediction }) {
  const allPoints = [
    { tp: prediction.currentTimepoint, value: prediction.currentValue, isActual: true },
    ...prediction.predictions.map(p => ({ tp: p.timepoint, value: p.value, isActual: false }))
  ]

  const { min: specMin, max: specMax } = prediction.specification
  const allValues = [...allPoints.map(p => p.value), specMin, specMax]
  const minVal = Math.min(...allValues) * 0.9
  const maxVal = Math.max(...allValues) * 1.1
  const range = maxVal - minVal

  const width = 240
  const height = 80
  const padding = { left: 30, right: 10, top: 10, bottom: 20 }
  const chartWidth = width - padding.left - padding.right
  const chartHeight = height - padding.top - padding.bottom

  const getX = (index: number) => padding.left + (index / (allPoints.length - 1)) * chartWidth
  const getY = (value: number) => padding.top + ((maxVal - value) / range) * chartHeight

  const specMinY = getY(specMin)
  const specMaxY = getY(specMax)

  return (
    <svg width={width} height={height} className="overflow-visible">
      {/* Spec zone */}
      <rect
        x={padding.left}
        y={specMaxY}
        width={chartWidth}
        height={specMinY - specMaxY}
        fill="rgba(34, 197, 94, 0.1)"
        stroke="rgba(34, 197, 94, 0.3)"
        strokeDasharray="2,2"
      />
      {/* Spec lines */}
      <line x1={padding.left} y1={specMinY} x2={width - padding.right} y2={specMinY} stroke="rgba(239, 68, 68, 0.5)" strokeDasharray="3,3" />
      <line x1={padding.left} y1={specMaxY} x2={width - padding.right} y2={specMaxY} stroke="rgba(239, 68, 68, 0.5)" strokeDasharray="3,3" />

      {/* Prediction confidence band */}
      <path
        d={`M ${getX(1)} ${getY(prediction.predictions[0]?.upperBound || prediction.currentValue)}
            ${prediction.predictions.map((p, i) => `L ${getX(i + 1)} ${getY(p.upperBound)}`).join(' ')}
            ${[...prediction.predictions].reverse().map((p, i) => `L ${getX(prediction.predictions.length - i)} ${getY(p.lowerBound)}`).join(' ')}
            Z`}
        fill="rgba(139, 92, 246, 0.15)"
      />

      {/* Main line */}
      <polyline
        fill="none"
        stroke="#8b5cf6"
        strokeWidth="2"
        points={allPoints.map((p, i) => `${getX(i)},${getY(p.value)}`).join(' ')}
      />

      {/* Points */}
      {allPoints.map((point, i) => (
        <circle
          key={i}
          cx={getX(i)}
          cy={getY(point.value)}
          r={point.isActual ? 4 : 3}
          fill={point.isActual ? "#8b5cf6" : "white"}
          stroke="#8b5cf6"
          strokeWidth="2"
        />
      ))}

      {/* X-axis labels */}
      {allPoints.map((point, i) => (
        <text
          key={i}
          x={getX(i)}
          y={height - 4}
          textAnchor="middle"
          className="text-[8px] fill-zinc-400"
        >
          {point.tp}
        </text>
      ))}

      {/* Failure marker */}
      {prediction.predictedFailureTimepoint && (
        <g>
          <line
            x1={getX(2)}
            y1={padding.top}
            x2={getX(2)}
            y2={height - padding.bottom}
            stroke="#ef4444"
            strokeWidth="1"
            strokeDasharray="4,2"
          />
          <circle cx={getX(2)} cy={padding.top + 5} r={6} fill="#ef4444" />
          <text x={getX(2)} y={padding.top + 8} textAnchor="middle" className="text-[8px] fill-white font-bold">!</text>
        </g>
      )}
    </svg>
  )
}

// Root cause impact chart
function RootCauseChart({ causes }: { causes: StabilityPrediction["rootCauses"] }) {
  const maxImpact = Math.max(...causes.map(c => c.impact))
  return (
    <div className="space-y-2">
      {causes.map((cause, i) => (
        <div key={i} className="space-y-1">
          <div className="flex items-center justify-between text-xs">
            <span className="text-zinc-700 truncate max-w-[180px]">{cause.factor}</span>
            <span className="font-medium text-zinc-900">{cause.impact}%</span>
          </div>
          <div className="h-2 bg-zinc-100 rounded-full overflow-hidden">
            <div
              className={cn(
                "h-full rounded-full transition-all",
                cause.impact === maxImpact ? "bg-violet-500" : "bg-violet-300"
              )}
              style={{ width: `${cause.impact}%` }}
            />
          </div>
          <p className="text-[10px] text-zinc-500">{cause.description}</p>
        </div>
      ))}
    </div>
  )
}

// Helper functions for styling
function getRiskColor(level: string) {
  switch (level) {
    case "critical": return "bg-red-500"
    case "high": return "bg-orange-500"
    case "medium": return "bg-amber-500"
    case "low": return "bg-green-500"
    default: return "bg-zinc-400"
  }
}

function getRiskBadgeStyle(level: string) {
  switch (level) {
    case "critical": return "bg-red-100 text-red-700 border-red-200"
    case "high": return "bg-orange-100 text-orange-700 border-orange-200"
    case "medium": return "bg-amber-100 text-amber-700 border-amber-200"
    case "low": return "bg-green-100 text-green-700 border-green-200"
    default: return "bg-zinc-100 text-zinc-700 border-zinc-200"
  }
}

function getPriorityStyle(priority: string) {
  switch (priority) {
    case "high": return "bg-red-50 border-red-200 text-red-700"
    case "medium": return "bg-amber-50 border-amber-200 text-amber-700"
    case "low": return "bg-green-50 border-green-200 text-green-700"
    default: return "bg-zinc-50 border-zinc-200 text-zinc-700"
  }
}

// ============================================================================
// AI PREDICTIONS INTELLIGENCE CENTER MODAL
// ============================================================================

function AIPredictionsIntelligenceCenter({ open, onClose }: { open: boolean; onClose: () => void }) {
  const [selectedPrediction, setSelectedPrediction] = useState<StabilityPrediction | null>(null)
  const [activeView, setActiveView] = useState<"overview" | "details">("overview")
  const [riskFilter, setRiskFilter] = useState<"all" | "critical" | "high" | "medium" | "low">("all")

  const filteredPredictions = useMemo(() => {
    if (riskFilter === "all") return STABILITY_PREDICTIONS
    return STABILITY_PREDICTIONS.filter(p => p.riskLevel === riskFilter)
  }, [riskFilter])

  const criticalCount = STABILITY_PREDICTIONS.filter(p => p.riskLevel === "critical").length
  const highCount = STABILITY_PREDICTIONS.filter(p => p.riskLevel === "high").length
  const totalRevenuAtRisk = PORTFOLIO_RISKS.reduce((sum, r) => sum + r.potentialRevenueLoss, 0)
  const avgAccuracy = Math.round(STABILITY_PREDICTIONS.reduce((sum, p) => sum + p.historicalAccuracy, 0) / STABILITY_PREDICTIONS.length)

  return (
    <Dialog open={open} onOpenChange={(o) => !o && onClose()}>
      <DialogContent className="sm:max-w-[80vw] w-[80vw] h-[90vh] p-0 gap-0">
        <DialogHeader className="px-6 py-4 border-b border-zinc-200 bg-gradient-to-r from-violet-50 to-purple-50">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <div className="h-10 w-10 rounded-xl bg-gradient-to-br from-violet-500 to-purple-600 flex items-center justify-center">
                <Brain className="h-5 w-5 text-white" />
              </div>
              <div>
                <DialogTitle className="text-xl font-semibold text-zinc-900">
                  AI Stability Predictions Intelligence Center
                </DialogTitle>
                <p className="text-sm text-zinc-500">
                  ML-powered stability forecasting • {avgAccuracy}% historical accuracy • Updated {new Date().toLocaleDateString()}
                </p>
              </div>
            </div>
            <div className="flex items-center gap-2">
              <Button variant="outline" size="sm" className="gap-2">
                <RefreshCw className="h-4 w-4" />
                Retrain Model
              </Button>
              <Button variant="outline" size="sm" className="gap-2">
                <Download className="h-4 w-4" />
                Export Report
              </Button>
            </div>
          </div>
        </DialogHeader>

        <div className="flex-1 overflow-hidden flex">
          {/* Left Panel - Overview & List */}
          <div className="w-[420px] border-r border-zinc-200 flex flex-col bg-zinc-50">
            {/* Summary Stats */}
            <div className="p-4 border-b border-zinc-200 bg-white">
              <div className="grid grid-cols-2 gap-3">
                <div className="p-3 rounded-lg bg-red-50 border border-red-100">
                  <div className="flex items-center gap-2">
                    <AlertTriangle className="h-4 w-4 text-red-500" />
                    <span className="text-xs text-red-600 font-medium">Critical Alerts</span>
                  </div>
                  <p className="text-2xl font-bold text-red-700 mt-1">{criticalCount}</p>
                  <p className="text-[10px] text-red-500">Require immediate action</p>
                </div>
                <div className="p-3 rounded-lg bg-orange-50 border border-orange-100">
                  <div className="flex items-center gap-2">
                    <FileWarning className="h-4 w-4 text-orange-500" />
                    <span className="text-xs text-orange-600 font-medium">High Risk</span>
                  </div>
                  <p className="text-2xl font-bold text-orange-700 mt-1">{highCount}</p>
                  <p className="text-[10px] text-orange-500">Monitor closely</p>
                </div>
                <div className="col-span-2 p-3 rounded-lg bg-zinc-100 border border-zinc-200">
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2">
                      <DollarSign className="h-4 w-4 text-zinc-500" />
                      <span className="text-xs text-zinc-600 font-medium">Potential Revenue at Risk</span>
                    </div>
                    <p className="text-lg font-bold text-zinc-900">€{(totalRevenuAtRisk / 1000000).toFixed(1)}M</p>
                  </div>
                </div>
              </div>
            </div>

            {/* Filter */}
            <div className="p-3 border-b border-zinc-200 bg-white">
              <div className="flex items-center gap-2">
                <span className="text-xs text-zinc-500">Filter:</span>
                {["all", "critical", "high", "medium", "low"].map((filter) => (
                  <Button
                    key={filter}
                    variant={riskFilter === filter ? "default" : "ghost"}
                    size="sm"
                    className={cn(
                      "h-7 text-xs capitalize",
                      riskFilter === filter && "bg-violet-600 hover:bg-violet-700"
                    )}
                    onClick={() => setRiskFilter(filter as any)}
                  >
                    {filter}
                    {filter !== "all" && (
                      <span className="ml-1 text-[10px]">
                        ({STABILITY_PREDICTIONS.filter(p => p.riskLevel === filter).length})
                      </span>
                    )}
                  </Button>
                ))}
              </div>
            </div>

            {/* Predictions List */}
            <ScrollArea className="flex-1">
              <div className="p-3 space-y-2">
                {filteredPredictions.map((pred) => (
                  <div
                    key={pred.id}
                    className={cn(
                      "p-3 rounded-lg border cursor-pointer transition-all hover:shadow-md",
                      selectedPrediction?.id === pred.id
                        ? "border-violet-300 bg-violet-50 ring-2 ring-violet-200"
                        : "border-zinc-200 bg-white hover:border-violet-200"
                    )}
                    onClick={() => {
                      setSelectedPrediction(pred)
                      setActiveView("details")
                    }}
                  >
                    <div className="flex items-start justify-between mb-2">
                      <div>
                        <div className="flex items-center gap-2">
                          <span className="font-mono text-xs text-zinc-500">{pred.formulaCode}</span>
                          <Badge className={cn("text-[10px] capitalize", getRiskBadgeStyle(pred.riskLevel))}>
                            {pred.riskLevel}
                          </Badge>
                        </div>
                        <p className="font-medium text-sm text-zinc-900 mt-0.5">{pred.parameter}</p>
                        <p className="text-xs text-zinc-500">{pred.formulaName}</p>
                      </div>
                      <div className="text-right">
                        <div className="flex items-center gap-1">
                          <Sparkles className="h-3 w-3 text-violet-500" />
                          <span className="text-xs font-medium text-violet-700">
                            {Math.round(pred.predictions[0]?.confidence * 100)}%
                          </span>
                        </div>
                        <p className="text-[10px] text-zinc-400">confidence</p>
                      </div>
                    </div>

                    {/* Mini chart */}
                    <div className="flex items-center justify-between mt-2">
                      <div className="text-xs">
                        <span className="text-zinc-500">Current: </span>
                        <span className="font-mono font-medium">{pred.currentValue}{pred.unit}</span>
                        <span className="text-zinc-400"> @ {pred.currentTimepoint}</span>
                      </div>
                      {pred.predictedFailureTimepoint && (
                        <div className="flex items-center gap-1 text-red-600">
                          <AlertTriangle className="h-3 w-3" />
                          <span className="text-[10px] font-medium">Fail @ {pred.predictedFailureTimepoint}</span>
                        </div>
                      )}
                    </div>

                    {/* Risk bar */}
                    <div className="mt-2 flex items-center gap-2">
                      <div className="flex-1 h-1.5 bg-zinc-100 rounded-full overflow-hidden">
                        <div
                          className={cn("h-full rounded-full", getRiskColor(pred.riskLevel))}
                          style={{ width: `${pred.riskScore}%` }}
                        />
                      </div>
                      <span className="text-[10px] text-zinc-500 font-medium">{pred.riskScore}%</span>
                    </div>
                  </div>
                ))}
              </div>
            </ScrollArea>
          </div>

          {/* Right Panel - Details */}
          <div className="flex-1 flex flex-col overflow-hidden bg-white">
            {selectedPrediction ? (
              <>
                {/* Prediction Header */}
                <div className="p-4 border-b border-zinc-200">
                  <div className="flex items-start justify-between">
                    <div>
                      <div className="flex items-center gap-3">
                        <h3 className="text-lg font-semibold text-zinc-900">{selectedPrediction.parameter}</h3>
                        <Badge className={cn("capitalize", getRiskBadgeStyle(selectedPrediction.riskLevel))}>
                          {selectedPrediction.riskLevel} risk
                        </Badge>
                        {selectedPrediction.predictedFailureTimepoint && (
                          <Badge className="bg-red-100 text-red-700 border-red-200">
                            <AlertTriangle className="h-3 w-3 mr-1" />
                            Failure predicted @ {selectedPrediction.predictedFailureTimepoint}
                          </Badge>
                        )}
                      </div>
                      <div className="flex items-center gap-4 mt-1 text-sm text-zinc-500">
                        <span className="font-mono">{selectedPrediction.formulaCode}</span>
                        <span>•</span>
                        <span>{selectedPrediction.formulaName}</span>
                        <span>•</span>
                        <span>{selectedPrediction.testType}</span>
                      </div>
                    </div>
                    <div className="flex items-center gap-2">
                      <div className="text-right">
                        <div className="flex items-center gap-1">
                          <Target className="h-4 w-4 text-violet-500" />
                          <span className="text-sm font-medium">{selectedPrediction.historicalAccuracy}%</span>
                        </div>
                        <p className="text-[10px] text-zinc-400">Model accuracy</p>
                      </div>
                    </div>
                  </div>
                </div>

                <ScrollArea className="flex-1 p-4">
                  <div className="grid gap-4 lg:grid-cols-2">
                    {/* Prediction Chart */}
                    <Card className="lg:col-span-2">
                      <CardHeader className="pb-2">
                        <div className="flex items-center justify-between">
                          <CardTitle className="text-sm font-medium flex items-center gap-2">
                            <LineChart className="h-4 w-4 text-violet-500" />
                            Stability Degradation Curve
                          </CardTitle>
                          <div className="flex items-center gap-4 text-xs">
                            <div className="flex items-center gap-1">
                              <div className="h-2 w-2 rounded-full bg-violet-500" />
                              <span className="text-zinc-500">Predicted</span>
                            </div>
                            <div className="flex items-center gap-1">
                              <div className="h-2 w-6 bg-green-100 border border-green-300 border-dashed" />
                              <span className="text-zinc-500">Spec range</span>
                            </div>
                            <div className="flex items-center gap-1">
                              <div className="h-2 w-6 bg-violet-100" />
                              <span className="text-zinc-500">Confidence band</span>
                            </div>
                          </div>
                        </div>
                      </CardHeader>
                      <CardContent>
                        <div className="flex items-center justify-center py-4">
                          <DegradationCurve prediction={selectedPrediction} />
                        </div>

                        {/* Prediction table */}
                        <div className="mt-4 border rounded-lg overflow-hidden">
                          <table className="w-full text-sm">
                            <thead>
                              <tr className="bg-zinc-50">
                                <th className="px-3 py-2 text-left text-xs font-medium text-zinc-500">Timepoint</th>
                                <th className="px-3 py-2 text-center text-xs font-medium text-zinc-500">Predicted Value</th>
                                <th className="px-3 py-2 text-center text-xs font-medium text-zinc-500">95% CI</th>
                                <th className="px-3 py-2 text-center text-xs font-medium text-zinc-500">Confidence</th>
                                <th className="px-3 py-2 text-center text-xs font-medium text-zinc-500">Status</th>
                              </tr>
                            </thead>
                            <tbody>
                              <tr className="border-t bg-violet-50">
                                <td className="px-3 py-2 font-medium">{selectedPrediction.currentTimepoint}</td>
                                <td className="px-3 py-2 text-center font-mono">{selectedPrediction.currentValue}{selectedPrediction.unit}</td>
                                <td className="px-3 py-2 text-center text-zinc-400">Actual</td>
                                <td className="px-3 py-2 text-center">100%</td>
                                <td className="px-3 py-2 text-center">
                                  <Badge className="bg-green-100 text-green-700 text-[10px]">In spec</Badge>
                                </td>
                              </tr>
                              {selectedPrediction.predictions.map((p, i) => {
                                const inSpec = p.value >= selectedPrediction.specification.min && p.value <= selectedPrediction.specification.max
                                return (
                                  <tr key={i} className="border-t">
                                    <td className="px-3 py-2 font-medium">{p.timepoint}</td>
                                    <td className="px-3 py-2 text-center font-mono">{p.value.toFixed(2)}{selectedPrediction.unit}</td>
                                    <td className="px-3 py-2 text-center text-zinc-500 text-xs">
                                      [{p.lowerBound.toFixed(2)} - {p.upperBound.toFixed(2)}]
                                    </td>
                                    <td className="px-3 py-2 text-center">
                                      <div className="flex items-center justify-center gap-1">
                                        <div className="w-12 h-1.5 bg-zinc-100 rounded-full overflow-hidden">
                                          <div
                                            className="h-full bg-violet-500 rounded-full"
                                            style={{ width: `${p.confidence * 100}%` }}
                                          />
                                        </div>
                                        <span className="text-xs">{Math.round(p.confidence * 100)}%</span>
                                      </div>
                                    </td>
                                    <td className="px-3 py-2 text-center">
                                      {inSpec ? (
                                        <Badge className="bg-green-100 text-green-700 text-[10px]">In spec</Badge>
                                      ) : (
                                        <Badge className="bg-red-100 text-red-700 text-[10px]">Out of spec</Badge>
                                      )}
                                    </td>
                                  </tr>
                                )
                              })}
                            </tbody>
                          </table>
                        </div>

                        {/* Spec info */}
                        <div className="mt-4 p-3 bg-zinc-50 rounded-lg">
                          <div className="flex items-center justify-between text-sm">
                            <span className="text-zinc-500">Specification:</span>
                            <span className="font-mono">
                              {selectedPrediction.specification.min} - {selectedPrediction.specification.max}{selectedPrediction.unit}
                              <span className="text-zinc-400 ml-2">(target: {selectedPrediction.specification.target}{selectedPrediction.unit})</span>
                            </span>
                          </div>
                          <div className="flex items-center justify-between text-sm mt-1">
                            <span className="text-zinc-500">Degradation rate:</span>
                            <span className="font-mono text-amber-600">-{selectedPrediction.degradationRate}% / month</span>
                          </div>
                        </div>
                      </CardContent>
                    </Card>

                    {/* Root Cause Analysis */}
                    <Card>
                      <CardHeader className="pb-2">
                        <CardTitle className="text-sm font-medium flex items-center gap-2">
                          <Zap className="h-4 w-4 text-amber-500" />
                          Root Cause Analysis
                        </CardTitle>
                        <CardDescription className="text-xs">AI-identified degradation factors</CardDescription>
                      </CardHeader>
                      <CardContent>
                        <RootCauseChart causes={selectedPrediction.rootCauses} />
                      </CardContent>
                    </Card>

                    {/* AI Recommendations */}
                    <Card>
                      <CardHeader className="pb-2">
                        <CardTitle className="text-sm font-medium flex items-center gap-2">
                          <Lightbulb className="h-4 w-4 text-green-500" />
                          AI Recommendations
                        </CardTitle>
                        <CardDescription className="text-xs">Suggested corrective actions</CardDescription>
                      </CardHeader>
                      <CardContent>
                        <div className="space-y-2">
                          {selectedPrediction.recommendations.map((rec, i) => (
                            <div
                              key={i}
                              className={cn(
                                "p-3 rounded-lg border",
                                getPriorityStyle(rec.priority)
                              )}
                            >
                              <div className="flex items-start justify-between">
                                <div className="flex items-start gap-2">
                                  <div className="mt-0.5">
                                    {rec.priority === "high" ? (
                                      <ChevronUp className="h-4 w-4 text-red-500" />
                                    ) : rec.priority === "medium" ? (
                                      <Minus className="h-4 w-4 text-amber-500" />
                                    ) : (
                                      <ChevronDown className="h-4 w-4 text-green-500" />
                                    )}
                                  </div>
                                  <div>
                                    <p className="text-sm font-medium">{rec.action}</p>
                                    <p className="text-xs text-zinc-500 mt-0.5">
                                      Expected: <span className="font-medium text-green-600">{rec.expectedImprovement}</span>
                                    </p>
                                  </div>
                                </div>
                                <Badge variant="outline" className="text-[10px]">
                                  {rec.effort} effort
                                </Badge>
                              </div>
                            </div>
                          ))}
                        </div>
                      </CardContent>
                    </Card>

                    {/* Similar Formulas */}
                    <Card>
                      <CardHeader className="pb-2">
                        <CardTitle className="text-sm font-medium flex items-center gap-2">
                          <GitCompare className="h-4 w-4 text-violet-500" />
                          Similar Formulas
                        </CardTitle>
                        <CardDescription className="text-xs">Historical outcomes for similar compositions</CardDescription>
                      </CardHeader>
                      <CardContent>
                        <div className="space-y-2">
                          {selectedPrediction.similarFormulas.map((formula, i) => (
                            <div
                              key={i}
                              className="flex items-center justify-between p-2 rounded-lg bg-zinc-50 border border-zinc-200"
                            >
                              <div className="flex items-center gap-3">
                                <div className={cn(
                                  "h-8 w-8 rounded-lg flex items-center justify-center",
                                  formula.outcome === "passed" ? "bg-green-100" : "bg-red-100"
                                )}>
                                  {formula.outcome === "passed" ? (
                                    <CheckCircle2 className="h-4 w-4 text-green-600" />
                                  ) : (
                                    <X className="h-4 w-4 text-red-600" />
                                  )}
                                </div>
                                <div>
                                  <p className="text-sm font-medium text-zinc-900">{formula.name}</p>
                                  <p className="text-xs text-zinc-500 font-mono">{formula.code}</p>
                                </div>
                              </div>
                              <div className="text-right">
                                <div className="flex items-center gap-1">
                                  <Layers className="h-3 w-3 text-zinc-400" />
                                  <span className="text-sm font-medium">{Math.round(formula.similarity * 100)}%</span>
                                </div>
                                <p className="text-[10px] text-zinc-400">similarity</p>
                              </div>
                            </div>
                          ))}
                        </div>
                        <div className="mt-3 p-2 bg-violet-50 rounded-lg border border-violet-100">
                          <div className="flex items-center gap-2">
                            <Info className="h-4 w-4 text-violet-500" />
                            <p className="text-xs text-violet-700">
                              <span className="font-medium">Pattern detected:</span> Similar formulas with {">"}90% similarity and failed outcomes
                              had inadequate antioxidant protection.
                            </p>
                          </div>
                        </div>
                      </CardContent>
                    </Card>

                    {/* Portfolio Risk Overview */}
                    <Card className="lg:col-span-2">
                      <CardHeader className="pb-2">
                        <CardTitle className="text-sm font-medium flex items-center gap-2">
                          <Shield className="h-4 w-4 text-red-500" />
                          Portfolio Stability Risk Overview
                        </CardTitle>
                        <CardDescription className="text-xs">Cross-formula stability risk assessment</CardDescription>
                      </CardHeader>
                      <CardContent>
                        <div className="grid gap-3 md:grid-cols-5">
                          {PORTFOLIO_RISKS.map((risk, i) => (
                            <div key={i} className="p-3 rounded-lg border border-zinc-200 bg-zinc-50">
                              <div className="flex items-center justify-between mb-2">
                                <span className="text-xs font-medium text-zinc-700 truncate">{risk.category}</span>
                                <Badge
                                  className={cn(
                                    "text-[10px]",
                                    risk.avgRiskScore >= 70 ? "bg-red-100 text-red-700" :
                                      risk.avgRiskScore >= 50 ? "bg-amber-100 text-amber-700" :
                                        "bg-green-100 text-green-700"
                                  )}
                                >
                                  {risk.avgRiskScore}%
                                </Badge>
                              </div>
                              <div className="flex items-end gap-1 text-lg font-bold text-zinc-900">
                                {risk.formulasAtRisk}
                                <span className="text-xs font-normal text-zinc-400 mb-0.5">/ {risk.totalFormulas}</span>
                              </div>
                              <p className="text-[10px] text-zinc-500">formulas at risk</p>
                              <div className="mt-2 pt-2 border-t border-zinc-200">
                                <p className="text-[10px] text-zinc-500">Revenue impact</p>
                                <p className="text-sm font-semibold text-red-600">€{(risk.potentialRevenueLoss / 1000).toFixed(0)}K</p>
                              </div>
                            </div>
                          ))}
                        </div>
                      </CardContent>
                    </Card>
                  </div>
                </ScrollArea>

                {/* Action Footer */}
                <div className="p-4 border-t border-zinc-200 bg-zinc-50">
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-4">
                      <Button variant="outline" className="gap-2">
                        <Play className="h-4 w-4" />
                        Run Simulation
                      </Button>
                      <Button variant="outline" className="gap-2">
                        <Download className="h-4 w-4" />
                        Export Analysis
                      </Button>
                    </div>
                    <div className="flex items-center gap-2">
                      <Button className="gap-2 bg-violet-600 hover:bg-violet-700">
                        <Lightbulb className="h-4 w-4" />
                        Apply Top Recommendation
                        <ArrowRight className="h-4 w-4" />
                      </Button>
                    </div>
                  </div>
                </div>
              </>
            ) : (
              <div className="flex-1 flex items-center justify-center">
                <div className="text-center">
                  <Brain className="h-16 w-16 text-zinc-200 mx-auto mb-4" />
                  <h3 className="text-lg font-medium text-zinc-700">Select a prediction</h3>
                  <p className="text-sm text-zinc-500 mt-1">
                    Click on a prediction from the list to view detailed analysis
                  </p>
                </div>
              </div>
            )}
          </div>
        </div>
      </DialogContent>
    </Dialog>
  )
}

// ============================================================================
// SPARKLINE COMPONENT
// ============================================================================

function Sparkline({ data, trend }: { data: number[]; trend?: 'stable' | 'increasing' | 'decreasing' }) {
  if (data.length === 0) return null

  const min = Math.min(...data)
  const max = Math.max(...data)
  const range = max - min || 1
  const height = 24
  const width = 60

  const points = data.map((value, index) => {
    const x = (index / (data.length - 1)) * width
    const y = height - ((value - min) / range) * height
    return `${x},${y}`
  }).join(' ')

  const trendColor = trend === 'stable' ? 'stroke-green-500' :
    trend === 'increasing' ? 'stroke-violet-500' :
      trend === 'decreasing' ? 'stroke-amber-500' : 'stroke-slate-400'

  return (
    <svg width={width} height={height} className="overflow-visible">
      <polyline
        fill="none"
        className={cn("stroke-2", trendColor)}
        points={points}
      />
      {/* Current value dot */}
      <circle
        cx={width}
        cy={height - ((data[data.length - 1] - min) / range) * height}
        r={3}
        className={cn("fill-current", trendColor.replace('stroke-', 'text-'))}
      />
    </svg>
  )
}

// ============================================================================
// AI PREDICTION OVERLAY
// ============================================================================

function AIPredictionBadge({ prediction }: { prediction: TestPrediction }) {
  return (
    <TooltipProvider>
      <Tooltip>
        <TooltipTrigger asChild>
          <div className="flex items-center gap-1.5 rounded-full bg-purple-100 px-2 py-0.5">
            <Sparkles className="h-3 w-3 text-purple-600" />
            <span className="text-xs font-medium text-purple-700">
              AI: {typeof prediction.predictedValue === 'number'
                ? prediction.predictedValue.toFixed(1)
                : prediction.predictedValue}
            </span>
            <span className="text-xs text-purple-500">
              ({Math.round(prediction.confidence * 100)}%)
            </span>
          </div>
        </TooltipTrigger>
        <TooltipContent>
          <div className="space-y-1">
            <p className="font-medium">AI Stability Prediction</p>
            <p className="text-xs text-zinc-500">{prediction.trend}</p>
            <p className="text-xs">Confidence: {Math.round(prediction.confidence * 100)}%</p>
          </div>
        </TooltipContent>
      </Tooltip>
    </TooltipProvider>
  )
}

// ============================================================================
// PHOTO GALLERY MATRIX
// ============================================================================

function PhotoGalleryMatrix({ test }: { test: Test }) {
  const timepoints = ['T0', 'T1M', 'T3M', 'T6M', 'T12M']

  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Camera className="h-5 w-5 text-zinc-600" />
            <CardTitle className="text-base">Visual Comparison</CardTitle>
          </div>
          <Button variant="ghost" size="sm">
            <Download className="mr-2 h-4 w-4" />
            Export All
          </Button>
        </div>
      </CardHeader>
      <CardContent>
        <div className="grid grid-cols-5 gap-2">
          {timepoints.map((tp) => {
            const photo = test.photos?.find(p => p.timepoint === tp)
            const isCompleted = test.schedule.find(s => s.timepoint === tp)?.status === 'completed'

            return (
              <div key={tp} className="space-y-1">
                <div className="text-center text-xs font-medium text-zinc-500">{tp}</div>
                <div className={cn(
                  "aspect-square rounded-lg border-2 border-dashed flex items-center justify-center overflow-hidden",
                  photo ? "border-transparent" :
                    isCompleted ? "border-zinc-300 bg-zinc-50" : "border-zinc-200 bg-zinc-50"
                )}>
                  {photo ? (
                    <div className="group relative h-full w-full cursor-pointer">
                      <div className="h-full w-full bg-gradient-to-br from-slate-200 to-slate-300" />
                      <div className="absolute inset-0 flex items-center justify-center bg-black/50 opacity-0 transition-opacity group-hover:opacity-100">
                        <Eye className="h-5 w-5 text-white" />
                      </div>
                    </div>
                  ) : isCompleted ? (
                    <ImageIcon className="h-6 w-6 text-zinc-300" />
                  ) : (
                    <Clock className="h-6 w-6 text-zinc-200" />
                  )}
                </div>
              </div>
            )
          })}
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// RESULTS TABLE WITH SPARKLINES
// ============================================================================

function ResultsTable({ test }: { test: Test }) {
  // Group results by parameter
  const parameters = [...new Set(test.results.map(r => r.parameter))]

  const getResultsForParameter = (param: string) => {
    return test.results
      .filter(r => r.parameter === param)
      .sort((a, b) => {
        const order = ['T0', 'T1M', 'T3M', 'T6M', 'T12M']
        return order.indexOf(a.timepoint) - order.indexOf(b.timepoint)
      })
  }

  const getTrend = (results: TestResult[]) => {
    if (results.length < 2) return 'stable'
    const last = results[results.length - 1]
    return last.trend || 'stable'
  }

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <BarChart3 className="h-5 w-5 text-zinc-600" />
            <CardTitle className="text-base">Test Results</CardTitle>
          </div>
          <Badge variant="outline" className="gap-1">
            <Sparkles className="h-3 w-3 text-purple-500" />
            AI Predictions Active
          </Badge>
        </div>
      </CardHeader>
      <CardContent className="p-0">
        <table className="w-full">
          <thead>
            <tr className="border-b border-zinc-200 bg-zinc-50">
              <th className="px-4 py-3 text-left text-sm font-medium text-zinc-600">Parameter</th>
              <th className="px-4 py-3 text-center text-sm font-medium text-zinc-600">T0</th>
              <th className="px-4 py-3 text-center text-sm font-medium text-zinc-600">T1M</th>
              <th className="px-4 py-3 text-center text-sm font-medium text-zinc-600">T3M</th>
              <th className="px-4 py-3 text-center text-sm font-medium text-zinc-600">
                T6M
                <span className="ml-1 text-xs text-purple-500">(Pred)</span>
              </th>
              <th className="px-4 py-3 text-center text-sm font-medium text-zinc-600">Trend</th>
              <th className="px-4 py-3 text-center text-sm font-medium text-zinc-600">Status</th>
            </tr>
          </thead>
          <tbody>
            {parameters.map((param) => {
              const results = getResultsForParameter(param)
              const trend = getTrend(results)
              const prediction = test.predictions?.find(p => p.parameter === param)
              const numericResults = results
                .map(r => typeof r.value === 'number' ? r.value : null)
                .filter((v): v is number => v !== null)

              const latestResult = results[results.length - 1]
              const overallStatus = results.every(r => r.status === 'pass') ? 'pass' :
                results.some(r => r.status === 'fail') ? 'fail' : 'warning'

              return (
                <tr key={param} className="border-b border-zinc-100 hover:bg-zinc-50">
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-2">
                      {param === 'pH' ? <Droplets className="h-4 w-4 text-violet-500" /> :
                        param === 'Viscosity' ? <Activity className="h-4 w-4 text-purple-500" /> :
                          param === 'Color' ? <Thermometer className="h-4 w-4 text-amber-500" /> :
                            <Microscope className="h-4 w-4 text-zinc-400" />}
                      <span className="font-medium">{param}</span>
                      {latestResult?.unit && (
                        <span className="text-xs text-zinc-400">({latestResult.unit})</span>
                      )}
                    </div>
                  </td>
                  {['T0', 'T1M', 'T3M'].map(tp => {
                    const result = results.find(r => r.timepoint === tp)
                    return (
                      <td key={tp} className="px-4 py-3 text-center">
                        {result ? (
                          <span className={cn(
                            "font-mono text-sm",
                            result.status === 'pass' ? 'text-zinc-700' :
                              result.status === 'fail' ? 'text-red-600' : 'text-amber-600'
                          )}>
                            {result.value}
                          </span>
                        ) : (
                          <span className="text-zinc-300">-</span>
                        )}
                      </td>
                    )
                  })}
                  <td className="px-4 py-3 text-center">
                    {prediction ? (
                      <AIPredictionBadge prediction={prediction} />
                    ) : (
                      <span className="text-zinc-300">-</span>
                    )}
                  </td>
                  <td className="px-4 py-3">
                    <div className="flex items-center justify-center gap-2">
                      {numericResults.length > 1 && (
                        <Sparkline data={numericResults} trend={trend} />
                      )}
                      {trend === 'stable' ? (
                        <Minus className="h-4 w-4 text-green-500" />
                      ) : trend === 'increasing' ? (
                        <TrendingUp className="h-4 w-4 text-violet-500" />
                      ) : (
                        <TrendingDown className="h-4 w-4 text-amber-500" />
                      )}
                    </div>
                  </td>
                  <td className="px-4 py-3 text-center">
                    {overallStatus === 'pass' ? (
                      <Badge className="bg-green-100 text-green-700">Pass</Badge>
                    ) : overallStatus === 'fail' ? (
                      <Badge className="bg-red-100 text-red-700">Fail</Badge>
                    ) : (
                      <Badge className="bg-amber-100 text-amber-700">Warning</Badge>
                    )}
                  </td>
                </tr>
              )
            })}
          </tbody>
        </table>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// TEST CARD
// ============================================================================

function TestCard({ test, isExpanded, onToggle }: {
  test: Test
  isExpanded: boolean
  onToggle: () => void
}) {
  const completedTimepoints = test.schedule.filter(s => s.status === 'completed').length
  const totalTimepoints = test.schedule.length
  const progress = (completedTimepoints / totalTimepoints) * 100

  const typeStyles = {
    stability: { icon: Activity, color: 'bg-violet-100 text-violet-600' },
    compatibility: { icon: Droplets, color: 'bg-purple-100 text-purple-600' },
    microbiological: { icon: Microscope, color: 'bg-green-100 text-green-600' },
    physicochemical: { icon: Thermometer, color: 'bg-amber-100 text-amber-600' },
    sensory: { icon: Eye, color: 'bg-pink-100 text-pink-600' },
    efficacy: { icon: TrendingUp, color: 'bg-violet-100 text-violet-600' },
  }

  const config = typeStyles[test.type] || typeStyles.stability
  const Icon = config.icon

  const hasWarnings = test.results.some(r => r.status === 'warning')
  const hasFails = test.results.some(r => r.status === 'fail')

  return (
    <Card className={cn(
      "transition-all",
      isExpanded && "ring-2 ring-violet-200"
    )}>
      {/* Header - Always visible */}
      <div
        className="flex cursor-pointer items-center justify-between p-4 hover:bg-zinc-50"
        onClick={onToggle}
      >
        <div className="flex items-center gap-4">
          <div className={cn("flex h-10 w-10 items-center justify-center rounded-lg", config.color)}>
            <Icon className="h-5 w-5" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <span className="font-mono text-sm text-zinc-500">{test.code}</span>
              <Badge variant="outline" className="capitalize">{test.type}</Badge>
              {hasFails && (
                <Badge className="bg-red-100 text-red-700">Issues</Badge>
              )}
              {hasWarnings && !hasFails && (
                <Badge className="bg-amber-100 text-amber-700">Warnings</Badge>
              )}
            </div>
            <p className="font-medium">{test.formula.name}</p>
          </div>
        </div>

        <div className="flex items-center gap-6">
          {/* Progress */}
          <div className="w-32 space-y-1">
            <div className="flex justify-between text-xs text-zinc-500">
              <span>{completedTimepoints}/{totalTimepoints} timepoints</span>
              <span>{Math.round(progress)}%</span>
            </div>
            <Progress value={progress} className="h-1.5" />
          </div>

          {/* Next timepoint */}
          <div className="text-right">
            {test.schedule.find(s => s.status === 'pending') && (
              <div className="flex items-center gap-2 text-sm">
                <Calendar className="h-4 w-4 text-zinc-400" />
                <span className="text-zinc-600">
                  Next: {test.schedule.find(s => s.status === 'pending')?.timepoint}
                </span>
              </div>
            )}
          </div>

          {/* AI Predictions indicator */}
          {test.predictions && test.predictions.length > 0 && (
            <div className="flex items-center gap-1 rounded-full bg-purple-100 px-2 py-1">
              <Brain className="h-4 w-4 text-purple-600" />
              <span className="text-xs font-medium text-purple-700">AI Active</span>
            </div>
          )}

          <ChevronDown className={cn(
            "h-5 w-5 text-zinc-400 transition-transform",
            isExpanded && "rotate-180"
          )} />
        </div>
      </div>

      {/* Expanded content */}
      {isExpanded && (
        <div className="border-t border-zinc-100 p-4 pt-2 space-y-4">
          <ResultsTable test={test} />
          {test.photos && test.photos.length > 0 && (
            <PhotoGalleryMatrix test={test} />
          )}
        </div>
      )}
    </Card>
  )
}

// ============================================================================
// MAIN PAGE
// ============================================================================

export default function TestsPage() {
  const [searchTerm, setSearchTerm] = useState('')
  const [activeTab, setActiveTab] = useState('all')
  const [expandedTests, setExpandedTests] = useState<Set<string>>(new Set(['t1']))
  const [showPredictions, setShowPredictions] = useState(false)

  const toggleExpanded = (id: string) => {
    setExpandedTests(prev => {
      const next = new Set(prev)
      if (next.has(id)) {
        next.delete(id)
      } else {
        next.add(id)
      }
      return next
    })
  }

  const filteredTests = mockTests.filter(test => {
    const matchesSearch = test.code.toLowerCase().includes(searchTerm.toLowerCase()) ||
      test.formula.name.toLowerCase().includes(searchTerm.toLowerCase())
    const matchesTab = activeTab === 'all' ||
      test.status === activeTab ||
      (activeTab === 'warnings' && test.results.some(r => r.status === 'warning' || r.status === 'fail'))
    return matchesSearch && matchesTab
  })

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-7xl space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-zinc-900">Stability & Quality Tests</h1>
            <p className="text-zinc-500">Track physical and chemical tests with AI predictions</p>
          </div>
          <Button className="gap-2">
            <Plus className="h-4 w-4" />
            New Test
          </Button>
        </div>

        {/* AI Insight Banner */}
        <Card className="border-zinc-200 bg-zinc-100">
          <CardContent className="flex items-center gap-4 p-4">
            <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-purple-100">
              <Brain className="h-6 w-6 text-purple-600" />
            </div>
            <div className="flex-1">
              <h3 className="font-semibold text-purple-900">Stability Predictor Active</h3>
              <p className="text-sm text-purple-700">
                AI is predicting T6M results based on T1M and T3M data with 85% average confidence.
              </p>
            </div>
            <Button
              variant="outline"
              className="border-purple-200 text-purple-700 hover:bg-purple-100"
              onClick={() => setShowPredictions(true)}
            >
              View All Predictions
              <ArrowUpRight className="ml-2 h-4 w-4" />
            </Button>
          </CardContent>
        </Card>

        {/* Stats */}
        <div className="grid gap-4 md:grid-cols-4">
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-violet-100">
                <TestTube2 className="h-6 w-6 text-violet-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">{mockTests.length}</p>
                <p className="text-sm text-zinc-500">Active Tests</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-green-100">
                <CheckCircle2 className="h-6 w-6 text-green-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockTests.filter(t => t.status === 'completed').length}
                </p>
                <p className="text-sm text-zinc-500">Completed</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-amber-100">
                <AlertTriangle className="h-6 w-6 text-amber-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockTests.filter(t => t.results.some(r => r.status === 'warning')).length}
                </p>
                <p className="text-sm text-zinc-500">With Warnings</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-purple-100">
                <Sparkles className="h-6 w-6 text-purple-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockTests.filter(t => t.predictions && t.predictions.length > 0).length}
                </p>
                <p className="text-sm text-zinc-500">AI Predictions</p>
              </div>
            </CardContent>
          </Card>
        </div>

        {/* Filters */}
        <div className="flex items-center justify-between gap-4">
          <Tabs value={activeTab} onValueChange={setActiveTab} className="w-auto">
            <TabsList>
              <TabsTrigger value="all">All Tests</TabsTrigger>
              <TabsTrigger value="in-progress">In Progress</TabsTrigger>
              <TabsTrigger value="completed">Completed</TabsTrigger>
              <TabsTrigger value="warnings" className="gap-1">
                <AlertTriangle className="h-3.5 w-3.5" />
                Issues
              </TabsTrigger>
            </TabsList>
          </Tabs>

          <div className="flex items-center gap-2">
            <div className="relative">
              <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-zinc-400" />
              <Input
                placeholder="Search tests..."
                className="w-64 pl-9"
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
              />
            </div>
            <Button variant="outline" size="icon">
              <Filter className="h-4 w-4" />
            </Button>
          </div>
        </div>

        {/* Tests List */}
        <div className="space-y-4">
          {filteredTests.map(test => (
            <TestCard
              key={test.id}
              test={test}
              isExpanded={expandedTests.has(test.id)}
              onToggle={() => toggleExpanded(test.id)}
            />
          ))}
        </div>

        {filteredTests.length === 0 && (
          <div className="flex flex-col items-center justify-center rounded-lg border-2 border-dashed border-zinc-200 py-12">
            <TestTube2 className="mb-4 h-12 w-12 text-zinc-300" />
            <h3 className="text-lg font-medium text-zinc-700">No tests found</h3>
            <p className="text-sm text-zinc-500">Try adjusting your search or filters</p>
          </div>
        )}
      </div>

      {/* AI Predictions Intelligence Center Modal */}
      <AIPredictionsIntelligenceCenter
        open={showPredictions}
        onClose={() => setShowPredictions(false)}
      />
    </div>
  )
}
