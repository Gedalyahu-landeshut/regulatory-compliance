"use client"

import * as React from "react"
import { format } from "date-fns"
import {
  Plus,
  History,
  GitBranch,
  Edit,
  Trash2,
  Eye,
  Info,
  FileText,
} from "lucide-react"

import { useSpecificationVersions } from "@/domains/raw-materials/hooks/use-specification-versions"
import type {
  SpecVersionResponse,
  SpecRowResponse,
  CreateSpecRowRequest,
} from "@/domains/raw-materials/api/specification-versions"

import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"

import { AddEditSpecificationDialog } from "./add-edit-specification-dialog"
import { VersionHistoryDialog } from "./version-history-dialog"
import { CreateVersionDialog } from "./create-version-dialog"

// ============================================================================
// Helpers
// ============================================================================

function formatDate(dateString: string): string {
  try {
    return format(new Date(dateString), "MMM d, yyyy")
  } catch {
    return dateString
  }
}

// ============================================================================
// Props
// ============================================================================

interface SpecificationsCardProps {
  rawMaterialId: string
}

// ============================================================================
// Component
// ============================================================================

export function SpecificationsCard({ rawMaterialId }: SpecificationsCardProps) {
  // Fetch data from hook
  const {
    versions,
    loading,
    error,
    createVersion,
    addRow,
    updateRow,
    deleteRow,
  } = useSpecificationVersions(rawMaterialId)

  // Local UI state
  const [viewingVersionId, setViewingVersionId] = React.useState<string | null>(null)
  const [isAddDialogOpen, setIsAddDialogOpen] = React.useState(false)
  const [isHistoryDialogOpen, setIsHistoryDialogOpen] = React.useState(false)
  const [isCreateVersionDialogOpen, setIsCreateVersionDialogOpen] = React.useState(false)
  const [editingRow, setEditingRow] = React.useState<SpecRowResponse | null>(null)

  // Derive viewing version
  const latestVersion = versions[versions.length - 1]
  const viewingVersion = viewingVersionId
    ? (versions.find((v) => v.id === viewingVersionId) ?? latestVersion)
    : latestVersion
  const isViewingHistorical = viewingVersionId !== null

  // Handlers
  const handleAddRow = React.useCallback(
    async (row: CreateSpecRowRequest) => {
      if (!latestVersion) return
      try {
        await addRow(latestVersion.id, {
          analysisDefinitionId: row.analysisDefinitionId,
          textValue: row.textValue,
          numericValue: row.numericValue,
          minValue: row.minValue,
          maxValue: row.maxValue,
          referenceMethod: row.referenceMethod,
          method: row.method,
          comment: row.comment,
          unitId: row.unitId,
          controlledValues: row.controlledValues,
        })
        setIsAddDialogOpen(false)
      } catch (err) {
        console.error("Failed to add row:", err)
      }
    },
    [latestVersion, addRow]
  )

  const handleEditRow = React.useCallback(
    async (row: CreateSpecRowRequest) => {
      if (!editingRow || !latestVersion) return
      try {
        await updateRow(latestVersion.id, editingRow.id, {
          textValue: row.textValue,
          numericValue: row.numericValue,
          minValue: row.minValue,
          maxValue: row.maxValue,
          referenceMethod: row.referenceMethod,
          method: row.method,
          comment: row.comment,
          unitId: row.unitId,
          controlledValues: row.controlledValues,
        })
        setEditingRow(null)
        setIsAddDialogOpen(false)
      } catch (err) {
        console.error("Failed to update row:", err)
      }
    },
    [editingRow, latestVersion, updateRow]
  )

  const handleDeleteRow = React.useCallback(
    async (rowId: string) => {
      if (!latestVersion) return
      try {
        await deleteRow(latestVersion.id, rowId)
      } catch (err) {
        console.error("Failed to delete row:", err)
      }
    },
    [latestVersion, deleteRow]
  )

  const handleCreateVersion = React.useCallback(async () => {
    try {
      await createVersion({
        copyFromVersionId: latestVersion?.id,
      })
      setViewingVersionId(null) // Switch to new latest
      setIsCreateVersionDialogOpen(false)
    } catch (err) {
      console.error("Failed to create version:", err)
    }
  }, [latestVersion, createVersion])

  const handleViewVersion = React.useCallback((versionId: string) => {
    setViewingVersionId(versionId)
    setIsHistoryDialogOpen(false)
  }, [])

  // Loading state
  if (loading) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Technical Specifications</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="flex items-center justify-center py-12">
            <p className="text-sm text-slate-500">Loading specifications…</p>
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
          <CardTitle>Technical Specifications</CardTitle>
        </CardHeader>
        <CardContent>
          <Alert className="bg-red-50 border-red-200">
            <AlertDescription className="text-red-800 text-sm">
              {error}
            </AlertDescription>
          </Alert>
        </CardContent>
      </Card>
    )
  }

  // Empty state
  if (versions.length === 0) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Technical Specifications</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="flex flex-col items-center justify-center py-16 text-slate-500">
            <FileText className="h-12 w-12 mb-3 text-slate-200" />
            <p className="text-sm font-medium text-slate-600">No specifications defined yet</p>
            <p className="text-xs text-slate-400 mt-1">
              Create your first specification version to get started.
            </p>
            <Button
              variant="outline"
              size="sm"
              className="mt-4 gap-2"
              onClick={() => setIsCreateVersionDialogOpen(true)}
            >
              <GitBranch className="h-4 w-4" />
              Create First Version
            </Button>
          </div>
          <CreateVersionDialog
            open={isCreateVersionDialogOpen}
            onOpenChange={setIsCreateVersionDialogOpen}
            currentVersionNumber={0}
            onConfirm={handleCreateVersion}
          />
        </CardContent>
      </Card>
    )
  }

  return (
    <>
      <Card>
        <CardHeader>
          <div className="flex items-start justify-between">
            {/* Title + badges */}
            <div className="flex-1">
              <div className="flex items-center gap-3 flex-wrap">
                <CardTitle>Technical Specifications</CardTitle>
                <Badge variant="outline" className="gap-1">
                  <GitBranch className="h-3 w-3" />
                  Version {viewingVersion.versionNumber}
                </Badge>
                {isViewingHistorical ? (
                  <Badge
                    variant="outline"
                    className="bg-amber-50 text-amber-700 border-amber-200"
                  >
                    Historical — Read Only
                  </Badge>
                ) : (
                  <Badge
                    variant="outline"
                    className="bg-green-50 text-green-700 border-green-200"
                  >
                    Current
                  </Badge>
                )}
              </div>
            </div>

            {/* Actions */}
            <div className="flex gap-2">
              {isViewingHistorical && (
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => setViewingVersionId(null)}
                  className="gap-2 text-amber-700 border-amber-200 hover:bg-amber-50"
                >
                  <Eye className="h-4 w-4" />
                  Back to Current
                </Button>
              )}
              <Button
                variant="outline"
                size="sm"
                className="gap-2"
                onClick={() => setIsHistoryDialogOpen(true)}
              >
                <History className="h-4 w-4" />
                History
              </Button>
              {!isViewingHistorical && (
                <Button
                  variant="outline"
                  size="sm"
                  className="gap-2"
                  onClick={() => setIsCreateVersionDialogOpen(true)}
                >
                  <GitBranch className="h-4 w-4" />
                  New Version
                </Button>
              )}
              {!isViewingHistorical && (
                <Button
                  size="sm"
                  className="gap-2"
                  onClick={() => {
                    setEditingRow(null)
                    setIsAddDialogOpen(true)
                  }}
                >
                  <Plus className="h-4 w-4" />
                  Add Row
                </Button>
              )}
            </div>
          </div>
        </CardHeader>

        <CardContent>
          {/* Historical version banner */}
          {isViewingHistorical && (
            <Alert className="mb-4 bg-amber-50 border-amber-200">
              <Info className="h-4 w-4 text-amber-600" />
              <AlertDescription className="text-amber-800">
                You are viewing a historical version (V{viewingVersion.versionNumber}). This version
                is read-only.{" "}
                <button
                  className="font-semibold underline hover:no-underline"
                  onClick={() => setViewingVersionId(null)}
                >
                  Go back to current version
                </button>
              </AlertDescription>
            </Alert>
          )}

          {/* Version audit info */}
          <div className="flex items-center justify-between mb-4 text-xs text-slate-500">
            <span>
              Created {formatDate(viewingVersion.createdDate)} by{" "}
              <strong className="text-slate-700">{viewingVersion.createdBy}</strong>
            </span>
            {viewingVersion.modifiedDate !== viewingVersion.createdDate && (
              <span>
                Last updated {formatDate(viewingVersion.modifiedDate)} by{" "}
                <strong className="text-slate-700">{viewingVersion.modifiedBy}</strong>
              </span>
            )}
          </div>

          {/* Empty rows state */}
          {viewingVersion.rows.length === 0 ? (
            <div className="flex flex-col items-center justify-center py-16 text-slate-500">
              <FileText className="h-12 w-12 mb-3 text-slate-200" />
              <p className="text-sm font-medium text-slate-600">No specifications in this version</p>
              <p className="text-xs text-slate-400 mt-1">
                Add analytical criteria to define the quality specifications for this raw material.
              </p>
              {!isViewingHistorical && (
                <Button
                  variant="outline"
                  size="sm"
                  className="mt-4 gap-2"
                  onClick={() => setIsAddDialogOpen(true)}
                >
                  <Plus className="h-4 w-4" />
                  Add First Specification
                </Button>
              )}
            </div>
          ) : (
            <>
              <div className="rounded-md border overflow-x-auto">
                <Table>
                  <TableHeader>
                    <TableRow className="bg-slate-50">
                      <TableHead className="min-w-[140px] font-semibold">Analysis</TableHead>
                      <TableHead className="min-w-[130px] font-semibold">
                        Specification / Range
                      </TableHead>
                      <TableHead className="min-w-[80px] font-semibold">Unit</TableHead>
                      <TableHead className="min-w-[140px] font-semibold">
                        Reference Method
                      </TableHead>
                      <TableHead className="min-w-[130px] font-semibold">Method</TableHead>
                      <TableHead className="min-w-[160px] font-semibold">Comment</TableHead>
                      {!isViewingHistorical && (
                        <TableHead className="w-[90px] text-right font-semibold">Actions</TableHead>
                      )}
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {viewingVersion.rows.map((row) => (
                      <TableRow key={row.id} className="hover:bg-slate-50/50">
                        <TableCell className="font-medium text-slate-900">
                          {row.analysisDefinitionName}
                        </TableCell>
                        <TableCell>
                          {row.textValue ? (
                            <span className="text-sm text-slate-700">{row.textValue}</span>
                          ) : row.numericValue !== null ? (
                            <span className="text-sm font-mono text-slate-700">
                              {row.numericValue}
                            </span>
                          ) : (
                            <span className="text-sm font-mono text-slate-700">
                              {row.minValue !== null && row.maxValue !== null
                                ? `${row.minValue} – ${row.maxValue}`
                                : row.minValue !== null
                                ? `≥ ${row.minValue}`
                                : row.maxValue !== null
                                ? `≤ ${row.maxValue}`
                                : <span className="text-slate-300 font-sans">—</span>}
                            </span>
                          )}
                        </TableCell>
                        <TableCell className="text-sm text-slate-600">
                          {row.unitCode || <span className="text-slate-300">—</span>}
                        </TableCell>
                        <TableCell className="text-sm text-slate-600">
                          {row.referenceMethod || <span className="text-slate-300">—</span>}
                        </TableCell>
                        <TableCell className="text-sm text-slate-600 max-w-[150px]">
                          {row.method ? (
                            <TooltipProvider>
                              <Tooltip>
                                <TooltipTrigger asChild>
                                  <span className="truncate block cursor-help">{row.method}</span>
                                </TooltipTrigger>
                                <TooltipContent className="max-w-xs">
                                  <p>{row.method}</p>
                                </TooltipContent>
                              </Tooltip>
                            </TooltipProvider>
                          ) : (
                            <span className="text-slate-300">—</span>
                          )}
                        </TableCell>
                        <TableCell className="text-sm text-slate-600 max-w-[200px]">
                          {row.comment ? (
                            <TooltipProvider>
                              <Tooltip>
                                <TooltipTrigger asChild>
                                  <span className="truncate block cursor-help">{row.comment}</span>
                                </TooltipTrigger>
                                <TooltipContent className="max-w-xs">
                                  <p className="whitespace-pre-wrap">{row.comment}</p>
                                </TooltipContent>
                              </Tooltip>
                            </TooltipProvider>
                          ) : (
                            <span className="text-slate-300">—</span>
                          )}
                        </TableCell>
                        {!isViewingHistorical && (
                          <TableCell className="text-right">
                            <div className="flex items-center justify-end gap-1">
                              <TooltipProvider>
                                <Tooltip>
                                  <TooltipTrigger asChild>
                                    <Button
                                      variant="ghost"
                                      size="icon"
                                      onClick={() => {
                                        setEditingRow(row)
                                        setIsAddDialogOpen(true)
                                      }}
                                    >
                                      <Edit className="h-4 w-4" />
                                    </Button>
                                  </TooltipTrigger>
                                  <TooltipContent>Edit</TooltipContent>
                                </Tooltip>
                              </TooltipProvider>
                              <TooltipProvider>
                                <Tooltip>
                                  <TooltipTrigger asChild>
                                    <Button
                                      variant="ghost"
                                      size="icon"
                                      className="text-destructive hover:text-destructive"
                                      onClick={() => handleDeleteRow(row.id)}
                                    >
                                      <Trash2 className="h-4 w-4" />
                                    </Button>
                                  </TooltipTrigger>
                                  <TooltipContent>Delete</TooltipContent>
                                </Tooltip>
                              </TooltipProvider>
                            </div>
                          </TableCell>
                        )}
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              </div>

              <div className="mt-2 text-xs text-slate-400 text-right">
                {viewingVersion.rows.length} specification
                {viewingVersion.rows.length !== 1 ? "s" : ""}
              </div>
            </>
          )}
        </CardContent>
      </Card>

      {/* Dialogs */}
      <AddEditSpecificationDialog
        open={isAddDialogOpen}
        onOpenChange={(open) => {
          setIsAddDialogOpen(open)
          if (!open) setEditingRow(null)
        }}
        initialValues={editingRow ?? undefined}
        onSubmit={editingRow ? handleEditRow : handleAddRow}
        existingRowsInVersion={latestVersion.rows}
      />

      <VersionHistoryDialog
        open={isHistoryDialogOpen}
        onOpenChange={setIsHistoryDialogOpen}
        versions={versions}
        currentVersionId={latestVersion.id}
        onViewVersion={handleViewVersion}
      />

      <CreateVersionDialog
        open={isCreateVersionDialogOpen}
        onOpenChange={setIsCreateVersionDialogOpen}
        currentVersionNumber={latestVersion.versionNumber}
        onConfirm={handleCreateVersion}
      />
    </>
  )
}
