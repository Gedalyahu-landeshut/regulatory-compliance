"use client"

import { use, useState, useEffect } from "react"
import { ChevronRight } from "lucide-react"
import Link from "next/link"

import { getImpurityById } from "@/domains/impurities/api/impurities"
import type { Impurity } from "@/domains/impurities/types"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"

interface ImpurityDetailLayoutProps {
  children: React.ReactNode
  params: Promise<{ id: string }>
}

export default function ImpurityDetailLayout({
  children,
  params,
}: ImpurityDetailLayoutProps) {
  const { id } = use(params)
  const [impurity, setImpurity] = useState<Impurity | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const fetchImpurity = async () => {
      try {
        const data = await getImpurityById(id)
        setImpurity(data)
      } catch (error) {
        console.error("Failed to load impurity:", error)
      } finally {
        setLoading(false)
      }
    }
    fetchImpurity()
  }, [id])

  if (loading) {
    return (
      <div className="flex items-center justify-center h-[50vh]">
        <p className="text-slate-500">Loading...</p>
      </div>
    )
  }

  if (!impurity) {
    return (
      <div className="flex items-center justify-center h-[50vh]">
        <p className="text-slate-500">Impurity not found</p>
      </div>
    )
  }

  return (
    <div className="flex h-[calc(100vh-4rem)] flex-col">
      {/* Header with Breadcrumb and Audit Trail */}
      <div className="flex items-center justify-between mb-6 pt-4">
        {/* Breadcrumb */}
        <div className="flex items-center gap-2 text-sm text-slate-600">
          <Link
            href="/impurities"
            className="hover:text-slate-900 transition-colors"
          >
            Impurities
          </Link>
          <ChevronRight className="h-4 w-4" />
          <span className="text-slate-900 font-medium">{impurity.name}</span>
          {impurity.casNumbers && impurity.casNumbers.length > 0 && (
            <>
              <span className="text-slate-400">•</span>
              <span className="font-mono text-slate-600">{impurity.casNumbers[0]}</span>
              {impurity.casNumbers.length > 1 && (
                <span className="text-slate-400 ml-1">+{impurity.casNumbers.length - 1}</span>
              )}
            </>
          )}
        </div>

        {/* Audit Trail Popover */}
        <AuditInfoPopover
          createdAt={impurity.createdDate}
          createdBy={impurity.createdBy}
          modifiedAt={impurity.modifiedDate}
          modifiedBy={impurity.modifiedBy}
          align="end"
        />
      </div>

      {/* Content */}
      <div className="flex-1">{children}</div>
    </div>
  )
}
