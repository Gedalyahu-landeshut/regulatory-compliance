"use client"

import { useState, useEffect, useCallback, useMemo } from "react"
import { toast } from "sonner"
import {
  getActiveComposition,
  getCompositionVersion,
  getCompositionVersionHistory,
  createComposition,
  createNewVersionFromExisting,
  activateComposition,
  deleteComposition,
  addSubstance,
  updateIngredient,
  deleteIngredient,
  updateAllergen,
  deleteAllergen,
  calculateTotalPercentage,
  calculateAllergenTotalPercentage,
  isAllergenResponse,
  type CompositionResponse,
  type CompositionVersionHistoryResponse,
  type IngredientCompositionResponse,
  type AllergenCompositionResponse,
  type CreateCompositionRequest,
  type AddSubstanceRequest,
  type UpdateIngredientRequest,
  type UpdateAllergenRequest,
  type CompositionStatus,
} from "@/domains/raw-materials/api/composition"
import type { SpringPageResponse } from "@/shared/types"

// ============================================================================
// Types
// ============================================================================

export interface UseCompositionReturn {
  // State
  composition: CompositionResponse | null
  ingredients: IngredientCompositionResponse[]
  allergens: AllergenCompositionResponse[]
  loading: boolean
  error: Error | null
  exists: boolean

  // Calculated values
  ingredientTotalPercentage: number
  allergenTotalPercentage: number
  isValid: boolean
  isDraft: boolean
  isActive: boolean

  // Version switching state
  viewingVersionId: string | null
  isViewingHistoricalVersion: boolean

  // Version management
  createFirstVersion: (comment: string) => Promise<CompositionResponse | null>
  createNewVersion: (comment: string) => Promise<CompositionResponse | null>
  activateCurrentVersion: () => Promise<CompositionResponse | null>
  deleteCurrentVersion: () => Promise<boolean>
  loadVersion: (compositionId: string) => Promise<void>
  switchToVersion: (versionId: string) => Promise<void>
  switchToLatestVersion: () => Promise<void>

  // Substance management
  addSubstanceToComposition: (data: AddSubstanceRequest) => Promise<boolean>
  updateIngredientEntry: (ingredientId: string, data: UpdateIngredientRequest) => Promise<boolean>
  deleteIngredientEntry: (ingredientId: string) => Promise<boolean>
  updateAllergenEntry: (allergenId: string, data: UpdateAllergenRequest) => Promise<boolean>
  deleteAllergenEntry: (allergenId: string) => Promise<boolean>
  toggleAllergenInMainIngredients: (allergenId: string, includeInMain: boolean) => Promise<boolean>

  // Utility
  refetch: () => Promise<void>
}

export interface UseCompositionHistoryReturn {
  versions: CompositionVersionHistoryResponse[]
  loading: boolean
  error: Error | null
  totalPages: number
  currentPage: number
  setPage: (page: number) => void
  refetch: () => Promise<void>
}

// ============================================================================
// Main Composition Hook
// ============================================================================

/**
 * Custom hook to manage raw material composition
 * Handles loading states, error states, version management, and CRUD operations
 *
 * @param rawMaterialId - The ID of the raw material
 * @returns Object with composition data and operations
 */
export function useComposition(rawMaterialId: string): UseCompositionReturn {
  const [composition, setComposition] = useState<CompositionResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [exists, setExists] = useState(false)
  const [viewingVersionId, setViewingVersionId] = useState<string | null>(null)
  const [latestCompositionId, setLatestCompositionId] = useState<string | null>(null)

  // Derived state
  const ingredients = useMemo(() => composition?.ingredients ?? [], [composition])
  const allergens = useMemo(() => composition?.allergens ?? [], [composition])

  const ingredientTotalPercentage = useMemo(
    () => calculateTotalPercentage(ingredients),
    [ingredients]
  )

  const allergenTotalPercentage = useMemo(
    () => calculateAllergenTotalPercentage(allergens),
    [allergens]
  )

  const isValid = useMemo(() => {
    // Composition is valid if ingredient total equals 100%
    const total = ingredientTotalPercentage
    return total >= 99.999999 && total <= 100.000001 // Allow for floating point precision
  }, [ingredientTotalPercentage])

  const isDraft = composition?.status === "DRAFT"
  const isActive = composition?.status === "ACTIVE"
  const isViewingHistoricalVersion = viewingVersionId !== null && viewingVersionId !== latestCompositionId

  // Fetch active composition from backend
  const fetchComposition = useCallback(async () => {
    if (!rawMaterialId) {
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)

      const data = await getActiveComposition(rawMaterialId)
      setComposition(data)
      setLatestCompositionId(data.id)
      setExists(true)
    } catch (err: any) {
      const status = err?.status ?? err?.response?.status

      // Handle 404 as "no composition exists yet"
      if (status === 404) {
        setComposition(null)
        setExists(false)
        setError(null) // Don't treat 404 as an error
      } else {
        setError(err instanceof Error ? err : new Error("Failed to fetch composition"))
        setComposition(null)
        setExists(false)
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  // Load a specific version
  const loadVersion = useCallback(async (compositionId: string) => {
    if (!rawMaterialId) return

    try {
      setLoading(true)
      setError(null)

      const data = await getCompositionVersion(rawMaterialId, compositionId)
      setComposition(data)
      setExists(true)
    } catch (err: any) {
      const errorMessage = err?.message || "Failed to load composition version"
      setError(err instanceof Error ? err : new Error(errorMessage))
      toast.error(errorMessage)
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  // Create first version (when no composition exists)
  const createFirstVersion = useCallback(async (comment: string): Promise<CompositionResponse | null> => {
    if (!rawMaterialId) return null

    try {
      setLoading(true)
      setError(null)

      const request: CreateCompositionRequest = { versionComment: comment }
      const createdData = await createComposition(rawMaterialId, request)

      // Auto-activate the newly created composition
      const activatedData = await activateComposition(rawMaterialId, createdData.id)

      setComposition(activatedData)
      setExists(true)
      toast.success("Composition created and activated successfully")
      return activatedData
    } catch (err: any) {
      const errorMessage = err?.message || "Failed to create composition"
      setError(err instanceof Error ? err : new Error(errorMessage))
      toast.error(errorMessage)
      return null
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  // Create new version from current
  const createNewVersion = useCallback(async (comment: string): Promise<CompositionResponse | null> => {
    if (!rawMaterialId || !composition) return null

    try {
      setLoading(true)
      setError(null)

      const request: CreateCompositionRequest = { versionComment: comment }
      const data = await createNewVersionFromExisting(rawMaterialId, composition.id, request)

      setComposition(data)
      toast.success(`Version ${data.versionNumber} created successfully`)
      return data
    } catch (err: any) {
      const errorMessage = err?.message || "Failed to create new version"
      setError(err instanceof Error ? err : new Error(errorMessage))
      toast.error(errorMessage)
      return null
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, composition])

  // Activate current draft version
  const activateCurrentVersion = useCallback(async (): Promise<CompositionResponse | null> => {
    if (!rawMaterialId || !composition || !isDraft) return null

    try {
      setLoading(true)
      setError(null)

      const data = await activateComposition(rawMaterialId, composition.id)

      setComposition(data)
      toast.success(`Version ${data.versionNumber} activated`)
      return data
    } catch (err: any) {
      const errorMessage = err?.message || "Failed to activate composition"
      setError(err instanceof Error ? err : new Error(errorMessage))
      toast.error(errorMessage)
      return null
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, composition, isDraft])

  // Delete current draft version
  const deleteCurrentVersion = useCallback(async (): Promise<boolean> => {
    if (!rawMaterialId || !composition || !isDraft) return false

    try {
      setLoading(true)
      setError(null)

      await deleteComposition(rawMaterialId, composition.id)

      // Refetch to get the previous active version (if any)
      await fetchComposition()
      toast.success("Draft composition deleted")
      return true
    } catch (err: any) {
      const errorMessage = err?.message || "Failed to delete composition"
      setError(err instanceof Error ? err : new Error(errorMessage))
      toast.error(errorMessage)
      return false
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, composition, isDraft, fetchComposition])

  // Add substance to composition
  const addSubstanceToComposition = useCallback(async (data: AddSubstanceRequest): Promise<boolean> => {
    if (!rawMaterialId || !composition) return false

    try {
      const result = await addSubstance(rawMaterialId, composition.id, data)

      // Update local state
      if (isAllergenResponse(result)) {
        setComposition(prev => prev ? {
          ...prev,
          allergens: [...prev.allergens, result],
        } : null)
        toast.success("Allergen added to composition")
      } else {
        setComposition(prev => prev ? {
          ...prev,
          ingredients: [...prev.ingredients, result],
        } : null)
        toast.success("Ingredient added to composition")
      }
      return true
    } catch {
      // Error toast is handled by api-client interceptor
      return false
    }
  }, [rawMaterialId, composition])

  // Update ingredient entry
  const updateIngredientEntry = useCallback(async (
    ingredientId: string,
    data: UpdateIngredientRequest
  ): Promise<boolean> => {
    if (!rawMaterialId || !composition) return false

    try {
      const updated = await updateIngredient(rawMaterialId, composition.id, ingredientId, data)

      // Update local state
      setComposition(prev => prev ? {
        ...prev,
        ingredients: prev.ingredients.map(ing =>
          ing.id === ingredientId ? updated : ing
        ),
      } : null)
      toast.success("Ingredient updated")
      return true
    } catch (err: any) {
      const errorMessage = err?.message || "Failed to update ingredient"
      toast.error(errorMessage)
      return false
    }
  }, [rawMaterialId, composition])

  // Delete ingredient entry
  const deleteIngredientEntry = useCallback(async (ingredientId: string): Promise<boolean> => {
    if (!rawMaterialId || !composition) return false

    try {
      await deleteIngredient(rawMaterialId, composition.id, ingredientId)

      // Update local state
      setComposition(prev => prev ? {
        ...prev,
        ingredients: prev.ingredients.filter(ing => ing.id !== ingredientId),
      } : null)
      toast.success("Ingredient removed")
      return true
    } catch (err: any) {
      const errorMessage = err?.message || "Failed to delete ingredient"
      toast.error(errorMessage)
      return false
    }
  }, [rawMaterialId, composition])

  // Update allergen entry
  const updateAllergenEntry = useCallback(async (
    allergenId: string,
    data: UpdateAllergenRequest
  ): Promise<boolean> => {
    if (!rawMaterialId || !composition) return false

    try {
      const updated = await updateAllergen(rawMaterialId, composition.id, allergenId, data)

      // Update local state
      setComposition(prev => prev ? {
        ...prev,
        allergens: prev.allergens.map(alg =>
          alg.id === allergenId ? updated : alg
        ),
      } : null)
      toast.success("Allergen updated")
      return true
    } catch (err: any) {
      const errorMessage = err?.message || "Failed to update allergen"
      toast.error(errorMessage)
      return false
    }
  }, [rawMaterialId, composition])

  // Delete allergen entry
  const deleteAllergenEntry = useCallback(async (allergenId: string): Promise<boolean> => {
    if (!rawMaterialId || !composition) return false

    try {
      await deleteAllergen(rawMaterialId, composition.id, allergenId)

      // Update local state
      setComposition(prev => prev ? {
        ...prev,
        allergens: prev.allergens.filter(alg => alg.id !== allergenId),
      } : null)
      toast.success("Allergen removed")
      return true
    } catch (err: any) {
      const errorMessage = err?.message || "Failed to delete allergen"
      toast.error(errorMessage)
      return false
    }
  }, [rawMaterialId, composition])

  // Toggle allergen between allergen table and main ingredients
  const toggleAllergenInMainIngredients = useCallback(async (
    allergenId: string,
    includeInMain: boolean
  ): Promise<boolean> => {
    if (!rawMaterialId || !composition) return false

    // MP-731: the three percentages are a replacement server-side, so the flag cannot travel on its
    // own — a body carrying only `includeInMainIngredients` clears the row's % used, % min and
    // % max as it moves it between tables. The hook holds the loaded composition, so it reads the
    // stored values off the row itself rather than trusting a caller to pass them. A row that is
    // not in the loaded composition is refused the same way any other failure here is, instead of
    // sending a partial body.
    const allergen = composition.allergens.find(alg => alg.id === allergenId)
    if (!allergen) {
      toast.error("Failed to toggle allergen")
      return false
    }

    try {
      // Update the allergen with new includeInMainIngredients flag
      await updateAllergen(rawMaterialId, composition.id, allergenId, {
        includeInMainIngredients: includeInMain,
        percentageUsed: allergen.percentageUsed ?? null,
        percentageMin: allergen.percentageMin ?? null,
        percentageMax: allergen.percentageMax ?? null,
      })

      // Refetch to get the updated state (substance may have moved tables)
      await fetchComposition()

      toast.success(includeInMain
        ? "Allergen moved to main ingredients"
        : "Allergen moved to allergen table"
      )
      return true
    } catch (err: any) {
      const errorMessage = err?.message || "Failed to toggle allergen"
      toast.error(errorMessage)
      return false
    }
  }, [rawMaterialId, composition, fetchComposition])

  // Move an allergen substance from ingredient table back to allergen table

  // Switch to a specific version
  const switchToVersion = useCallback(async (versionId: string) => {
    if (!rawMaterialId) return

    try {
      setLoading(true)
      setError(null)

      const data = await getCompositionVersion(rawMaterialId, versionId)
      setComposition(data)
      setViewingVersionId(versionId)
      
    } catch (err: any) {
      const errorMessage = err?.message || "Failed to load version"
      setError(err instanceof Error ? err : new Error(errorMessage))
      toast.error(errorMessage)
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  // Switch back to latest version
  const switchToLatestVersion = useCallback(async () => {
    setViewingVersionId(null)
    setComposition(null)
    await fetchComposition()
  }, [fetchComposition])

  // Initial fetch on mount or when rawMaterialId changes
  useEffect(() => {
    fetchComposition()
  }, [fetchComposition])

  return {
    // State
    composition,
    ingredients,
    allergens,
    loading,
    error,
    exists,

    // Calculated values
    ingredientTotalPercentage,
    allergenTotalPercentage,
    isValid,
    isDraft,
    isActive,

    // Version switching state
    viewingVersionId,
    isViewingHistoricalVersion,

    // Version management
    createFirstVersion,
    createNewVersion,
    activateCurrentVersion,
    deleteCurrentVersion,
    loadVersion,
    switchToVersion,
    switchToLatestVersion,

    // Substance management
    addSubstanceToComposition,
    updateIngredientEntry,
    deleteIngredientEntry,
    updateAllergenEntry,
    deleteAllergenEntry,
    toggleAllergenInMainIngredients,

    // Utility
    refetch: fetchComposition,
  }
}

// ============================================================================
// Version History Hook
// ============================================================================

/**
 * Custom hook to manage composition version history
 *
 * @param rawMaterialId - The ID of the raw material
 * @param pageSize - Number of versions per page (default: 10)
 * @returns Object with version history data and pagination
 */
export function useCompositionHistory(
  rawMaterialId: string,
  pageSize: number = 10
): UseCompositionHistoryReturn {
  const [versions, setVersions] = useState<CompositionVersionHistoryResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [totalPages, setTotalPages] = useState(0)
  const [currentPage, setCurrentPage] = useState(0)

  const fetchHistory = useCallback(async () => {
    if (!rawMaterialId) {
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)

      const response = await getCompositionVersionHistory(rawMaterialId, currentPage, pageSize)

      // Ensure totalPercentage is a number (safety check for undefined)
      const versionsSafe = response.content.map(v => ({
        ...v,
        totalPercentage: typeof v.totalPercentage === 'number' ? v.totalPercentage : 0,
      }))

      setVersions(versionsSafe)
      setTotalPages(response.totalPages)
    } catch (err: any) {
      const status = err?.status ?? err?.response?.status

      // Handle 404 as "no history exists"
      if (status === 404) {
        setVersions([])
        setTotalPages(0)
        setError(null)
      } else {
        setError(err instanceof Error ? err : new Error("Failed to fetch version history"))
        setVersions([])
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, currentPage, pageSize])

  const setPage = useCallback((page: number) => {
    setCurrentPage(page)
  }, [])

  // Fetch when rawMaterialId or page changes
  useEffect(() => {
    fetchHistory()
  }, [fetchHistory])

  return {
    versions,
    loading,
    error,
    totalPages,
    currentPage,
    setPage,
    refetch: fetchHistory,
  }
}
