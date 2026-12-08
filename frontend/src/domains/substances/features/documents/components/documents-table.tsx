"use client"

import * as React from "react"
import { format } from "date-fns"
import { Plus, FileText, Download, Edit, Trash2, Eye } from "lucide-react"

import { useDocuments } from "@/domains/substances/hooks/documents/use-documents"
import { useDocumentsDialog } from "@/domains/substances/hooks/documents/use-documents-dialog"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { ScrollArea } from "@/shared/ui/scroll-area"
import { AddEditDocumentDialog } from "./add-edit-document-dialog"
import { DeleteDocumentDialog } from "./delete-document-dialog"

interface DocumentsTableProps {
  substanceId: string
}

/**
 * DocumentsTable Component
 *
 * Dumb presentation component that displays documents for a substance.
 * All business logic is delegated to useDocuments and useDocumentsDialog hooks.
 *
 * Responsibilities:
 * - Render document table with scrollable area
 * - Show empty state when no documents
 * - Show loading state during fetch
 * - Show error state on failure
 * - Bind dialog event handlers
 */
export function DocumentsTable({ substanceId }: DocumentsTableProps) {
  // Data management hook
  const { documents, count, loading, error, create, update, remove } = useDocuments(substanceId)

  // Dialog management hook
  const {
    isDialogOpen,
    setIsDialogOpen,
    editingDocument,
    dialogMode,
    isSubmitting,
    isDownloading,
    isDeleteDialogOpen,
    setIsDeleteDialogOpen,
    documentToDelete,
    handleOpenAddDialog,
    handleOpenEditDialog,
    handleDelete,
    handleConfirmDelete,
    handleDownload,
    handleFormSubmit,
    handleViewDocument,
  } = useDocumentsDialog(substanceId, create, update, remove)

  if (error) {
    return (
      <Card>
        <CardContent className="py-8">
          <p className="text-center text-destructive">
            Error loading documents: {error.message}
          </p>
        </CardContent>
      </Card>
    )
  }

  return (
    <>
      <Card>
        <CardHeader>
          <div className="flex items-start justify-between">
            <div>
              <CardTitle className="flex items-center gap-2">
                <FileText className="h-5 w-5" />
                Document Management
              </CardTitle>
              <CardDescription>
                Attach relevant documents for regulatory and technical documentation
              </CardDescription>
            </div>
            <Button onClick={handleOpenAddDialog} className="gap-2">
              <Plus className="h-4 w-4" />
              Add Document
            </Button>
          </div>
        </CardHeader>
        <CardContent>
          {loading ? (
            <div className="flex items-center justify-center py-8">
              <p className="text-muted-foreground">Loading documents...</p>
            </div>
          ) : documents.length === 0 ? (
            <div className="flex flex-col items-center justify-center py-12 text-center">
              <FileText className="h-12 w-12 text-muted-foreground mb-4" />
              <p className="text-muted-foreground mb-2">No documents attached</p>
              <p className="text-sm text-muted-foreground mb-4">
                Start by adding your first document
              </p>
              <Button onClick={handleOpenAddDialog} variant="outline" className="gap-2">
                <Plus className="h-4 w-4" />
                Add Document
              </Button>
            </div>
          ) : (
            <div className="rounded-md border">
              <ScrollArea className="h-[400px]">
                <Table>
                  <TableHeader className="sticky top-0 bg-slate-50/50 z-10">
                    <TableRow>
                      <TableHead className="w-[22%]">Document Name</TableHead>
                      <TableHead className="w-[20%]">File</TableHead>
                      <TableHead className="w-[24%]">Comment</TableHead>
                      <TableHead className="w-[14%]">Created On</TableHead>
                      <TableHead className="w-[12%]">Created By</TableHead>
                      <TableHead className="w-[8%]">Actions</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {documents.map((document) => (
                      <TableRow key={document.id}>
                        <TableCell>
                          <div className="flex items-center gap-2">
                            <FileText className="h-4 w-4 text-muted-foreground flex-shrink-0" />
                            <span className="font-medium">{document.documentName}</span>
                          </div>
                        </TableCell>
                        <TableCell>
                          {document.fileName ? (
                            <div className="flex items-center gap-2">
                              <span
                                className="text-sm truncate max-w-[120px]"
                                title={document.fileName}
                              >
                                {document.fileName}
                              </span>
                              {document.fileSize && (
                                <span className="text-xs text-muted-foreground whitespace-nowrap">
                                  ({(document.fileSize / 1024).toFixed(1)} KB)
                                </span>
                              )}
                            </div>
                          ) : (
                            <span className="text-sm text-muted-foreground">—</span>
                          )}
                        </TableCell>
                        <TableCell>
                          <span className="text-sm text-muted-foreground line-clamp-2">
                            {document.comment || "—"}
                          </span>
                        </TableCell>
                        <TableCell>
                          <span className="text-sm">
                            {document.createdDate
                              ? format(new Date(document.createdDate), "MMM d, yyyy")
                              : "—"}
                          </span>
                        </TableCell>
                        <TableCell>
                          <span className="text-sm">{document.createdBy || "—"}</span>
                        </TableCell>
                        <TableCell>
                          <div className="flex items-center gap-1">
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={() => handleViewDocument(document)}
                              disabled={isDownloading}
                              className="h-8 w-8 p-0"
                              title="View document in new tab"
                            >
                              <Eye className="h-4 w-4" />
                            </Button>
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={() => handleDownload(document)}
                              disabled={isDownloading}
                              className="h-8 w-8 p-0"
                              title="Download document"
                            >
                              <Download className="h-4 w-4" />
                            </Button>
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={() => handleOpenEditDialog(document)}
                              className="h-8 w-8 p-0"
                              title="Edit document"
                            >
                              <Edit className="h-4 w-4" />
                            </Button>
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={() => handleDelete(document)}
                              className="h-8 w-8 p-0 text-destructive hover:text-destructive"
                              title="Delete document"
                            >
                              <Trash2 className="h-4 w-4" />
                            </Button>
                          </div>
                        </TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              </ScrollArea>
            </div>
          )}

          {documents.length > 0 && (
            <div className="mt-4 text-sm text-muted-foreground">
              Total: {count} document{count !== 1 ? "s" : ""}
            </div>
          )}
        </CardContent>
      </Card>

      <AddEditDocumentDialog
        open={isDialogOpen}
        onOpenChange={setIsDialogOpen}
        editingDocument={editingDocument}
        mode={dialogMode}
        onSubmit={handleFormSubmit}
        isSubmitting={isSubmitting}
      />

      <DeleteDocumentDialog
        open={isDeleteDialogOpen}
        onOpenChange={setIsDeleteDialogOpen}
        document={documentToDelete}
        onConfirm={handleConfirmDelete}
      />
    </>
  )
}
