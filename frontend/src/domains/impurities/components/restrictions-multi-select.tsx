"use client"

import { useState } from "react"
import {
  Command,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
} from "@/shared/ui/command"
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/shared/ui/popover"
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Checkbox } from "@/shared/ui/checkbox"
import { X } from "lucide-react"
import { cn } from "@/shared/lib/utils"
import type { RestrictionList } from "../types"

export interface RestrictionsMultiSelectOption {
  value: string // code
  label: string // name
  description?: string | null // for tooltip
}

interface RestrictionsMultiSelectProps {
  options: RestrictionsMultiSelectOption[]
  selected?: string[]
  onChange: (values: string[]) => void
  onCreateCustom?: (value: string) => void
  placeholder?: string
  emptyText?: string
  searchPlaceholder?: string
  className?: string
  disabled?: boolean
}

export function RestrictionsMultiSelect({
  options,
  selected = [],
  onChange,
  onCreateCustom,
  placeholder = "Select restriction lists...",
  emptyText = "No restrictions found",
  searchPlaceholder = "Search or type to create new...",
  className,
  disabled,
}: RestrictionsMultiSelectProps) {
  const [open, setOpen] = useState(false)
  const [searchValue, setSearchValue] = useState("")

  // Ensure selected is always an array
  const selectedValues = Array.isArray(selected) ? selected : []

  const handleToggle = (value: string) => {
    const newSelected = selectedValues.includes(value)
      ? selectedValues.filter((v) => v !== value)
      : [...selectedValues, value]
    onChange(newSelected)
  }

  const handleRemove = (value: string) => {
    onChange(selectedValues.filter((v) => v !== value))
  }

  const handleCreateCustom = (value: string) => {
    if (onCreateCustom) {
      onCreateCustom(value)
      setSearchValue("")
    }
  }

  const selectedOptions = options.filter((opt) => selectedValues.includes(opt.value))

  // Filter options based on search value
  const filteredOptions = options.filter((opt) =>
    opt.label.toLowerCase().includes(searchValue.toLowerCase())
  )

  // Check if search value EXACTLY matches any existing option (check all options, not filtered)
  const hasMatchingOption = options.some(
    (opt) => opt.label.toLowerCase() === searchValue.toLowerCase()
  )

  // Show create option if search is not empty, doesn't match any option, and callback exists
  const showCreateOption =
    onCreateCustom &&
    searchValue.trim() !== "" &&
    !hasMatchingOption &&
    !selectedValues.includes(searchValue.trim())

  return (
    <Popover open={open} onOpenChange={setOpen}>
      <PopoverTrigger asChild>
        <Button
          variant="outline"
          role="combobox"
          aria-expanded={open}
          className={cn(
            "w-full justify-start font-normal min-h-9 h-auto",
            !selectedValues.length && "text-muted-foreground",
            className
          )}
          disabled={disabled}
        >
          {selectedValues.length > 0 ? (
            <div className="flex flex-wrap gap-1">
              {selectedOptions.map((option) => (
                <Badge
                  key={option.value}
                  variant="secondary"
                  className="rounded-sm px-1 font-normal"
                >
                  {option.label}
                  <span
                    role="button"
                    tabIndex={0}
                    className="ml-1 rounded-sm outline-none ring-offset-background focus:ring-2 focus:ring-ring focus:ring-offset-2 cursor-pointer"
                    onKeyDown={(e) => {
                      if (e.key === "Enter" || e.key === " ") {
                        e.preventDefault()
                        handleRemove(option.value)
                      }
                    }}
                    onMouseDown={(e) => {
                      e.preventDefault()
                      e.stopPropagation()
                    }}
                    onClick={(e) => {
                      e.preventDefault()
                      e.stopPropagation()
                      handleRemove(option.value)
                    }}
                  >
                    <X className="h-3 w-3 text-muted-foreground hover:text-foreground" />
                  </span>
                </Badge>
              ))}
            </div>
          ) : (
            placeholder
          )}
        </Button>
      </PopoverTrigger>
      <PopoverContent className="w-[var(--radix-popover-trigger-width)] p-0" align="start">
        <Command>
          <CommandInput
            placeholder={searchPlaceholder}
            value={searchValue}
            onValueChange={setSearchValue}
          />
          <CommandList>
            <CommandGroup>
              {filteredOptions.length === 0 && !showCreateOption ? (
                <CommandEmpty>{emptyText}</CommandEmpty>
              ) : (
                <>
                  {filteredOptions.map((option) => {
                    const isSelected = selectedValues.includes(option.value)
                    const itemContent = (
                      <CommandItem
                        key={option.value}
                        onSelect={() => handleToggle(option.value)}
                      >
                        <Checkbox
                          checked={isSelected}
                          className="mr-2 pointer-events-none"
                        />
                        {option.label}
                      </CommandItem>
                    )

                    // Wrap in tooltip if description exists
                    if (option.description) {
                      return (
                        <TooltipProvider key={option.value}>
                          <Tooltip delayDuration={300}>
                            <TooltipTrigger asChild className="w-full">
                              {itemContent}
                            </TooltipTrigger>
                            <TooltipContent side="right" className="max-w-xs">
                              <p className="text-xs">{option.description}</p>
                            </TooltipContent>
                          </Tooltip>
                        </TooltipProvider>
                      )
                    }

                    return itemContent
                  })}
                  {showCreateOption && (
                    <CommandItem
                      value={searchValue}
                      onSelect={() => handleCreateCustom(searchValue.trim())}
                      className="text-blue-600 cursor-pointer"
                    >
                      <div className="mr-2 flex h-4 w-4 items-center justify-center rounded border border-blue-600">
                        <span className="text-xs font-bold text-blue-600">+</span>
                      </div>
                      Create &quot;{searchValue}&quot;
                    </CommandItem>
                  )}
                </>
              )}
            </CommandGroup>
          </CommandList>
        </Command>
      </PopoverContent>
    </Popover>
  )
}
