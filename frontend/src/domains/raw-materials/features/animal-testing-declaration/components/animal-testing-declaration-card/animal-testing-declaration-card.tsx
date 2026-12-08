"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { toast } from "sonner"

import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Skeleton } from "@/shared/ui/skeleton"
import { FormActions } from "@/shared/components/forms"
import { ErrorState } from "@/shared/components/states"
import { useAnimalTestingDeclaration } from "@/domains/raw-materials/hooks/use-animal-testing-declaration"
import { AnimalTestingDeclarationForm, formSchema, type FormData } from "./animal-testing-declaration-form"

interface AnimalTestingDeclarationCardProps {
  rawMaterialId: string
}

export function AnimalTestingDeclarationCard({ rawMaterialId }: AnimalTestingDeclarationCardProps) {
  const [isEditing, setIsEditing] = React.useState(false)
  const [isSubmitting, setIsSubmitting] = React.useState(false)
  const { declaration, loading, error, exists, createOrUpdateDeclaration, refetch } =
    useAnimalTestingDeclaration(rawMaterialId)

  const form = useForm<FormData>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      noAnimalTestingAfterMarch2009: false,
      comment: "",
    },
  })

  // Update form when declaration data loads
  React.useEffect(() => {
    if (declaration) {
      form.reset({
        noAnimalTestingAfterMarch2009: declaration.noAnimalTestingAfterMarch2009,
        comment: declaration.comment || "",
      })
    }
  }, [declaration, form])

  const onSubmit = async (data: FormData) => {
    try {
      setIsSubmitting(true)
      await createOrUpdateDeclaration({
        noAnimalTestingAfterMarch2009: data.noAnimalTestingAfterMarch2009,
        comment: data.comment || null,
      })
      toast.success("Animal testing declaration saved successfully")
      setIsEditing(false)
      await refetch()
    } catch (error) {
      toast.error("Failed to save animal testing declaration")
      console.error("Error saving declaration:", error)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleCancel = () => {
    if (declaration) {
      form.reset({
        noAnimalTestingAfterMarch2009: declaration.noAnimalTestingAfterMarch2009,
        comment: declaration.comment || "",
      })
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
            <Skeleton className="h-32 w-full" />
          </div>
        </CardContent>
      </Card>
    )
  }

  if (error && !declaration) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Animal Testing Declaration</CardTitle>
        </CardHeader>
        <CardContent>
          <ErrorState
            error={error}
            title="Failed to Load Declaration"
            message="We couldn't load the animal testing declaration. Please try again."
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
            <CardTitle>Animal Testing Declaration</CardTitle>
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
        <AnimalTestingDeclarationForm
          isEditing={isEditing}
          exists={exists}
          declaration={declaration}
          form={form}
          onSubmit={onSubmit}
        />
      </CardContent>
    </Card>
  )
}
