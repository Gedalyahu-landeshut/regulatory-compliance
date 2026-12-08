"use client"

import * as React from "react"
import { Building2, Plus, AlertTriangle } from "lucide-react"

import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Skeleton } from "@/shared/ui/skeleton"

import { useAlternativeSuppliers } from "@/domains/raw-materials/hooks/code-pricing/alternative-suppliers-card"
import type {
  CreateAlternativeSupplierRequest,
  UpdateAlternativeSupplierRequest,
  AlternativeSupplierResponse,
} from "@/domains/raw-materials/api/alternative-suppliers"

import { AlternativeSuppliersTable } from "./alternative-suppliers-table"
import { AddEditSupplierDialog } from "./add-edit-supplier-dialog"

// ============================================================================
// Types
// ============================================================================

interface AlternativeSuppliersCardProps {
  rawMaterialId: string
}

// ============================================================================
// Component
// ============================================================================

/**
 * Alternative Suppliers Card (Smart Component)
 *
 * Displays and manages alternative suppliers for the raw material per site.
 * Full CRUD support with pagination.
 */
export function AlternativeSuppliersCard({ rawMaterialId }: AlternativeSuppliersCardProps) {
  const {
    suppliers,
    loading,
    error,
    totalPages,
    totalElements,
    currentPage,
    setPage,
    refetch,
    createSupplier,
    updateSupplier,
    deleteSupplierById,
  } = useAlternativeSuppliers(rawMaterialId)

  // Dialog state
  const [isDialogOpen, setIsDialogOpen] = React.useState(false)
  const [editingSupplier, setEditingSupplier] = React.useState<AlternativeSupplierResponse | null>(null)
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  // Handle add new
  const handleAdd = React.useCallback(() => {
    setEditingSupplier(null)
    setIsDialogOpen(true)
  }, [])

  // Handle edit
  const handleEdit = React.useCallback((supplier: AlternativeSupplierResponse) => {
    setEditingSupplier(supplier)
    setIsDialogOpen(true)
  }, [])

  // Handle delete
  const handleDelete = React.useCallback(
    async (supplierId: string) => {
      return deleteSupplierById(supplierId)
    },
    [deleteSupplierById]
  )

  // Handle submit (create or update)
  const handleSubmit = React.useCallback(
    async (data: CreateAlternativeSupplierRequest | UpdateAlternativeSupplierRequest) => {
      setIsSubmitting(true)
      try {
        if (editingSupplier) {
          // Update
          const result = await updateSupplier(editingSupplier.id, data as UpdateAlternativeSupplierRequest)
          if (result) {
            setIsDialogOpen(false)
            setEditingSupplier(null)
          }
          return !!result
        } else {
          // Create
          const result = await createSupplier(data as CreateAlternativeSupplierRequest)
          if (result) {
            setIsDialogOpen(false)
          }
          return !!result
        }
      } finally {
        setIsSubmitting(false)
      }
    },
    [editingSupplier, createSupplier, updateSupplier]
  )

  // Loading state
  if (loading && suppliers.length === 0) {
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
          <CardTitle className="flex items-center gap-2">
            <Building2 className="h-5 w-5" />
            Alternative Suppliers
          </CardTitle>
        </CardHeader>
        <CardContent>
          <Alert className="bg-red-50 border-red-200">
            <AlertTriangle className="h-4 w-4 text-red-600" />
            <AlertDescription className="text-red-800">
              Failed to load alternative suppliers: {error.message}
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
              <CardTitle className="flex items-center gap-2">
                <Building2 className="h-5 w-5" />
                Alternative Suppliers
              </CardTitle>
              <CardDescription>
                Manage alternative suppliers, manufacturers, and distributors per site
              </CardDescription>
            </div>
            <Button onClick={handleAdd} size="sm">
              <Plus className="h-4 w-4 mr-1" />
              Add Supplier
            </Button>
          </div>
        </CardHeader>
        <CardContent>
          <AlternativeSuppliersTable
            suppliers={suppliers}
            totalPages={totalPages}
            totalElements={totalElements}
            currentPage={currentPage}
            onPageChange={setPage}
            onEdit={handleEdit}
            onDelete={handleDelete}
          />
        </CardContent>
      </Card>

      <AddEditSupplierDialog
        open={isDialogOpen}
        onOpenChange={setIsDialogOpen}
        supplier={editingSupplier}
        onSubmit={handleSubmit}
        isSubmitting={isSubmitting}
        rawMaterialId={rawMaterialId}
      />
    </>
  )
}
