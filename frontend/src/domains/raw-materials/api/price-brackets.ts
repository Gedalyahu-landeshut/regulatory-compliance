import apiClient from "@/shared/lib/api-client"

// ============================================================================
// Types — Offer
// ============================================================================

export interface Offer {
  id: string
  rawmaterialSiteId: string
  currencyCode: string
  priceUnitId: string
  priceUnitCode: string | null
  leadTimeDays: number | null
  validFrom: string | null
  validTo: string | null
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface CreateOfferInput {
  currencyCode: string
  priceUnitId: string
  leadTimeDays?: number | null
  validFrom?: string | null
  validTo?: string | null
}

export type UpdateOfferInput = Partial<CreateOfferInput>

// ============================================================================
// Types — Packaging
// ============================================================================

export interface Bracket {
  id: string
  packagingId: string
  qtyFrom: number
  qtyTo: number | null
  price: number
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface Packaging {
  id: string
  offerId: string
  packagingTypeId: string
  packagingTypeCode: string | null
  packagingTypeLabel: string | null
  packSize: number
  packSizeUnitId: string
  packSizeUnitCode: string | null
  brackets: Bracket[]
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface CreatePackagingInput {
  packagingTypeId: string
  packSize: number
  packSizeUnitId: string
}

export type UpdatePackagingInput = Partial<CreatePackagingInput>

// ============================================================================
// Types — Bracket
// ============================================================================

export interface CreateBracketInput {
  qtyTo?: number | null
  price: number
}

export interface UpdateBracketInput {
  qtyTo?: number | null
  price?: number
}

// ============================================================================
// Types — Grid views
// ============================================================================

export interface PricingGridSiteSummary {
  rawmaterialSiteId: string
  siteId: string | null
  siteName: string | null
  rawmaterialCode: string | null
  packagingCount: number
  bestPrice: number | null
  bestPriceCurrencyCode: string | null
  bestPriceUnitCode: string | null
}

export interface PricingGridSiteDetail {
  rawmaterialSiteId: string
  offer: Offer | null
  packagings: Packaging[]
}

// ============================================================================
// API functions — Offer
// ============================================================================

export async function createOrUpdateOffer(siteId: string, body: CreateOfferInput): Promise<Offer> {
  const response = await apiClient.post<Offer>(`/v1/rawmaterial-sites/${siteId}/offer`, body)
  return response.data
}

export async function updateOffer(siteId: string, body: UpdateOfferInput): Promise<Offer> {
  const response = await apiClient.put<Offer>(`/v1/rawmaterial-sites/${siteId}/offer`, body)
  return response.data
}

export async function getOfferBySite(siteId: string): Promise<Offer | null> {
  try {
    const response = await apiClient.get<Offer>(`/v1/rawmaterial-sites/${siteId}/offer`, {
      suppressToast: true,
    })
    return response.data
  } catch (err: unknown) {
    const status = (err as { status?: number })?.status
    if (status === 204 || status === 404) return null
    throw err
  }
}

// ============================================================================
// API functions — Packaging
// ============================================================================

export async function createPackaging(siteId: string, body: CreatePackagingInput): Promise<Packaging> {
  const response = await apiClient.post<Packaging>(
    `/v1/rawmaterial-sites/${siteId}/offer/packagings`,
    body
  )
  return response.data
}

export async function updatePackaging(
  packagingId: string,
  body: UpdatePackagingInput
): Promise<Packaging> {
  const response = await apiClient.put<Packaging>(
    `/v1/rawmaterial-sites/packagings/${packagingId}`,
    body
  )
  return response.data
}

export async function deletePackaging(packagingId: string): Promise<void> {
  await apiClient.delete(`/v1/rawmaterial-sites/packagings/${packagingId}`)
}

// ============================================================================
// API functions — Bracket
// ============================================================================

export async function createBracket(
  packagingId: string,
  body: CreateBracketInput
): Promise<Bracket> {
  const response = await apiClient.post<Bracket>(
    `/v1/rawmaterial-sites/packagings/${packagingId}/brackets`,
    body
  )
  return response.data
}

export async function updateBracket(bracketId: string, body: UpdateBracketInput): Promise<Bracket> {
  const response = await apiClient.put<Bracket>(
    `/v1/rawmaterial-sites/brackets/${bracketId}`,
    body
  )
  return response.data
}

export async function deleteBracket(bracketId: string): Promise<void> {
  await apiClient.delete(`/v1/rawmaterial-sites/brackets/${bracketId}`)
}

// ============================================================================
// API functions — Grid reads
// ============================================================================

export async function getPricingGridSummaries(
  rawmaterialId: string
): Promise<PricingGridSiteSummary[]> {
  const response = await apiClient.get<PricingGridSiteSummary[]>("/v1/price-brackets/summary", {
    params: { rawmaterialId },
  })
  return response.data
}

export async function getPricingGridDetail(siteId: string): Promise<PricingGridSiteDetail> {
  const response = await apiClient.get<PricingGridSiteDetail>(
    `/v1/rawmaterial-sites/${siteId}/pricing-detail`
  )
  return response.data
}
