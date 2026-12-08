"use client"

import { useState, useEffect, useCallback } from "react"
import type {
  CompaniesResponse,
  SiteResponse,
  ContactResponse,
} from "@/domains/companies/types"
import {
  getCompaniesById,
  getSitesByCompanyId,
  getContactsByCompanyId,
} from "@/domains/companies/api/companies"

interface UseCompanyDetailReturn {
  company: CompaniesResponse | null
  sites: SiteResponse[]
  contacts: ContactResponse[]
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
}

export function useCompanyDetail(companyId: string): UseCompanyDetailReturn {
  const [company, setCompany] = useState<CompaniesResponse | null>(null)
  const [sites, setSites] = useState<SiteResponse[]>([])
  const [contacts, setContacts] = useState<ContactResponse[]>([])
  const [initialLoading, setInitialLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const fetchAll = useCallback(async () => {
    if (!companyId) return
    try {
      setError(null)
      const [companyData, sitesData, contactsData] = await Promise.all([
        getCompaniesById(companyId),
        getSitesByCompanyId(companyId),
        getContactsByCompanyId(companyId),
      ])
      setCompany(companyData)
      setSites(sitesData)
      setContacts(contactsData)
    } catch (err) {
      const e = err instanceof Error ? err : new Error("Failed to load company")
      setError(e)
    } finally {
      setInitialLoading(false)
    }
  }, [companyId])

  useEffect(() => {
    fetchAll()
  }, [fetchAll])

  return {
    company,
    sites,
    contacts,
    loading: initialLoading,
    error,
    refetch: fetchAll,
  }
}
