/**
 * Blacklist Module - Mock Data
 *
 * Comprehensive realistic mock data for professional demo featuring:
 * - Real-world cosmetics industry blacklist scenarios
 * - Authentic substance names with real CAS numbers
 * - Industry-standard impurity limits
 * - Realistic compliance check results
 */

import type {
  Blacklist,
  BlacklistListItem,
  ComplianceResult,
  ImpurityRule,
  OriginRule,
  RegulatoryScope,
  RuleResult,
  SubstanceRule,
  WarningRule,
} from "../types"

// ============================================================================
// Mock Blacklists - Realistic Cosmetics Industry Scenarios
// ============================================================================

export const mockBlacklists: Blacklist[] = [
  {
    id: "bl-clarins-v23",
    name: "BL Clarins V23 Soin & Maquillage",
    brands: ["CLARINS"],
    comments:
      "Official Clarins Black List - Version 23 (10/03/2023). Comprehensive list of forbidden/restricted ingredients and impurity limits for skincare and makeup products. Compliant with EU Cosmetics Regulation 1223/2009. Covers CAS 1 (forbidden), CAS 2 (skincare forbidden/makeup restricted), CAS 3 (restricted), and CAS 4 (fragrance-specific restrictions).",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "bl-001",
    name: "BL Clarins 2023 V3",
    brands: ["CLARINS"],
    comments:
      "Comprehensive clean beauty guidelines for EU market. Excludes controversial ingredients, prioritizes natural/organic sourcing, and ensures full compliance with EU Cosmetics Regulation 1223/2009. Aligned with COSMOS and Ecocert standards.",
    createdAt: "2024-01-15T10:00:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-11-22T14:30:00Z",
    updatedBy: "Sophie Durand",
  },
  {
    id: "bl-002",
    name: "BL LVMH 2023 V2",
    brands: ["LVMH"],
    comments:
      "Hypoallergenic protocol for sensitive and atopic skin products. Zero tolerance for known irritants and allergens. All formulations must pass HRIPT testing. Fragrance-free and colorant-restricted.",
    createdAt: "2024-02-10T09:00:00Z",
    createdBy: "Dr. Jean-Pierre Martin",
    updatedAt: "2024-11-18T16:45:00Z",
    updatedBy: "Dr. Jean-Pierre Martin",
  },
  {
    id: "bl-003",
    name: "BL Chanel 2023 V4",
    brands: ["CHANEL"],
    comments:
      "Full compliance with Leaping Bunny and PETA certification requirements. No animal-derived ingredients, no animal testing at any stage. Includes supplier verification protocols.",
    createdAt: "2024-03-05T11:30:00Z",
    createdBy: "Emma Thompson",
    updatedAt: "2024-11-01T10:15:00Z",
    updatedBy: "Lucas Bernard",
  },
  {
    id: "bl-004",
    name: "BL Puig 2024 V1",
    brands: ["PUIG"],
    comments:
      "Per- and polyfluoroalkyl substances elimination program aligned with EU PFAS restriction proposal. Includes microplastic ban compliance and biodegradability requirements.",
    createdAt: "2024-04-20T14:00:00Z",
    createdBy: "Thomas Müller",
    updatedAt: "2024-10-25T09:20:00Z",
    updatedBy: "Anna Schmidt",
  },
  {
    id: "bl-005",
    name: "BL Coty 2024 V1",
    brands: ["COTY"],
    comments:
      "Enhanced safety requirements for baby and children's cosmetics under 3 years. Stricter limits than standard regulations. No preservatives on precautionary list. pH-neutral formulations only.",
    createdAt: "2024-05-12T08:45:00Z",
    createdBy: "Dr. Claire Petit",
    updatedAt: "2024-11-20T13:00:00Z",
    updatedBy: "Dr. Claire Petit",
  },
  {
    id: "bl-006",
    name: "BL Clarins 2024 V1",
    brands: ["CLARINS"],
    comments:
      "Compliance with Hawaii Act 104 and Palau reef protection laws. Excludes oxybenzone, octinoxate, and other coral-harmful UV filters. Water-resistant biodegradable formulations only.",
    createdAt: "2024-06-01T09:00:00Z",
    createdBy: "Marc Lefèvre",
    updatedAt: "2024-11-15T11:30:00Z",
    updatedBy: "Marc Lefèvre",
  },
  {
    id: "bl-007",
    name: "BL LVMH 2024 V1",
    brands: ["LVMH"],
    comments:
      "Full compliance with China National Medical Products Administration requirements. Includes new ingredient registration requirements, animal testing exemption documentation, and CSAR compliance.",
    createdAt: "2024-07-15T10:30:00Z",
    createdBy: "Dr. Wei Chen",
    updatedAt: "2024-11-10T14:20:00Z",
    updatedBy: "Dr. Wei Chen",
  },
]

// For list view table - computed from blacklists
export const mockBlacklistListItems: BlacklistListItem[] = [
  {
    id: "bl-clarins-v23",
    name: "BL Clarins V23 Soin & Maquillage",
    brands: ["CLARINS"],
    rulesCount: 78,
    ruleTypes: ["substance", "impurity", "warning", "origin", "regulatory"],
    lastModified: "2023-03-10T10:00:00Z",
  },
  {
    id: "bl-001",
    name: "BL Clarins 2023 V3",
    brands: ["CLARINS"],
    rulesCount: 24,
    ruleTypes: ["substance", "impurity", "warning", "origin", "regulatory"],
    lastModified: "2024-11-22T14:30:00Z",
  },
  {
    id: "bl-002",
    name: "BL LVMH 2023 V2",
    brands: ["LVMH"],
    rulesCount: 18,
    ruleTypes: ["substance", "impurity", "warning"],
    lastModified: "2024-11-18T16:45:00Z",
  },
  {
    id: "bl-003",
    name: "BL Chanel 2023 V4",
    brands: ["CHANEL"],
    rulesCount: 15,
    ruleTypes: ["substance", "warning", "origin"],
    lastModified: "2024-11-01T10:15:00Z",
  },
  {
    id: "bl-004",
    name: "BL Puig 2024 V1",
    brands: ["PUIG"],
    rulesCount: 12,
    ruleTypes: ["substance", "impurity", "origin"],
    lastModified: "2024-10-25T09:20:00Z",
  },
  {
    id: "bl-005",
    name: "BL Coty 2024 V1",
    brands: ["COTY"],
    rulesCount: 21,
    ruleTypes: ["substance", "impurity", "warning", "regulatory"],
    lastModified: "2024-11-20T13:00:00Z",
  },
  {
    id: "bl-006",
    name: "BL Clarins 2024 V1",
    brands: ["CLARINS"],
    rulesCount: 9,
    ruleTypes: ["substance", "regulatory"],
    lastModified: "2024-11-15T11:30:00Z",
  },
  {
    id: "bl-007",
    name: "BL LVMH 2024 V1",
    brands: ["LVMH"],
    rulesCount: 16,
    ruleTypes: ["substance", "impurity", "regulatory"],
    lastModified: "2024-11-10T14:20:00Z",
  },
]

// ============================================================================
// Mock Substance Rules - New Format: One rule = One substance
// ============================================================================

export const mockSubstanceRules: SubstanceRule[] = [
  // ============================================================================
  // bl-001: Clean Beauty Standard EU 2024
  // ============================================================================
  {
    id: "sr-001",
    blacklistId: "bl-001",
    substanceId: "sub-sls",
    maxPercentage: 0,
    comment: "Sodium Lauryl Sulfate banned - harsh surfactant linked to skin irritation.",
    createdAt: "2024-01-15T10:30:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-01-15T10:30:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },
  // Parabens - split into individual rules
  {
    id: "sr-002",
    blacklistId: "bl-001",
    substanceId: "sub-methylparaben",
    maxPercentage: 0,
    comment: "Paraben banned for clean beauty positioning.",
    createdAt: "2024-01-15T10:35:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-06-20T09:15:00Z",
    updatedBy: "Sophie Durand",
  },
  {
    id: "sr-002b",
    blacklistId: "bl-001",
    substanceId: "sub-propylparaben",
    maxPercentage: 0,
    comment: "Paraben banned for clean beauty positioning.",
    createdAt: "2024-01-15T10:35:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-06-20T09:15:00Z",
    updatedBy: "Sophie Durand",
  },
  // PFAS - split into individual rules
  {
    id: "sr-003",
    blacklistId: "bl-001",
    substanceId: "sub-ptfe",
    maxPercentage: 0,
    comment: "PFAS banned - environmental and health concerns.",
    createdAt: "2024-01-15T10:40:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-03-10T14:20:00Z",
    updatedBy: "Sophie Durand",
  },
  {
    id: "sr-003b",
    blacklistId: "bl-001",
    substanceId: "sub-perfluorodecalin",
    maxPercentage: 0,
    comment: "PFAS banned - environmental and health concerns.",
    createdAt: "2024-01-15T10:40:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-03-10T14:20:00Z",
    updatedBy: "Sophie Durand",
  },
  // PEG - resolved from keyword
  {
    id: "sr-004",
    blacklistId: "bl-001",
    substanceId: "sub-sles",
    maxPercentage: 5,
    comment: "PEG compound restricted to max 5%. Concerns over 1,4-dioxane contamination.",
    createdAt: "2024-01-15T10:45:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-01-15T10:45:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },
  {
    id: "sr-005",
    blacklistId: "bl-001",
    substanceId: "sub-triclosan",
    maxPercentage: 0,
    comment: "Triclosan banned - endocrine disruptor concerns.",
    createdAt: "2024-02-01T09:00:00Z",
    createdBy: "Sophie Durand",
    updatedAt: "2024-02-01T09:00:00Z",
    updatedBy: "Sophie Durand",
  },
  // Formaldehyde releasers - resolved from keyword
  {
    id: "sr-006",
    blacklistId: "bl-001",
    substanceId: "sub-mit",
    maxPercentage: 0,
    comment: "Formaldehyde releaser banned.",
    createdAt: "2024-02-05T11:15:00Z",
    createdBy: "Sophie Durand",
    updatedAt: "2024-02-05T11:15:00Z",
    updatedBy: "Sophie Durand",
  },
  {
    id: "sr-006b",
    blacklistId: "bl-001",
    substanceId: "sub-cmit",
    maxPercentage: 0,
    comment: "Formaldehyde releaser banned.",
    createdAt: "2024-02-05T11:15:00Z",
    createdBy: "Sophie Durand",
    updatedAt: "2024-02-05T11:15:00Z",
    updatedBy: "Sophie Durand",
  },
  // UV filters - split from array
  {
    id: "sr-007",
    blacklistId: "bl-001",
    substanceId: "sub-oxybenzone",
    maxPercentage: 0,
    comment: "Chemical UV filter banned - coral reef toxicity.",
    createdAt: "2024-03-12T13:30:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-03-12T13:30:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },
  {
    id: "sr-007b",
    blacklistId: "bl-001",
    substanceId: "sub-octinoxate",
    maxPercentage: 0,
    comment: "Chemical UV filter banned - coral reef toxicity.",
    createdAt: "2024-03-12T13:30:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-03-12T13:30:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },
  {
    id: "sr-007c",
    blacklistId: "bl-001",
    substanceId: "sub-octocrylene",
    maxPercentage: 0,
    comment: "Chemical UV filter banned - coral reef toxicity.",
    createdAt: "2024-03-12T13:30:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-03-12T13:30:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },
  // Mineral oils - resolved from family
  {
    id: "sr-008",
    blacklistId: "bl-001",
    substanceId: "sub-petrolatum",
    maxPercentage: 1,
    comment: "Mineral oil restricted to max 1% for clean beauty.",
    createdAt: "2024-04-18T10:00:00Z",
    createdBy: "Sophie Durand",
    updatedAt: "2024-11-22T14:30:00Z",
    updatedBy: "Sophie Durand",
  },
  {
    id: "sr-008b",
    blacklistId: "bl-001",
    substanceId: "sub-mineral-oil",
    maxPercentage: 1,
    comment: "Mineral oil restricted to max 1% for clean beauty.",
    createdAt: "2024-04-18T10:00:00Z",
    createdBy: "Sophie Durand",
    updatedAt: "2024-11-22T14:30:00Z",
    updatedBy: "Sophie Durand",
  },
  // Silicones - resolved from family
  {
    id: "sr-009",
    blacklistId: "bl-001",
    substanceId: "sub-dimethicone",
    maxPercentage: 10,
    comment: "Silicone limited to 10% maximum.",
    createdAt: "2024-05-10T14:00:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-05-10T14:00:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },
  {
    id: "sr-009b",
    blacklistId: "bl-001",
    substanceId: "sub-cyclopentasiloxane",
    maxPercentage: 0,
    comment: "D5 cyclosiloxane banned.",
    createdAt: "2024-05-10T14:00:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-05-10T14:00:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },
  {
    id: "sr-009c",
    blacklistId: "bl-001",
    substanceId: "sub-cyclohexasiloxane",
    maxPercentage: 0,
    comment: "D6 cyclosiloxane banned.",
    createdAt: "2024-05-10T14:00:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-05-10T14:00:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },
  // Antioxidants - split from array
  {
    id: "sr-010",
    blacklistId: "bl-001",
    substanceId: "sub-bht",
    maxPercentage: 0.01,
    comment: "BHT restricted to 0.01%. Potential endocrine disruptor.",
    createdAt: "2024-06-15T09:30:00Z",
    createdBy: "Sophie Durand",
    updatedAt: "2024-06-15T09:30:00Z",
    updatedBy: "Sophie Durand",
  },
  {
    id: "sr-010b",
    blacklistId: "bl-001",
    substanceId: "sub-bha",
    maxPercentage: 0.01,
    comment: "BHA restricted to 0.01%. Potential endocrine disruptor.",
    createdAt: "2024-06-15T09:30:00Z",
    createdBy: "Sophie Durand",
    updatedAt: "2024-06-15T09:30:00Z",
    updatedBy: "Sophie Durand",
  },

  // ============================================================================
  // bl-002: Sensitive Skin & Dermatological
  // ============================================================================
  {
    id: "sr-011",
    blacklistId: "bl-002",
    substanceId: "sub-phenoxyethanol",
    maxPercentage: 0.5,
    comment: "Phenoxyethanol limited to 0.5% for sensitive skin.",
    createdAt: "2024-02-10T09:45:00Z",
    createdBy: "Dr. Jean-Pierre Martin",
    updatedAt: "2024-02-10T09:45:00Z",
    updatedBy: "Dr. Jean-Pierre Martin",
  },
  // Sulfates - resolved from family
  {
    id: "sr-012",
    blacklistId: "bl-002",
    substanceId: "sub-sls",
    maxPercentage: 0,
    comment: "Sulfate surfactant banned for sensitive skin.",
    createdAt: "2024-03-01T10:00:00Z",
    createdBy: "Dr. Jean-Pierre Martin",
    updatedAt: "2024-03-01T10:00:00Z",
    updatedBy: "Dr. Jean-Pierre Martin",
  },
  {
    id: "sr-012b",
    blacklistId: "bl-002",
    substanceId: "sub-sles",
    maxPercentage: 0,
    comment: "Sulfate surfactant banned for sensitive skin.",
    createdAt: "2024-03-01T10:00:00Z",
    createdBy: "Dr. Jean-Pierre Martin",
    updatedAt: "2024-03-01T10:00:00Z",
    updatedBy: "Dr. Jean-Pierre Martin",
  },
  // Retinoids - split from array
  {
    id: "sr-013",
    blacklistId: "bl-002",
    substanceId: "sub-retinol",
    maxPercentage: 0.3,
    comment: "Retinoid limited to 0.3% for sensitive skin tolerance.",
    createdAt: "2024-04-20T14:30:00Z",
    createdBy: "Dr. Jean-Pierre Martin",
    updatedAt: "2024-11-18T16:45:00Z",
    updatedBy: "Dr. Jean-Pierre Martin",
  },
  {
    id: "sr-013b",
    blacklistId: "bl-002",
    substanceId: "sub-retinyl-palmitate",
    maxPercentage: 0.3,
    comment: "Retinoid limited to 0.3% for sensitive skin tolerance.",
    createdAt: "2024-04-20T14:30:00Z",
    createdBy: "Dr. Jean-Pierre Martin",
    updatedAt: "2024-11-18T16:45:00Z",
    updatedBy: "Dr. Jean-Pierre Martin",
  },

  // ============================================================================
  // bl-003: Vegan & Cruelty-Free Certification
  // ============================================================================
  // Animal-derived ingredients - split from array
  {
    id: "sr-014",
    blacklistId: "bl-003",
    substanceId: "sub-lanolin",
    maxPercentage: 0,
    comment: "Animal-derived ingredient banned for vegan certification.",
    createdAt: "2024-03-05T12:00:00Z",
    createdBy: "Emma Thompson",
    updatedAt: "2024-03-05T12:00:00Z",
    updatedBy: "Emma Thompson",
  },
  {
    id: "sr-014b",
    blacklistId: "bl-003",
    substanceId: "sub-beeswax",
    maxPercentage: 0,
    comment: "Animal-derived ingredient banned for vegan certification.",
    createdAt: "2024-03-05T12:00:00Z",
    createdBy: "Emma Thompson",
    updatedAt: "2024-03-05T12:00:00Z",
    updatedBy: "Emma Thompson",
  },
  {
    id: "sr-014c",
    blacklistId: "bl-003",
    substanceId: "sub-carmine",
    maxPercentage: 0,
    comment: "Animal-derived colorant banned for vegan certification.",
    createdAt: "2024-03-05T12:00:00Z",
    createdBy: "Emma Thompson",
    updatedAt: "2024-03-05T12:00:00Z",
    updatedBy: "Emma Thompson",
  },
  // Animal proteins - split from array
  {
    id: "sr-015",
    blacklistId: "bl-003",
    substanceId: "sub-collagen",
    maxPercentage: 0,
    comment: "Animal protein banned. Use plant-derived alternatives.",
    createdAt: "2024-03-05T12:15:00Z",
    createdBy: "Emma Thompson",
    updatedAt: "2024-03-05T12:15:00Z",
    updatedBy: "Emma Thompson",
  },
  {
    id: "sr-015b",
    blacklistId: "bl-003",
    substanceId: "sub-keratin",
    maxPercentage: 0,
    comment: "Animal protein banned. Use plant-derived alternatives.",
    createdAt: "2024-03-05T12:15:00Z",
    createdBy: "Emma Thompson",
    updatedAt: "2024-03-05T12:15:00Z",
    updatedBy: "Emma Thompson",
  },
  {
    id: "sr-015c",
    blacklistId: "bl-003",
    substanceId: "sub-elastin",
    maxPercentage: 0,
    comment: "Animal protein banned. Use plant-derived alternatives.",
    createdAt: "2024-03-05T12:15:00Z",
    createdBy: "Emma Thompson",
    updatedAt: "2024-03-05T12:15:00Z",
    updatedBy: "Emma Thompson",
  },
  {
    id: "sr-016",
    blacklistId: "bl-003",
    substanceId: "sub-squalene",
    maxPercentage: 0,
    comment: "Shark-derived squalene banned. Only plant-derived squalane permitted.",
    createdAt: "2024-03-10T09:00:00Z",
    createdBy: "Lucas Bernard",
    updatedAt: "2024-11-01T10:15:00Z",
    updatedBy: "Lucas Bernard",
  },

  // ============================================================================
  // bl-004: PFAS-Free & Environmental Safety
  // ============================================================================
  // PFAS - resolved from family
  {
    id: "sr-017",
    blacklistId: "bl-004",
    substanceId: "sub-ptfe",
    maxPercentage: 0,
    comment: "Complete PFAS ban. Aligned with EU PFAS restriction proposal.",
    createdAt: "2024-04-20T14:30:00Z",
    createdBy: "Thomas Müller",
    updatedAt: "2024-04-20T14:30:00Z",
    updatedBy: "Thomas Müller",
  },
  {
    id: "sr-017b",
    blacklistId: "bl-004",
    substanceId: "sub-perfluorodecalin",
    maxPercentage: 0,
    comment: "Complete PFAS ban. Aligned with EU PFAS restriction proposal.",
    createdAt: "2024-04-20T14:30:00Z",
    createdBy: "Thomas Müller",
    updatedAt: "2024-04-20T14:30:00Z",
    updatedBy: "Thomas Müller",
  },
  // Cyclosiloxanes - split from array
  {
    id: "sr-018",
    blacklistId: "bl-004",
    substanceId: "sub-cyclopentasiloxane",
    maxPercentage: 0,
    comment: "D5 cyclosiloxane banned - PBT/vPvB substance per EU REACH.",
    createdAt: "2024-05-01T09:00:00Z",
    createdBy: "Anna Schmidt",
    updatedAt: "2024-10-25T09:20:00Z",
    updatedBy: "Anna Schmidt",
  },
  {
    id: "sr-018b",
    blacklistId: "bl-004",
    substanceId: "sub-cyclohexasiloxane",
    maxPercentage: 0,
    comment: "D6 cyclosiloxane banned - PBT/vPvB substance per EU REACH.",
    createdAt: "2024-05-01T09:00:00Z",
    createdBy: "Anna Schmidt",
    updatedAt: "2024-10-25T09:20:00Z",
    updatedBy: "Anna Schmidt",
  },

  // ============================================================================
  // bl-005: Baby & Pediatric Safety Protocol
  // ============================================================================
  {
    id: "sr-019",
    blacklistId: "bl-005",
    substanceId: "sub-phenoxyethanol",
    maxPercentage: 0,
    comment: "Phenoxyethanol banned for under-3 products per French ANSM.",
    createdAt: "2024-05-12T09:00:00Z",
    createdBy: "Dr. Claire Petit",
    updatedAt: "2024-05-12T09:00:00Z",
    updatedBy: "Dr. Claire Petit",
  },
  // Parabens - resolved from family
  {
    id: "sr-020",
    blacklistId: "bl-005",
    substanceId: "sub-methylparaben",
    maxPercentage: 0,
    comment: "Paraben banned for pediatric products.",
    createdAt: "2024-05-12T09:15:00Z",
    createdBy: "Dr. Claire Petit",
    updatedAt: "2024-05-12T09:15:00Z",
    updatedBy: "Dr. Claire Petit",
  },
  {
    id: "sr-020b",
    blacklistId: "bl-005",
    substanceId: "sub-propylparaben",
    maxPercentage: 0,
    comment: "Paraben banned for pediatric products.",
    createdAt: "2024-05-12T09:15:00Z",
    createdBy: "Dr. Claire Petit",
    updatedAt: "2024-05-12T09:15:00Z",
    updatedBy: "Dr. Claire Petit",
  },
  // MIT/CMIT - split from array
  {
    id: "sr-021",
    blacklistId: "bl-005",
    substanceId: "sub-mit",
    maxPercentage: 0,
    comment: "MIT banned. Potent allergen for young skin.",
    createdAt: "2024-06-01T11:30:00Z",
    createdBy: "Dr. Claire Petit",
    updatedAt: "2024-11-20T13:00:00Z",
    updatedBy: "Dr. Claire Petit",
  },
  {
    id: "sr-021b",
    blacklistId: "bl-005",
    substanceId: "sub-cmit",
    maxPercentage: 0,
    comment: "CMIT banned. Potent allergen for young skin.",
    createdAt: "2024-06-01T11:30:00Z",
    createdBy: "Dr. Claire Petit",
    updatedAt: "2024-11-20T13:00:00Z",
    updatedBy: "Dr. Claire Petit",
  },

  // ============================================================================
  // bl-006: Reef-Safe Suncare
  // ============================================================================
  {
    id: "sr-022",
    blacklistId: "bl-006",
    substanceId: "sub-oxybenzone",
    maxPercentage: 0,
    comment: "Oxybenzone banned - coral bleaching agent. Hawaii Act 104 compliance.",
    createdAt: "2024-06-01T09:30:00Z",
    createdBy: "Marc Lefèvre",
    updatedAt: "2024-06-01T09:30:00Z",
    updatedBy: "Marc Lefèvre",
  },
  {
    id: "sr-023",
    blacklistId: "bl-006",
    substanceId: "sub-octinoxate",
    maxPercentage: 0,
    comment: "Octinoxate banned - coral toxicity.",
    createdAt: "2024-06-01T09:45:00Z",
    createdBy: "Marc Lefèvre",
    updatedAt: "2024-06-01T09:45:00Z",
    updatedBy: "Marc Lefèvre",
  },
  {
    id: "sr-024",
    blacklistId: "bl-006",
    substanceId: "sub-octocrylene",
    maxPercentage: 0,
    comment: "Octocrylene banned - bioaccumulation in marine organisms.",
    createdAt: "2024-06-05T10:00:00Z",
    createdBy: "Marc Lefèvre",
    updatedAt: "2024-11-15T11:30:00Z",
    updatedBy: "Marc Lefèvre",
  },

  // ============================================================================
  // bl-007: China NMPA Compliance
  // ============================================================================
  {
    id: "sr-025",
    blacklistId: "bl-007",
    substanceId: "sub-cbd",
    maxPercentage: 0,
    comment: "CBD banned in China cosmetics market.",
    createdAt: "2024-07-15T11:00:00Z",
    createdBy: "Dr. Wei Chen",
    updatedAt: "2024-07-15T11:00:00Z",
    updatedBy: "Dr. Wei Chen",
  },
  {
    id: "sr-026",
    blacklistId: "bl-007",
    substanceId: "sub-tretinoin",
    maxPercentage: 0,
    comment: "Tretinoin is prescription-only in China.",
    createdAt: "2024-07-20T09:00:00Z",
    createdBy: "Dr. Wei Chen",
    updatedAt: "2024-11-10T14:20:00Z",
    updatedBy: "Dr. Wei Chen",
  },

  // ============================================================================
  // bl-clarins-v23: Clarins V23 Soin & Maquillage - Representative Rules
  // ============================================================================

  // CAS 1: Forbidden ingredients
  {
    id: "sr-cv23-001",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-lanolin",
    maxPercentage: 0,
    comment: "[CAS 1] Animal-derived ingredient banned.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "sr-cv23-002",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-peanut-oil",
    maxPercentage: 0,
    comment: "[CAS 1] Peanut oil banned - major allergen risk.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "sr-cv23-003",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-isopropyl-myristate",
    maxPercentage: 0,
    comment: "[CAS 1] Isopropyl myristate banned.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "sr-cv23-004",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-bha",
    maxPercentage: 0,
    comment: "[CAS 1] BHA banned - potential endocrine disruptor.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "sr-cv23-005",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-bht",
    maxPercentage: 0,
    comment: "[CAS 1] BHT banned - potential endocrine disruptor.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "sr-cv23-006",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-triethanolamine",
    maxPercentage: 0,
    comment: "[CAS 1] Triethanolamine banned - nitrosamine generator.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "sr-cv23-007",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-triclosan",
    maxPercentage: 0,
    comment: "[CAS 1] Triclosan banned - endocrine disruptor.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  // Parabens - split from family
  {
    id: "sr-cv23-008",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-methylparaben",
    maxPercentage: 0,
    comment: "[CAS 1] All parabens banned.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "sr-cv23-009",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-propylparaben",
    maxPercentage: 0,
    comment: "[CAS 1] All parabens banned.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  // MIT/MCIT
  {
    id: "sr-cv23-010",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-mit",
    maxPercentage: 0,
    comment: "[CAS 1] MIT banned - potent allergen.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  // PFAS
  {
    id: "sr-cv23-011",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-ptfe",
    maxPercentage: 0,
    comment: "[CAS 1] PFAS banned - environmental persistence.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  // SLS/SLES
  {
    id: "sr-cv23-012",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-sls",
    maxPercentage: 0,
    comment: "[CAS 1] SLS banned - harsh surfactant.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "sr-cv23-013",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-sles",
    maxPercentage: 0,
    comment: "[CAS 1] SLES banned - 1,4-dioxane contamination risk.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  // Cyclosiloxanes
  {
    id: "sr-cv23-014",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-cyclopentasiloxane",
    maxPercentage: 0,
    comment: "[CAS 1] D5 cyclosiloxane banned.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "sr-cv23-015",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-cyclohexasiloxane",
    maxPercentage: 0,
    comment: "[CAS 1] D6 cyclosiloxane banned.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  // CAS 3: Restricted
  {
    id: "sr-cv23-016",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-phenoxyethanol",
    maxPercentage: 1,
    comment: "[CAS 3] Phenoxyethanol restricted to 1%.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "sr-cv23-017",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-carmine",
    maxPercentage: 5,
    comment: "[CAS 3] Carmine restricted - technically inevitable only.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "sr-cv23-018",
    blacklistId: "bl-clarins-v23",
    substanceId: "sub-homosalate",
    maxPercentage: 10,
    comment: "[CAS 3] Homosalate restricted to 10%.",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
]

// ============================================================================
// Mock Impurity Rules
// ============================================================================

export const mockImpurityRules: ImpurityRule[] = [
  // bl-001: Clean Beauty Standard EU 2024
  {
    id: "ir-001",
    blacklistId: "bl-001",
    impurityId: "imp-lead",
    impurityName: "Lead (Pb)",
    casNumber: "7439-92-1",
    ruleType: "formula_total",
    maxValue: 10,
    unit: "ppm",
    createdAt: "2024-01-15T11:00:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-01-15T11:00:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },
  {
    id: "ir-002",
    blacklistId: "bl-001",
    impurityId: "imp-arsenic",
    impurityName: "Arsenic (As)",
    casNumber: "7440-38-2",
    ruleType: "formula_total",
    maxValue: 2,
    unit: "ppm",
    createdAt: "2024-01-15T11:05:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-01-15T11:05:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },
  {
    id: "ir-003",
    blacklistId: "bl-001",
    impurityId: "imp-mercury",
    impurityName: "Mercury (Hg)",
    casNumber: "7439-97-6",
    ruleType: "formula_total",
    maxValue: 1,
    unit: "ppm",
    createdAt: "2024-01-15T11:10:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-01-15T11:10:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },
  {
    id: "ir-004",
    blacklistId: "bl-001",
    impurityId: "imp-cadmium",
    impurityName: "Cadmium (Cd)",
    casNumber: "7440-43-9",
    ruleType: "formula_total",
    maxValue: 5,
    unit: "ppm",
    createdAt: "2024-01-20T10:00:00Z",
    createdBy: "Sophie Durand",
    updatedAt: "2024-01-20T10:00:00Z",
    updatedBy: "Sophie Durand",
  },
  {
    id: "ir-005",
    blacklistId: "bl-001",
    impurityId: "imp-dioxane",
    impurityName: "1,4-Dioxane",
    casNumber: "123-91-1",
    ruleType: "per_raw_material",
    maxValue: 10,
    unit: "ppm",
    createdAt: "2024-02-01T09:30:00Z",
    createdBy: "Sophie Durand",
    updatedAt: "2024-02-01T09:30:00Z",
    updatedBy: "Sophie Durand",
  },
  {
    id: "ir-006",
    blacklistId: "bl-001",
    impurityId: "imp-nitrosamines",
    impurityName: "Nitrosamines (total)",
    casNumber: "N/A",
    ruleType: "formula_total",
    maxValue: 50,
    unit: "ppb",
    createdAt: "2024-03-15T14:00:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-03-15T14:00:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },

  // bl-002: Sensitive Skin
  {
    id: "ir-007",
    blacklistId: "bl-002",
    impurityId: "imp-nickel",
    impurityName: "Nickel (Ni)",
    casNumber: "7440-02-0",
    ruleType: "formula_total",
    maxValue: 1,
    unit: "ppm",
    createdAt: "2024-02-10T10:00:00Z",
    createdBy: "Dr. Jean-Pierre Martin",
    updatedAt: "2024-02-10T10:00:00Z",
    updatedBy: "Dr. Jean-Pierre Martin",
  },
  {
    id: "ir-008",
    blacklistId: "bl-002",
    impurityId: "imp-chromium",
    impurityName: "Chromium (Cr)",
    casNumber: "7440-47-3",
    ruleType: "formula_total",
    maxValue: 1,
    unit: "ppm",
    createdAt: "2024-02-10T10:15:00Z",
    createdBy: "Dr. Jean-Pierre Martin",
    updatedAt: "2024-02-10T10:15:00Z",
    updatedBy: "Dr. Jean-Pierre Martin",
  },

  // bl-004: Environmental Safety
  {
    id: "ir-009",
    blacklistId: "bl-004",
    impurityId: "imp-dioxane",
    impurityName: "1,4-Dioxane",
    casNumber: "123-91-1",
    ruleType: "per_raw_material",
    maxValue: 1,
    unit: "ppm",
    createdAt: "2024-04-25T11:30:00Z",
    createdBy: "Thomas Müller",
    updatedAt: "2024-04-25T11:30:00Z",
    updatedBy: "Thomas Müller",
  },

  // bl-005: Baby Products
  {
    id: "ir-010",
    blacklistId: "bl-005",
    impurityId: "imp-lead",
    impurityName: "Lead (Pb)",
    casNumber: "7439-92-1",
    ruleType: "formula_total",
    maxValue: 2,
    unit: "ppm",
    createdAt: "2024-05-12T09:30:00Z",
    createdBy: "Dr. Claire Petit",
    updatedAt: "2024-05-12T09:30:00Z",
    updatedBy: "Dr. Claire Petit",
  },
  {
    id: "ir-011",
    blacklistId: "bl-005",
    impurityId: "imp-arsenic",
    impurityName: "Arsenic (As)",
    casNumber: "7440-38-2",
    ruleType: "formula_total",
    maxValue: 0.5,
    unit: "ppm",
    createdAt: "2024-05-12T09:45:00Z",
    createdBy: "Dr. Claire Petit",
    updatedAt: "2024-05-12T09:45:00Z",
    updatedBy: "Dr. Claire Petit",
  },
  {
    id: "ir-012",
    blacklistId: "bl-005",
    impurityId: "imp-mercury",
    impurityName: "Mercury (Hg)",
    casNumber: "7439-97-6",
    ruleType: "formula_total",
    maxValue: 0.1,
    unit: "ppm",
    createdAt: "2024-05-12T10:00:00Z",
    createdBy: "Dr. Claire Petit",
    updatedAt: "2024-11-20T13:00:00Z",
    updatedBy: "Dr. Claire Petit",
  },

  // bl-007: China NMPA
  {
    id: "ir-013",
    blacklistId: "bl-007",
    impurityId: "imp-lead",
    impurityName: "Lead (Pb)",
    casNumber: "7439-92-1",
    ruleType: "formula_total",
    maxValue: 10,
    unit: "ppm",
    createdAt: "2024-07-15T11:30:00Z",
    createdBy: "Dr. Wei Chen",
    updatedAt: "2024-07-15T11:30:00Z",
    updatedBy: "Dr. Wei Chen",
  },
  {
    id: "ir-014",
    blacklistId: "bl-007",
    impurityId: "imp-hydroquinone",
    impurityName: "Hydroquinone",
    casNumber: "123-31-9",
    ruleType: "formula_total",
    maxValue: 0,
    unit: "ppm",
    createdAt: "2024-07-20T10:00:00Z",
    createdBy: "Dr. Wei Chen",
    updatedAt: "2024-11-10T14:20:00Z",
    updatedBy: "Dr. Wei Chen",
  },

  // ============================================================================
  // bl-clarins-v23: Clarins V23 - IMPURITY/TRACE LIMITS
  // ============================================================================

  {
    id: "ir-cv23-001",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-arsenic",
    impurityName: "Arsenic (As)",
    casNumber: "7440-38-2",
    ruleType: "formula_total",
    maxValue: 2,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-002",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-antimony",
    impurityName: "Antimony (Sb)",
    casNumber: "7440-36-0",
    ruleType: "formula_total",
    maxValue: 5,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-003",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-cadmium",
    impurityName: "Cadmium (Cd)",
    casNumber: "7440-43-9",
    ruleType: "formula_total",
    maxValue: 3,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-004",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-lead",
    impurityName: "Lead (Pb)",
    casNumber: "7439-92-1",
    ruleType: "formula_total",
    maxValue: 5,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-005",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-mercury",
    impurityName: "Mercury (Hg)",
    casNumber: "7439-97-6",
    ruleType: "formula_total",
    maxValue: 1,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-006",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-chromium-iii",
    impurityName: "Chromium III (with CI77288/89)",
    casNumber: "16065-83-1",
    ruleType: "formula_total",
    maxValue: 5,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-007",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-chromium-vi",
    impurityName: "Chromium VI (Hexavalent)",
    casNumber: "18540-29-9",
    ruleType: "formula_total",
    maxValue: 1,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-008",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-chromium-total",
    impurityName: "Chromium Total (other colorants)",
    casNumber: "7440-47-3",
    ruleType: "formula_total",
    maxValue: 10,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-009",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-nickel",
    impurityName: "Nickel (Ni)",
    casNumber: "7440-02-0",
    ruleType: "formula_total",
    maxValue: 10,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-010",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-cobalt",
    impurityName: "Cobalt (Co)",
    casNumber: "7440-48-4",
    ruleType: "formula_total",
    maxValue: 10,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-011",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-barium",
    impurityName: "Barium (Ba)",
    casNumber: "7440-39-3",
    ruleType: "formula_total",
    maxValue: 100,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-012",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-dioxane",
    impurityName: "1,4-Dioxane (leave-on)",
    casNumber: "123-91-1",
    ruleType: "formula_total",
    maxValue: 10,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-013",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-nitrosamines",
    impurityName: "Nitrosamines (total)",
    casNumber: "N/A",
    ruleType: "formula_total",
    maxValue: 50,
    unit: "ppb",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-014",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-formaldehyde",
    impurityName: "Formaldehyde",
    casNumber: "50-00-0",
    ruleType: "formula_total",
    maxValue: 10,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-015",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-phenol",
    impurityName: "Phenol",
    casNumber: "108-95-2",
    ruleType: "formula_total",
    maxValue: 46,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-016",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-methanol",
    impurityName: "Methanol (residual)",
    casNumber: "67-56-1",
    ruleType: "formula_total",
    maxValue: 50,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-017",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-acrylamide",
    impurityName: "Acrylamide (free, leave-on)",
    casNumber: "79-06-1",
    ruleType: "formula_total",
    maxValue: 0.1,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "ir-cv23-018",
    blacklistId: "bl-clarins-v23",
    impurityId: "imp-secondary-amines",
    impurityName: "Secondary Amines",
    casNumber: "N/A",
    ruleType: "formula_total",
    maxValue: 5000,
    unit: "ppm",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
]

// ============================================================================
// Mock Warning Rules
// ============================================================================

export const mockWarningRules: WarningRule[] = [
  // bl-001: Clean Beauty Standard EU 2024
  {
    id: "wr-001",
    blacklistId: "bl-001",
    warningType: "gmo_alert",
    requiredValue: "green",
    appliesTo: "all",
    createdAt: "2024-01-15T11:20:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-01-15T11:20:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },
  {
    id: "wr-002",
    blacklistId: "bl-001",
    warningType: "animal_testing",
    requiredValue: "green",
    appliesTo: "all",
    createdAt: "2024-01-15T11:25:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-01-15T11:25:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },

  // bl-002: Sensitive Skin
  {
    id: "wr-003",
    blacklistId: "bl-002",
    warningType: "gmo_alert",
    requiredValue: "green",
    appliesTo: "all",
    createdAt: "2024-02-10T10:30:00Z",
    createdBy: "Dr. Jean-Pierre Martin",
    updatedAt: "2024-02-10T10:30:00Z",
    updatedBy: "Dr. Jean-Pierre Martin",
  },

  // bl-003: Vegan & Cruelty-Free
  {
    id: "wr-004",
    blacklistId: "bl-003",
    warningType: "animal_testing",
    requiredValue: "green",
    appliesTo: "all",
    createdAt: "2024-03-05T12:30:00Z",
    createdBy: "Emma Thompson",
    updatedAt: "2024-03-05T12:30:00Z",
    updatedBy: "Emma Thompson",
  },
  {
    id: "wr-005",
    blacklistId: "bl-003",
    warningType: "gmo_alert",
    requiredValue: "green",
    appliesTo: "all",
    createdAt: "2024-03-05T12:45:00Z",
    createdBy: "Emma Thompson",
    updatedAt: "2024-11-01T10:15:00Z",
    updatedBy: "Lucas Bernard",
  },

  // bl-005: Baby Products
  {
    id: "wr-006",
    blacklistId: "bl-005",
    warningType: "gmo_alert",
    requiredValue: "green",
    appliesTo: "all",
    createdAt: "2024-05-15T10:30:00Z",
    createdBy: "Dr. Claire Petit",
    updatedAt: "2024-05-15T10:30:00Z",
    updatedBy: "Dr. Claire Petit",
  },
  {
    id: "wr-007",
    blacklistId: "bl-005",
    warningType: "animal_testing",
    requiredValue: "green",
    appliesTo: "all",
    createdAt: "2024-05-15T10:45:00Z",
    createdBy: "Dr. Claire Petit",
    updatedAt: "2024-11-20T13:00:00Z",
    updatedBy: "Dr. Claire Petit",
  },

  // bl-clarins-v23: Clarins V23 Soin & Maquillage
  {
    id: "wr-cv23-001",
    blacklistId: "bl-clarins-v23",
    warningType: "gmo_alert",
    requiredValue: "green",
    appliesTo: "all",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
  {
    id: "wr-cv23-002",
    blacklistId: "bl-clarins-v23",
    warningType: "animal_testing",
    requiredValue: "green",
    appliesTo: "all",
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
]

// ============================================================================
// Mock Origin Rules
// ============================================================================

export const mockOriginRules: OriginRule[] = [
  // bl-001: Clean Beauty Standard EU 2024
  {
    id: "or-001",
    blacklistId: "bl-001",
    ruleMode: "allow_only",
    origins: ["Natural", "Plant-derived", "Mineral", "Biotechnology"],
    createdAt: "2024-01-15T11:30:00Z",
    createdBy: "Dr. Marie Leblanc",
    updatedAt: "2024-03-20T09:45:00Z",
    updatedBy: "Sophie Durand",
  },

  // bl-003: Vegan & Cruelty-Free
  {
    id: "or-002",
    blacklistId: "bl-003",
    ruleMode: "block",
    origins: ["Animal-derived"],
    createdAt: "2024-03-05T13:00:00Z",
    createdBy: "Emma Thompson",
    updatedAt: "2024-03-05T13:00:00Z",
    updatedBy: "Emma Thompson",
  },

  // bl-004: PFAS-Free & Environmental
  {
    id: "or-003",
    blacklistId: "bl-004",
    ruleMode: "block",
    origins: ["Petrochemical"],
    createdAt: "2024-04-25T12:00:00Z",
    createdBy: "Thomas Müller",
    updatedAt: "2024-10-25T09:20:00Z",
    updatedBy: "Anna Schmidt",
  },

  // bl-clarins-v23: Clarins V23 Soin & Maquillage
  {
    id: "or-cv23-001",
    blacklistId: "bl-clarins-v23",
    ruleMode: "block",
    origins: ["Animal-derived"],
    createdAt: "2023-03-10T10:00:00Z",
    createdBy: "Estelle - Clarins R&D",
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
]

// ============================================================================
// Mock Regulatory Scope
// ============================================================================

export const mockRegulatoryScopes: RegulatoryScope[] = [
  // bl-001: Clean Beauty Standard EU 2024
  {
    id: "rs-001",
    blacklistId: "bl-001",
    regions: ["EU", "US", "Japan", "South Korea"],
    updatedAt: "2024-01-15T11:35:00Z",
    updatedBy: "Dr. Marie Leblanc",
  },

  // bl-005: Baby & Pediatric Safety Protocol
  {
    id: "rs-002",
    blacklistId: "bl-005",
    regions: ["EU", "US", "China", "Japan"],
    updatedAt: "2024-05-15T11:00:00Z",
    updatedBy: "Dr. Claire Petit",
  },

  // bl-006: Reef-Safe Suncare
  {
    id: "rs-003",
    blacklistId: "bl-006",
    regions: ["US", "Australia"],
    updatedAt: "2024-06-05T10:30:00Z",
    updatedBy: "Marc Lefèvre",
  },

  // bl-007: China NMPA Compliance
  {
    id: "rs-004",
    blacklistId: "bl-007",
    regions: ["China"],
    updatedAt: "2024-07-20T10:30:00Z",
    updatedBy: "Dr. Wei Chen",
  },

  // bl-clarins-v23: Clarins V23 Soin & Maquillage
  {
    id: "rs-cv23-001",
    blacklistId: "bl-clarins-v23",
    regions: ["EU"],
    updatedAt: "2023-03-10T10:00:00Z",
    updatedBy: "Estelle - Clarins R&D",
  },
]

// ============================================================================
// Mock Compliance Results (for Mockups 5 & 6)
// ============================================================================

export const mockComplianceResults: ComplianceResult[] = [
  // Formula 1: Hydrating Face Cream - Checked against BL Clarins 2023 V3
  {
    id: "cr-001",
    formulaId: "formula-001",
    formulaName: "Hydrating Face Cream - Hyaluronic Boost",
    blacklistId: "bl-001",
    blacklistName: "BL Clarins 2023 V3",
    overallPercentage: 83,
    totalRules: 24,
    passedRules: 20,
    failedRules: 3,
    incompleteRules: 1,
    categories: {
      substances: {
        passed: 8,
        failed: 2,
        incomplete: 0,
        total: 10,
        percentage: 80,
      },
      impurities: {
        passed: 5,
        failed: 1,
        incomplete: 0,
        total: 6,
        percentage: 83,
      },
      warnings: {
        passed: 2,
        failed: 0,
        incomplete: 0,
        total: 2,
        percentage: 100,
      },
      origins: {
        passed: 1,
        failed: 0,
        incomplete: 0,
        total: 1,
        percentage: 100,
      },
      regulatory: {
        passed: 4,
        failed: 0,
        incomplete: 1,
        total: 5,
        percentage: 80,
      },
    },
    lastChecked: "2024-11-24T14:32:00Z",
  },

  // Formula 2: Baby Gentle Wash - Checked against BL Coty 2024 V1
  {
    id: "cr-002",
    formulaId: "formula-002",
    formulaName: "Baby Gentle Wash - Sensitive",
    blacklistId: "bl-005",
    blacklistName: "BL Coty 2024 V1",
    overallPercentage: 95,
    totalRules: 21,
    passedRules: 20,
    failedRules: 1,
    incompleteRules: 0,
    categories: {
      substances: {
        passed: 11,
        failed: 1,
        incomplete: 0,
        total: 12,
        percentage: 92,
      },
      impurities: {
        passed: 3,
        failed: 0,
        incomplete: 0,
        total: 3,
        percentage: 100,
      },
      warnings: {
        passed: 2,
        failed: 0,
        incomplete: 0,
        total: 2,
        percentage: 100,
      },
      origins: {
        passed: 0,
        failed: 0,
        incomplete: 0,
        total: 0,
        percentage: 100,
      },
      regulatory: {
        passed: 4,
        failed: 0,
        incomplete: 0,
        total: 4,
        percentage: 100,
      },
    },
    lastChecked: "2024-11-24T10:15:00Z",
  },

  // Formula 3: Anti-Aging Serum - Checked against BL Chanel 2023 V4
  {
    id: "cr-003",
    formulaId: "formula-003",
    formulaName: "Anti-Aging Serum - Collagen Boost",
    blacklistId: "bl-003",
    blacklistName: "BL Chanel 2023 V4",
    overallPercentage: 60,
    totalRules: 15,
    passedRules: 9,
    failedRules: 5,
    incompleteRules: 1,
    categories: {
      substances: {
        passed: 5,
        failed: 4,
        incomplete: 0,
        total: 9,
        percentage: 56,
      },
      impurities: {
        passed: 0,
        failed: 0,
        incomplete: 0,
        total: 0,
        percentage: 100,
      },
      warnings: {
        passed: 2,
        failed: 0,
        incomplete: 1,
        total: 3,
        percentage: 67,
      },
      origins: {
        passed: 2,
        failed: 1,
        incomplete: 0,
        total: 3,
        percentage: 67,
      },
      regulatory: {
        passed: 0,
        failed: 0,
        incomplete: 0,
        total: 0,
        percentage: 100,
      },
    },
    lastChecked: "2024-11-23T16:45:00Z",
  },

  // Formula 4: SPF 50 Sunscreen - Checked against BL Clarins 2024 V1
  {
    id: "cr-004",
    formulaId: "formula-004",
    formulaName: "Ocean Protect SPF 50 Sunscreen",
    blacklistId: "bl-006",
    blacklistName: "BL Clarins 2024 V1",
    overallPercentage: 100,
    totalRules: 9,
    passedRules: 9,
    failedRules: 0,
    incompleteRules: 0,
    categories: {
      substances: {
        passed: 7,
        failed: 0,
        incomplete: 0,
        total: 7,
        percentage: 100,
      },
      impurities: {
        passed: 0,
        failed: 0,
        incomplete: 0,
        total: 0,
        percentage: 100,
      },
      warnings: {
        passed: 0,
        failed: 0,
        incomplete: 0,
        total: 0,
        percentage: 100,
      },
      origins: {
        passed: 0,
        failed: 0,
        incomplete: 0,
        total: 0,
        percentage: 100,
      },
      regulatory: {
        passed: 2,
        failed: 0,
        incomplete: 0,
        total: 2,
        percentage: 100,
      },
    },
    lastChecked: "2024-11-24T09:00:00Z",
  },
]

// ============================================================================
// Detailed Rule Results (for Mockup 6)
// ============================================================================

export const mockRuleResults: RuleResult[] = [
  // Clean Beauty Standard - Substance Rules
  {
    ruleId: "sr-001",
    ruleName: "Sodium Lauryl Sulfate — Banned (0%)",
    ruleType: "substance",
    status: "compliant",
    message: "Substance not present in formula",
  },
  {
    ruleId: "sr-002",
    ruleName: "Parabens Family — Banned (0%)",
    ruleType: "substance",
    status: "compliant",
    message: "No parabens detected in formula composition",
  },
  {
    ruleId: "sr-003",
    ruleName: "PFAS Family — Banned (0%)",
    ruleType: "substance",
    status: "non_compliant",
    message: "PFAS compound detected",
    details: {
      failingItems: [
        {
          name: "PTFE (Polytetrafluoroethylene)",
          casNumber: "9002-84-0",
          actualValue: "0.3%",
          source: "Silicone Smoothing Complex (RM-2847)",
          reason: "PTFE is a per-fluorinated compound in the PFAS family",
        },
      ],
    },
  },
  {
    ruleId: "sr-004",
    ruleName: 'PEG Compounds (*PEG-*) — Max 5%',
    ruleType: "substance",
    status: "compliant",
    message: "Total PEG concentration: 3.2%",
    details: {
      calculatedValue: "3.2%",
    },
  },
  {
    ruleId: "sr-005",
    ruleName: "Triclosan — Banned (0%)",
    ruleType: "substance",
    status: "compliant",
    message: "Substance not present in formula",
  },
  {
    ruleId: "sr-006",
    ruleName: 'Formaldehyde Releasers (*formaldehyde*) — Banned (0%)',
    ruleType: "substance",
    status: "compliant",
    message: "No formaldehyde-releasing ingredients detected",
  },
  {
    ruleId: "sr-007",
    ruleName: "UV Filters (Oxybenzone, Octinoxate, Octocrylene) — Banned (0%)",
    ruleType: "substance",
    status: "compliant",
    message: "No banned UV filters present",
  },
  {
    ruleId: "sr-008",
    ruleName: "Mineral Oil Derivatives — Max 1%",
    ruleType: "substance",
    status: "non_compliant",
    message: "Mineral oil derivative exceeds limit",
    details: {
      failingItems: [
        {
          name: "Petrolatum",
          casNumber: "8009-03-8",
          actualValue: "2.5%",
          source: "Occlusive Base Blend (RM-1523)",
          reason: "Concentration 2.5% exceeds maximum 1% limit",
        },
      ],
    },
  },
  {
    ruleId: "sr-009",
    ruleName: "Silicones — Max 10%",
    ruleType: "substance",
    status: "compliant",
    message: "Total silicone concentration: 6.8%",
    details: {
      calculatedValue: "6.8%",
    },
  },
  {
    ruleId: "sr-010",
    ruleName: "BHT/BHA — Max 0.01%",
    ruleType: "substance",
    status: "compliant",
    message: "BHT concentration: 0.005%",
    details: {
      calculatedValue: "0.005%",
    },
  },

  // Clean Beauty Standard - Impurity Rules
  {
    ruleId: "ir-001",
    ruleName: "Lead (Pb) — Formula Total Max 10 ppm",
    ruleType: "impurity",
    status: "compliant",
    message: "Calculated total: 4.2 ppm",
    details: {
      calculatedValue: "4.2 ppm",
    },
  },
  {
    ruleId: "ir-002",
    ruleName: "Arsenic (As) — Formula Total Max 2 ppm",
    ruleType: "impurity",
    status: "compliant",
    message: "Calculated total: 0.8 ppm",
    details: {
      calculatedValue: "0.8 ppm",
    },
  },
  {
    ruleId: "ir-003",
    ruleName: "Mercury (Hg) — Formula Total Max 1 ppm",
    ruleType: "impurity",
    status: "compliant",
    message: "Calculated total: 0.1 ppm",
    details: {
      calculatedValue: "0.1 ppm",
    },
  },
  {
    ruleId: "ir-004",
    ruleName: "Cadmium (Cd) — Formula Total Max 5 ppm",
    ruleType: "impurity",
    status: "compliant",
    message: "Calculated total: 1.5 ppm",
    details: {
      calculatedValue: "1.5 ppm",
    },
  },
  {
    ruleId: "ir-005",
    ruleName: "1,4-Dioxane — Per RM Max 10 ppm",
    ruleType: "impurity",
    status: "non_compliant",
    message: "Raw material exceeds limit",
    details: {
      failingItems: [
        {
          name: "Sodium Laureth Sulfate",
          casNumber: "68585-34-2",
          actualValue: "18 ppm",
          source: "Surfactant Blend SLS-40 (RM-0892)",
          reason: "1,4-Dioxane content 18 ppm exceeds maximum 10 ppm per raw material",
        },
      ],
    },
  },
  {
    ruleId: "ir-006",
    ruleName: "Nitrosamines (total) — Formula Total Max 50 ppb",
    ruleType: "impurity",
    status: "compliant",
    message: "Below detection limit (<10 ppb)",
    details: {
      calculatedValue: "<10 ppb",
    },
  },

  // Clean Beauty Standard - Warning Rules
  {
    ruleId: "wr-001",
    ruleName: "GMO Alert — Required: Green",
    ruleType: "warning",
    status: "compliant",
    message: "All raw materials have Green GMO status",
  },
  {
    ruleId: "wr-002",
    ruleName: "Animal Testing — Required: Green",
    ruleType: "warning",
    status: "compliant",
    message: "All suppliers certified cruelty-free",
  },

  // Clean Beauty Standard - Origin Rules
  {
    ruleId: "or-001",
    ruleName: "Allow Only: Natural, Plant-derived, Mineral, Biotechnology",
    ruleType: "origin",
    status: "compliant",
    message: "All 28 ingredients from approved origin categories",
  },

  // Clean Beauty Standard - Regulatory Scope
  {
    ruleId: "rs-001-eu",
    ruleName: "European Union (EC 1223/2009)",
    ruleType: "regulatory",
    status: "compliant",
    message: "All substances comply with EU Cosmetics Regulation",
  },
  {
    ruleId: "rs-001-us",
    ruleName: "United States (FDA 21 CFR)",
    ruleType: "regulatory",
    status: "compliant",
    message: "All substances comply with FDA cosmetic regulations",
  },
  {
    ruleId: "rs-001-japan",
    ruleName: "Japan (MHLW Standards)",
    ruleType: "regulatory",
    status: "compliant",
    message: "All substances comply with Japanese cosmetic standards",
  },
  {
    ruleId: "rs-001-korea",
    ruleName: "South Korea (MFDS)",
    ruleType: "regulatory",
    status: "not_verifiable",
    message: "Missing certification data",
    details: {
      missingData: [
        {
          description: "K-Beauty functional cosmetic registration required",
          affectedItem: "Hyaluronic Acid Complex",
        },
        {
          description: "Korean INCI name mapping not available",
          affectedItem: "Proprietary Peptide Blend (RM-3391)",
        },
      ],
    },
  },
]

// ============================================================================
// Helper Functions
// ============================================================================

/**
 * Get all rules for a specific blacklist
 */
export function getRulesForBlacklist(blacklistId: string) {
  return {
    substanceRules: mockSubstanceRules.filter((r) => r.blacklistId === blacklistId),
    impurityRules: mockImpurityRules.filter((r) => r.blacklistId === blacklistId),
    warningRules: mockWarningRules.filter((r) => r.blacklistId === blacklistId),
    originRules: mockOriginRules.filter((r) => r.blacklistId === blacklistId),
    regulatoryScope: mockRegulatoryScopes.find((r) => r.blacklistId === blacklistId),
  }
}

/**
 * Get blacklist by ID
 */
export function getBlacklistById(id: string): Blacklist | undefined {
  return mockBlacklists.find((bl) => bl.id === id)
}

/**
 * Get compliance result by formula and blacklist
 */
export function getComplianceResult(
  formulaId: string,
  blacklistId: string
): ComplianceResult | undefined {
  return mockComplianceResults.find(
    (cr) => cr.formulaId === formulaId && cr.blacklistId === blacklistId
  )
}

/**
 * Get compliance results for a specific blacklist
 */
export function getComplianceResultsForBlacklist(blacklistId: string): ComplianceResult[] {
  return mockComplianceResults.filter((cr) => cr.blacklistId === blacklistId)
}

/**
 * Get detailed rule results for a compliance check
 */
export function getDetailedRuleResults(complianceResultId: string): RuleResult[] {
  // In a real implementation, this would fetch based on the compliance result ID
  // For mock purposes, return all mock rule results
  return mockRuleResults
}

// ============================================================================
// Mock Brand Options (Real Cosmetics Brands)
// ============================================================================

export const mockBrandOptions = [
  { id: "clarins", name: "CLARINS" },
  { id: "lvmh", name: "LVMH" },
  { id: "chanel", name: "CHANEL" },
  { id: "puig", name: "PUIG" },
  { id: "coty", name: "COTY" },
]

// ============================================================================
// Mock Searchable Substances (Real INCI Names with CAS Numbers)
// ============================================================================

export const mockSearchableSubstances = [
  // Common Base Ingredients
  { id: "sub-aqua", name: "Aqua (Water)", casNumber: "7732-18-5" },
  { id: "sub-glycerin", name: "Glycerin", casNumber: "56-81-5" },
  { id: "sub-butylene-glycol", name: "Butylene Glycol", casNumber: "107-88-0" },
  { id: "sub-propanediol", name: "Propanediol", casNumber: "504-63-2" },

  // Surfactants
  { id: "sub-sls", name: "Sodium Lauryl Sulfate", casNumber: "151-21-3", families: ["Sulfates"] },
  { id: "sub-sles", name: "Sodium Laureth Sulfate", casNumber: "68585-34-2", families: ["Sulfates", "PEGs"] },
  { id: "sub-cocamidopropyl", name: "Cocamidopropyl Betaine", casNumber: "61789-40-0" },
  { id: "sub-decyl-glucoside", name: "Decyl Glucoside", casNumber: "68515-73-1" },
  { id: "sub-sodium-cocoyl", name: "Sodium Cocoyl Isethionate", casNumber: "61789-32-0" },

  // Preservatives
  { id: "sub-phenoxyethanol", name: "Phenoxyethanol", casNumber: "122-99-6" },
  { id: "sub-methylparaben", name: "Methylparaben", casNumber: "99-76-3", families: ["Parabens"] },
  { id: "sub-propylparaben", name: "Propylparaben", casNumber: "94-13-3", families: ["Parabens"] },
  { id: "sub-ethylhexylglycerin", name: "Ethylhexylglycerin", casNumber: "70445-33-9" },
  { id: "sub-potassium-sorbate", name: "Potassium Sorbate", casNumber: "24634-61-5" },
  { id: "sub-sodium-benzoate", name: "Sodium Benzoate", casNumber: "532-32-1" },
  { id: "sub-mit", name: "Methylisothiazolinone", casNumber: "2682-20-4", families: ["Formaldehyde Releasers"] },
  { id: "sub-cmit", name: "Methylchloroisothiazolinone", casNumber: "26172-55-4", families: ["Formaldehyde Releasers"] },
  { id: "sub-triclosan", name: "Triclosan", casNumber: "3380-34-5" },

  // UV Filters
  { id: "sub-oxybenzone", name: "Benzophenone-3 (Oxybenzone)", casNumber: "131-57-7" },
  { id: "sub-octinoxate", name: "Ethylhexyl Methoxycinnamate (Octinoxate)", casNumber: "5466-77-3" },
  { id: "sub-octocrylene", name: "Octocrylene", casNumber: "6197-30-4" },
  { id: "sub-avobenzone", name: "Butyl Methoxydibenzoylmethane (Avobenzone)", casNumber: "70356-09-1" },
  { id: "sub-zinc-oxide", name: "Zinc Oxide", casNumber: "1314-13-2" },
  { id: "sub-titanium-dioxide", name: "Titanium Dioxide", casNumber: "13463-67-7" },

  // Silicones
  { id: "sub-dimethicone", name: "Dimethicone", casNumber: "9006-65-9", families: ["Silicones"] },
  { id: "sub-cyclopentasiloxane", name: "Cyclopentasiloxane (D5)", casNumber: "541-02-6", families: ["Silicones"] },
  { id: "sub-cyclohexasiloxane", name: "Cyclohexasiloxane (D6)", casNumber: "540-97-6", families: ["Silicones"] },
  { id: "sub-cyclomethicone", name: "Cyclomethicone", casNumber: "69430-24-6", families: ["Silicones"] },

  // Animal-Derived
  { id: "sub-lanolin", name: "Lanolin", casNumber: "8006-54-0" },
  { id: "sub-beeswax", name: "Cera Alba (Beeswax)", casNumber: "8012-89-3" },
  { id: "sub-carmine", name: "Carmine (CI 75470)", casNumber: "1390-65-4" },
  { id: "sub-collagen", name: "Collagen", casNumber: "9007-34-5" },
  { id: "sub-keratin", name: "Keratin", casNumber: "68238-35-7" },
  { id: "sub-elastin", name: "Elastin", casNumber: "9007-58-3" },
  { id: "sub-squalene", name: "Squalene", casNumber: "111-02-4" },
  { id: "sub-gelatin", name: "Gelatin", casNumber: "9000-70-8" },

  // Antioxidants
  { id: "sub-bht", name: "BHT (Butylated Hydroxytoluene)", casNumber: "128-37-0" },
  { id: "sub-bha", name: "BHA (Butylated Hydroxyanisole)", casNumber: "25013-16-5" },
  { id: "sub-tocopherol", name: "Tocopherol (Vitamin E)", casNumber: "59-02-9" },
  { id: "sub-ascorbic-acid", name: "Ascorbic Acid (Vitamin C)", casNumber: "50-81-7" },

  // Active Ingredients
  { id: "sub-retinol", name: "Retinol", casNumber: "68-26-8" },
  { id: "sub-retinyl-palmitate", name: "Retinyl Palmitate", casNumber: "79-81-2" },
  { id: "sub-tretinoin", name: "Tretinoin (Retinoic Acid)", casNumber: "302-79-4" },
  { id: "sub-hyaluronic-acid", name: "Sodium Hyaluronate", casNumber: "9067-32-7" },
  { id: "sub-niacinamide", name: "Niacinamide", casNumber: "98-92-0" },
  { id: "sub-salicylic-acid", name: "Salicylic Acid", casNumber: "69-72-7" },
  { id: "sub-glycolic-acid", name: "Glycolic Acid", casNumber: "79-14-1" },
  { id: "sub-lactic-acid", name: "Lactic Acid", casNumber: "50-21-5" },
  { id: "sub-cbd", name: "Cannabidiol (CBD)", casNumber: "13956-29-1" },

  // Emulsifiers
  { id: "sub-cetearyl-alcohol", name: "Cetearyl Alcohol", casNumber: "67762-27-0" },
  { id: "sub-cetyl-alcohol", name: "Cetyl Alcohol", casNumber: "36653-82-4" },
  { id: "sub-stearic-acid", name: "Stearic Acid", casNumber: "57-11-4" },

  // PFAS Compounds
  { id: "sub-ptfe", name: "PTFE (Polytetrafluoroethylene)", casNumber: "9002-84-0", families: ["PFAS"] },
  { id: "sub-perfluorodecalin", name: "Perfluorodecalin", casNumber: "306-94-5", families: ["PFAS"] },

  // Petrolatum
  { id: "sub-petrolatum", name: "Petrolatum", casNumber: "8009-03-8", families: ["Mineral Oil Derivatives"] },
  { id: "sub-mineral-oil", name: "Paraffinum Liquidum (Mineral Oil)", casNumber: "8042-47-5", families: ["Mineral Oil Derivatives"] },

  // ============================================================================
  // Additional substances for Clarins V23 Blacklist
  // ============================================================================

  // Emollients/Skin Conditioning
  { id: "sub-isopropyl-myristate", name: "Isopropyl Myristate", casNumber: "110-27-0" },
  { id: "sub-peanut-oil", name: "Arachis Hypogaea (Peanut) Oil", casNumber: "8002-03-7" },

  // pH Adjusters/Neutralizers
  { id: "sub-triethanolamine", name: "Triethanolamine", casNumber: "102-71-6" },
  { id: "sub-aminomethyl-propanol", name: "Aminomethyl Propanol", casNumber: "124-68-5" },

  // UV Filters/Sunscreens
  { id: "sub-benzophenone-1", name: "Benzophenone-1", casNumber: "131-56-6" },
  { id: "sub-benzophenone-2", name: "Benzophenone-2", casNumber: "131-55-5" },
  { id: "sub-benzophenone-4", name: "Benzophenone-4", casNumber: "4065-45-6" },
  { id: "sub-homosalate", name: "Homosalate", casNumber: "118-56-9" },

  // Plasticizers/Solvents
  { id: "sub-diethyl-phthalate", name: "Diethyl Phthalate", casNumber: "84-66-2" },
  { id: "sub-hexylene-glycol", name: "Hexylene Glycol", casNumber: "107-41-5" },

  // Preservatives
  { id: "sub-chlorphenesin", name: "Chlorphenesin", casNumber: "104-29-0" },

  // Colorants/Minerals
  { id: "sub-talc", name: "Talc", casNumber: "14807-96-6" },
  { id: "sub-ci-60730", name: "CI 60730 (Acid Violet 43)", casNumber: "4430-18-6" },
  { id: "sub-indian-mica", name: "Mica (Natural - India Origin)", casNumber: "12001-26-2" },
  { id: "sub-titanium-dioxide-anatase", name: "Titanium Dioxide (Anatase Form)", casNumber: "13463-67-7" },

  // Synthetic Glycols (specific forms)
  { id: "sub-butylene-glycol-synthetic", name: "Butylene Glycol (Synthetic)", casNumber: "107-88-0" },
  { id: "sub-propylene-glycol-synthetic", name: "Propylene Glycol (Synthetic)", casNumber: "57-55-6" },
  { id: "sub-pentylene-glycol-synthetic", name: "Pentylene Glycol (Synthetic)", casNumber: "5343-92-0" },

  // Aluminum Compounds
  { id: "sub-aluminum-chlorohydrate", name: "Aluminum Chlorohydrate", casNumber: "1327-41-9" },

  // Fragrance Substances (CAS 4)
  { id: "sub-lilial", name: "Lilial (Butylphenyl Methylpropional)", casNumber: "80-54-6" },
  { id: "sub-bourgeonal", name: "Bourgeonal", casNumber: "18127-01-0" },
  { id: "sub-silvial", name: "Silvial", casNumber: "67801-65-4" },
  { id: "sub-cyclamen-aldehyde", name: "Cyclamen Aldehyde", casNumber: "103-95-7" },
  { id: "sub-castoreum", name: "Castoreum", casNumber: "8023-98-1" },
  { id: "sub-civet", name: "Civet (Zibethum)", casNumber: "68916-26-7" },
  { id: "sub-camphor", name: "Camphor", casNumber: "76-22-2" },
  { id: "sub-eucalyptol", name: "Eucalyptol", casNumber: "470-82-6" },
  { id: "sub-menthol", name: "Menthol", casNumber: "89-78-1" },
  { id: "sub-thymol", name: "Thymol", casNumber: "89-83-8" },
  { id: "sub-heliotropine", name: "Heliotropine (Piperonal)", casNumber: "120-57-0" },
  { id: "sub-acetophenone", name: "Acetophenone", casNumber: "98-86-2" },
  { id: "sub-benzaldehyde", name: "Benzaldehyde", casNumber: "100-52-7" },
  { id: "sub-cuminaldehyde", name: "Cuminaldehyde", casNumber: "122-03-2" },
  { id: "sub-p-cymene", name: "p-Cymene", casNumber: "99-87-6" },
  { id: "sub-majantol", name: "Majantol", casNumber: "103694-68-4" },
  { id: "sub-rosacetol", name: "Rosacetol", casNumber: "70788-30-6" },
  { id: "sub-myrcene-synthetic", name: "Myrcene (Synthetic)", casNumber: "123-35-3" },
  { id: "sub-helional", name: "Helional", casNumber: "1205-17-0" },
  { id: "sub-methyl-salicylate", name: "Methyl Salicylate", casNumber: "119-36-8" },
]

// ============================================================================
// Mock Searchable Impurities (Heavy Metals and Contaminants)
// ============================================================================

export const mockSearchableImpurities = [
  // Heavy Metals
  { id: "imp-lead", name: "Lead (Pb)", casNumber: "7439-92-1" },
  { id: "imp-arsenic", name: "Arsenic (As)", casNumber: "7440-38-2" },
  { id: "imp-mercury", name: "Mercury (Hg)", casNumber: "7439-97-6" },
  { id: "imp-cadmium", name: "Cadmium (Cd)", casNumber: "7440-43-9" },
  { id: "imp-chromium", name: "Chromium (Cr)", casNumber: "7440-47-3" },
  { id: "imp-chromium-vi", name: "Chromium VI (Hexavalent)", casNumber: "18540-29-9" },
  { id: "imp-nickel", name: "Nickel (Ni)", casNumber: "7440-02-0" },
  { id: "imp-antimony", name: "Antimony (Sb)", casNumber: "7440-36-0" },
  { id: "imp-cobalt", name: "Cobalt (Co)", casNumber: "7440-48-4" },
  { id: "imp-selenium", name: "Selenium (Se)", casNumber: "7782-49-2" },
  { id: "imp-barium", name: "Barium (Ba)", casNumber: "7440-39-3" },

  // Organic Contaminants
  { id: "imp-dioxane", name: "1,4-Dioxane", casNumber: "123-91-1" },
  { id: "imp-nitrosamines", name: "Nitrosamines (total)", casNumber: "N/A" },
  { id: "imp-formaldehyde", name: "Formaldehyde", casNumber: "50-00-0" },
  { id: "imp-benzene", name: "Benzene", casNumber: "71-43-2" },
  { id: "imp-ethylene-oxide", name: "Ethylene Oxide", casNumber: "75-21-8" },
  { id: "imp-hydroquinone", name: "Hydroquinone", casNumber: "123-31-9" },

  // Microbial Contaminants
  { id: "imp-aerobic-bacteria", name: "Total Aerobic Microbial Count", casNumber: "N/A" },
  { id: "imp-yeast-mold", name: "Yeast and Mold Count", casNumber: "N/A" },
  { id: "imp-pseudomonas", name: "Pseudomonas aeruginosa", casNumber: "N/A" },
  { id: "imp-staph", name: "Staphylococcus aureus", casNumber: "N/A" },
  { id: "imp-ecoli", name: "Escherichia coli", casNumber: "N/A" },

  // Additional impurities for Clarins V23 Blacklist
  { id: "imp-chromium-iii", name: "Chromium III", casNumber: "16065-83-1" },
  { id: "imp-chromium-total", name: "Chromium (Total)", casNumber: "7440-47-3" },
  { id: "imp-phenol", name: "Phenol", casNumber: "108-95-2" },
  { id: "imp-methanol", name: "Methanol (Residual)", casNumber: "67-56-1" },
  { id: "imp-acrylamide", name: "Acrylamide (Free)", casNumber: "79-06-1" },
  { id: "imp-secondary-amines", name: "Secondary Amines (Total)", casNumber: "N/A" },
  { id: "imp-furocoumarins", name: "Furocoumarins (Total)", casNumber: "N/A" },
  { id: "imp-d4-cyclotetrasiloxane", name: "D4 Cyclotetrasiloxane", casNumber: "556-67-2" },
]

// ============================================================================
// Mock Formulas (for Compliance Check Selection)
// ============================================================================

export const mockFormulas = [
  {
    id: "formula-001",
    name: "Hydrating Face Cream - Hyaluronic Boost",
    version: "2.3",
    status: "active",
    productType: "Face Cream",
    lastModified: "2024-11-20T10:00:00Z",
  },
  {
    id: "formula-002",
    name: "Baby Gentle Wash - Sensitive",
    version: "1.5",
    status: "active",
    productType: "Baby Care",
    lastModified: "2024-11-18T14:30:00Z",
  },
  {
    id: "formula-003",
    name: "Anti-Aging Serum - Collagen Boost",
    version: "3.1",
    status: "active",
    productType: "Serum",
    lastModified: "2024-11-15T09:00:00Z",
  },
  {
    id: "formula-004",
    name: "Ocean Protect SPF 50 Sunscreen",
    version: "2.0",
    status: "active",
    productType: "Suncare",
    lastModified: "2024-11-22T16:00:00Z",
  },
  {
    id: "formula-005",
    name: "Volumizing Mascara - Intense Black",
    version: "1.2",
    status: "active",
    productType: "Eye Makeup",
    lastModified: "2024-11-10T11:45:00Z",
  },
  {
    id: "formula-006",
    name: "Moisturizing Lipstick - Rose Petal",
    version: "1.8",
    status: "active",
    productType: "Lip Color",
    lastModified: "2024-11-05T08:30:00Z",
  },
  {
    id: "formula-007",
    name: "Purifying Clay Mask - Deep Cleanse",
    version: "2.1",
    status: "active",
    productType: "Face Mask",
    lastModified: "2024-11-01T13:15:00Z",
  },
  {
    id: "formula-008",
    name: "Nourishing Hair Oil - Argan Blend",
    version: "1.4",
    status: "active",
    productType: "Hair Care",
    lastModified: "2024-10-28T10:00:00Z",
  },
]
