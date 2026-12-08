"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { toast } from "sonner"

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Skeleton } from "@/shared/ui/skeleton"
import { FormActions } from "@/shared/components/forms"
import { ErrorState } from "@/shared/components/states"
import { useMicroplasticAssessment, useSpmStatuses } from "@/domains/raw-materials/hooks/use-microplastic-assessment"
import { createMicroplasticAssessment } from "@/domains/raw-materials/api/microplastic-assessment"
import { MicroplasticAssessmentForm, formSchema, type FormData } from "./microplastic-assessment-form"

interface MicroplasticAssessmentCardProps {
  rawMaterialId: string
}

export function MicroplasticAssessmentCard({ rawMaterialId }: MicroplasticAssessmentCardProps) {
  const [isEditing, setIsEditing] = React.useState(false)
  const [isSubmitting, setIsSubmitting] = React.useState(false)
  const [open, setOpen] = React.useState(false)

  const { assessment, loading, error, exists, createOrUpdateAssessment, removeAssessment, refetch } =
    useMicroplasticAssessment(rawMaterialId)
  const { spmStatuses, loading: statusesLoading } = useSpmStatuses()

  const form = useForm<FormData>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      spmStatusId: "",
      statusJustification: "",
      assessmentMethod: "",
      results: "",
    },
  })

  // Update form when assessment data loads
  React.useEffect(() => {
    if (assessment) {
      form.reset({
        spmStatusId: assessment.spmStatusId,
        statusJustification: assessment.statusJustification || "",
        assessmentMethod: assessment.assessmentMethod || "",
        results: assessment.results || "",
      })
    }
  }, [assessment, form])

  const onSubmit = async (data: FormData) => {
    try {
      setIsSubmitting(true)

      if (exists) {
        // Check if spmStatusId has changed
        const spmStatusChanged = assessment?.spmStatusId !== data.spmStatusId

        if (spmStatusChanged) {
          // Delete existing and create new (backend doesn't support updating spmStatusId)
          await removeAssessment()
          // Call API directly to avoid stale `exists` state in hook
          await createMicroplasticAssessment(rawMaterialId, {
            spmStatusId: data.spmStatusId,
            statusJustification: data.statusJustification || null,
            assessmentMethod: data.assessmentMethod || null,
            results: data.results || null,
          })
        } else {
          // Update - don't include spmStatusId (hasn't changed)
          await createOrUpdateAssessment({
            statusJustification: data.statusJustification || null,
            assessmentMethod: data.assessmentMethod || null,
            results: data.results || null,
          })
        }
      } else {
        // Create - include spmStatusId
        await createOrUpdateAssessment({
          spmStatusId: data.spmStatusId,
          statusJustification: data.statusJustification || null,
          assessmentMethod: data.assessmentMethod || null,
          results: data.results || null,
        })
      }

      toast.success("Microplastic assessment saved successfully")
      setIsEditing(false)
      await refetch()
    } catch (error) {
      toast.error("Failed to save microplastic assessment")
      console.error("Error saving assessment:", error)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleCancel = () => {
    if (assessment) {
      form.reset({
        spmStatusId: assessment.spmStatusId,
        statusJustification: assessment.statusJustification || "",
        assessmentMethod: assessment.assessmentMethod || "",
        results: assessment.results || "",
      })
    }
    setIsEditing(false)
  }

  if (loading || statusesLoading) {
    return (
      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-1/3" />
          <Skeleton className="h-4 w-2/3 mt-2" />
        </CardHeader>
        <CardContent>
          <div className="space-y-4">
            <Skeleton className="h-10 w-full" />
            <Skeleton className="h-32 w-full" />
            <Skeleton className="h-32 w-full" />
            <Skeleton className="h-32 w-full" />
          </div>
        </CardContent>
      </Card>
    )
  }

  if (error && !assessment) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Microplastic Assessment</CardTitle>
        </CardHeader>
        <CardContent>
          <ErrorState
            error={error}
            title="Failed to Load Assessment"
            message="We couldn't load the microplastic assessment. Please try again."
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
            <CardTitle>Microplastic Assessment</CardTitle>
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
        <MicroplasticAssessmentForm
          isEditing={isEditing}
          exists={exists}
          assessment={assessment}
          spmStatuses={spmStatuses}
          form={form}
          onSubmit={onSubmit}
          open={open}
          setOpen={setOpen}
        />
      </CardContent>
    </Card>
  )
}
