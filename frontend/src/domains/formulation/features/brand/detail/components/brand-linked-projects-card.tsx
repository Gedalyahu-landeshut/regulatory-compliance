"use client"

import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Badge } from "@/shared/ui/badge"
import type { BrandResponse } from "@/domains/formulation/features/brand/types"

interface BrandLinkedProjectsCardProps {
  brand: BrandResponse
  showAll?: boolean
  onViewAll?: () => void
}

export function BrandLinkedProjectsCard({
  brand: _brand,
  showAll: _showAll,
  onViewAll: _onViewAll,
}: BrandLinkedProjectsCardProps) {
  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between py-3 px-4">
        <div className="flex items-center gap-2">
          <CardTitle className="text-sm font-semibold">Linked Projects</CardTitle>
          <Badge variant="secondary" className="text-[10px] px-1.5 py-0">
            0
          </Badge>
        </div>
      </CardHeader>
      <CardContent className="px-4 pb-3">
        <p className="text-sm text-slate-400 italic text-center py-4">
          No projects linked to this brand yet.
        </p>
      </CardContent>
    </Card>
  )
}
