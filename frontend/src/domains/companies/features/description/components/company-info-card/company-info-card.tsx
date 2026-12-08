"use client"

import * as React from "react"
import { toast } from "sonner"
import type {
  CompaniesResponse,
  UpdateCompaniesRequest,
} from "@/domains/companies/types"
import { updateCompanies, getCompaniesEntries } from "@/domains/companies/api/companies"
import { CompanyInfoForm } from "./company-info-form"

interface CompanyInfoCardProps {
  company: CompaniesResponse
  onUpdate: () => Promise<void>
}

export function CompanyInfoCard({ company, onUpdate }: CompanyInfoCardProps) {
  const [isEditing, setIsEditing] = React.useState(false)
  const [isSaving, setIsSaving] = React.useState(false)
  const [allCompanies, setAllCompanies] = React.useState<CompaniesResponse[]>([])

  // Fetch all companies for parent selector (only when editing)
  React.useEffect(() => {
    if (isEditing && allCompanies.length === 0) {
      getCompaniesEntries(undefined, 0, 200).then((res) => {
        setAllCompanies(res.content)
      }).catch(() => {
        // Silently fail - selector just won't have options
      })
    }
  }, [isEditing, allCompanies.length])

  const handleSave = async (data: UpdateCompaniesRequest) => {
    setIsSaving(true)
    try {
      await updateCompanies(company.id, data)
      toast.success("Company updated successfully")
      setIsEditing(false)
      await onUpdate()
    } catch {
      toast.error("Failed to update company")
    } finally {
      setIsSaving(false)
    }
  }

  const handleCancel = () => {
    setIsEditing(false)
  }

  return (
    <CompanyInfoForm
      company={company}
      isEditing={isEditing}
      isSaving={isSaving}
      allCompanies={allCompanies}
      onEdit={() => setIsEditing(true)}
      onSave={handleSave}
      onCancel={handleCancel}
    />
  )
}
