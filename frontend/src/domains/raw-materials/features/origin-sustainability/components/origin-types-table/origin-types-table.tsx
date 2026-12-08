"use client"

import { Plus } from "lucide-react"

import { useOriginTypes } from "@/domains/raw-materials/hooks/use-origin-types"
import { useOriginTypesTable } from "@/domains/raw-materials/hooks/origin-sustainability"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Skeleton } from "@/shared/ui/skeleton"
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

import { OriginTypesTableForm } from "./origin-types-table-form"

interface OriginTypesTableProps {
  rawMaterialId: string
}

/**
 * Smart component for the Origin table (a raw material's origins from the main-origins list)
 * Manages data fetching and UI state, delegates rendering to dumb component
 */
export function OriginTypesTable({ rawMaterialId }: OriginTypesTableProps) {
  // Data management hook
  const { origins, availableMainOrigins, loading, create, update, remove } =
    useOriginTypes(rawMaterialId)

  // UI state management hook
  const {
    editingRow,
    setEditingRow,
    deleteDialogOpen,
    handleAddNew,
    handleEdit,
    handleSave,
    handleCancel,
    handleDelete,
    handleConfirmDelete,
    setDeleteDialogOpen,
  } = useOriginTypesTable({
    origins,
    create,
    update,
    remove,
  })

  if (loading) {
    return (
      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-48" />
        </CardHeader>
        <CardContent>
          <Skeleton className="h-32 w-full" />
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
              <CardTitle>Origin</CardTitle>
            </div>
            <Button onClick={handleAddNew} size="sm" disabled={!!editingRow}>
              <Plus className="h-4 w-4 mr-2" />
              Add Origin
            </Button>
          </div>
        </CardHeader>
        <CardContent>
          <OriginTypesTableForm
            origins={origins}
            availableMainOrigins={availableMainOrigins}
            editingRow={editingRow}
            onEditingRowChange={setEditingRow}
            onEdit={handleEdit}
            onSave={handleSave}
            onCancel={handleCancel}
            onDelete={handleDelete}
          />
        </CardContent>
      </Card>

      {/* Delete Confirmation Dialog */}
      <AlertDialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Confirm Deletion</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to remove this origin? This action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction onClick={handleConfirmDelete}>Delete</AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </>
  )
}
