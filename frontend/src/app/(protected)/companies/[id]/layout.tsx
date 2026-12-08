"use client"

import { useParams, usePathname, useRouter } from "next/navigation"
import { ArrowLeft, Building2, Package } from "lucide-react"

import { useCompanyDetail } from "@/domains/companies/hooks/use-company-detail"
import { Button } from "@/shared/ui/button"
import { Tabs, TabsList, TabsTrigger } from "@/shared/ui/tabs"

export default function CompanyDetailLayout({
  children,
}: {
  children: React.ReactNode
}) {
  const params = useParams()
  const pathname = usePathname()
  const router = useRouter()
  const id = params.id as string

  const { company, loading } = useCompanyDetail(id)

  const baseUrl = `/companies/${id}`

  const activeTab = pathname.includes("/raw-materials")
    ? "raw-materials"
    : "overview"

  const handleTabChange = (value: string) => {
    if (value === "overview") {
      router.push(`${baseUrl}/overview`)
    } else if (value === "raw-materials") {
      router.push(`${baseUrl}/raw-materials`)
    }
  }

  const handleBack = () => {
    router.push("/companies")
  }

  if (loading) {
    return (
      <div className="space-y-6">
        <div className="flex items-center gap-4">
          <Button
            variant="ghost"
            size="icon"
            onClick={handleBack}
            aria-label="Back to Companies"
          >
            <ArrowLeft className="h-5 w-5" />
          </Button>
          <div>
            <div className="h-8 w-64 bg-slate-200 animate-pulse rounded" />
          </div>
        </div>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      {/* Header with back button */}
      <div className="flex items-center gap-4">
        <Button
          variant="ghost"
          size="icon"
          onClick={handleBack}
          aria-label="Back to Companies"
        >
          <ArrowLeft className="h-5 w-5" />
        </Button>
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">
            {company?.name || "Company Details"}
          </h1>
          {company?.companyCode && (
            <p className="text-sm text-muted-foreground">
              Code: {company.companyCode}
            </p>
          )}
        </div>
      </div>

      {/* Tabs Navigation */}
      <Tabs
        value={activeTab}
        onValueChange={handleTabChange}
        className="w-full"
      >
        <TabsList className="w-full grid grid-cols-2 h-auto">
          <TabsTrigger
            value="overview"
            className="flex items-center gap-2 py-3"
          >
            <Building2 className="h-4 w-4" />
            <span>Overview</span>
          </TabsTrigger>
          <TabsTrigger
            value="raw-materials"
            className="flex items-center gap-2 py-3"
          >
            <Package className="h-4 w-4" />
            <span>Raw Materials</span>
          </TabsTrigger>
        </TabsList>
      </Tabs>

      {/* Tab Content */}
      <div>{children}</div>
    </div>
  )
}
