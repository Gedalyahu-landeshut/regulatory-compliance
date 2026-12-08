"use client"

import { Trash2, Pencil } from "lucide-react"

import type { RawMaterialCountryOrigin, Country } from "@/shared/types"
import type { CountryOriginEditingRow } from "@/domains/raw-materials/hooks/origin-sustainability"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { Combobox } from "@/shared/ui/combobox"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"

interface CountryOriginsTableFormProps {
  countryOrigins: RawMaterialCountryOrigin[]
  availableCountries: Country[]
  editingRow: CountryOriginEditingRow | null
  onEditingRowChange: (row: CountryOriginEditingRow | null) => void
  onEdit: (item: RawMaterialCountryOrigin) => void
  onSave: () => Promise<void>
  onCancel: () => void
  onDelete: (id: string) => void
}

/**
 * Dumb component for Country Origins table
 * Pure UI component - receives all data and handlers via props
 */
export function CountryOriginsTableForm({
  countryOrigins,
  availableCountries,
  editingRow,
  onEditingRowChange,
  onEdit,
  onSave,
  onCancel,
  onDelete,
}: CountryOriginsTableFormProps) {
  /**
   * Format percentage for display
   * Returns formatted string or "Not specified" for null values
   */
  const formatPercentage = (percentage: number | null | undefined): string => {
    if (percentage === null || percentage === undefined) {
      return "Not specified"
    }
    return `${percentage.toFixed(4)}%`
  }

  return (
    <Table>
      <TableHeader>
        <TableRow>
          <TableHead>Country</TableHead>
          <TableHead>Percentage</TableHead>
          <TableHead className="w-[100px]">Actions</TableHead>
        </TableRow>
      </TableHeader>
      <TableBody>
        {countryOrigins.length === 0 && !editingRow ? (
          <TableRow>
            <TableCell colSpan={3} className="text-center text-muted-foreground">
              No country origins added yet. Click &quot;Add Country&quot; to get started.
            </TableCell>
          </TableRow>
        ) : (
          <>
            {countryOrigins.map((item) => {
              // If this row is being edited, skip rendering it in normal mode
              if (editingRow?.id === item.id) return null

              return (
                <TableRow key={item.id}>
                  <TableCell>{item.country.name}</TableCell>
                  <TableCell>{formatPercentage(item.percentage)}</TableCell>
                  <TableCell>
                    <div className="flex items-center gap-2">
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => onEdit(item)}
                        disabled={!!editingRow}
                      >
                        <Pencil className="h-4 w-4" />
                      </Button>
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => onDelete(item.id)}
                        disabled={!!editingRow}
                      >
                        <Trash2 className="h-4 w-4 text-destructive" />
                      </Button>
                    </div>
                  </TableCell>
                </TableRow>
              )
            })}

            {/* Editing Row */}
            {editingRow && (
              <TableRow>
                <TableCell>
                  <Combobox
                    value={editingRow.countryCode}
                    onValueChange={(value) =>
                      onEditingRowChange({ ...editingRow, countryCode: value })
                    }
                    options={availableCountries.map((country) => ({
                      label: country.name,
                      value: country.code,
                    }))}
                    placeholder="Select country"
                    emptyText="No countries found"
                  />
                </TableCell>
                <TableCell>
                  <Input
                    type="number"
                    step="0.0001"
                    min="0"
                    max="100"
                    value={editingRow.percentage}
                    onChange={(e) =>
                      onEditingRowChange({ ...editingRow, percentage: e.target.value })
                    }
                    placeholder="Optional"
                  />
                </TableCell>
                <TableCell>
                  <div className="flex items-center gap-2">
                    <Button size="sm" onClick={onSave}>
                      Save
                    </Button>
                    <Button size="sm" variant="outline" onClick={onCancel}>
                      Cancel
                    </Button>
                  </div>
                </TableCell>
              </TableRow>
            )}
          </>
        )}
      </TableBody>
    </Table>
  )
}
