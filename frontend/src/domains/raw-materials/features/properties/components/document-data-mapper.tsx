"use client"

import React, { useState } from "react"
import { FileText, Link as LinkIcon, Check, X, ExternalLink, MapPin } from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/shared/ui/dialog"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Separator } from "@/shared/ui/separator"
import { ScrollArea } from "@/shared/ui/scroll-area"
import type { RawMaterialDocument } from "@/shared/types"
import { toast } from "sonner"

interface DocumentDataMapperProps {
  rawMaterialId: string
  documents: RawMaterialDocument[]
  onDataMapped?: (fieldName: string, value: string, sourceDocument: string) => void
}

interface FieldMapping {
  fieldName: string
  fieldLabel: string
  value: string
  sourceDocument?: string
  sourcePage?: number
  sourceSection?: string
  mappedAt?: string
  confidence?: number
}

/**
 * Document Data Mapper
 * Killing Feature #2: Interactive PDF mapping tool for data extraction
 * - Split-screen view: PDF on left, form fields on right
 * - Click-to-map functionality from PDF to fields
 * - Store source document linkage for traceability
 * - Goal: 10x faster data entry with 100% traceability
 */
export function DocumentDataMapper({
  rawMaterialId,
  documents,
  onDataMapped,
}: DocumentDataMapperProps) {
  const [isMapperOpen, setIsMapperOpen] = useState(false)
  const [selectedDocument, setSelectedDocument] = useState<RawMaterialDocument | null>(null)
  const [selectedField, setSelectedField] = useState<string | null>(null)
  const [mappings, setMappings] = useState<FieldMapping[]>([])
  const [selectedText, setSelectedText] = useState<string>("")

  // Available documents for mapping (preferably PDFs with data)
  const mappableDocuments = documents.filter(
    (doc) =>
      doc.documentCore.mimeType === "application/pdf" &&
      (doc.documentType.name === "Certificate of Analysis" ||
        doc.documentType.name === "Technical Data Sheet" ||
        doc.documentType.name === "Specification Sheet" ||
        doc.documentType.name === "Safety Data Sheet (SDS)")
  )

  // Fields that can be mapped from documents
  const mappableFields = [
    // Nature & Origins
    { name: "primaryOrigin", label: "Primary Origin", section: "Nature & Origins" },
    { name: "plantPart", label: "Plant Part", section: "Nature & Origins" },
    { name: "cultivatedVariety", label: "Cultivated Variety", section: "Nature & Origins" },
    { name: "isOrganic", label: "Organic Certification", section: "Nature & Origins" },
    { name: "isFairTrade", label: "Fair Trade", section: "Nature & Origins" },

    // Specifications
    { name: "appearance", label: "Appearance", section: "Specifications" },
    { name: "color", label: "Color", section: "Specifications" },
    { name: "odor", label: "Odor", section: "Specifications" },
    { name: "phValue", label: "pH Value", section: "Specifications" },
    { name: "density", label: "Density", section: "Specifications" },
    { name: "viscosity", label: "Viscosity", section: "Specifications" },
    { name: "refractiveIndex", label: "Refractive Index", section: "Specifications" },
    { name: "acidValue", label: "Acid Value", section: "Specifications" },
    { name: "saponificationValue", label: "Saponification Value", section: "Specifications" },

    // Conditions of Use
    { name: "shelfLifeMonths", label: "Shelf Life (months)", section: "Conditions of Use" },
    { name: "storageConditions", label: "Storage Conditions", section: "Conditions of Use" },
    { name: "usagePercentageMin", label: "Min Usage %", section: "Conditions of Use" },
    { name: "usagePercentageMax", label: "Max Usage %", section: "Conditions of Use" },
  ]

  const handleSelectDocument = (documentId: string) => {
    const doc = mappableDocuments.find((d) => d.id === documentId)
    setSelectedDocument(doc || null)
  }

  const handleFieldSelect = (fieldName: string) => {
    setSelectedField(fieldName)
    toast.info("Field selected", {
      description: "Now select text from the PDF to map to this field",
    })
  }

  const handleTextSelection = (text: string) => {
    setSelectedText(text)
    if (selectedField && selectedDocument) {
      // Create or update mapping
      const existingIndex = mappings.findIndex((m) => m.fieldName === selectedField)
      const newMapping: FieldMapping = {
        fieldName: selectedField,
        fieldLabel: mappableFields.find((f) => f.name === selectedField)?.label || selectedField,
        value: text,
        sourceDocument: selectedDocument.documentCore.fileName,
        sourcePage: 1, // In production, detect actual page
        sourceSection: "Auto-detected",
        mappedAt: new Date().toISOString(),
        confidence: 0.95, // In production, use OCR/AI confidence
      }

      if (existingIndex >= 0) {
        const newMappings = [...mappings]
        newMappings[existingIndex] = newMapping
        setMappings(newMappings)
      } else {
        setMappings([...mappings, newMapping])
      }

      if (onDataMapped) {
        onDataMapped(selectedField, text, selectedDocument.documentCore.fileName)
      }

      toast.success("Data mapped successfully", {
        description: `${newMapping.fieldLabel} = "${text.substring(0, 50)}${text.length > 50 ? "..." : ""}"`,
      })

      setSelectedField(null)
      setSelectedText("")
    }
  }

  const handleRemoveMapping = (fieldName: string) => {
    setMappings(mappings.filter((m) => m.fieldName !== fieldName))
    toast.success("Mapping removed")
  }

  const handleApplyMappings = () => {
    // In production, this would update the form fields with mapped values
    console.log("Applying mappings:", mappings)
    toast.success("Mappings applied", {
      description: `${mappings.length} fields updated from document data`,
    })
    setIsMapperOpen(false)
  }

  if (mappableDocuments.length === 0) {
    return (
      <Alert className="bg-blue-50 border-blue-200">
        <FileText className="h-4 w-4 text-blue-600" />
        <AlertDescription className="text-blue-800 text-sm ml-2">
          Upload a Certificate of Analysis, Technical Data Sheet, or Specification Sheet to enable
          document data mapping.
        </AlertDescription>
      </Alert>
    )
  }

  return (
    <Dialog open={isMapperOpen} onOpenChange={setIsMapperOpen}>
      <DialogTrigger asChild>
        <Button variant="outline" className="w-full">
          <LinkIcon className="h-4 w-4 mr-2" />
          Map Data from Documents
          <Badge variant="secondary" className="ml-2">
            {mappings.length} mapped
          </Badge>
        </Button>
      </DialogTrigger>
      <DialogContent style={{ maxWidth: '148rem' }} className="!max-w-[75vw] h-[90vh] flex flex-col">
        <DialogHeader className="flex-shrink-0">
          <DialogTitle className="flex items-center gap-2">
            <LinkIcon className="h-5 w-5" />
            Document Data Mapper
          </DialogTitle>
          <DialogDescription>
            Select a document and field, then click on text in the PDF to map data with full
            traceability
          </DialogDescription>
        </DialogHeader>

        <div className="flex flex-col flex-1 gap-4 mt-4 min-h-0">
          {/* Controls */}
          <div className="flex gap-4 flex-shrink-0">
            <div className="flex-1">
              <label className="text-sm font-medium text-slate-700 mb-2 block">
                Source Document
              </label>
              <Select value={selectedDocument?.id} onValueChange={handleSelectDocument}>
                <SelectTrigger>
                  <SelectValue placeholder="Select a document..." />
                </SelectTrigger>
                <SelectContent>
                  {mappableDocuments.map((doc) => (
                    <SelectItem key={doc.id} value={doc.id}>
                      {doc.documentType.name} - {doc.documentCore.fileName}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            {selectedDocument && (
              <div className="flex items-end">
                <Badge variant="outline" className="bg-green-50 text-green-800 border-green-200">
                  <Check className="h-3 w-3 mr-1" />
                  Document loaded
                </Badge>
              </div>
            )}
          </div>

          {/* Split View */}
          <div className="flex-1 grid grid-cols-2 gap-4 min-h-0 overflow-hidden">
            {/* Left: PDF Preview */}
            <Card className="flex flex-col min-h-0">
              <CardHeader className="pb-3 flex-shrink-0">
                <CardTitle className="text-base">Document Preview</CardTitle>
                <CardDescription>
                  Select text to map to the selected field. In production, this would be an
                  interactive PDF viewer.
                </CardDescription>
              </CardHeader>
              <CardContent className="flex-1 min-h-0 overflow-hidden">
                <ScrollArea className="h-full">
                  {selectedDocument ? (
                    <div className="space-y-4">
                      <DocumentPreview
                        document={selectedDocument}
                        onTextSelect={handleTextSelection}
                      />
                    </div>
                  ) : (
                    <div className="flex items-center justify-center h-full text-slate-500">
                      Select a document to begin mapping
                    </div>
                  )}
                </ScrollArea>
              </CardContent>
            </Card>

            {/* Right: Field Mappings */}
            <Card className="flex flex-col min-h-0">
              <CardHeader className="pb-3 flex-shrink-0">
                <CardTitle className="text-base">Field Mappings</CardTitle>
                <CardDescription>
                  {selectedField
                    ? "Now select text from the document to map"
                    : "Click a field to start mapping"}
                </CardDescription>
              </CardHeader>
              <CardContent className="flex-1 min-h-0 overflow-hidden">
                <ScrollArea className="h-full">
                  <div className="space-y-3">
                    {mappableFields.map((field) => {
                      const mapping = mappings.find((m) => m.fieldName === field.name)
                      const isSelected = selectedField === field.name

                      return (
                        <div
                          key={field.name}
                          className={`rounded-lg border p-3 cursor-pointer transition-all ${
                            isSelected
                              ? "border-blue-500 bg-blue-50"
                              : mapping
                                ? "border-green-200 bg-green-50"
                                : "border-slate-200 hover:border-slate-300 bg-white"
                          }`}
                          onClick={() => handleFieldSelect(field.name)}
                        >
                          <div className="flex items-start justify-between gap-2">
                            <div className="flex-1 min-w-0">
                              <div className="flex items-center gap-2 mb-1">
                                <span className="font-medium text-slate-900 text-sm">
                                  {field.label}
                                </span>
                                {mapping && (
                                  <Badge
                                    variant="outline"
                                    className="bg-green-100 text-green-800 border-green-200 text-xs"
                                  >
                                    <Check className="h-3 w-3 mr-1" />
                                    Mapped
                                  </Badge>
                                )}
                                {isSelected && (
                                  <Badge
                                    variant="outline"
                                    className="bg-blue-100 text-blue-800 border-blue-200 text-xs"
                                  >
                                    <MapPin className="h-3 w-3 mr-1" />
                                    Active
                                  </Badge>
                                )}
                              </div>
                              <div className="text-xs text-slate-600 mb-2">{field.section}</div>
                              {mapping && (
                                <div className="space-y-1">
                                  <div className="text-sm text-slate-900 font-mono bg-white border border-slate-200 rounded px-2 py-1">
                                    {mapping.value}
                                  </div>
                                  <div className="text-xs text-slate-600 flex items-center gap-2">
                                    <FileText className="h-3 w-3" />
                                    {mapping.sourceDocument} (Page {mapping.sourcePage})
                                    {mapping.confidence && (
                                      <span className="text-green-600">
                                        • {Math.round(mapping.confidence * 100)}% confidence
                                      </span>
                                    )}
                                  </div>
                                </div>
                              )}
                            </div>
                            {mapping && (
                              <Button
                                variant="ghost"
                                size="sm"
                                onClick={(e) => {
                                  e.stopPropagation()
                                  handleRemoveMapping(field.name)
                                }}
                                className="h-6 w-6 p-0"
                              >
                                <X className="h-3 w-3" />
                              </Button>
                            )}
                          </div>
                        </div>
                      )
                    })}
                  </div>
                </ScrollArea>
              </CardContent>
            </Card>
          </div>

          {/* Actions */}
          <div className="flex items-center justify-between pt-4 border-t border-slate-200 flex-shrink-0">
            <div className="text-sm text-slate-600">
              {mappings.length} fields mapped with traceability
            </div>
            <div className="flex gap-2">
              <Button variant="outline" onClick={() => setIsMapperOpen(false)}>
                Cancel
              </Button>
              <Button onClick={handleApplyMappings} disabled={mappings.length === 0}>
                Apply Mappings ({mappings.length})
              </Button>
            </div>
          </div>
        </div>
      </DialogContent>
    </Dialog>
  )
}

/**
 * Simplified Document Preview Component
 * In production, this would be replaced with a full-featured PDF viewer
 * with text selection, page navigation, zoom, etc.
 */
function DocumentPreview({
  document,
  onTextSelect,
}: {
  document: RawMaterialDocument
  onTextSelect: (text: string) => void
}) {
  // Mock document content - in production, this would be actual PDF rendering
  const mockContent = {
    "Certificate of Analysis": `
      CERTIFICATE OF ANALYSIS

      Product: Argan Oil (Organic)
      Batch Number: AO-2024-001

      ORIGIN & SOURCE:
      Primary Origin: Morocco
      Plant Part: Kernel (seed)
      Cultivated Variety: Argania spinosa
      Organic Certification: USDA Organic, Ecocert
      Fair Trade: Fair Trade Certified

      PHYSICAL PROPERTIES:
      Appearance: Clear liquid
      Color: Golden yellow
      Odor: Characteristic nutty
      pH Value: 5.5 - 6.5
      Density (20°C): 0.910 - 0.920 g/mL
      Viscosity (20°C): 65 - 75 cP
      Refractive Index (20°C): 1.460 - 1.472

      CHEMICAL PROPERTIES:
      Acid Value: < 2.0 mg KOH/g
      Saponification Value: 188 - 196 mg KOH/g
      Peroxide Value: < 10 meq O2/kg

      STORAGE CONDITIONS:
      Store in a cool, dry place away from direct sunlight
      Storage Conditions: Keep tightly closed at 15-25°C
      Shelf Life: 24 months from manufacturing date

      RECOMMENDED USAGE:
      Skin Care: 2% - 100%
      Hair Care: 5% - 100%
    `,
    "Technical Data Sheet": `
      TECHNICAL DATA SHEET

      Product: Hyaluronic Acid Powder
      Grade: Cosmetic Grade

      ORIGIN & SOURCE:
      Primary Origin: Japan
      Plant Part: Fermentation derived
      Organic Certification: Not applicable (synthetic)
      Fair Trade: Not applicable

      SPECIFICATIONS:
      Appearance: White to off-white powder
      Color: White
      Odor: Odorless to slight characteristic
      Molecular Weight: 800 - 1,200 kDa
      pH (1% solution): 6.0 - 7.5
      Loss on Drying: ≤ 10%
      Heavy Metals: ≤ 20 ppm
      Density: 0.8 - 1.0 g/cm³

      RECOMMENDED USAGE:
      Skin Care: 0.05% - 2.0%
      Hair Care: 0.1% - 1.0%

      STORAGE:
      Storage Conditions: Store in cool, dry place at 2-8°C
      Humidity: < 60% RH
      Shelf Life: 36 months
    `,
    "Specification Sheet": `
      SPECIFICATION SHEET

      Product: Lavender Essential Oil
      Botanical Name: Lavandula angustifolia

      ORIGIN & SOURCE:
      Primary Origin: France (Provence)
      Plant Part: Flowering tops
      Cultivated Variety: Lavandula angustifolia 'Maillette'
      Organic Certification: USDA Organic Certified
      Fair Trade: Fair Trade Certified

      PHYSICAL PROPERTIES:
      Appearance: Clear to pale yellow liquid
      Color: Pale yellow
      Odor: Fresh, floral, herbaceous
      pH Value: Not applicable (essential oil)
      Density (20°C): 0.878 - 0.892 g/mL
      Viscosity (20°C): 8 - 12 cP
      Refractive Index (20°C): 1.458 - 1.464

      CHEMICAL COMPOSITION:
      Linalool: 25 - 38%
      Linalyl Acetate: 25 - 45%
      Acid Value: < 1.0 mg KOH/g

      STORAGE & USAGE:
      Storage Conditions: Store in tightly closed containers, cool and dry
      Shelf Life: 24 months
      Recommended Usage: 0.5% - 3.0% in cosmetic formulations
    `,
  }

  const content =
    mockContent[document.documentType.name as keyof typeof mockContent] || "Document content loading..."

  const handleTextSelection = () => {
    const selection = window.getSelection()
    const selectedText = selection?.toString().trim()
    if (selectedText) {
      onTextSelect(selectedText)
      selection?.removeAllRanges()
    }
  }

  return (
    <div
      className="border border-slate-200 rounded-lg p-6 bg-white font-mono text-sm whitespace-pre-wrap select-text cursor-text"
      onMouseUp={handleTextSelection}
    >
      {content}
    </div>
  )
}
