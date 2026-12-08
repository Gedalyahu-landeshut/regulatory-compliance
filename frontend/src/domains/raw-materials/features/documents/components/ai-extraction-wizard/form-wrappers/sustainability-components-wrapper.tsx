"use client"

import * as React from "react"
import { Trash2 } from "lucide-react"
import { toast } from "sonner"
import { useSustainabilityComponents } from "@/domains/raw-materials/hooks/use-sustainability-components"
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

interface SustainabilityComponentsWrapperProps {
  extractedData: Array<{
    component?: string
    certification?: string
    certificationNumber?: string
    geographicOriginCode?: string
    displayOrder?: number
  }>
  rawMaterialId: string
  onDataChange?: () => void
  onDataSaved?: () => void
}

interface EditingRow {
  id?: string
  component: string
  certification: string
  certificationNumber: string
  geographicOriginCode: string
  displayOrder: number
  extractionIndex: number // To track which AI extraction this came from
}

/**
 * Wrapper component for SustainabilityComponentsTable with pre-filled AI data
 * Supports MULTIPLE extractions, showing each in a separate pre-filled editing row
 */
export function SustainabilityComponentsWrapper({
  extractedData,
  rawMaterialId,
  onDataChange,
  onDataSaved
}: SustainabilityComponentsWrapperProps) {
  const { components, availableCountries, loading, create, remove } = useSustainabilityComponents(rawMaterialId)

  // Initialize multiple editing rows with AI-extracted data
  const [editingRows, setEditingRows] = React.useState<EditingRow[]>(
    extractedData.map((data, index) => ({
      component: data.component || "",
      certification: data.certification || "",
      certificationNumber: data.certificationNumber || "",
      geographicOriginCode: data.geographicOriginCode || "",
      displayOrder: data.displayOrder || index + 1,
      extractionIndex: index,
    }))
  )
  const [deleteDialogOpen, setDeleteDialogOpen] = React.useState(false)
  const [itemToDelete, setItemToDelete] = React.useState<string | null>(null)

  // Signal that there's unsaved AI data when component mounts with editing rows
  const hasSignaledMount = React.useRef(false)
  React.useEffect(() => {
    if (!hasSignaledMount.current && editingRows.length > 0) {
      hasSignaledMount.current = true
      onDataChange?.()
    }
  }, [editingRows.length, onDataChange])

  const handleSave = async (index: number) => {
    const editingRow = editingRows[index]
    if (!editingRow) return

    if (!editingRow.component.trim()) {
      toast.error("Component name is required")
      return
    }

    try {
      await create({
        component: editingRow.component,
        certification: editingRow.certification || undefined,
        certificationNumber: editingRow.certificationNumber || undefined,
        geographicOriginCode: editingRow.geographicOriginCode || undefined,
        displayOrder: editingRow.displayOrder,
      })
      // Remove this editing row after successful save
      setEditingRows((prev) => prev.filter((_, i) => i !== index))
      // If this was the last row being saved, notify parent
      if (editingRows.length === 1) {
        onDataSaved?.()
      }
    } catch (error) {
      // Error handled by hook
    }
  }

  const handleCancel = (index: number) => {
    // Remove this editing row when user cancels
    setEditingRows((prev) => prev.filter((_, i) => i !== index))
    // If this was the last editing row, notify that changes were resolved
    if (editingRows.length === 1) {
      onDataSaved?.()
    }
  }

  const handleUpdateRow = (index: number, field: keyof EditingRow, value: string | number) => {
    setEditingRows((prev) =>
      prev.map((row, i) =>
        i === index
          ? { ...row, [field]: value }
          : row
      )
    )
    // Only trigger onDataChange if there are existing saved rows
    if (components.length > 0) {
      onDataChange?.()
    }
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
          <strong>AI Extracted Data:</strong> Found {extractedData.length} sustainability component{extractedData.length > 1 ? 's' : ''}. Review and save each pre-filled row below.
        </AlertDescription>
      </Alert>

      <Card>
        <CardHeader>
          <CardTitle>Sustainability Details</CardTitle>
        </CardHeader>
        <CardContent>
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>Component</TableHead>
                <TableHead>Certification</TableHead>
                <TableHead>Cert. Number</TableHead>
                <TableHead>Geographic Origin</TableHead>
                <TableHead className="w-[100px]">Actions</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {/* Existing saved components */}
              {components.map((item) => (
                <TableRow key={item.id}>
                  <TableCell className="font-medium">{item.component}</TableCell>
                  <TableCell>{item.certification || "-"}</TableCell>
                  <TableCell>{item.certificationNumber || "-"}</TableCell>
                  <TableCell>{item.geographicOrigin?.name || "-"}</TableCell>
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

              {/* AI Pre-filled Editing Rows (one for each extraction) */}
              {editingRows.map((row, index) => (
                <TableRow key={`editing-${row.extractionIndex}`} className="bg-primary/5">
                  <TableCell>
                    <Input
                      value={row.component}
                      onChange={(e) => handleUpdateRow(index, "component", e.target.value)}
                      placeholder="e.g., Coconut, Palm"
                      className="bg-background"
                    />
                  </TableCell>
                  <TableCell>
                    <Input
                      value={row.certification}
                      onChange={(e) => handleUpdateRow(index, "certification", e.target.value)}
                      placeholder="e.g., RSPO, FairTrade"
                      className="bg-background"
                    />
                  </TableCell>
                  <TableCell>
                    <Input
                      value={row.certificationNumber}
                      onChange={(e) => handleUpdateRow(index, "certificationNumber", e.target.value)}
                      placeholder="Cert. number"
                      className="bg-background"
                    />
                  </TableCell>
                  <TableCell>
                    <Combobox
                      value={row.geographicOriginCode}
                      onValueChange={(value) => handleUpdateRow(index, "geographicOriginCode", value)}
                      options={availableCountries.map((country) => ({
                        label: country.name,
                        value: country.code,
                      }))}
                      placeholder="Select origin"
                      emptyText="No countries found"
                    />
                  </TableCell>
                  <TableCell>
                    <div className="flex items-center gap-2">
                      <Button size="sm" onClick={() => handleSave(index)}>
                        Save
                      </Button>
                      <Button size="sm" variant="outline" onClick={() => handleCancel(index)}>
                        Cancel
                      </Button>
                    </div>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </CardContent>
      </Card>

      <AlertDialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Confirm Deletion</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to remove this sustainability component? This action cannot be undone.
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
