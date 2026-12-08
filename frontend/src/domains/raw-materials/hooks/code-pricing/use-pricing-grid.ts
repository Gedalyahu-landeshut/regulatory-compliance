"use client"

import * as React from "react"
import { toast } from "sonner"
import {
  getPricingGridSummaries,
  getPricingGridDetail,
  createOrUpdateOffer,
  updateOffer,
  createPackaging,
  updatePackaging,
  deletePackaging,
  createBracket,
  updateBracket,
  deleteBracket,
  type Offer,
  type Packaging,
  type PricingGridSiteSummary,
  type CreateOfferInput,
  type UpdateOfferInput,
  type CreatePackagingInput,
  type UpdatePackagingInput,
  type CreateBracketInput,
  type UpdateBracketInput,
} from "@/domains/raw-materials/api/price-brackets"

// ============================================================================
// usePricingGridSummaries — collapsed card view
// ============================================================================

export interface UsePricingGridSummariesReturn {
  summaries: PricingGridSiteSummary[]
  loading: boolean
  refetch: () => Promise<void>
}

/**
 * Top-level hook — fetches per-site summaries for the collapsed card view.
 */
export function usePricingGridSummaries(rawmaterialId: string): UsePricingGridSummariesReturn {
  const [summaries, setSummaries] = React.useState<PricingGridSiteSummary[]>([])
  const [loading, setLoading] = React.useState(true)

  const refetch = React.useCallback(async () => {
    try {
      setLoading(true)
      const data = await getPricingGridSummaries(rawmaterialId)
      setSummaries(data)
    } catch {
      setSummaries([])
    } finally {
      setLoading(false)
    }
  }, [rawmaterialId])

  React.useEffect(() => {
    refetch()
  }, [refetch])

  return { summaries, loading, refetch }
}

// ============================================================================
// usePricingGridSite — expanded site view
// ============================================================================

export interface UsePricingGridSiteReturn {
  offer: Offer | null
  packagings: Packaging[]
  loading: boolean
  // Offer ops
  handleSaveOffer: (input: CreateOfferInput) => Promise<void>
  handleUpdateOffer: (input: UpdateOfferInput) => Promise<void>
  // Packaging ops
  handleCreatePackaging: (input: CreatePackagingInput) => Promise<void>
  handleUpdatePackaging: (packagingId: string, input: UpdatePackagingInput) => Promise<void>
  handleDeletePackaging: (packagingId: string) => Promise<void>
  // Bracket ops
  handleCreateBracket: (packagingId: string, input: CreateBracketInput) => Promise<void>
  handleUpdateBracket: (bracketId: string, input: UpdateBracketInput) => Promise<void>
  handleDeleteBracket: (bracketId: string) => Promise<void>
  refetch: () => Promise<void>
}

/**
 * Per-site hook — lazily loads offer + packagings + brackets for one site.
 * Pass enabled=false to skip fetching (e.g. when the site row is collapsed).
 */
export function usePricingGridSite(
  rawmaterialSiteId: string,
  enabled = true
): UsePricingGridSiteReturn {
  const [offer, setOffer] = React.useState<Offer | null>(null)
  const [packagings, setPackagings] = React.useState<Packaging[]>([])
  const [loading, setLoading] = React.useState(false)

  const refetch = React.useCallback(async () => {
    if (!enabled || !rawmaterialSiteId) return
    try {
      setLoading(true)
      const detail = await getPricingGridDetail(rawmaterialSiteId)
      setOffer(detail.offer)
      setPackagings(detail.packagings)
    } catch {
      setOffer(null)
      setPackagings([])
    } finally {
      setLoading(false)
    }
  }, [rawmaterialSiteId, enabled])

  React.useEffect(() => {
    refetch()
  }, [refetch])

  // --------------------------------------------------------------------------
  // Offer ops
  // --------------------------------------------------------------------------

  const handleSaveOffer = React.useCallback(
    async (input: CreateOfferInput) => {
      try {
        await createOrUpdateOffer(rawmaterialSiteId, input)
        toast.success("Offer saved")
        await refetch()
      } catch {
        throw new Error("Failed to save offer")
      }
    },
    [rawmaterialSiteId, refetch]
  )

  const handleUpdateOffer = React.useCallback(
    async (input: UpdateOfferInput) => {
      try {
        await updateOffer(rawmaterialSiteId, input)
        toast.success("Offer updated")
        await refetch()
      } catch {
        throw new Error("Failed to update offer")
      }
    },
    [rawmaterialSiteId, refetch]
  )

  // --------------------------------------------------------------------------
  // Packaging ops
  // --------------------------------------------------------------------------

  const handleCreatePackaging = React.useCallback(
    async (input: CreatePackagingInput) => {
      try {
        await createPackaging(rawmaterialSiteId, input)
        toast.success("Packaging added")
        await refetch()
      } catch {
        throw new Error("Failed to create packaging")
      }
    },
    [rawmaterialSiteId, refetch]
  )

  const handleUpdatePackaging = React.useCallback(
    async (packagingId: string, input: UpdatePackagingInput) => {
      try {
        await updatePackaging(packagingId, input)
        toast.success("Packaging updated")
        await refetch()
      } catch {
        throw new Error("Failed to update packaging")
      }
    },
    [refetch]
  )

  const handleDeletePackaging = React.useCallback(
    async (packagingId: string) => {
      try {
        await deletePackaging(packagingId)
        toast.success("Packaging deleted")
        await refetch()
      } catch {
        throw new Error("Failed to delete packaging")
      }
    },
    [refetch]
  )

  // --------------------------------------------------------------------------
  // Bracket ops
  // --------------------------------------------------------------------------

  const handleCreateBracket = React.useCallback(
    async (packagingId: string, input: CreateBracketInput) => {
      try {
        await createBracket(packagingId, input)
        toast.success("Bracket added")
        await refetch()
      } catch {
        throw new Error("Failed to create bracket")
      }
    },
    [refetch]
  )

  const handleUpdateBracket = React.useCallback(
    async (bracketId: string, input: UpdateBracketInput) => {
      try {
        await updateBracket(bracketId, input)
        toast.success("Bracket updated")
        await refetch()
      } catch {
        throw new Error("Failed to update bracket")
      }
    },
    [refetch]
  )

  const handleDeleteBracket = React.useCallback(
    async (bracketId: string) => {
      try {
        await deleteBracket(bracketId)
        toast.success("Bracket deleted")
        await refetch()
      } catch {
        throw new Error("Failed to delete bracket")
      }
    },
    [refetch]
  )

  return {
    offer,
    packagings,
    loading,
    handleSaveOffer,
    handleUpdateOffer,
    handleCreatePackaging,
    handleUpdatePackaging,
    handleDeletePackaging,
    handleCreateBracket,
    handleUpdateBracket,
    handleDeleteBracket,
    refetch,
  }
}
