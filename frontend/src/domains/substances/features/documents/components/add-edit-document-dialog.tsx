"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { Upload, X, FileText } from "lucide-react"
import * as z from "zod"

import type { SubstanceDocument } from "@/domains/substances/api/documents"
import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
  FormDescription,
} from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import { Textarea } from "@/shared/ui/textarea"
import { cn } from "@/shared/lib/utils"

const documentSchema = z.object({
  documentName: z.string().min(1, "Document name is required"),
  comment: z.string().optional(),
})

type DocumentFormValues = z.infer<typeof documentSchema>

interface AddEditDocumentDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  editingDocument: SubstanceDocument | null
  mode: "add" | "edit"
  onSubmit: (data: DocumentFormValues & { file?: File }) => Promise<void>
  isSubmitting: boolean
}

export function AddEditDocumentDialog({
  open,
  onOpenChange,
  editingDocument,
  mode,
  onSubmit,
  isSubmitting,
}: AddEditDocumentDialogProps) {
  const [selectedFile, setSelectedFile] = React.useState<File | null>(null)
  const [dragActive, setDragActive] = React.useState(false)
  const fileInputRef = React.useRef<HTMLInputElement>(null)

  const form = useForm<DocumentFormValues>({
    resolver: zodResolver(documentSchema),
    defaultValues: {
      documentName: editingDocument?.documentName || "",
      comment: editingDocument?.comment || "",
    },
  })

  // Update form when editingDocument or mode changes
  React.useEffect(() => {
    if (editingDocument && mode === "edit") {
      form.reset({
        documentName: editingDocument.documentName,
        comment: editingDocument.comment || "",
      })
      setSelectedFile(null)
    } else {
      form.reset({
        documentName: "",
        comment: "",
      })
      setSelectedFile(null)
    }
  }, [editingDocument, mode, form])

  const handleFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0]
    if (file) {
      setSelectedFile(file)
      // Auto-fill document name if empty
      if (!form.getValues("documentName")) {
        form.setValue("documentName", file.name.replace(/\.[^/.]+$/, ""))
      }
    }
  }

  const handleDrag = (e: React.DragEvent) => {
    e.preventDefault()
    e.stopPropagation()
    if (e.type === "dragenter" || e.type === "dragover") {
      setDragActive(true)
    } else if (e.type === "dragleave") {
      setDragActive(false)
    }
  }

  const handleDrop = (e: React.DragEvent) => {
    e.preventDefault()
    e.stopPropagation()
    setDragActive(false)

    const file = e.dataTransfer.files?.[0]
    if (file) {
      setSelectedFile(file)
      // Auto-fill document name if empty
      if (!form.getValues("documentName")) {
        form.setValue("documentName", file.name.replace(/\.[^/.]+$/, ""))
      }
    }
  }

  const handleRemoveFile = () => {
    setSelectedFile(null)
    if (fileInputRef.current) {
      fileInputRef.current.value = ""
    }
  }

  const formatFileSize = (bytes: number): string => {
    if (bytes === 0) return "0 Bytes"
    const k = 1024
    const sizes = ["Bytes", "KB", "MB", "GB"]
    const i = Math.floor(Math.log(bytes) / Math.log(k))
    return Math.round(bytes / Math.pow(k, i) * 100) / 100 + " " + sizes[i]
  }

  const handleSubmit = async (data: DocumentFormValues) => {
    await onSubmit({ ...data, file: selectedFile || undefined })
    form.reset()
    setSelectedFile(null)
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-2xl">
        <DialogHeader>
          <DialogTitle>
            {mode === "edit" ? "Edit Document" : "Add New Document"}
          </DialogTitle>
          <DialogDescription>
            Attach relevant documents to this substance for regulatory and technical documentation.
          </DialogDescription>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(handleSubmit)} className="space-y-4">
            {/* File Upload */}
            <div className="space-y-2">
              <label className="text-sm font-medium">
                Upload Document {mode === "add" && "*"}
              </label>

              {/* Drag and Drop Area */}
              <div
                onDragEnter={handleDrag}
                onDragLeave={handleDrag}
                onDragOver={handleDrag}
                onDrop={handleDrop}
                className={cn(
                  "relative rounded-lg border-2 border-dashed p-6 transition-colors",
                  dragActive
                    ? "border-primary bg-primary/5"
                    : "border-slate-300 hover:border-slate-400",
                  selectedFile && "border-green-500 bg-green-50/50"
                )}
              >
                {!selectedFile ? (
                  <div className="flex flex-col items-center justify-center gap-2 text-center">
                    <Upload className="h-8 w-8 text-muted-foreground" />
                    <div className="text-sm">
                      <span className="font-medium text-primary">Click to upload</span>
                      {" or drag and drop"}
                    </div>
                    <p className="text-xs text-muted-foreground">
                      PDF, DOC, DOCX, XLS, XLSX, or images (max 10MB)
                    </p>
                    <input
                      ref={fileInputRef}
                      type="file"
                      onChange={handleFileChange}
                      accept=".pdf,.doc,.docx,.xls,.xlsx,.png,.jpg,.jpeg"
                      className="absolute inset-0 w-full h-full opacity-0 cursor-pointer"
                      disabled={isSubmitting}
                    />
                  </div>
                ) : (
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-3">
                      <div className="rounded-lg bg-primary/10 p-2">
                        <FileText className="h-5 w-5 text-primary" />
                      </div>
                      <div>
                        <p className="text-sm font-medium">{selectedFile.name}</p>
                        <p className="text-xs text-muted-foreground">
                          {formatFileSize(selectedFile.size)}
                        </p>
                      </div>
                    </div>
                    <Button
                      type="button"
                      variant="ghost"
                      size="sm"
                      onClick={handleRemoveFile}
                      disabled={isSubmitting}
                      className="h-8 w-8 p-0"
                    >
                      <X className="h-4 w-4" />
                    </Button>
                  </div>
                )}
              </div>

              {mode === "edit" && editingDocument?.fileName && !selectedFile && (
                <p className="text-xs text-muted-foreground">
                  Current file: {editingDocument.fileName}
                  {editingDocument.fileSize && ` (${formatFileSize(editingDocument.fileSize)})`}
                </p>
              )}

              {mode === "edit" && (
                <p className="text-xs text-muted-foreground">
                  Upload a new file to replace the existing one
                </p>
              )}
            </div>

            {/* Document Name */}
            <FormField
              control={form.control}
              name="documentName"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Document Name *</FormLabel>
                  <FormControl>
                    <Input
                      {...field}
                      placeholder="e.g., Safety Data Sheet, Certificate of Analysis"
                    />
                  </FormControl>
                  <FormDescription className="text-xs">
                    Auto-filled from filename, you can customize it
                  </FormDescription>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Comment */}
            <FormField
              control={form.control}
              name="comment"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Comment</FormLabel>
                  <FormControl>
                    <Textarea
                      {...field}
                      placeholder="Add any relevant comments about this document..."
                      className="min-h-[100px]"
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

            <DialogFooter>
              <Button
                type="button"
                variant="outline"
                onClick={() => onOpenChange(false)}
                disabled={isSubmitting}
              >
                Cancel
              </Button>
              <Button
                type="submit"
                disabled={isSubmitting || (mode === "add" && !selectedFile)}
                title={mode === "add" && !selectedFile ? "Please select a file" : ""}
              >
                {isSubmitting
                  ? "Saving..."
                  : mode === "edit"
                  ? "Update Document"
                  : "Add Document"}
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
