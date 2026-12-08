/**
 * useDocumentsDialog Hook
 *
 * Manages all document dialog and action logic:
 * - Dialog open/close state
 * - Editing document state
 * - Form submission for add/edit operations
 * - File upload handling
 * - Download operations
 * - View in new tab operations
 *
 * Separates all business logic from the dumb documents table component.
 * Component only handles rendering and event binding.
 */
"use client"

import { useState, useCallback } from "react"
import { toast } from "sonner"
import type { SubstanceDocument, CreateDocumentRequest, UpdateDocumentRequest } from "../../api/documents"
import { downloadDocument } from "../../api/documents"

interface DocumentFormData extends CreateDocumentRequest {
  file?: File
}

interface DocumentEditFormData extends UpdateDocumentRequest {
  file?: File
}

export function useDocumentsDialog(
  substanceId: string,
  onCreate: (data: CreateDocumentRequest, file?: File) => Promise<SubstanceDocument>,
  onUpdate: (documentId: string, data: UpdateDocumentRequest) => Promise<SubstanceDocument>,
  onDelete: (documentId: string) => Promise<void>
) {
  // Dialog state
  const [isDialogOpen, setIsDialogOpen] = useState(false)
  const [editingDocument, setEditingDocument] = useState<SubstanceDocument | null>(null)
  const [dialogMode, setDialogMode] = useState<"add" | "edit">("add")
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [isDownloading, setIsDownloading] = useState(false)

  // Delete dialog state
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false)
  const [documentToDelete, setDocumentToDelete] = useState<SubstanceDocument | null>(null)

  // Handler: Open add dialog
  const handleOpenAddDialog = useCallback(() => {
    setEditingDocument(null)
    setDialogMode("add")
    setIsDialogOpen(true)
  }, [])

  // Handler: Open edit dialog
  const handleOpenEditDialog = useCallback((document: SubstanceDocument) => {
    setEditingDocument(document)
    setDialogMode("edit")
    setIsDialogOpen(true)
  }, [])

  // Handler: Close dialog
  const handleCloseDialog = useCallback(() => {
    setIsDialogOpen(false)
    setEditingDocument(null)
  }, [])

  // Handler: Form submission (create/edit)
  const handleFormSubmit = useCallback(
    async (formData: DocumentFormData | DocumentEditFormData) => {
      try {
        setIsSubmitting(true)

        // Prepare request data
        const requestData: CreateDocumentRequest | UpdateDocumentRequest = {
          documentName: formData.documentName,
          ...(formData.comment && { comment: formData.comment }),
        }

        if (dialogMode === "edit" && editingDocument) {
          await onUpdate(editingDocument.id, requestData as UpdateDocumentRequest)
          toast.success("Document updated successfully")
        } else {
          await onCreate(requestData as CreateDocumentRequest, (formData as DocumentFormData).file)
          toast.success("Document created successfully")
        }

        handleCloseDialog()
      } catch (error) {
        const errorMessage = error instanceof Error ? error.message : "Unknown error"
        const message = dialogMode === "edit" ? "Failed to update document" : "Failed to create document"
        toast.error(message)
        console.error(message, error)
      } finally {
        setIsSubmitting(false)
      }
    },
    [dialogMode, editingDocument, onCreate, onUpdate, handleCloseDialog]
  )

  // Handler: Open delete dialog
  const handleOpenDeleteDialog = useCallback((document: SubstanceDocument) => {
    setDocumentToDelete(document)
    setIsDeleteDialogOpen(true)
  }, [])

  // Handler: Confirm delete document
  const handleConfirmDelete = useCallback(async () => {
    if (!documentToDelete) return

    try {
      await onDelete(documentToDelete.id)
      toast.success("Document deleted successfully")
      setIsDeleteDialogOpen(false)
      setDocumentToDelete(null)
    } catch (error) {
      toast.error("Failed to delete document")
      console.error("Failed to delete document:", error)
    }
  }, [documentToDelete, onDelete])

  // Handler: Delete document (legacy - opens delete dialog)
  const handleDelete = useCallback(
    (doc: SubstanceDocument) => {
      handleOpenDeleteDialog(doc)
    },
    [handleOpenDeleteDialog]
  )

  // Handler: Download document
  const handleDownload = useCallback(
    async (doc: SubstanceDocument) => {
      try {
        setIsDownloading(true)
        const blob = await downloadDocument(substanceId, doc.id)

        // Create a download link
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement("a")
        link.href = url
        link.download = doc.fileName || `document-${doc.id}`
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        window.URL.revokeObjectURL(url)

        toast.success("Document downloaded successfully")
      } catch (error) {
        toast.error("Failed to download document")
        console.error("Failed to download document:", error)
      } finally {
        setIsDownloading(false)
      }
    },
    [substanceId]
  )

  // Handler: View document in new tab
  const handleViewDocument = useCallback(
    async (doc: SubstanceDocument) => {
      try {
        setIsDownloading(true)
        const blob = await downloadDocument(substanceId, doc.id)

        // Create a blob URL and open in new tab
        const url = window.URL.createObjectURL(blob)
        window.open(url, "_blank")

        // Clean up the URL after a delay to allow the new tab to load
        setTimeout(() => {
          window.URL.revokeObjectURL(url)
        }, 100)
      } catch (error) {
        toast.error("Failed to open document")
        console.error("Failed to open document:", error)
      } finally {
        setIsDownloading(false)
      }
    },
    [substanceId]
  )

  return {
    // Dialog state
    isDialogOpen,
    setIsDialogOpen,
    editingDocument,
    setEditingDocument,
    dialogMode,
    isSubmitting,
    isDownloading,

    // Delete dialog state
    isDeleteDialogOpen,
    setIsDeleteDialogOpen,
    documentToDelete,

    // Handlers
    handleOpenAddDialog,
    handleOpenEditDialog,
    handleCloseDialog,
    handleFormSubmit,
    handleDelete,
    handleOpenDeleteDialog,
    handleConfirmDelete,
    handleDownload,
    handleViewDocument,
  }
}
