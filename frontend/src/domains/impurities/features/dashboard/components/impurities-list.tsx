"use client"

import { useState, useMemo } from "react"
import { Download, Plus, Search } from "lucide-react"
import { toast } from "sonner"

import type { Impurity } from "../../../types"
import { searchImpurities } from "../../../lib/utils"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { Card, CardContent } from "@/shared/ui/card"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"

import { ImpuritiesTable } from "./impurities-table"
import { ImpurityDialog } from "./impurity-dialog"

interface ImpuritiesListProps {
  impurities: Impurity[]
}

export function ImpuritiesList({ impurities: initialImpurities }: ImpuritiesListProps) {
  const [impurities, setImpurities] = useState<Impurity[]>(initialImpurities)
  const [searchTerm, setSearchTerm] = useState("")
  const [dialogOpen, setDialogOpen] = useState(false)
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false)
  const [impurityToDelete, setImpurityToDelete] = useState<Impurity | null>(null)

  // Filtered data
  const filteredImpurities = useMemo(() => {
    return searchImpurities(impurities, searchTerm)
  }, [impurities, searchTerm])

  // Handlers
  const handleCreateNew = () => {
    setDialogOpen(true)
  }

  const handleSave = (data: { name: string; casNumbers?: string[]; comment?: string | null }) => {
    const newImpurity: Impurity = {
      id: `imp-${Date.now()}`,
      name: data.name,
      casNumbers: data.casNumbers || [],
      comment: data.comment?.trim() || null,
      createdDate: new Date(),
      createdBy: "admin@example.invalid",
      modifiedDate: new Date(),
      modifiedBy: "admin@example.invalid",
    }
    setImpurities((prev) => [newImpurity, ...prev])
    toast.success("Impurity created successfully")
  }

  const handleDeleteClick = (impurity: Impurity) => {
    setImpurityToDelete(impurity)
    setDeleteDialogOpen(true)
  }

  const handleDeleteConfirm = () => {
    if (impurityToDelete) {
      setImpurities((prev) => prev.filter((imp) => imp.id !== impurityToDelete.id))
      toast.success("Impurity deleted successfully")
      setDeleteDialogOpen(false)
      setImpurityToDelete(null)
    }
  }

  const handleExport = () => {
    if (filteredImpurities.length === 0) {
      toast.info("No data to export")
      return
    }

    // Build CSV content
    const headers = [
      "Impurity Name",
      "CAS Numbers",
      "Comment",
      "Created On",
      "Created By",
      "Updated On",
      "Updated By",
    ]
    const rows = filteredImpurities.map((imp) => [
      imp.name,
      (imp.casNumbers || []).join("; "),
      imp.comment || "",
      new Date(imp.createdDate).toISOString(),
      imp.createdBy,
      new Date(imp.modifiedDate).toISOString(),
      imp.modifiedBy,
    ])

    const csvContent = [
      headers.join(","),
      ...rows.map((row) =>
        row.map((cell) => `"${String(cell).replace(/"/g, '""')}"`).join(",")
      ),
    ].join("\n")

    // Download
    const blob = new Blob([csvContent], { type: "text/csv;charset=utf-8;" })
    const url = URL.createObjectURL(blob)
    const link = document.createElement("a")
    link.href = url
    link.setAttribute(
      "download",
      `impurities-${new Date().toISOString().split("T")[0]}.csv`
    )
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(url)

    toast.success("Export completed successfully")
  }

  return (
    <div className="flex flex-col gap-6">
      {/* Search and Actions Bar */}
      <Card>
        <CardContent className="pt-6">
          <div className="flex items-center gap-4">
            <div className="relative flex-1 max-w-md">
              <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
              <Input
                placeholder="Search by impurity name or CAS number..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                className="pl-9"
              />
            </div>
            <div className="ml-auto flex items-center gap-2">
              <span className="text-sm text-slate-600">
                <span className="font-medium">{filteredImpurities.length}</span>{" "}
                {filteredImpurities.length === 1 ? "impurity" : "impurities"}
              </span>
              <Button variant="outline" onClick={handleExport}>
                <Download className="h-4 w-4 mr-2" />
                Export
              </Button>
              <Button onClick={handleCreateNew}>
                <Plus className="h-4 w-4 mr-2" />
                Create New Impurity
              </Button>
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Table */}
      <Card>
        <CardContent className="p-0">
          <ImpuritiesTable
            impurities={filteredImpurities}
            searchTerm={searchTerm}
            onDeleteClick={(impurity) => handleDeleteClick(impurity)}
          />
        </CardContent>
      </Card>

      {/* Create Dialog */}
      <ImpurityDialog
        open={dialogOpen}
        onOpenChange={setDialogOpen}
        onSave={handleSave}
      />

      {/* Delete Confirmation Dialog */}
      <Dialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Delete Impurity</DialogTitle>
            <DialogDescription>
              Are you sure you want to delete &quot;{impurityToDelete?.name}
              &quot;? This action cannot be undone.
            </DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button
              variant="outline"
              onClick={() => setDeleteDialogOpen(false)}
            >
              Cancel
            </Button>
            <Button variant="destructive" onClick={handleDeleteConfirm}>
              Delete
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  )
}
