// src/domains/formulation/features/projects/components/team-member-picker.tsx
"use client"

import * as React from "react"
import { Check, ChevronsUpDown, Plus, X } from "lucide-react"
import { Button } from "@/shared/ui/button"
import {
  Command,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
} from "@/shared/ui/command"
import { Popover, PopoverContent, PopoverTrigger } from "@/shared/ui/popover"
import { cn } from "@/shared/lib/utils"
import type { TeamMember } from "../types"

interface TeamMemberPickerProps {
  options: TeamMember[]
  value: string[]
  onValueChange: (ids: string[]) => void
  placeholder?: string
  disabled?: boolean
}

export function TeamMemberPicker({
  options,
  value,
  onValueChange,
  placeholder = "Search users to add to the team…",
  disabled,
}: TeamMemberPickerProps) {
  const [open, setOpen] = React.useState(false)

  const selected = React.useMemo(
    () =>
      value
        .map((id) => options.find((o) => o.id === id))
        .filter((m): m is TeamMember => Boolean(m)),
    [value, options],
  )

  const toggle = (id: string) => {
    if (value.includes(id)) {
      onValueChange(value.filter((v) => v !== id))
    } else {
      onValueChange([...value, id])
    }
  }

  return (
    <div className="space-y-2">
      {selected.length > 0 && (
        <div className="flex flex-wrap gap-1.5">
          {selected.map((m) => (
            <span
              key={m.id}
              className="inline-flex items-center gap-1.5 rounded-full bg-blue-50 py-0.5 pl-2 pr-1 text-xs font-medium text-blue-800"
            >
              <span className="truncate">{m.name}</span>
              <button
                type="button"
                onClick={() => toggle(m.id)}
                aria-label={`Remove ${m.name}`}
                className="flex h-4 w-4 items-center justify-center rounded-full hover:bg-blue-100"
              >
                <X className="h-3 w-3" aria-hidden />
              </button>
            </span>
          ))}
        </div>
      )}

      <Popover open={open} onOpenChange={setOpen}>
        <PopoverTrigger asChild>
          <Button
            type="button"
            variant="outline"
            role="combobox"
            aria-expanded={open}
            disabled={disabled}
            className="w-full justify-between text-slate-500"
          >
            {selected.length > 0
              ? `${selected.length} member${selected.length === 1 ? "" : "s"} selected`
              : placeholder}
            <ChevronsUpDown className="ml-2 h-4 w-4 shrink-0 opacity-50" aria-hidden />
          </Button>
        </PopoverTrigger>
        <PopoverContent className="w-[--radix-popover-trigger-width] p-0" align="start">
          <Command>
            <CommandInput placeholder="Search users…" />
            <CommandList>
              <CommandEmpty>No users found.</CommandEmpty>
              <CommandGroup>
                {options.map((m) => {
                  const isSelected = value.includes(m.id)
                  return (
                    <CommandItem
                      key={m.id}
                      value={`${m.name} ${m.role ?? ""}`}
                      onSelect={() => toggle(m.id)}
                      className="flex items-center gap-2.5 py-2"
                    >
                      <div className="flex h-7 w-7 flex-shrink-0 items-center justify-center rounded-full bg-slate-100 text-[11px] font-semibold text-slate-700">
                        {m.initials}
                      </div>
                      <div className="flex min-w-0 flex-1 flex-col">
                        <span className="text-sm font-medium text-slate-900 truncate">
                          {m.name}
                        </span>
                        {m.role ? (
                          <span className="text-[11px] text-slate-500 truncate">{m.role}</span>
                        ) : null}
                      </div>
                      <span
                        className={cn(
                          "flex items-center gap-1 text-[11px] font-semibold",
                          isSelected ? "text-blue-600" : "text-slate-400",
                        )}
                      >
                        {isSelected ? (
                          <>
                            <Check className="h-3.5 w-3.5" aria-hidden />
                            Added
                          </>
                        ) : (
                          <>
                            <Plus className="h-3.5 w-3.5" aria-hidden />
                            Add
                          </>
                        )}
                      </span>
                    </CommandItem>
                  )
                })}
              </CommandGroup>
            </CommandList>
          </Command>
        </PopoverContent>
      </Popover>
    </div>
  )
}
