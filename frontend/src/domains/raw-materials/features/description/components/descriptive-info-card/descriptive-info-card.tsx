"use client"

import * as React from "react"
import { Edit } from "lucide-react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { format } from "date-fns"
import { toast } from "sonner"

import { useDescription } from "@/domains/raw-materials/hooks/use-description"
import { useDescriptiveInfoForm } from "@/domains/raw-materials/hooks/description/descriptive-info-card"
import { getProductTypes, type ProductType } from "@/domains/raw-materials/api/product-types"
import {
  getPropertyDefinitions,
  getRawMaterialProperties,
  addRawMaterialProperty,
  removeRawMaterialProperty,
  type PropertyDefinition,
} from "@/domains/raw-materials/api/property-definitions"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Skeleton } from "@/shared/ui/skeleton"
import { DescriptiveInfoForm } from "./descriptive-info-form"

// Validation schema
const schema = z.object({
  description: z.string().optional().nullable(),
  launchDate: z.string().optional().nullable(),
  productTypeId: z.string().optional().nullable(),
})

type FormData = z.infer<typeof schema>

interface DescriptiveInfoCardProps {
  rawMaterialId: string
}

/**
 * DescriptiveInfoCard Component (Smart Component)
 *
 * Manages all business logic, data fetching, and form state.
 * Delegates UI rendering to DescriptiveInfoForm component.
 */
export function DescriptiveInfoCard({ rawMaterialId }: DescriptiveInfoCardProps) {
  // Data management hook
  const {
    description,
    loading,
    error,
    exists,
    createOrUpdateDescription,
    refetch,
  } = useDescription(rawMaterialId)

  // Form logic hook
  const {
    isEditing,
    setIsEditing,
    isSubmitting,
    mounted,
    handleSave: onSaveHandler,
    handleCancel,
  } = useDescriptiveInfoForm(rawMaterialId, exists, createOrUpdateDescription)

  // State for product types and date picker
  const [productTypes, setProductTypes] = React.useState<ProductType[]>([])
  const [loadingProductTypes, setLoadingProductTypes] = React.useState(false)
  const [date, setDate] = React.useState<Date | undefined>(undefined)

  // State for properties
  const [propertyDefinitions, setPropertyDefinitions] = React.useState<PropertyDefinition[]>([])
  const [selectedPropertyIds, setSelectedPropertyIds] = React.useState<string[]>([])
  const [originalPropertyIds, setOriginalPropertyIds] = React.useState<string[]>([])
  const [loadingProperties, setLoadingProperties] = React.useState(false)

  // Form state
  const form = useForm<FormData>({
    resolver: zodResolver(schema),
    defaultValues: {
      description: "",
      launchDate: "",
      productTypeId: "",
    },
  })

  // Fetch product types and properties from backend (once on mount)
  React.useEffect(() => {
    const fetchData = async () => {
      try {
        setLoadingProductTypes(true)
        setLoadingProperties(true)

        const [types, definitions] = await Promise.all([
          getProductTypes(0, 100, "name,asc"),
          getPropertyDefinitions(0, 100),
        ])

        setProductTypes(types)
        setPropertyDefinitions(definitions)

        // Fetch assigned properties for this raw material
        try {
          const properties = await getRawMaterialProperties(rawMaterialId)
          const propIds = properties.propertyDefinitionIds || []
          setSelectedPropertyIds(propIds)
          setOriginalPropertyIds(propIds)
        } catch (err: any) {
          // 404 is expected if no properties have been assigned yet
          if (err?.status !== 404) {
            console.error("Failed to fetch properties:", err)
          }
          setSelectedPropertyIds([])
          setOriginalPropertyIds([])
        }
      } catch (error) {
        console.error("Failed to fetch reference data:", error)
      } finally {
        setLoadingProductTypes(false)
        setLoadingProperties(false)
      }
    }

    fetchData()
  }, [rawMaterialId])

  // Update form when description data changes
  React.useEffect(() => {
    if (description) {
      const formData = {
        description: description.description || "",
        launchDate: description.launchDate || "",
        productTypeId: description.productTypeId || "",
      }

      form.reset(formData)

      // Parse launch date if exists
      if (description.launchDate) {
        const parsedDate = new Date(description.launchDate + "T00:00:00")
        setDate(parsedDate)
      }
    } else if (!loading && !exists) {
      // Reset form if no description exists
      form.reset({
        description: "",
        launchDate: "",
        productTypeId: "",
      })
      setDate(undefined)
    }
  }, [description, loading, exists, form])

  // Handle date selection
  const handleDateSelect = (selectedDate: Date | undefined) => {
    setDate(selectedDate)
    if (selectedDate) {
      const formattedDate = format(selectedDate, "yyyy-MM-dd")
      form.setValue("launchDate", formattedDate, { shouldDirty: true })
    } else {
      form.setValue("launchDate", "", { shouldDirty: true })
    }
  }

  // Handle form submission - save description and properties
  const handleSave = async (formData: FormData) => {
    try {
      // Save description first
      await onSaveHandler(formData)

      // Calculate property changes
      const addedPropertyIds = selectedPropertyIds.filter(id => !originalPropertyIds.includes(id))
      const removedPropertyIds = originalPropertyIds.filter(id => !selectedPropertyIds.includes(id))

      // Apply property changes
      for (const propertyId of addedPropertyIds) {
        try {
          await addRawMaterialProperty(rawMaterialId, propertyId)
        } catch (error) {
          const message = error instanceof Error ? error.message : "Failed to add property"
          toast.error(`Failed to add property: ${message}`)
        }
      }

      for (const propertyId of removedPropertyIds) {
        try {
          await removeRawMaterialProperty(rawMaterialId, propertyId)
        } catch (error) {
          const message = error instanceof Error ? error.message : "Failed to remove property"
          toast.error(`Failed to remove property: ${message}`)
        }
      }

      // Update original IDs after successful save
      if (addedPropertyIds.length > 0 || removedPropertyIds.length > 0) {
        setOriginalPropertyIds(selectedPropertyIds)
        toast.success("Properties updated successfully")
      }
    } catch (error) {
      console.error("Error during form submission:", error)
    }
  }

  // Handle properties change - just update local state, don't save yet
  const handlePropertiesChange = (newSelectedIds: string[]) => {
    setSelectedPropertyIds(newSelectedIds)
  }

  // Show loading skeleton
  if (loading) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Descriptive Information</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="space-y-4">
            <Skeleton className="h-20 w-full" />
            <div className="grid gap-4 md:grid-cols-2">
              <Skeleton className="h-10 w-full" />
              <Skeleton className="h-10 w-full" />
            </div>
            <Skeleton className="h-16 w-full" />
          </div>
        </CardContent>
      </Card>
    )
  }

  // Show error if there's a critical error
  if (error) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Descriptive Information</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="text-sm text-destructive mb-4">
            Error loading description: {error.message}
          </div>
          <Button variant="outline" onClick={() => refetch()}>
            Retry
          </Button>
        </CardContent>
      </Card>
    )
  }

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <div>
            <CardTitle>Descriptive Information</CardTitle>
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
        <DescriptiveInfoForm
          form={form}
          isEditing={isEditing}
          isSubmitting={isSubmitting}
          mounted={mounted}
          exists={exists}
          createdDate={description?.createdDate}
          createdBy={description?.createdBy}
          modifiedDate={description?.modifiedDate}
          modifiedBy={description?.modifiedBy}
          productTypes={productTypes}
          loadingProductTypes={loadingProductTypes}
          date={date}
          onDateSelect={handleDateSelect}
          onSave={handleSave}
          onCancel={handleCancel}
          propertyDefinitions={propertyDefinitions}
          selectedPropertyIds={selectedPropertyIds}
          loadingProperties={loadingProperties}
          onPropertiesChange={handlePropertiesChange}
        />
      </CardContent>
    </Card>
  )
}
