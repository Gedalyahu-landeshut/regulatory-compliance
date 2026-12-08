"use client"

import * as React from "react"
import { Trash2 } from "lucide-react"
import { toast } from "sonner"
import { useCountryOrigins } from "@/domains/raw-materials/hooks/use-country-origins"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { Combobox } from "@/shared/ui/combobox"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Sparkles } from "lucide-react"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/shared/ui/alert-dialog"

interface CountryOriginsWrapperProps {
  extractedData: {
    countryCode?: string
    percentage?: number
    displayOrder?: number
  }
  rawMaterialId: string
  onDataChange?: () => void
  onDataSaved?: () => void
}

interface EditingRow {
  id?: string
  countryCode: string
  percentage: string
  displayOrder: number
}

/**
 * Wrapper component for CountryOriginsTable with pre-filled AI data
 * Automatically shows the editing row with extracted data pre-populated
 */
export function CountryOriginsWrapper({ extractedData, rawMaterialId, onDataChange, onDataSaved }: CountryOriginsWrapperProps) {
  const { countryOrigins, availableCountries, loading, create, remove } = useCountryOrigins(rawMaterialId)

  // Initialize editing row with AI-extracted data
  const [editingRow, setEditingRow] = React.useState<EditingRow>({
    countryCode: extractedData.countryCode || "",
    percentage: extractedData.percentage?.toString() || "",
    displayOrder: extractedData.displayOrder || 1,
  })
  const [showEditingRow, setShowEditingRow] = React.useState(true) // Show editing row by default with AI data
  const [deleteDialogOpen, setDeleteDialogOpen] = React.useState(false)
  const [itemToDelete, setItemToDelete] = React.useState<string | null>(null)

  const totalPercentage = countryOrigins.reduce((sum, item) => sum + (item.percentage ?? 0), 0)

  // Signal that there's unsaved AI data when component mounts with editing row
  const hasSignaledMount = React.useRef(false)
  React.useEffect(() => {
    if (!hasSignaledMount.current && showEditingRow) {
      hasSignaledMount.current = true
      onDataChange?.()
    }
  }, [showEditingRow, onDataChange])

  const handleSave = async () => {
    if (!editingRow) return

    if (!editingRow.countryCode) {
      toast.error("Please select a country")
      return
    }

    // Parse percentage - allow null/empty
    let percentage: number | null = null
    if (editingRow.percentage.trim() !== "") {
      const parsed = parseFloat(editingRow.percentage)
      if (isNaN(parsed) || parsed < 0 || parsed > 100) {
        toast.error("Percentage must be between 0 and 100, or leave empty")
        return
      }
      percentage = parsed
    }

    try {
      await create({
        countryCode: editingRow.countryCode,
        percentage,
        displayOrder: editingRow.displayOrder,
      })
      // Hide editing row after successful save
      setShowEditingRow(false)
      // Notify parent that data was saved (clears unsaved changes flag)
      onDataSaved?.()
    } catch (error) {
      // Error handled by hook
    }
  }

  const handleCancel = () => {
    // Hide the editing row when user cancels
    setShowEditingRow(false)
    // Also notify that "changes" were resolved (user chose to skip)
    onDataSaved?.()
  }

  const handleDelete = (id: string) => {
    setItemToDelete(id)
    setDeleteDialogOpen(true)
  }

  const handleConfirmDelete = async () => {
    if (itemToDelete) {
      await remove(itemToDelete)
      setDeleteDialogOpen(false)
      setItemToDelete(null)
    }
  }

  if (loading) {
    return <div>Loading...</div>
  }

  return (
    <>
      <Alert className="border-primary/50 bg-primary/5 mb-4">
        <Sparkles className="h-4 w-4 text-primary" />
        <AlertDescription>
          <strong>AI Extracted Data:</strong> Review and save the pre-filled data below
        </AlertDescription>
      </Alert>

      <Card>
        <CardHeader>
          <CardTitle>Country of Origin Breakdown</CardTitle>
        </CardHeader>
        <CardContent>
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>Country</TableHead>
                <TableHead>Percentage</TableHead>
                <TableHead className="w-[100px]">Actions</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {countryOrigins.map((item) => (
                <TableRow key={item.id}>
                  <TableCell>{item.country.name}</TableCell>
                  <TableCell>{item.percentage !== null && item.percentage !== undefined ? `${item.percentage.toFixed(4)}%` : "Not specified"}</TableCell>
                  <TableCell>
                    <Button
                      variant="ghost"
                      size="sm"
                      onClick={() => handleDelete(item.id)}
                    >
                      <Trash2 className="h-4 w-4 text-destructive" />
                    </Button>
                  </TableCell>
                </TableRow>
              ))}

              {/* AI Pre-filled Editing Row */}
              {showEditingRow && (
              <TableRow className="bg-primary/5">
                <TableCell>
                  <Combobox
                    value={editingRow.countryCode}
                    onValueChange={(value) => {
                      setEditingRow({ ...editingRow, countryCode: value })
                      // Only trigger onDataChange if there are existing saved rows
                      if (countryOrigins.length > 0) {
                        onDataChange?.()
                      }
                    }}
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
                    onChange={(e) => {
                      setEditingRow({ ...editingRow, percentage: e.target.value })
                      // Only trigger onDataChange if there are existing saved rows
                      if (countryOrigins.length > 0) {
                        onDataChange?.()
                      }
                    }}
                    placeholder="Optional"
                    className="bg-background"
                  />
                </TableCell>
                <TableCell>
                  <div className="flex items-center gap-2">
                    <Button size="sm" onClick={handleSave}>
                      Save
                    </Button>
                    <Button size="sm" variant="outline" onClick={handleCancel}>
                      Cancel
                    </Button>
                  </div>
                </TableCell>
              </TableRow>
              )}
            </TableBody>
          </Table>
        </CardContent>
      </Card>

      <AlertDialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Confirm Deletion</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to remove this country origin? This action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction onClick={handleConfirmDelete}>Delete</AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </>
  )
}
