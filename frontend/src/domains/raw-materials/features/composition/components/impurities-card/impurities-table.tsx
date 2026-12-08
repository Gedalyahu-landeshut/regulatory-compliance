"use client"

import * as React from "react"
import { Edit, Trash2, ChevronLeft, ChevronRight } from "lucide-react"

import type { ImpurityCompositionResponse } from "@/domains/raw-materials/api/impurity-composition"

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

// ============================================================================
// Types
// ============================================================================

interface ImpuritiesTableProps {
  impurities: ImpurityCompositionResponse[]
  isLoading?: boolean
  totalPages?: number
  totalElements?: number
  currentPage?: number
  onPageChange?: (page: number) => void
  onEdit?: (impurity: ImpurityCompositionResponse) => void
  onDelete?: (impurityId: string) => Promise<boolean>
}

// ============================================================================
// Helper Functions
// ============================================================================

function formatConcentration(
  min?: string,
  max?: string,
  unit?: string
): string {
  if (!min && !max) return "—"

  const unitLabel = unit === "PERCENT" ? "%" : unit

  if (min && max) {
    return `${min} - ${max} ${unitLabel}`
  }
  if (min) {
    return `≥ ${min} ${unitLabel}`
  }
  if (max) {
    return `≤ ${max} ${unitLabel}`
  }
  return "—"
}

function getRestrictionTagColor(tag: string): string {
  switch (tag.toUpperCase()) {
    case "SVHC":
      return "bg-red-100 text-red-800 border-red-300"
    case "P65":
      return "bg-orange-100 text-orange-800 border-orange-300"
    case "IFRA":
      return "bg-purple-100 text-purple-800 border-purple-300"
    case "VOC":
      return "bg-yellow-100 text-yellow-800 border-yellow-300"
    default:
      return "bg-slate-100 text-slate-800 border-slate-300"
  }
}

// ============================================================================
// Component
// ============================================================================

/**
 * Impurities Table Component
 *
 * Displays impurity composition entries in a table with:
 * - Impurity name and CAS numbers
 * - Concentration range
 * - Restriction tags
 * - Edit and delete actions
 * - Pagination
 */
export function ImpuritiesTable({
  impurities,
  isLoading = false,
  totalPages = 0,
  totalElements = 0,
  currentPage = 0,
  onPageChange,
  onEdit,
  onDelete,
}: ImpuritiesTableProps) {
  const [deleteDialogOpen, setDeleteDialogOpen] = React.useState(false)
  const [impurityToDelete, setImpurityToDelete] = React.useState<ImpurityCompositionResponse | null>(null)
  const [isDeleting, setIsDeleting] = React.useState(false)

  const handleDeleteClick = React.useCallback((impurity: ImpurityCompositionResponse) => {
    setImpurityToDelete(impurity)
    setDeleteDialogOpen(true)
  }, [])

  const handleConfirmDelete = React.useCallback(async () => {
    if (!impurityToDelete || !onDelete) return

    setIsDeleting(true)
    try {
      await onDelete(impurityToDelete.id)
      setDeleteDialogOpen(false)
      setImpurityToDelete(null)
    } finally {
      setIsDeleting(false)
    }
  }, [impurityToDelete, onDelete])

  return (
    <>
      <div className="rounded-md border max-h-[350px] overflow-auto">
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead className="min-w-[180px] sticky top-0 bg-background">Impurity Name</TableHead>
              <TableHead className="min-w-[140px] sticky top-0 bg-background">CAS Numbers</TableHead>
              <TableHead className="min-w-[140px] sticky top-0 bg-background">Concentration</TableHead>
              <TableHead className="min-w-[120px] sticky top-0 bg-background">Restrictions</TableHead>
              <TableHead className="min-w-[200px] sticky top-0 bg-background">Comment</TableHead>
              {(onEdit || onDelete) && (
                <TableHead className="min-w-[100px] sticky top-0 bg-background text-right">Actions</TableHead>
              )}
            </TableRow>
          </TableHeader>
          <TableBody>
            {impurities.length === 0 ? (
              <TableRow>
                <TableCell
                  colSpan={onEdit || onDelete ? 6 : 5}
                  className="text-center text-muted-foreground py-8"
                >
                  {isLoading
                    ? "Loading impurities..."
                    : "No impurities added yet. Click \"Add Impurity\" to add one."}
                </TableCell>
              </TableRow>
            ) : (
              impurities.map((impurity) => (
                <TableRow key={impurity.id}>
                  <TableCell className="font-medium">{impurity.impurityName}</TableCell>
                  <TableCell className="font-mono text-sm">
                    {impurity.casNumbers.length > 0
                      ? impurity.casNumbers.join(", ")
                      : "—"}
                  </TableCell>
                  <TableCell className="text-sm">
                    {formatConcentration(
                      impurity.minConcentration,
                      impurity.maxConcentration,
                      impurity.concentrationUnit
                    )}
                  </TableCell>
                  <TableCell>
                    {impurity.restrictionTags.length > 0 ? (
                      <div className="flex flex-wrap gap-1">
                        {impurity.restrictionTags.map((tag) => (
                          <Badge
                            key={tag}
                            variant="outline"
                            className={`text-xs ${getRestrictionTagColor(tag)}`}
                          >
                            {tag}
                          </Badge>
                        ))}
                      </div>
                    ) : (
                      <span className="text-muted-foreground">—</span>
                    )}
                  </TableCell>
                  <TableCell className="max-w-[200px] truncate text-sm text-muted-foreground">
                    {impurity.comment || "—"}
                  </TableCell>
                  {(onEdit || onDelete) && (
                    <TableCell className="text-right">
                      <div className="flex justify-end gap-1">
                        {onEdit && (
                          <TooltipProvider>
                            <Tooltip>
                              <TooltipTrigger asChild>
                                <Button
                                  variant="ghost"
                                  size="icon"
                                  onClick={() => onEdit(impurity)}
                                >
                                  <Edit className="h-4 w-4" />
                                </Button>
                              </TooltipTrigger>
                              <TooltipContent>Edit impurity</TooltipContent>
                            </Tooltip>
                          </TooltipProvider>
                        )}
                        {onDelete && (
                          <TooltipProvider>
                            <Tooltip>
                              <TooltipTrigger asChild>
                                <Button
                                  variant="ghost"
                                  size="icon"
                                  onClick={() => handleDeleteClick(impurity)}
                                >
                                  <Trash2 className="h-4 w-4" />
                                </Button>
                              </TooltipTrigger>
                              <TooltipContent>Delete impurity</TooltipContent>
                            </Tooltip>
                          </TooltipProvider>
                        )}
                      </div>
                    </TableCell>
                  )}
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      </div>

      {/* Pagination */}
      {totalPages > 1 && onPageChange && (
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
            <AlertDialogTitle>Delete Impurity</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to remove{" "}
              <strong>{impurityToDelete?.impurityName}</strong> from this composition?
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
