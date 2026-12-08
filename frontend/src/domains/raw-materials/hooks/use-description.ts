"use client"

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  getDescription,
  createDescription,
  updateDescription,
  deleteDescription,
  type RawMaterialDescription,
  type CreateDescriptionRequest,
  type UpdateDescriptionRequest,
} from "@/domains/raw-materials/api/descriptions"

// ============================================================================
// Types
// ============================================================================

interface UseDescriptionReturn {
  description: RawMaterialDescription | null
  loading: boolean
  error: Error | null
  exists: boolean
  refetch: () => Promise<void>
  createOrUpdateDescription: (data: CreateDescriptionRequest | UpdateDescriptionRequest) => Promise<void>
  removeDescription: () => Promise<void>
}

// ============================================================================
// Custom Hook - Following INCI Pattern
// ============================================================================

/**
 * Custom hook to manage raw material descriptions
 * Handles loading states, error states, and CRUD operations
 *
 * @param rawMaterialId - The ID of the raw material
 * @returns Object with description data and operations
 */
export function useDescription(rawMaterialId: string): UseDescriptionReturn {
  const [description, setDescription] = useState<RawMaterialDescription | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [exists, setExists] = useState(false)

  // Fetch description from backend
  const fetchDescription = useCallback(async () => {
    if (!rawMaterialId) {
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)

      const data = await getDescription(rawMaterialId)
      setDescription(data)
      setExists(true)
    } catch (err: any) {
      const status = err?.status ?? err?.response?.status

      // Handle 404 as "no description exists yet"
      if (status === 404) {
        setDescription(null)
        setExists(false)
        setError(null) // Don't treat 404 as an error for descriptions
      } else {
        setError(err instanceof Error ? err : new Error("Failed to fetch description"))
        setDescription(null)
        setExists(false)
        // Show error toast for non-404 errors
        toast.error(err?.message || "Failed to fetch description")
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  // Create or update description
  const createOrUpdateDescription = useCallback(async (
    data: CreateDescriptionRequest | UpdateDescriptionRequest
  ) => {
    try {
      setLoading(true)
      setError(null)

      let result: RawMaterialDescription

      if (exists && description) {
        // Update existing description
        result = await updateDescription(rawMaterialId, data as UpdateDescriptionRequest)
        toast.success("Description updated successfully")
      } else {
        // Create new description
        result = await createDescription(rawMaterialId, data as CreateDescriptionRequest)
        toast.success("Description created successfully")
        setExists(true)
      }

      setDescription(result)

      // Refetch to ensure we have the latest data
      await fetchDescription()
    } catch (err: any) {
      const errorMessage = err?.response?.data?.detail || err?.message || "Failed to save description"
      setError(err instanceof Error ? err : new Error(errorMessage))
      toast.error(errorMessage)
      throw err // Re-throw to allow component to handle if needed
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, exists, description, fetchDescription])

  // Delete description
  const removeDescription = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      await deleteDescription(rawMaterialId)

      setDescription(null)
      setExists(false)
      toast.success("Description deleted successfully")
    } catch (err: any) {
      const errorMessage = err?.response?.data?.detail || err?.message || "Failed to delete description"
      setError(err instanceof Error ? err : new Error(errorMessage))
      toast.error(errorMessage)
      throw err
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  // Initial fetch on mount or when rawMaterialId changes
  useEffect(() => {
    fetchDescription()
  }, [fetchDescription])

  return {
    description,
    loading,
    error,
    exists,
    refetch: fetchDescription,
    createOrUpdateDescription,
    removeDescription,
  }
}
