"use client"

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  getBrandById,
  updateBrand,
  archiveBrand,
  restoreBrand,
  deleteBrand,
  addContact,
  updateContact,
  deleteContact,
  uploadBrandLogo,
  deleteBrandLogo,
} from "../api/brand"
import type {
  BrandResponse,
  UpdateBrandRequest,
  CreateContactRequest,
  UpdateContactRequest,
} from "../types"

interface UseBrandDetailReturn {
  brand: BrandResponse | null
  loading: boolean
  error: string | null
  refetch: () => Promise<void>
  updateBrandData: (data: UpdateBrandRequest) => Promise<void>
  archiveBrandData: () => Promise<void>
  restoreBrandData: () => Promise<void>
  deleteBrandData: () => Promise<void>
  uploadLogoData: (file: File) => Promise<void>
  deleteLogoData: () => Promise<void>
  addContactData: (data: CreateContactRequest) => Promise<void>
  updateContactData: (contactId: string, data: UpdateContactRequest) => Promise<void>
  deleteContactData: (contactId: string) => Promise<void>
}

export function useBrandDetail(brandId: string): UseBrandDetailReturn {
  const [brand, setBrand] = useState<BrandResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const fetchBrand = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const data = await getBrandById(brandId)
      setBrand(data)
    } catch (err) {
      const msg = err instanceof Error ? err.message : "Failed to load brand"
      setError(msg)
      setBrand(null)
    } finally {
      setLoading(false)
    }
  }, [brandId])

  useEffect(() => {
    fetchBrand()
  }, [fetchBrand])

  const updateBrandData = useCallback(
    async (data: UpdateBrandRequest) => {
      try {
        const updated = await updateBrand(brandId, data)
        setBrand(updated)
        toast.success("Brand updated")
      } catch (err) {
        const msg = err instanceof Error ? err.message : "Failed to update brand"
        toast.error(msg)
        throw err
      }
    },
    [brandId]
  )

  const archiveBrandData = useCallback(async () => {
    try {
      const updated = await archiveBrand(brandId)
      setBrand(updated)
      toast.success("Brand archived")
    } catch (err) {
      const msg = err instanceof Error ? err.message : "Failed to archive brand"
      toast.error(msg)
      throw err
    }
  }, [brandId])

  const restoreBrandData = useCallback(async () => {
    try {
      const updated = await restoreBrand(brandId)
      setBrand(updated)
      toast.success("Brand restored")
    } catch (err) {
      const msg = err instanceof Error ? err.message : "Failed to restore brand"
      toast.error(msg)
      throw err
    }
  }, [brandId])

  const deleteBrandData = useCallback(async () => {
    try {
      await deleteBrand(brandId)
      toast.success("Brand deleted")
    } catch (err) {
      const msg = err instanceof Error ? err.message : "Failed to delete brand"
      toast.error(msg)
      throw err
    }
  }, [brandId])

  const uploadLogoData = useCallback(
    async (file: File) => {
      try {
        const updated = await uploadBrandLogo(brandId, file)
        setBrand(updated)
        toast.success("Logo uploaded")
      } catch (err) {
        const msg = err instanceof Error ? err.message : "Failed to upload logo"
        toast.error(msg)
        throw err
      }
    },
    [brandId]
  )

  const deleteLogoData = useCallback(async () => {
    try {
      await deleteBrandLogo(brandId)
      setBrand((prev) => (prev ? { ...prev, logoUrl: undefined } : prev))
      toast.success("Logo removed")
    } catch (err) {
      const msg = err instanceof Error ? err.message : "Failed to remove logo"
      toast.error(msg)
      throw err
    }
  }, [brandId])

  const addContactData = useCallback(
    async (data: CreateContactRequest) => {
      try {
        await addContact(brandId, data)
        await fetchBrand()
        toast.success("Contact added")
      } catch (err) {
        const msg = err instanceof Error ? err.message : "Failed to add contact"
        toast.error(msg)
        throw err
      }
    },
    [brandId, fetchBrand]
  )

  const updateContactData = useCallback(
    async (contactId: string, data: UpdateContactRequest) => {
      try {
        await updateContact(brandId, contactId, data)
        await fetchBrand()
        toast.success("Contact updated")
      } catch (err) {
        const msg = err instanceof Error ? err.message : "Failed to update contact"
        toast.error(msg)
        throw err
      }
    },
    [brandId, fetchBrand]
  )

  const deleteContactData = useCallback(
    async (contactId: string) => {
      try {
        await deleteContact(brandId, contactId)
        await fetchBrand()
        toast.success("Contact deleted")
      } catch (err) {
        const msg = err instanceof Error ? err.message : "Failed to delete contact"
        toast.error(msg)
        throw err
      }
    },
    [brandId, fetchBrand]
  )

  return {
    brand,
    loading,
    error,
    refetch: fetchBrand,
    updateBrandData,
    archiveBrandData,
    restoreBrandData,
    deleteBrandData,
    uploadLogoData,
    deleteLogoData,
    addContactData,
    updateContactData,
    deleteContactData,
  }
}
