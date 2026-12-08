"use client"

import * as React from "react"
import { toast } from "sonner"
import { Plus } from "lucide-react"
import type {
  SiteResponse,
  CreateSiteRequest,
  UpdateSiteRequest,
} from "@/domains/companies/types"
import {
  createSite,
  updateSite,
  deleteSite,
} from "@/domains/companies/api/companies"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import { AddEditSiteDialog } from "../sites-card/add-edit-site-dialog"
import { SitesTree } from "./sites-tree"

interface SitesTreePanelProps {
  companyId: string
  sites: SiteResponse[]
  selectedSiteId: string | null
  onSelectSite: (siteId: string | null) => void
  onUpdate: () => Promise<void>
}

export function SitesTreePanel({
  companyId,
  sites,
  selectedSiteId,
  onSelectSite,
  onUpdate,
}: SitesTreePanelProps) {
  const [isAddEditOpen, setIsAddEditOpen] = React.useState(false)
  const [isDeleteOpen, setIsDeleteOpen] = React.useState(false)
  const [editingSite, setEditingSite] = React.useState<SiteResponse | null>(
    null
  )
  const [deletingSite, setDeletingSite] = React.useState<SiteResponse | null>(
    null
  )

  const handleCreate = () => {
    setEditingSite(null)
    setIsAddEditOpen(true)
  }

  const handleEdit = React.useCallback((site: SiteResponse) => {
    setEditingSite(site)
    setIsAddEditOpen(true)
  }, [])

  const handleDeleteRequest = React.useCallback((site: SiteResponse) => {
    setDeletingSite(site)
    setIsDeleteOpen(true)
  }, [])

  const handleSubmit = async (data: CreateSiteRequest | UpdateSiteRequest) => {
    try {
      if (editingSite) {
        await updateSite(editingSite.id, data as UpdateSiteRequest, companyId)
        toast.success("Site updated successfully")
      } else {
        await createSite(companyId, data as CreateSiteRequest)
        toast.success("Site created successfully")
      }
      setIsAddEditOpen(false)
      setEditingSite(null)
      await onUpdate()
    } catch {
      toast.error(
        editingSite ? "Failed to update site" : "Failed to create site"
      )
    }
  }

  const handleDeleteConfirm = async () => {
    if (!deletingSite) return
    try {
      const wasSelected = deletingSite.id === selectedSiteId
      await deleteSite(deletingSite.id, companyId)
      toast.success("Site deleted successfully")
      setIsDeleteOpen(false)
      setDeletingSite(null)
      if (wasSelected) {
        onSelectSite(null)
      }
      await onUpdate()
    } catch {
      toast.error("Failed to delete site")
    }
  }

  return (
    <>
      <Card className="border-slate-200 bg-white shadow-sm">
        <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-4">
          <CardTitle className="text-lg font-semibold">
            Sites ({sites.length})
          </CardTitle>
          <Button size="sm" onClick={handleCreate} className="gap-1.5">
            <Plus className="h-3.5 w-3.5" />
            Add Site
          </Button>
        </CardHeader>
        <CardContent>
          <SitesTree
            sites={sites}
            selectedSiteId={selectedSiteId}
            onSelect={onSelectSite}
            onEdit={handleEdit}
            onDelete={handleDeleteRequest}
          />
        </CardContent>
      </Card>

      <AddEditSiteDialog
        open={isAddEditOpen}
        onOpenChange={setIsAddEditOpen}
        editingSite={editingSite}
        onSubmit={handleSubmit}
      />

      <DeleteConfirmationDialog
        open={isDeleteOpen}
        onOpenChange={setIsDeleteOpen}
        entry={deletingSite}
        onConfirm={handleDeleteConfirm}
        getEntityName={(s) => s.siteName || s.city}
        getEntityType={() => "Site"}
        warningMessage="This will permanently remove this site and all associated contacts."
      />
    </>
  )
}
