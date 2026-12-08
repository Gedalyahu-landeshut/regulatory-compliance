"use client"

import * as React from "react"
import { Plus, Edit, Save, X, Trash2 } from "lucide-react"
import { useForm, useFieldArray } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { toast } from "sonner"

import type {
  NatureOriginsData,
  OriginBreakdown,
  CountryBreakdown,
  SustainabilityDetail,
} from "@/shared/types"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
  FormDescription,
} from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import { Textarea } from "@/shared/ui/textarea"
import { Combobox } from "@/shared/ui/combobox"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"

// Mock data for dropdowns
const CHEMICAL_CATEGORIES = [
  { label: "Emollient", value: "emollient" },
  { label: "Surfactant", value: "surfactant" },
  { label: "Preservative", value: "preservative" },
  { label: "Fragrance", value: "fragrance" },
  { label: "Active Ingredient", value: "active_ingredient" },
  { label: "Colorant", value: "colorant" },
  { label: "Humectant", value: "humectant" },
  { label: "Emulsifier", value: "emulsifier" },
]

const ORIGIN_TYPES = [
  { label: "Plant-based", value: "plant_based" },
  { label: "Animal-derived", value: "animal_derived" },
  { label: "Mineral", value: "mineral" },
  { label: "Synthetic", value: "synthetic" },
  { label: "Biotechnology", value: "biotechnology" },
  { label: "Marine", value: "marine" },
  { label: "Petrochemical", value: "petrochemical" },
]

const COUNTRIES = [
  { label: "France", value: "fr" },
  { label: "Germany", value: "de" },
  { label: "Italy", value: "it" },
  { label: "Spain", value: "es" },
  { label: "United States", value: "us" },
  { label: "China", value: "cn" },
  { label: "India", value: "in" },
  { label: "Brazil", value: "br" },
  { label: "Global", value: "global" },
  { label: "Europe", value: "europe" },
  { label: "Asia-Pacific", value: "asia_pacific" },
]

// Validation schema
const schema = z.object({
  chemicalCategory: z.string().optional(),
  chemicalCategoryComposition: z.string().optional(),
  primaryOrigins: z
    .array(
      z.object({
        origin: z.string().min(1, "Origin is required"),
        percentage: z.number().min(0).max(100),
      })
    )
    .optional(),
  detailsOfOrigins: z.string().optional(),
  manufacturingProcess: z.string().optional(),
  startingCompound: z.string().optional(),
  countryOfOriginBreakdown: z
    .array(
      z.object({
        country: z.string().min(1, "Country is required"),
        percentage: z.number().min(0).max(100),
      })
    )
    .optional(),
  sustainabilityDetails: z
    .array(
      z.object({
        component: z.string().min(1, "Component is required"),
        certification: z.string().optional(),
        certificationNumber: z.string().optional(),
        geographicOrigin: z.string().min(1, "Geographic origin is required"),
      })
    )
    .optional(),
})

type FormData = z.infer<typeof schema>

interface NatureOriginsSectionProps {
  rawMaterialId: string
}

export function NatureOriginsSection({ rawMaterialId }: NatureOriginsSectionProps) {
  const [isEditing, setIsEditing] = React.useState(false)
  const [data, setData] = React.useState<NatureOriginsData | null>(null)

  const form = useForm<FormData>({
    resolver: zodResolver(schema),
    defaultValues: {
      chemicalCategory: "",
      chemicalCategoryComposition: "",
      primaryOrigins: [],
      detailsOfOrigins: "",
      manufacturingProcess: "",
      startingCompound: "",
      countryOfOriginBreakdown: [],
      sustainabilityDetails: [],
    },
  })

  const primaryOriginsFields = useFieldArray({
    control: form.control,
    name: "primaryOrigins",
  })

  const countryFields = useFieldArray({
    control: form.control,
    name: "countryOfOriginBreakdown",
  })

  const sustainabilityFields = useFieldArray({
    control: form.control,
    name: "sustainabilityDetails",
  })

  const onSubmit = async (formData: FormData) => {
    try {
      // TODO: API call to save data
      console.log("Saving nature & origins data:", formData)

      toast.success("Nature & Origins information saved successfully")
      setIsEditing(false)
    } catch (error) {
      toast.error("Failed to save information")
      console.error(error)
    }
  }

  const handleCancel = () => {
    form.reset()
    setIsEditing(false)
  }

  const calculateTotal = (items: { percentage: number }[] | undefined) => {
    if (!items || items.length === 0) return 0
    return items.reduce((sum, item) => sum + Number(item.percentage || 0), 0)
  }

  return (
    <Card>
      <CardHeader>
        <div className="flex items-start justify-between">
          <div>
            <CardTitle>Nature, Origins & Sustainability</CardTitle>
            <CardDescription>
              Chemical nature, geographic origins, manufacturing process, and sustainability
              certifications
            </CardDescription>
          </div>
          {!isEditing && (
            <Button variant="outline" size="sm" onClick={() => setIsEditing(true)} className="gap-2">
              <Edit className="h-4 w-4" />
              Edit
            </Button>
          )}
        </div>
      </CardHeader>
      <CardContent>
        <Form {...form}>
          <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-8">
            {/* Chemical Category */}
            <div className="space-y-4">
              <h3 className="text-lg font-semibold">Chemical Category</h3>
              <div className="grid gap-4 md:grid-cols-2">
                <FormField
                  control={form.control}
                  name="chemicalCategory"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>Chemical Category</FormLabel>
                      <FormControl>
                        {isEditing ? (
                          <Combobox
                            options={CHEMICAL_CATEGORIES}
                            value={field.value || ""}
                            onValueChange={field.onChange}
                            placeholder="Select category..."
                            searchPlaceholder="Search categories..."
                            emptyText="No category found"
                          />
                        ) : (
                          <div className="text-sm text-muted-foreground p-2">
                            {field.value || "—"}
                          </div>
                        )}
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              </div>

              <FormField
                control={form.control}
                name="chemicalCategoryComposition"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Chemical Category Composition</FormLabel>
                    <FormControl>
                      {isEditing ? (
                        <Textarea
                          {...field}
                          rows={3}
                          placeholder="Narrative detail about the chemical category composition..."
                        />
                      ) : (
                        <div className="text-sm text-muted-foreground p-2 bg-slate-50 rounded min-h-[60px]">
                          {field.value || "—"}
                        </div>
                      )}
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
            </div>

            {/* Primary Origins */}
            <div className="space-y-4">
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-semibold">Primary Origins</h3>
                {isEditing && (
                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    onClick={() => primaryOriginsFields.append({ origin: "", percentage: 0 })}
                    className="gap-2"
                  >
                    <Plus className="h-4 w-4" />
                    Add Origin
                  </Button>
                )}
              </div>

              <div className="rounded-md border">
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Origin</TableHead>
                      <TableHead className="text-right">Percentage (%)</TableHead>
                      {isEditing && <TableHead className="text-right">Actions</TableHead>}
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {primaryOriginsFields.fields.length === 0 ? (
                      <TableRow>
                        <TableCell colSpan={isEditing ? 3 : 2} className="text-center text-muted-foreground py-4">
                          No origins defined
                        </TableCell>
                      </TableRow>
                    ) : (
                      primaryOriginsFields.fields.map((field, index) => (
                        <TableRow key={field.id}>
                          <TableCell>
                            {isEditing ? (
                              <FormField
                                control={form.control}
                                name={`primaryOrigins.${index}.origin`}
                                render={({ field }) => (
                                  <FormItem>
                                    <FormControl>
                                      <Combobox
                                        options={ORIGIN_TYPES}
                                        value={field.value}
                                        onValueChange={field.onChange}
                                        placeholder="Select origin..."
                                        searchPlaceholder="Search..."
                                        emptyText="No origin found"
                                      />
                                    </FormControl>
                                    <FormMessage />
                                  </FormItem>
                                )}
                              />
                            ) : (
                              <span className="text-sm">
                                {form.getValues(`primaryOrigins.${index}.origin`) || "—"}
                              </span>
                            )}
                          </TableCell>
                          <TableCell className="text-right">
                            {isEditing ? (
                              <FormField
                                control={form.control}
                                name={`primaryOrigins.${index}.percentage`}
                                render={({ field }) => (
                                  <FormItem>
                                    <FormControl>
                                      <Input
                                        type="number"
                                        step="0.0001"
                                        min="0"
                                        max="100"
                                        {...field}
                                        onChange={(e) => field.onChange(e.target.valueAsNumber)}
                                        className="text-right"
                                      />
                                    </FormControl>
                                    <FormMessage />
                                  </FormItem>
                                )}
                              />
                            ) : (
                              <span className="text-sm font-medium">
                                {form.getValues(`primaryOrigins.${index}.percentage`)?.toFixed(4) || "0"}%
                              </span>
                            )}
                          </TableCell>
                          {isEditing && (
                            <TableCell className="text-right">
                              <Button
                                type="button"
                                variant="ghost"
                                size="icon"
                                onClick={() => primaryOriginsFields.remove(index)}
                              >
                                <Trash2 className="h-4 w-4" />
                              </Button>
                            </TableCell>
                          )}
                        </TableRow>
                      ))
                    )}
                    {primaryOriginsFields.fields.length > 0 && (
                      <TableRow className="font-semibold bg-slate-50">
                        <TableCell>Total</TableCell>
                        <TableCell className="text-right">
                          {calculateTotal(form.watch("primaryOrigins")).toFixed(4)}%
                        </TableCell>
                        {isEditing && <TableCell />}
                      </TableRow>
                    )}
                  </TableBody>
                </Table>
              </div>

              <FormField
                control={form.control}
                name="detailsOfOrigins"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Details of Origins</FormLabel>
                    <FormControl>
                      {isEditing ? (
                        <Textarea
                          {...field}
                          rows={3}
                          placeholder="Describe the nature or specifics of the listed origins..."
                        />
                      ) : (
                        <div className="text-sm text-muted-foreground p-2 bg-slate-50 rounded min-h-[60px]">
                          {field.value || "—"}
                        </div>
                      )}
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
            </div>

            {/* Manufacturing Process & Starting Compound */}
            <div className="space-y-4">
              <h3 className="text-lg font-semibold">Manufacturing Process</h3>
              <Tabs defaultValue="process" className="w-full">
                <TabsList>
                  <TabsTrigger value="process">Manufacturing Process</TabsTrigger>
                  <TabsTrigger value="starting">Starting Compound</TabsTrigger>
                </TabsList>
                <TabsContent value="process" className="mt-4">
                  <FormField
                    control={form.control}
                    name="manufacturingProcess"
                    render={({ field }) => (
                      <FormItem>
                        <FormLabel>Manufacturing Process</FormLabel>
                        <FormControl>
                          {isEditing ? (
                            <Textarea
                              {...field}
                              rows={5}
                              placeholder="Describe the production process (e.g., Cold-pressed extraction, Chemical synthesis via esterification)..."
                            />
                          ) : (
                            <div className="text-sm text-muted-foreground p-2 bg-slate-50 rounded min-h-[100px]">
                              {field.value || "—"}
                            </div>
                          )}
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                </TabsContent>
                <TabsContent value="starting" className="mt-4">
                  <FormField
                    control={form.control}
                    name="startingCompound"
                    render={({ field }) => (
                      <FormItem>
                        <FormLabel>Starting Compound</FormLabel>
                        <FormControl>
                          {isEditing ? (
                            <Textarea
                              {...field}
                              rows={5}
                              placeholder="Details of primary substance(s) used to initiate the synthesis or extraction process..."
                            />
                          ) : (
                            <div className="text-sm text-muted-foreground p-2 bg-slate-50 rounded min-h-[100px]">
                              {field.value || "—"}
                            </div>
                          )}
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                </TabsContent>
              </Tabs>
            </div>

            {/* Country of Origin Breakdown */}
            <div className="space-y-4">
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-semibold">Country of Origin Breakdown</h3>
                {isEditing && (
                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    onClick={() => countryFields.append({ country: "", percentage: 0 })}
                    className="gap-2"
                  >
                    <Plus className="h-4 w-4" />
                    Add Country
                  </Button>
                )}
              </div>

              <div className="rounded-md border">
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Country</TableHead>
                      <TableHead className="text-right">Percentage (%)</TableHead>
                      {isEditing && <TableHead className="text-right">Actions</TableHead>}
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {countryFields.fields.length === 0 ? (
                      <TableRow>
                        <TableCell colSpan={isEditing ? 3 : 2} className="text-center text-muted-foreground py-4">
                          No countries defined
                        </TableCell>
                      </TableRow>
                    ) : (
                      countryFields.fields.map((field, index) => (
                        <TableRow key={field.id}>
                          <TableCell>
                            {isEditing ? (
                              <FormField
                                control={form.control}
                                name={`countryOfOriginBreakdown.${index}.country`}
                                render={({ field }) => (
                                  <FormItem>
                                    <FormControl>
                                      <Combobox
                                        options={COUNTRIES}
                                        value={field.value}
                                        onValueChange={field.onChange}
                                        placeholder="Select country..."
                                        searchPlaceholder="Search..."
                                        emptyText="No country found"
                                      />
                                    </FormControl>
                                    <FormMessage />
                                  </FormItem>
                                )}
                              />
                            ) : (
                              <span className="text-sm">
                                {form.getValues(`countryOfOriginBreakdown.${index}.country`) || "—"}
                              </span>
                            )}
                          </TableCell>
                          <TableCell className="text-right">
                            {isEditing ? (
                              <FormField
                                control={form.control}
                                name={`countryOfOriginBreakdown.${index}.percentage`}
                                render={({ field }) => (
                                  <FormItem>
                                    <FormControl>
                                      <Input
                                        type="number"
                                        step="0.0001"
                                        min="0"
                                        max="100"
                                        {...field}
                                        onChange={(e) => field.onChange(e.target.valueAsNumber)}
                                        className="text-right"
                                      />
                                    </FormControl>
                                    <FormMessage />
                                  </FormItem>
                                )}
                              />
                            ) : (
                              <span className="text-sm font-medium">
                                {form
                                  .getValues(`countryOfOriginBreakdown.${index}.percentage`)
                                  ?.toFixed(4) || "0"}
                                %
                              </span>
                            )}
                          </TableCell>
                          {isEditing && (
                            <TableCell className="text-right">
                              <Button
                                type="button"
                                variant="ghost"
                                size="icon"
                                onClick={() => countryFields.remove(index)}
                              >
                                <Trash2 className="h-4 w-4" />
                              </Button>
                            </TableCell>
                          )}
                        </TableRow>
                      ))
                    )}
                    {countryFields.fields.length > 0 && (
                      <TableRow className="font-semibold bg-slate-50">
                        <TableCell>Total</TableCell>
                        <TableCell className="text-right">
                          {calculateTotal(form.watch("countryOfOriginBreakdown")).toFixed(4)}%
                        </TableCell>
                        {isEditing && <TableCell />}
                      </TableRow>
                    )}
                  </TableBody>
                </Table>
              </div>
            </div>

            {/* Sustainability Details */}
            <div className="space-y-4">
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-semibold">Sustainability Details</h3>
                {isEditing && (
                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    onClick={() =>
                      sustainabilityFields.append({
                        component: "",
                        certification: "",
                        certificationNumber: "",
                        geographicOrigin: "",
                      })
                    }
                    className="gap-2"
                  >
                    <Plus className="h-4 w-4" />
                    Add Detail
                  </Button>
                )}
              </div>

              <div className="rounded-md border">
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Component</TableHead>
                      <TableHead>Certification</TableHead>
                      <TableHead>Cert. Number</TableHead>
                      <TableHead>Geographic Origin</TableHead>
                      {isEditing && <TableHead className="text-right">Actions</TableHead>}
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {sustainabilityFields.fields.length === 0 ? (
                      <TableRow>
                        <TableCell colSpan={isEditing ? 5 : 4} className="text-center text-muted-foreground py-4">
                          No sustainability details defined
                        </TableCell>
                      </TableRow>
                    ) : (
                      sustainabilityFields.fields.map((field, index) => (
                        <TableRow key={field.id}>
                          <TableCell>
                            {isEditing ? (
                              <FormField
                                control={form.control}
                                name={`sustainabilityDetails.${index}.component`}
                                render={({ field }) => (
                                  <FormItem>
                                    <FormControl>
                                      <Input {...field} placeholder="e.g., Coconut" />
                                    </FormControl>
                                    <FormMessage />
                                  </FormItem>
                                )}
                              />
                            ) : (
                              <span className="text-sm">
                                {form.getValues(`sustainabilityDetails.${index}.component`) || "—"}
                              </span>
                            )}
                          </TableCell>
                          <TableCell>
                            {isEditing ? (
                              <FormField
                                control={form.control}
                                name={`sustainabilityDetails.${index}.certification`}
                                render={({ field }) => (
                                  <FormItem>
                                    <FormControl>
                                      <Input {...field} placeholder="e.g., RSPO" />
                                    </FormControl>
                                    <FormMessage />
                                  </FormItem>
                                )}
                              />
                            ) : (
                              <span className="text-sm">
                                {form.getValues(`sustainabilityDetails.${index}.certification`) || "—"}
                              </span>
                            )}
                          </TableCell>
                          <TableCell>
                            {isEditing ? (
                              <FormField
                                control={form.control}
                                name={`sustainabilityDetails.${index}.certificationNumber`}
                                render={({ field }) => (
                                  <FormItem>
                                    <FormControl>
                                      <Input {...field} placeholder="Cert. #" className="font-mono text-xs" />
                                    </FormControl>
                                    <FormMessage />
                                  </FormItem>
                                )}
                              />
                            ) : (
                              <span className="text-xs font-mono">
                                {form.getValues(`sustainabilityDetails.${index}.certificationNumber`) ||
                                  "—"}
                              </span>
                            )}
                          </TableCell>
                          <TableCell>
                            {isEditing ? (
                              <FormField
                                control={form.control}
                                name={`sustainabilityDetails.${index}.geographicOrigin`}
                                render={({ field }) => (
                                  <FormItem>
                                    <FormControl>
                                      <Combobox
                                        options={COUNTRIES}
                                        value={field.value}
                                        onValueChange={field.onChange}
                                        placeholder="Select..."
                                        searchPlaceholder="Search..."
                                        emptyText="Not found"
                                      />
                                    </FormControl>
                                    <FormMessage />
                                  </FormItem>
                                )}
                              />
                            ) : (
                              <span className="text-sm">
                                {form.getValues(`sustainabilityDetails.${index}.geographicOrigin`) || "—"}
                              </span>
                            )}
                          </TableCell>
                          {isEditing && (
                            <TableCell className="text-right">
                              <Button
                                type="button"
                                variant="ghost"
                                size="icon"
                                onClick={() => sustainabilityFields.remove(index)}
                              >
                                <Trash2 className="h-4 w-4" />
                              </Button>
                            </TableCell>
                          )}
                        </TableRow>
                      ))
                    )}
                  </TableBody>
                </Table>
              </div>
            </div>

            {/* Action Buttons */}
            {isEditing && (
              <div className="flex gap-2 pt-4">
                <Button type="submit" className="gap-2">
                  <Save className="h-4 w-4" />
                  Save Changes
                </Button>
                <Button type="button" variant="outline" onClick={handleCancel} className="gap-2">
                  <X className="h-4 w-4" />
                  Cancel
                </Button>
              </div>
            )}
          </form>
        </Form>
      </CardContent>
    </Card>
  )
}
