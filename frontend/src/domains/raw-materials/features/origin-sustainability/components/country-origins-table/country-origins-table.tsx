"use client"

import { Plus } from "lucide-react"

import { useCountryOrigins } from "@/domains/raw-materials/hooks/use-country-origins"
import { useCountryOriginsTable } from "@/domains/raw-materials/hooks/origin-sustainability"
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

import { CountryOriginsTableForm } from "./country-origins-table-form"

interface CountryOriginsTableProps {
  rawMaterialId: string
}

/**
 * Smart component for Country Origins table
 * Manages data fetching and UI state, delegates rendering to dumb component
 */
export function CountryOriginsTable({ rawMaterialId }: CountryOriginsTableProps) {
  // Data management hook
  const { countryOrigins, availableCountries, loading, create, update, remove } =
    useCountryOrigins(rawMaterialId)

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
  } = useCountryOriginsTable({
    countryOrigins,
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
              <CardTitle>Country of Origin Breakdown</CardTitle>
            </div>
            <Button onClick={handleAddNew} size="sm" disabled={!!editingRow}>
              <Plus className="h-4 w-4 mr-2" />
              Add Country
            </Button>
          </div>
        </CardHeader>
        <CardContent>
          <CountryOriginsTableForm
            countryOrigins={countryOrigins}
            availableCountries={availableCountries}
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
              Are you sure you want to remove this country origin? This action cannot be undone.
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
