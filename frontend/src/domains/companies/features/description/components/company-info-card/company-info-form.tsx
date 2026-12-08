"use client"

import * as React from "react"
import type {
  CompaniesResponse,
  CompanyType,
  UpdateCompaniesRequest,
} from "@/domains/companies/types"
import { COMPANY_TYPES } from "@/domains/companies/types"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import { Textarea } from "@/shared/ui/textarea"
import { Checkbox } from "@/shared/ui/checkbox"
import { RadioGroup, RadioGroupItem } from "@/shared/ui/radio-group"
import { Badge } from "@/shared/ui/badge"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"
import { Pencil, Save, X } from "lucide-react"

interface CompanyInfoFormProps {
  company: CompaniesResponse
  isEditing: boolean
  isSaving: boolean
  allCompanies: CompaniesResponse[]
  onEdit: () => void
  onSave: (data: UpdateCompaniesRequest) => Promise<void>
  onCancel: () => void
}

interface FormState {
  name: string
  web: string
  totalRevenue: string
  worldwideWorkforce: string
  companyCode: string
  isSubsidiary: boolean
  subsidiaryOfId: string
  companyTypes: CompanyType[]
  comment: string
}

export function CompanyInfoForm({
  company,
  isEditing,
  isSaving,
  allCompanies,
  onEdit,
  onSave,
  onCancel,
}: CompanyInfoFormProps) {
  const [form, setForm] = React.useState<FormState>(toFormState(company))

  // Reset form when company changes or editing starts
  React.useEffect(() => {
    setForm(toFormState(company))
  }, [company, isEditing])

  const parentOptions = React.useMemo(
    () => allCompanies.filter((c) => c.id !== company.id && !c.isSubsidiary),
    [allCompanies, company.id]
  )

  const handleSave = () => {
    const data: UpdateCompaniesRequest = {
      name: form.name.trim(),
      web: form.web.trim() || null,
      totalRevenue: form.totalRevenue.trim() || null,
      worldwideWorkforce: form.worldwideWorkforce.trim() || null,
      companyCode: form.companyCode.trim() || null,
      isSubsidiary: form.isSubsidiary,
      subsidiaryOfId: form.isSubsidiary ? form.subsidiaryOfId || null : null,
      companyTypes: form.companyTypes,
      comment: form.comment.trim() || null,
    }
    onSave(data)
  }

  const handleTypeToggle = (type: CompanyType, checked: boolean) => {
    setForm((prev) => ({
      ...prev,
      companyTypes: checked
        ? [...prev.companyTypes, type]
        : prev.companyTypes.filter((t) => t !== type),
    }))
  }

  // ─── Read Mode ───────────────────────────────────────────

  if (!isEditing) {
    return (
      <Card className="border-slate-200 bg-white shadow-sm">
        <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-4">
          <CardTitle className="text-lg font-semibold">Company Information</CardTitle>
          <div className="flex items-center gap-2">
            <AuditInfoPopover
              createdAt={company.createdDate}
              createdBy={company.createdBy}
              modifiedAt={company.modifiedDate}
              modifiedBy={company.modifiedBy}
            />
            <Button variant="outline" size="sm" onClick={onEdit} className="gap-1.5">
              <Pencil className="h-3.5 w-3.5" />
              Edit
            </Button>
          </div>
        </CardHeader>
        <CardContent>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-x-8 gap-y-4">
            <ReadField label="Name" value={company.name} />
            <ReadField label="Company Code" value={company.companyCode} />
            <ReadField label="Web" value={company.web} />
            <ReadField label="Total Revenue" value={company.totalRevenue} />
            <ReadField label="Worldwide Workforce" value={company.worldwideWorkforce} />
            <ReadField
              label="Structure"
              value={
                company.isSubsidiary
                  ? `Subsidiary of ${company.subsidiaryOfName || "Unknown"}`
                  : "Independent"
              }
            />
            <div className="md:col-span-2">
              <p className="text-xs font-medium text-muted-foreground mb-1">
                Company Types
              </p>
              {company.companyTypes.length > 0 ? (
                <div className="flex flex-wrap gap-1.5">
                  {company.companyTypes.map((t) => (
                    <Badge key={t} variant="secondary" className="text-xs">
                      {t}
                    </Badge>
                  ))}
                </div>
              ) : (
                <p className="text-sm text-slate-500">—</p>
              )}
            </div>
            {company.comment && (
              <div className="md:col-span-2">
                <ReadField label="Comment" value={company.comment} />
              </div>
            )}
          </div>
        </CardContent>
      </Card>
    )
  }

  // ─── Edit Mode ───────────────────────────────────────────

  return (
    <Card className="border-slate-200 bg-white shadow-sm">
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-4">
        <CardTitle className="text-lg font-semibold">Company Information</CardTitle>
        <div className="flex items-center gap-2">
          <Button
            variant="outline"
            size="sm"
            onClick={onCancel}
            disabled={isSaving}
            className="gap-1.5"
          >
            <X className="h-3.5 w-3.5" />
            Cancel
          </Button>
          <Button
            size="sm"
            onClick={handleSave}
            disabled={isSaving || !form.name.trim()}
            className="gap-1.5"
          >
            <Save className="h-3.5 w-3.5" />
            {isSaving ? "Saving..." : "Save"}
          </Button>
        </div>
      </CardHeader>
      <CardContent>
        <div className="space-y-4">
          {/* Name + Code */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="edit-name">
                Name <span className="text-destructive">*</span>
              </Label>
              <Input
                id="edit-name"
                value={form.name}
                onChange={(e) =>
                  setForm((prev) => ({ ...prev, name: e.target.value }))
                }
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="edit-code">Company Code</Label>
              <Input
                id="edit-code"
                value={form.companyCode}
                onChange={(e) =>
                  setForm((prev) => ({ ...prev, companyCode: e.target.value }))
                }
              />
            </div>
          </div>

          {/* Web + Revenue */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="edit-web">Web</Label>
              <Input
                id="edit-web"
                value={form.web}
                onChange={(e) =>
                  setForm((prev) => ({ ...prev, web: e.target.value }))
                }
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="edit-revenue">Total Revenue</Label>
              <Input
                id="edit-revenue"
                value={form.totalRevenue}
                onChange={(e) =>
                  setForm((prev) => ({ ...prev, totalRevenue: e.target.value }))
                }
              />
            </div>
          </div>

          {/* Workforce */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="edit-workforce">Worldwide Workforce</Label>
              <Input
                id="edit-workforce"
                value={form.worldwideWorkforce}
                onChange={(e) =>
                  setForm((prev) => ({
                    ...prev,
                    worldwideWorkforce: e.target.value,
                  }))
                }
              />
            </div>
          </div>

          {/* Subsidiary */}
          <div className="space-y-3">
            <Label>Company Structure</Label>
            <RadioGroup
              value={form.isSubsidiary ? "subsidiary" : "independent"}
              onValueChange={(val) => {
                const isSub = val === "subsidiary"
                setForm((prev) => ({
                  ...prev,
                  isSubsidiary: isSub,
                  subsidiaryOfId: isSub ? prev.subsidiaryOfId : "",
                }))
              }}
              className="flex gap-4"
            >
              <div className="flex items-center space-x-2">
                <RadioGroupItem value="independent" id="edit-independent" />
                <Label htmlFor="edit-independent" className="font-normal cursor-pointer">
                  Independent
                </Label>
              </div>
              <div className="flex items-center space-x-2">
                <RadioGroupItem value="subsidiary" id="edit-subsidiary" />
                <Label htmlFor="edit-subsidiary" className="font-normal cursor-pointer">
                  Subsidiary
                </Label>
              </div>
            </RadioGroup>
            {form.isSubsidiary && (
              <Select
                value={form.subsidiaryOfId}
                onValueChange={(val) =>
                  setForm((prev) => ({ ...prev, subsidiaryOfId: val }))
                }
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select parent company" />
                </SelectTrigger>
                <SelectContent>
                  {parentOptions.map((c) => (
                    <SelectItem key={c.id} value={c.id}>
                      {c.name}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            )}
          </div>

          {/* Company Types */}
          <div className="space-y-3">
            <Label>Company Types</Label>
            <div className="flex flex-wrap gap-4">
              {COMPANY_TYPES.map((type) => (
                <div key={type} className="flex items-center space-x-2">
                  <Checkbox
                    id={`edit-type-${type}`}
                    checked={form.companyTypes.includes(type)}
                    onCheckedChange={(checked) =>
                      handleTypeToggle(type, checked === true)
                    }
                  />
                  <Label
                    htmlFor={`edit-type-${type}`}
                    className="font-normal cursor-pointer text-sm"
                  >
                    {type}
                  </Label>
                </div>
              ))}
            </div>
          </div>

          {/* Comment */}
          <div className="space-y-2">
            <Label htmlFor="edit-comment">Comment</Label>
            <Textarea
              id="edit-comment"
              value={form.comment}
              onChange={(e) =>
                setForm((prev) => ({ ...prev, comment: e.target.value }))
              }
              className="min-h-[80px]"
            />
          </div>
        </div>
      </CardContent>
    </Card>
  )
}

// ─── Helpers ─────────────────────────────────────────────

function ReadField({ label, value }: { label: string; value?: string | null }) {
  return (
    <div>
      <p className="text-xs font-medium text-muted-foreground mb-1">{label}</p>
      <p className="text-sm text-slate-900">{value || "—"}</p>
    </div>
  )
}

function toFormState(company: CompaniesResponse): FormState {
  return {
    name: company.name,
    web: company.web || "",
    totalRevenue: company.totalRevenue || "",
    worldwideWorkforce: company.worldwideWorkforce || "",
    companyCode: company.companyCode || "",
    isSubsidiary: company.isSubsidiary,
    subsidiaryOfId: company.subsidiaryOfId || "",
    companyTypes: [...company.companyTypes],
    comment: company.comment || "",
  }
}
