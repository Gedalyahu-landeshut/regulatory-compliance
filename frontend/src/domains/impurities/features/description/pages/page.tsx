"use client"

import { useState, use, useEffect, useCallback, useRef } from "react"
import { toast } from "sonner"
import { useImpurityRestrictions } from "../../../hooks/use-impurity-restrictions"
import type { Impurity } from "../../../types"
import { getImpurityById, updateImpurity, type UpdateImpurityRequest } from "../../../api/impurities"
import { IdentificationCard } from "../../../components/identification-card"
import { RestrictionsTable } from "../../../components/restrictions-table"
import { SimplifiedRestrictionsView } from "../../../components/simplified-restrictions-view"
import { RestrictionDialog } from "../../../components/restriction-dialog"
import { ModeToggle } from "../../../components/mode-toggle"
import { useRestrictionsMode } from "../../../hooks/useRestrictionsMode"
import type { ImpurityRestriction } from "../../../types"
import type { RestrictionFormSchema } from "../../../lib/validation"
import type { ImpurityFormSchema } from "../../../lib/validation"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"

interface ImpurityDescriptionPageProps {
  params: Promise<{ id: string }>
}

export default function ImpurityDescriptionPage({
  params,
}: ImpurityDescriptionPageProps) {
  const { id } = use(params)
  const [impurity, setImpurity] = useState<Impurity | null>(null)
  const [loading, setLoading] = useState(true)
  const {
    restrictions,
    createEntry,
    updateEntry,
    deleteEntry,
    refetch,
    // Pagination state
    currentPage,
    pageSize,
    totalPages,
    totalElements,
    // Pagination controls
    nextPage,
    previousPage,
    setPageSize,
  } = useImpurityRestrictions(id)

  useEffect(() => {
    const fetchImpurity = async () => {
      try {
        const data = await getImpurityById(id)
        setImpurity(data)
      } catch (error) {
        console.error("Failed to load impurity:", error)
      } finally {
        setLoading(false)
      }
    }
    fetchImpurity()
  }, [id])
  const [dialogOpen, setDialogOpen] = useState(false)
  const [selectedRestriction, setSelectedRestriction] = useState<ImpurityRestriction | null>(null)
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false)
  const [restrictionToDelete, setRestrictionToDelete] = useState<ImpurityRestriction | null>(null)

  const { isAdvancedMode, setIsAdvancedMode, hasAdvancedData, shouldForceAdvanced } =
    useRestrictionsMode({ restrictions, impurityId: id })

  // All hooks must be defined before early returns
  const [currentFilters, setCurrentFilters] = useState<{ restrictionListId?: string; search?: string }>()
  const [currentSort, setCurrentSort] = useState<{ field: string; direction: "asc" | "desc" }>()

  // Use refs to avoid stale closures in callbacks
  const filtersRef = useRef(currentFilters)
  const sortRef = useRef(currentSort)

  useEffect(() => {
    filtersRef.current = currentFilters
  }, [currentFilters])

  useEffect(() => {
    sortRef.current = currentSort
  }, [currentSort])

  const handleFilterChange = useCallback(async (filters: { restrictionListId?: string; search?: string }) => {
    try {
      setCurrentFilters(filters)
      await refetch(filters, sortRef.current)
    } catch (error) {
      console.error("Failed to apply filters:", error)
    }
  }, [refetch])

  const handleSortChange = useCallback(async (sort: { field: string; direction: "asc" | "desc" } | undefined) => {
    try {
      setCurrentSort(sort)
      await refetch(filtersRef.current, sort)
    } catch (error) {
      console.error("Failed to apply sorting:", error)
    }
  }, [refetch])

  const handleAddRestriction = () => {
    setSelectedRestriction(null)
    setDialogOpen(true)
  }

  const handleEditRestriction = (restriction: ImpurityRestriction) => {
    setSelectedRestriction(restriction)
    setDialogOpen(true)
  }

  const handleDeleteRestriction = (restriction: ImpurityRestriction) => {
    setRestrictionToDelete(restriction)
    setDeleteDialogOpen(true)
  }

  const confirmDeleteRestriction = async () => {
    if (!restrictionToDelete) return
    try {
      await deleteEntry(restrictionToDelete.id)
    } catch (error) {
      console.error("Failed to delete restriction:", error)
    }
  }

  const handleSaveRestriction = async (
    data: Omit<RestrictionFormSchema, "impurityId">,
    id?: string
  ) => {
    if (id) {
      // Update existing restriction
      await updateEntry(id, {
        restrictionListId: data.restrictionList,
        applicationsAndUsesIds: data.applicationsAndUses || [],
        maxConcentration: data.maxConcentration || null,
        comment: data.comment || null,
      })
    } else {
      // Add new restriction
      await createEntry({
        restrictionListId: data.restrictionList,
        applicationsAndUsesIds: data.applicationsAndUses || [],
        maxConcentration: data.maxConcentration || null,
        comment: data.comment || null,
      })
    }
    // Close dialog only on success (errors are thrown to dialog)
    setDialogOpen(false)
  }

  const handleAddSimplifiedRestriction = async (restrictionListId: string) => {
    try {
      await createEntry({
        restrictionListId,
        applicationsAndUsesIds: [],
        maxConcentration: null,
        comment: null,
      })
    } catch (error) {
      console.error("Failed to add restriction:", error)
    }
  }

  const handleRemoveSimplifiedRestriction = async (restrictionId: string) => {
    try {
      await deleteEntry(restrictionId)
    } catch (error) {
      console.error("Failed to remove restriction:", error)
    }
  }

  const handleUpdateIdentification = async (data: ImpurityFormSchema) => {
    try {
      // Only send fields that should be updated (Optional semantics)
      const payload: UpdateImpurityRequest = {}

      if (data.name) {
        payload.name = data.name
      }

      if (data.casNumbers !== undefined) {
        payload.casNumbers = data.casNumbers
      }

      if (data.comment !== undefined) {
        payload.comment = data.comment || null
      }

      const updatedImpurity = await updateImpurity(id, payload)
      setImpurity(updatedImpurity)
      toast.success("Identification updated successfully")
    } catch (error) {
      console.error("Failed to update identification:", error)
      toast.error("Failed to update identification")
      throw error
    }
  }

  // Show error state if loading finished but no impurity found
  if (!loading && !impurity) {
    return (
      <div className="flex items-center justify-center h-[50vh]">
        <p className="text-slate-500">Impurity not found</p>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <IdentificationCard
        impurity={impurity}
        onUpdate={handleUpdateIdentification}
        loading={loading}
      />

      {/* Mode Toggle */}
      <ModeToggle
        isAdvancedMode={isAdvancedMode}
        onModeChange={setIsAdvancedMode}
        hasAdvancedData={hasAdvancedData}
        shouldForceAdvanced={shouldForceAdvanced}
      />

      {/* Restrictions View - Advanced or Simplified */}
      {isAdvancedMode ? (
        <RestrictionsTable
          restrictions={restrictions}
          triggerAdd={handleAddRestriction}
          onEdit={handleEditRestriction}
          onDelete={handleDeleteRestriction}
          onFilterChange={handleFilterChange}
          onSortChange={handleSortChange}
          // Pagination props
          currentPage={currentPage}
          pageSize={pageSize}
          totalPages={totalPages}
          totalElements={totalElements}
          onNextPage={nextPage}
          onPreviousPage={previousPage}
          onPageSizeChange={setPageSize}
        />
      ) : (
        <SimplifiedRestrictionsView
          restrictions={restrictions}
          onAdd={handleAddSimplifiedRestriction}
          onRemove={handleRemoveSimplifiedRestriction}
        />
      )}

      {/* Restriction Dialog */}
      <RestrictionDialog
        open={dialogOpen}
        onOpenChange={setDialogOpen}
        restriction={selectedRestriction}
        existingRestrictions={restrictions}
        onSave={handleSaveRestriction}
      />

      {/* Delete Confirmation Dialog */}
      <DeleteConfirmationDialog
        open={deleteDialogOpen}
        onOpenChange={setDeleteDialogOpen}
        entry={restrictionToDelete}
        onConfirm={confirmDeleteRestriction}
        getEntityName={(r) => r.restrictionList.name}
        getEntityType={() => "restriction"}
        warningMessage="This will permanently remove this restriction from the impurity. This action cannot be undone."
      />
    </div>
  )
}
