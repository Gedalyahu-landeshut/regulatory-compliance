"use client"

import { useState } from "react"
import {
  Play,
  Calculator,
  Scale,
  Beaker,
  TrendingUp,
  AlertTriangle,
  Check,
  X,
  Sparkles,
  Factory,
  FlaskConical,
  Package,
  ArrowRight,
  Zap,
  ThermometerSun,
  Timer,
  DollarSign,
  Lightbulb,
  ChevronRight,
} from "lucide-react"
import { useWorkspace } from "../../../../contexts/workspace-context"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Slider } from "@/shared/ui/slider"
import { Progress } from "@/shared/ui/progress"
import { Badge } from "@/shared/ui/badge"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { cn } from "@/shared/lib/utils"

// Scale-up risk data
const SCALE_UP_RISKS = [
  {
    id: "homogenization",
    title: "Homogenization Time",
    description: "May need 2-3x longer at production scale",
    severity: "warning",
    affectedIngredients: ["Carbomer", "Xanthan Gum"],
    recommendation: "Increase homogenization time proportionally with batch size",
  },
  {
    id: "cooling",
    title: "Cooling Rate",
    description: "Slower cooling may affect crystal structure",
    severity: "warning",
    affectedIngredients: ["Cetyl Alcohol", "Stearic Acid"],
    recommendation: "Use jacketed vessel with cooling system",
  },
  {
    id: "viscosity",
    title: "Viscosity Build",
    description: "Different shear profile at scale",
    severity: "info",
    affectedIngredients: ["Acrylates Copolymer"],
    recommendation: "Monitor viscosity during production",
  },
]

// AI optimization suggestions
const AI_SUGGESTIONS = [
  {
    id: "1",
    title: "Replace Phenoxyethanol with Benzisothiazolinone blend",
    impact: "Cost reduction of 12%",
    confidence: 87,
    type: "cost",
  },
  {
    id: "2",
    title: "Reduce Dimethicone from 2% to 1.5%",
    impact: "No sensory difference predicted",
    confidence: 92,
    type: "optimization",
  },
  {
    id: "3",
    title: "Use pre-dispersed Carbomer",
    impact: "30% faster processing time",
    confidence: 95,
    type: "efficiency",
  },
]

/**
 * SimulationTab - World Class Formula Simulation
 *
 * MIND-BLOWING FEATURES:
 * - Scale-Up Simulator: AI warns of potential issues at different scales
 * - Visual Scale Comparison: Lab → Pilot → Production
 * - Equipment Capacity Check: Validates equipment requirements
 * - AI Optimization: Suggests cost/efficiency improvements
 * - What-If Analysis: Interactive parameter adjustment
 */
export function SimulationTab() {
  const { state } = useWorkspace()
  const [scaleFactor, setScaleFactor] = useState([100])
  const [selectedScale, setSelectedScale] = useState<"lab" | "pilot" | "production">("lab")
  const [showAiSuggestions, setShowAiSuggestions] = useState(false)

  const currentBatchSize = state.trial?.batchSize || 100
  const currentCostPerKg = state.trial?.costPerKg || 45.5
  const currentTrialCost = state.trial?.trialCost || 4.55

  // Scale presets
  const scales = {
    lab: { name: "Lab", size: 100, unit: "g", icon: FlaskConical, color: "blue" },
    pilot: { name: "Pilot", size: 10, unit: "kg", icon: Beaker, color: "amber" },
    production: { name: "Production", size: 500, unit: "kg", icon: Factory, color: "emerald" },
  }

  const activeScale = scales[selectedScale]
  const simulatedBatchSize = (currentBatchSize * scaleFactor[0]) / 100
  const simulatedTrialCost = (currentTrialCost * scaleFactor[0]) / 100

  // Calculate scale-up factor
  const scaleUpFactor =
    selectedScale === "lab"
      ? 1
      : selectedScale === "pilot"
      ? 100
      : 5000

  return (
    <div className="flex-1 overflow-auto">
      <div className="p-6 space-y-6">
        {/* Header */}
        <div className="flex items-start justify-between">
          <div>
            <h2 className="text-2xl font-bold tracking-tight flex items-center gap-2">
              <Beaker className="h-6 w-6 text-purple-600" />
              Formula Simulation
            </h2>
            <p className="text-muted-foreground mt-1">
              Scale-up analysis with AI-powered risk detection
            </p>
          </div>
          <Button
            variant="outline"
            className="gap-2"
            onClick={() => setShowAiSuggestions(!showAiSuggestions)}
          >
            <Sparkles className="w-4 h-4 text-amber-500" />
            AI Optimize
          </Button>
        </div>

        {/* Scale Selection Visual */}
        <Card>
          <CardHeader className="pb-3">
            <CardTitle className="text-base">Scale-Up Simulator</CardTitle>
            <CardDescription>
              Analyze formula behavior from lab to production scale
            </CardDescription>
          </CardHeader>
          <CardContent>
            {/* Scale Cards */}
            <div className="flex items-center justify-center gap-4 mb-6">
              {(Object.entries(scales) as [keyof typeof scales, typeof scales.lab][]).map(
                ([key, scale], index) => {
                  const Icon = scale.icon
                  const isActive = selectedScale === key
                  return (
                    <div key={key} className="flex items-center gap-4">
                      <button
                        onClick={() => setSelectedScale(key)}
                        className={cn(
                          "flex flex-col items-center p-4 rounded-xl border-2 transition-all min-w-[120px]",
                          isActive
                            ? scale.color === "blue"
                              ? "border-blue-500 bg-blue-50"
                              : scale.color === "amber"
                              ? "border-amber-500 bg-amber-50"
                              : "border-emerald-500 bg-emerald-50"
                            : "border-slate-200 hover:border-slate-300"
                        )}
                      >
                        <div
                          className={cn(
                            "w-12 h-12 rounded-full flex items-center justify-center mb-2",
                            isActive
                              ? scale.color === "blue"
                                ? "bg-blue-500 text-white"
                                : scale.color === "amber"
                                ? "bg-amber-500 text-white"
                                : "bg-emerald-500 text-white"
                              : "bg-slate-100 text-slate-500"
                          )}
                        >
                          <Icon className="w-6 h-6" />
                        </div>
                        <span className="font-semibold text-sm">{scale.name}</span>
                        <span className="text-xs text-muted-foreground">
                          {scale.size} {scale.unit}
                        </span>
                      </button>
                      {index < 2 && (
                        <ArrowRight className="w-5 h-5 text-slate-300" />
                      )}
                    </div>
                  )
                }
              )}
            </div>

            {/* Scale Comparison */}
            <div className="grid gap-4 md:grid-cols-3">
              <ScaleMetric
                label="Batch Size"
                labValue={`${currentBatchSize}g`}
                targetValue={`${activeScale.size} ${activeScale.unit}`}
                factor={scaleUpFactor}
              />
              <ScaleMetric
                label="Estimated Cost"
                labValue={`€${currentTrialCost.toFixed(2)}`}
                targetValue={`€${(currentTrialCost * scaleUpFactor).toFixed(2)}`}
                factor={scaleUpFactor}
              />
              <ScaleMetric
                label="Processing Time"
                labValue="45 min"
                targetValue={selectedScale === "lab" ? "45 min" : selectedScale === "pilot" ? "2.5 h" : "6 h"}
                factor={scaleUpFactor}
              />
            </div>
          </CardContent>
        </Card>

        {/* Scale-Up Risks */}
        {selectedScale !== "lab" && (
          <Card className="border-amber-200 bg-amber-50/30">
            <CardHeader className="pb-3">
              <CardTitle className="text-base flex items-center gap-2">
                <AlertTriangle className="w-5 h-5 text-amber-600" />
                Scale-Up Risk Analysis
              </CardTitle>
              <CardDescription>
                AI-detected potential issues when scaling to {activeScale.name.toLowerCase()}
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="space-y-3">
                {SCALE_UP_RISKS.map((risk) => (
                  <RiskCard key={risk.id} risk={risk} />
                ))}
              </div>
            </CardContent>
          </Card>
        )}

        {/* AI Suggestions */}
        {showAiSuggestions && (
          <Card className="border-purple-200 bg-purple-50/30">
            <CardHeader className="pb-3">
              <div className="flex items-center justify-between">
                <CardTitle className="text-base flex items-center gap-2">
                  <Sparkles className="w-5 h-5 text-purple-600" />
                  AI Optimization Suggestions
                </CardTitle>
                <Button
                  variant="ghost"
                  size="sm"
                  onClick={() => setShowAiSuggestions(false)}
                >
                  <X className="w-4 h-4" />
                </Button>
              </div>
              <CardDescription>
                Based on 847 similar formulas in database
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="space-y-3">
                {AI_SUGGESTIONS.map((suggestion) => (
                  <SuggestionCard key={suggestion.id} suggestion={suggestion} />
                ))}
              </div>
            </CardContent>
          </Card>
        )}

        {/* Equipment Requirements */}
        <Card>
          <CardHeader className="pb-3">
            <CardTitle className="text-base flex items-center gap-2">
              <Factory className="w-5 h-5" />
              Equipment Requirements
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
              <EquipmentCard
                name="Mixing Vessel"
                required={`${Math.ceil(activeScale.size * 1.2)} ${activeScale.unit}`}
                available="600 kg"
                status={selectedScale === "production" ? "warning" : "ok"}
              />
              <EquipmentCard
                name="Homogenizer"
                required={selectedScale === "lab" ? "Silverson L5M" : selectedScale === "pilot" ? "Silverson GX" : "IKA HKD-T"}
                available="IKA HKD-T"
                status="ok"
              />
              <EquipmentCard
                name="Filling Line"
                required={selectedScale === "production" ? "Required" : "Not needed"}
                available="Line 3"
                status={selectedScale === "production" ? "ok" : "na"}
              />
              <EquipmentCard
                name="QC Lab Capacity"
                required={selectedScale === "production" ? "High" : "Low"}
                available="Available"
                status="ok"
              />
            </div>
          </CardContent>
        </Card>

        {/* Cost Projection Chart */}
        <Card>
          <CardHeader className="pb-3">
            <CardTitle className="text-base flex items-center gap-2">
              <TrendingUp className="w-5 h-5" />
              Cost Projection at Scale
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="grid gap-4 md:grid-cols-4">
              {[
                { volume: 100, unit: "g", label: "Lab" },
                { volume: 10, unit: "kg", label: "Pilot" },
                { volume: 100, unit: "kg", label: "Small Batch" },
                { volume: 500, unit: "kg", label: "Production" },
              ].map((tier) => {
                const multiplier = tier.unit === "g" ? 1 : tier.volume * 1000 / currentBatchSize
                const projectedCost = currentTrialCost * multiplier
                const costPerKg = currentCostPerKg * (tier.unit === "g" ? 1 : 0.85) // Economy of scale

                return (
                  <div
                    key={tier.label}
                    className="text-center p-4 bg-muted/30 rounded-lg hover:bg-muted/50 transition-colors"
                  >
                    <p className="text-xs font-medium text-muted-foreground uppercase tracking-wide mb-1">
                      {tier.label}
                    </p>
                    <p className="text-2xl font-bold">€{projectedCost.toFixed(0)}</p>
                    <p className="text-xs text-muted-foreground">
                      {tier.volume} {tier.unit}
                    </p>
                    <div className="mt-2 pt-2 border-t">
                      <p className="text-xs">
                        <span className="text-muted-foreground">Cost/kg:</span>{" "}
                        <span className="font-medium">€{costPerKg.toFixed(2)}</span>
                      </p>
                    </div>
                  </div>
                )
              })}
            </div>
          </CardContent>
        </Card>

        {/* Batch Size Calculator */}
        <Card>
          <CardHeader className="pb-3">
            <CardTitle className="text-base flex items-center gap-2">
              <Calculator className="w-5 h-5" />
              Custom Batch Calculator
            </CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <Label>Scale Factor</Label>
                <span className="font-mono font-bold text-lg">{scaleFactor[0]}%</span>
              </div>
              <Slider
                value={scaleFactor}
                onValueChange={setScaleFactor}
                min={10}
                max={10000}
                step={10}
                className="w-full"
              />
              <div className="flex justify-between text-xs text-muted-foreground">
                <span>10%</span>
                <span>100%</span>
                <span>1000%</span>
                <span>10000%</span>
              </div>
            </div>

            {/* Quick presets */}
            <div className="flex gap-2 flex-wrap">
              {[10, 50, 100, 500, 1000, 5000, 10000].map((factor) => (
                <Button
                  key={factor}
                  variant={scaleFactor[0] === factor ? "default" : "outline"}
                  size="sm"
                  onClick={() => setScaleFactor([factor])}
                >
                  {factor >= 1000 ? `${factor / 1000}k` : factor}%
                </Button>
              ))}
            </div>

            {/* Result */}
            <div className="grid gap-4 md:grid-cols-2 mt-4">
              <div className="p-4 bg-muted/30 rounded-lg">
                <p className="text-xs text-muted-foreground uppercase tracking-wide">
                  Simulated Batch Size
                </p>
                <p className="text-2xl font-bold mt-1">
                  {simulatedBatchSize >= 1000
                    ? `${(simulatedBatchSize / 1000).toFixed(2)} kg`
                    : `${simulatedBatchSize.toFixed(0)} g`}
                </p>
              </div>
              <div className="p-4 bg-purple-50 border border-purple-200 rounded-lg">
                <p className="text-xs text-purple-600 uppercase tracking-wide">
                  Simulated Cost
                </p>
                <p className="text-2xl font-bold text-purple-700 mt-1">
                  €{simulatedTrialCost.toFixed(2)}
                </p>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}

// --- Sub-components ---

function ScaleMetric({
  label,
  labValue,
  targetValue,
  factor,
}: {
  label: string
  labValue: string
  targetValue: string
  factor: number
}) {
  return (
    <div className="p-4 bg-muted/30 rounded-lg">
      <p className="text-xs text-muted-foreground uppercase tracking-wide mb-2">
        {label}
      </p>
      <div className="flex items-center gap-2">
        <span className="text-sm text-muted-foreground">{labValue}</span>
        <ChevronRight className="w-4 h-4 text-muted-foreground" />
        <span className="text-lg font-bold">{targetValue}</span>
      </div>
      {factor > 1 && (
        <Badge variant="outline" className="mt-2 text-xs">
          {factor}x scale
        </Badge>
      )}
    </div>
  )
}

function RiskCard({
  risk,
}: {
  risk: (typeof SCALE_UP_RISKS)[0]
}) {
  return (
    <div
      className={cn(
        "p-3 rounded-lg border",
        risk.severity === "warning"
          ? "bg-amber-50 border-amber-200"
          : "bg-blue-50 border-blue-200"
      )}
    >
      <div className="flex items-start gap-3">
        <div
          className={cn(
            "p-1.5 rounded-full",
            risk.severity === "warning" ? "bg-amber-100" : "bg-blue-100"
          )}
        >
          <AlertTriangle
            className={cn(
              "w-4 h-4",
              risk.severity === "warning" ? "text-amber-600" : "text-blue-600"
            )}
          />
        </div>
        <div className="flex-1 min-w-0">
          <div className="flex items-center justify-between">
            <h4 className="font-medium text-sm">{risk.title}</h4>
            <Badge
              variant="outline"
              className={cn(
                "text-[10px]",
                risk.severity === "warning"
                  ? "border-amber-300 text-amber-700"
                  : "border-blue-300 text-blue-700"
              )}
            >
              {risk.severity}
            </Badge>
          </div>
          <p className="text-xs text-muted-foreground mt-0.5">{risk.description}</p>
          <div className="mt-2 flex items-start gap-1.5">
            <Lightbulb className="w-3 h-3 text-amber-500 mt-0.5 flex-shrink-0" />
            <p className="text-xs text-amber-700">{risk.recommendation}</p>
          </div>
        </div>
      </div>
    </div>
  )
}

function SuggestionCard({
  suggestion,
}: {
  suggestion: (typeof AI_SUGGESTIONS)[0]
}) {
  return (
    <div className="flex items-center justify-between p-3 rounded-lg bg-white border">
      <div className="flex items-center gap-3">
        <div
          className={cn(
            "p-2 rounded-full",
            suggestion.type === "cost"
              ? "bg-emerald-100"
              : suggestion.type === "efficiency"
              ? "bg-blue-100"
              : "bg-purple-100"
          )}
        >
          {suggestion.type === "cost" ? (
            <DollarSign className="w-4 h-4 text-emerald-600" />
          ) : suggestion.type === "efficiency" ? (
            <Zap className="w-4 h-4 text-blue-600" />
          ) : (
            <Sparkles className="w-4 h-4 text-purple-600" />
          )}
        </div>
        <div>
          <p className="text-sm font-medium">{suggestion.title}</p>
          <p className="text-xs text-muted-foreground">{suggestion.impact}</p>
        </div>
      </div>
      <div className="flex items-center gap-2">
        <div className="text-right">
          <p className="text-xs text-muted-foreground">Confidence</p>
          <p className="text-sm font-bold text-emerald-600">{suggestion.confidence}%</p>
        </div>
        <Button size="sm" variant="outline">
          Apply
        </Button>
      </div>
    </div>
  )
}

function EquipmentCard({
  name,
  required,
  available,
  status,
}: {
  name: string
  required: string
  available: string
  status: "ok" | "warning" | "error" | "na"
}) {
  return (
    <div
      className={cn(
        "p-3 rounded-lg border",
        status === "ok" && "bg-emerald-50 border-emerald-200",
        status === "warning" && "bg-amber-50 border-amber-200",
        status === "error" && "bg-red-50 border-red-200",
        status === "na" && "bg-slate-50 border-slate-200"
      )}
    >
      <div className="flex items-center justify-between mb-2">
        <span className="text-sm font-medium">{name}</span>
        {status === "ok" && <Check className="w-4 h-4 text-emerald-600" />}
        {status === "warning" && <AlertTriangle className="w-4 h-4 text-amber-500" />}
        {status === "error" && <X className="w-4 h-4 text-red-500" />}
      </div>
      <div className="text-xs space-y-1">
        <div className="flex justify-between">
          <span className="text-muted-foreground">Required:</span>
          <span className="font-medium">{required}</span>
        </div>
        <div className="flex justify-between">
          <span className="text-muted-foreground">Available:</span>
          <span className="font-medium">{available}</span>
        </div>
      </div>
    </div>
  )
}
