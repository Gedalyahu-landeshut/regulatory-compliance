"use client"

import * as React from "react"
import { X, Plus } from "lucide-react"
import { Badge } from "@/shared/ui/badge"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { cn } from "@/shared/lib/utils"

interface TagInputProps {
  value: string[]
  onChange: (tags: string[]) => void
  placeholder?: string
  className?: string
  disabled?: boolean
  /**
   * Optional validation function that returns an error message if invalid, or null if valid
   */
  validate?: (tag: string) => string | null
}

export function TagInput({
  value = [],
  onChange,
  placeholder = "Type and press Enter to add...",
  className,
  disabled,
  validate,
}: TagInputProps) {
  const [inputValue, setInputValue] = React.useState("")
  const [error, setError] = React.useState<string | null>(null)
  const inputRef = React.useRef<HTMLInputElement>(null)

  const handleAdd = () => {
    const trimmedValue = inputValue.trim()

    if (!trimmedValue) {
      return
    }

    // Check for duplicates
    if (value.includes(trimmedValue)) {
      setError("This value already exists")
      return
    }

    // Validate if validation function is provided
    if (validate) {
      const validationError = validate(trimmedValue)
      if (validationError) {
        setError(validationError)
        return
      }
    }

    // Add the tag
    onChange([...value, trimmedValue])
    setInputValue("")
    setError(null)
  }

  const handleRemove = (tagToRemove: string) => {
    onChange(value.filter((tag) => tag !== tagToRemove))
  }

  const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === "Enter") {
      e.preventDefault()
      handleAdd()
    } else if (e.key === "Backspace" && !inputValue && value.length > 0) {
      // Remove last tag if backspace is pressed with empty input
      handleRemove(value[value.length - 1])
    } else {
      // Clear error when user starts typing
      if (error) {
        setError(null)
      }
    }
  }

  return (
    <div className={cn("space-y-2", className)}>
      <div className="flex gap-2">
        <div className="flex-1">
          <Input
            ref={inputRef}
            type="text"
            value={inputValue}
            onChange={(e) => setInputValue(e.target.value)}
            onKeyDown={handleKeyDown}
            placeholder={placeholder}
            disabled={disabled}
            className={error ? "border-destructive" : ""}
          />
        </div>
        <Button
          type="button"
          variant="outline"
          size="icon"
          onClick={handleAdd}
          disabled={disabled || !inputValue.trim()}
        >
          <Plus className="h-4 w-4" />
        </Button>
      </div>

      {error && (
        <p className="text-sm text-destructive">{error}</p>
      )}

      {value.length > 0 && (
        <div className="flex flex-wrap gap-1.5">
          {value.map((tag, index) => (
            <Badge
              key={index}
              variant="outline"
              className="gap-1 pr-1 font-mono text-xs"
            >
              <span>{tag}</span>
              <button
                type="button"
                onClick={() => handleRemove(tag)}
                disabled={disabled}
                className="rounded-sm hover:bg-slate-200 p-0.5 disabled:opacity-50 disabled:cursor-not-allowed"
              >
                <X className="h-3 w-3" />
                <span className="sr-only">Remove {tag}</span>
              </button>
            </Badge>
          ))}
        </div>
      )}
    </div>
  )
}
