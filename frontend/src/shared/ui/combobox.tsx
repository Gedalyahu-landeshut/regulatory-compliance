"use client"

import * as React from "react"
import { Check, ChevronsUpDown, Plus, Loader2 } from "lucide-react"

import { cn } from "@/shared/lib/utils"
import { Button } from "@/shared/ui/button"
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

export interface ComboboxOption {
  value: string
  label: string
  description?: string
  /** When false the item is shown grayed out and cannot be selected */
  active?: boolean
}

interface ComboboxProps {
  options: ComboboxOption[]
  value?: string
  onValueChange?: (value: string) => void
  placeholder?: string
  emptyText?: string
  searchPlaceholder?: string
  className?: string
  disabled?: boolean
  /** Allow creating new options when no match is found */
  allowCreate?: boolean
  /** Callback when creating a new option. Should return the new option's value */
  onCreateOption?: (name: string) => Promise<string | void> | string | void
  /** Text template for create option. Use {value} as placeholder for input value */
  createOptionText?: string
  /** Whether creation is in progress */
  isCreating?: boolean
}

export function Combobox({
  options,
  value,
  onValueChange,
  placeholder = "Sélectionner une option...",
  emptyText = "Aucun résultat trouvé.",
  searchPlaceholder = "Rechercher...",
  className,
  disabled,
  allowCreate = false,
  onCreateOption,
  createOptionText = "Create \"{value}\"",
  isCreating = false,
}: ComboboxProps) {
  const [open, setOpen] = React.useState(false)
  const [searchValue, setSearchValue] = React.useState("")

  const selectedOption = options.find((option) => option.value === value)

  // Filter options based on search
  const filteredOptions = React.useMemo(() => {
    if (!searchValue) return options
    const lowerSearch = searchValue.toLowerCase()
    return options.filter(
      (option) =>
        option.label.toLowerCase().includes(lowerSearch) ||
        option.description?.toLowerCase().includes(lowerSearch)
    )
  }, [options, searchValue])

  // Check if we should show the create option
  const showCreateOption = React.useMemo(() => {
    if (!allowCreate || !searchValue.trim()) return false
    // Don't show if exact match exists
    const exactMatch = options.some(
      (option) => option.label.toLowerCase() === searchValue.toLowerCase()
    )
    return !exactMatch
  }, [allowCreate, searchValue, options])

  const handleCreateOption = async () => {
    if (!onCreateOption || !searchValue.trim()) return
    const result = await onCreateOption(searchValue.trim())
    if (result) {
      onValueChange?.(result)
    }
    setSearchValue("")
    setOpen(false)
  }

  return (
    <Popover open={open} onOpenChange={setOpen}>
      <PopoverTrigger asChild>
        <Button
          variant="outline"
          role="combobox"
          aria-expanded={open}
          className={cn(
            "w-full justify-between font-normal",
            !value && "text-muted-foreground",
            className
          )}
          disabled={disabled || isCreating}
        >
          <span className="truncate">
            {isCreating ? "Creating..." : selectedOption ? selectedOption.label : placeholder}
          </span>
          {isCreating ? (
            <Loader2 className="ml-2 h-4 w-4 shrink-0 animate-spin" />
          ) : (
            <ChevronsUpDown className="ml-2 h-4 w-4 shrink-0 opacity-50" />
          )}
        </Button>
      </PopoverTrigger>
      <PopoverContent className="w-[var(--radix-popover-trigger-width)] p-0" align="start">
        <Command shouldFilter={false}>
          <CommandInput
            placeholder={searchPlaceholder}
            value={searchValue}
            onValueChange={setSearchValue}
          />
          <CommandList>
            {filteredOptions.length === 0 && !showCreateOption && (
              <CommandEmpty>{emptyText}</CommandEmpty>
            )}
            {showCreateOption && (
              <CommandGroup>
                <CommandItem
                  value={`__create__${searchValue}`}
                  onSelect={handleCreateOption}
                  className="text-primary"
                >
                  <Plus className="mr-2 h-4 w-4" />
                  <span>{createOptionText.replace("{value}", searchValue.trim())}</span>
                </CommandItem>
              </CommandGroup>
            )}
            {filteredOptions.length > 0 && (
              <CommandGroup>
                {filteredOptions.map((option) => {
                  const isInactive = option.active === false
                  return (
                    <CommandItem
                      key={option.value}
                      value={option.value}
                      disabled={isInactive}
                      onSelect={(currentValue) => {
                        onValueChange?.(currentValue === value ? "" : currentValue)
                        setSearchValue("")
                        setOpen(false)
                      }}
                      className={cn(isInactive && "opacity-50 cursor-not-allowed")}
                    >
                      <Check
                        className={cn(
                          "mr-2 h-4 w-4",
                          value === option.value ? "opacity-100" : "opacity-0"
                        )}
                      />
                      <div className="flex flex-col gap-0.5">
                        <span>{option.label}</span>
                        {option.description && (
                          <span className="text-muted-foreground text-xs">
                            {option.description}
                          </span>
                        )}
                      </div>
                    </CommandItem>
                  )
                })}
              </CommandGroup>
            )}
          </CommandList>
        </Command>
      </PopoverContent>
    </Popover>
  )
}
