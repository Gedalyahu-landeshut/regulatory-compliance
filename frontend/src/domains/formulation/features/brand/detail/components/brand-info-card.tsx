"use client"

import * as React from "react"
import { Pencil } from "lucide-react"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import { Textarea } from "@/shared/ui/textarea"
import { Badge } from "@/shared/ui/badge"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { getActiveBrandTypes, searchCompanies, type CompanyOption } from "@/domains/formulation/features/brand/api/brand"
import { MultiCombobox, type MultiComboboxOption } from "@/shared/ui/multi-combobox"
import type { BrandResponse, BrandTypeRef, UpdateBrandRequest } from "@/domains/formulation/features/brand/types"

interface BrandInfoCardProps {
  brand: BrandResponse
  onSave: (data: UpdateBrandRequest) => Promise<void>
}

interface EditValues {
  name: string
  brandTypeId: string
  brandCode: string
  companyIds: string[]
  addressStreet: string
  addressCity: string
  addressPostcode: string
  addressCountry: string
  comment: string
}

const FieldRow = ({ label, children }: { label: string; children: React.ReactNode }) => (
  <div className="mb-3 last:mb-0">
    <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block mb-0.5">
      {label}
    </span>
    <div className="text-sm text-slate-900">{children}</div>
  </div>
)

const EmptyValue = () => <span className="text-slate-400 italic">—</span>

function formatAddress(brand: BrandResponse): string | null {
  const parts = [
    brand.addressStreet,
    brand.addressCity,
    brand.addressPostcode,
    brand.addressCountry,
  ].filter(Boolean)
  return parts.length > 0 ? parts.join(", ") : null
}

export function BrandInfoCard({ brand, onSave }: BrandInfoCardProps) {
  const [isEditing, setIsEditing] = React.useState(false)
  const [isSaving, setIsSaving] = React.useState(false)
  const [brandTypes, setBrandTypes] = React.useState<BrandTypeRef[]>([])
  const [companyOptions, setCompanyOptions] = React.useState<MultiComboboxOption[]>([])
  const [values, setValues] = React.useState<EditValues>({
    name: brand.name,
    brandTypeId: brand.brandType.id,
    brandCode: brand.brandCode ?? "",
    companyIds: brand.companies.map((c) => c.id),
    addressStreet: brand.addressStreet ?? "",
    addressCity: brand.addressCity ?? "",
    addressPostcode: brand.addressPostcode ?? "",
    addressCountry: brand.addressCountry ?? "",
    comment: brand.comment ?? "",
  })

  React.useEffect(() => {
    getActiveBrandTypes().then(setBrandTypes).catch(() => {})
  }, [])

  // Pre-populate company options with already-linked companies so their labels show immediately
  React.useEffect(() => {
    if (brand.companies.length > 0) {
      setCompanyOptions(brand.companies.map((c) => ({ value: c.id, label: c.name })))
    }
  }, [brand.companies])

  React.useEffect(() => {
    setValues({
      name: brand.name,
      brandTypeId: brand.brandType.id,
      brandCode: brand.brandCode ?? "",
      companyIds: brand.companies.map((c) => c.id),
      addressStreet: brand.addressStreet ?? "",
      addressCity: brand.addressCity ?? "",
      addressPostcode: brand.addressPostcode ?? "",
      addressCountry: brand.addressCountry ?? "",
      comment: brand.comment ?? "",
    })
  }, [brand])

  const handleCompanySearch = React.useCallback((query: string) => {
    if (!query.trim()) {
      // Reset to only the currently selected companies so stale results don't linger
      setCompanyOptions(brand.companies.map((c) => ({ value: c.id, label: c.name })))
      return
    }
    const timer = setTimeout(() => {
      searchCompanies(query)
        .then((results: CompanyOption[]) => {
          setCompanyOptions((prev) => {
            // Keep selected options so their badges don't disappear, merge in new results
            const merged = new Map(prev.filter((o) => values.companyIds.includes(o.value)).map((o) => [o.value, o]))
            results.forEach((r) => merged.set(r.id, { value: r.id, label: r.name }))
            return Array.from(merged.values())
          })
        })
        .catch(() => {})
    }, 300)
    return () => clearTimeout(timer)
  }, [brand.companies, values.companyIds])

  const handleSave = async () => {
    if (!values.name.trim()) return
    setIsSaving(true)
    try {
      await onSave({
        name: values.name.trim(),
        brandTypeId: values.brandTypeId || null,
        brandCode: values.brandCode.trim() || null,
        companyIds: values.companyIds,
        addressStreet: values.addressStreet.trim() || null,
        addressCity: values.addressCity.trim() || null,
        addressPostcode: values.addressPostcode.trim() || null,
        addressCountry: values.addressCountry.trim() || null,
        comment: values.comment.trim() || null,
      })
      setIsEditing(false)
    } catch {
      // error handled by hook toast
    } finally {
      setIsSaving(false)
    }
  }

  const handleCancel = () => {
    setValues({
      name: brand.name,
      brandTypeId: brand.brandType.id,
      brandCode: brand.brandCode ?? "",
      companyIds: brand.companies.map((c) => c.id),
      addressStreet: brand.addressStreet ?? "",
      addressCity: brand.addressCity ?? "",
      addressPostcode: brand.addressPostcode ?? "",
      addressCountry: brand.addressCountry ?? "",
      comment: brand.comment ?? "",
    })
    setIsEditing(false)
  }

  const address = formatAddress(brand)

  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between py-3 px-4">
        <CardTitle className="text-sm font-semibold">Brand Information</CardTitle>
        {!isEditing ? (
          <Button variant="outline" size="sm" onClick={() => setIsEditing(true)} className="gap-1.5">
            <Pencil className="h-3.5 w-3.5" />
            Edit
          </Button>
        ) : (
          <div className="flex gap-2">
            <Button variant="outline" size="sm" onClick={handleCancel} disabled={isSaving}>
              Cancel
            </Button>
            <Button size="sm" onClick={handleSave} disabled={isSaving}>
              {isSaving ? "Saving…" : "Save"}
            </Button>
          </div>
        )}
      </CardHeader>
      <CardContent className="px-4 pb-4">
        {!isEditing ? (
          <div>
            <FieldRow label="Brand Name">{brand.name}</FieldRow>
            <FieldRow label="Type">
              <Badge variant="outline">{brand.brandType.name}</Badge>
            </FieldRow>
            <FieldRow label="Brand Code">
              {brand.brandCode ? (
                <span className="font-mono">{brand.brandCode}</span>
              ) : (
                <EmptyValue />
              )}
            </FieldRow>
            <FieldRow label="Linked Companies">
              {brand.companies.length > 0 ? (
                <span className="text-blue-600 font-medium">
                  {brand.companies.map((c) => c.name).join(", ")}
                </span>
              ) : (
                <EmptyValue />
              )}
            </FieldRow>
            <FieldRow label="Address">
              {address ? (
                <span className="whitespace-pre-line">{address}</span>
              ) : (
                <EmptyValue />
              )}
            </FieldRow>
            <FieldRow label="Comment">
              {brand.comment ? (
                <span className="text-slate-600 italic">{brand.comment}</span>
              ) : (
                <EmptyValue />
              )}
            </FieldRow>
          </div>
        ) : (
          <div className="space-y-3">
            <div className="space-y-1">
              <Label className="text-xs">Brand Name <span className="text-destructive">*</span></Label>
              <Input
                value={values.name}
                onChange={(e) => setValues((p) => ({ ...p, name: e.target.value }))}
              />
            </div>
            <div className="space-y-1">
              <Label className="text-xs">Type</Label>
              <Select
                value={values.brandTypeId}
                onValueChange={(v) => setValues((p) => ({ ...p, brandTypeId: v }))}
              >
                <SelectTrigger className="h-8">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {brandTypes.map((t) => (
                    <SelectItem key={t.id} value={t.id}>{t.name}</SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-1">
              <Label className="text-xs">Brand Code</Label>
              <Input
                value={values.brandCode}
                onChange={(e) => setValues((p) => ({ ...p, brandCode: e.target.value }))}
                placeholder="e.g. LOR-PAR"
                className="h-8"
              />
            </div>
            <div className="space-y-1">
              <Label className="text-xs">Linked Companies</Label>
              <MultiCombobox
                options={companyOptions}
                value={values.companyIds}
                onValueChange={(ids) => setValues((p) => ({ ...p, companyIds: ids }))}
                placeholder="Search companies…"
                searchPlaceholder="Type to search…"
                emptyText="No companies found"
                onSearchChange={handleCompanySearch}
              />
            </div>
            <div className="space-y-1">
              <Label className="text-xs">Street</Label>
              <Input
                value={values.addressStreet}
                onChange={(e) => setValues((p) => ({ ...p, addressStreet: e.target.value }))}
                placeholder="e.g. 14 Rue Royale"
                className="h-8"
              />
            </div>
            <div className="grid grid-cols-2 gap-3">
              <div className="space-y-1">
                <Label className="text-xs">City</Label>
                <Input
                  value={values.addressCity}
                  onChange={(e) => setValues((p) => ({ ...p, addressCity: e.target.value }))}
                  placeholder="Paris"
                  className="h-8"
                />
              </div>
              <div className="space-y-1">
                <Label className="text-xs">Postcode</Label>
                <Input
                  value={values.addressPostcode}
                  onChange={(e) => setValues((p) => ({ ...p, addressPostcode: e.target.value }))}
                  placeholder="75008"
                  className="h-8"
                />
              </div>
            </div>
            <div className="space-y-1">
              <Label className="text-xs">Country</Label>
              <Input
                value={values.addressCountry}
                onChange={(e) => setValues((p) => ({ ...p, addressCountry: e.target.value }))}
                placeholder="France"
                className="h-8"
              />
            </div>
            <div className="space-y-1">
              <Label className="text-xs">Comment</Label>
              <Textarea
                value={values.comment}
                onChange={(e) => setValues((p) => ({ ...p, comment: e.target.value }))}
                placeholder="Optional notes…"
                className="min-h-[60px] resize-none text-sm"
              />
            </div>
          </div>
        )}
      </CardContent>
    </Card>
  )
}
