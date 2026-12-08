"use client"

import * as React from "react"
import { ChevronDown, ChevronRight, Pencil, Trash2 } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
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
import { cn } from "@/shared/lib/utils"
import type { Packaging, CreateBracketInput, UpdateBracketInput } from "@/domains/raw-materials/api/price-brackets"
import { BracketTable } from "./bracket-table"

// ============================================================================
// Types
// ============================================================================

interface PackagingBlockProps {
  packaging: Packaging
  onEdit: (packaging: Packaging) => void
  onDelete: (packagingId: string) => Promise<void>
  onAddBracket: (packagingId: string, input: CreateBracketInput) => Promise<void>
  onUpdateBracket: (bracketId: string, input: UpdateBracketInput) => Promise<void>
  onDeleteBracket: (bracketId: string) => Promise<void>
}

// ============================================================================
// Component
// ============================================================================

export function PackagingBlock({
  packaging,
  onEdit,
  onDelete,
  onAddBracket,
  onUpdateBracket,
  onDeleteBracket,
}: PackagingBlockProps) {
  const [expanded, setExpanded] = React.useState(true)
  const [deleteDialogOpen, setDeleteDialogOpen] = React.useState(false)
  const [deleting, setDeleting] = React.useState(false)

  const bracketCount = packaging.brackets.length
  const moqDisplay = `${Number(packaging.packSize).toLocaleString()} ${packaging.packSizeUnitCode ?? ""}`
  const typeLabel = packaging.packagingTypeLabel ?? packaging.packagingTypeCode ?? "—"

  const handleDelete = async () => {
    setDeleting(true)
    try {
      await onDelete(packaging.id)
    } finally {
      setDeleting(false)
      setDeleteDialogOpen(false)
    }
  }

  return (
    <div className="rounded-md border border-slate-200 overflow-hidden">
      {/* Header */}
      <div className="flex items-center gap-2 px-3 py-2 bg-white">
        <Button
          variant="ghost"
          size="icon"
          className="h-6 w-6 shrink-0"
          onClick={() => setExpanded((p) => !p)}
        >
          {expanded ? (
            <ChevronDown className="h-3.5 w-3.5 text-slate-500" />
          ) : (
            <ChevronRight className="h-3.5 w-3.5 text-slate-500" />
          )}
        </Button>

        {/* Packaging info */}
        <span className="text-sm font-medium text-slate-800">{typeLabel}</span>
        <span className="text-xs text-slate-500">
          {Number(packaging.packSize).toLocaleString()} {packaging.packSizeUnitCode ?? ""}
        </span>

        {/* MOQ badge — equals pack size */}
        <Badge variant="secondary" className="text-xs px-1.5 py-0">
          MOQ: {moqDisplay}
        </Badge>

        <span className="text-xs text-slate-400">
          {bracketCount} bracket{bracketCount !== 1 ? "s" : ""}
        </span>

        {/* Action buttons */}
        <div className="ml-auto flex items-center gap-1">
          <Button
            variant="ghost"
            size="icon"
            className="h-7 w-7"
            onClick={() => onEdit(packaging)}
          >
            <Pencil className="h-3 w-3" />
            <span className="sr-only">Edit packaging</span>
          </Button>
          <Button
            variant="ghost"
            size="icon"
            className="h-7 w-7 text-red-500 hover:text-red-700 hover:bg-red-50"
            onClick={() => setDeleteDialogOpen(true)}
            disabled={deleting}
          >
            <Trash2 className="h-3 w-3" />
            <span className="sr-only">Delete packaging</span>
          </Button>
        </div>
      </div>

      {/* Bracket table */}
      {expanded && (
        <div className={cn("px-3 pb-3 pt-2 border-t border-slate-100 bg-slate-50/50")}>
          <BracketTable
            brackets={packaging.brackets}
            packSize={Number(packaging.packSize)}
            qtyUnitCode={packaging.packSizeUnitCode}
            onAdd={(input) => onAddBracket(packaging.id, input)}
            onUpdate={onUpdateBracket}
            onDelete={onDeleteBracket}
          />
        </div>
      )}

      {/* Delete confirmation */}
      <AlertDialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete packaging?</AlertDialogTitle>
            <AlertDialogDescription>
              This will permanently delete the <strong>{typeLabel}</strong> packaging and all its
              price brackets. This action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel disabled={deleting}>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDelete}
              disabled={deleting}
              className="bg-red-600 hover:bg-red-700"
            >
              {deleting ? "Deleting…" : "Delete"}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  )
}
