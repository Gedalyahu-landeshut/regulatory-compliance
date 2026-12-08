import type {
  RegulatoryRestriction,
  DocumentComplianceStatus,
} from "@/shared/types"

/**
 * Mock regulatory restrictions database
 * In production, this would be fetched from backend API
 */
export const mockRegulatoryRestrictions: RegulatoryRestriction[] = [
  // EU Restrictions
  {
    id: "reg-1",
    substanceId: "sub-1",
    inciName: "Titanium Dioxide",
    country: "EU",
    regulationType: "regulated",
    maxPercentageInFormula: 25,
    maxPercentageInRawMaterial: 100,
    applications: ["Leave-on products", "Rinse-off products"],
    observations: "Restricted in powder form for inhalation. Max 25% in cosmetic products.",
    reference: "EU Cosmetics Regulation (EC) No 1223/2009, Annex VI",
  },
  {
    id: "reg-2",
    substanceId: "sub-2",
    inciName: "Parabens (Mix)",
    country: "EU",
    regulationType: "regulated",
    maxPercentageInFormula: 0.4,
    maxPercentageInRawMaterial: 100,
    applications: ["All cosmetic products"],
    observations:
      "Individual parabens: max 0.4%. Mix of parabens: max 0.8%. Prohibited in leave-on products for children under 3 years.",
    reference: "EU Cosmetics Regulation (EC) No 1223/2009, Annex V",
  },
  {
    id: "reg-3",
    substanceId: "sub-3",
    inciName: "Benzophenone-3",
    country: "EU",
    regulationType: "regulated",
    maxPercentageInFormula: 6,
    maxPercentageInRawMaterial: 100,
    applications: ["Sunscreen products", "UV filters"],
    observations: "UV filter. Max 6% in finished products. Must be labeled.",
    reference: "EU Cosmetics Regulation (EC) No 1223/2009, Annex VI",
  },
  {
    id: "reg-4",
    substanceId: "sub-4",
    inciName: "Formaldehyde",
    country: "EU",
    regulationType: "forbidden",
    applications: ["All cosmetic products"],
    observations:
      "Forbidden as intentional ingredient. May only be present as unavoidable impurity below 0.05%.",
    reference: "EU Cosmetics Regulation (EC) No 1223/2009, Annex II",
  },

  // US Restrictions (FDA)
  {
    id: "reg-5",
    substanceId: "sub-1",
    inciName: "Titanium Dioxide",
    country: "US",
    regulationType: "regulated",
    maxPercentageInFormula: 25,
    applications: ["Sunscreen products"],
    observations: "Approved as UV filter up to 25% in sunscreen products.",
    reference: "FDA 21 CFR 352.10",
  },
  {
    id: "reg-6",
    substanceId: "sub-5",
    inciName: "Mercury Compounds",
    country: "US",
    regulationType: "forbidden",
    applications: ["All cosmetic products"],
    observations: "Mercury and mercury compounds are prohibited in cosmetics.",
    reference: "FDA 21 CFR 700.13",
  },

  // China Restrictions (NMPA)
  {
    id: "reg-7",
    substanceId: "sub-2",
    inciName: "Parabens (Mix)",
    country: "CN",
    regulationType: "regulated",
    maxPercentageInFormula: 0.5,
    applications: ["All cosmetic products"],
    observations: "Individual parabens: max 0.5%. Prohibited in certain product types.",
    reference: "China NMPA Cosmetics Safety Technical Standard (2015 edition)",
  },
  {
    id: "reg-8",
    substanceId: "sub-6",
    inciName: "Hydroquinone",
    country: "CN",
    regulationType: "forbidden",
    applications: ["All cosmetic products"],
    observations:
      "Completely prohibited in cosmetic products as skin-lightening agent.",
    reference: "China NMPA Cosmetics Safety Technical Standard (2015 edition)",
  },

  // Japan Restrictions (MHLW)
  {
    id: "reg-9",
    substanceId: "sub-3",
    inciName: "Benzophenone-3",
    country: "JP",
    regulationType: "regulated",
    maxPercentageInFormula: 10,
    applications: ["Sunscreen products"],
    observations: "UV filter. Max 10% in finished products.",
    reference: "Japan MHLW Standards for Cosmetics",
  },

  // Brazil Restrictions (ANVISA)
  {
    id: "reg-10",
    substanceId: "sub-7",
    inciName: "Triclosan",
    country: "BR",
    regulationType: "regulated",
    maxPercentageInFormula: 0.3,
    applications: ["Rinse-off products", "Deodorants"],
    observations:
      "Max 0.3% in finished products. Prohibited in leave-on facial products.",
    reference: "ANVISA RDC No 79/2000",
  },
]

/**
 * Critical document types for compliance
 * In production, this would be configurable per client
 */
export const criticalDocumentTypes = [
  "Safety Data Sheet (SDS)",
  "Certificate of Analysis (CoA)",
  "Allergen Declaration",
  "GMO Declaration",
  "BSE/TSE Declaration",
  "Regulatory Compliance Certificate",
]

/**
 * Helper function to check if a substance is forbidden
 */
export function isForbiddenSubstance(
  substanceId: string,
  country: string = "EU"
): boolean {
  return mockRegulatoryRestrictions.some(
    (r) =>
      r.substanceId === substanceId &&
      r.country === country &&
      r.regulationType === "forbidden"
  )
}

/**
 * Helper function to get regulatory restrictions for a substance
 */
export function getRegulatoryRestrictions(
  substanceId: string,
  country: string = "EU"
): RegulatoryRestriction[] {
  return mockRegulatoryRestrictions.filter(
    (r) => r.substanceId === substanceId && r.country === country
  )
}

/**
 * Helper function to get most restrictive limit
 */
export function getMostRestrictiveLimit(
  regulatoryRestrictions: RegulatoryRestriction[]
): { limit: number | null; source: string } {
  const limits: { limit: number; source: string }[] = []

  // Add regulatory limits
  regulatoryRestrictions.forEach((r) => {
    if (r.maxPercentageInFormula !== undefined) {
      limits.push({
        limit: r.maxPercentageInFormula,
        source: `${r.country} Regulation: ${r.reference}`,
      })
    }
  })

  if (limits.length === 0) {
    return { limit: null, source: "No restrictions found" }
  }

  // Find minimum (most restrictive)
  const mostRestrictive = limits.reduce((min, curr) => (curr.limit < min.limit ? curr : min))

  return mostRestrictive
}

/**
 * Mock function to check document compliance
 * In production, this would query actual document database
 */
export function checkDocumentCompliance(
  documents: any[],
  documentType: string
): DocumentComplianceStatus {
  const isCritical = criticalDocumentTypes.includes(documentType)
  const relevantDocs = documents.filter((d) => d.documentType === documentType)
  const latestDoc = relevantDocs.sort(
    (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
  )[0]

  if (!latestDoc) {
    return {
      documentType,
      isCritical,
      hasValidDocument: false,
      expirationStatus: "missing",
      blockingReason: isCritical
        ? "Critical document missing - raw material cannot be used"
        : undefined,
    }
  }

  // Check expiration
  if (latestDoc.expirationDate) {
    const expirationDate = new Date(latestDoc.expirationDate)
    const today = new Date()
    const daysUntilExpiration = Math.ceil(
      (expirationDate.getTime() - today.getTime()) / (1000 * 60 * 60 * 24)
    )

    if (daysUntilExpiration < 0) {
      return {
        documentType,
        isCritical,
        hasValidDocument: false,
        latestDocument: latestDoc,
        expirationStatus: "expired",
        daysUntilExpiration,
        blockingReason: isCritical
          ? `Critical document expired ${Math.abs(daysUntilExpiration)} days ago`
          : undefined,
      }
    } else if (daysUntilExpiration <= 30) {
      return {
        documentType,
        isCritical,
        hasValidDocument: true,
        latestDocument: latestDoc,
        expirationStatus: "expiring_soon",
        daysUntilExpiration,
        blockingReason: isCritical
          ? `Critical document expires in ${daysUntilExpiration} days - renewal required`
          : undefined,
      }
    }

    return {
      documentType,
      isCritical,
      hasValidDocument: true,
      latestDocument: latestDoc,
      expirationStatus: "valid",
      daysUntilExpiration,
    }
  }

  // No expiration date
  return {
    documentType,
    isCritical,
    hasValidDocument: true,
    latestDocument: latestDoc,
    expirationStatus: "valid",
  }
}
