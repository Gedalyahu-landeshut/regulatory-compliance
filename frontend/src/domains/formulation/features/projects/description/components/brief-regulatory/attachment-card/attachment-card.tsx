"use client"

import * as React from "react"
import { Download, Paperclip, Trash2, Upload } from "lucide-react"
import { format, parseISO } from "date-fns"
import { useProjectDocuments } from "../../../hooks/use-project-documents"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Input } from "@/shared/ui/input"
import { Skeleton } from "@/shared/ui/skeleton"
import { formatFileSize } from "../../../../lib/project-detail-fields"
import type { ProjectAttachment } from "../../../../types"

interface AttachmentCardProps {
  projectId: string
  /** True while another card of the tab is being edited. */
  disabled?: boolean
}

/** Files attached to the project (MP-729): upload, list, download, delete. */
export function AttachmentCard({ projectId, disabled }: AttachmentCardProps) {
  const {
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
  } = useProjectDocuments(projectId)
  const fileInputRef = React.useRef<HTMLInputElement>(null)
  const [toDelete, setToDelete] = React.useState<ProjectAttachment | null>(null)

  const onFileChosen = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0] ?? null
    // Clear the input so choosing the same file again still triggers a change.
    e.target.value = ""
    if (file) await upload(file)
  }

  return (
    <Card className="border-slate-200 bg-white shadow-sm">
      <CardHeader className="flex flex-row items-center justify-between gap-2">
        <CardTitle className="text-base">
          Attached documents{totalElements > 0 ? ` (${totalElements})` : ""}
        </CardTitle>
        <Button
          variant="outline"
          size="sm"
          disabled={disabled || uploading}
          onClick={() => fileInputRef.current?.click()}
        >
          <Upload className="mr-1.5 h-3.5 w-3.5" /> {uploading ? "Uploading…" : "Upload"}
        </Button>
        <Input ref={fileInputRef} type="file" className="hidden" onChange={onFileChosen} />
      </CardHeader>
      <CardContent>
        {loading && attachments.length === 0 ? (
          <div className="space-y-2">
            <Skeleton className="h-10 w-full" />
            <Skeleton className="h-10 w-full" />
          </div>
        ) : error ? (
          <div className="flex items-center justify-between gap-2 text-sm text-slate-500">
            <span>The files could not be loaded.</span>
            <Button variant="outline" size="sm" onClick={() => void refetch()}>Retry</Button>
          </div>
        ) : attachments.length === 0 ? (
          <span className="text-sm text-slate-400">No file attached</span>
        ) : (
          <div className="space-y-3">
            <ul className="divide-y divide-slate-100">
              {attachments.map((a) => (
                <li key={a.id} className="flex items-center justify-between gap-2 py-2">
                  <div className="flex min-w-0 items-center gap-2">
                    <Paperclip className="h-4 w-4 shrink-0 text-slate-500" />
                    <div className="min-w-0">
                      <div className="truncate text-sm font-medium text-slate-900">{a.fileName}</div>
                      <div className="text-[11px] text-slate-500">
                        {[
                          formatFileSize(a.fileSize),
                          a.uploadedBy,
                          a.uploadedAt ? format(parseISO(a.uploadedAt), "d MMM yyyy") : null,
                        ]
                          .filter(Boolean)
                          .join(" · ")}
                      </div>
                    </div>
                  </div>
                  <div className="flex shrink-0 items-center gap-1">
                    <Button variant="outline" size="sm" onClick={() => void download(a)}>
                      <Download className="mr-1.5 h-3.5 w-3.5" /> Download
                    </Button>
                    <Button
                      variant="ghost"
                      size="sm"
                      aria-label={`Delete ${a.fileName}`}
                      disabled={disabled}
                      onClick={() => setToDelete(a)}
                    >
                      <Trash2 className="h-3.5 w-3.5 text-red-600" />
                    </Button>
                  </div>
                </li>
              ))}
            </ul>
            {totalPages > 1 ? (
              <div className="flex items-center justify-end gap-2 text-xs text-slate-500">
                <span>Page {currentPage + 1} of {totalPages}</span>
                <Button variant="outline" size="sm" disabled={currentPage === 0 || loading} onClick={previousPage}>
                  Previous
                </Button>
                <Button
                  variant="outline"
                  size="sm"
                  disabled={currentPage + 1 >= totalPages || loading}
                  onClick={nextPage}
                >
                  Next
                </Button>
              </div>
            ) : null}
          </div>
        )}
      </CardContent>
      <DeleteConfirmationDialog
        open={toDelete !== null}
        onOpenChange={(open) => {
          if (!open) setToDelete(null)
        }}
        entry={toDelete}
        onConfirm={async () => {
          if (toDelete) await remove(toDelete)
        }}
        title="Delete file"
        getEntityName={(a) => a.fileName}
        getEntityType={() => "file"}
        warningMessage="This cannot be undone."
      />
    </Card>
  )
}
