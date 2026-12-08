// src/domains/formulation/features/projects/description/hooks/use-project-documents.ts
"use client"

import * as React from "react"
import { toast } from "sonner"
import {
  deleteProjectDocument,
  downloadProjectDocument,
  listProjectDocuments,
  uploadProjectDocument,
} from "../../api/project-documents"
import { MAX_ATTACHMENT_BYTES } from "../../lib/project-detail-fields"
import type { ProjectAttachment } from "../../types"

const PAGE_SIZE = 10

/**
 * The project's attached files (MP-729): a server-paginated list, newest first, with
 * upload, download and delete. Errors from the server are shown by the apiClient
 * interceptor; this hook adds the success toasts and the client-side size check.
 */
export function useProjectDocuments(projectId: string) {
  const [attachments, setAttachments] = React.useState<ProjectAttachment[]>([])
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)
  const [uploading, setUploading] = React.useState(false)
  const [currentPage, setCurrentPage] = React.useState(0)
  const [totalPages, setTotalPages] = React.useState(0)
  const [totalElements, setTotalElements] = React.useState(0)

  const fetchPage = React.useCallback(
    async (page: number) => {
      setLoading(true)
      setError(null)
      try {
        const result = await listProjectDocuments(projectId, page, PAGE_SIZE)
        // A delete can empty the last page: step back to the previous one.
        if (result.attachments.length === 0 && page > 0) {
          setCurrentPage(page - 1)
          return
        }
        setAttachments(result.attachments)
        setTotalPages(result.totalPages)
        setTotalElements(result.totalElements)
      } catch (e: unknown) {
        setError(e instanceof Error ? e : new Error("Failed to load the files"))
      } finally {
        setLoading(false)
      }
    },
    [projectId],
  )

  React.useEffect(() => {
    void fetchPage(currentPage)
  }, [fetchPage, currentPage])

  const refetch = React.useCallback(() => fetchPage(currentPage), [fetchPage, currentPage])

  const upload = React.useCallback(
    async (file: File) => {
      if (file.size > MAX_ATTACHMENT_BYTES) {
        toast.error("The file is larger than 25 MB.")
        return
      }
      setUploading(true)
      try {
        await uploadProjectDocument(projectId, file)
        toast.success(`"${file.name}" uploaded`)
        // Newest first: the new file is on the first page.
        if (currentPage === 0) await fetchPage(0)
        else setCurrentPage(0)
      } catch {
        // The apiClient interceptor already showed the server's message.
      } finally {
        setUploading(false)
      }
    },
    [projectId, currentPage, fetchPage],
  )

  /** Deletes the file. Rethrows on failure so the confirmation dialog stays open. */
  const remove = React.useCallback(
    async (attachment: ProjectAttachment) => {
      await deleteProjectDocument(projectId, attachment.id)
      toast.success(`"${attachment.fileName}" deleted`)
      await fetchPage(currentPage)
    },
    [projectId, currentPage, fetchPage],
  )

  const download = React.useCallback(
    async (attachment: ProjectAttachment) => {
      try {
        const blob = await downloadProjectDocument(projectId, attachment.id)
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement("a")
        link.href = url
        link.download = attachment.fileName
        document.body.appendChild(link)
        link.click()
        // Let the browser start the download before the object URL is released.
        setTimeout(() => {
          link.remove()
          window.URL.revokeObjectURL(url)
        }, 100)
      } catch {
        // The apiClient interceptor already showed the error.
      }
    },
    [projectId],
  )

  const nextPage = React.useCallback(() => {
    setCurrentPage((p) => (p + 1 < totalPages ? p + 1 : p))
  }, [totalPages])

  const previousPage = React.useCallback(() => {
    setCurrentPage((p) => (p > 0 ? p - 1 : p))
  }, [])

  return {
    attachments,
    loading,
    error,
    uploading,
    currentPage,
    totalPages,
    totalElements,
    refetch,
    nextPage,
    previousPage,
    upload,
    remove,
    download,
  }
}
