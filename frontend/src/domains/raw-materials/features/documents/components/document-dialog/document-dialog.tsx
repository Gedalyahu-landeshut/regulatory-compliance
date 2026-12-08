"use client"

import * as React from "react"
import { Upload, FileText, Calendar as CalendarIcon, Loader2 } from "lucide-react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { format } from "date-fns"
import { toast } from "sonner"

import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/shared/ui/dialog"
import {
  Form,
  FormControl,
  FormDescription,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import { Textarea } from "@/shared/ui/textarea"
import { Combobox } from "@/shared/ui/combobox"
import { Calendar } from "@/shared/ui/calendar"
import { Popover, PopoverContent, PopoverTrigger } from "@/shared/ui/popover"
import { cn } from "@/shared/lib/utils"
import { getDocumentTypes, getLanguages } from "@/domains/raw-materials/api/reference-data"
import type { DocumentType, Language, RawMaterialDocument } from "@/shared/types"
import type { UploadDocumentRequest, UpdateDocumentRequest } from "@/domains/raw-materials/api/documents"

// ============================================================================
// Types & Schema
// ============================================================================

const MAX_FILE_SIZE = 10 * 1024 * 1024 // 10MB
const ACCEPTED_FILE_TYPES = [
  "application/pdf",
  "application/msword",
  "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
  "application/vnd.ms-excel",
  "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
  "image/jpeg",
  "image/png",
  "text/plain",
]

// Schema for create mode (file required)
const createSchema = z.object({
  file: z
    .instanceof(File)
    .refine((file) => file.size <= MAX_FILE_SIZE, `Max file size is 10MB`)
    .refine(
      (file) => ACCEPTED_FILE_TYPES.includes(file.type),
      "Please upload a valid document (PDF, Word, Excel, Image, or Text)"
    ),
  documentName: z.string().min(1, "Document name is required").max(255),
  documentTypeId: z.string().min(1, "Document type is required"),
  languageCode: z.string().min(1, "Language is required"),
  documentDate: z.string().optional(),
  documentExpirationDate: z.string().optional(),
  documentRequestDate: z.string().optional(),
  comment: z.string().max(1000).optional(),
})

// Schema for edit mode (file not required)
const editSchema = z.object({
  documentName: z.string().min(1, "Document name is required").max(255),
  documentTypeId: z.string().min(1, "Document type is required"),
  languageCode: z.string().min(1, "Language is required"),
  documentDate: z.string().optional(),
  documentExpirationDate: z.string().optional(),
  documentRequestDate: z.string().optional(),
  comment: z.string().max(1000).optional(),
})

type CreateFormData = z.infer<typeof createSchema>
type EditFormData = z.infer<typeof editSchema>

interface DocumentDialogProps {
  mode: "create" | "edit"
  rawMaterialId?: string // Required for create mode
  document?: RawMaterialDocument // Required for edit mode
  onSuccess: (file?: File, metadata?: UploadDocumentRequest | UpdateDocumentRequest) => Promise<any>
  isSubmitting?: boolean
  trigger?: React.ReactNode
  open?: boolean
  onOpenChange?: (open: boolean) => void
}

// ============================================================================
// Component
// ============================================================================

export function DocumentDialog({
  mode,
  rawMaterialId,
  document,
  onSuccess,
  isSubmitting = false,
  trigger,
  open: controlledOpen,
  onOpenChange: controlledOnOpenChange,
}: DocumentDialogProps) {
  const [internalOpen, setInternalOpen] = React.useState(false)
  const [selectedFile, setSelectedFile] = React.useState<File | null>(null)

  // Use controlled or uncontrolled state
  const open = controlledOpen !== undefined ? controlledOpen : internalOpen
  const setOpen = controlledOnOpenChange || setInternalOpen

  // Reference data states
  const [documentTypes, setDocumentTypes] = React.useState<DocumentType[]>([])
  const [languages, setLanguages] = React.useState<Language[]>([])
  const [loadingReferenceData, setLoadingReferenceData] = React.useState(false)

  // Date states
  const [documentDate, setDocumentDate] = React.useState<Date | undefined>(undefined)
  const [expirationDate, setExpirationDate] = React.useState<Date | undefined>(undefined)
  const [requestDate, setRequestDate] = React.useState<Date | undefined>(undefined)

  // Initialize form with appropriate schema
  const form = useForm<CreateFormData | EditFormData>({
    resolver: zodResolver(mode === "create" ? createSchema : editSchema),
    defaultValues: mode === "edit" && document ? {
      documentName: document.documentCore.name || "",
      documentTypeId: document.documentType.id || "",
      languageCode: document.language.code || "",
      documentDate: document.documentDate || "",
      documentExpirationDate: document.documentExpirationDate || "",
      documentRequestDate: document.documentRequestDate || "",
      comment: document.comment || "",
    } : {
      documentName: "",
      documentTypeId: "",
      languageCode: "",
      documentDate: "",
      documentExpirationDate: "",
      documentRequestDate: "",
      comment: "",
    },
  })

  // Fetch reference data on mount
  React.useEffect(() => {
    if (open) {
      fetchReferenceData()

      // Pre-populate dates for edit mode
      if (mode === "edit" && document) {
        if (document.documentDate) {
          setDocumentDate(new Date(document.documentDate))
        }
        if (document.documentExpirationDate) {
          setExpirationDate(new Date(document.documentExpirationDate))
        }
        if (document.documentRequestDate) {
          setRequestDate(new Date(document.documentRequestDate))
        }
      }
    }
  }, [open, mode, document])

  const fetchReferenceData = async () => {
    try {
      setLoadingReferenceData(true)
      const [types, langs] = await Promise.all([
        getDocumentTypes(0, 100, "displayOrder,asc"),
        getLanguages(),
      ])
      setDocumentTypes(types)
      setLanguages(langs)
    } catch (error) {
      console.error("Failed to fetch reference data:", error)
      toast.error("Failed to load form data")
    } finally {
      setLoadingReferenceData(false)
    }
  }

  // Handle file selection (create mode only)
  const handleFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0]
    if (file) {
      setSelectedFile(file)
      form.setValue("file" as any, file)

      // Auto-populate document name from filename (without extension)
      const nameWithoutExt = file.name.replace(/\.[^/.]+$/, "")
      if (!form.getValues("documentName")) {
        form.setValue("documentName", nameWithoutExt)
      }
    }
  }

  // Handle form submission
  const onSubmit = async (data: CreateFormData | EditFormData) => {
    try {
      if (mode === "create") {
        const createData = data as CreateFormData
        if (!selectedFile) {
          toast.error("Please select a file to upload")
          return
        }

        const metadata: UploadDocumentRequest = {
          documentName: createData.documentName,
          documentTypeId: createData.documentTypeId,
          languageCode: createData.languageCode,
          documentDate: createData.documentDate,
          documentExpirationDate: createData.documentExpirationDate,
          documentRequestDate: createData.documentRequestDate,
          comment: createData.comment,
        }

        await onSuccess(selectedFile, metadata)
      } else {
        // Edit mode
        const editData = data as EditFormData
        const metadata: UpdateDocumentRequest = {
          documentName: editData.documentName,
          documentTypeId: editData.documentTypeId,
          languageCode: editData.languageCode,
          documentDate: editData.documentDate || null,
          documentExpirationDate: editData.documentExpirationDate || null,
          documentRequestDate: editData.documentRequestDate || null,
          comment: editData.comment || null,
        }

        await onSuccess(undefined, metadata)
      }

      // Reset form and close dialog
      form.reset()
      setSelectedFile(null)
      setDocumentDate(undefined)
      setExpirationDate(undefined)
      setRequestDate(undefined)
      setOpen(false)
    } catch (error) {
      // Error is handled by parent component
      console.error("Form submission error:", error)
    }
  }

  // Document types options for combobox
  const documentTypeOptions = React.useMemo(
    () =>
      documentTypes.map((type) => ({
        value: type.id,
        label: type.name,
        description: type.description,
        active: type.active,
      })),
    [documentTypes]
  )

  // Language options for combobox
  const languageOptions = React.useMemo(
    () =>
      languages.map((lang) => ({
        value: lang.code,
        label: `${lang.name} (${lang.nativeName})`,
      })),
    [languages]
  )

  return (
    <Dialog open={open} onOpenChange={setOpen}>
      {trigger && <DialogTrigger asChild>{trigger}</DialogTrigger>}
      <DialogContent className="max-w-2xl max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle>
            {mode === "create" ? "Upload Document" : "Edit Document"}
          </DialogTitle>
          <DialogDescription>
            {mode === "create"
              ? "Upload a new document with metadata. All fields marked with * are required."
              : "Update document metadata. The file cannot be changed after upload."}
          </DialogDescription>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
            {/* File Upload - Create mode only */}
            {mode === "create" && (
              <div className="space-y-2">
                <FormLabel>
                  File <span className="text-destructive">*</span>
                </FormLabel>
                <div className="flex items-center gap-4">
                  <Button
                    type="button"
                    variant="outline"
                    className="w-full"
                    onClick={() => window.document.getElementById("file-input")?.click()}
                    disabled={isSubmitting}
                  >
                    <Upload className="mr-2 h-4 w-4" />
                    {selectedFile ? selectedFile.name : "Choose File"}
                  </Button>
                  <input
                    id="file-input"
                    type="file"
                    className="hidden"
                    accept={ACCEPTED_FILE_TYPES.join(",")}
                    onChange={handleFileChange}
                    disabled={isSubmitting}
                  />
                </div>
                {selectedFile && (
                  <div className="flex items-center gap-2 text-sm text-muted-foreground">
                    <FileText className="h-4 w-4" />
                    <span>{(selectedFile.size / 1024).toFixed(2)} KB</span>
                  </div>
                )}
                <FormDescription>
                  PDF, Word, Excel, Image, or Text file (max 10MB)
                </FormDescription>
                {mode === "create" && "file" in form.formState.errors && form.formState.errors.file && (
                  <p className="text-sm font-medium text-destructive">
                    {form.formState.errors.file.message as string}
                  </p>
                )}
              </div>
            )}

            {/* Document Name */}
            <FormField
              control={form.control}
              name="documentName"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Document Name *</FormLabel>
                  <FormControl>
                    <Input {...field} placeholder="Enter document name" disabled={isSubmitting} />
                  </FormControl>
                  <FormDescription>
                    A descriptive name for this document
                  </FormDescription>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Document Type */}
            <FormField
              control={form.control}
              name="documentTypeId"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Document Type *</FormLabel>
                  <FormControl>
                    <Combobox
                      options={documentTypeOptions}
                      value={field.value}
                      onValueChange={field.onChange}
                      placeholder={loadingReferenceData ? "Loading..." : "Select type..."}
                      searchPlaceholder="Search document types..."
                      emptyText="No document type found"
                      disabled={isSubmitting || loadingReferenceData}
                    />
                  </FormControl>
                  <FormDescription>
                    The category of this document (e.g., CoA, MSDS, TDS)
                  </FormDescription>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Language */}
            <FormField
              control={form.control}
              name="languageCode"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Language *</FormLabel>
                  <FormControl>
                    <Combobox
                      options={languageOptions}
                      value={field.value}
                      onValueChange={field.onChange}
                      placeholder={loadingReferenceData ? "Loading..." : "Select language..."}
                      searchPlaceholder="Search languages..."
                      emptyText="No language found"
                      disabled={isSubmitting || loadingReferenceData}
                    />
                  </FormControl>
                  <FormDescription>
                    The language of the document content
                  </FormDescription>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Document Date */}
            <FormField
              control={form.control}
              name="documentDate"
              render={({ field }) => (
                <FormItem className="flex flex-col">
                  <FormLabel>Document Date</FormLabel>
                  <Popover>
                    <PopoverTrigger asChild>
                      <FormControl>
                        <Button
                          variant="outline"
                          className={cn(
                            "w-full pl-3 text-left font-normal",
                            !documentDate && "text-muted-foreground"
                          )}
                          disabled={isSubmitting}
                        >
                          {documentDate ? format(documentDate, "PPP") : <span>Pick a date</span>}
                          <CalendarIcon className="ml-auto h-4 w-4 opacity-50" />
                        </Button>
                      </FormControl>
                    </PopoverTrigger>
                    <PopoverContent className="w-auto p-0" align="start">
                      <Calendar
                        mode="single"
                        selected={documentDate}
                        onSelect={(date) => {
                          setDocumentDate(date)
                          field.onChange(date ? format(date, "yyyy-MM-dd") : "")
                        }}
                        disabled={(date) => date > new Date()}
                        initialFocus
                      />
                    </PopoverContent>
                  </Popover>
                  <FormDescription>
                    The date on the document
                  </FormDescription>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Expiration Date */}
            <FormField
              control={form.control}
              name="documentExpirationDate"
              render={({ field }) => (
                <FormItem className="flex flex-col">
                  <FormLabel>Expiration Date</FormLabel>
                  <Popover>
                    <PopoverTrigger asChild>
                      <FormControl>
                        <Button
                          variant="outline"
                          className={cn(
                            "w-full pl-3 text-left font-normal",
                            !expirationDate && "text-muted-foreground"
                          )}
                          disabled={isSubmitting}
                        >
                          {expirationDate ? format(expirationDate, "PPP") : <span>Pick a date</span>}
                          <CalendarIcon className="ml-auto h-4 w-4 opacity-50" />
                        </Button>
                      </FormControl>
                    </PopoverTrigger>
                    <PopoverContent className="w-auto p-0" align="start">
                      <Calendar
                        mode="single"
                        selected={expirationDate}
                        onSelect={(date) => {
                          setExpirationDate(date)
                          field.onChange(date ? format(date, "yyyy-MM-dd") : "")
                        }}
                        initialFocus
                      />
                    </PopoverContent>
                  </Popover>
                  <FormDescription>
                    When this document expires (if applicable)
                  </FormDescription>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Request Date */}
            <FormField
              control={form.control}
              name="documentRequestDate"
              render={({ field }) => (
                <FormItem className="flex flex-col">
                  <FormLabel>Request Date</FormLabel>
                  <Popover>
                    <PopoverTrigger asChild>
                      <FormControl>
                        <Button
                          variant="outline"
                          className={cn(
                            "w-full pl-3 text-left font-normal",
                            !requestDate && "text-muted-foreground"
                          )}
                          disabled={isSubmitting}
                        >
                          {requestDate ? format(requestDate, "PPP") : <span>Pick a date</span>}
                          <CalendarIcon className="ml-auto h-4 w-4 opacity-50" />
                        </Button>
                      </FormControl>
                    </PopoverTrigger>
                    <PopoverContent className="w-auto p-0" align="start">
                      <Calendar
                        mode="single"
                        selected={requestDate}
                        onSelect={(date) => {
                          setRequestDate(date)
                          field.onChange(date ? format(date, "yyyy-MM-dd") : "")
                        }}
                        disabled={(date) => date > new Date()}
                        initialFocus
                      />
                    </PopoverContent>
                  </Popover>
                  <FormDescription>
                    When this document was requested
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
                      placeholder="Add any additional notes or comments..."
                      className="min-h-[100px] resize-none"
                      disabled={isSubmitting}
                    />
                  </FormControl>
                  <FormDescription>
                    Optional notes about this document (max 1000 characters)
                  </FormDescription>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Form Actions */}
            <div className="flex justify-end gap-2 pt-4">
              <Button
                type="button"
                variant="outline"
                onClick={() => setOpen(false)}
                disabled={isSubmitting}
              >
                Cancel
              </Button>
              <Button type="submit" disabled={isSubmitting || loadingReferenceData}>
                {isSubmitting && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                {mode === "create" ? "Upload" : "Save Changes"}
              </Button>
            </div>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
