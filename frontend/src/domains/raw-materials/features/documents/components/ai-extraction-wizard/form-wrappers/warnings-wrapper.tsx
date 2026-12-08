"use client"

import * as React from "react"
import { Trash2 } from "lucide-react"
import { toast } from "sonner"
import { useWarnings } from "@/domains/raw-materials/hooks/composition/alerts-section/use-warnings"
import { getAlertLabels, type AlertLabelResponse } from "@/domains/raw-materials/api/alert-labels"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Textarea } from "@/shared/ui/textarea"
import { Combobox } from "@/shared/ui/combobox"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Sparkles, Circle } from "lucide-react"
import type { Pictogram } from "@/domains/raw-materials/api/raw-material-warnings"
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

interface WarningsWrapperProps {
  extractedData: Array<{
    alertLabelId?: string
    pictogram?: Pictogram
    notes?: string
  }>
  rawMaterialId: string
  onDataChange?: () => void
  onDataSaved?: () => void
}

interface EditingRow {
  id?: string
  alertLabelId: string
  pictogram: Pictogram
  notes: string
  extractionIndex: number // To track which AI extraction this came from
}

/**
 * Pictogram display options for combobox
 */
const PICTOGRAM_OPTIONS = [
  {
    value: "GREEN" as Pictogram,
    label: "🟢 Green - Safe/Compliant",
    description: "Positive indicator - No concerns identified",
  },
  {
    value: "RED" as Pictogram,
    label: "🔴 Red - Warning/Alert",
    description: "Alert indicator - Action required or monitoring needed",
  },
  {
    value: "QUESTION" as Pictogram,
    label: "❓ Question - Unknown",
    description: "Unknown status - Further investigation needed",
  },
  {
    value: "NA" as Pictogram,
    label: "⚪ N/A - Not Applicable",
    description: "Not applicable or not available",
  },
]

/**
 * Get pictogram emoji for display
 */
function getPictogramEmoji(pictogram: Pictogram): string {
  switch (pictogram) {
    case "GREEN":
      return "🟢"
    case "RED":
      return "🔴"
    case "QUESTION":
      return "❓"
    case "NA":
      return "⚪"
    default:
      return "⚪"
  }
}

/**
 * Wrapper component for Warnings with pre-filled AI data
 * Supports MULTIPLE extractions, showing each in a separate pre-filled editing row
 */
export function WarningsWrapper({
  extractedData,
  rawMaterialId,
  onDataChange,
  onDataSaved,
}: WarningsWrapperProps) {
  const { warnings, loading, createWarningEntry, deleteWarningEntry } = useWarnings(rawMaterialId)
  const [alertLabels, setAlertLabels] = React.useState<AlertLabelResponse[]>([])
  const [loadingAlertLabels, setLoadingAlertLabels] = React.useState(true)

  // Initialize multiple editing rows with AI-extracted data
  const [editingRows, setEditingRows] = React.useState<EditingRow[]>(
    extractedData.map((data, index) => ({
      alertLabelId: data.alertLabelId || "", // Pre-select if AI extracted the ID
      pictogram: data.pictogram || "QUESTION",
      notes: data.notes || "",
      extractionIndex: index,
    }))
  )
  const [deleteDialogOpen, setDeleteDialogOpen] = React.useState(false)
  const [itemToDelete, setItemToDelete] = React.useState<string | null>(null)

  // Fetch alert labels on mount
  React.useEffect(() => {
    const fetchAlertLabels = async () => {
      try {
        setLoadingAlertLabels(true)
        const response = await getAlertLabels(0, 100)
        setAlertLabels(response.content)
      } catch (error) {
        console.error("Failed to fetch alert labels:", error)
        toast.error("Failed to load alert labels")
      } finally {
        setLoadingAlertLabels(false)
      }
    }

    fetchAlertLabels()
  }, [])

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
    console.log("💾 handleSave called for index:", index, "Row:", editingRow)

    if (!editingRow) {
      console.error("❌ No editing row found at index:", index)
      return
    }

    if (!editingRow.alertLabelId) {
      console.error("❌ Alert label is required but missing")
      toast.error("Alert label is required")
      return
    }

    try {
      console.log("🚀 Calling createWarningEntry with:", {
        alertLabelId: editingRow.alertLabelId,
        pictogram: editingRow.pictogram,
        notes: editingRow.notes,
      })

      const result = await createWarningEntry({
        alertLabelId: editingRow.alertLabelId,
        pictogram: editingRow.pictogram,
        notes: editingRow.notes || undefined,
      })

      console.log("✅ Warning created successfully:", result)

      // Remove this editing row after successful save
      setEditingRows((prev) => prev.filter((_, i) => i !== index))

      // If this was the last row being saved, notify parent
      if (editingRows.length === 1) {
        console.log("🎉 Last row saved, notifying parent")
        onDataSaved?.()
      }
    } catch (error: any) {
      console.error("❌ Error saving warning:", error)
      console.error("Error details:", {
        message: error?.message,
        response: error?.response?.data,
        status: error?.response?.status,
      })
      const errorMessage = error?.response?.data?.detail || error?.message || "Failed to save warning"
      toast.error(errorMessage)
      // Re-throw so the row doesn't get removed on error
      throw error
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

  const handleUpdateRow = (index: number, field: keyof EditingRow, value: string) => {
    setEditingRows((prev) =>
      prev.map((row, i) => (i === index ? { ...row, [field]: value } : row))
    )
    // Only trigger onDataChange if there are existing saved rows
    if (warnings.length > 0) {
      onDataChange?.()
    }
  }

  const handleDelete = (id: string) => {
    setItemToDelete(id)
    setDeleteDialogOpen(true)
  }

  const handleConfirmDelete = async () => {
    if (itemToDelete) {
      await deleteWarningEntry(itemToDelete)
      setDeleteDialogOpen(false)
      setItemToDelete(null)
    }
  }

  // Prepare alert label options for combobox
  const alertLabelOptions = React.useMemo(() => {
    return alertLabels.map((label) => ({
      value: label.id,
      label: label.name,
      active: label.active,
    }))
  }, [alertLabels])

  if (loading || loadingAlertLabels) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Loading warnings...</CardTitle>
        </CardHeader>
      </Card>
    )
  }

  return (
    <>
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Sparkles className="h-5 w-5 text-primary" />
            AI-Extracted Warnings
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          <Alert>
            <AlertDescription>
              The AI has extracted {extractedData.length} warning{extractedData.length !== 1 ? "s" : ""}{" "}
              from the document. Review and select the appropriate alert label for each warning, then
              save.
            </AlertDescription>
          </Alert>

          <div className="rounded-md border">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead className="w-[200px]">Alert Label</TableHead>
                  <TableHead className="w-[150px]">Status</TableHead>
                  <TableHead>Notes</TableHead>
                  <TableHead className="w-[150px] text-right">Actions</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {/* Existing saved warnings */}
                {warnings.map((warning) => (
                  <TableRow key={warning.id}>
                    <TableCell className="font-medium">{warning.alertLabel.name}</TableCell>
                    <TableCell>
                      <div className="flex items-center gap-2">
                        <span>{getPictogramEmoji(warning.pictogram)}</span>
                        <span className="text-sm">{warning.pictogram}</span>
                      </div>
                    </TableCell>
                    <TableCell className="text-sm text-muted-foreground">
                      {warning.notes || <span className="italic">No notes</span>}
                    </TableCell>
                    <TableCell className="text-right">
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => handleDelete(warning.id)}
                        className="text-destructive hover:text-destructive"
                      >
                        <Trash2 className="h-4 w-4" />
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}

                {/* AI-extracted editing rows */}
                {editingRows.map((row, index) => (
                  <TableRow key={`editing-${index}`} className="bg-blue-50/50 dark:bg-blue-950/20">
                    <TableCell>
                      <Combobox
                        value={row.alertLabelId}
                        onValueChange={(value) => handleUpdateRow(index, "alertLabelId", value)}
                        options={alertLabelOptions}
                        placeholder="Select alert label..."
                        emptyText="No alert labels found"
                        searchPlaceholder="Search alert labels..."
                      />
                    </TableCell>
                    <TableCell>
                      <Combobox
                        value={row.pictogram}
                        onValueChange={(value) => handleUpdateRow(index, "pictogram", value)}
                        options={PICTOGRAM_OPTIONS}
                        placeholder="Select status..."
                      />
                    </TableCell>
                    <TableCell>
                      <Textarea
                        value={row.notes}
                        onChange={(e) => handleUpdateRow(index, "notes", e.target.value)}
                        placeholder="Enter notes (optional)..."
                        rows={2}
                        className="min-h-[60px]"
                      />
                    </TableCell>
                    <TableCell className="text-right">
                      <div className="flex items-center justify-end gap-2">
                        <Button size="sm" onClick={() => handleSave(index)}>
                          Save
                        </Button>
                        <Button
                          size="sm"
                          variant="ghost"
                          onClick={() => handleCancel(index)}
                        >
                          Cancel
                        </Button>
                      </div>
                    </TableCell>
                  </TableRow>
                ))}

                {warnings.length === 0 && editingRows.length === 0 && (
                  <TableRow>
                    <TableCell colSpan={4} className="text-center text-muted-foreground py-8">
                      No warnings available
                    </TableCell>
                  </TableRow>
                )}
              </TableBody>
            </Table>
          </div>
        </CardContent>
      </Card>

      {/* Delete Confirmation Dialog */}
      <AlertDialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Warning</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete this warning? This action cannot be undone.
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
