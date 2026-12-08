"use client"

import * as React from "react"
import { ChevronLeft, ChevronRight, Check, FileText, Sparkles } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Badge } from "@/shared/ui/badge"
import { Progress } from "@/shared/ui/progress"
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/shared/ui/alert-dialog"
import { findComponentMapping } from "./endpoint-component-mapper"
import { cn } from "@/shared/lib/utils"

// ============================================================================
// Types
// ============================================================================

interface Extraction {
  endpoint_path: string
  extracted_data: any
  http_method: string
  reasoning: string
}

interface ExtractionWizardProps {
  extractions: Extraction[]
  rawMaterialId: string
  onComplete: () => void
  onCancel: () => void
}

/**
 * Group extractions by normalized endpoint path
 * This handles cases where multiple extractions exist for the same endpoint
 * (e.g., multiple sustainability components)
 */
function groupExtractionsByEndpoint(extractions: Extraction[]): Array<{
  endpoint: string
  extractions: Extraction[]
}> {
  const groups = new Map<string, Extraction[]>()

  for (const extraction of extractions) {
    const endpoint = extraction.endpoint_path
    if (!groups.has(endpoint)) {
      groups.set(endpoint, [])
    }
    groups.get(endpoint)!.push(extraction)
  }

  return Array.from(groups.entries()).map(([endpoint, items]) => ({
    endpoint,
    extractions: items,
  }))
}

// ============================================================================
// Generic Data Preview Component (for unmapped endpoints)
// ============================================================================

function DataPreview({ data, reasoning }: { data: any; reasoning: string }) {
  return (
    <div className="space-y-4">
      <div>
        <h4 className="text-sm font-semibold mb-2">Extracted Data:</h4>
        <pre className="bg-secondary p-4 rounded-lg text-xs overflow-x-auto border">
          {JSON.stringify(data, null, 2)}
        </pre>
      </div>
      <div>
        <h4 className="text-sm font-semibold mb-2">AI Reasoning:</h4>
        <p className="text-sm text-muted-foreground bg-secondary/50 p-3 rounded-lg border">
          {reasoning}
        </p>
      </div>
    </div>
  )
}

// ============================================================================
// Main Wizard Component
// ============================================================================

export function ExtractionWizard({
  extractions,
  rawMaterialId,
  onComplete,
  onCancel,
}: ExtractionWizardProps) {
  // Group extractions by endpoint to handle multiple items for same endpoint
  // Filter out any extractions that don't have a mapping (i.e., "Other" types)
  const groupedExtractions = React.useMemo(() => {
    // First filter out extractions without endpoint_path
    const validExtractions = extractions.filter(ext => {
      if (!ext.endpoint_path) {
        console.warn("Skipping extraction without endpoint_path:", ext)
        return false
      }
      return true
    })

    const grouped = groupExtractionsByEndpoint(validExtractions)
    return grouped.filter(group => {
      const mapping = findComponentMapping(group.extractions[0].endpoint_path)
      return mapping !== null // Only keep extractions that have a mapping
    })
  }, [extractions])

  const [currentStep, setCurrentStep] = React.useState(0)
  const [completedSteps, setCompletedSteps] = React.useState<Set<number>>(new Set())
  const [hasUnsavedChanges, setHasUnsavedChanges] = React.useState(false) // Start as false - will be set by components if needed
  const [showUnsavedDialog, setShowUnsavedDialog] = React.useState(false)
  const [pendingNavigation, setPendingNavigation] = React.useState<(() => void) | null>(null)

  const currentGroup = groupedExtractions[currentStep]
  const currentExtraction = currentGroup?.extractions[0] // Use first extraction for metadata
  const mapping = currentExtraction ? findComponentMapping(currentExtraction.endpoint_path) : null

  // Debug logging
  React.useEffect(() => {
    if (currentGroup) {
      console.log("Current extraction endpoint:", currentGroup.endpoint)
      console.log("Number of extractions:", currentGroup.extractions.length)
      console.log("Found mapping:", mapping)
      console.log("Component:", mapping?.component?.name)
    }
  }, [currentGroup, mapping])

  const progress = ((currentStep + 1) / groupedExtractions.length) * 100

  // Reset unsaved changes flag when step changes
  React.useEffect(() => {
    setHasUnsavedChanges(false)
  }, [currentStep])

  const handleNext = () => {
    console.log("➡️ Next clicked - hasUnsavedChanges:", hasUnsavedChanges)
    const navigate = () => {
      // Mark current step as completed
      setCompletedSteps((prev) => new Set(prev).add(currentStep))

      if (currentStep < groupedExtractions.length - 1) {
        setCurrentStep((prev) => prev + 1)
      } else {
        // All steps completed
        onComplete()
      }
    }

    if (hasUnsavedChanges) {
      console.log("⚠️ Showing unsaved changes dialog")
      setPendingNavigation(() => navigate)
      setShowUnsavedDialog(true)
    } else {
      console.log("✅ No unsaved changes, navigating")
      navigate()
    }
  }

  const handleBack = () => {
    const navigate = () => {
      if (currentStep > 0) {
        setCurrentStep((prev) => prev - 1)
      }
    }

    if (hasUnsavedChanges) {
      setPendingNavigation(() => navigate)
      setShowUnsavedDialog(true)
    } else {
      navigate()
    }
  }

  const handleSkip = () => {
    const navigate = () => {
      if (currentStep < groupedExtractions.length - 1) {
        setCurrentStep((prev) => prev + 1)
      } else {
        onComplete()
      }
    }

    if (hasUnsavedChanges) {
      setPendingNavigation(() => navigate)
      setShowUnsavedDialog(true)
    } else {
      navigate()
    }
  }

  const handleStepClick = (index: number) => {
    const navigate = () => {
      setCurrentStep(index)
    }

    if (hasUnsavedChanges && index !== currentStep) {
      setPendingNavigation(() => navigate)
      setShowUnsavedDialog(true)
    } else {
      navigate()
    }
  }

  const handleConfirmNavigation = () => {
    setHasUnsavedChanges(false)
    setShowUnsavedDialog(false)
    if (pendingNavigation) {
      pendingNavigation()
      setPendingNavigation(null)
    }
  }

  const handleCancelNavigation = () => {
    setShowUnsavedDialog(false)
    setPendingNavigation(null)
  }

  const handleDataSaved = () => {
    setHasUnsavedChanges(false)
  }

  if (!currentExtraction || !currentGroup) {
    return null
  }

  const ComponentToRender = mapping?.component

  return (
    <div className="flex flex-col h-full">
      {/* Header with Progress */}
      <div className="border-b pb-4 mb-4">
        <div className="flex items-center justify-between mb-2">
          <div className="flex items-center gap-2">
            <Sparkles className="h-5 w-5 text-primary" />
            <h3 className="text-lg font-semibold">AI Extraction Review</h3>
          </div>
          <Badge variant="outline">
            Step {currentStep + 1} of {extractions.length}
          </Badge>
        </div>
        <Progress value={progress} className="h-2" />
      </div>

      {/* Step Navigation Dots */}
      <div className="flex gap-2 mb-4 overflow-x-auto pb-2">
        {groupedExtractions.map((group, index) => {
          const stepMapping = findComponentMapping(group.extractions[0].endpoint_path)
          const isCompleted = completedSteps.has(index)
          const isCurrent = index === currentStep
          const count = group.extractions.length

          return (
            <button
              key={index}
              onClick={() => handleStepClick(index)}
              className={cn(
                "flex items-center gap-2 px-3 py-2 rounded-lg text-xs font-medium transition-colors whitespace-nowrap",
                isCurrent
                  ? "bg-primary text-primary-foreground"
                  : isCompleted
                  ? "bg-green-100 text-green-800 hover:bg-green-200"
                  : "bg-secondary hover:bg-secondary/80"
              )}
            >
              {isCompleted && <Check className="h-3 w-3" />}
              {index + 1}. {stepMapping?.title || "Other"}
              {count > 1 && <span className="ml-1 text-xs opacity-75">({count})</span>}
            </button>
          )
        })}
      </div>

      {/* Current Step Content */}
      <Card className="flex-1 overflow-hidden flex flex-col">
        <CardHeader>
          <div className="flex items-start justify-between">
            <div className="space-y-1">
              <CardTitle>{mapping?.title || "Data Extraction"}</CardTitle>
              <CardDescription>{mapping?.description || "Review extracted data"}</CardDescription>
            </div>
          </div>
        </CardHeader>

        <CardContent className="flex-1 overflow-y-auto">
          {(() => {
            console.log("Rendering decision:")
            console.log("  ComponentToRender exists:", !!ComponentToRender)
            console.log("  mapping?.getProps exists:", !!mapping?.getProps)
            console.log("  Will render component:", !!(ComponentToRender && mapping?.getProps))

            if (ComponentToRender && mapping?.getProps) {
              // For endpoints with multiple extractions, pass all extracted data
              const extractedDataArray = currentGroup.extractions.map(e => e.extracted_data)
              const props = mapping.getProps(
                currentGroup.extractions.length > 1 ? extractedDataArray : currentExtraction.extracted_data,
                rawMaterialId
              )
              console.log("  Props for component:", props)
              console.log("  Multiple extractions:", currentGroup.extractions.length > 1)

              return (
                <div className="space-y-4">
                  {/* Render the actual component with extracted data */}
                  <ComponentToRender
                    {...props}
                    onDataChange={() => {
                      console.log("🔄 onDataChange called for step", currentStep, "- component:", ComponentToRender.name)
                      setHasUnsavedChanges(true)
                    }}
                    onDataSaved={() => {
                      console.log("✅ onDataSaved called for step", currentStep)
                      handleDataSaved()
                    }}
                  />

                  {/* Show AI reasoning below the component */}
                  <div className="border-t pt-4">
                    <h4 className="text-sm font-semibold mb-2">AI Reasoning:</h4>
                    <div className="space-y-2">
                      {currentGroup.extractions.map((extraction, idx) => (
                        <p key={idx} className="text-sm text-muted-foreground bg-secondary/50 p-3 rounded-lg border">
                          {currentGroup.extractions.length > 1 && <strong>Entry {idx + 1}: </strong>}
                          {extraction.reasoning}
                        </p>
                      ))}
                    </div>
                  </div>
                </div>
              )
            } else {
              console.log("  Falling back to DataPreview")
              return (
                <DataPreview
                  data={currentExtraction.extracted_data}
                  reasoning={currentExtraction.reasoning}
                />
              )
            }
          })()}
        </CardContent>
      </Card>

      {/* Footer with Navigation Buttons */}
      <div className="flex items-center justify-between pt-4 border-t mt-4">
        <div className="flex gap-2">
          <Button variant="outline" onClick={onCancel}>
            Cancel
          </Button>
          <Button variant="ghost" onClick={handleSkip}>
            Skip
          </Button>
        </div>

        <div className="flex gap-2">
          <Button
            variant="outline"
            onClick={handleBack}
            disabled={currentStep === 0}
            className="gap-2"
          >
            <ChevronLeft className="h-4 w-4" />
            Back
          </Button>
          <Button onClick={handleNext} className="gap-2">
            {currentStep === groupedExtractions.length - 1 ? (
              <>
                Complete
                <Check className="h-4 w-4" />
              </>
            ) : (
              <>
                Next
                <ChevronRight className="h-4 w-4" />
              </>
            )}
          </Button>
        </div>
      </div>

      {/* Unsaved Changes Dialog */}
      <AlertDialog open={showUnsavedDialog} onOpenChange={setShowUnsavedDialog}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Unsaved Changes</AlertDialogTitle>
            <AlertDialogDescription>
              You have unsaved changes on this step. Are you sure you want to continue without saving?
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel onClick={handleCancelNavigation}>Stay on Page</AlertDialogCancel>
            <AlertDialogAction onClick={handleConfirmNavigation}>Continue Without Saving</AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  )
}
