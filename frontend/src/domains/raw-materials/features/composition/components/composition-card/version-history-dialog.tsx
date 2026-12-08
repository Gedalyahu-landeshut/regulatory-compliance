"use client"

import * as React from "react"
import { format } from "date-fns"
import { History, ChevronLeft, ChevronRight, Loader2, Eye, GitCompareArrows } from "lucide-react"

import { useCompositionHistory } from "@/domains/raw-materials/hooks/composition"
import type { CompositionStatus, CompositionVersionHistoryResponse } from "@/domains/raw-materials/api/composition"

import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { Badge } from "@/shared/ui/badge"
import { Skeleton } from "@/shared/ui/skeleton"
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"

// ============================================================================
// Types
// ============================================================================

interface VersionHistoryDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  rawMaterialId: string
  onViewVersion?: (compositionId: string) => void
  onCompareVersion?: (versionToCompare: CompositionVersionHistoryResponse, latestVersion: CompositionVersionHistoryResponse) => void
}

// ============================================================================
// Helper Functions
// ============================================================================

function getStatusBadgeVariant(status: CompositionStatus) {
  switch (status) {
    case "ACTIVE":
      return "bg-green-100 text-green-800 border-green-300"
    case "DRAFT":
      return "bg-amber-100 text-amber-800 border-amber-300"
    case "SUPERSEDED":
      return "bg-slate-100 text-slate-600 border-slate-300"
    default:
      return "bg-slate-100 text-slate-600"
  }
}

function formatDate(dateString: string): string {
  try {
    return format(new Date(dateString), "MMM d, yyyy HH:mm")
  } catch {
    return dateString
  }
}

// ============================================================================
// Component
// ============================================================================

export function VersionHistoryDialog({
  open,
  onOpenChange,
  rawMaterialId,
  onViewVersion,
  onCompareVersion,
}: VersionHistoryDialogProps) {
  const {
    versions,
    loading,
    error,
    totalPages,
    currentPage,
    setPage,
    refetch,
  } = useCompositionHistory(rawMaterialId)

  // Refetch when dialog opens
  React.useEffect(() => {
    if (open) {
      refetch()
    }
  }, [open, refetch])

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="w-[50vw]! max-w-none! max-h-[80vh]">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <History className="h-5 w-5" />
            Composition Version History
          </DialogTitle>
          <DialogDescription>
            View all versions of this composition. Only the latest version can be active.
          </DialogDescription>
        </DialogHeader>

        <div className="overflow-auto">
          {loading ? (
            <div className="space-y-2">
              {[...Array(5)].map((_, i) => (
                <Skeleton key={i} className="h-12 w-full" />
              ))}
            </div>
          ) : error ? (
            <div className="text-center py-8 text-red-600">
              Failed to load version history. Please try again.
              <Button onClick={refetch} variant="outline" className="mt-4">
                Retry
              </Button>
            </div>
          ) : versions.length === 0 ? (
            <div className="text-center py-8 text-muted-foreground">
              No version history available.
            </div>
          ) : (
            <>
              <div className="rounded-md border">
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead className="w-[80px]">Version</TableHead>
                      <TableHead className="w-[100px]">Status</TableHead>
                      <TableHead className="w-[150px]">Created</TableHead>
                      <TableHead className="w-[120px]">Created By</TableHead>
                      <TableHead>Comment</TableHead>
                      <TableHead className="w-[100px] text-right">Ingredients</TableHead>
                      <TableHead className="w-[100px] text-right">Total %</TableHead>
                      {(onViewVersion || onCompareVersion) && <TableHead className="w-[100px]">Actions</TableHead>}
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {versions.map((version) => (
                      <TableRow key={version.id}>
                        <TableCell className="font-medium">V{version.versionNumber}</TableCell>
                        <TableCell>
                          <Badge
                            variant="outline"
                            className={getStatusBadgeVariant(version.status)}
                          >
                            {version.status}
                          </Badge>
                        </TableCell>
                        <TableCell className="text-sm">
                          {formatDate(version.createdDate)}
                        </TableCell>
                        <TableCell className="text-sm">{version.createdBy}</TableCell>
                        <TableCell className="max-w-[250px]">
                          <TooltipProvider>
                            <Tooltip>
                              <TooltipTrigger asChild>
                                <span className="truncate block cursor-help">
                                  {version.versionComment}
                                </span>
                              </TooltipTrigger>
                              <TooltipContent className="max-w-sm">
                                <p className="whitespace-pre-wrap">{version.versionComment}</p>
                              </TooltipContent>
                            </Tooltip>
                          </TooltipProvider>
                        </TableCell>
                        <TableCell className="text-right">
                          {version.ingredientCount}
                          {version.allergenCount > 0 && (
                            <span className="text-orange-600 ml-1">
                              (+{version.allergenCount})
                            </span>
                          )}
                        </TableCell>
                        <TableCell className="text-right font-mono">
                          {version.totalPercentage != null ? `${version.totalPercentage.toFixed(2)}%` : "—"}
                        </TableCell>
                        {(onViewVersion || onCompareVersion) && (
                          <TableCell>
                            <div className="flex items-center gap-1">
                              {onViewVersion && (
                                <TooltipProvider>
                                  <Tooltip>
                                    <TooltipTrigger asChild>
                                      <Button
                                        variant="ghost"
                                        size="icon"
                                        onClick={() => onViewVersion(version.id)}
                                      >
                                        <Eye className="h-4 w-4" />
                                      </Button>
                                    </TooltipTrigger>
                                    <TooltipContent>View this version</TooltipContent>
                                  </Tooltip>
                                </TooltipProvider>
                              )}
                              {onCompareVersion && versions.length > 1 && version.id !== versions[0].id && (
                                <TooltipProvider>
                                  <Tooltip>
                                    <TooltipTrigger asChild>
                                      <Button
                                        variant="ghost"
                                        size="icon"
                                        onClick={() => onCompareVersion(version, versions[0])}
                                      >
                                        <GitCompareArrows className="h-4 w-4" />
                                      </Button>
                                    </TooltipTrigger>
                                    <TooltipContent>Compare with latest (V{versions[0].versionNumber})</TooltipContent>
                                  </Tooltip>
                                </TooltipProvider>
                              )}
                            </div>
                          </TableCell>
                        )}
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              </div>

              {/* Pagination */}
              {totalPages > 1 && (
                <div className="flex items-center justify-between mt-4">
                  <div className="text-sm text-muted-foreground">
                    Page {currentPage + 1} of {totalPages}
                  </div>
                  <div className="flex gap-2">
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => setPage(currentPage - 1)}
                      disabled={currentPage === 0}
                    >
                      <ChevronLeft className="h-4 w-4 mr-1" />
                      Previous
                    </Button>
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => setPage(currentPage + 1)}
                      disabled={currentPage >= totalPages - 1}
                    >
                      Next
                      <ChevronRight className="h-4 w-4 ml-1" />
                    </Button>
                  </div>
                </div>
              )}
            </>
          )}
        </div>
      </DialogContent>
    </Dialog>
  )
}
