"use client"

import { useState, useRef, useCallback } from "react"

import type { ConcentrationUnit } from "../types"
import { CONCENTRATION_UNITS } from "../types"
import { Input } from "@/shared/ui/input"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"

interface ConcentrationInputProps {
  value?: {
    value: number | string
    unit: ConcentrationUnit
  } | null
  onChange: (value: { value: number; unit: ConcentrationUnit } | null) => void
  disabled?: boolean
}

export function ConcentrationInput({
  value,
  onChange,
  disabled = false,
}: ConcentrationInputProps) {
  // Track if user is actively editing (to show their input vs prop value)
  const [isEditing, setIsEditing] = useState(false)
  const [editValue, setEditValue] = useState("")
  const [editUnit, setEditUnit] = useState<ConcentrationUnit>("PPM")
  const inputRef = useRef<HTMLInputElement>(null)

  // Derive display values from props when not editing (Pattern 3: Derive state)
  const displayValue = isEditing ? editValue : (value?.value?.toString() || "")
  const displayUnit = isEditing ? editUnit : (value?.unit || "PPM")

  const handleFocus = useCallback(() => {
    // When user starts editing, copy current value to edit state
    setIsEditing(true)
    setEditValue(value?.value?.toString() || "")
    setEditUnit(value?.unit || "PPM")
  }, [value])

  const handleBlur = useCallback(() => {
    // When user stops editing, reset editing state
    setIsEditing(false)
  }, [])

  const handleNumericChange = useCallback((e: React.ChangeEvent<HTMLInputElement>) => {
    const inputValue = e.target.value

    // Allow empty value
    if (inputValue === "") {
      setEditValue("")
      onChange(null)
      return
    }

    // Basic validation: only allow valid numeric input format
    // Allows: digits, decimal point, negative sign
    const regex = /^-?\d*\.?\d*$/
    if (!regex.test(inputValue)) {
      return
    }

    setEditValue(inputValue)

    // Parse the number - allow any valid number
    const parsed = parseFloat(inputValue)
    if (!isNaN(parsed)) {
      onChange({ value: parsed, unit: displayUnit })
    } else {
      onChange(null)
    }
  }, [onChange, displayUnit])

  const handleUnitChange = useCallback((newUnit: ConcentrationUnit) => {
    setEditUnit(newUnit)

    // Update the value with new unit
    const parsed = parseFloat(displayValue)
    if (!isNaN(parsed)) {
      onChange({ value: parsed, unit: newUnit })
    }
  }, [onChange, displayValue])

  return (
    <div className="flex gap-2">
      <Input
        ref={inputRef}
        type="text"
        inputMode="decimal"
        placeholder="Enter value or leave empty"
        value={displayValue}
        onChange={handleNumericChange}
        onFocus={handleFocus}
        onBlur={handleBlur}
        disabled={disabled}
        className="flex-1"
      />
      <Select value={displayUnit} onValueChange={handleUnitChange} disabled={disabled}>
        <SelectTrigger className="w-24">
          <SelectValue />
        </SelectTrigger>
        <SelectContent>
          {CONCENTRATION_UNITS.map((u) => (
            <SelectItem key={u} value={u}>
              {u}
            </SelectItem>
          ))}
        </SelectContent>
      </Select>
    </div>
  )
}
