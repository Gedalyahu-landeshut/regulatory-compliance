"use client"

import { useParams, usePathname, useRouter } from "next/navigation"
import { ArrowLeft, FileText, ShieldAlert, FolderOpen } from "lucide-react"

import { useSubstanceHeader } from "@/domains/substances/hooks/description/use-substance-header"
import { Button } from "@/shared/ui/button"
import { Tabs, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"

export default function SubstanceDetailLayout({
  children,
}: {
  children: React.ReactNode
}) {
  const params = useParams()
  const pathname = usePathname()
  const router = useRouter()
  const id = params.id as string

  const { headerData, loading } = useSubstanceHeader(id)

  const isNewSubstance = id === "new"
  const baseUrl = `/substances/${id}`

  // Determine active tab from current pathname
  const activeTab = pathname.includes("/restrictions")
    ? "restrictions"
    : pathname.includes("/documents")
      ? "documents"
      : "description"

  const handleTabChange = (value: string) => {
    // Prevent navigation to locked tabs for new substances
    if (isNewSubstance && (value === "restrictions" || value === "documents")) {
      return
    }

    if (value === "description") {
      router.push(`${baseUrl}/description`)
    } else if (value === "restrictions") {
      router.push(`${baseUrl}/restrictions`)
    } else if (value === "documents") {
      router.push(`${baseUrl}/documents`)
    }
  }

  const handleBack = () => {
    router.push("/substances")
  }

  // Show loading state
  if (loading) {
    return (
      <div className="space-y-6">
        <div className="flex items-center gap-4">
          <Button
            variant="ghost"
            size="icon"
            onClick={handleBack}
            aria-label="Back to Substance"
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
          aria-label="Back to Substance"
        >
          <ArrowLeft className="h-5 w-5" />
        </Button>
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">
            {isNewSubstance
              ? "New Substance"
              : headerData
                ? `${headerData.euName} / ${headerData.usName}`
                : "Substance Details"}
          </h1>
        </div>
      </div>

      {/* Tabs Navigation */}
      <Tabs value={activeTab} onValueChange={handleTabChange} className="w-full">
        <TooltipProvider>
          <TabsList className="w-full grid grid-cols-3 h-auto">
            <TabsTrigger value="description" className="flex items-center gap-2 py-3">
              <FileText className="h-4 w-4" />
              <span>Description</span>
            </TabsTrigger>

            {isNewSubstance ? (
              <Tooltip>
                <TooltipTrigger asChild>
                  <TabsTrigger
                    value="restrictions"
                    className="flex items-center gap-2 py-3"
                    disabled
                  >
                    <ShieldAlert className="h-4 w-4" />
                    <span>Restrictions</span>
                  </TabsTrigger>
                </TooltipTrigger>
                <TooltipContent>
                  <p>Save INCI names first to unlock</p>
                </TooltipContent>
              </Tooltip>
            ) : (
              <TabsTrigger
                value="restrictions"
                className="flex items-center gap-2 py-3"
              >
                <ShieldAlert className="h-4 w-4" />
                <span>Restrictions</span>
              </TabsTrigger>
            )}

            {isNewSubstance ? (
              <Tooltip>
                <TooltipTrigger asChild>
                  <TabsTrigger
                    value="documents"
                    className="flex items-center gap-2 py-3"
                    disabled
                  >
                    <FolderOpen className="h-4 w-4" />
                    <span>Documents</span>
                  </TabsTrigger>
                </TooltipTrigger>
                <TooltipContent>
                  <p>Save INCI names first to unlock</p>
                </TooltipContent>
              </Tooltip>
            ) : (
              <TabsTrigger
                value="documents"
                className="flex items-center gap-2 py-3"
              >
                <FolderOpen className="h-4 w-4" />
                <span>Documents</span>
              </TabsTrigger>
            )}
          </TabsList>
        </TooltipProvider>
      </Tabs>

      {/* Tab Content */}
      <div>{children}</div>
    </div>
  )
}
