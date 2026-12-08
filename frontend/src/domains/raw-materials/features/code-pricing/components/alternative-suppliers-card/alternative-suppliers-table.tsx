"use client"

import * as React from "react"
import { Edit, Trash2, ChevronLeft, ChevronRight } from "lucide-react"

import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"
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
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"

import type { AlternativeSupplierResponse } from "@/domains/raw-materials/api/alternative-suppliers"

// ============================================================================
// Types
// ============================================================================

interface AlternativeSuppliersTableProps {
  suppliers: AlternativeSupplierResponse[]
  totalPages: number
  totalElements: number
  currentPage: number
  onPageChange: (page: number) => void
  onEdit: (supplier: AlternativeSupplierResponse) => void
  onDelete: (supplierId: string) => Promise<boolean>
}

// ============================================================================
// Helper Functions
// ============================================================================

function getStatusBadgeStyles(status: string) {
  switch (status) {
    case "ACTIVE":
      return "bg-green-100 text-green-800 border-green-300"
    case "INACTIVE":
      return "bg-slate-100 text-slate-600 border-slate-300"
    case "PENDING":
      return "bg-amber-100 text-amber-800 border-amber-300"
    default:
      return "bg-slate-100 text-slate-600"
  }
}

function formatPrice(value?: number): string {
  if (value === undefined || value === null) return "—"
  return `€${value.toFixed(2)}`
}

function formatNumber(value?: number): string {
  if (value === undefined || value === null) return "—"
  return value.toLocaleString()
}

// ============================================================================
// Component
// ============================================================================

export function AlternativeSuppliersTable({
  suppliers,
  totalPages,
  totalElements,
  currentPage,
  onPageChange,
  onEdit,
  onDelete,
}: AlternativeSuppliersTableProps) {
  const [deleteDialogOpen, setDeleteDialogOpen] = React.useState(false)
  const [supplierToDelete, setSupplierToDelete] = React.useState<AlternativeSupplierResponse | null>(null)
  const [isDeleting, setIsDeleting] = React.useState(false)

  const handleDeleteClick = React.useCallback((supplier: AlternativeSupplierResponse) => {
    setSupplierToDelete(supplier)
    setDeleteDialogOpen(true)
  }, [])

  const handleConfirmDelete = React.useCallback(async () => {
    if (!supplierToDelete) return

    setIsDeleting(true)
    try {
      await onDelete(supplierToDelete.id)
      setDeleteDialogOpen(false)
      setSupplierToDelete(null)
    } finally {
      setIsDeleting(false)
    }
  }, [supplierToDelete, onDelete])

  return (
    <>
      <div className="rounded-md border max-h-[400px] overflow-auto">
        <Table containerClassName="">
          <TableHeader className="sticky top-0 z-10 bg-slate-50 border-b">
            <TableRow>
              <TableHead className="min-w-[100px]">Site</TableHead>
              <TableHead className="min-w-[150px]">Supplier</TableHead>
              <TableHead className="min-w-[150px]">Trade Name</TableHead>
              <TableHead className="min-w-[120px]">REACH Status</TableHead>
              <TableHead className="min-w-[80px] text-right">MOQ</TableHead>
              <TableHead className="min-w-[100px] text-right">Price EUR</TableHead>
              <TableHead className="min-w-[80px] text-right">Lead Time</TableHead>
              <TableHead className="min-w-[80px]">Status</TableHead>
              <TableHead className="min-w-[120px]">Audit</TableHead>
              <TableHead className="min-w-[100px] text-right">Actions</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {suppliers.length === 0 ? (
              <TableRow>
                <TableCell colSpan={10} className="h-24 text-center text-muted-foreground">
                  No alternative suppliers yet. Click &quot;Add Supplier&quot; to add one.
                </TableCell>
              </TableRow>
            ) : (
              suppliers.map((supplier) => (
                <TableRow key={supplier.id}>
                  <TableCell className="font-medium">{supplier.siteName}</TableCell>
                  <TableCell>{supplier.supplierName}</TableCell>
                  <TableCell>{supplier.tradeName}</TableCell>
                  <TableCell>{supplier.reachStatusCode || "—"}</TableCell>
                  <TableCell className="text-right font-mono">
                    {formatNumber(supplier.moq)}
                  </TableCell>
                  <TableCell className="text-right font-mono">
                    {formatPrice(supplier.averagePrice)}
                  </TableCell>
                  <TableCell className="text-right">
                    {supplier.leadTimeDays ? `${supplier.leadTimeDays}d` : "—"}
                  </TableCell>
                  <TableCell>
                    <Badge variant="outline" className={getStatusBadgeStyles(supplier.status)}>
                      {supplier.status}
                    </Badge>
                  </TableCell>
                  <TableCell>
                    <AuditInfoPopover
                      createdAt={supplier.createdDate}
                      createdBy={supplier.createdBy}
                      modifiedAt={supplier.modifiedDate}
                      modifiedBy={supplier.modifiedBy}
                      align="start"
                    />
                  </TableCell>
                  <TableCell className="text-right">
                    <div className="flex justify-end gap-1">
                      <TooltipProvider>
                        <Tooltip>
                          <TooltipTrigger asChild>
                            <Button
                              variant="ghost"
                              size="icon"
                              onClick={() => onEdit(supplier)}
                            >
                              <Edit className="h-4 w-4" />
                            </Button>
                          </TooltipTrigger>
                          <TooltipContent>Edit supplier</TooltipContent>
                        </Tooltip>
                      </TooltipProvider>
                      <TooltipProvider>
                        <Tooltip>
                          <TooltipTrigger asChild>
                            <Button
                              variant="ghost"
                              size="icon"
                              onClick={() => handleDeleteClick(supplier)}
                            >
                              <Trash2 className="h-4 w-4" />
                            </Button>
                          </TooltipTrigger>
                          <TooltipContent>Delete supplier</TooltipContent>
                        </Tooltip>
                      </TooltipProvider>
                    </div>
                  </TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      </div>

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex items-center justify-between mt-4">
          <div className="text-sm text-muted-foreground">
            Page {currentPage + 1} of {totalPages} ({totalElements} items)
          </div>
          <div className="flex gap-2">
            <Button
              variant="outline"
              size="sm"
              onClick={() => onPageChange(currentPage - 1)}
              disabled={currentPage === 0}
            >
              <ChevronLeft className="h-4 w-4 mr-1" />
              Previous
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={() => onPageChange(currentPage + 1)}
              disabled={currentPage >= totalPages - 1}
            >
              Next
              <ChevronRight className="h-4 w-4 ml-1" />
            </Button>
          </div>
        </div>
      )}

      {/* Delete Confirmation Dialog */}
      <AlertDialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Alternative Supplier</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete the supplier{" "}
              <strong>{supplierToDelete?.supplierName}</strong> ({supplierToDelete?.tradeName})?
              This action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel disabled={isDeleting}>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleConfirmDelete}
              disabled={isDeleting}
              className="bg-red-600 hover:bg-red-700"
            >
              {isDeleting ? "Deleting..." : "Delete"}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </>
  )
}
