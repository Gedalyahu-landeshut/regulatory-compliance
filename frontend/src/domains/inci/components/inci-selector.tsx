"use client"

import * as React from "react"
import { Check, ChevronsUpDown, Loader2 } from "lucide-react"

import { cn } from "@/shared/lib/utils"
import { Button } from "@/shared/ui/button"
import {
  Command,
  CommandEmpty,
  CommandInput,
  CommandItem,
  CommandList,
} from "@/shared/ui/command"
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/shared/ui/popover"
import { searchInciByName } from "@/domains/inci/api/inci"
import type { InciResponse } from "@/domains/inci/types"
import { HighlightText } from "@/shared/components/highlight-text"

interface InciSelectorProps {
  /**
   * The currently selected value (either INCI name or ID based on valueType)
   */
  value: string

  /**
   * Callback when value changes - receives the selected value (name or ID)
   */
  onValueChange: (value: string) => void

  /**
   * What type of value to return to parent component
   * - 'name': Return INCI name (for identification card)
   * - 'id': Return INCI ID (for alias card, linking to substance aliases)
   * @default 'name'
   */
  valueType?: "name" | "id"

  /**
   * Placeholder text for the button
   */
  placeholder?: string

  /**
   * Whether the selector is disabled
   */
  disabled?: boolean

  /**
   * Additional CSS classes to apply to the button
   */
  className?: string

  /**
   * Pre-loaded INCI options for immediate display without searching
   * Useful for showing current selections immediately (e.g., when loading form with existing values)
   * When provided, these will be merged with search results
   * Accepts any object with id and name properties (flexible type)
   */
  preloadedOptions?: Array<{ id: string; name: string }>
}

/**
 * InciSelector Component
 *
 * Combobox-style INCI selection using Button trigger + Popover + Command.
 * Matches the shadcn/ui combobox pattern exactly.
 *
 * Features:
 * - Backend search with 300ms debounce
 * - Supports both name and ID value types
 * - Uses Button with ChevronsUpDown icon (shadcn pattern)
 * - Single source of data (no interference between multiple instances)
 *
 * @example
 * // For identification card (return INCI name)
 * <InciSelector
 *   value={selectedName}
 *   onValueChange={setSelectedName}
 *   valueType="name"
 *   placeholder="Select EU INCI..."
 * />
 *
 * @example
 * // For alias card (return INCI ID)
 * <InciSelector
 *   value={selectedId}
 *   onValueChange={setSelectedId}
 *   valueType="id"
 *   placeholder="Select INCI..."
 * />
 */
export function InciSelector({
  value,
  onValueChange,
  valueType = "name",
  placeholder = "Select INCI...",
  disabled = false,
  className,
  preloadedOptions = [],
}: InciSelectorProps) {
  const [open, setOpen] = React.useState(false)
  const [searchTerm, setSearchTerm] = React.useState("")
  const [options, setOptions] = React.useState<InciResponse[]>([])
  const [loading, setLoading] = React.useState(false)
  const [selectedInci, setSelectedInci] = React.useState<InciResponse | null>(null)

  // Get the display label - use selectedInci state if available
  const selectedLabel = React.useMemo(() => {
    if (!value) return placeholder

    // Use the stored selectedInci if available
    if (selectedInci) {
      return selectedInci.name
    }

    // Fallback to searching in options (for initial load)
    const found = options.find((item) => {
      const itemKey = valueType === "name" ? item.name : item.id
      return itemKey === value
    })

    return found?.name || placeholder
  }, [value, selectedInci, options, valueType, placeholder])

  // Initialize selectedInci from preloadedOptions when component mounts with existing value
  React.useEffect(() => {
    if (value && !selectedInci && preloadedOptions && preloadedOptions.length > 0) {
      // Find the INCI in preloadedOptions
      const found = preloadedOptions.find((item) => {
        const itemKey = valueType === "name" ? item.name : item.id
        return itemKey === value
      })

      if (found) {
        setSelectedInci(found as InciResponse)
      }
    }
  }, [value, selectedInci, preloadedOptions, valueType])

  // Clear selectedInci when value is cleared from outside
  React.useEffect(() => {
    if (!value) {
      setSelectedInci(null)
    }
  }, [value])

  // Debounced search using the optimized /search/by-name endpoint
  React.useEffect(() => {
    if (!open) {
      setSearchTerm("")
      setOptions([])
      return
    }

    if (!searchTerm.trim()) {
      setOptions([])
      return
    }

    const timer = setTimeout(async () => {
      setLoading(true)
      try {
        const response = await searchInciByName(searchTerm, 0, 20)
        setOptions(response.content)
      } catch (error) {
        console.error("Error searching INCI entries:", error)
        setOptions([])
      } finally {
        setLoading(false)
      }
    }, 300)

    return () => clearTimeout(timer)
  }, [searchTerm, open])

  const handleSelect = React.useCallback(
    (inci: InciResponse) => {
      const selectedValue = valueType === "name" ? inci.name : inci.id
      const newValue = selectedValue === value ? "" : selectedValue

      // Store the selected INCI object for display
      if (newValue) {
        setSelectedInci(inci)
      } else {
        setSelectedInci(null)
      }

      onValueChange(newValue)
      setOpen(false)
      setSearchTerm("")
    },
    [value, valueType, onValueChange]
  )

  return (
    <Popover open={open} onOpenChange={setOpen}>
      <PopoverTrigger asChild>
        <Button
          variant="outline"
          role="combobox"
          aria-expanded={open}
          className={cn("w-full justify-between", className)}
          disabled={disabled}
        >
          <span className="truncate">{selectedLabel}</span>
          <ChevronsUpDown className="ml-2 h-4 w-4 shrink-0 opacity-50" />
        </Button>
      </PopoverTrigger>
      <PopoverContent className="w-[var(--radix-popover-trigger-width)] p-0" align="start">
        <Command shouldFilter={false}>
          <CommandInput
            placeholder="Search INCI..."
            className="h-9"
            value={searchTerm}
            onValueChange={setSearchTerm}
          />
          <CommandList>
            {loading && (
              <div className="flex items-center justify-center p-4">
                <Loader2 className="h-4 w-4 animate-spin" />
              </div>
            )}

            {!loading && options.length === 0 && searchTerm.trim() !== "" && (
              <CommandEmpty>No INCI found.</CommandEmpty>
            )}

            {!loading &&
              options.length > 0 &&
              options.map((inci) => {
                const itemKey = valueType === "name" ? inci.name : inci.id
                const isSelected = itemKey === value

                return (
                  <CommandItem
                    key={inci.id}
                    value={inci.name}
                    onSelect={() => handleSelect(inci)}
                  >
                    <HighlightText text={inci.name} searchTerm={searchTerm} compact />
                    <Check
                      className={cn(
                        "ml-auto h-4 w-4",
                        isSelected ? "opacity-100" : "opacity-0"
                      )}
                    />
                  </CommandItem>
                )
              })}
          </CommandList>
        </Command>
      </PopoverContent>
    </Popover>
  )
}
