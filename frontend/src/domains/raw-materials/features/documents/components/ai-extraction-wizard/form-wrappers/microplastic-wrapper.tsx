"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { toast } from "sonner"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Sparkles } from "lucide-react"
import { useMicroplasticAssessment, useSpmStatuses } from "@/domains/raw-materials/hooks/use-microplastic-assessment"
import { MicroplasticAssessmentForm, formSchema, type FormData } from "@/domains/raw-materials/features/microplastic-assessment/components/microplastic-assessment-card/microplastic-assessment-form"
import { FormActions } from "@/shared/components/forms"

interface MicroplasticWrapperProps {
  extractedData: {
    assessmentMethod?: string
    results?: string
    statusJustification?: string
  }
  rawMaterialId: string
  onDataChange?: () => void
  onDataSaved?: () => void
}

/**
 * Wrapper component for MicroplasticAssessmentForm with pre-filled AI data
 * Automatically shows the form in edit mode with extracted data pre-populated
 */
export function MicroplasticWrapper({ extractedData, rawMaterialId, onDataChange, onDataSaved }: MicroplasticWrapperProps) {
  const [isEditing, setIsEditing] = React.useState(true) // Start in edit mode with AI data
  const [isSubmitting, setIsSubmitting] = React.useState(false)
  const [open, setOpen] = React.useState(false)

  const { assessment, loading, error, exists, createOrUpdateAssessment, refetch } =
    useMicroplasticAssessment(rawMaterialId)
  const { spmStatuses, loading: statusesLoading } = useSpmStatuses()

  const form = useForm<FormData>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      spmStatusId: "",
      statusJustification: extractedData.statusJustification || "",
      assessmentMethod: extractedData.assessmentMethod || "",
      results: extractedData.results || "",
    },
  })

  // If assessment already exists, update form with existing data
  React.useEffect(() => {
    if (assessment) {
      form.reset({
        spmStatusId: assessment.spmStatusId,
        statusJustification: extractedData.statusJustification || assessment.statusJustification || "",
        assessmentMethod: extractedData.assessmentMethod || assessment.assessmentMethod || "",
        results: extractedData.results || assessment.results || "",
      })
    }
  }, [assessment, extractedData, form])

  const onSubmit = async (data: FormData) => {
    try {
      setIsSubmitting(true)
      await createOrUpdateAssessment({
        spmStatusId: data.spmStatusId,
        statusJustification: data.statusJustification || null,
        assessmentMethod: data.assessmentMethod || null,
        results: data.results || null,
      })
      toast.success("Microplastic assessment saved successfully")
      await refetch()
      setIsEditing(false)
      onDataSaved?.()
    } catch (error) {
      toast.error("Failed to save microplastic assessment")
      console.error("Error saving assessment:", error)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleCancel = () => {
    // Reset to AI-extracted data
    form.reset({
      spmStatusId: assessment?.spmStatusId || "",
      statusJustification: extractedData.statusJustification || "",
      assessmentMethod: extractedData.assessmentMethod || "",
      results: extractedData.results || "",
    })
  }

  // Track changes on form fields - only when editing
  React.useEffect(() => {
    if (!isEditing) return // Don't track changes in read mode

    const subscription = form.watch(() => {
      onDataChange?.()
    })
    return () => subscription.unsubscribe()
  }, [form, onDataChange, isEditing])

  if (loading || statusesLoading) {
    return <div>Loading...</div>
  }

  return (
    <>
      <Alert className="border-primary/50 bg-primary/5 mb-4">
        <Sparkles className="h-4 w-4 text-primary" />
        <AlertDescription>
          <strong>AI Extracted Data:</strong> Review and save the pre-filled microplastic assessment data below. Select an SPM status to complete the form.
        </AlertDescription>
      </Alert>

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
    </>
  )
}
