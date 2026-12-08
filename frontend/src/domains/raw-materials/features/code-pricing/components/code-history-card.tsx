"use client"

import * as React from "react"
import { History, ChevronLeft, ChevronRight, AlertTriangle } from "lucide-react"

import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/shared/ui/card"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { Button } from "@/shared/ui/button"
import { Skeleton } from "@/shared/ui/skeleton"
import { Alert, AlertDescription } from "@/shared/ui/alert"

import { useCodeHistory } from "@/domains/raw-materials/hooks/code-pricing/code-history-card"

// ============================================================================
// Types
// ============================================================================

interface CodeHistoryCardProps {
  rawMaterialId: string
}

export interface CodeHistoryCardRef {
  refetch: () => Promise<void>
}

// ============================================================================
// Helper Functions
// ============================================================================

function formatDate(dateString: string): string {
  if (!dateString) return "—"
  const date = new Date(dateString)
  return date.toLocaleDateString("en-US", {
    year: "numeric",
    month: "short",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  })
}

// ============================================================================
// Component
// ============================================================================

/**
 * Code History Card
 *
 * Shows the history of code changes for a raw material.
 * Read-only view with pagination - tracks previous codes per site.
 * Exposes refetch via ref for external refresh triggers.
 */
export const CodeHistoryCard = React.forwardRef<CodeHistoryCardRef, CodeHistoryCardProps>(
  function CodeHistoryCard({ rawMaterialId }, ref) {
    const {
      records,
      loading,
      error,
      totalPages,
      totalElements,
      currentPage,
      setPage,
      refetch,
    } = useCodeHistory(rawMaterialId)

    // Expose refetch to parent via ref
    React.useImperativeHandle(ref, () => ({
      refetch,
    }), [refetch])

    // Loading state
    if (loading && records.length === 0) {
      return (
        <Card>
          <CardHeader>
            <Skeleton className="h-6 w-32" />
            <Skeleton className="h-4 w-64 mt-2" />
          </CardHeader>
          <CardContent>
            <Skeleton className="h-48 w-full" />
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
              <History className="h-5 w-5" />
              Code History
            </CardTitle>
          </CardHeader>
          <CardContent>
            <Alert className="bg-red-50 border-red-200">
              <AlertTriangle className="h-4 w-4 text-red-600" />
              <AlertDescription className="text-red-800">
                Failed to load code history: {error.message}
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
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <History className="h-5 w-5" />
            Code History
          </CardTitle>
          <CardDescription>
            Track previous raw material codes assigned to sites
          </CardDescription>
        </CardHeader>
        <CardContent>
          <div className="rounded-md border max-h-[250px] overflow-auto">
            <Table containerClassName="">
              <TableHeader className="sticky top-0 z-10 bg-slate-50 border-b">
                <TableRow>
                  <TableHead className="min-w-[120px]">Site</TableHead>
                  <TableHead className="min-w-[150px]">Previous Code</TableHead>
                  <TableHead className="min-w-[180px]">Original Date</TableHead>
                  <TableHead className="min-w-[180px]">Changed On</TableHead>
                  <TableHead className="min-w-[120px]">Changed By</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {records.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={5} className="h-24 text-center text-muted-foreground">
                      No code history yet. History records are created automatically when site codes change.
                    </TableCell>
                  </TableRow>
                ) : (
                  records.map((record) => (
                    <TableRow key={record.id}>
                      <TableCell className="font-medium">
                        {record.siteName}
                      </TableCell>
                      <TableCell className="font-mono text-sm">
                        {record.previousCode || "—"}
                      </TableCell>
                      <TableCell className="text-sm text-muted-foreground">
                        {record.previousCodeDate ? formatDate(record.previousCodeDate) : "—"}
                      </TableCell>
                      <TableCell className="text-sm text-muted-foreground">
                        {formatDate(record.createdDate)}
                      </TableCell>
                      <TableCell className="text-sm text-muted-foreground">
                        {record.createdBy || "—"}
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
        </CardContent>
      </Card>
    )
  })
