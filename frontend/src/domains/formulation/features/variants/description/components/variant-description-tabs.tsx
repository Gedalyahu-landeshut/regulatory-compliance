// src/domains/formulation/features/variants/description/components/variant-description-tabs.tsx
"use client"

import * as React from "react"
import { Tabs, TabsList, TabsTrigger, TabsContent } from "@/shared/ui/tabs"
import { OverviewTab } from "./overview/overview-tab"
import { FormulasTab } from "./formulas/formulas-tab"
import type { FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import type { Variant } from "../../types"

interface Props {
  variant: Variant
  statuses: readonly FormulaStatusRef[]
  onEdit: () => void
}

type TabValue = "overview" | "formulas"

export function VariantDescriptionTabs({ variant, statuses, onEdit }: Props) {
  // Start on "overview" for both SSR and the first client render to avoid a hydration
  // mismatch, then sync from the URL after mount. (MP-610 review)
  const [tab, setTab] = React.useState<TabValue>("overview")
  React.useEffect(() => {
    const param = new URLSearchParams(window.location.search).get("tab")
    if (param === "overview" || param === "formulas") setTab(param)
  }, [])

  const handleChange = (value: string) => {
    const v = value as TabValue
    setTab(v)
    if (typeof window !== "undefined") {
      const params = new URLSearchParams(window.location.search)
      params.set("tab", v)
      window.history.replaceState({}, "", `${window.location.pathname}?${params.toString()}`)
    }
  }

  return (
    <Tabs value={tab} onValueChange={handleChange} className="flex-1">
      <div className="border-b border-slate-200 bg-white px-7">
        <TabsList className="-mb-px">
          <TabsTrigger value="overview">Overview</TabsTrigger>
          <TabsTrigger value="formulas">Formulas</TabsTrigger>
        </TabsList>
      </div>
      <TabsContent value="overview" className="m-0">
        <OverviewTab variant={variant} statuses={statuses} onEdit={onEdit} />
      </TabsContent>
      <TabsContent value="formulas" className="m-0 flex min-h-0 flex-1 flex-col">
        <FormulasTab variant={variant} statuses={statuses} />
      </TabsContent>
    </Tabs>
  )
}
