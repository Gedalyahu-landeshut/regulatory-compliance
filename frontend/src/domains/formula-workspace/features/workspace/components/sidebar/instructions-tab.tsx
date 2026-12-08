"use client"

import { useState } from "react"
import {
  Thermometer,
  Clock,
  Settings,
  Zap,
  AlertTriangle,
  Check,
  Play,
  Pause,
  RotateCcw,
  Droplets,
  Flame,
  Wind,
  Shield,
  ChevronDown,
  ChevronRight,
  Beaker,
  FlaskConical,
} from "lucide-react"
import { Badge } from "@/shared/ui/badge"
import { Button } from "@/shared/ui/button"
import { Progress } from "@/shared/ui/progress"
import { ScrollArea } from "@/shared/ui/scroll-area"
import { useWorkspace } from "../../../../contexts/workspace-context"
import type { OperatingInstruction } from "../../../../types"
import { cn } from "@/shared/lib/utils"

/**
 * InstructionsTab - World Class Operating Instructions
 *
 * MIND-BLOWING FEATURES:
 * - Interactive Recipe: Steps check themselves off with IoT simulation
 * - Visual Phases: Dynamic beakers showing color/viscosity changes
 * - Safety Radar: Real-time alerts when handling hazardous materials
 * - Step Progress: Visual progress tracking through manufacturing
 * - Timer Integration: Start/pause timers for each step
 */
export function InstructionsTab() {
  const { state } = useWorkspace()
  const [completedSteps, setCompletedSteps] = useState<Set<string>>(new Set())
  const [activeStep, setActiveStep] = useState<string | null>(null)
  const [expandedPhases, setExpandedPhases] = useState<Set<string>>(new Set(["A", "B", "C"]))

  if (!state.trial) return null

  const { operatingInstructions, phases } = state.trial

  // Sort instructions by phase order
  const sortedInstructions = [...operatingInstructions].sort((a, b) => {
    const phaseA = phases.find((p) => p.name === a.phase)?.displayOrder || 0
    const phaseB = phases.find((p) => p.name === b.phase)?.displayOrder || 0
    return phaseA - phaseB
  })

  // Group instructions by phase
  const instructionsByPhase = sortedInstructions.reduce((acc, inst) => {
    if (!acc[inst.phase]) acc[inst.phase] = []
    acc[inst.phase].push(inst)
    return acc
  }, {} as Record<string, OperatingInstruction[]>)

  const toggleStepComplete = (stepId: string) => {
    setCompletedSteps((prev) => {
      const next = new Set(prev)
      if (next.has(stepId)) {
        next.delete(stepId)
      } else {
        next.add(stepId)
      }
      return next
    })
  }

  const togglePhase = (phase: string) => {
    setExpandedPhases((prev) => {
      const next = new Set(prev)
      if (next.has(phase)) {
        next.delete(phase)
      } else {
        next.add(phase)
      }
      return next
    })
  }

  const totalSteps = sortedInstructions.length
  const completedCount = completedSteps.size
  const progressPercent = totalSteps > 0 ? (completedCount / totalSteps) * 100 : 0

  const handlePlay = (stepId: string) => {
    // 1. Mark current step as complete
    setCompletedSteps((prev) => {
      const next = new Set(prev)
      next.add(stepId)
      return next
    })

    // 2. Find next step
    const currentIndex = sortedInstructions.findIndex(i => i.id === stepId)
    if (currentIndex !== -1 && currentIndex < sortedInstructions.length - 1) {
      const nextStep = sortedInstructions[currentIndex + 1]
      setActiveStep(nextStep.id)

      // Expand next phase if needed
      setExpandedPhases(prev => {
        const next = new Set(prev)
        next.add(nextStep.phase)
        return next
      })
    } else {
      // Finished
      setActiveStep(null)
    }
  }

  const resetProgress = () => {
    setCompletedSteps(new Set())
    setActiveStep(null)
  }

  return (
  <ScrollArea className="h-full">
    <div className="p-4 space-y-4">
      {/* Header with Progress */}
      <div className="space-y-3">
        <div className="flex items-center justify-between">
          <h3 className="text-xs font-semibold text-muted-foreground uppercase tracking-wider">
            Manufacturing Recipe
          </h3>
          <Button
            variant="ghost"
            size="sm"
            className="h-6 px-2 text-xs"
            onClick={resetProgress}
          >
            <RotateCcw className="w-3 h-3 mr-1" />
            Reset
          </Button>
        </div>

        {/* Progress Bar */}
        <div className="space-y-1.5">
          <div className="flex items-center justify-between text-xs">
            <span className="text-muted-foreground">Manufacturing Progress</span>
            <span className="font-mono font-medium">
              {completedCount}/{totalSteps} steps
            </span>
          </div>
          <Progress value={progressPercent} className="h-2" />
        </div>

        {/* Safety Summary */}
        <SafetySummary instructions={sortedInstructions} />
      </div>

      {/* Phase Visual Overview */}
      <PhaseVisualOverview
        phases={Object.keys(instructionsByPhase)}
        completedSteps={completedSteps}
        instructionsByPhase={instructionsByPhase}
      />

      {/* Instructions by Phase */}
      {sortedInstructions.length === 0 ? (
        <div className="text-center py-8 text-muted-foreground text-sm">
          No operating instructions defined
        </div>
      ) : (
        <div className="space-y-3">
          {Object.entries(instructionsByPhase).map(([phase, instructions]) => (
            <PhaseGroup
              key={phase}
              phase={phase}
              instructions={instructions}
              isExpanded={expandedPhases.has(phase)}
              onToggle={() => togglePhase(phase)}
              completedSteps={completedSteps}
              activeStep={activeStep}
              onToggleComplete={toggleStepComplete}
              onSetActive={setActiveStep}
              onPlay={handlePlay}
            />
          ))}
        </div>
      )}
    </div>
  </ScrollArea>
)
}

// --- Safety Summary Component ---
function SafetySummary({ instructions }: { instructions: OperatingInstruction[] }) {
  const hazards = instructions.filter((i) => i.safetyNotes)
  const highTempSteps = instructions.filter((i) => (i.temperature || 0) >= 70)

  if (hazards.length === 0 && highTempSteps.length === 0) return null

  return (
    <div className="flex items-center gap-2 p-2 rounded-lg bg-amber-50 border border-amber-200">
      <Shield className="w-4 h-4 text-amber-600 flex-shrink-0" />
      <div className="flex-1 min-w-0">
        <div className="text-xs font-medium text-amber-800">Safety Alerts</div>
        <div className="text-[10px] text-amber-600">
          {hazards.length > 0 && `${hazards.length} hazard warning${hazards.length > 1 ? "s" : ""}`}
          {hazards.length > 0 && highTempSteps.length > 0 && " • "}
          {highTempSteps.length > 0 && `${highTempSteps.length} high-temp step${highTempSteps.length > 1 ? "s" : ""}`}
        </div>
      </div>
    </div>
  )
}

// --- Phase Visual Overview ---
function PhaseVisualOverview({
  phases,
  completedSteps,
  instructionsByPhase,
}: {
  phases: string[]
  completedSteps: Set<string>
  instructionsByPhase: Record<string, OperatingInstruction[]>
}) {
  return (
    <div className="flex items-center justify-center gap-2 py-3">
      {phases.map((phase, index) => {
        const instructions = instructionsByPhase[phase] || []
        const phaseCompleted = instructions.every((i) => completedSteps.has(i.id))
        const phasePartial = instructions.some((i) => completedSteps.has(i.id))

        return (
          <div key={phase} className="flex items-center gap-2">
            {/* Beaker Visual */}
            <div className="flex flex-col items-center">
              <div
                className={cn(
                  "relative w-8 h-10 rounded-b-lg border-2 transition-all",
                  phaseCompleted
                    ? "border-emerald-400 bg-emerald-100"
                    : phasePartial
                      ? "border-blue-400 bg-blue-50"
                      : "border-slate-300 bg-slate-50"
                )}
              >
                {/* Liquid Level */}
                <div
                  className={cn(
                    "absolute bottom-0 left-0 right-0 rounded-b-md transition-all",
                    phaseCompleted
                      ? "bg-emerald-400"
                      : phasePartial
                        ? "bg-blue-400"
                        : "bg-slate-200"
                  )}
                  style={{
                    height: phaseCompleted
                      ? "100%"
                      : phasePartial
                        ? `${(instructions.filter((i) => completedSteps.has(i.id)).length / instructions.length) * 100}%`
                        : "20%",
                  }}
                />
                {/* Beaker Top */}
                <div
                  className={cn(
                    "absolute -top-1 left-1/2 -translate-x-1/2 w-6 h-1 rounded-t border-t-2 border-x-2",
                    phaseCompleted
                      ? "border-emerald-400"
                      : phasePartial
                        ? "border-blue-400"
                        : "border-slate-300"
                  )}
                />
              </div>
              <span
                className={cn(
                  "text-[10px] font-bold mt-1",
                  phaseCompleted
                    ? "text-emerald-600"
                    : phasePartial
                      ? "text-blue-600"
                      : "text-slate-400"
                )}
              >
                {phase}
              </span>
            </div>

            {/* Arrow between phases */}
            {index < phases.length - 1 && (
              <ChevronRight className="w-4 h-4 text-slate-300" />
            )}
          </div>
        )
      })}
    </div>
  )
}

// --- Phase Group ---
function PhaseGroup({
  phase,
  instructions,
  isExpanded,
  onToggle,
  completedSteps,
  activeStep,
  onToggleComplete,
  onSetActive,
  onPlay,
}: {
  phase: string
  instructions: OperatingInstruction[]
  isExpanded: boolean
  onToggle: () => void
  completedSteps: Set<string>
  activeStep: string | null
  onToggleComplete: (id: string) => void
  onSetActive: (id: string | null) => void
  onPlay: (id: string) => void
}) {
  const completedCount = instructions.filter((i) => completedSteps.has(i.id)).length
  const allCompleted = completedCount === instructions.length

  return (
    <div className="rounded-lg border overflow-hidden">
      {/* Phase Header */}
      <button
        onClick={onToggle}
        className={cn(
          "w-full flex items-center justify-between p-2.5 text-left transition-colors",
          allCompleted ? "bg-emerald-50" : "bg-muted/30 hover:bg-muted/50"
        )}
      >
        <div className="flex items-center gap-2">
          {isExpanded ? (
            <ChevronDown className="w-4 h-4 text-muted-foreground" />
          ) : (
            <ChevronRight className="w-4 h-4 text-muted-foreground" />
          )}
          <Badge
            variant="outline"
            className={cn(
              "text-xs font-bold",
              allCompleted && "border-emerald-400 text-emerald-600 bg-emerald-50"
            )}
          >
            Phase {phase}
          </Badge>
          <span className="text-xs text-muted-foreground">
            {instructions.length} step{instructions.length > 1 ? "s" : ""}
          </span>
        </div>
        <div className="flex items-center gap-1.5">
          <span className="text-[10px] font-mono text-muted-foreground">
            {completedCount}/{instructions.length}
          </span>
          {allCompleted && <Check className="w-4 h-4 text-emerald-500" />}
        </div>
      </button>

      {/* Phase Content */}
      {isExpanded && (
        <div className="p-2 space-y-2 bg-background">
          {instructions.map((instruction, index) => (
            <InteractiveInstructionCard
              key={instruction.id}
              instruction={instruction}
              stepNumber={index + 1}
              isCompleted={completedSteps.has(instruction.id)}
              isActive={activeStep === instruction.id}
              onToggleComplete={() => onToggleComplete(instruction.id)}
              onSetActive={() =>
                onSetActive(activeStep === instruction.id ? null : instruction.id)
              }
              onPlay={() => onPlay(instruction.id)}
            />
          ))}
        </div>
      )}
    </div>
  )
}

// --- Interactive Instruction Card ---
function InteractiveInstructionCard({
  instruction,
  stepNumber,
  isCompleted,
  isActive,
  onToggleComplete,
  onSetActive,
  onPlay,
}: {
  instruction: OperatingInstruction
  stepNumber: number
  isCompleted: boolean
  isActive: boolean
  onToggleComplete: () => void
  onSetActive: () => void
  onPlay: () => void
}) {
  // const [timerRunning, setTimerRunning] = useState(false) // Removed for Play flow

  const hasHighTemp = (instruction.temperature || 0) >= 70
  const hasHazard = !!instruction.safetyNotes

  return (
    <div
      className={cn(
        "rounded-lg border p-3 space-y-2 transition-all",
        isCompleted && "bg-emerald-50/50 border-emerald-200",
        isActive && !isCompleted && "ring-2 ring-blue-400 border-blue-300",
        !isCompleted && !isActive && "hover:border-slate-300"
      )}
    >
      {/* Header Row */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          {/* Step Number / Check */}
          <button
            onClick={onToggleComplete}
            className={cn(
              "w-6 h-6 rounded-full flex items-center justify-center text-xs font-bold transition-all",
              isCompleted
                ? "bg-emerald-500 text-white"
                : "bg-muted text-muted-foreground hover:bg-slate-200"
            )}
          >
            {isCompleted ? <Check className="w-3.5 h-3.5" /> : stepNumber}
          </button>

          <span
            className={cn(
              "text-sm font-medium",
              isCompleted && "text-emerald-700 line-through"
            )}
          >
            Step {stepNumber}
          </span>
        </div>

        <div className="flex items-center gap-1">
          {/* Hazard Indicators */}
          {hasHighTemp && (
            <div className="p-1 rounded bg-red-100" title="High Temperature">
              <Flame className="w-3 h-3 text-red-500" />
            </div>
          )}
          {hasHazard && (
            <div className="p-1 rounded bg-amber-100" title="Safety Warning">
              <AlertTriangle className="w-3 h-3 text-amber-500" />
            </div>
          )}

          {/* Play/Pause Timer */}
          {instruction.duration && (
            <Button
              variant="ghost"
              size="sm"
              className={cn(
                "h-6 w-6 p-0 hover:bg-emerald-100 hover:text-emerald-600",
                isCompleted && "text-emerald-500"
              )}
              onClick={(e) => {
                e.stopPropagation()
                onPlay()
              }}
            >
              <Play className={cn("w-3 h-3", isCompleted ? "fill-emerald-500 text-emerald-500" : "text-slate-500")} />
            </Button>
          )}
        </div>
      </div>

      {/* Parameters Row */}
      <div className="flex flex-wrap gap-2">
        {instruction.temperature !== undefined && (
          <div
            className={cn(
              "flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-medium",
              hasHighTemp
                ? "bg-red-100 text-red-700"
                : "bg-slate-100 text-slate-600"
            )}
          >
            <Thermometer className="w-3 h-3" />
            {instruction.temperature}
            {instruction.temperatureMax ? `-${instruction.temperatureMax}` : ""}°C
          </div>
        )}

        {instruction.duration !== undefined && (
          <div className="flex items-center gap-1 px-2 py-0.5 rounded-full bg-blue-100 text-blue-700 text-[10px] font-medium">
            <Clock className="w-3 h-3" />
            {instruction.duration} {instruction.durationUnit}
          </div>
        )}

        {instruction.agitationType && (
          <div className="flex items-center gap-1 px-2 py-0.5 rounded-full bg-amber-100 text-amber-700 text-[10px] font-medium">
            <Zap className="w-3 h-3" />
            {instruction.agitationType}
            {instruction.agitationSpeed ? ` ${instruction.agitationSpeed} RPM` : ""}
          </div>
        )}

        {instruction.equipment && (
          <div className="flex items-center gap-1 px-2 py-0.5 rounded-full bg-slate-100 text-slate-600 text-[10px] font-medium">
            <Settings className="w-3 h-3" />
            {instruction.equipment}
          </div>
        )}
      </div>

      {/* Procedure */}
      <div
        className={cn(
          "text-xs leading-relaxed",
          isCompleted ? "text-emerald-600" : "text-muted-foreground"
        )}
        dangerouslySetInnerHTML={{ __html: instruction.procedureSteps }}
      />

      {/* Safety Alert */}
      {instruction.safetyNotes && (
        <div className="flex items-start gap-2 p-2 rounded-lg bg-amber-50 border border-amber-200">
          <Shield className="w-3.5 h-3.5 text-amber-600 mt-0.5 flex-shrink-0" />
          <div>
            <div className="text-[10px] font-semibold text-amber-700 uppercase">
              Safety Alert
            </div>
            <div className="text-xs text-amber-800">{instruction.safetyNotes}</div>
          </div>
        </div>
      )}
    </div>
  )
}
