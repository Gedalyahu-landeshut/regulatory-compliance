"use client"

import * as React from "react"
import { AlertTriangle, Plus } from "lucide-react"

import { useImpurityComposition } from "@/domains/raw-materials/hooks/composition/impurities-card"
import { getActiveComposition } from "@/domains/raw-materials/api/composition"
import type {
  ImpurityCompositionResponse,
  CreateImpurityCompositionRequest,
  UpdateImpurityCompositionRequest,
} from "@/domains/raw-materials/api/impurity-composition"

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Button } from "@/shared/ui/button"
import { Skeleton } from "@/shared/ui/skeleton"

import { ImpuritiesTable } from "./impurities-table"
import { AddEditImpurityDialog } from "./add-edit-impurity-dialog"

// ============================================================================
// Types
// ============================================================================

interface ImpuritiesCardProps {
  rawMaterialId: string
  /**
   * If provided by the parent (e.g. from CompositionCard), the card uses this
   * id directly and skips its own fetch. This makes the card update immediately
   * when the active composition changes, instead of waiting for a manual reload.
   */
  activeCompositionId?: string | null
}

// ============================================================================
// Component
// ============================================================================

/**
 * Smart component for managing impurities in a composition version
 *
 * Features:
 * - Display all impurities for the selected composition version
 * - Add new impurities via dialog
 * - Edit existing impurities (concentration, comment)
 * - Delete impurities with confirmation
 * - Pagination for large lists
 * - Loading and error states
 * - Auto-fetches active composition ID internally
 */
export function ImpuritiesCard({ rawMaterialId, activeCompositionId }: ImpuritiesCardProps) {
  // When the parent feeds us the active composition id we use it directly and
  // skip the self-fetch — that's what makes the card refresh immediately when
  // a composition is created or activated next to us.
  const isControlled = activeCompositionId !== undefined
  const [internalCompositionId, setInternalCompositionId] = React.useState<string | null>(null)
  const [compositionLoading, setCompositionLoading] = React.useState(!isControlled)

  React.useEffect(() => {
    if (isControlled) return

    let cancelled = false
    async function fetchActiveComposition() {
      try {
        setCompositionLoading(true)
        const composition = await getActiveComposition(rawMaterialId)
        if (!cancelled) setInternalCompositionId(composition.id)
      } catch {
        // No active composition exists - that's okay
        if (!cancelled) setInternalCompositionId(null)
      } finally {
        if (!cancelled) setCompositionLoading(false)
      }
    }
    fetchActiveComposition()
    return () => {
      cancelled = true
    }
  }, [rawMaterialId, isControlled])

  const compositionId = isControlled ? activeCompositionId ?? null : internalCompositionId

  const {
    impurities,
    loading,
    error,
    totalPages,
    totalElements,
    currentPage,
    setPage,
    refetch,
    createImpurity,
    updateImpurity,
    deleteImpurityById,
  } = useImpurityComposition(rawMaterialId, compositionId)

  // Dialog state
  const [isDialogOpen, setIsDialogOpen] = React.useState(false)
  const [editingImpurity, setEditingImpurity] = React.useState<ImpurityCompositionResponse | null>(null)
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  // Handle add new
  const handleAdd = React.useCallback(() => {
    setEditingImpurity(null)
    setIsDialogOpen(true)
  }, [])

  // Handle edit
  const handleEdit = React.useCallback((impurity: ImpurityCompositionResponse) => {
    setEditingImpurity(impurity)
    setIsDialogOpen(true)
  }, [])

  // Handle delete
  const handleDelete = React.useCallback(
    async (impurityId: string) => {
      return deleteImpurityById(impurityId)
    },
    [deleteImpurityById]
  )

  // Handle submit (create or update)
  const handleSubmit = React.useCallback(
    async (data: CreateImpurityCompositionRequest | UpdateImpurityCompositionRequest): Promise<boolean> => {
      setIsSubmitting(true)
      try {
        if (editingImpurity) {
          // Update
          const result = await updateImpurity(editingImpurity.id, data as UpdateImpurityCompositionRequest)
          if (result) {
            setIsDialogOpen(false)
            setEditingImpurity(null)
          }
          return !!result
        } else {
          // Create
          const result = await createImpurity(data as CreateImpurityCompositionRequest)
          if (result) {
            setIsDialogOpen(false)
          }
          return !!result
        }
      } finally {
        setIsSubmitting(false)
      }
    },
    [editingImpurity, createImpurity, updateImpurity]
  )

  // Loading state (composition or impurities)
  if (compositionLoading || (loading && impurities.length === 0)) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Impurities and Traces</CardTitle>
          <CardDescription>
            Manage impurities linked to the composition version
          </CardDescription>
        </CardHeader>
        <CardContent>
          <Skeleton className="h-64 w-full" />
        </CardContent>
      </Card>
    )
  }

  // No composition selected state
  if (!compositionId) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Impurities and Traces</CardTitle>
          <CardDescription>
            Manage impurities linked to the composition version
          </CardDescription>
        </CardHeader>
        <CardContent>
          <div className="text-center py-8 text-muted-foreground">
            Please create a composition version first to manage impurities.
          </div>
        </CardContent>
      </Card>
    )
  }

  // Error state
  if (error) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Impurities and Traces</CardTitle>
        </CardHeader>
        <CardContent>
          <Alert className="bg-red-50 border-red-200">
            <AlertTriangle className="h-4 w-4 text-red-600" />
            <AlertDescription className="text-red-800">
              Failed to load impurities: {error.message}
            </AlertDescription>
          </Alert>
          <Button onClick={refetch} variant="outline" className="mt-4">
            Retry
          </Button>
        </CardContent>
      </Card>
    )
  }

  return (
    <>
      <Card>
        <CardHeader>
          <div className="flex items-center justify-between">
            <div>
              <CardTitle>Impurities and Traces</CardTitle>
              <CardDescription>
                {totalElements > 0
                  ? `${totalElements} impurit${totalElements === 1 ? "y" : "ies"} linked to this composition`
                  : "Manage impurities linked to the composition version"}
              </CardDescription>
            </div>
            <Button onClick={handleAdd} size="sm">
              <Plus className="h-4 w-4 mr-1" />
              Add Impurity
            </Button>
          </div>
        </CardHeader>
        <CardContent>
          <ImpuritiesTable
            impurities={impurities}
            isLoading={loading}
            totalPages={totalPages}
            totalElements={totalElements}
            currentPage={currentPage}
            onPageChange={setPage}
            onEdit={handleEdit}
            onDelete={handleDelete}
          />
        </CardContent>
      </Card>

      <AddEditImpurityDialog
        open={isDialogOpen}
        onOpenChange={setIsDialogOpen}
        impurity={editingImpurity}
        onSubmit={handleSubmit}
        isSubmitting={isSubmitting}
      />
    </>
  )
}
