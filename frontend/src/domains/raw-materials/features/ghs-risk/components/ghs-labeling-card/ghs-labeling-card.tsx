"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { toast } from "sonner"

import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Skeleton } from "@/shared/ui/skeleton"
import { FormActions } from "@/shared/components/forms"
import { ErrorState } from "@/shared/components/states"
import { useGHSLabelingData } from "@/domains/raw-materials/hooks/use-ghs-labeling-data"
import { useGhsHCodes } from "@/domains/raw-materials/hooks/use-ghs-h-codes"
import { useGhsPpe } from "@/domains/raw-materials/hooks/use-ghs-ppe"
import {
  GHSLabelingForm,
  labelingFormSchema,
  type LabelingFormData,
} from "./ghs-labeling-form"

interface GHSLabelingCardProps {
  rawMaterialId: string
}

export function GHSLabelingCard({ rawMaterialId }: GHSLabelingCardProps) {
  const [isEditing, setIsEditing] = React.useState(false)
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  const { labelingData, loading, error, exists, createOrUpdateLabelingData, refetch } =
    useGHSLabelingData(rawMaterialId)
  const { hCodes } = useGhsHCodes()
  const { ppe } = useGhsPpe()

  const form = useForm<LabelingFormData>({
    resolver: zodResolver(labelingFormSchema),
    defaultValues: {
      hCodeIds: [],
      ppeIds: [],
    },
  })

  React.useEffect(() => {
    if (labelingData) {
      form.reset({
        hCodeIds: labelingData.hCodes.map((hc) => hc.id),
        ppeIds: labelingData.ppe.map((p) => p.id),
      })
    }
  }, [labelingData, form])

  const onSubmit = async (data: LabelingFormData) => {
    try {
      setIsSubmitting(true)
      await createOrUpdateLabelingData({
        hCodeIds: data.hCodeIds,
        ppeIds: data.ppeIds,
      })
      toast.success("GHS labeling data saved successfully")
      setIsEditing(false)
    } catch {
      toast.error("Failed to save GHS labeling data")
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleCancel = () => {
    if (labelingData) {
      form.reset({
        hCodeIds: labelingData.hCodes.map((hc) => hc.id),
        ppeIds: labelingData.ppe.map((p) => p.id),
      })
    } else {
      form.reset({ hCodeIds: [], ppeIds: [] })
    }
    setIsEditing(false)
  }

  if (loading) {
    return (
      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-1/3" />
          <Skeleton className="h-4 w-2/3 mt-2" />
        </CardHeader>
        <CardContent>
          <div className="space-y-4">
            <Skeleton className="h-10 w-full" />
            <Skeleton className="h-10 w-full" />
          </div>
        </CardContent>
      </Card>
    )
  }

  if (error && !labelingData) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Labeling Requirements</CardTitle>
        </CardHeader>
        <CardContent>
          <ErrorState
            error={error}
            title="Failed to Load Labeling Data"
            message="We couldn't load the GHS labeling data. Please try again."
            onRetry={refetch}
            isRetrying={loading}
          />
        </CardContent>
      </Card>
    )
  }

  return (
    <Card>
      <CardHeader>
        <div className="flex items-start justify-between">
          <div>
            <CardTitle>Labeling Requirements</CardTitle>
          </div>
          <FormActions
            isEditing={isEditing}
            isSubmitting={isSubmitting}
            exists={exists}
            onEdit={() => setIsEditing(true)}
            onCancel={handleCancel}
            onSubmit={form.handleSubmit(onSubmit)}
          />
        </div>
      </CardHeader>
      <CardContent>
        <GHSLabelingForm
          isEditing={isEditing}
          labelingData={labelingData}
          form={form}
          hCodes={hCodes}
          ppe={ppe}
        />
      </CardContent>
    </Card>
  )
}
