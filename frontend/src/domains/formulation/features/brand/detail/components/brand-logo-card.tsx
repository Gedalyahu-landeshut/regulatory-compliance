"use client"

import * as React from "react"
import { Download, Eye, X } from "lucide-react"
import { toast } from "sonner"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { downloadBrandLogo } from "@/domains/formulation/features/brand/api/brand"
import type { BrandResponse } from "@/domains/formulation/features/brand/types"

const ACCEPTED = ["image/png", "image/jpeg", "image/svg+xml"]
const MAX_BYTES = 5 * 1024 * 1024 // 5 MB

interface BrandLogoCardProps {
  brand: BrandResponse
  onUpload: (file: File) => Promise<void>
  onDelete: () => Promise<void>
}

export function BrandLogoCard({ brand, onUpload, onDelete }: BrandLogoCardProps) {
  const inputRef = React.useRef<HTMLInputElement>(null)
  const dialogRef = React.useRef<HTMLDialogElement>(null)
  const blobUrlRef = React.useRef<string | null>(null)
  const [previewSrc, setPreviewSrc] = React.useState<string | null>(null)
  const [uploading, setUploading] = React.useState(false)
  const [deleting, setDeleting] = React.useState(false)
  const [downloading, setDownloading] = React.useState(false)
  const [loadingPreview, setLoadingPreview] = React.useState(false)

  // Fetch blob once for the mini thumbnail whenever the logo changes
  React.useEffect(() => {
    if (!brand.logoUrl) {
      if (blobUrlRef.current) {
        URL.revokeObjectURL(blobUrlRef.current)
        blobUrlRef.current = null
      }
      setPreviewSrc(null)
      return
    }

    let cancelled = false
    downloadBrandLogo(brand.id)
      .then((blob) => {
        if (cancelled) return
        if (blobUrlRef.current) URL.revokeObjectURL(blobUrlRef.current)
        const url = URL.createObjectURL(blob)
        blobUrlRef.current = url
        setPreviewSrc(url)
      })
      .catch(() => {
        if (!cancelled) setPreviewSrc(null)
      })

    return () => {
      cancelled = true
    }
  }, [brand.id, brand.logoUrl])

  const handleFileChange = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]
    if (!file) return
    if (!ACCEPTED.includes(file.type)) {
      alert("Only PNG, JPEG, or SVG files are accepted.")
      return
    }
    if (file.size > MAX_BYTES) {
      alert("File must be under 5 MB.")
      return
    }
    setUploading(true)
    try {
      await onUpload(file)
    } finally {
      setUploading(false)
      if (inputRef.current) inputRef.current.value = ""
    }
  }

  const handleDelete = async () => {
    setDeleting(true)
    try {
      await onDelete()
    } finally {
      setDeleting(false)
    }
  }

  const handleDownload = async () => {
    setDownloading(true)
    try {
      const blob = await downloadBrandLogo(brand.id)
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement("a")
      link.href = url
      link.download = `${brand.name}-logo`
      document.body.appendChild(link)
      link.click()
      setTimeout(() => {
        document.body.removeChild(link)
        window.URL.revokeObjectURL(url)
      }, 100)
      toast.success("Logo downloaded")
    } catch {
      toast.error("Failed to download logo")
    } finally {
      setDownloading(false)
    }
  }

  const handlePreview = async () => {
    if (previewSrc) {
      dialogRef.current?.showModal()
      return
    }
    setLoadingPreview(true)
    try {
      const blob = await downloadBrandLogo(brand.id)
      if (blobUrlRef.current) URL.revokeObjectURL(blobUrlRef.current)
      const url = URL.createObjectURL(blob)
      blobUrlRef.current = url
      setPreviewSrc(url)
      dialogRef.current?.showModal()
    } catch {
      toast.error("Failed to load preview")
    } finally {
      setLoadingPreview(false)
    }
  }

  return (
    <>
      <Card>
        <CardHeader className="py-3 px-4">
          <CardTitle className="text-sm font-semibold">Logo</CardTitle>
        </CardHeader>
        <CardContent className="px-4 pb-4 pt-0">
          {brand.logoUrl ? (
            <div className="flex items-center gap-3">
              {/* Mini thumbnail */}
              <div className="w-12 h-12 rounded-md border border-slate-200 bg-slate-50 flex items-center justify-center overflow-hidden flex-shrink-0">
                {previewSrc ? (
                  // eslint-disable-next-line @next/next/no-img-element
                  <img
                    src={previewSrc}
                    alt="logo"
                    className="max-w-full max-h-full object-contain"
                  />
                ) : (
                  <span className="text-xl text-slate-300">🖼</span>
                )}
              </div>

              {/* Name + actions */}
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium text-slate-900 truncate">{brand.name}</p>
              </div>
              <div className="flex items-center gap-1 flex-shrink-0">
                <Button
                  variant="ghost"
                  size="sm"
                  disabled={loadingPreview}
                  onClick={handlePreview}
                  className="text-xs h-7 gap-1"
                >
                  <Eye className="h-3 w-3" />
                  {loadingPreview ? "…" : "Preview"}
                </Button>
                <Button
                  variant="ghost"
                  size="sm"
                  disabled={downloading}
                  onClick={handleDownload}
                  className="text-xs h-7 gap-1"
                >
                  <Download className="h-3 w-3" />
                  {downloading ? "…" : "Download"}
                </Button>
                <Button
                  variant="outline"
                  size="sm"
                  disabled={uploading || deleting}
                  onClick={() => inputRef.current?.click()}
                  className="text-xs h-7"
                >
                  {uploading ? "Uploading…" : "Replace"}
                </Button>
                <Button
                  variant="ghost"
                  size="sm"
                  disabled={deleting || uploading}
                  onClick={handleDelete}
                  className="text-xs h-7 text-red-500 hover:text-red-600 hover:bg-red-50"
                >
                  {deleting ? "…" : "Remove"}
                </Button>
              </div>
            </div>
          ) : (
            <div
              className="flex flex-col items-center justify-center gap-2 py-6 rounded-lg border-2 border-dashed border-slate-200 cursor-pointer hover:border-slate-400 hover:bg-slate-50 transition-colors"
              onClick={() => inputRef.current?.click()}
            >
              <div className="text-3xl text-slate-300">🖼</div>
              <p className="text-xs text-slate-400">PNG, JPEG or SVG · max 5 MB</p>
            </div>
          )}
        </CardContent>
      </Card>

      <input
        ref={inputRef}
        type="file"
        accept={ACCEPTED.join(",")}
        className="hidden"
        onChange={handleFileChange}
      />

      {/* Lightbox */}
      <dialog
        ref={dialogRef}
        className="backdrop:bg-black/60 bg-transparent p-0 rounded-xl outline-none max-w-[90vw] max-h-[90vh] m-auto"
        onClick={(e) => { if (e.target === dialogRef.current) dialogRef.current?.close() }}
      >
        <div className="relative bg-white rounded-xl shadow-2xl overflow-hidden">
          <Button
            variant="ghost"
            size="sm"
            className="absolute top-2 right-2 z-10 h-7 w-7 p-0 bg-white/80 hover:bg-white"
            onClick={() => dialogRef.current?.close()}
          >
            <X className="h-4 w-4" />
          </Button>
          {previewSrc && (
            // eslint-disable-next-line @next/next/no-img-element
            <img
              src={previewSrc}
              alt={`${brand.name} logo`}
              className="max-w-[80vw] max-h-[80vh] object-contain block"
            />
          )}
        </div>
      </dialog>
    </>
  )
}
