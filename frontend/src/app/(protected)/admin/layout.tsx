"use client"

import { usePathname } from "next/navigation"
import Link from "next/link"
import { Collapsible, CollapsibleContent, CollapsibleTrigger } from "@/shared/ui/collapsible"
import { ChevronDown } from "lucide-react"
import { cn } from "@/shared/lib/utils"
import { ENTITY_GROUPS } from "@/domains/admin-console/config/entities"
import { useState } from "react"

const GROUP_LABELS: Record<string, string> = {
  substance: "Substance Data",
  "raw-material": "Raw Material Data",
  shared: "Shared Data",
  formulation: "Formulation",
}

export default function AdminLayout({
  children,
}: {
  children: React.ReactNode
}) {
  const pathname = usePathname()
  const [openGroups, setOpenGroups] = useState<Record<string, boolean>>({
    substance: false,
    "raw-material": false,
    shared: false,
    formulation: false,
  })

  const toggleGroup = (group: string) => {
    setOpenGroups((prev) => ({
      ...prev,
      [group]: !prev[group],
    }))
  }

  return (
    <div className="flex gap-0 h-full">
      {/* Left Navigation Panel */}
      <div className="w-56 border-r border-slate-200 bg-slate-50 overflow-y-auto">
        <div className="p-4 space-y-4">
          <h2 className="text-sm font-semibold text-slate-900">Reference Data</h2>

          {(Object.entries(ENTITY_GROUPS) as Array<[string, any]>)
            .sort(([a], [b]) =>
              (GROUP_LABELS[a] || a).localeCompare(GROUP_LABELS[b] || b)
            )
            .map(([groupKey, entities]) => {
              // Custom (non-entity) admin pages that belong to Formulation
              const customLinks =
                groupKey === "formulation"
                  ? [
                      { slug: "milestone-templates", label: "Milestone Templates" },
                      { slug: "milestone-labels", label: "Milestone Labels" },
                    ]
                  : []
              const navItems = [...entities, ...customLinks].sort((a, b) =>
                a.label.localeCompare(b.label)
              )

              return (
                <Collapsible
                  key={groupKey}
                  open={openGroups[groupKey]}
                  onOpenChange={() => toggleGroup(groupKey)}
                >
                  <CollapsibleTrigger className="flex items-center gap-2 w-full px-2 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-200 rounded transition-colors">
                    <ChevronDown
                      className={cn(
                        "h-4 w-4 transition-transform",
                        !openGroups[groupKey] && "-rotate-90"
                      )}
                    />
                    {GROUP_LABELS[groupKey] || groupKey}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="space-y-1 pl-4 mt-2">
                    {navItems.map((item: any) => {
                      const isActive = pathname === `/admin/${item.slug}`
                      return (
                        <Link
                          key={item.slug}
                          href={`/admin/${item.slug}`}
                          className={cn(
                            "block px-3 py-1.5 text-sm rounded transition-colors",
                            isActive
                              ? "bg-blue-100 text-blue-900 font-medium"
                              : "text-slate-700 hover:bg-slate-200"
                          )}
                        >
                          {item.label}
                        </Link>
                      )
                    })}
                  </CollapsibleContent>
                </Collapsible>
              )
            })}
        </div>
      </div>

      {/* Main Content */}
      <main className="flex-1 min-w-0 p-4 overflow-y-auto">
        {children}
      </main>
    </div>
  )
}
