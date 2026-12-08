"use client"

import * as React from "react"
import { useRouter } from "next/navigation"
import { Archive, RotateCcw, Pencil, Trash2, ChevronLeft } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import type { BrandResponse } from "@/domains/formulation/features/brand/types"

const ARCHIVED_STATUS = "archived"

interface BrandDetailHeaderProps {
  brand: BrandResponse
  onEdit: () => void
  onArchive: () => void
  onRestore: () => void
  onDelete: () => void
}

export function BrandDetailHeader({
  brand,
  onEdit,
  onArchive,
  onRestore,
  onDelete,
}: BrandDetailHeaderProps) {
  const router = useRouter()
  const initial = brand.name.charAt(0).toUpperCase()
  const isArchived = brand.status.name.toLowerCase() === ARCHIVED_STATUS

  return (
    <div className="bg-white border-b border-slate-200 px-6 pb-0 flex-shrink-0">
      <button
        onClick={() => router.push("/formulation/brands")}
        className="flex items-center gap-1.5 text-sm text-slate-500 hover:text-slate-900 transition-colors mb-3 mt-4"
      >
        <ChevronLeft className="h-4 w-4" />
        Brands
      </button>

      <div className="flex items-start justify-between gap-4 pb-4">
        <div className="flex items-start gap-4">
          <div className="w-[52px] h-[52px] rounded-lg bg-slate-100 border border-slate-200 flex items-center justify-center text-2xl font-bold text-slate-400 flex-shrink-0">
            {initial}
          </div>
          <div>
            <h1 className="text-2xl font-bold text-slate-900 leading-tight">
              {brand.name}
            </h1>
            <div className="flex items-center flex-wrap gap-2 mt-1.5">
              <Badge variant="outline" className="text-xs">
                {brand.brandType.name}
              </Badge>
              {brand.brandCode && (
                <>
                  <span className="text-slate-300">·</span>
                  <span className="font-mono text-xs text-slate-400">{brand.brandCode}</span>
                </>
              )}
              {brand.companies.length > 0 && (
                <>
                  <span className="text-slate-300">·</span>
                  <span className="text-sm text-blue-600 font-medium">
                    {brand.companies.map((c) => c.name).join(", ")}
                  </span>
                </>
              )}
              {isArchived && (
                <Badge variant="secondary" className="text-[10px]">Archived</Badge>
              )}
            </div>
          </div>
        </div>

        <div className="flex items-center gap-2 flex-shrink-0 mt-1">
          <Button variant="outline" size="sm" onClick={onEdit} className="gap-1.5">
            <Pencil className="h-3.5 w-3.5" />
            Edit
          </Button>
          {isArchived ? (
            <Button variant="ghost" size="sm" onClick={onRestore} className="gap-1.5">
              <RotateCcw className="h-3.5 w-3.5" />
              Restore
            </Button>
          ) : (
            <Button
              variant="ghost"
              size="sm"
              onClick={onArchive}
              className="gap-1.5 text-slate-500"
            >
              <Archive className="h-3.5 w-3.5" />
              Archive
            </Button>
          )}
          <Button
            variant="ghost"
            size="sm"
            onClick={onDelete}
            className="gap-1.5 text-red-500 hover:text-red-700 hover:bg-red-50"
          >
            <Trash2 className="h-3.5 w-3.5" />
            Delete
          </Button>
        </div>
      </div>
    </div>
  )
}
