"use client"

import * as React from "react"
import { useSearchParams, useRouter } from "next/navigation"
import { Skeleton } from "@/shared/ui/skeleton"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { Card, CardContent } from "@/shared/ui/card"
import { useBrandDetail } from "../../hooks/use-brand-detail"
import { BrandDetailHeader } from "../components/brand-detail-header"
import { BrandInfoCard } from "../components/brand-info-card"
import { BrandLogoCard } from "../components/brand-logo-card"
import { BrandContactsCard } from "../components/brand-contacts-card"
import { AddEditBrandDialog } from "../../components/add-edit-brand-dialog"
import { DeleteBrandDialog } from "../../components/delete-brand-dialog"
import type { CreateBrandRequest } from "@/domains/formulation/features/brand/types"

interface BrandDetailPageProps {
  brandId: string
}

function LoadingSkeleton() {
  return (
    <div className="space-y-4 p-6">
      <Skeleton className="h-8 w-48" />
      <Skeleton className="h-16 w-full" />
      <div className="grid grid-cols-2 gap-4">
        <Skeleton className="h-64" />
        <Skeleton className="h-64" />
      </div>
    </div>
  )
}

function BrandDetailPageInner({ brandId }: BrandDetailPageProps) {
  const searchParams = useSearchParams()
  const router = useRouter()
  const initialTab = searchParams.get("tab") ?? "overview"
  const [activeTab, setActiveTab] = React.useState(initialTab)

  const {
    brand,
    loading,
    error,
    updateBrandData,
    archiveBrandData,
    restoreBrandData,
    deleteBrandData,
    uploadLogoData,
    deleteLogoData,
    addContactData,
    updateContactData,
    deleteContactData,
  } = useBrandDetail(brandId)

  const [editDialogOpen, setEditDialogOpen] = React.useState(false)
  const [deleteDialogOpen, setDeleteDialogOpen] = React.useState(false)

  const handleTabChange = (tab: string) => {
    setActiveTab(tab)
    window.history.replaceState(null, "", `?tab=${tab}`)
  }

  const handleEditSubmit = async (data: CreateBrandRequest) => {
    await updateBrandData({
      name: data.name,
      brandTypeId: data.brandTypeId,
      brandCode: data.brandCode ?? null,
      comment: data.comment ?? null,
    })
    setEditDialogOpen(false)
  }

  const handleDeleteConfirm = async () => {
    await deleteBrandData()
    router.push("/formulation/brands")
  }

  if (loading) return <LoadingSkeleton />

  if (error || !brand) {
    return (
      <div className="p-6">
        <Card>
          <CardContent className="py-8 text-center">
            <p className="text-slate-500">{error ?? "Brand not found"}</p>
            <button
              onClick={() => router.push("/formulation/brands")}
              className="mt-3 text-sm text-blue-600 hover:underline"
            >
              ← Back to Brands
            </button>
          </CardContent>
        </Card>
      </div>
    )
  }

  return (
    <div className="flex flex-col min-h-screen">
      <BrandDetailHeader
        brand={brand}
        onEdit={() => setEditDialogOpen(true)}
        onArchive={archiveBrandData}
        onRestore={restoreBrandData}
        onDelete={() => setDeleteDialogOpen(true)}
      />

      <Tabs value={activeTab} onValueChange={handleTabChange} className="flex-1">
        <div className="bg-white border-b border-slate-200 px-6">
          <TabsList className="h-auto bg-transparent gap-0 rounded-none p-0">
            <TabsTrigger
              value="overview"
              className="rounded-none border-b-2 border-transparent data-[state=active]:border-slate-900 data-[state=active]:bg-transparent px-4 py-2.5 text-sm font-medium text-slate-600 data-[state=active]:text-slate-900"
            >
              Overview
            </TabsTrigger>
            <TabsTrigger
              value="contacts"
              className="rounded-none border-b-2 border-transparent data-[state=active]:border-slate-900 data-[state=active]:bg-transparent px-4 py-2.5 text-sm font-medium text-slate-600 data-[state=active]:text-slate-900"
            >
              Contacts ({brand.contacts.length})
            </TabsTrigger>
          </TabsList>
        </div>

        <TabsContent value="overview" className="p-6 mt-0">
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
            <div className="space-y-4">
              <BrandInfoCard brand={brand} onSave={updateBrandData} />
              <BrandLogoCard
                brand={brand}
                onUpload={uploadLogoData}
                onDelete={deleteLogoData}
              />
            </div>
            <div className="space-y-4">
              <BrandContactsCard
                brand={brand}
                onAddContact={addContactData}
                onUpdateContact={updateContactData}
                onDeleteContact={deleteContactData}
                showAll={false}
              />
            </div>
          </div>
        </TabsContent>

        <TabsContent value="contacts" className="p-6 mt-0">
          <BrandContactsCard
            brand={brand}
            onAddContact={addContactData}
            onUpdateContact={updateContactData}
            onDeleteContact={deleteContactData}
            showAll
          />
        </TabsContent>
      </Tabs>

      <AddEditBrandDialog
        open={editDialogOpen}
        onOpenChange={setEditDialogOpen}
        editingBrand={brand}
        onSubmit={handleEditSubmit}
      />

      <DeleteBrandDialog
        open={deleteDialogOpen}
        onOpenChange={setDeleteDialogOpen}
        brand={brand}
        onConfirm={handleDeleteConfirm}
      />
    </div>
  )
}

export default function BrandDetailPage({ brandId }: BrandDetailPageProps) {
  return (
    <React.Suspense fallback={<LoadingSkeleton />}>
      <BrandDetailPageInner brandId={brandId} />
    </React.Suspense>
  )
}
