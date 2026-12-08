"use client"

import * as React from "react"
import apiClient from "@/shared/lib/api-client"

interface GhsPictogramProps {
  /** Full pictogram URL as returned by the backend, e.g. /api/v1/.../pictogram */
  pictogramUrl: string
  alt: string
  /** Size in pixels (square). Defaults to 48. */
  size?: number
  className?: string
}

/**
 * Fetches a GHS pictogram from the backend (authenticated blob endpoint)
 * and renders it as an <img>. Shows a grey placeholder while loading or on error.
 */
export function GhsPictogram({ pictogramUrl, alt, size = 48, className }: GhsPictogramProps) {
  const [src, setSrc] = React.useState<string | null>(null)
  const blobUrlRef = React.useRef<string | null>(null)

  React.useEffect(() => {
    let cancelled = false

    // Strip the /api prefix — apiClient baseURL is already /api
    const path = pictogramUrl.startsWith("/api") ? pictogramUrl.slice(4) : pictogramUrl

    apiClient
      .get<Blob>(path, { responseType: "blob" })
      .then((res) => {
        if (cancelled) return
        if (blobUrlRef.current) URL.revokeObjectURL(blobUrlRef.current)
        const url = URL.createObjectURL(res.data)
        blobUrlRef.current = url
        setSrc(url)
      })
      .catch(() => {
        if (!cancelled) setSrc(null)
      })

    return () => {
      cancelled = true
    }
  }, [pictogramUrl])

  // Cleanup blob URL on unmount
  React.useEffect(() => {
    return () => {
      if (blobUrlRef.current) URL.revokeObjectURL(blobUrlRef.current)
    }
  }, [])

  const style = { width: size, height: size }

  if (!src) {
    return (
      <div
        style={style}
        className={`rounded border border-slate-200 bg-slate-100 flex items-center justify-center flex-shrink-0 ${className ?? ""}`}
        aria-label={alt}
      >
        <span className="text-slate-300 text-xs">…</span>
      </div>
    )
  }

  return (
    // eslint-disable-next-line @next/next/no-img-element
    <img
      src={src}
      alt={alt}
      style={style}
      className={`object-contain rounded border border-slate-200 bg-white flex-shrink-0 ${className ?? ""}`}
    />
  )
}
