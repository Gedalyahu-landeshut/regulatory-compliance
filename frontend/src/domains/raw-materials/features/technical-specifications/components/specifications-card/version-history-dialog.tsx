"use client"

import { format } from "date-fns"
import { History, Eye, GitBranch } from "lucide-react"

import type { SpecVersionResponse } from "@/domains/raw-materials/api/specification-versions"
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
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"

// ============================================================================
// Helpers
// ============================================================================

function formatDate(dateString: string): string {
  try {
    return format(new Date(dateString), "MMM d, yyyy HH:mm")
  } catch {
    return dateString
  }
}

// ============================================================================
// Props
// ============================================================================

interface VersionHistoryDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  versions: SpecVersionResponse[]
  currentVersionId: string
  onViewVersion: (versionId: string) => void
}

// ============================================================================
// Component
// ============================================================================

export function VersionHistoryDialog({
  open,
  onOpenChange,
  versions,
  currentVersionId,
  onViewVersion,
}: VersionHistoryDialogProps) {
  // Show most recent first
  const sortedVersions = [...versions].sort((a, b) => b.versionNumber - a.versionNumber)

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="w-[70vw]! max-w-none! max-h-[80vh] overflow-auto">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <History className="h-5 w-5" />
            Specification Version History
          </DialogTitle>
          <DialogDescription>
            All past versions are stored and remain read-only. Click the eye icon to browse a
            historical snapshot.
          </DialogDescription>
        </DialogHeader>

        <div className="rounded-md border overflow-x-auto">
          <Table>
            <TableHeader>
              <TableRow className="bg-slate-50">
                <TableHead className="w-[90px]">Version</TableHead>
                <TableHead className="w-[110px]">Status</TableHead>
                <TableHead className="w-[175px]">Created On</TableHead>
                <TableHead className="w-[130px]">Created By</TableHead>
                <TableHead className="w-[175px]">Updated On</TableHead>
                <TableHead className="w-[130px]">Updated By</TableHead>
                <TableHead className="w-[80px] text-right">Rows</TableHead>
                <TableHead className="w-[70px]">View</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {sortedVersions.map((version) => {
                const isCurrent = version.id === currentVersionId
                return (
                  <TableRow key={version.id}>
                    <TableCell className="font-medium">
                      <div className="flex items-center gap-1.5">
                        <GitBranch className="h-3.5 w-3.5 text-slate-400" />
                        V{version.versionNumber}
                      </div>
                    </TableCell>
                    <TableCell>
                      <Badge
                        variant="outline"
                        className={
                          isCurrent
                            ? "bg-green-50 text-green-700 border-green-200"
                            : "bg-slate-50 text-slate-500 border-slate-200"
                        }
                      >
                        {isCurrent ? "Current" : "Superseded"}
                      </Badge>
                    </TableCell>
                    <TableCell className="text-sm text-slate-700">
                      {formatDate(version.createdDate)}
                    </TableCell>
                    <TableCell className="text-sm text-slate-700">{version.createdBy}</TableCell>
                    <TableCell className="text-sm text-slate-700">
                      {formatDate(version.modifiedDate)}
                    </TableCell>
                    <TableCell className="text-sm text-slate-700">{version.modifiedBy}</TableCell>
                    <TableCell className="text-right text-sm text-slate-600">
                      {version.rows.length}
                    </TableCell>
                    <TableCell>
                      {!isCurrent && (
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
                            <TooltipContent>View V{version.versionNumber}</TooltipContent>
                          </Tooltip>
                        </TooltipProvider>
                      )}
                    </TableCell>
                  </TableRow>
                )
              })}
            </TableBody>
          </Table>
        </div>
      </DialogContent>
    </Dialog>
  )
}
