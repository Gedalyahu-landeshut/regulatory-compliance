import * as React from "react"
import { Tooltip, TooltipContent, TooltipTrigger } from "@/shared/ui/tooltip"
import { HighlightText } from "@/shared/components/highlight-text"
import { cn } from "@/shared/lib/utils"

interface TruncatedCellProps {
  /**
   * The value to display in the cell
   */
  value: string | null | undefined
  /**
   * Optional search term to highlight in the text
   */
  searchTerm?: string
  /**
   * Additional CSS classes for the truncated container
   */
  className?: string
  /**
   * Maximum width for the tooltip content
   * @default "max-w-md"
   */
  maxWidth?: string
}

/**
 * A reusable component for table cells that displays truncated text
 * with a tooltip showing the full content on hover.
 *
 * Features:
 * - Text truncation with ellipsis
 * - Tooltip on hover showing full text
 * - Optional search term highlighting
 * - Handles empty/null values with "—" placeholder
 *
 * @example
 * ```tsx
 * <TruncatedCell
 *   value={row.original.name}
 *   searchTerm={searchTerm}
 *   className="font-medium"
 * />
 * ```
 */
export function TruncatedCell({
  value,
  searchTerm = "",
  className,
  maxWidth = "max-w-md",
}: TruncatedCellProps) {
  const textValue = value ? String(value) : "—"

  // Don't show tooltip for empty values
  if (textValue === "—") {
    return <div className={className}>{textValue}</div>
  }

  return (
    <Tooltip>
      <TooltipTrigger asChild>
        <div className={cn("truncate cursor-help", className)}>
          <HighlightText text={textValue} searchTerm={searchTerm} />
        </div>
      </TooltipTrigger>
      <TooltipContent className={maxWidth}>
        <p className="whitespace-pre-wrap break-words">{textValue}</p>
      </TooltipContent>
    </Tooltip>
  )
}
