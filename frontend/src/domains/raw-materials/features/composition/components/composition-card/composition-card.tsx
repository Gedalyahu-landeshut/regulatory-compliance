"use client"

import * as React from "react"
import {
  Plus,
  History,
  GitBranch,
  AlertTriangle,
  Loader2,
  X,
  FlaskConical,
} from "lucide-react"
import { toast } from "sonner"

import { useComposition } from "@/domains/raw-materials/hooks/composition"
import type {
  IngredientCompositionResponse,
  AllergenCompositionResponse,
  AddSubstanceRequest,
  UpdateIngredientRequest,
  UpdateAllergenRequest,
  CompositionVersionHistoryResponse,
} from "@/domains/raw-materials/api/composition"

import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Badge } from "@/shared/ui/badge"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Skeleton } from "@/shared/ui/skeleton"
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"

import { CompositionTable } from "./composition-table"
import { AddSubstanceDialog } from "./add-substance-dialog"
import { EditIngredientDialog } from "./edit-ingredient-dialog"
import { EditAllergenDialog } from "./edit-allergen-dialog"
import { CreateVersionDialog } from "./create-version-dialog"
import { VersionHistoryDialog } from "./version-history-dialog"
import { VersionComparisonDialog } from "./version-comparison-dialog"
import { EmptyCompositionState } from "./empty-composition-state"
import { AllergenEntryDialog } from "./allergen-entry-dialog"


// Shimmer and glow animations
const shinyStyle = `
  @keyframes shimmer {
    0% {
      background-position: -1000px 0;
    }
    100% {
      background-position: 1000px 0;
    }
  }
  
  @keyframes glow-pulse {
    0%, 100% {
      box-shadow: 0 0 15px rgba(31, 41, 55, 0.6), 0 0 30px rgba(75, 85, 99, 0.4);
    }
    50% {
      box-shadow: 0 0 25px rgba(31, 41, 55, 0.8), 0 0 45px rgba(75, 85, 99, 0.6);
    }
  }
  
  .shimmer-button {
    background: linear-gradient(90deg, #374151, #4b5563, #374151);
    background-size: 1000px 100%;
    animation: shimmer 3s infinite, glow-pulse 2s ease-in-out infinite;
  }
`

if (typeof document !== 'undefined') {
  const style = document.createElement('style')
  style.innerHTML = shinyStyle
  document.head.appendChild(style)
}
// ============================================================================
// Types
// ============================================================================

interface CompositionCardProps {
  rawMaterialId: string
  /**
   * Fired whenever the active composition id changes (created, activated, switched).
   * Sibling cards (e.g. Impurities) can react without an extra fetch round-trip.
   */
  onActiveCompositionChange?: (compositionId: string | null) => void
}

// ============================================================================
// Component
// ============================================================================

export function CompositionCard({ rawMaterialId, onActiveCompositionChange }: CompositionCardProps) {
  // Composition state from hook
  const {
    composition,
    ingredients,
    allergens,
    loading,
    error,
    exists,
    ingredientTotalPercentage,
    allergenTotalPercentage,
    isValid,
    isDraft,
    isActive,
    viewingVersionId,
    isViewingHistoricalVersion,
    createFirstVersion,
    createNewVersion,
    activateCurrentVersion,
    switchToVersion,
    switchToLatestVersion,
    addSubstanceToComposition,
    updateIngredientEntry,
    deleteIngredientEntry,
    updateAllergenEntry,
    deleteAllergenEntry,
    toggleAllergenInMainIngredients,
    refetch,
  } = useComposition(rawMaterialId)

  // Notify parent when the active composition id changes so sibling cards
  // (Impurities) can refresh without polling or remounting.
  const compositionId = composition?.id ?? null
  React.useEffect(() => {
    onActiveCompositionChange?.(compositionId)
  }, [compositionId, onActiveCompositionChange])

  // Dialog states
  const [isAddDialogOpen, setIsAddDialogOpen] = React.useState(false)
  const [isEditIngredientDialogOpen, setIsEditIngredientDialogOpen] = React.useState(false)
  const [isEditAllergenDialogOpen, setIsEditAllergenDialogOpen] = React.useState(false)
  const [isVersionDialogOpen, setIsVersionDialogOpen] = React.useState(false)
  const [isHistoryDialogOpen, setIsHistoryDialogOpen] = React.useState(false)
  const [isComparisonDialogOpen, setIsComparisonDialogOpen] = React.useState(false)
  const [isAllergenEntryDialogOpen, setIsAllergenEntryDialogOpen] = React.useState(false)

  // Comparison state
  const [comparisonVersions, setComparisonVersions] = React.useState<{
    versionToCompare: CompositionVersionHistoryResponse | null
    latestVersion: CompositionVersionHistoryResponse | null
  }>({ versionToCompare: null, latestVersion: null })

  // Selected entries for editing
  const [selectedIngredient, setSelectedIngredient] = React.useState<IngredientCompositionResponse | null>(null)
  const [selectedAllergen, setSelectedAllergen] = React.useState<AllergenCompositionResponse | null>(null)

  // Handlers
  const handleAddSubstance = React.useCallback(async (data: AddSubstanceRequest) => {
    const success = await addSubstanceToComposition(data)
    if (success) {
      setIsAddDialogOpen(false)
    }
    return success
  }, [addSubstanceToComposition])

  const handleEditIngredient = React.useCallback((ingredient: IngredientCompositionResponse) => {
    setSelectedIngredient(ingredient)
    setIsEditIngredientDialogOpen(true)
  }, [])

  const handleUpdateIngredient = React.useCallback(async (data: UpdateIngredientRequest) => {
    if (!selectedIngredient) return false
    const success = await updateIngredientEntry(selectedIngredient.id, data)
    if (success) {
      setIsEditIngredientDialogOpen(false)
      setSelectedIngredient(null)
    }
    return success
  }, [selectedIngredient, updateIngredientEntry])

  const handleDeleteIngredient = React.useCallback(async (ingredientId: string) => {
    return deleteIngredientEntry(ingredientId)
  }, [deleteIngredientEntry])

  const handleEditAllergen = React.useCallback((allergen: AllergenCompositionResponse) => {
    setSelectedAllergen(allergen)
    setIsEditAllergenDialogOpen(true)
  }, [])

  const handleUpdateAllergen = React.useCallback(async (data: UpdateAllergenRequest) => {
    if (!selectedAllergen) return false
    const success = await updateAllergenEntry(selectedAllergen.id, data)
    if (success) {
      setIsEditAllergenDialogOpen(false)
      setSelectedAllergen(null)
    }
    return success
  }, [selectedAllergen, updateAllergenEntry])

  const handleDeleteAllergen = React.useCallback(async (allergenId: string) => {
    return deleteAllergenEntry(allergenId)
  }, [deleteAllergenEntry])

  const handleToggleAllergen = React.useCallback(async (allergenId: string, includeInMain: boolean) => {
    return toggleAllergenInMainIngredients(allergenId, includeInMain)
  }, [toggleAllergenInMainIngredients])

  const handleToggleIngredientAllergen = React.useCallback(async (ingredientId: string, data: { includeInAllergens: boolean }) => {
    // MP-731: the three percentages are a replacement server-side, so the flag cannot travel on its
    // own — a body carrying only `includeInAllergens` clears the row's % used, % min and % max as
    // it moves it to the allergen table. The ingredients are already loaded here, so the stored
    // values come off the row. (The `as any` this used to carry is what hid the missing fields from
    // the compiler.)
    const ingredient = ingredients.find((ing) => ing.id === ingredientId)
    if (!ingredient) return false

    const success = await updateIngredientEntry(ingredientId, {
      includeInAllergens: data.includeInAllergens,
      percentageUsed: ingredient.percentageUsed ?? null,
      percentageMin: ingredient.percentageMin ?? null,
      percentageMax: ingredient.percentageMax ?? null,
    })
    if (success) {
      await refetch()
    }
    return success
  }, [ingredients, updateIngredientEntry, refetch])

  const handleCreateVersion = React.useCallback(async (comment: string) => {
    const result = exists
      ? await createNewVersion(comment)
      : await createFirstVersion(comment)

    if (result) {
      setIsVersionDialogOpen(false)
    }
    return !!result
  }, [exists, createFirstVersion, createNewVersion])

  const handleViewVersion = React.useCallback(async (versionId: string) => {
    await switchToVersion(versionId)
    setIsHistoryDialogOpen(false)
  }, [switchToVersion])

  const handleActivateVersion = React.useCallback(async () => {
    return activateCurrentVersion()
  }, [activateCurrentVersion])

  const handleCompareVersion = React.useCallback((
    versionToCompare: CompositionVersionHistoryResponse,
    latestVersion: CompositionVersionHistoryResponse
  ) => {
    setComparisonVersions({ versionToCompare, latestVersion })
    setIsComparisonDialogOpen(true)
  }, [])

  // Loading state
  if (loading && !composition) {
    return (
      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-48" />
          <Skeleton className="h-4 w-96 mt-2" />
        </CardHeader>
        <CardContent>
          <Skeleton className="h-64 w-full" />
        </CardContent>
      </Card>
    )
  }

  // Error state
  if (error) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Composition</CardTitle>
        </CardHeader>
        <CardContent>
          <Alert className="bg-red-50 border-red-200">
            <AlertTriangle className="h-4 w-4 text-red-600" />
            <AlertDescription className="text-red-800">
              Failed to load composition: {error.message}
            </AlertDescription>
          </Alert>
          <Button onClick={refetch} className="mt-4">
            Retry
          </Button>
        </CardContent>
      </Card>
    )
  }

  // Empty state - no composition exists
  if (!exists || !composition) {
    return (
      <EmptyCompositionState
        onCreateVersion={() => setIsVersionDialogOpen(true)}
        isOpen={isVersionDialogOpen}
        onOpenChange={setIsVersionDialogOpen}
        onSubmit={handleCreateVersion}
      />
    )
  }

  return (
    <>
      <Card>
        <CardHeader>
          <div className="flex items-start justify-between">
            <div className="flex-1">
              <div className="flex items-center gap-3 flex-wrap">
                <CardTitle>Composition</CardTitle>
                <Badge variant="outline" className="gap-1">
                  <GitBranch className="h-3 w-3" />
                  Version {composition.versionNumber}
                </Badge>
                <Badge
                  variant={isDraft ? "secondary" : isActive ? "default" : "outline"}
                  className={
                    isDraft
                      ? "bg-amber-100 text-amber-800"
                      : isActive
                        ? "bg-green-100 text-green-800"
                        : "bg-slate-100 text-slate-600"
                  }
                >
                  {composition.status}
                </Badge>
                {isViewingHistoricalVersion && (
                  <TooltipProvider>
                    <Tooltip>
                      <TooltipTrigger asChild>
                        <button
                          onClick={switchToLatestVersion}
                          className="shimmer-button inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-white text-xs font-bold transition-all duration-200 hover:scale-110 active:scale-95 cursor-pointer relative overflow-hidden group shadow-md border border-gray-700"
                        >
                          <span className="absolute inset-0 bg-gradient-to-r from-transparent via-gray-300 to-transparent opacity-0 group-hover:opacity-30 transition-opacity duration-500" />
                          <GitBranch className="h-3 w-3 relative z-10" />
                          <span className="relative z-10">Go to latest version</span>
                          <span className="relative z-10">⚡</span>
                        </button>
                      </TooltipTrigger>
                      <TooltipContent side="bottom" className="text-xs font-semibold">You&apos;re viewing v{composition.versionNumber} • Click to jump to latest version</TooltipContent>
                    </Tooltip>
                  </TooltipProvider>
                )}
              </div>
            </div>
            <div className="flex gap-2">
              <Button
                variant="outline"
                size="sm"
                className="gap-2"
                onClick={() => setIsHistoryDialogOpen(true)}
              >
                <History className="h-4 w-4" />
                History
              </Button>
              {exists && (isDraft || isActive) && !isViewingHistoricalVersion && (
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => setIsAllergenEntryDialogOpen(true)}
                  className="gap-2 text-orange-700 border-orange-200 hover:bg-orange-50"
                >
                  <FlaskConical className="h-4 w-4" />
                  Allergen Entry
                </Button>
              )}
              {exists && !isViewingHistoricalVersion && (
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => setIsVersionDialogOpen(true)}
                  className="gap-2"
                >
                  <GitBranch className="h-4 w-4" />
                  New Version
                </Button>
              )}
              {exists && (isDraft || isActive) && !isViewingHistoricalVersion && (
                <Button
                  onClick={() => setIsAddDialogOpen(true)}
                  size="sm"
                  className="gap-2"
                >
                  <Plus className="h-4 w-4" />
                  Add Substance
                </Button>
              )}
            </div>
          </div>
        </CardHeader>
        <CardContent>
          <CompositionTable
            ingredients={ingredients}
            allergens={allergens}
            ingredientTotalPercentage={ingredientTotalPercentage}
            allergenTotalPercentage={allergenTotalPercentage}
            isEditable={(isDraft || isActive) && !isViewingHistoricalVersion}
            onEditIngredient={handleEditIngredient}
            onEditAllergen={handleEditAllergen}
            onDeleteIngredient={handleDeleteIngredient}
            onDeleteAllergen={handleDeleteAllergen}
            onToggleAllergenInMain={handleToggleAllergen}
            onUpdateIngredient={handleToggleIngredientAllergen}
          />
        </CardContent>
      </Card>

      {/* Dialogs */}
      <AddSubstanceDialog
        open={isAddDialogOpen}
        onOpenChange={setIsAddDialogOpen}
        onSubmit={handleAddSubstance}
        existingSubstanceIds={[
          ...ingredients.map(i => i.substanceId),
          ...allergens.map(a => a.substanceId),
        ]}
      />

      <EditIngredientDialog
        open={isEditIngredientDialogOpen}
        onOpenChange={setIsEditIngredientDialogOpen}
        ingredient={selectedIngredient}
        onSubmit={handleUpdateIngredient}
      />

      <EditAllergenDialog
        open={isEditAllergenDialogOpen}
        onOpenChange={setIsEditAllergenDialogOpen}
        allergen={selectedAllergen}
        onSubmit={handleUpdateAllergen}
      />

      <CreateVersionDialog
        open={isVersionDialogOpen}
        onOpenChange={setIsVersionDialogOpen}
        onSubmit={handleCreateVersion}
        currentVersion={composition.versionNumber}
        isFirstVersion={false}
      />

      <VersionHistoryDialog
        open={isHistoryDialogOpen}
        onOpenChange={setIsHistoryDialogOpen}
        rawMaterialId={rawMaterialId}
        onViewVersion={handleViewVersion}
        onCompareVersion={handleCompareVersion}
      />

      <VersionComparisonDialog
        open={isComparisonDialogOpen}
        onOpenChange={setIsComparisonDialogOpen}
        rawMaterialId={rawMaterialId}
        versionToCompare={comparisonVersions.versionToCompare}
        latestVersion={comparisonVersions.latestVersion}
      />

      <AllergenEntryDialog
        open={isAllergenEntryDialogOpen}
        onOpenChange={setIsAllergenEntryDialogOpen}
        rawMaterialId={rawMaterialId}
        compositionId={composition.id}
        existingAllergens={allergens}
        onSaveComplete={refetch}
      />
    </>
  )
}
