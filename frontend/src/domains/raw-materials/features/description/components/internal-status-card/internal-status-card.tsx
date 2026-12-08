"use client"

import * as React from "react"
import { Edit } from "lucide-react"
import { toast } from "sonner"

import { useRawMaterialInternalStatus } from "@/domains/raw-materials/hooks/use-raw-material-internal-status"
import { getInternalStatuses, type InternalStatus } from "@/domains/raw-materials/api/internal-statuses"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Skeleton } from "@/shared/ui/skeleton"
import { InternalStatusForm } from "./internal-status-form"

interface InternalStatusCardProps {
  rawMaterialId: string
}

/**
 * InternalStatusCard Component (Smart Component)
 *
 * Manages raw material internal status with separate CRUD endpoints.
 * Uses dedicated API endpoints at /v1/raw-materials/{id}/internal-status
 */
export function InternalStatusCard({ rawMaterialId }: InternalStatusCardProps) {
  // Data management hook
  const {
    internalStatus,
    loading,
    error,
    exists,
    setInternalStatus,
    removeInternalStatus,
    refetch,
  } = useRawMaterialInternalStatus(rawMaterialId)

  // State for available internal statuses
  const [internalStatuses, setInternalStatuses] = React.useState<InternalStatus[]>([])
  const [loadingStatuses, setLoadingStatuses] = React.useState(false)

  // Edit mode state
  const [isEditing, setIsEditing] = React.useState(false)
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  // Fetch available internal statuses on mount
  React.useEffect(() => {
    const fetchStatuses = async () => {
      try {
        setLoadingStatuses(true)
        const statuses = await getInternalStatuses(0, 100, "code,asc")
        setInternalStatuses(statuses)
      } catch (err) {
        console.error("Failed to fetch internal statuses:", err)
        toast.error("Failed to load internal statuses")
      } finally {
        setLoadingStatuses(false)
      }
    }

    fetchStatuses()
  }, [])

  // Handle save (statusId can be null to remove)
  const handleSave = async (statusId: string | null) => {
    try {
      setIsSubmitting(true)
      if (statusId === null) {
        // Empty selection = remove status
        await removeInternalStatus()
      } else {
        // Set or update status
        await setInternalStatus(statusId)
      }
      setIsEditing(false)
    } catch (err) {
      console.error("Error saving internal status:", err)
    } finally {
      setIsSubmitting(false)
    }
  }

  // Show loading skeleton
  if (loading) {
    return (
      <Card className="max-w-md">
        <CardHeader>
          <CardTitle>Internal Status</CardTitle>
        </CardHeader>
        <CardContent>
          <Skeleton className="h-20 w-full" />
        </CardContent>
      </Card>
    )
  }

  // Show error if there's a critical error
  if (error) {
    return (
      <Card className="max-w-md">
        <CardHeader>
          <CardTitle>Internal Status</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="text-sm text-destructive mb-4">
            Error loading internal status: {error.message}
          </div>
          <Button variant="outline" onClick={() => refetch()}>
            Retry
          </Button>
        </CardContent>
      </Card>
    )
  }

  return (
    <Card className="max-w-md">
      <CardHeader>
        <div className="flex items-center justify-between">
          <div>
            <CardTitle>Internal Status</CardTitle>
          </div>
          {!isEditing && (
            <Button
              variant="outline"
              size="sm"
              onClick={() => setIsEditing(true)}
              className="gap-2"
            >
              <Edit className="h-4 w-4" />
              Edit
            </Button>
          )}
        </div>
      </CardHeader>
      <CardContent>
        <InternalStatusForm
          internalStatus={internalStatus}
          internalStatuses={internalStatuses}
          loadingStatuses={loadingStatuses}
          isEditing={isEditing}
          isSubmitting={isSubmitting}
          onSave={handleSave}
          onCancel={() => setIsEditing(false)}
        />
      </CardContent>
    </Card>
  )
}
