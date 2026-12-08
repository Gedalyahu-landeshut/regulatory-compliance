"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { AnimalTestingDeclarationForm, formSchema, type FormData } from "@/domains/raw-materials/features/animal-testing-declaration/components/animal-testing-declaration-card/animal-testing-declaration-form"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Sparkles } from "lucide-react"
import { toast } from "sonner"
import { useAnimalTestingDeclaration } from "@/domains/raw-materials/hooks/use-animal-testing-declaration"
import { FormActions } from "@/shared/components/forms"

interface AnimalTestingWrapperProps {
  extractedData: {
    noAnimalTestingAfterMarch2009?: boolean
    comment?: string
  }
  rawMaterialId: string
  onDataChange?: () => void
  onDataSaved?: () => void
}

/**
 * Wrapper component for AnimalTestingDeclarationForm
 * This creates a standalone component that properly initializes the form
 * without modifying the original component's behavior
 */
export function AnimalTestingWrapper({ extractedData, rawMaterialId, onDataChange, onDataSaved }: AnimalTestingWrapperProps) {
  const [isSubmitting, setIsSubmitting] = React.useState(false)
  const [isEditing, setIsEditing] = React.useState(true)

  const { declaration, exists, createOrUpdateDeclaration, refetch } = useAnimalTestingDeclaration(rawMaterialId)

  const form = useForm<FormData>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      noAnimalTestingAfterMarch2009: extractedData.noAnimalTestingAfterMarch2009 ?? false,
      comment: extractedData.comment || "",
    },
  })

  const handleSubmit = async (data: FormData) => {
    try {
      setIsSubmitting(true)
      await createOrUpdateDeclaration({
        noAnimalTestingAfterMarch2009: data.noAnimalTestingAfterMarch2009,
        comment: data.comment || undefined,
      })
      toast.success("Animal testing declaration saved successfully")
      await refetch()
      setIsEditing(false)
      onDataSaved?.()
    } catch (error) {
      toast.error("Failed to save animal testing declaration")
      console.error("Error saving declaration:", error)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleCancel = () => {
    form.reset({
      noAnimalTestingAfterMarch2009: extractedData.noAnimalTestingAfterMarch2009 ?? false,
      comment: extractedData.comment || "",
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

  return (
    <>
      <Alert className="border-primary/50 bg-primary/5 mb-4">
        <Sparkles className="h-4 w-4 text-primary" />
        <AlertDescription>
          <strong>AI Extracted Data:</strong> Review and save the pre-filled data below
        </AlertDescription>
      </Alert>

      <Card>
        <CardHeader>
          <div className="flex items-start justify-between">
            <div>
              <CardTitle>Animal Testing Declaration</CardTitle>
            </div>
            <FormActions
              isEditing={isEditing}
              isSubmitting={isSubmitting}
              exists={exists}
              onEdit={() => setIsEditing(true)}
              onCancel={handleCancel}
              onSubmit={form.handleSubmit(handleSubmit)}
            />
          </div>
        </CardHeader>
        <CardContent>
          <AnimalTestingDeclarationForm
            isEditing={isEditing}
            exists={exists}
            declaration={declaration}
            form={form}
            onSubmit={handleSubmit}
          />
        </CardContent>
      </Card>
    </>
  )
}
