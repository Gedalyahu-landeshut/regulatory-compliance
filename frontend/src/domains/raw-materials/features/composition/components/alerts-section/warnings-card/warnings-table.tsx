"use client"

import * as React from "react"
import { Edit, Trash2 } from "lucide-react"
import { format, parseISO } from "date-fns"

import type { RawMaterialWarningResponse, Pictogram } from "@/domains/raw-materials/api/raw-material-warnings"

import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { Button } from "@/shared/ui/button"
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

interface WarningsTableProps {
  warnings: RawMaterialWarningResponse[]
  isLoading?: boolean
  onEdit?: (warning: RawMaterialWarningResponse) => void
  onDelete?: (warningId: string) => Promise<boolean>
}

// ============================================================================
// Helper Functions
// ============================================================================

function getPictogramDisplay(pictogram: Pictogram): { icon: string; label: string; color: string } {
  switch (pictogram) {
    case "GREEN":
      return { icon: "🟢", label: "OK", color: "text-green-700" }
    case "RED":
      return { icon: "⚠️", label: "Warning", color: "text-yellow-700" }
    case "QUESTION":
      return { icon: "❓", label: "Uncertain", color: "text-orange-700" }
    case "NA":
      return { icon: "⚪", label: "N/A", color: "text-slate-500" }
    default:
      return { icon: "⚪", label: "Unknown", color: "text-slate-500" }
  }
}

function getRowColor(pictogram: Pictogram): string {
  switch (pictogram) {
    case "RED":
      return "bg-yellow-50"
    case "QUESTION":
      return "bg-orange-50"
    case "GREEN":
      return "bg-green-50"
    default:
      return ""
  }
}

// ============================================================================
// Component
// ============================================================================

export function WarningsTable({
  warnings,
  isLoading = false,
  onEdit,
  onDelete,
}: WarningsTableProps) {
  const [deleteDialogOpen, setDeleteDialogOpen] = React.useState(false)
  const [warningToDelete, setWarningToDelete] = React.useState<RawMaterialWarningResponse | null>(null)
  const [isDeleting, setIsDeleting] = React.useState(false)

  const handleDeleteClick = React.useCallback((warning: RawMaterialWarningResponse) => {
    setWarningToDelete(warning)
    setDeleteDialogOpen(true)
  }, [])

  const handleConfirmDelete = React.useCallback(async () => {
    if (!warningToDelete || !onDelete) return

    setIsDeleting(true)
    try {
      await onDelete(warningToDelete.id)
      setDeleteDialogOpen(false)
      setWarningToDelete(null)
    } finally {
      setIsDeleting(false)
    }
  }, [warningToDelete, onDelete])

  return (
    <>
      <div className="rounded-md border max-h-[350px] overflow-auto">
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead className="min-w-[200px] sticky top-0 bg-background">Alert Name</TableHead>
              <TableHead className="min-w-[100px] sticky top-0 bg-background">Status</TableHead>
              <TableHead className="min-w-[200px] sticky top-0 bg-background">Notes</TableHead>
              <TableHead className="min-w-[120px] sticky top-0 bg-background">Updated</TableHead>
              <TableHead className="min-w-[100px] sticky top-0 bg-background">Updated By</TableHead>
              {(onEdit || onDelete) && (
                <TableHead className="min-w-[100px] sticky top-0 bg-background text-right">Actions</TableHead>
              )}
            </TableRow>
          </TableHeader>
          <TableBody>
            {warnings.length === 0 ? (
              <TableRow>
                <TableCell
                  colSpan={onEdit || onDelete ? 6 : 5}
                  className="text-center text-muted-foreground py-8"
                >
                  {isLoading
                    ? "Loading alerts..."
                    : "No alerts configured. Click \"Add Alert\" to create one."}
                </TableCell>
              </TableRow>
            ) : (
              warnings.map((warning) => {
                const pictogramInfo = getPictogramDisplay(warning.pictogram)
                return (
                  <TableRow key={warning.id} className={getRowColor(warning.pictogram)}>
                    <TableCell className="font-medium">{warning.alertLabel.name}</TableCell>
                    <TableCell>
                      <div className="flex items-center gap-2">
                        <span className="text-lg">{pictogramInfo.icon}</span>
                        <span className={`font-medium ${pictogramInfo.color}`}>
                          {pictogramInfo.label}
                        </span>
                      </div>
                    </TableCell>
                    <TableCell className="max-w-[200px] truncate text-sm text-muted-foreground">
                      {warning.notes || "—"}
                    </TableCell>
                    <TableCell className="text-sm">
                      {warning.modifiedDate
                        ? format(parseISO(warning.modifiedDate), "MMM dd, yyyy")
                        : format(parseISO(warning.createdDate), "MMM dd, yyyy")}
                    </TableCell>
                    <TableCell className="text-sm">
                      {warning.modifiedBy || warning.createdBy}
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
                                    onClick={() => onEdit(warning)}
                                  >
                                    <Edit className="h-4 w-4" />
                                  </Button>
                                </TooltipTrigger>
                                <TooltipContent>Edit alert</TooltipContent>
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
                                    onClick={() => handleDeleteClick(warning)}
                                  >
                                    <Trash2 className="h-4 w-4" />
                                  </Button>
                                </TooltipTrigger>
                                <TooltipContent>Delete alert</TooltipContent>
                              </Tooltip>
                            </TooltipProvider>
                          )}
                        </div>
                      </TableCell>
                    )}
                  </TableRow>
                )
              })
            )}
          </TableBody>
        </Table>
      </div>

      {/* Delete Confirmation Dialog */}
      <AlertDialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Alert</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to remove the{" "}
              <strong>{warningToDelete?.alertLabel.name}</strong> alert?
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
