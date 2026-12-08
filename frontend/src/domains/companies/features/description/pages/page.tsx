"use client"

import * as React from "react"
import { useParams } from "next/navigation"
import { MapPin } from "lucide-react"
import { useCompanyDetail } from "@/domains/companies/hooks/use-company-detail"
import { CompanyInfoCard } from "../components/company-info-card/company-info-card"
import { SitesTreePanel } from "../components/sites-tree"
import { SiteDetailCard } from "../components/site-detail-card/site-detail-card"
import { ContactsCard } from "../components/contacts-card/contacts-card"

export default function CompanyDetailPage() {
  const params = useParams()
  const companyId = params.id as string

  const { company, sites, contacts, loading, refetch } =
    useCompanyDetail(companyId)

  const [selectedSiteId, setSelectedSiteId] = React.useState<string | null>(
    null
  )

  // Clear selection when the selected site no longer exists (e.g. deleted)
  React.useEffect(() => {
    if (selectedSiteId && sites.length > 0) {
      const stillExists = sites.some((s) => s.id === selectedSiteId)
      if (!stillExists) {
        setSelectedSiteId(null)
      }
    }
  }, [sites, selectedSiteId])

  const selectedSite = React.useMemo(
    () => sites.find((s) => s.id === selectedSiteId) ?? null,
    [sites, selectedSiteId]
  )

  return (
    <div className="space-y-6">
      {/* Company Info Card — full width */}
      {!loading && company && (
        <CompanyInfoCard company={company} onUpdate={refetch} />
      )}

      {/* Sites Tree + Site Detail / Contacts grid */}
      {!loading && (
        <div className="grid grid-cols-1 lg:grid-cols-[320px_1fr] gap-6">
          {/* Left — Sites Tree */}
          <SitesTreePanel
            companyId={companyId}
            sites={sites}
            selectedSiteId={selectedSiteId}
            onSelectSite={setSelectedSiteId}
            onUpdate={refetch}
          />

          {/* Right — Site Detail + Contacts */}
          <div className="space-y-6">
            {selectedSite ? (
              <>
                <SiteDetailCard site={selectedSite} />
                <ContactsCard
                  companyId={companyId}
                  sites={sites}
                  contacts={contacts}
                  onUpdate={refetch}
                  siteId={selectedSite.id}
                />
              </>
            ) : (
              <div className="flex flex-col items-center justify-center rounded-lg border border-dashed border-slate-300 bg-slate-50 py-16 text-center">
                <MapPin className="h-10 w-10 text-muted-foreground/40 mb-3" />
                <p className="text-sm font-medium text-muted-foreground">
                  Select a site to view details
                </p>
                <p className="text-xs text-muted-foreground/70 mt-1">
                  Choose a site from the tree on the left
                </p>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  )
}
