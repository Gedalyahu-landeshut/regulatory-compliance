"use client"

import * as React from "react"
import { Plus, Trash2 } from "lucide-react"
import { toast } from "sonner"

import { useSustainabilityComponents } from "@/domains/raw-materials/hooks/use-sustainability-components"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { Combobox } from "@/shared/ui/combobox"
import { Skeleton } from "@/shared/ui/skeleton"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"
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

interface SustainabilityComponentsTableProps {
  rawMaterialId: string
}

interface EditingRow {
  id?: string
  component: string
  certification: string
  certificationNumber: string
  geographicOriginCode: string
  displayOrder: number
}

export function SustainabilityComponentsTable({ rawMaterialId }: SustainabilityComponentsTableProps) {
  const { components, availableCountries, loading, create, update, remove } =
    useSustainabilityComponents(rawMaterialId)

  const [editingRow, setEditingRow] = React.useState<EditingRow | null>(null)
  const [deleteDialogOpen, setDeleteDialogOpen] = React.useState(false)
  const [itemToDelete, setItemToDelete] = React.useState<string | null>(null)

  // Handle add new row
  const handleAddNew = () => {
    setEditingRow({
      component: "",
      certification: "",
      certificationNumber: "",
      geographicOriginCode: "",
      displayOrder: components.length + 1,
    })
  }

  // Handle save (create or update)
  const handleSave = async () => {
    if (!editingRow) return

    // Validation
    if (!editingRow.component.trim()) {
      toast.error("Component name is required")
      return
    }

    try {
      if (editingRow.id) {
        // Update existing
        await update(editingRow.id, {
          component: editingRow.component,
          certification: editingRow.certification || undefined,
          certificationNumber: editingRow.certificationNumber || undefined,
          geographicOriginCode: editingRow.geographicOriginCode || undefined,
          displayOrder: editingRow.displayOrder,
        })
      } else {
        // Create new
        await create({
          component: editingRow.component,
          certification: editingRow.certification || undefined,
          certificationNumber: editingRow.certificationNumber || undefined,
          geographicOriginCode: editingRow.geographicOriginCode || undefined,
          displayOrder: editingRow.displayOrder,
        })
      }
      setEditingRow(null)
    } catch (error) {
      // Error handled by hook
    }
  }

  // Handle cancel editing
  const handleCancel = () => {
    setEditingRow(null)
  }

  // Handle edit existing
  const handleEdit = (item: any) => {
    setEditingRow({
      id: item.id,
      component: item.component,
      certification: item.certification || "",
      certificationNumber: item.certificationNumber || "",
      geographicOriginCode: item.geographicOrigin?.code || "",
      displayOrder: item.displayOrder,
    })
  }

  // Handle delete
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
    return (
      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-48" />
          <Skeleton className="h-4 w-96 mt-2" />
        </CardHeader>
        <CardContent>
          <Skeleton className="h-32 w-full" />
        </CardContent>
      </Card>
    )
  }

  return (
    <>
      <Card>
        <CardHeader>
          <div className="flex items-center justify-between">
            <div>
              <CardTitle>Sustainability Details</CardTitle>
            </div>
            <Button onClick={handleAddNew} size="sm" disabled={!!editingRow}>
              <Plus className="h-4 w-4 mr-2" />
              Add Component
            </Button>
          </div>
        </CardHeader>
        <CardContent>
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>Component</TableHead>
                <TableHead>Certification</TableHead>
                <TableHead>Cert. Number</TableHead>
                <TableHead>Geographic Origin</TableHead>
                <TableHead className="w-[120px]">Last Modified</TableHead>
                <TableHead className="w-[100px]">Actions</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {components.length === 0 && !editingRow ? (
                <TableRow>
                  <TableCell colSpan={6} className="text-center text-muted-foreground">
                    No sustainability components added yet. Click &quot;Add Component&quot; to get started.
                  </TableCell>
                </TableRow>
              ) : (
                <>
                  {components.map((item) => (
                    <TableRow key={item.id}>
                      <TableCell className="font-medium">{item.component}</TableCell>
                      <TableCell>{item.certification || "-"}</TableCell>
                      <TableCell>{item.certificationNumber || "-"}</TableCell>
                      <TableCell>{item.geographicOrigin?.name || "-"}</TableCell>
                      <TableCell>
                        <div className="text-xs text-muted-foreground">
                          <AuditInfoPopover
                            createdAt={item.createdDate}
                            createdBy={item.createdBy}
                            modifiedAt={item.modifiedDate}
                            modifiedBy={item.modifiedBy}
                            align="end"
                          />
                        </div>
                      </TableCell>
                      <TableCell>
                        <div className="flex items-center gap-2">
                          <Button variant="ghost" size="sm" onClick={() => handleEdit(item)}>
                            Edit
                          </Button>
                          <Button
                            variant="ghost"
                            size="sm"
                            onClick={() => handleDelete(item.id)}
                          >
                            <Trash2 className="h-4 w-4 text-destructive" />
                          </Button>
                        </div>
                      </TableCell>
                    </TableRow>
                  ))}

                  {/* Editing Row */}
                  {editingRow && (
                    <TableRow>
                      <TableCell>
                        <Input
                          value={editingRow.component}
                          onChange={(e) =>
                            setEditingRow({ ...editingRow, component: e.target.value })
                          }
                          placeholder="e.g., Coconut, Palm"
                        />
                      </TableCell>
                      <TableCell>
                        <Input
                          value={editingRow.certification}
                          onChange={(e) =>
                            setEditingRow({ ...editingRow, certification: e.target.value })
                          }
                          placeholder="e.g., RSPO, FairTrade"
                        />
                      </TableCell>
                      <TableCell>
                        <Input
                          value={editingRow.certificationNumber}
                          onChange={(e) =>
                            setEditingRow({ ...editingRow, certificationNumber: e.target.value })
                          }
                          placeholder="Cert. number"
                        />
                      </TableCell>
                      <TableCell>
                        <Combobox
                          value={editingRow.geographicOriginCode}
                          onValueChange={(value) =>
                            setEditingRow({ ...editingRow, geographicOriginCode: value })
                          }
                          options={availableCountries.map((country) => ({
                            label: country.name,
                            value: country.code,
                          }))}
                          placeholder="Select origin"
                          emptyText="No countries found"
                        />
                      </TableCell>
                      <TableCell>
                        <span className="text-xs text-muted-foreground">-</span>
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
                </>
              )}
            </TableBody>
          </Table>
        </CardContent>
      </Card>

      {/* Delete Confirmation Dialog */}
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
