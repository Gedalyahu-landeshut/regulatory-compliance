"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { DescriptiveInfoForm } from "@/domains/raw-materials/features/description/components/descriptive-info-card/descriptive-info-form"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Sparkles } from "lucide-react"
import { toast } from "sonner"
import { getProductTypes, type ProductType } from "@/domains/raw-materials/api/product-types"
import { useDescription } from "@/domains/raw-materials/hooks/use-description"
import { FormActions } from "@/shared/components/forms"

const formSchema = z.object({
  description: z.string().nullable().optional(),
  launchDate: z.string().nullable().optional(),
  productTypeId: z.string().nullable().optional(),
})

type FormData = z.infer<typeof formSchema>

interface DescriptionWrapperProps {
  extractedData: {
    productTypeId?: string
    description?: string
    launchDate?: string
  }
  rawMaterialId: string
  onDataChange?: () => void
  onDataSaved?: () => void
}

/**
 * Wrapper component for DescriptiveInfoForm
 * This creates a standalone component that properly initializes the form
 * without modifying the original component's behavior
 */
export function DescriptionWrapper({ extractedData, rawMaterialId, onDataChange, onDataSaved }: DescriptionWrapperProps) {
  const [mounted, setMounted] = React.useState(false)
  const [productTypes, setProductTypes] = React.useState<ProductType[]>([])
  const [loadingProductTypes, setLoadingProductTypes] = React.useState(false)
  const [isSubmitting, setIsSubmitting] = React.useState(false)
  const [isEditing, setIsEditing] = React.useState(true)
  const [date, setDate] = React.useState<Date | undefined>(
    extractedData.launchDate ? new Date(extractedData.launchDate) : undefined
  )

  // Use the description hook to manage state and API calls
  const { description, exists, createOrUpdateDescription, refetch } = useDescription(rawMaterialId)

  // Fetch product types on mount
  React.useEffect(() => {
    const fetchProductTypes = async () => {
      try {
        setLoadingProductTypes(true)
        const types = await getProductTypes(0, 100, "name,asc")
        setProductTypes(types)
      } catch (error) {
        console.error("Failed to fetch product types:", error)
        toast.error("Failed to load product types")
      } finally {
        setLoadingProductTypes(false)
      }
    }

    fetchProductTypes()
    setMounted(true)
  }, [])

  const form = useForm<FormData>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      productTypeId: extractedData.productTypeId || null,
      description: extractedData.description || null,
      launchDate: extractedData.launchDate || null,
    },
  })

  const handleSave = async (data: FormData) => {
    try {
      setIsSubmitting(true)
      await createOrUpdateDescription({
        productTypeId: data.productTypeId || undefined,
        description: data.description || undefined,
        launchDate: data.launchDate || undefined,
      })
      toast.success("Description saved successfully")
      await refetch()
      setIsEditing(false)
      onDataSaved?.()
    } catch (error) {
      toast.error("Failed to save description")
      console.error("Error saving description:", error)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleDateSelect = (selectedDate: Date | undefined) => {
    setDate(selectedDate)
    if (selectedDate) {
      form.setValue("launchDate", selectedDate.toISOString().split("T")[0])
    } else {
      form.setValue("launchDate", null)
    }
    onDataChange?.()
  }

  const handleCancel = () => {
    // Reset form to AI-extracted data
    form.reset({
      productTypeId: extractedData.productTypeId || null,
      description: extractedData.description || null,
      launchDate: extractedData.launchDate || null,
    })
    setDate(extractedData.launchDate ? new Date(extractedData.launchDate) : undefined)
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
              <CardTitle>Description & Product Type</CardTitle>
            </div>
            <FormActions
              isEditing={isEditing}
              isSubmitting={isSubmitting}
              exists={exists}
              onEdit={() => setIsEditing(true)}
              onCancel={handleCancel}
              onSubmit={form.handleSubmit(handleSave)}
            />
          </div>
        </CardHeader>
        <CardContent>
          <DescriptiveInfoForm
            form={form}
            isEditing={isEditing}
            isSubmitting={isSubmitting}
            mounted={mounted}
            exists={exists}
            productTypes={productTypes}
            loadingProductTypes={loadingProductTypes}
            date={date}
            onDateSelect={handleDateSelect}
            onSave={handleSave}
            onCancel={handleCancel}
          />
        </CardContent>
      </Card>
    </>
  )
}
