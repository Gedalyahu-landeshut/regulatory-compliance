"use client"

import * as React from "react"
import {
  Download,
  FileText,
  MoreHorizontal,
  Trash2,
  Edit,
  Calendar,
  AlertCircle,
  CheckCircle,
  XCircle,
  Search,
  Upload,
  Sparkles,
} from "lucide-react"
import { format } from "date-fns"
import { toast } from "sonner"

import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/shared/ui/dropdown-menu"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Skeleton } from "@/shared/ui/skeleton"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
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
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { ScrollArea } from "@/shared/ui/scroll-area"

import { useDocuments } from "@/domains/raw-materials/hooks/documents"
import { DocumentDialog } from "./document-dialog"
import type { RawMaterialDocument, UpdateDocumentRequest, UploadDocumentRequest } from "@/domains/raw-materials/api/documents"
import { ExtractionWizard } from "./ai-extraction-wizard"

// ============================================================================
// Types & Constants
// ============================================================================

interface DocumentsListProps {
  rawMaterialId: string
}

// ============================================================================
// Component
// ============================================================================

export function DocumentsList({ rawMaterialId }: DocumentsListProps) {
  const {
    documents,
    loading,
    error,
    uploading,
    refetch,
    upload,
    update,
    remove,
    download,
    expirationSummary,
  } = useDocuments(rawMaterialId)

  const [searchTerm, setSearchTerm] = React.useState("")
  const [deleteDialogOpen, setDeleteDialogOpen] = React.useState(false)
  const [documentToDelete, setDocumentToDelete] = React.useState<RawMaterialDocument | null>(null)
  const [editingDocument, setEditingDocument] = React.useState<RawMaterialDocument | null>(null)
  const [createDialogOpen, setCreateDialogOpen] = React.useState(false)
  const [aiProcessing, setAiProcessing] = React.useState<string | null>(null)
  const [aiResults, setAiResults] = React.useState<any>(null)
  const [aiResultsDialogOpen, setAiResultsDialogOpen] = React.useState(false)

  // Filter documents based on search term
  const filteredDocuments = React.useMemo(() => {
    if (!searchTerm) return documents

    const term = searchTerm.toLowerCase()
    return documents.filter(
      (doc) =>
        doc.documentCore.name?.toLowerCase().includes(term) ||
        doc.documentCore.fileName.toLowerCase().includes(term) ||
        doc.documentType.name.toLowerCase().includes(term) ||
        doc.comment?.toLowerCase().includes(term)
    )
  }, [documents, searchTerm])

  // Handle document deletion
  const handleDeleteClick = (doc: RawMaterialDocument) => {
    setDocumentToDelete(doc)
    setDeleteDialogOpen(true)
  }

  const handleDeleteConfirm = async () => {
    if (!documentToDelete) return

    try {
      await remove(documentToDelete.id)
      setDeleteDialogOpen(false)
      setDocumentToDelete(null)
    } catch (error) {
      // Error is handled by the hook
      console.error("Delete failed:", error)
    }
  }

  // Format file size
  const formatFileSize = (bytes: number) => {
    if (bytes === 0) return "0 B"
    const k = 1024
    const sizes = ["B", "KB", "MB", "GB"]
    const i = Math.floor(Math.log(bytes) / Math.log(k))
    return `${parseFloat((bytes / Math.pow(k, i)).toFixed(2))} ${sizes[i]}`
  }

  // Handle AI reading
  const handleReadWithAI = async (doc: RawMaterialDocument) => {
    setAiProcessing(doc.id)
    try {
      // Download the file first
      const blob = await download(doc.id, doc.documentCore.fileName, true)

      if (!blob) {
        toast.error("Failed to download document")
        return
      }

      // Convert blob to File object
      const file = new File([blob], doc.documentCore.fileName, { type: blob.type })

      // Create form data
      const formData = new FormData()
      formData.append("pdf", file)
      formData.append("rawMaterialId", rawMaterialId)

      // Call AI extraction endpoint via Next.js API route
      // This proxies the request to the internal AI service in Kubernetes
      const aiResponse = await fetch("/api/ai/extract", {
        method: "POST",
        body: formData,
      })

      if (!aiResponse.ok) {
        const errorText = await aiResponse.text()
        throw new Error(`AI extraction failed: ${errorText}`)
      }

      const result = await aiResponse.json()
      toast.success("Document successfully processed with AI")
      console.log("AI extraction result:", result)

      // Show results in dialog
      setAiResults(result)
      setAiResultsDialogOpen(true)
    } catch (error) {
      console.error("AI reading error:", error)
      toast.error(error instanceof Error ? error.message : "Failed to process document with AI")
    } finally {
      setAiProcessing(null)
    }
  }

  // Loading state
  if (loading && documents.length === 0) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Documents</CardTitle>
          <CardDescription>Loading documents...</CardDescription>
        </CardHeader>
        <CardContent>
          <div className="space-y-3">
            {[1, 2, 3].map((i) => (
              <Skeleton key={i} className="h-16 w-full" />
            ))}
          </div>
        </CardContent>
      </Card>
    )
  }

  // Error state
  if (error && documents.length === 0) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Documents</CardTitle>
          <CardDescription className="text-red-500">
            Error loading documents: {error.message}
          </CardDescription>
        </CardHeader>
        <CardContent>
          <Button variant="outline" onClick={refetch}>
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
          <div className="flex items-start justify-between">
            <div className="space-y-1">
              <CardTitle>Documents</CardTitle>
              {/* Expiration Summary */}
              {expirationSummary && (
                <div className="flex flex-wrap gap-4 mt-3 text-sm">
                  <div className="flex items-center gap-2">
                    <CheckCircle className="h-4 w-4 text-green-600" />
                    <span>{expirationSummary.activeCount} Active</span>
                  </div>
                  {expirationSummary.expiringSoonCount > 0 && (
                    <div className="flex items-center gap-2">
                      <AlertCircle className="h-4 w-4 text-yellow-600" />
                      <span>{expirationSummary.expiringSoonCount} Expiring Soon</span>
                    </div>
                  )}
                  {expirationSummary.expiredCount > 0 && (
                    <div className="flex items-center gap-2">
                      <XCircle className="h-4 w-4 text-red-600" />
                      <span>{expirationSummary.expiredCount} Expired</span>
                    </div>
                  )}
                </div>
              )}
            </div>

            <Button onClick={() => setCreateDialogOpen(true)} className="gap-2">
              <Upload className="h-4 w-4" />
              Upload Document
            </Button>
          </div>

          {/* Search Bar */}
          <div className="mt-4 flex gap-2">
            <div className="relative flex-1">
              <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
              <Input
                placeholder="Search documents..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                className="pl-10"
              />
            </div>
          </div>
        </CardHeader>

        <CardContent>
          {filteredDocuments.length === 0 ? (
            <div className="text-center py-12 text-muted-foreground">
              <FileText className="mx-auto h-12 w-12 mb-4 opacity-50" />
              <p className="text-lg font-medium">No documents found</p>
              <p className="text-sm mt-1">
                {searchTerm
                  ? "Try adjusting your search"
                  : "Upload your first document to get started"}
              </p>
            </div>
          ) : (
            <div className="relative overflow-x-auto">
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Document Name</TableHead>
                    <TableHead>File Name</TableHead>
                    <TableHead>Type</TableHead>
                    <TableHead>Language</TableHead>
                    <TableHead>Document Date</TableHead>
                    <TableHead>Expiration</TableHead>
                    <TableHead>Comment</TableHead>
                    <TableHead>Size</TableHead>
                    <TableHead>Uploaded</TableHead>
                    <TableHead className="text-right">Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {filteredDocuments.map((doc) => (
                    <TableRow key={doc.id}>
                      <TableCell>
                        <div className="flex items-start gap-2">
                          <FileText className="h-4 w-4 mt-0.5 text-muted-foreground" />
                          <div className="font-medium">
                            {doc.documentCore.name || (
                              <span className="text-muted-foreground">-</span>
                            )}
                          </div>
                        </div>
                      </TableCell>
                      <TableCell>
                        <span className="text-sm">{doc.documentCore.fileName}</span>
                      </TableCell>
                      <TableCell>{doc.documentType.name}</TableCell>
                      <TableCell>
                        <Badge variant="outline">
                          {doc.language.code}
                        </Badge>
                      </TableCell>
                      <TableCell>
                        {doc.documentDate ? (
                          <div className="flex items-center gap-1">
                            <Calendar className="h-3 w-3 text-muted-foreground" />
                            <span className="text-sm">
                              {format(new Date(doc.documentDate + "T00:00:00"), "PP")}
                            </span>
                          </div>
                        ) : (
                          <span className="text-sm text-muted-foreground">-</span>
                        )}
                      </TableCell>
                      <TableCell>
                        {doc.documentExpirationDate ? (
                          <div className="flex items-center gap-1">
                            <Calendar className="h-3 w-3 text-muted-foreground" />
                            <span className="text-sm">
                              {format(new Date(doc.documentExpirationDate + "T00:00:00"), "PP")}
                            </span>
                          </div>
                        ) : (
                          <span className="text-sm text-muted-foreground">-</span>
                        )}
                      </TableCell>
                      <TableCell>
                        {doc.comment ? (
                          <span className="text-sm text-muted-foreground whitespace-pre-wrap break-words block max-w-xs">
                            {doc.comment}
                          </span>
                        ) : (
                          <span className="text-sm text-muted-foreground">-</span>
                        )}
                      </TableCell>
                      <TableCell>
                        <span className="text-sm text-muted-foreground">
                          {formatFileSize(doc.documentCore.fileSize)}
                        </span>
                      </TableCell>
                      <TableCell>
                        <div className="text-sm">
                          <div>{format(new Date(doc.createdOn), "PP")}</div>
                          <div className="text-xs text-muted-foreground">{doc.createdBy}</div>
                        </div>
                      </TableCell>
                      <TableCell className="text-right">
                        <DropdownMenu>
                          <DropdownMenuTrigger asChild>
                            <Button variant="ghost" size="icon">
                              <MoreHorizontal className="h-4 w-4" />
                              <span className="sr-only">Open menu</span>
                            </Button>
                          </DropdownMenuTrigger>
                          <DropdownMenuContent align="end">
                            <DropdownMenuItem
                              onClick={() =>
                                download(doc.id, doc.documentCore.fileName)
                              }
                            >
                              <Download className="mr-2 h-4 w-4" />
                              Download
                            </DropdownMenuItem>
                            <DropdownMenuItem onClick={() => setEditingDocument(doc)}>
                              <Edit className="mr-2 h-4 w-4" />
                              Edit Metadata
                            </DropdownMenuItem>
                            <DropdownMenuItem
                              onClick={() => handleReadWithAI(doc)}
                              disabled={aiProcessing === doc.id}
                            >
                              <Sparkles className="mr-2 h-4 w-4" />
                              {aiProcessing === doc.id ? "Processing..." : "Read with AI"}
                            </DropdownMenuItem>
                            <DropdownMenuSeparator />
                            <DropdownMenuItem
                              onClick={() => handleDeleteClick(doc)}
                              className="text-red-600"
                            >
                              <Trash2 className="mr-2 h-4 w-4" />
                              Delete
                            </DropdownMenuItem>
                          </DropdownMenuContent>
                        </DropdownMenu>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </div>
          )}
        </CardContent>
      </Card>

      {/* Create Document Dialog */}
      {createDialogOpen && (
        <DocumentDialog
          mode="create"
          rawMaterialId={rawMaterialId}
          onSuccess={async (file, metadata) => {
            await upload(file!, metadata as UploadDocumentRequest)
            setCreateDialogOpen(false)
          }}
          open={createDialogOpen}
          onOpenChange={setCreateDialogOpen}
        />
      )}

      {/* Edit Document Dialog */}
      {editingDocument && (
        <DocumentDialog
          mode="edit"
          document={editingDocument}
          onSuccess={async (_, metadata) => {
            await update(editingDocument.id, metadata as UpdateDocumentRequest)
            setEditingDocument(null)
          }}
          open={!!editingDocument}
          onOpenChange={(open) => !open && setEditingDocument(null)}
        />
      )}

      {/* Delete Confirmation Dialog */}
      <AlertDialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Are you sure?</AlertDialogTitle>
            <AlertDialogDescription>
              This will permanently delete the document &quot;{documentToDelete?.documentCore.fileName}&quot;.
              This action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel onClick={() => setDocumentToDelete(null)}>
              Cancel
            </AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDeleteConfirm}
              className="bg-red-600 hover:bg-red-700"
            >
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>

      {/* AI Processing Loading Overlay */}
      {aiProcessing && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <Card className="w-96">
            <CardContent className="pt-6">
              <div className="flex flex-col items-center gap-4">
                <div className="relative">
                  <Sparkles className="h-16 w-16 text-primary animate-pulse" />
                  <div className="absolute inset-0 animate-ping">
                    <Sparkles className="h-16 w-16 text-primary opacity-20" />
                  </div>
                </div>
                <div className="text-center space-y-2">
                  <h3 className="text-lg font-semibold">Processing Document with AI</h3>
                  <p className="text-sm text-muted-foreground">
                    Extracting data from your document...
                  </p>
                </div>
                <div className="w-full bg-secondary h-2 rounded-full overflow-hidden">
                  <div className="h-full bg-primary animate-[loading_2s_ease-in-out_infinite]" />
                </div>
              </div>
            </CardContent>
          </Card>
        </div>
      )}

      {/* AI Results Wizard Dialog */}
      <Dialog open={aiResultsDialogOpen} onOpenChange={setAiResultsDialogOpen}>
        <DialogContent className="!max-w-[95vw] w-[95vw] h-[90vh] flex flex-col p-6">
          {aiResults && aiResults.extractions && (
            <ExtractionWizard
              extractions={aiResults.extractions}
              rawMaterialId={rawMaterialId}
              onComplete={() => {
                toast.success("All extractions reviewed")
                setAiResultsDialogOpen(false)
                setAiResults(null)
              }}
              onCancel={() => {
                setAiResultsDialogOpen(false)
                setAiResults(null)
              }}
            />
          )}
        </DialogContent>
      </Dialog>
    </>
  )
}