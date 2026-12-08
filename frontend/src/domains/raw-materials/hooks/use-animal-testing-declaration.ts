import { useEffect, useState, useCallback } from "react"
import {
  type RawMaterialTestingStatusResponse,
  type CreateRawMaterialTestingStatusRequest,
  type UpdateRawMaterialTestingStatusRequest,
  getAnimalTestingDeclaration,
  createAnimalTestingDeclaration,
  updateAnimalTestingDeclaration,
  deleteAnimalTestingDeclaration,
} from "../api/animal-testing-declaration"

export function useAnimalTestingDeclaration(rawMaterialId: string) {
  const [declaration, setDeclaration] = useState<RawMaterialTestingStatusResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [exists, setExists] = useState(false)

  const fetchDeclaration = useCallback(async () => {
    if (!rawMaterialId) {
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)
      const data = await getAnimalTestingDeclaration(rawMaterialId)
      setDeclaration(data)
      setExists(true)
    } catch (err: any) {
      const status = err?.status ?? err?.response?.status
      if (status === 404) {
        setDeclaration(null)
        setExists(false)
        setError(null)
      } else {
        if (err instanceof Error) {
          setError(err)
        } else {
          setError(new Error("Failed to fetch animal testing declaration"))
        }
        setDeclaration(null)
        setExists(false)
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  useEffect(() => {
    fetchDeclaration()
  }, [fetchDeclaration])

  const createOrUpdateDeclaration = async (
    data: CreateRawMaterialTestingStatusRequest | UpdateRawMaterialTestingStatusRequest
  ): Promise<RawMaterialTestingStatusResponse> => {
    if (exists) {
      const updated = await updateAnimalTestingDeclaration(rawMaterialId, data)
      setDeclaration(updated)
      return updated
    } else {
      const created = await createAnimalTestingDeclaration(
        rawMaterialId,
        data as CreateRawMaterialTestingStatusRequest
      )
      setDeclaration(created)
      setExists(true)
      return created
    }
  }

  const removeDeclaration = async (): Promise<void> => {
    await deleteAnimalTestingDeclaration(rawMaterialId)
    setDeclaration(null)
    setExists(false)
  }

  return {
    declaration,
    loading,
    error,
    exists,
    refetch: fetchDeclaration,
    createOrUpdateDeclaration,
    removeDeclaration,
  }
}
