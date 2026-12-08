"use client"

import * as React from "react"
import { Save } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Checkbox } from "@/shared/ui/checkbox"
import { Label } from "@/shared/ui/label"
import { toast } from "sonner"
import type { RegulatoryScope, RegulatoryRegion } from "@/domains/blacklists/types"
import { REGULATORY_REGIONS } from "@/domains/blacklists/types"

interface RegulatoryTabProps {
  blacklistId: string
  scope: RegulatoryScope | null
}

// Region display information
const REGION_INFO: Record<
  RegulatoryRegion,
  { label: string; description: string; flag: string }
> = {
  EU: {
    label: "Europe (EU)",
    description: "European Union cosmetics regulations (EC 1223/2009)",
    flag: "🇪🇺",
  },
  US: {
    label: "United States",
    description: "FDA cosmetics regulations and state laws",
    flag: "🇺🇸",
  },
  Japan: {
    label: "Japan",
    description: "Japanese cosmetics standards (JSCI/JCIC)",
    flag: "🇯🇵",
  },
  China: {
    label: "China",
    description: "NMPA cosmetics regulations",
    flag: "🇨🇳",
  },
  Brazil: {
    label: "Brazil",
    description: "ANVISA cosmetics regulations",
    flag: "🇧🇷",
  },
  Canada: {
    label: "Canada",
    description: "Health Canada cosmetics regulations",
    flag: "🇨🇦",
  },
  "South Korea": {
    label: "South Korea",
    description: "MFDS K-Beauty regulations",
    flag: "🇰🇷",
  },
  Australia: {
    label: "Australia",
    description: "NICNAS/TGA cosmetics regulations",
    flag: "🇦🇺",
  },
}

/**
 * Regulatory Scope Tab
 *
 * Displays a checkbox list of regulatory regions.
 * Allows users to select which regions to check compliance against.
 */
export function RegulatoryTab({ blacklistId, scope }: RegulatoryTabProps) {
  const [selectedRegions, setSelectedRegions] = React.useState<RegulatoryRegion[]>(
    scope?.regions || []
  )
  const [isSaving, setIsSaving] = React.useState(false)
  const [hasChanges, setHasChanges] = React.useState(false)

  // Track if there are unsaved changes
  React.useEffect(() => {
    const original = scope?.regions || []
    const changed =
      selectedRegions.length !== original.length ||
      selectedRegions.some((r) => !original.includes(r))
    setHasChanges(changed)
  }, [selectedRegions, scope?.regions])

  const handleToggleRegion = (region: RegulatoryRegion) => {
    setSelectedRegions((prev) =>
      prev.includes(region) ? prev.filter((r) => r !== region) : [...prev, region]
    )
  }

  const handleSelectAll = () => {
    setSelectedRegions([...REGULATORY_REGIONS])
  }

  const handleDeselectAll = () => {
    setSelectedRegions([])
  }

  const handleSave = async () => {
    setIsSaving(true)
    try {
      // Mock API call
      await new Promise((resolve) => setTimeout(resolve, 500))
      toast.success("Regulatory scope updated")
      setHasChanges(false)
    } catch (error) {
      toast.error("Failed to update regulatory scope")
    } finally {
      setIsSaving(false)
    }
  }

  return (
    <Card className="h-full flex flex-col border-slate-200 bg-white shadow-sm">
      <CardHeader className="shrink-0 flex flex-row items-center justify-between pb-4">
        <div>
          <CardTitle className="text-lg font-semibold">Regulatory Scope</CardTitle>
          <p className="text-sm text-slate-600 mt-1">
            Select which regulatory regions to check compliance against.
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Button variant="ghost" size="sm" onClick={handleSelectAll}>
            Select All
          </Button>
          <Button variant="ghost" size="sm" onClick={handleDeselectAll}>
            Deselect All
          </Button>
          <Button
            size="sm"
            onClick={handleSave}
            disabled={!hasChanges || isSaving}
          >
            <Save className="h-4 w-4 mr-1" />
            {isSaving ? "Saving..." : "Save"}
          </Button>
        </div>
      </CardHeader>

      <CardContent className="flex-1 min-h-0 overflow-auto">
        <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
          {REGULATORY_REGIONS.map((region) => {
            const info = REGION_INFO[region]
            const isChecked = selectedRegions.includes(region)

            return (
              <div
                key={region}
                className={`
                  flex items-start space-x-3 p-3 rounded-lg border transition-colors cursor-pointer
                  ${
                    isChecked
                      ? "border-blue-200 bg-blue-50"
                      : "border-slate-200 bg-white hover:border-slate-300"
                  }
                `}
                onClick={() => handleToggleRegion(region)}
              >
                <Checkbox
                  id={region}
                  checked={isChecked}
                  onCheckedChange={() => handleToggleRegion(region)}
                  className="mt-0.5"
                />
                <div className="flex-1 min-w-0">
                  <Label
                    htmlFor={region}
                    className="flex items-center gap-2 font-medium cursor-pointer"
                  >
                    <span className="text-lg">{info.flag}</span>
                    <span className="truncate">{info.label}</span>
                  </Label>
                  <p className="text-xs text-slate-500 mt-0.5 line-clamp-2">
                    {info.description}
                  </p>
                </div>
              </div>
            )
          })}
        </div>

        {/* Summary */}
        <div className="mt-6 pt-4 border-t border-slate-200">
          <p className="text-sm text-slate-600">
            <span className="font-medium">{selectedRegions.length}</span> of{" "}
            {REGULATORY_REGIONS.length} regions selected
          </p>
          {selectedRegions.length > 0 && (
            <p className="text-xs text-slate-500 mt-1">
              Compliance checks will verify against regulations from:{" "}
              {selectedRegions
                .map((r) => REGION_INFO[r].label)
                .join(", ")}
            </p>
          )}
        </div>
      </CardContent>
    </Card>
  )
}
