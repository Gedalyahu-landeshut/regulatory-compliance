/**
 * Utility component for highlighting search terms in text
 */

"use client"

import * as React from "react"

interface HighlightTextProps {
  text: string | null | undefined
  searchTerm: string
  /**
   * Compact mode removes horizontal padding for use in tight spaces like comboboxes
   * @default false
   */
  compact?: boolean
}

/**
 * Highlights search terms in text (case-insensitive)
 */
export function HighlightText({ text, searchTerm, compact = false }: HighlightTextProps) {
  // Handle null or undefined text
  if (!text) {
    return <>—</>
  }

  if (!searchTerm.trim()) {
    return <>{text}</>
  }

  // Escape special regex characters in search term
  const escapedSearch = searchTerm.replace(/[.*+?^${}()|[\]\\]/g, "\\$&")
  const regex = new RegExp(`(${escapedSearch})`, "gi")
  const parts = text.split(regex)

  return (
    <>
      {parts.map((part, index) => {
        // Check if this part matches the search term (case-insensitive)
        if (part.toLowerCase() === searchTerm.toLowerCase()) {
          return (
            <mark
              key={index}
              className={
                compact
                  ? "bg-yellow-200 dark:bg-yellow-800 font-medium text-slate-900 rounded"
                  : "bg-yellow-200 dark:bg-yellow-800 font-medium text-slate-900 rounded px-0.5"
              }
            >
              {part}
            </mark>
          )
        }
        return <React.Fragment key={index}>{part}</React.Fragment>
      })}
    </>
  )
}

