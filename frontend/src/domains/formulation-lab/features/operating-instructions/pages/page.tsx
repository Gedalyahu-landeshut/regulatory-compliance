"use client"

import { useState } from "react"
import {
  ClipboardList,
  Play,
  Pause,
  CheckCircle2,
  Clock,
  AlertTriangle,
  Thermometer,
  Timer,
  Beaker,
  Settings,
  ChevronRight,
  ChevronDown,
  Sparkles,
  Shield,
  Eye,
  Edit3,
  Download,
  Plus
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Progress } from "@/shared/ui/progress"
import { cn } from "@/shared/lib/utils"

// ============================================================================
// VISUAL PHASE BEAKER
// ============================================================================

function VisualPhaseBeaker({ phase, color, fill }: { phase: string; color: string; fill: number }) {
  return (
    <div className="relative flex flex-col items-center">
      <div className="relative h-24 w-16">
        {/* Beaker outline */}
        <svg viewBox="0 0 64 96" className="h-full w-full">
          <path
            d="M8 8 L8 80 Q8 88 16 88 L48 88 Q56 88 56 80 L56 8 L52 8 L52 76 Q52 80 48 80 L16 80 Q12 80 12 76 L12 8 Z"
            fill="none"
            stroke="#94a3b8"
            strokeWidth="2"
          />
          {/* Liquid fill */}
          <rect
            x="12"
            y={80 - fill * 0.72}
            width="40"
            height={fill * 0.72}
            fill={color}
            opacity="0.7"
          />
        </svg>
      </div>
      <Badge variant="outline" className="mt-2">{phase}</Badge>
    </div>
  )
}

// ============================================================================
// SAFETY RADAR
// ============================================================================

function SafetyRadar({ alerts }: { alerts: { type: string; message: string }[] }) {
  if (alerts.length === 0) return null

  return (
    <div className="rounded-lg border-2 border-amber-300 bg-amber-50 p-3 animate-pulse">
      <div className="flex items-center gap-2 text-amber-700">
        <Shield className="h-5 w-5" />
        <span className="font-medium">Safety Alert</span>
      </div>
      <div className="mt-2 space-y-1">
        {alerts.map((alert, i) => (
          <p key={i} className="text-sm text-amber-800">
            {alert.message}
          </p>
        ))}
      </div>
    </div>
  )
}

// ============================================================================
// INSTRUCTION STEP
// ============================================================================

function InstructionStep({ step, index, isActive, isCompleted, onToggle }: {
  step: {
    instruction: string
    phase: string
    temperature?: number
    duration?: number
    equipment?: string
    safetyNotes?: string[]
  }
  index: number
  isActive: boolean
  isCompleted: boolean
  onToggle: () => void
}) {
  const phaseColors: Record<string, string> = {
    A: '#3b82f6',
    B: '#f59e0b',
    C: '#10b981',
    D: '#8b5cf6',
  }

  return (
    <div className={cn(
      "relative rounded-lg border-2 p-4 transition-all",
      isActive ? "border-violet-400 bg-violet-50 shadow-lg" :
      isCompleted ? "border-green-200 bg-green-50" :
      "border-zinc-200 bg-white hover:border-zinc-300"
    )}>
      {/* Step indicator line */}
      <div className="absolute -left-4 top-0 bottom-0 w-8 flex flex-col items-center">
        <div className={cn(
          "flex h-8 w-8 items-center justify-center rounded-full border-2 font-bold",
          isCompleted ? "border-green-500 bg-green-500 text-white" :
          isActive ? "border-violet-500 bg-violet-500 text-white" :
          "border-zinc-300 bg-white text-zinc-500"
        )}>
          {isCompleted ? <CheckCircle2 className="h-5 w-5" /> : index + 1}
        </div>
        <div className={cn(
          "flex-1 w-0.5",
          isCompleted ? "bg-green-300" : "bg-zinc-200"
        )} />
      </div>

      <div className="ml-6">
        <div className="flex items-start justify-between">
          <div className="flex-1">
            <div className="flex items-center gap-2 mb-2">
              <Badge
                style={{ backgroundColor: phaseColors[step.phase] + '20', color: phaseColors[step.phase] }}
              >
                Phase {step.phase}
              </Badge>
              {step.temperature && (
                <Badge variant="outline" className="gap-1">
                  <Thermometer className="h-3 w-3" />
                  {step.temperature}°C
                </Badge>
              )}
              {step.duration && (
                <Badge variant="outline" className="gap-1">
                  <Timer className="h-3 w-3" />
                  {step.duration} min
                </Badge>
              )}
              {step.equipment && (
                <Badge variant="outline" className="gap-1">
                  <Settings className="h-3 w-3" />
                  {step.equipment}
                </Badge>
              )}
            </div>
            <p className="text-zinc-800">{step.instruction}</p>
          </div>
          <Button
            variant={isCompleted ? "outline" : isActive ? "default" : "ghost"}
            size="sm"
            onClick={onToggle}
          >
            {isCompleted ? (
              "Undo"
            ) : isActive ? (
              <>
                <CheckCircle2 className="mr-1 h-4 w-4" />
                Complete
              </>
            ) : (
              "Start"
            )}
          </Button>
        </div>

        {step.safetyNotes && step.safetyNotes.length > 0 && isActive && (
          <SafetyRadar alerts={step.safetyNotes.map(note => ({ type: 'warning', message: note }))} />
        )}
      </div>
    </div>
  )
}

// ============================================================================
// MAIN PAGE
// ============================================================================

export default function OperatingInstructionsPage() {
  const [currentStep, setCurrentStep] = useState(0)
  const [completedSteps, setCompletedSteps] = useState<Set<number>>(new Set())

  const steps = [
    {
      instruction: 'Weigh and combine water phase ingredients (Aqua, Glycerin, Xanthan Gum) in main vessel',
      phase: 'A',
      temperature: 25,
      duration: 5,
      equipment: 'Balance + Vessel',
    },
    {
      instruction: 'Heat water phase to 70°C while stirring at 200 RPM',
      phase: 'A',
      temperature: 70,
      duration: 15,
      equipment: 'Silverson Mixer',
    },
    {
      instruction: 'In separate vessel, melt oil phase ingredients (Cetearyl Alcohol, Emulsifier)',
      phase: 'B',
      temperature: 70,
      duration: 10,
      equipment: 'Oil Vessel',
    },
    {
      instruction: 'Add Phase B to Phase A slowly while homogenizing at 3000 RPM',
      phase: 'B',
      temperature: 70,
      duration: 10,
      equipment: 'Homogenizer',
      safetyNotes: ['Wear heat-resistant gloves', 'Ensure proper ventilation'],
    },
    {
      instruction: 'Cool mixture to 40°C while stirring at 100 RPM',
      phase: 'C',
      temperature: 40,
      duration: 20,
      equipment: 'Cooling System',
    },
    {
      instruction: 'Add preservative (Phenoxyethanol) and heat-sensitive actives',
      phase: 'C',
      temperature: 40,
      duration: 5,
      equipment: 'Balance',
      safetyNotes: ['Phenoxyethanol - eye irritant', 'Use protective eyewear'],
    },
    {
      instruction: 'Adjust pH to 5.5-6.5 if necessary',
      phase: 'D',
      temperature: 25,
      duration: 5,
      equipment: 'pH Meter',
    },
    {
      instruction: 'Final homogenization and quality check',
      phase: 'D',
      temperature: 25,
      duration: 5,
      equipment: 'QC Station',
    },
  ]

  const toggleStep = (index: number) => {
    if (completedSteps.has(index)) {
      const newCompleted = new Set(completedSteps)
      newCompleted.delete(index)
      setCompletedSteps(newCompleted)
      setCurrentStep(index)
    } else {
      const newCompleted = new Set(completedSteps)
      newCompleted.add(index)
      setCompletedSteps(newCompleted)
      if (index < steps.length - 1) {
        setCurrentStep(index + 1)
      }
    }
  }

  const progress = (completedSteps.size / steps.length) * 100

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-7xl space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-zinc-900">Operating Instructions</h1>
            <p className="text-zinc-500">Step-by-step manufacturing guide with safety alerts</p>
          </div>
          <div className="flex gap-2">
            <Button variant="outline" className="gap-2">
              <Download className="h-4 w-4" />
              Export PDF
            </Button>
            <Button variant="outline" className="gap-2">
              <Edit3 className="h-4 w-4" />
              Edit
            </Button>
          </div>
        </div>

        {/* Progress Overview */}
        <Card>
          <CardContent className="p-6">
            <div className="flex items-center justify-between mb-4">
              <div>
                <h2 className="text-lg font-semibold">Hydrating Day Cream - ECN-2024-001</h2>
                <p className="text-sm text-zinc-500">Batch: LAB-2024-0001 · 1 kg</p>
              </div>
              <div className="text-right">
                <p className="text-2xl font-bold text-violet-600">{Math.round(progress)}%</p>
                <p className="text-sm text-zinc-500">{completedSteps.size} of {steps.length} steps</p>
              </div>
            </div>
            <Progress value={progress} className="h-3" />
          </CardContent>
        </Card>

        {/* Main Content */}
        <div className="grid gap-6 lg:grid-cols-4">
          {/* Visual Phases */}
          <Card>
            <CardHeader className="pb-2">
              <CardTitle className="text-base">Visual Phases</CardTitle>
              <CardDescription>Dynamic phase visualization</CardDescription>
            </CardHeader>
            <CardContent>
              <div className="flex justify-around py-4">
                <VisualPhaseBeaker phase="A" color="#3b82f6" fill={completedSteps.size >= 2 ? 100 : completedSteps.size >= 1 ? 50 : 0} />
                <VisualPhaseBeaker phase="B" color="#f59e0b" fill={completedSteps.size >= 4 ? 100 : completedSteps.size >= 3 ? 50 : 0} />
                <VisualPhaseBeaker phase="C" color="#10b981" fill={completedSteps.size >= 6 ? 100 : completedSteps.size >= 5 ? 50 : 0} />
              </div>
              <div className="mt-4 space-y-2 text-xs text-zinc-500">
                <p>Phase A: Water phase (70%)</p>
                <p>Phase B: Oil phase (25%)</p>
                <p>Phase C: Cool-down additions (5%)</p>
              </div>
            </CardContent>
          </Card>

          {/* Instructions */}
          <div className="lg:col-span-3 space-y-4 pl-4">
            {steps.map((step, index) => (
              <InstructionStep
                key={index}
                step={step}
                index={index}
                isActive={currentStep === index && !completedSteps.has(index)}
                isCompleted={completedSteps.has(index)}
                onToggle={() => toggleStep(index)}
              />
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}
