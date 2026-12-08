/**
 * FormulaWorkspace Mock Data
 *
 * Données mock réalistes pour le module de formulation cosmétique.
 * Formule: MASCARA VOLUME INTENSE - Formule professionnelle complète
 */

import type {
  Trial,
  FormulaItem,
  PhaseInfo,
  ComplianceAlert,
  ComplianceCheck,
  OperatingInstruction,
  RawMaterialSearchResult,
  Brand,
  Project,
  FormulationRoute,
  Site,
  Batch,
  Blacklist,
} from "../types"

// ============================================
// HIERARCHY DATA - Brand > Project > Route > Site > Trial > Batch
// ============================================

export const MOCK_BRANDS: Brand[] = [
  { id: "brand-001", code: "CP", name: "Genericorg Portfolio" },
  { id: "brand-002", code: "LX", name: "LUXE COSMETICS" },
  { id: "brand-003", code: "NB", name: "NATURAL BEAUTY" },
]

export const MOCK_PROJECTS: Project[] = [
  {
    id: "proj-001",
    code: "MASV8775",
    name: "Mascara Volume",
    brandId: "brand-001",
    description: "High-impact volumizing mascara line",
    createdDate: "2024-09-15T10:00:00Z",
  },
  {
    id: "proj-002",
    code: "MASV8780",
    name: "MASCARA WATERPROOF",
    brandId: "brand-001",
    description: "Waterproof mascara collection",
    createdDate: "2024-10-01T09:30:00Z",
  },
  {
    id: "proj-003",
    code: "LIP2024",
    name: "LIPSTICK COLLECTION 2024",
    brandId: "brand-002",
    description: "New lipstick line for 2024",
    createdDate: "2024-08-20T14:00:00Z",
  },
  {
    id: "proj-004",
    code: "SHAO9381",
    name: "FARD À PAUPIÈRES COLLECTION",
    brandId: "brand-001",
    description: "Premium eyeshadow collection - Clarins blacklist test formula",
    createdDate: "2024-11-01T08:00:00Z",
  },
]

export const MOCK_ROUTES: FormulationRoute[] = [
  {
    id: "route-001",
    code: "MASV8775-T1-BL",
    name: "Mascara Volume - Text.1 - Blue",
    projectId: "proj-001",
    shadeCode: "01.BLUE",
    formulaCode: "MA234001H1_00500101",
  },
  {
    id: "route-002",
    code: "MASV8775-T1-BK",
    name: "Mascara Volume - Text.1 - Black",
    projectId: "proj-001",
    shadeCode: "02.BLACK",
    formulaCode: "MA234001H2_00500102",
  },
  {
    id: "route-003",
    code: "MASV8775-T2-BL",
    name: "Mascara Volume - Text.2 - Blue",
    projectId: "proj-001",
    shadeCode: "03.BLUE",
    formulaCode: "MA234001H3_00500103",
  },
  {
    id: "route-004",
    code: "MASV8780-1",
    name: "Main Route",
    projectId: "proj-002",
    formulaCode: "MA234002H1_00500201",
  },
  {
    id: "route-005",
    code: "SHAO9381-2",
    name: "Eyeshadow Bronze",
    projectId: "proj-004",
    shadeCode: "BRONZE-01",
    formulaCode: "SHA9381H2_00400201",
  },
]

export const MOCK_SITES: Site[] = [
  { id: "site-paris", code: "PAR", name: "Paris Lab", city: "Paris", country: "France" },
  { id: "site-lyon", code: "LYO", name: "Lyon Production", city: "Lyon", country: "France" },
  { id: "site-milan", code: "MIL", name: "Milano R&D", city: "Milan", country: "Italy" },
  { id: "site-rome", code: "ROM", name: "Roma Factory", city: "Rome", country: "Italy" },
  { id: "site-barcelona", code: "BCN", name: "Barcelona Lab", city: "Barcelona", country: "Spain" },
]

export const MOCK_BATCHES: Batch[] = [
  {
    id: "batch-001",
    code: "MA24001H_6930101",
    trialId: "trial-001",
    quantity: 100,
    unit: "g",
    status: "completed",
    manufacturingDate: "2024-11-20T08:00:00Z",
  },
  {
    id: "batch-002",
    code: "MA24001H_6930102",
    trialId: "trial-001",
    quantity: 500,
    unit: "g",
    status: "in_progress",
    manufacturingDate: "2024-11-24T09:00:00Z",
  },
  {
    id: "batch-003",
    code: "MA24001H_6930103",
    trialId: "trial-001",
    quantity: 1,
    unit: "kg",
    status: "planned",
  },
]

// ============================================
// FORMULA ITEMS - Ingrédients réalistes
// ============================================

const MOCK_FORMULA_ITEMS: FormulaItem[] = [
  // ============ PHASE A - Phase Aqueuse ============
  {
    id: "item-001",
    displayOrder: 1,
    phase: "A",
    phaseOrder: 1,
    rawMaterialId: "rm-001",
    rawMaterialCode: "RM001",
    rawMaterialName: "DEIONIZED WATER",
    inciName: "AQUA",
    percentage: 45.0,
    costPerKg: 0.5,
    lineCost: 0.225,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-001",
    lifecycleStatus: "authorized",
  },
  {
    id: "item-002",
    displayOrder: 2,
    phase: "A",
    phaseOrder: 2,
    rawMaterialId: "rm-002",
    rawMaterialCode: "RM045",
    rawMaterialName: "GLYCERIN USP",
    inciName: "GLYCERIN",
    percentage: 5.0,
    costPerKg: 3.2,
    lineCost: 0.16,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-045",
    lifecycleStatus: "authorized",
  },
  {
    id: "item-003",
    displayOrder: 3,
    phase: "A",
    phaseOrder: 3,
    rawMaterialId: "rm-003",
    rawMaterialCode: "RM078",
    rawMaterialName: "XANTHAN GUM CLEAR",
    inciName: "XANTHAN GUM",
    percentage: 0.3,
    costPerKg: 25.0,
    lineCost: 0.075,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-078",
    lifecycleStatus: "experimental",
  },
  {
    id: "item-004",
    displayOrder: 4,
    phase: "A",
    phaseOrder: 4,
    rawMaterialId: "rm-004",
    rawMaterialCode: "RM112",
    rawMaterialName: "D-PANTHENOL 75%",
    inciName: "PANTHENOL",
    percentage: 0.5,
    costPerKg: 45.0,
    lineCost: 0.225,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-112",
    lifecycleStatus: "authorized",
  },

  // ============ PHASE B - Phase Huileuse ============
  {
    id: "item-005",
    displayOrder: 5,
    phase: "B",
    phaseOrder: 1,
    rawMaterialId: "rm-005",
    rawMaterialCode: "RM230",
    rawMaterialName: "CETEARYL ALCOHOL NF",
    inciName: "CETEARYL ALCOHOL",
    percentage: 3.5,
    costPerKg: 8.5,
    lineCost: 0.2975,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-230",
    lifecycleStatus: "authorized",
  },
  {
    id: "item-006",
    displayOrder: 6,
    phase: "B",
    phaseOrder: 2,
    rawMaterialId: "rm-006",
    rawMaterialCode: "RM245",
    rawMaterialName: "STEARIC ACID TRIPLE PRESSED",
    inciName: "STEARIC ACID",
    percentage: 2.0,
    costPerKg: 4.2,
    lineCost: 0.084,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-245",
    lifecycleStatus: "restricted",
  },
  {
    id: "item-007",
    displayOrder: 7,
    phase: "B",
    phaseOrder: 3,
    rawMaterialId: "rm-007",
    rawMaterialCode: "RM267",
    rawMaterialName: "BEESWAX WHITE",
    inciName: "CERA ALBA",
    percentage: 8.0,
    costPerKg: 18.0,
    lineCost: 1.44,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-267",
    lifecycleStatus: "authorized",
  },
  {
    id: "item-008",
    displayOrder: 8,
    phase: "B",
    phaseOrder: 4,
    rawMaterialId: "rm-008",
    rawMaterialCode: "RM289",
    rawMaterialName: "CARNAUBA WAX T1",
    inciName: "COPERNICIA CERIFERA CERA",
    percentage: 5.0,
    costPerKg: 35.0,
    lineCost: 1.75,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-289",
  },
  {
    id: "item-009",
    displayOrder: 9,
    phase: "B",
    phaseOrder: 5,
    rawMaterialId: "rm-009",
    rawMaterialCode: "RM301",
    rawMaterialName: "CASTOR OIL REFINED",
    inciName: "RICINUS COMMUNIS SEED OIL",
    percentage: 10.0,
    costPerKg: 6.8,
    lineCost: 0.68,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-301",
  },

  // ============ PHASE C - Actifs & Conservateurs ============
  {
    id: "item-010",
    displayOrder: 10,
    phase: "C",
    phaseOrder: 1,
    rawMaterialId: "rm-010",
    rawMaterialCode: "RM410",
    rawMaterialName: "TOCOPHEROL MIXED 70%",
    inciName: "TOCOPHEROL",
    percentage: 0.2,
    costPerKg: 120.0,
    lineCost: 0.24,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-410",
  },
  {
    id: "item-011",
    displayOrder: 11,
    phase: "C",
    phaseOrder: 2,
    rawMaterialId: "rm-011",
    rawMaterialCode: "RM425",
    rawMaterialName: "PHENOXYETHANOL & ETHYLHEXYLGLYCERIN",
    inciName: "PHENOXYETHANOL",
    inciComposition: [
      { id: "inci-011-1", inciName: "PHENOXYETHANOL", percentage: 90.0, casNumber: "122-99-6" },
      { id: "inci-011-2", inciName: "ETHYLHEXYLGLYCERIN", percentage: 10.0, casNumber: "70445-33-9" },
    ],
    percentage: 1.0,
    costPerKg: 28.0,
    lineCost: 0.28,
    alerts: [
      {
        id: "alert-011-1",
        type: "warning",
        category: "restricted",
        message: "Phenoxyethanol limited to 1% in EU (Annex V/32)",
        regulation: "EU Reg 1223/2009",
        maxAllowed: 1.0,
      },
    ],
    isPremix: false,
    lotNumber: "L23-425",
    lifecycleStatus: "restricted",
  },
  {
    id: "item-012",
    displayOrder: 12,
    phase: "C",
    phaseOrder: 3,
    rawMaterialId: "rm-012",
    rawMaterialCode: "RM440",
    rawMaterialName: "FRAGRANCE MASCARA TYPE",
    inciName: "PARFUM",
    percentage: 0.3,
    costPerKg: 85.0,
    lineCost: 0.255,
    alerts: [
      {
        id: "alert-012-1",
        type: "info",
        category: "allergen",
        message: "Contains potential allergens (IFRA declaration required)",
      },
    ],
    isPremix: false,
    lotNumber: "L23-440",
  },

  // ============ PHASE D - Pigments ============
  {
    id: "item-013",
    displayOrder: 13,
    phase: "D",
    phaseOrder: 1,
    rawMaterialId: "rm-013",
    rawMaterialCode: "RM555",
    rawMaterialName: "IRON OXIDE BLACK CI 77499",
    inciName: "CI 77499",
    percentage: 12.0,
    costPerKg: 22.0,
    lineCost: 2.64,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-555",
  },
  {
    id: "item-014",
    displayOrder: 14,
    phase: "D",
    phaseOrder: 2,
    rawMaterialId: "rm-014",
    rawMaterialCode: "RM560",
    rawMaterialName: "IRON OXIDE RED CI 77491",
    inciName: "CI 77491",
    percentage: 2.0,
    costPerKg: 24.0,
    lineCost: 0.48,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-560",
  },
  {
    id: "item-015",
    displayOrder: 15,
    phase: "D",
    phaseOrder: 3,
    rawMaterialId: "rm-015",
    rawMaterialCode: "RM580",
    rawMaterialName: "ULTRAMARINES BLUE CI 77007",
    inciName: "CI 77007",
    percentage: 0.7,
    costPerKg: 35.0,
    lineCost: 0.245,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-580",
  },

  // ============ Ingrédient avec alerte BLACKLIST (pour test) ============
  {
    id: "item-016",
    displayOrder: 16,
    phase: "D",
    phaseOrder: 4,
    rawMaterialId: "rm-016",
    rawMaterialCode: "RM599",
    rawMaterialName: "CARBON BLACK CI 77266 (NANO)",
    inciName: "CI 77266 [NANO]",
    percentage: 3.5,
    costPerKg: 45.0,
    lineCost: 1.575,
    alerts: [
      {
        id: "alert-016-1",
        type: "error",
        category: "restricted",
        message: "CI 77266 [nano] restricted in leave-on products - check product type",
        regulation: "EU Reg 2022/1176",
        maxAllowed: 10.0,
      },
    ],
    isPremix: false,
    lotNumber: "L23-599",
    lifecycleStatus: "experimental",
  },

  // ============ Ingrédient sans prix (pour test) ============
  {
    id: "item-017",
    displayOrder: 17,
    phase: "C",
    phaseOrder: 4,
    rawMaterialId: "rm-017",
    rawMaterialCode: "RM450",
    rawMaterialName: "KERATIN HYDROLYZED",
    inciName: "HYDROLYZED KERATIN",
    percentage: 1.0,
    costPerKg: null,
    lineCost: null,
    alerts: [
      {
        id: "alert-017-1",
        type: "warning",
        category: "missing_price",
        message: "Price not available - cost calculation incomplete",
      },
    ],
    isPremix: false,
    lotNumber: "L23-450",
  },
]

// ============================================
// EYESHADOW FORMULA ITEMS - SHAO9381-2 (from PDF Example)
// Fard à paupières avec MICA et TRIMETHYLSILOXYSILICATE
// Formula designed to FAIL Clarins Sept 2023 V3 blacklist
// ============================================

const MOCK_EYESHADOW_FORMULA_ITEMS: FormulaItem[] = [
  // ============ PHASE A - Binders & Silicones ============
  {
    id: "es-item-001",
    displayOrder: 1,
    phase: "A",
    phaseOrder: 1,
    rawMaterialId: "rm-es-001",
    rawMaterialCode: "RM701",
    rawMaterialName: "DIMETHICONE HIGH VISCOSITY",
    inciName: "DIMETHICONE",
    percentage: 8.0,
    costPerKg: 14.5,
    lineCost: 1.16,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-701",
    // Impurity contribution: As: 0.15 ppm, Sb: 0.08 ppm, Cd: 0.05 ppm
  },
  {
    id: "es-item-002",
    displayOrder: 2,
    phase: "A",
    phaseOrder: 2,
    rawMaterialId: "rm-es-002",
    rawMaterialCode: "RM702",
    rawMaterialName: "TRIMETHYLSILOXYSILICATE RESIN",
    inciName: "TRIMETHYLSILOXYSILICATE",
    percentage: 12.0,
    costPerKg: 35.0,
    lineCost: 4.2,
    alerts: [
      {
        id: "alert-es-002-1",
        type: "error",
        category: "blacklist",
        message: "BLACKLIST FAIL: Clarins Sept 2023 V3 - Trimethylsiloxysilicate is prohibited (0% max)",
        regulation: "Clarins Internal Policy",
      },
    ],
    isPremix: false,
    lotNumber: "L23-702",
    // Impurity contribution: As: 0.25 ppm, Sb: 0.12 ppm, Cd: 0.08 ppm
  },
  {
    id: "es-item-003",
    displayOrder: 3,
    phase: "A",
    phaseOrder: 3,
    rawMaterialId: "rm-es-003",
    rawMaterialCode: "RM703",
    rawMaterialName: "ISODODECANE",
    inciName: "ISODODECANE",
    percentage: 15.0,
    costPerKg: 8.2,
    lineCost: 1.23,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-703",
    // Impurity contribution: As: 0.02 ppm, Sb: 0.01 ppm, Cd: 0.01 ppm
  },

  // ============ PHASE B - Pigments & Micas ============
  {
    id: "es-item-004",
    displayOrder: 4,
    phase: "B",
    phaseOrder: 1,
    rawMaterialId: "rm-es-004",
    rawMaterialCode: "RM704",
    rawMaterialName: "MICA NATURAL WHITE",
    inciName: "MICA",
    percentage: 25.0,
    costPerKg: 18.0,
    lineCost: 4.5,
    alerts: [
      {
        id: "alert-es-004-1",
        type: "error",
        category: "blacklist",
        message: "BLACKLIST FAIL: Clarins Sept 2023 V3 - Mica is prohibited (0% max)",
        regulation: "Clarins Internal Policy",
      },
    ],
    isPremix: false,
    lotNumber: "L23-704",
    // Impurity contribution: As: 1.8 ppm (HIGH), Sb: 0.85 ppm, Cd: 0.92 ppm
  },
  {
    id: "es-item-005",
    displayOrder: 5,
    phase: "B",
    phaseOrder: 2,
    rawMaterialId: "rm-es-005",
    rawMaterialCode: "RM705",
    rawMaterialName: "SYNTHETIC FLUORPHLOGOPITE",
    inciName: "SYNTHETIC FLUORPHLOGOPITE",
    percentage: 10.0,
    costPerKg: 45.0,
    lineCost: 4.5,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-705",
    // Impurity contribution: As: 0.35 ppm, Sb: 0.22 ppm, Cd: 0.18 ppm
  },
  {
    id: "es-item-006",
    displayOrder: 6,
    phase: "B",
    phaseOrder: 3,
    rawMaterialId: "rm-es-006",
    rawMaterialCode: "RM706",
    rawMaterialName: "IRON OXIDE BROWN CI 77491/77492/77499",
    inciName: "CI 77491, CI 77492, CI 77499",
    percentage: 8.0,
    costPerKg: 28.0,
    lineCost: 2.24,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-706",
    // Impurity contribution: As: 0.65 ppm, Sb: 0.18 ppm, Cd: 0.25 ppm
  },
  {
    id: "es-item-007",
    displayOrder: 7,
    phase: "B",
    phaseOrder: 4,
    rawMaterialId: "rm-es-007",
    rawMaterialCode: "RM707",
    rawMaterialName: "TITANIUM DIOXIDE COATED CI 77891",
    inciName: "CI 77891",
    percentage: 5.0,
    costPerKg: 22.0,
    lineCost: 1.1,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-707",
    // Impurity contribution: As: 0.28 ppm, Sb: 0.15 ppm, Cd: 0.12 ppm
  },
  {
    id: "es-item-008",
    displayOrder: 8,
    phase: "B",
    phaseOrder: 5,
    rawMaterialId: "rm-es-008",
    rawMaterialCode: "RM708",
    rawMaterialName: "PEARL PIGMENT GOLD",
    inciName: "MICA, CI 77891, CI 77491",
    percentage: 4.0,
    costPerKg: 85.0,
    lineCost: 3.4,
    alerts: [
      {
        id: "alert-es-008-1",
        type: "error",
        category: "blacklist",
        message: "BLACKLIST FAIL: Contains MICA - Clarins Sept 2023 V3 prohibits Mica",
        regulation: "Clarins Internal Policy",
      },
    ],
    isPremix: false,
    lotNumber: "L23-708",
    // Impurity contribution: As: 0.18 ppm, Sb: 0.08 ppm, Cd: 0.10 ppm
  },

  // ============ PHASE C - Emollients & Oils ============
  {
    id: "es-item-009",
    displayOrder: 9,
    phase: "C",
    phaseOrder: 1,
    rawMaterialId: "rm-es-009",
    rawMaterialCode: "RM709",
    rawMaterialName: "OCTYLDODECANOL",
    inciName: "OCTYLDODECANOL",
    percentage: 5.0,
    costPerKg: 12.0,
    lineCost: 0.6,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-709",
  },
  {
    id: "es-item-010",
    displayOrder: 10,
    phase: "C",
    phaseOrder: 2,
    rawMaterialId: "rm-es-010",
    rawMaterialCode: "RM710",
    rawMaterialName: "CAPRYLIC/CAPRIC TRIGLYCERIDE",
    inciName: "CAPRYLIC/CAPRIC TRIGLYCERIDE",
    percentage: 4.0,
    costPerKg: 8.5,
    lineCost: 0.34,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-710",
  },
  {
    id: "es-item-011",
    displayOrder: 11,
    phase: "C",
    phaseOrder: 3,
    rawMaterialId: "rm-es-011",
    rawMaterialCode: "RM711",
    rawMaterialName: "SQUALANE OLIVE DERIVED",
    inciName: "SQUALANE",
    percentage: 2.0,
    costPerKg: 55.0,
    lineCost: 1.1,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-711",
  },

  // ============ PHASE D - Actives & Additives ============
  {
    id: "es-item-012",
    displayOrder: 12,
    phase: "D",
    phaseOrder: 1,
    rawMaterialId: "rm-es-012",
    rawMaterialCode: "RM712",
    rawMaterialName: "TOCOPHERYL ACETATE",
    inciName: "TOCOPHERYL ACETATE",
    percentage: 0.5,
    costPerKg: 48.0,
    lineCost: 0.24,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-712",
  },
  {
    id: "es-item-013",
    displayOrder: 13,
    phase: "D",
    phaseOrder: 2,
    rawMaterialId: "rm-es-013",
    rawMaterialCode: "RM713",
    rawMaterialName: "SILICA MICROSPHERES",
    inciName: "SILICA",
    percentage: 1.0,
    costPerKg: 32.0,
    lineCost: 0.32,
    alerts: [],
    isPremix: false,
    lotNumber: "L23-713",
    // Impurity contribution: As: 0.12 ppm, Sb: 0.02 ppm, Cd: 0.04 ppm
  },
  {
    id: "es-item-014",
    displayOrder: 14,
    phase: "D",
    phaseOrder: 3,
    rawMaterialId: "rm-es-014",
    rawMaterialCode: "RM714",
    rawMaterialName: "ZINC STEARATE",
    inciName: "ZINC STEARATE",
    percentage: 0.3,
    costPerKg: 15.0,
    lineCost: 0.045,
    alerts: [
      {
        id: "alert-es-014-1",
        type: "warning",
        category: "cmr",
        message: "CMR Warning: Raw material has CMR red alert flag",
      },
    ],
    isPremix: false,
    lotNumber: "L23-714",
  },
  {
    id: "es-item-015",
    displayOrder: 15,
    phase: "D",
    phaseOrder: 4,
    rawMaterialId: "rm-es-015",
    rawMaterialCode: "RM715",
    rawMaterialName: "MAGNESIUM MYRISTATE",
    inciName: "MAGNESIUM MYRISTATE",
    percentage: 0.2,
    costPerKg: 28.0,
    lineCost: 0.056,
    alerts: [
      {
        id: "alert-es-015-1",
        type: "warning",
        category: "cmr",
        message: "CMR Warning: Raw material has CMR red alert flag",
      },
    ],
    isPremix: false,
    lotNumber: "L23-715",
  },
]

// Eyeshadow Phase Info
const MOCK_EYESHADOW_PHASES: PhaseInfo[] = [
  {
    name: "A",
    displayOrder: 1,
    totalPercentage: 35.0,
    itemCount: 3,
    isCollapsed: false,
  },
  {
    name: "B",
    displayOrder: 2,
    totalPercentage: 52.0,
    itemCount: 5,
    isCollapsed: false,
  },
  {
    name: "C",
    displayOrder: 3,
    totalPercentage: 11.0,
    itemCount: 3,
    isCollapsed: false,
  },
  {
    name: "D",
    displayOrder: 4,
    totalPercentage: 2.0,
    itemCount: 4,
    isCollapsed: false,
  },
]

// Eyeshadow Compliance Alerts (Clarins Blacklist Failures)
const MOCK_EYESHADOW_COMPLIANCE_ALERTS: ComplianceAlert[] = [
  {
    id: "es-comp-alert-001",
    severity: "error",
    title: "BLACKLIST FAIL: MICA Prohibited",
    description: "Clarins Sept 2023 V3 prohibits MICA (max concentration = 0%). Found in MICA NATURAL WHITE (25%) and PEARL PIGMENT GOLD (4%)",
    affectedItems: ["es-item-004", "es-item-008"],
    regulation: "Clarins Internal Policy",
    actionRequired: "Replace MICA with synthetic fluorphlogopite or other approved alternatives",
  },
  {
    id: "es-comp-alert-002",
    severity: "error",
    title: "BLACKLIST FAIL: TRIMETHYLSILOXYSILICATE Prohibited",
    description: "Clarins Sept 2023 V3 prohibits Trimethylsiloxysilicate (max concentration = 0%). Found at 12%",
    affectedItems: ["es-item-002"],
    regulation: "Clarins Internal Policy",
    actionRequired: "Replace with approved silicone resin alternatives",
  },
  {
    id: "es-comp-alert-003",
    severity: "error",
    title: "IMPURITY FAIL: Arsenic Exceeds Limit",
    description: "Total Arsenic impurity is 3.8365 ppm (limit: ≤ 2 ppm). Main contributors: MICA NATURAL WHITE (1.8 ppm), Iron Oxides (0.65 ppm)",
    affectedItems: ["es-item-004", "es-item-006"],
    regulation: "Clarins Internal Policy",
    actionRequired: "Source lower-impurity MICA or reduce MICA concentration",
  },
  {
    id: "es-comp-alert-004",
    severity: "warning",
    title: "CMR Alert: 2 Raw Materials Flagged",
    description: "2 raw materials have CMR (Carcinogenic, Mutagenic, Reprotoxic) red alert flags requiring review",
    affectedItems: ["es-item-014", "es-item-015"],
    regulation: "Clarins Internal Policy",
    actionRequired: "Review CMR documentation and confirm compliance or reformulate",
  },
]

// Eyeshadow Compliance Checks
const MOCK_EYESHADOW_COMPLIANCE_CHECKS: ComplianceCheck[] = [
  {
    id: "es-check-001",
    type: "blacklist",
    label: "Clarins Sept 2023 V3",
    status: "fail",
    score: 35,
    message: "3 FAIL: MICA, TRIMETHYLSILOXYSILICATE, Arsenic >2ppm",
    details: "Formula fails Clarins blacklist on substance and impurity rules. 4 total violations detected.",
  },
  {
    id: "es-check-002",
    type: "impurity",
    label: "Heavy Metals Check",
    status: "fail",
    message: "Arsenic: 3.8365 ppm (FAIL >2ppm) | Antimony: 1.6815 ppm (PASS) | Cadmium: 1.8455 ppm (PASS)",
    details: "Arsenic level exceeds Clarins limit of 2 ppm. Main contributor: MICA NATURAL WHITE",
  },
  {
    id: "es-check-003",
    type: "cmr",
    label: "CMR Substances",
    status: "warning",
    message: "2 raw materials have CMR red alert flag",
    details: "ZINC STEARATE and MAGNESIUM MYRISTATE require CMR compliance review",
  },
  {
    id: "es-check-004",
    type: "iso_16128",
    label: "ISO 16128 Natural Origin",
    status: "pass",
    score: 45.2,
    message: "45.2% natural origin index",
    details: "Eyeshadow formula has moderate natural origin content",
  },
  {
    id: "es-check-005",
    type: "cosmos",
    label: "COSMOS Organic",
    status: "disabled",
    message: "Cannot evaluate - formula contains non-COSMOS ingredients",
    details: "TRIMETHYLSILOXYSILICATE, DIMETHICONE, synthetic pigments are not COSMOS approved",
  },
]

// Eyeshadow Operating Instructions
const MOCK_EYESHADOW_OPERATING_INSTRUCTIONS: OperatingInstruction[] = [
  {
    id: "es-op-001",
    phase: "A",
    procedureSteps: `<p>1. Combine Dimethicone and Trimethylsiloxysilicate in main vessel</p>
<p>2. Heat to 40°C under slow agitation</p>
<p>3. Add Isododecane and mix until homogeneous</p>`,
    temperature: 40,
    temperatureMax: 45,
    duration: 10,
    durationUnit: "min",
    agitationType: "Paddle",
    agitationSpeed: 100,
    equipment: "Stainless steel vessel with heating jacket",
  },
  {
    id: "es-op-002",
    phase: "B",
    procedureSteps: `<p>1. In separate vessel, combine all pigments and micas</p>
<p>2. Pass through 3-roll mill for uniform dispersion</p>
<p>3. Add to Phase A slowly while mixing</p>`,
    temperature: 25,
    temperatureMax: 30,
    duration: 20,
    durationUnit: "min",
    agitationType: "Homogenizer",
    agitationSpeed: 2000,
    equipment: "3-roll mill + Homogenizer",
    safetyNotes: "Wear dust mask when handling pigment powders",
  },
  {
    id: "es-op-003",
    phase: "C",
    procedureSteps: `<p>1. Add emollients and oils to the batch</p>
<p>2. Mix gently until incorporated</p>`,
    temperature: 25,
    temperatureMax: 30,
    duration: 5,
    durationUnit: "min",
    agitationType: "Paddle",
    agitationSpeed: 80,
  },
  {
    id: "es-op-004",
    phase: "D",
    procedureSteps: `<p>1. Add actives and additives</p>
<p>2. Mix thoroughly for uniform distribution</p>
<p>3. Check color and texture against standard</p>
<p>4. Press into pans or fill into packaging</p>`,
    temperature: 25,
    temperatureMax: 30,
    duration: 10,
    durationUnit: "min",
    agitationType: "Paddle",
    agitationSpeed: 60,
    equipment: "Pressing equipment for powder compaction",
  },
]

// ============================================
// PHASE INFO - Agrégation par phase
// ============================================

const MOCK_PHASES: PhaseInfo[] = [
  {
    name: "A",
    displayOrder: 1,
    totalPercentage: 50.8,
    itemCount: 4,
    isCollapsed: false,
  },
  {
    name: "B",
    displayOrder: 2,
    totalPercentage: 28.5,
    itemCount: 5,
    isCollapsed: false,
  },
  {
    name: "C",
    displayOrder: 3,
    totalPercentage: 2.5,
    itemCount: 4,
    isCollapsed: false,
  },
  {
    name: "D",
    displayOrder: 4,
    totalPercentage: 18.2,
    itemCount: 4,
    isCollapsed: false,
  },
]

// ============================================
// COMPLIANCE ALERTS
// ============================================

const MOCK_COMPLIANCE_ALERTS: ComplianceAlert[] = [
  {
    id: "comp-alert-001",
    severity: "warning",
    title: "Restricted Ingredient Detected",
    description: "CI 77266 [nano] requires special labeling and may be restricted in certain product types.",
    affectedItems: ["item-016"],
    regulation: "EU Reg 2022/1176",
    actionRequired: "Verify product type compatibility and add required [nano] labeling",
  },
  {
    id: "comp-alert-002",
    severity: "info",
    title: "Preservative at Maximum Limit",
    description: "Phenoxyethanol is at the maximum allowed concentration (1.0%)",
    affectedItems: ["item-011"],
    regulation: "EU Annex V/32",
  },
]

// ============================================
// COMPLIANCE CHECKS
// ============================================

const MOCK_COMPLIANCE_CHECKS: ComplianceCheck[] = [
  {
    id: "check-001",
    type: "iso_16128",
    label: "ISO 16128 Natural Origin",
    status: "incomplete",
    score: 72.5,
    threshold: 95,
    message: "72.5% natural origin index",
    details: "Missing NOI data for 3 ingredients",
    missingDataItems: [
      {
        rawMaterialId: "rm-011",
        rawMaterialName: "PHENOXYETHANOL & ETHYLHEXYLGLYCERIN",
        missingField: "naturalOriginIndex",
        linkToComplete: "/raw-materials/rm-011",
      },
      {
        rawMaterialId: "rm-016",
        rawMaterialName: "CARBON BLACK CI 77266 (NANO)",
        missingField: "naturalOriginIndex",
        linkToComplete: "/raw-materials/rm-016",
      },
    ],
  },
  {
    id: "check-002",
    type: "cosmos",
    label: "COSMOS Organic",
    status: "disabled",
    message: "Cannot evaluate - formula contains non-COSMOS ingredients",
    details: "CI 77266 [NANO], PHENOXYETHANOL are not COSMOS approved",
  },
  {
    id: "check-003",
    type: "cmr",
    label: "CMR Substances",
    status: "pass",
    message: "No CMR substances detected",
  },
  {
    id: "check-004",
    type: "blacklist",
    label: "Blacklist Check",
    status: "pass",
    message: "No blacklisted ingredients",
  },
  {
    id: "check-005",
    type: "allergen_26",
    label: "26 Allergens",
    status: "warning",
    message: "Fragrance may contain allergens",
    details: "PARFUM ingredient requires IFRA declaration review",
  },
]

// ============================================
// OPERATING INSTRUCTIONS
// ============================================

const MOCK_OPERATING_INSTRUCTIONS: OperatingInstruction[] = [
  {
    id: "op-001",
    phase: "A",
    procedureSteps: `<p>1. Add water to main vessel</p>
<p>2. Heat to 75°C under moderate agitation</p>
<p>3. Slowly sift in Xanthan Gum while mixing to avoid lumps</p>
<p>4. Add Glycerin and Panthenol</p>
<p>5. Mix until homogeneous (approx. 15 min)</p>`,
    temperature: 75,
    temperatureMax: 80,
    duration: 20,
    durationUnit: "min",
    agitationType: "Paddle",
    agitationSpeed: 200,
    equipment: "Main vessel with heating jacket",
  },
  {
    id: "op-002",
    phase: "B",
    procedureSteps: `<p>1. In separate vessel, combine all waxes and oils</p>
<p>2. Heat to 85°C until fully melted</p>
<p>3. Maintain temperature and stir gently</p>`,
    temperature: 85,
    temperatureMax: 90,
    duration: 15,
    durationUnit: "min",
    agitationType: "Anchor",
    agitationSpeed: 100,
    equipment: "Secondary vessel with heating",
    safetyNotes: "Handle hot wax with care - burn hazard",
  },
  {
    id: "op-003",
    phase: "B→A",
    procedureSteps: `<p>1. Slowly add Phase B to Phase A at 75°C</p>
<p>2. Homogenize at high speed for 5 minutes</p>
<p>3. Continue mixing while cooling to 45°C</p>`,
    temperature: 75,
    temperatureMax: 80,
    duration: 25,
    durationUnit: "min",
    agitationType: "Homogenizer",
    agitationSpeed: 3000,
    equipment: "Silverson homogenizer",
  },
  {
    id: "op-004",
    phase: "C",
    procedureSteps: `<p>1. At 45°C, add preservative system</p>
<p>2. Add Tocopherol and fragrance</p>
<p>3. Mix gently for 5 minutes</p>`,
    temperature: 45,
    temperatureMax: 50,
    duration: 5,
    durationUnit: "min",
    agitationType: "Paddle",
    agitationSpeed: 150,
  },
  {
    id: "op-005",
    phase: "D",
    procedureSteps: `<p>1. Pre-disperse pigments in a portion of the batch</p>
<p>2. Add pigment dispersion to main batch</p>
<p>3. Homogenize thoroughly for uniform color</p>
<p>4. Check color against standard</p>`,
    temperature: 40,
    temperatureMax: 45,
    duration: 15,
    durationUnit: "min",
    agitationType: "Homogenizer",
    agitationSpeed: 2500,
    equipment: "Silverson homogenizer with fine screen",
    safetyNotes: "Wear dust mask when handling pigment powders",
  },
]

// ============================================
// MAIN TRIAL MOCK
// ============================================

export const MOCK_TRIAL: Trial = {
  // Hierarchy references
  routeId: "route-001",
  routeCode: "MASV8775-1",
  projectId: "proj-001",
  projectCode: "MASV8775",
  brandId: "brand-001",
  // Core fields
  id: "trial-001",
  code: "MASV8775-1.02",
  name: "MASCARA VOLUME INTENSE",
  description: "High-impact volumizing mascara with intense black pigmentation",
  status: "in_development",
  siteId: "site-paris",
  siteName: "Paris Lab",
  batchSize: 100,
  batchSizeUnit: "g",
  items: MOCK_FORMULA_ITEMS,
  phases: MOCK_PHASES,
  operatingInstructions: MOCK_OPERATING_INSTRUCTIONS,
  // Calculated
  totalPercentage: 100.0,
  costPerKg: 97.52, // Sum of all lineCosts (except null) * 10 for per kg
  trialCost: 9.75, // costPerKg * (batchSize/1000)
  costComplete: false, // Has item with null price
  // Compliance
  complianceAlerts: MOCK_COMPLIANCE_ALERTS,
  complianceChecks: MOCK_COMPLIANCE_CHECKS,
  // Audit
  createdDate: "2024-11-15T09:30:00Z",
  createdBy: "Marie Dupont",
  modifiedDate: "2024-11-25T14:22:00Z",
  modifiedBy: "Jean Martin",
}

// ============================================
// EYESHADOW TRIAL - SHAO9381-2 (from PDF Example)
// Fard à paupières - FAILS Clarins Sept 2023 V3 blacklist
// Failures: MICA, TRIMETHYLSILOXYSILICATE, Arsenic >2ppm, CMR warnings
// ============================================

export const MOCK_EYESHADOW_TRIAL: Trial = {
  // Hierarchy references
  routeId: "route-005",
  routeCode: "SHAO9381-2",
  projectId: "proj-004",
  projectCode: "SHAO9381",
  brandId: "brand-001",
  // Core fields
  id: "trial-002",
  code: "SHAO9381-2",
  name: "FARD À PAUPIÈRES BRONZE",
  description: "Premium bronze eyeshadow - Clarins blacklist compliance test formula with intentional violations",
  status: "in_development",
  siteId: "site-paris",
  siteName: "Paris Lab",
  batchSize: 50,
  batchSizeUnit: "g",
  items: MOCK_EYESHADOW_FORMULA_ITEMS,
  phases: MOCK_EYESHADOW_PHASES,
  operatingInstructions: MOCK_EYESHADOW_OPERATING_INSTRUCTIONS,
  // Calculated
  totalPercentage: 100.0,
  costPerKg: 250.91, // Premium eyeshadow with high-quality pigments
  trialCost: 12.55, // costPerKg * (batchSize/1000)
  costComplete: true,
  // Compliance - FAILS Clarins blacklist
  complianceAlerts: MOCK_EYESHADOW_COMPLIANCE_ALERTS,
  complianceChecks: MOCK_EYESHADOW_COMPLIANCE_CHECKS,
  // Impurity totals (calculated from raw materials)
  impurityTotals: {
    arsenic: 3.8365, // FAIL: >2 ppm limit
    antimony: 1.6815, // PASS: <5 ppm limit
    cadmium: 1.8455, // PASS: <3 ppm limit
  },
  // Applied blacklist
  appliedBlacklistId: "bl-clarins",
  appliedBlacklistName: "Clarins Sept 2023 – V3",
  // Audit
  createdDate: "2024-11-20T10:00:00Z",
  createdBy: "Sophie Bernard",
  modifiedDate: "2024-11-27T09:15:00Z",
  modifiedBy: "Pierre Leroy",
}

// Export all trials for easy access
export const MOCK_TRIALS: Trial[] = [MOCK_TRIAL, MOCK_EYESHADOW_TRIAL]

// ============================================
// RAW MATERIALS SEARCH DATABASE
// ============================================

export const MOCK_RAW_MATERIALS_DB: RawMaterialSearchResult[] = [
  // Waters & Solvents
  {
    id: "rm-001",
    code: "RM001",
    name: "DEIONIZED WATER",
    inciName: "AQUA",
    costPerKg: 0.5,
    supplierName: "AquaPure Inc.",
    families: ["Solvents", "Waters"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-002",
    code: "RM045",
    name: "GLYCERIN USP",
    inciName: "GLYCERIN",
    costPerKg: 3.2,
    supplierName: "BASF",
    families: ["Humectants", "Solvents"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  // Thickeners
  {
    id: "rm-003",
    code: "RM078",
    name: "XANTHAN GUM CLEAR",
    inciName: "XANTHAN GUM",
    costPerKg: 25.0,
    supplierName: "CP Kelco",
    families: ["Thickeners", "Rheology Modifiers"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-020",
    code: "RM079",
    name: "CARBOMER 940",
    inciName: "CARBOMER",
    costPerKg: 42.0,
    supplierName: "Lubrizol",
    families: ["Thickeners", "Rheology Modifiers"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  // Actives
  {
    id: "rm-004",
    code: "RM112",
    name: "D-PANTHENOL 75%",
    inciName: "PANTHENOL",
    costPerKg: 45.0,
    supplierName: "DSM",
    families: ["Actives", "Vitamins"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-021",
    code: "RM115",
    name: "VITAMIN E ACETATE",
    inciName: "TOCOPHERYL ACETATE",
    costPerKg: 55.0,
    supplierName: "DSM",
    families: ["Actives", "Vitamins", "Antioxidants"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  // Waxes & Emollients
  {
    id: "rm-005",
    code: "RM230",
    name: "CETEARYL ALCOHOL NF",
    inciName: "CETEARYL ALCOHOL",
    costPerKg: 8.5,
    supplierName: "BASF",
    families: ["Emollients", "Fatty Alcohols"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-006",
    code: "RM245",
    name: "STEARIC ACID TRIPLE PRESSED",
    inciName: "STEARIC ACID",
    costPerKg: 4.2,
    supplierName: "Croda",
    families: ["Fatty Acids", "Emulsifiers"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-007",
    code: "RM267",
    name: "BEESWAX WHITE",
    inciName: "CERA ALBA",
    costPerKg: 18.0,
    supplierName: "Koster Keunen",
    families: ["Waxes", "Natural"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-008",
    code: "RM289",
    name: "CARNAUBA WAX T1",
    inciName: "COPERNICIA CERIFERA CERA",
    costPerKg: 35.0,
    supplierName: "Koster Keunen",
    families: ["Waxes", "Natural"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-009",
    code: "RM301",
    name: "CASTOR OIL REFINED",
    inciName: "RICINUS COMMUNIS SEED OIL",
    costPerKg: 6.8,
    supplierName: "Jayant Agro",
    families: ["Oils", "Natural", "Emollients"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  // Preservatives
  {
    id: "rm-010",
    code: "RM410",
    name: "TOCOPHEROL MIXED 70%",
    inciName: "TOCOPHEROL",
    costPerKg: 120.0,
    supplierName: "DSM",
    families: ["Antioxidants", "Vitamins"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-011",
    code: "RM425",
    name: "PHENOXYETHANOL & ETHYLHEXYLGLYCERIN",
    inciName: "PHENOXYETHANOL",
    tradeName: "Euxyl PE 9010",
    costPerKg: 28.0,
    supplierName: "Schülke",
    families: ["Preservatives"],
    hasRestrictions: true,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-022",
    code: "RM430",
    name: "POTASSIUM SORBATE",
    inciName: "POTASSIUM SORBATE",
    costPerKg: 12.0,
    supplierName: "Nantong Acetic Acid",
    families: ["Preservatives"],
    hasRestrictions: true,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  // Fragrance
  {
    id: "rm-012",
    code: "RM440",
    name: "FRAGRANCE MASCARA TYPE",
    inciName: "PARFUM",
    costPerKg: 85.0,
    supplierName: "Givaudan",
    families: ["Fragrances"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: true,
    isBlacklisted: false,
  },
  // Pigments
  {
    id: "rm-013",
    code: "RM555",
    name: "IRON OXIDE BLACK CI 77499",
    inciName: "CI 77499",
    costPerKg: 22.0,
    supplierName: "Sun Chemical",
    families: ["Pigments", "Iron Oxides"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-014",
    code: "RM560",
    name: "IRON OXIDE RED CI 77491",
    inciName: "CI 77491",
    costPerKg: 24.0,
    supplierName: "Sun Chemical",
    families: ["Pigments", "Iron Oxides"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-015",
    code: "RM580",
    name: "ULTRAMARINES BLUE CI 77007",
    inciName: "CI 77007",
    costPerKg: 35.0,
    supplierName: "Nubiola",
    families: ["Pigments", "Ultramarines"],
    hasRestrictions: true,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-016",
    code: "RM599",
    name: "CARBON BLACK CI 77266 (NANO)",
    inciName: "CI 77266 [NANO]",
    costPerKg: 45.0,
    supplierName: "Cabot",
    families: ["Pigments", "Carbon Black"],
    hasRestrictions: true,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-023",
    code: "RM565",
    name: "IRON OXIDE YELLOW CI 77492",
    inciName: "CI 77492",
    costPerKg: 23.0,
    supplierName: "Sun Chemical",
    families: ["Pigments", "Iron Oxides"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-024",
    code: "RM590",
    name: "TITANIUM DIOXIDE CI 77891",
    inciName: "CI 77891",
    costPerKg: 15.0,
    supplierName: "Kronos",
    families: ["Pigments", "White Pigments"],
    hasRestrictions: true,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  // Keratin (missing price for test)
  {
    id: "rm-017",
    code: "RM450",
    name: "KERATIN HYDROLYZED",
    inciName: "HYDROLYZED KERATIN",
    costPerKg: null,
    supplierName: "Seiwa Kasei",
    families: ["Proteins", "Actives"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  // CMR Substance (for testing)
  {
    id: "rm-025",
    code: "RM999",
    name: "TEST CMR SUBSTANCE",
    inciName: "FORMALDEHYDE",
    costPerKg: 5.0,
    supplierName: "Test Supplier",
    families: ["Preservatives"],
    hasRestrictions: true,
    isCmr: true,
    isAllergen: false,
    isBlacklisted: true,
  },
  // Silicones
  {
    id: "rm-026",
    code: "RM350",
    name: "DIMETHICONE 350 CST",
    inciName: "DIMETHICONE",
    costPerKg: 12.0,
    supplierName: "Dow Corning",
    families: ["Silicones", "Emollients"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-027",
    code: "RM355",
    name: "CYCLOMETHICONE D5",
    inciName: "CYCLOPENTASILOXANE",
    costPerKg: 18.0,
    supplierName: "Dow Corning",
    families: ["Silicones", "Volatile"],
    hasRestrictions: true,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  // Film Formers
  {
    id: "rm-028",
    code: "RM600",
    name: "VP/VA COPOLYMER",
    inciName: "VP/VA COPOLYMER",
    costPerKg: 32.0,
    supplierName: "Ashland",
    families: ["Film Formers", "Polymers"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
  {
    id: "rm-029",
    code: "RM605",
    name: "ACRYLATES COPOLYMER",
    inciName: "ACRYLATES COPOLYMER",
    costPerKg: 28.0,
    supplierName: "BASF",
    families: ["Film Formers", "Polymers"],
    hasRestrictions: false,
    isCmr: false,
    isAllergen: false,
    isBlacklisted: false,
  },
]

// ============================================
// HELPER FUNCTIONS
// ============================================

/**
 * Search raw materials by term (code, name, or INCI)
 */
export function searchRawMaterials(
  searchTerm: string,
  options?: {
    textOperator?: "STARTS_WITH" | "CONTAINS"
    families?: string[]
    excludeIds?: string[]
  }
): RawMaterialSearchResult[] {
  const term = searchTerm.toLowerCase()
  const operator = options?.textOperator || "CONTAINS"

  return MOCK_RAW_MATERIALS_DB.filter((rm) => {
    // Exclude already used items
    if (options?.excludeIds?.includes(rm.id)) return false

    // Filter by families if specified
    if (options?.families?.length) {
      const hasFamily = options.families.some((f) =>
        rm.families.map((fam) => fam.toLowerCase()).includes(f.toLowerCase())
      )
      if (!hasFamily) return false
    }

    // Search by term
    const fields = [rm.code, rm.name, rm.inciName, rm.tradeName || ""].map((f) =>
      f.toLowerCase()
    )

    if (operator === "STARTS_WITH") {
      return fields.some((f) => f.startsWith(term))
    }
    return fields.some((f) => f.includes(term))
  })
}

/**
 * Get all unique families from raw materials DB
 */
export function getAllFamilies(): string[] {
  const families = new Set<string>()
  MOCK_RAW_MATERIALS_DB.forEach((rm) => {
    rm.families.forEach((f) => families.add(f))
  })
  return Array.from(families).sort()
}

/**
 * Calculate totals for a list of formula items
 */
export function calculateTrialTotals(items: FormulaItem[], batchSize: number) {
  const totalPercentage = items.reduce((sum, item) => sum + item.percentage, 0)

  const itemsWithPrice = items.filter((item) => item.costPerKg !== null)
  const costPerKg = itemsWithPrice.reduce(
    (sum, item) => sum + (item.percentage * (item.costPerKg || 0)) / 100,
    0
  ) * 10 // Convert to per kg

  const trialCost = (costPerKg * batchSize) / 1000
  const costComplete = items.every((item) => item.costPerKg !== null)

  return {
    totalPercentage: Math.round(totalPercentage * 100) / 100,
    costPerKg: Math.round(costPerKg * 100) / 100,
    trialCost: Math.round(trialCost * 100) / 100,
    costComplete,
  }
}

/**
 * Calculate phase totals
 */
export function calculatePhaseTotals(items: FormulaItem[]): PhaseInfo[] {
  const phaseMap = new Map<string, { total: number; count: number }>()

  items.forEach((item) => {
    const current = phaseMap.get(item.phase) || { total: 0, count: 0 }
    phaseMap.set(item.phase, {
      total: current.total + item.percentage,
      count: current.count + 1,
    })
  })

  return Array.from(phaseMap.entries())
    .map(([name, data], index) => ({
      name,
      displayOrder: index + 1,
      totalPercentage: Math.round(data.total * 100) / 100,
      itemCount: data.count,
      isCollapsed: false,
    }))
    .sort((a, b) => a.name.localeCompare(b.name))
}

// ============================================
// BLACKLISTS MOCK DATA - REAL DATA FROM PDF EXAMPLES
// ============================================

export const MOCK_BLACKLISTS: Blacklist[] = [
  // ========== BRAND-SPECIFIC BLACKLISTS (FROM PDF) ==========
  {
    id: "bl-clarins",
    name: "Clarins Sept 2023 – V3",
    description: "Clarins internal blacklist for cosmetic formulations - comprehensive substance, impurity, and origin restrictions",
    version: "V3",
    market: "Global",
    lastUpdated: "2023-09-01",
    rules: [
      // ===== SUBSTANCE-BASED RULES =====
      {
        id: "clarins-s-001",
        name: "No Wheat Derivatives",
        description: "All substances containing 'wheat' in INCI name are prohibited (max concentration = 0%)",
        category: "substance",
        severity: "error",
        forbiddenInci: [
          "AMP-ISOSTEAROYL HYDROLYZED WHEAT PROTEIN",
          "AMP-ISOSTEAROYL WHEAT/CORN/SOY AMINO ACIDS",
          "CETEARYL WHEAT BRAN GLYCOSIDES",
          "CETEARYL WHEAT STRAW GLYCOSIDES",
          "COCODIMONIUM HYDROXYPROPYL HYDROLYZED WHEAT PROTEIN",
          "COCOYL HYDROLYZED WHEAT PROTEIN",
          "DISODIUM WHEAT GERMAMIDO MEA-SULFOSUCCINATE",
          "DISODIUM WHEAT GERMAMIDO PEG-2 SULFOSUCCINATE",
          "DISODIUM WHEATGERMAMPHODIACETATE",
          "WHEAT AMINO ACIDS",
          "WHEAT GERM ACID",
          "WHEAT GERMAMIDE DEA",
          "WHEAT GERMAMIDOPROPALKONIUM CHLORIDE",
          "WHEAT GERMAMIDOPROPYLAMINE OXIDE",
          "WHEAT GERMAMIDOPROPYL BETAINE",
          "WHEAT GERMAMIDOPROPYL DIMETHYLAMINE",
          "WHEATGERMAMIDOPROPYL DIMETHYLAMINE HYDROLYZED COLLAGEN",
          "WHEATGERMAMIDOPROPYL DIMETHYLAMINE HYDROLYZED WHEAT PROTEIN",
          "WHEAT GERMAMIDOPROPYL DIMETHYLAMINE LACTATE",
          "WHEAT GERMAMIDOPROPYLDIMONIUM HYDROXYPROPYL HYDROLYZED OAT PROTEIN",
          "WHEAT GERMAMIDOPROPYLDIMONIUM HYDROXYPROPYL HYDROLYZED WHEAT PROTEIN",
          "WHEAT GERMAMIDOPROPYL EPOXYPROPYLDIMONIUM CHLORIDE",
          "WHEATGERMAMIDOPROPYL ETHYLDIMONIUM ETHOSULFATE",
          "WHEAT GERM GLYCERIDES",
          "WHEAT GERM OIL GLYCERETH-8 ESTERS",
          "WHEAT GERM OIL/PALM OIL AMINOPROPANEDIOL ESTERS",
          "WHEAT GERM OIL PEG-40 BUTYLOCTANOL ESTERS",
          "WHEAT GERM OIL PEG-8 ESTERS",
          "HYDROLYZED WHEAT PROTEIN",
          "WHEAT",
        ],
      },
      {
        id: "clarins-s-002",
        name: "No PFAS Family",
        description: "All substances belonging to the PFAS family are prohibited (max concentration = 0%)",
        category: "substance",
        severity: "error",
        forbiddenInci: [
          "PFAS",
          "PFOA",
          "PFOS",
          "PTFE",
          "POLYFLUOROALKYL",
          "PERFLUOROALKYL",
          "PERFLUOROPOLYMETHYLISOPROPYL ETHER",
          "PERFLUOROHEXANE",
          "PERFLUORODECALIN",
          "PERFLUOROPERHYDROPHENANTHRENE",
        ],
      },
      {
        id: "clarins-s-003",
        name: "No Phenoxyethanol (Make-up)",
        description: "Phenoxyethanol is prohibited (max concentration = 0%) - only for make-up products",
        category: "substance",
        severity: "error",
        forbiddenInci: ["PHENOXYETHANOL"],
        maxConcentration: { inciName: "PHENOXYETHANOL", max: 0 },
      },
      {
        id: "clarins-s-004",
        name: "No Carmin (Make-up)",
        description: "Carmin is prohibited (max concentration = 0%) - only for make-up products",
        category: "substance",
        severity: "error",
        forbiddenInci: ["CARMIN", "CARMINE", "CI 75470"],
        maxConcentration: { inciName: "CARMIN", max: 0 },
      },
      {
        id: "clarins-s-005",
        name: "No Homosalate (Make-up)",
        description: "Homosalate is prohibited (max concentration = 0%) - only for make-up products",
        category: "substance",
        severity: "error",
        forbiddenInci: ["HOMOSALATE"],
        maxConcentration: { inciName: "HOMOSALATE", max: 0 },
      },
      {
        id: "clarins-s-006",
        name: "No Trimethylsiloxysilicate",
        description: "Trimethylsiloxysilicate is prohibited (max concentration = 0%)",
        category: "substance",
        severity: "error",
        forbiddenInci: ["TRIMETHYLSILOXYSILICATE"],
        maxConcentration: { inciName: "TRIMETHYLSILOXYSILICATE", max: 0 },
      },
      {
        id: "clarins-s-007",
        name: "No Mica",
        description: "Mica is prohibited (max concentration = 0%)",
        category: "substance",
        severity: "error",
        forbiddenInci: ["MICA"],
        maxConcentration: { inciName: "MICA", max: 0 },
      },

      // ===== IMPURITIES-BASED RULES =====
      {
        id: "clarins-i-001",
        name: "Arsenic Limit",
        description: "Total impurity Arsenic must be ≤ 2 ppm on formula",
        category: "impurity",
        severity: "error",
        maxConcentration: { inciName: "ARSENIC", max: 2, unit: "ppm" },
      },
      {
        id: "clarins-i-002",
        name: "Antimony Limit",
        description: "Total impurity Antimony must be ≤ 5 ppm on formula",
        category: "impurity",
        severity: "error",
        maxConcentration: { inciName: "ANTIMONY", max: 5, unit: "ppm" },
      },
      {
        id: "clarins-i-003",
        name: "Cadmium Limit",
        description: "Total impurity Cadmium must be ≤ 3 ppm on formula",
        category: "impurity",
        severity: "error",
        maxConcentration: { inciName: "CADMIUM", max: 3, unit: "ppm" },
      },

      // ===== RAW MATERIAL WARNING-BASED RULES =====
      {
        id: "clarins-w-001",
        name: "CITES Compliance Required",
        description: "All raw materials must have CITES compliance (green status)",
        category: "raw_material_warning",
        severity: "warning",
        requiredOrigin: "CITES-compliant",
      },
      {
        id: "clarins-w-002",
        name: "GMO Free Required",
        description: "All raw materials must be GMO-free (green status)",
        category: "raw_material_warning",
        severity: "warning",
        requiredOrigin: "Non-GMO",
      },
      {
        id: "clarins-w-003",
        name: "RSPO Certified MB Required",
        description: "Palm-derived ingredients must be RSPO certified Mass Balance",
        category: "raw_material_warning",
        severity: "warning",
        requiredOrigin: "RSPO-MB",
      },
      {
        id: "clarins-w-004",
        name: "No SVHC Substances",
        description: "SVHC (Substances of Very High Concern) are strictly forbidden",
        category: "raw_material_warning",
        severity: "error",
        forbiddenInci: [],
      },
      {
        id: "clarins-w-005",
        name: "No CMR Substances",
        description: "CMR (Carcinogenic, Mutagenic, Reprotoxic) substances are strictly forbidden",
        category: "raw_material_warning",
        severity: "error",
        forbiddenInci: [],
      },

      // ===== ORIGIN-BASED RULES =====
      {
        id: "clarins-o-001",
        name: "No Animal Origin Derivatives",
        description: "Ingredients of animal origin derivative are forbidden",
        category: "origin",
        severity: "error",
        requiredOrigin: "Non-Animal",
      },

      // ===== REGULATORY RESTRICTION RULES =====
      {
        id: "clarins-r-001",
        name: "EU Compliance Required",
        description: "Formula must comply with European Union regulations",
        category: "regulatory",
        severity: "error",
        forbiddenInci: [],
      },
      {
        id: "clarins-r-002",
        name: "Canada Compliance Required",
        description: "Formula must comply with Canada regulations",
        category: "regulatory",
        severity: "error",
        forbiddenInci: [],
      },
      {
        id: "clarins-r-003",
        name: "USA Compliance Required",
        description: "Formula must comply with USA regulations including various US states",
        category: "regulatory",
        severity: "error",
        forbiddenInci: [],
      },
    ],
  },
  {
    id: "bl-coty",
    name: "Coty Ingredient Policy Dec 2021",
    description: "Coty internal ingredient policy - substance restrictions and safety requirements",
    version: "Dec 2021",
    market: "Global",
    lastUpdated: "2021-12-01",
    rules: [
      {
        id: "coty-s-001",
        name: "No Parabens",
        description: "All parabens are prohibited in Coty formulations",
        category: "substance",
        severity: "error",
        forbiddenInci: ["METHYLPARABEN", "PROPYLPARABEN", "BUTYLPARABEN", "ETHYLPARABEN", "ISOBUTYLPARABEN", "PARABEN"],
      },
      {
        id: "coty-s-002",
        name: "No Formaldehyde Releasers",
        description: "Formaldehyde-releasing preservatives are banned",
        category: "substance",
        severity: "error",
        forbiddenInci: ["DMDM HYDANTOIN", "IMIDAZOLIDINYL UREA", "DIAZOLIDINYL UREA", "QUATERNIUM-15", "BRONOPOL"],
      },
      {
        id: "coty-s-003",
        name: "No Phthalates",
        description: "Phthalates are prohibited",
        category: "substance",
        severity: "error",
        forbiddenInci: ["DIBUTYL PHTHALATE", "DIETHYL PHTHALATE", "DIMETHYL PHTHALATE", "PHTHALATE"],
      },
      {
        id: "coty-s-004",
        name: "No Triclosan",
        description: "Triclosan is prohibited",
        category: "substance",
        severity: "error",
        forbiddenInci: ["TRICLOSAN"],
      },
      {
        id: "coty-i-001",
        name: "Heavy Metals Limits",
        description: "Heavy metals must be below regulatory limits",
        category: "impurity",
        severity: "error",
        forbiddenInci: [],
      },
      {
        id: "coty-w-001",
        name: "No CMR Substances",
        description: "CMR substances Cat 1A/1B are strictly forbidden",
        category: "raw_material_warning",
        severity: "error",
        forbiddenInci: [],
      },
    ],
  },
  {
    id: "bl-lvmh-cosmetic",
    name: "LVMH – Cosmetic – V9",
    description: "LVMH Cosmetics division internal restricted substances list",
    version: "V9",
    market: "Global",
    lastUpdated: "2024-01-15",
    rules: [
      {
        id: "lvmh-c-s-001",
        name: "No Microplastics",
        description: "Solid microplastic particles are prohibited",
        category: "substance",
        severity: "error",
        forbiddenInci: ["POLYETHYLENE", "POLYPROPYLENE", "POLYMETHYL METHACRYLATE", "NYLON-12", "NYLON-6"],
      },
      {
        id: "lvmh-c-s-002",
        name: "No D4/D5/D6 Silicones",
        description: "Cyclic silicones D4, D5, D6 are prohibited",
        category: "substance",
        severity: "error",
        forbiddenInci: ["CYCLOTETRASILOXANE", "CYCLOPENTASILOXANE", "CYCLOHEXASILOXANE", "D4", "D5", "D6"],
      },
      {
        id: "lvmh-c-s-003",
        name: "No Lilial",
        description: "Butylphenyl Methylpropional (Lilial) is prohibited",
        category: "substance",
        severity: "error",
        forbiddenInci: ["BUTYLPHENYL METHYLPROPIONAL", "LILIAL"],
      },
      {
        id: "lvmh-c-s-004",
        name: "No MIT/CMIT",
        description: "Methylisothiazolinone and Methylchloroisothiazolinone are prohibited",
        category: "substance",
        severity: "error",
        forbiddenInci: ["METHYLISOTHIAZOLINONE", "METHYLCHLOROISOTHIAZOLINONE"],
      },
      {
        id: "lvmh-c-i-001",
        name: "Lead Limit",
        description: "Lead must be ≤ 10 ppm in final product",
        category: "impurity",
        severity: "error",
        maxConcentration: { inciName: "LEAD", max: 10, unit: "ppm" },
      },
      {
        id: "lvmh-c-i-002",
        name: "Arsenic Limit",
        description: "Arsenic must be ≤ 2 ppm in final product",
        category: "impurity",
        severity: "error",
        maxConcentration: { inciName: "ARSENIC", max: 2, unit: "ppm" },
      },
      {
        id: "lvmh-c-w-001",
        name: "RSPO Certified Palm",
        description: "Palm-derived ingredients must be RSPO certified",
        category: "raw_material_warning",
        severity: "warning",
        requiredOrigin: "RSPO",
      },
      {
        id: "lvmh-c-o-001",
        name: "Cruelty Free",
        description: "No animal testing for ingredients or finished products",
        category: "origin",
        severity: "error",
        requiredOrigin: "Cruelty-Free",
      },
    ],
  },
  {
    id: "bl-lvmh-parfums",
    name: "LVMH – PARFUMS – V3",
    description: "LVMH Parfums division internal restricted substances list",
    version: "V3",
    market: "Global",
    lastUpdated: "2024-02-01",
    rules: [
      {
        id: "lvmh-p-s-001",
        name: "No Lilial",
        description: "Butylphenyl Methylpropional (Lilial) is prohibited",
        category: "substance",
        severity: "error",
        forbiddenInci: ["BUTYLPHENYL METHYLPROPIONAL", "LILIAL"],
      },
      {
        id: "lvmh-p-s-002",
        name: "No HICC",
        description: "Hydroxyisohexyl 3-Cyclohexene Carboxaldehyde (Lyral) is prohibited",
        category: "substance",
        severity: "error",
        forbiddenInci: ["HYDROXYISOHEXYL 3-CYCLOHEXENE CARBOXALDEHYDE", "LYRAL", "HICC"],
      },
      {
        id: "lvmh-p-s-003",
        name: "Allergen Threshold Compliance",
        description: "26 fragrance allergens must be declared and controlled",
        category: "regulatory",
        severity: "warning",
        forbiddenInci: [],
      },
      {
        id: "lvmh-p-s-004",
        name: "IFRA Compliance",
        description: "All fragrance materials must comply with IFRA standards",
        category: "regulatory",
        severity: "error",
        forbiddenInci: [],
      },
      {
        id: "lvmh-p-s-005",
        name: "No Nitro Musks",
        description: "Nitro musk compounds are prohibited",
        category: "substance",
        severity: "error",
        forbiddenInci: ["MUSK KETONE", "MUSK XYLENE", "MUSK AMBRETTE", "MUSK MOSKENE", "MUSK TIBETENE"],
      },
      {
        id: "lvmh-p-i-001",
        name: "Purity Standards",
        description: "Fragrance materials must meet purity specifications",
        category: "impurity",
        severity: "warning",
        forbiddenInci: [],
      },
      {
        id: "lvmh-p-o-001",
        name: "Sustainable Sourcing",
        description: "Natural raw materials must be sustainably sourced",
        category: "origin",
        severity: "warning",
        requiredOrigin: "Sustainable",
      },
    ],
  },

  // ========== RETAILER BLACKLISTS ==========
  {
    id: "bl-001",
    name: "Clean at Sephora",
    description: "Sephora's Clean Beauty standard - excludes 50+ ingredient categories",
    version: "2024.3",
    market: "Global Retail",
    lastUpdated: "2024-11-01",
    rules: [
      {
        id: "rule-s-001",
        name: "No Parabens",
        description: "All parabens (methyl, ethyl, propyl, butyl, isobutyl) are prohibited",
        category: "substance",
        severity: "error",
        forbiddenInci: ["PARABEN", "METHYLPARABEN", "PROPYLPARABEN", "BUTYLPARABEN", "ETHYLPARABEN", "ISOBUTYLPARABEN"],
      },
      {
        id: "rule-s-002",
        name: "No Formaldehyde Releasers",
        description: "Formaldehyde-releasing preservatives are banned",
        category: "substance",
        severity: "error",
        forbiddenInci: ["DMDM HYDANTOIN", "IMIDAZOLIDINYL UREA", "DIAZOLIDINYL UREA", "QUATERNIUM-15", "BRONOPOL"],
      },
      {
        id: "rule-s-003",
        name: "No Phthalates",
        description: "Phthalates including DBP, DEHP, DEP are prohibited",
        category: "substance",
        severity: "error",
        forbiddenInci: ["PHTHALATE", "DIBUTYL PHTHALATE", "DIETHYL PHTHALATE"],
      },
      {
        id: "rule-s-004",
        name: "No Coal Tar Dyes",
        description: "Coal tar derived colorants are not permitted",
        category: "substance",
        severity: "error",
        forbiddenInci: ["CI 77266", "CARBON BLACK", "D&C RED"],
      },
      {
        id: "rule-s-005",
        name: "No Sulfates (SLS/SLES)",
        description: "Sodium Lauryl/Laureth Sulfate prohibited in leave-on products",
        category: "substance",
        severity: "warning",
        forbiddenInci: ["SODIUM LAURYL SULFATE", "SODIUM LAURETH SULFATE", "SLS", "SLES"],
      },
      {
        id: "rule-s-006",
        name: "Phenoxyethanol Limit",
        description: "Phenoxyethanol concentration must not exceed 1.0%",
        category: "regulatory",
        severity: "error",
        maxConcentration: { inciName: "PHENOXYETHANOL", max: 1.0 },
      },
    ],
  },

  // ========== REGULATORY BLACKLISTS ==========
  {
    id: "bl-004",
    name: "EU Cosmetics Regulation",
    description: "EU Reg. 1223/2009 - Annex II Prohibited Substances",
    version: "Consolidated 2024",
    market: "European Union",
    lastUpdated: "2024-08-01",
    rules: [
      {
        id: "rule-eu-001",
        name: "CMR Category 1A/1B Prohibited",
        description: "Carcinogenic, mutagenic, reprotoxic substances Cat 1A/1B banned",
        category: "regulatory",
        severity: "error",
        forbiddenInci: ["FORMALDEHYDE", "COAL TAR", "LEAD ACETATE", "HYDROQUINONE"],
      },
      {
        id: "rule-eu-002",
        name: "Lilial Banned",
        description: "Butylphenyl Methylpropional (Lilial) prohibited since March 2022",
        category: "regulatory",
        severity: "error",
        forbiddenInci: ["BUTYLPHENYL METHYLPROPIONAL", "LILIAL"],
      },
      {
        id: "rule-eu-003",
        name: "MIT/CMIT Restrictions",
        description: "Methylisothiazolinone banned in leave-on products",
        category: "regulatory",
        severity: "error",
        forbiddenInci: ["METHYLISOTHIAZOLINONE", "METHYLCHLOROISOTHIAZOLINONE"],
      },
      {
        id: "rule-eu-005",
        name: "Phenoxyethanol Max 1%",
        description: "Maximum 1% phenoxyethanol in cosmetic products",
        category: "regulatory",
        severity: "error",
        maxConcentration: { inciName: "PHENOXYETHANOL", max: 1.0 },
      },
    ],
  },

  // ========== CERTIFICATION STANDARDS ==========
  {
    id: "bl-008",
    name: "COSMOS Organic Standard",
    description: "COSMOS organic and natural certification requirements",
    version: "v3.1",
    market: "International",
    lastUpdated: "2024-01-01",
    rules: [
      {
        id: "rule-cos-001",
        name: "No Silicones",
        description: "Silicones not permitted in COSMOS products",
        category: "substance",
        severity: "error",
        forbiddenInci: ["DIMETHICONE", "CYCLOPENTASILOXANE", "SILICONE", "METHICONE", "TRIMETHYLSILOXYSILICATE"],
      },
      {
        id: "rule-cos-002",
        name: "No Synthetic Preservatives",
        description: "Only approved natural-identical preservatives allowed",
        category: "substance",
        severity: "error",
        forbiddenInci: ["PHENOXYETHANOL", "METHYLPARABEN", "DMDM HYDANTOIN"],
      },
      {
        id: "rule-cos-003",
        name: "No PEGs",
        description: "Ethoxylated ingredients prohibited",
        category: "substance",
        severity: "error",
        forbiddenInci: ["PEG-", "POLYSORBATE", "CETEARETH", "-ETH-"],
      },
      {
        id: "rule-cos-004",
        name: "Minimum 20% Organic",
        description: "Minimum 20% organic ingredients required",
        category: "origin",
        severity: "error",
        requiredOrigin: "Organic",
      },
      {
        id: "rule-cos-005",
        name: "95% Natural Origin",
        description: "95% of total product must be of natural origin",
        category: "origin",
        severity: "error",
        requiredOrigin: "Natural",
      },
    ],
  },

  // ========== ENVIRONMENTAL & SUSTAINABILITY ==========
  {
    id: "bl-013",
    name: "Reef Safe Certification",
    description: "Hawaii Act 104 compliant - reef-safe sunscreen standard",
    version: "2024",
    market: "Hawaii/Environmental",
    lastUpdated: "2024-01-01",
    rules: [
      {
        id: "rule-reef-001",
        name: "No Oxybenzone",
        description: "Oxybenzone banned for coral reef protection",
        category: "substance",
        severity: "error",
        forbiddenInci: ["OXYBENZONE", "BENZOPHENONE-3"],
      },
      {
        id: "rule-reef-002",
        name: "No Octinoxate",
        description: "Octinoxate prohibited for marine life safety",
        category: "substance",
        severity: "error",
        forbiddenInci: ["OCTINOXATE", "ETHYLHEXYL METHOXYCINNAMATE"],
      },
      {
        id: "rule-reef-003",
        name: "No Homosalate",
        description: "Homosalate restricted for marine ecosystem protection",
        category: "substance",
        severity: "warning",
        forbiddenInci: ["HOMOSALATE"],
      },
    ],
  },
  {
    id: "bl-014",
    name: "Microplastic Free",
    description: "EU Microplastics Regulation compliance",
    version: "EU 2023/2055",
    market: "European Union",
    lastUpdated: "2024-10-15",
    rules: [
      {
        id: "rule-mp-001",
        name: "No Solid Microplastics",
        description: "Solid synthetic polymer microparticles prohibited",
        category: "substance",
        severity: "error",
        forbiddenInci: ["POLYETHYLENE", "POLYPROPYLENE", "POLYMETHYL METHACRYLATE", "NYLON-12"],
      },
      {
        id: "rule-mp-002",
        name: "No Glitter",
        description: "Plastic glitter particles banned",
        category: "substance",
        severity: "error",
        forbiddenInci: ["POLYESTER", "PET GLITTER"],
      },
    ],
  },
]
