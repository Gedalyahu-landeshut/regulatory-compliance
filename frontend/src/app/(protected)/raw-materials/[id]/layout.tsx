"use client"

import { useState, useMemo } from "react"
import { useParams, useRouter, useSearchParams } from "next/navigation"
import {
  ArrowLeft,
  FileText,
  FileSpreadsheet,
  Leaf,
  HeartPulse,
  Droplets,
  Settings,
  Search,
  ShieldAlert,
  Package,
  Code,
  ClipboardList,
  Boxes,
  Network,
} from "lucide-react"

import { Button } from "@/shared/ui/button"
import { Tabs, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { RawMaterialProvider } from "@/domains/raw-materials/contexts/raw-material-context"
import { useRawMaterial } from "@/domains/raw-materials/hooks/use-raw-material"
import { useRawMaterialList } from "@/domains/raw-materials/hooks/dashboard/use-raw-material-list"
import { RawMaterialSearchModal, RawMaterialHeaderInfo } from "@/domains/raw-materials/components"

// Import all tab content components from domain features
import DescriptionPage from "@/domains/raw-materials/features/description/pages/page"
import DocumentsPage from "@/domains/raw-materials/features/documents/pages/page"
import CompositionPage from "@/domains/raw-materials/features/composition/pages/page"
import OriginSustainabilityPage from "@/domains/raw-materials/features/origin-sustainability/pages/page"
import AnimalTestingDeclarationPage from "@/domains/raw-materials/features/animal-testing-declaration/pages/page"
import ConditionsOfUsePage from "@/domains/raw-materials/features/conditions-of-use/pages/page"
import MicroplasticAssessmentPage from "@/domains/raw-materials/features/microplastic-assessment/pages/page"
import CodePricingPage from "@/domains/raw-materials/features/code-pricing/pages/page"
import MultisourcingPage from "@/domains/raw-materials/features/multisourcing/pages/page"
import GHSRiskPage from "@/domains/raw-materials/features/ghs-risk/pages/page"
import TechnicalSpecificationsPage from "@/domains/raw-materials/features/technical-specifications/pages/page"
import BatchesStockPage from "@/domains/raw-materials/features/batches-stock/pages/page"


/**
 * Tab Configuration
 *
 * Defines all available tabs with their metadata and component.
 * Clean, maintainable approach using a config object.
 */
const TABS_CONFIG = [
  {
    id: "description",
    label: "Description",
    icon: FileText,
    component: DescriptionPage,
    disabled: false,
  },
  {
    id: "documents",
    label: "Documents",
    icon: FileSpreadsheet,
    component: DocumentsPage,
    disabled: false,
  },
  {
    id: "origin-sustainability",
    label: "Origin & Sustainability",
    icon: Leaf,
    component: OriginSustainabilityPage,
    disabled: false,
  },
  {
    id: "microplastic-assessment",
    label: "Microplastic",
    icon: Droplets,
    component: MicroplasticAssessmentPage,
    disabled: false,
  },
  {
    id: "specifications",
    label: "Specifications",
    icon: ClipboardList,
    component: TechnicalSpecificationsPage,
    disabled: false,
  },
  {
    id: "conditions-of-use",
    label: "Conditions of Use",
    icon: Settings,
    component: ConditionsOfUsePage,
    disabled: false,
  },
  {
    id: "ghs-risk",
    label: "Risk phrases",
    icon: ShieldAlert,
    component: GHSRiskPage,
    disabled: false,
  },
  {
    id: "composition",
    label: "Composition",
    icon: Package,
    component: CompositionPage,
    disabled: false,
  },
  {
    id: "animal-testing-declaration",
    label: "Animal Testing",
    icon: HeartPulse,
    component: AnimalTestingDeclarationPage,
    disabled: false,
  },
  {
    id: "code-pricing",
    label: "Supply & Pricing",
    icon: Code,
    component: CodePricingPage,
    disabled: false,
  },
  {
    id: "multisourcing",
    label: "Multisourcing",
    icon: Network,
    component: MultisourcingPage,
    disabled: false,
  },
  {
    id: "batches-stock",
    label: "Batches & Stock",
    icon: Boxes,
    component: BatchesStockPage,
    disabled: false,
  },
] as const

function RawMaterialDetailContent() {
  const params = useParams()
  const searchParams = useSearchParams()
  const router = useRouter()
  const id = params.id as string

  const { rawMaterial: contextRawMaterial, loading: contextLoading } = useRawMaterial()

  // Also fetch the list to get materials with all their data (includes supplierCode, siteCode, etc.)
  const { materials: allMaterials, loading: listLoading } = useRawMaterialList()

  // Find the current material from the list (has more complete data)
  const rawMaterial = useMemo(() => {
    if (!id || id === "new") return contextRawMaterial
    return allMaterials.find(m => m.rawMaterialId === id) || contextRawMaterial
  }, [id, allMaterials, contextRawMaterial])

  const loading = contextLoading || listLoading
  const [isSearchModalOpen, setIsSearchModalOpen] = useState(false)

  // Get active tab from URL search params (defaults to "description")
  const activeTab = searchParams.get("tab") || "description"

  const isNewRawMaterial = id === "new"

  // Handle tab change - update URL search params
  const handleTabChange = (tabId: string) => {
    // URL search params are the single source of truth
    router.push(`/raw-materials/${id}?tab=${tabId}`, {
      scroll: false,
    })
  }

  const handleBack = () => {
    router.push("/raw-materials")
  }

  // Get current tab config
  const currentTabConfig = useMemo(
    () => TABS_CONFIG.find((tab) => tab.id === activeTab),
    [activeTab]
  )

  // Show loading state
  if (loading) {
    return (
      <div className="space-y-6">
        <div className="flex items-center gap-4">
          <Button
            variant="ghost"
            size="icon"
            onClick={handleBack}
            aria-label="Back to Raw Materials"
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
      {/* Header with back button and navigation */}
      <div className="flex items-center gap-6">
        {/* Left side: Back button + Title */}
        <div className="flex items-center gap-4 flex-shrink-0 min-w-fit">
          <Button
            variant="ghost"
            size="icon"
            onClick={handleBack}
            aria-label="Back to Raw Materials"
          >
            <ArrowLeft className="h-5 w-5" />
          </Button>
          <div>
            <h1 className="text-2xl font-semibold tracking-tight">
              {isNewRawMaterial
                ? "New Raw Material"
                : rawMaterial
                  ? rawMaterial.commercialName
                  : "Raw Material Details"}
            </h1>
          </div>
        </div>

        {/* Middle: Supplier & Site/Code Information - Centered */}
        {!isNewRawMaterial && rawMaterial && (
          <div className="flex-1 flex justify-center items-center px-4 min-w-0">
            <RawMaterialHeaderInfo rawMaterial={rawMaterial} allMaterials={allMaterials} />
          </div>
        )}

        {/* Right side: Search (only for existing materials) */}
        {!isNewRawMaterial && rawMaterial && (
          <div className="flex items-center gap-3 flex-shrink-0 min-w-fit">
            {/* Search Button */}
            <Button
              variant="outline"
              size="lg"
              onClick={() => setIsSearchModalOpen(true)}
              className="gap-2 shadow-sm hover:shadow-md"
            >
              <Search className="h-5 w-5" />
              <span className="hidden sm:inline">Search</span>
            </Button>
          </div>
        )}
      </div>

      {/* Tabs Navigation - Responsive and Compact */}
      <Tabs value={activeTab} onValueChange={handleTabChange} className="w-full">
        <TabsList className="w-full grid grid-cols-3 sm:grid-cols-5 lg:grid-cols-12 h-auto gap-1">
          {TABS_CONFIG.map((tab) => {
            const Icon = tab.icon
            return (
              <TabsTrigger
                key={tab.id}
                value={tab.id}
                disabled={tab.disabled}
                className="flex items-center gap-1 py-2 px-1 text-xs"
              >
                <Icon className="h-4 w-4" />
                <span className="hidden sm:inline">{tab.label}</span>
              </TabsTrigger>
            )
          })}
        </TabsList>
      </Tabs>

      {/* Tab Content - Render based on current tab */}
      <div>
        {currentTabConfig?.component ? (
          <currentTabConfig.component />
        ) : (
          <div className="text-center py-12 text-slate-500">
            Coming soon...
          </div>
        )}
      </div>

      {/* Search Modal */}
      <RawMaterialSearchModal
        open={isSearchModalOpen}
        onOpenChange={setIsSearchModalOpen}
        currentMaterialId={id}
      />
    </div>
  )
}

export default function RawMaterialDetailLayout({
  children,
}: {
  children: React.ReactNode
}) {
  const params = useParams()
  const id = params.id as string

  return (
    <RawMaterialProvider rawMaterialId={id}>
      <RawMaterialDetailContent />
    </RawMaterialProvider>
  )
}
