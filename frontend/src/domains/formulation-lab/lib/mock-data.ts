import {
  Formula,
  FormulaStatus,
  Project,
  ProjectStatus,
  FormulationRoute,
  Trial,
  Test,
  TestType,
  Batch,
  Specification,
  Dossier,
  SDS,
  RegulatoryAnalysis,
  Library,
  PlanningEvent,
  MorningBriefing,
  Brand,
  User,
  RawMaterial,
  Supplier,
  Equipment,
  Lab,
} from '../types'

// ============================================================================
// BASE DATA
// ============================================================================

export const mockUsers: User[] = [
  { id: 'u1', name: 'Marie Dubois', email: 'marie.dubois@example.invalid', avatar: '/avatars/marie.jpg', role: 'Lead Formulator' },
  { id: 'u2', name: 'Jean-Pierre Martin', email: 'jp.martin@example.invalid', avatar: '/avatars/jp.jpg', role: 'Senior Formulator' },
  { id: 'u3', name: 'Sophie Laurent', email: 'sophie.laurent@example.invalid', avatar: '/avatars/sophie.jpg', role: 'QC Manager' },
  { id: 'u4', name: 'Thomas Bernard', email: 'thomas.bernard@example.invalid', avatar: '/avatars/thomas.jpg', role: 'Regulatory Affairs' },
]

export const mockBrands: Brand[] = [
  { id: 'b1', name: 'Éclat Naturel', code: 'ECN', logo: '/brands/ecn.svg' },
  { id: 'b2', name: 'Pure Beauty', code: 'PBY', logo: '/brands/pby.svg' },
  { id: 'b3', name: 'Derma Pro', code: 'DPR', logo: '/brands/dpr.svg' },
  { id: 'b4', name: 'Luxe Collection', code: 'LXC', logo: '/brands/lxc.svg' },
]

export const mockSuppliers: Supplier[] = [
  { id: 's1', name: 'BASF Care Chemicals', code: 'BASF' },
  { id: 's2', name: 'Evonik Industries', code: 'EVNK' },
  { id: 's3', name: 'Ashland', code: 'ASH' },
  { id: 's4', name: 'Givaudan', code: 'GIV' },
]

export const mockRawMaterials: RawMaterial[] = [
  { id: 'rm1', code: 'RM-001', inciName: 'Aqua', tradeName: 'Purified Water', supplier: mockSuppliers[0], functions: ['Solvent'], cost: 0.01, naturalOrigin: 100 },
  { id: 'rm2', code: 'RM-002', inciName: 'Glycerin', tradeName: 'Glycerin 99.5%', supplier: mockSuppliers[1], cas: '56-81-5', functions: ['Humectant'], cost: 2.50, naturalOrigin: 100 },
  { id: 'rm3', code: 'RM-003', inciName: 'Cetearyl Alcohol', tradeName: 'Lanette O', supplier: mockSuppliers[0], cas: '67762-27-0', functions: ['Emollient', 'Emulsifier'], cost: 4.20, naturalOrigin: 100 },
  { id: 'rm4', code: 'RM-004', inciName: 'Phenoxyethanol', tradeName: 'Phenoxetol', supplier: mockSuppliers[2], cas: '122-99-6', functions: ['Preservative'], cost: 8.50, naturalOrigin: 0 },
  { id: 'rm5', code: 'RM-005', inciName: 'Niacinamide', tradeName: 'Niacinamide PC', supplier: mockSuppliers[1], cas: '98-92-0', functions: ['Skin Conditioning'], cost: 25.00, naturalOrigin: 0 },
  { id: 'rm6', code: 'RM-006', inciName: 'Hyaluronic Acid', tradeName: 'Hyaluronan', supplier: mockSuppliers[2], cas: '9004-61-9', functions: ['Humectant'], cost: 180.00, naturalOrigin: 100 },
  { id: 'rm7', code: 'RM-007', inciName: 'Tocopherol', tradeName: 'Vitamin E', supplier: mockSuppliers[0], cas: '59-02-9', functions: ['Antioxidant'], cost: 45.00, naturalOrigin: 100 },
  { id: 'rm8', code: 'RM-008', inciName: 'Xanthan Gum', tradeName: 'Keltrol CG-T', supplier: mockSuppliers[2], cas: '11138-66-2', functions: ['Thickener'], cost: 12.00, naturalOrigin: 100 },
]

export const mockLabs: Lab[] = [
  { id: 'lab1', name: 'Main Lab', code: 'LAB-A', equipment: [], capacity: 10 },
  { id: 'lab2', name: 'Stability Room', code: 'LAB-B', equipment: [], capacity: 5 },
  { id: 'lab3', name: 'Pilot Plant', code: 'PILOT', equipment: [], capacity: 3 },
]

export const mockEquipment: Equipment[] = [
  { id: 'eq1', name: 'Silverson Mixer L5M', type: 'mixer', status: 'available', capacity: 5, location: mockLabs[0] },
  { id: 'eq2', name: 'IKA Eurostar 60', type: 'stirrer', status: 'available', capacity: 2, location: mockLabs[0] },
  { id: 'eq3', name: 'Mettler Toledo Balance', type: 'scale', status: 'in-use', location: mockLabs[0] },
  { id: 'eq4', name: 'Brookfield DV2T', type: 'viscometer', status: 'available', location: mockLabs[1] },
  { id: 'eq5', name: 'pH Meter 827', type: 'ph-meter', status: 'available', location: mockLabs[0] },
  { id: 'eq6', name: 'Stability Chamber 40°C', type: 'climate', status: 'in-use', location: mockLabs[1] },
]

// ============================================================================
// FORMULAS
// ============================================================================

export const mockFormulas: Formula[] = [
  {
    id: 'f1',
    code: 'ECN-2024-001',
    name: 'Hydrating Day Cream',
    version: '3.2',
    status: 'in-development',
    brand: mockBrands[0],
    phase: 'development',
    dna: {
      oilWaterRatio: 25,
      naturalIndex: 87,
      costIndex: 45,
      stabilityScore: 92,
      sensoryProfile: { texture: 8, absorption: 7, fragrance: 6, appearance: 9 },
    },
    createdAt: new Date('2024-01-15'),
    updatedAt: new Date('2024-11-25'),
    createdBy: mockUsers[0],
    lastModifiedBy: mockUsers[0],
    ingredientCount: 18,
    totalCost: 12.45,
    naturalIndex: 87,
    alerts: [
      { id: 'a1', type: 'compliance', severity: 'medium', message: 'Preservative not approved in China', action: 'Review alternatives' },
    ],
    complianceStatus: 'warning',
  },
  {
    id: 'f2',
    code: 'ECN-2024-002',
    name: 'Anti-Aging Serum',
    version: '2.1',
    status: 'testing',
    brand: mockBrands[0],
    phase: 'stability',
    dna: {
      oilWaterRatio: 10,
      naturalIndex: 72,
      costIndex: 78,
      stabilityScore: 88,
      sensoryProfile: { texture: 9, absorption: 9, fragrance: 5, appearance: 8 },
    },
    createdAt: new Date('2024-02-20'),
    updatedAt: new Date('2024-11-20'),
    createdBy: mockUsers[1],
    lastModifiedBy: mockUsers[0],
    ingredientCount: 24,
    totalCost: 28.90,
    naturalIndex: 72,
    alerts: [],
    complianceStatus: 'compliant',
  },
  {
    id: 'f3',
    code: 'PBY-2024-001',
    name: 'Gentle Cleanser',
    version: '1.0',
    status: 'approved',
    brand: mockBrands[1],
    phase: 'production',
    dna: {
      oilWaterRatio: 15,
      naturalIndex: 95,
      costIndex: 32,
      stabilityScore: 96,
      sensoryProfile: { texture: 7, absorption: 8, fragrance: 7, appearance: 8 },
    },
    createdAt: new Date('2024-03-10'),
    updatedAt: new Date('2024-10-15'),
    createdBy: mockUsers[0],
    lastModifiedBy: mockUsers[2],
    ingredientCount: 12,
    totalCost: 8.20,
    naturalIndex: 95,
    alerts: [],
    complianceStatus: 'compliant',
  },
  {
    id: 'f4',
    code: 'DPR-2024-001',
    name: 'Sensitive Skin Moisturizer',
    version: '4.0',
    status: 'in-development',
    brand: mockBrands[2],
    phase: 'development',
    dna: {
      oilWaterRatio: 30,
      naturalIndex: 82,
      costIndex: 55,
      stabilityScore: 78,
      sensoryProfile: { texture: 8, absorption: 7, fragrance: 3, appearance: 7 },
    },
    createdAt: new Date('2024-04-05'),
    updatedAt: new Date('2024-11-27'),
    createdBy: mockUsers[1],
    lastModifiedBy: mockUsers[1],
    ingredientCount: 16,
    totalCost: 15.60,
    naturalIndex: 82,
    alerts: [
      { id: 'a2', type: 'stability', severity: 'high', message: 'pH drift detected at T3M', action: 'Review buffer system' },
    ],
    complianceStatus: 'warning',
  },
  {
    id: 'f5',
    code: 'LXC-2024-001',
    name: 'Premium Night Cream',
    version: '1.5',
    status: 'draft',
    brand: mockBrands[3],
    phase: 'concept',
    dna: {
      oilWaterRatio: 40,
      naturalIndex: 68,
      costIndex: 92,
      stabilityScore: 85,
      sensoryProfile: { texture: 10, absorption: 6, fragrance: 9, appearance: 10 },
    },
    createdAt: new Date('2024-11-01'),
    updatedAt: new Date('2024-11-26'),
    createdBy: mockUsers[0],
    lastModifiedBy: mockUsers[0],
    ingredientCount: 28,
    totalCost: 45.80,
    naturalIndex: 68,
    alerts: [],
    complianceStatus: 'pending',
  },
]

// ============================================================================
// PROJECTS
// ============================================================================

export const mockProjects: Project[] = [
  {
    id: 'p1',
    code: 'PRJ-2024-001',
    name: 'Summer Collection 2025',
    description: 'New summer skincare line featuring light textures and SPF protection',
    brand: mockBrands[0],
    client: { id: 'c1', name: 'Sephora Europe', code: 'SEPH' },
    status: 'active',
    priority: 'high',
    health: {
      score: 78,
      timeline: 'at-risk',
      budget: 'on-track',
      quality: 'on-track',
      risks: [
        { id: 'r1', description: 'SPF supplier delay', severity: 'high', probability: 0.6, impact: '2 week delay', mitigation: 'Secondary supplier identified' },
      ],
    },
    startDate: new Date('2024-06-01'),
    targetDate: new Date('2025-03-15'),
    owner: mockUsers[0],
    team: [mockUsers[0], mockUsers[1], mockUsers[3]],
    formulas: [mockFormulas[0], mockFormulas[1]],
    routes: [],
    budget: 150000,
    spent: 85000,
    createdAt: new Date('2024-05-15'),
    updatedAt: new Date('2024-11-25'),
  },
  {
    id: 'p2',
    code: 'PRJ-2024-002',
    name: 'Clean Beauty Relaunch',
    description: 'Reformulating existing products to meet Clean at Sephora standards',
    brand: mockBrands[1],
    status: 'active',
    priority: 'critical',
    health: {
      score: 92,
      timeline: 'on-track',
      budget: 'on-track',
      quality: 'on-track',
      risks: [],
    },
    startDate: new Date('2024-08-01'),
    targetDate: new Date('2025-02-01'),
    owner: mockUsers[1],
    team: [mockUsers[1], mockUsers[2]],
    formulas: [mockFormulas[2]],
    routes: [],
    budget: 80000,
    spent: 45000,
    createdAt: new Date('2024-07-20'),
    updatedAt: new Date('2024-11-20'),
  },
  {
    id: 'p3',
    code: 'PRJ-2024-003',
    name: 'Derma Pro Line Extension',
    description: 'Adding new SKUs to the sensitive skin range',
    brand: mockBrands[2],
    status: 'active',
    priority: 'medium',
    health: {
      score: 65,
      timeline: 'critical',
      budget: 'at-risk',
      quality: 'on-track',
      risks: [
        { id: 'r2', description: 'Stability issues on F4', severity: 'high', probability: 0.8, impact: 'Formula redesign needed' },
        { id: 'r3', description: 'Budget overrun on testing', severity: 'medium', probability: 0.4, impact: '15% over budget' },
      ],
    },
    startDate: new Date('2024-04-01'),
    targetDate: new Date('2024-12-31'),
    owner: mockUsers[0],
    team: [mockUsers[0], mockUsers[2], mockUsers[3]],
    formulas: [mockFormulas[3]],
    routes: [],
    budget: 120000,
    spent: 95000,
    createdAt: new Date('2024-03-15'),
    updatedAt: new Date('2024-11-27'),
  },
  {
    id: 'p4',
    code: 'PRJ-2024-004',
    name: 'Luxe Night Collection',
    description: 'Premium anti-aging night care collection',
    brand: mockBrands[3],
    status: 'planning',
    priority: 'low',
    health: {
      score: 100,
      timeline: 'on-track',
      budget: 'on-track',
      quality: 'on-track',
      risks: [],
    },
    startDate: new Date('2025-01-15'),
    targetDate: new Date('2025-09-01'),
    owner: mockUsers[1],
    team: [mockUsers[1]],
    formulas: [mockFormulas[4]],
    routes: [],
    budget: 200000,
    spent: 0,
    createdAt: new Date('2024-11-01'),
    updatedAt: new Date('2024-11-26'),
  },
]

// ============================================================================
// FORMULATION ROUTES
// ============================================================================

export const mockRoutes: FormulationRoute[] = [
  {
    id: 'rt1',
    code: 'RT-001',
    name: 'Main Development',
    project: mockProjects[0],
    status: 'active',
    trials: [],
    createdAt: new Date('2024-06-15'),
    updatedAt: new Date('2024-11-25'),
    branches: [],
  },
  {
    id: 'rt2',
    code: 'RT-002',
    name: 'Natural Alternative',
    description: 'Branch to explore 100% natural preservative system',
    project: mockProjects[0],
    status: 'active',
    trials: [],
    branches: [],
    createdAt: new Date('2024-08-10'),
    updatedAt: new Date('2024-11-20'),
  },
  {
    id: 'rt3',
    code: 'RT-003',
    name: 'Cost Optimization',
    description: 'Branch to reduce formula cost by 20%',
    project: mockProjects[0],
    status: 'abandoned',
    trials: [],
    branches: [],
    createdAt: new Date('2024-09-01'),
    updatedAt: new Date('2024-10-15'),
  },
]

export const mockTrials: Trial[] = [
  {
    id: 'tr1',
    code: 'E-001',
    version: '1.0',
    route: mockRoutes[0],
    status: 'validated',
    ingredients: [],
    phases: [
      { id: 'ph1', code: 'A', name: 'Water Phase', order: 1, temperature: 70 },
      { id: 'ph2', code: 'B', name: 'Oil Phase', order: 2, temperature: 70 },
      { id: 'ph3', code: 'C', name: 'Cool Down', order: 3, temperature: 40 },
    ],
    objective: 'Initial formula development',
    observations: 'Good texture, slight separation at T1M',
    conclusion: 'Need to increase emulsifier',
    createdAt: new Date('2024-06-20'),
    createdBy: mockUsers[0],
  },
  {
    id: 'tr2',
    code: 'E-002',
    version: '2.0',
    route: mockRoutes[0],
    status: 'validated',
    ingredients: [],
    phases: [],
    objective: 'Increase emulsifier to fix stability',
    observations: 'Stable at T3M, texture approved',
    conclusion: 'Approved for scale-up',
    aiSuggestions: [
      { id: 'ai1', type: 'cost', message: 'Consider replacing Hyaluronic Acid with Sodium Hyaluronate for 15% cost reduction', confidence: 0.85 },
    ],
    createdAt: new Date('2024-07-15'),
    createdBy: mockUsers[0],
  },
  {
    id: 'tr3',
    code: 'E-003',
    version: '3.0',
    route: mockRoutes[0],
    status: 'testing',
    ingredients: [],
    phases: [],
    objective: 'Final optimization before pilot',
    createdAt: new Date('2024-10-01'),
    createdBy: mockUsers[1],
  },
]

// ============================================================================
// TESTS
// ============================================================================

export const mockTests: Test[] = [
  {
    id: 't1',
    code: 'STB-2024-001',
    type: 'stability',
    formula: mockFormulas[0],
    status: 'in-progress',
    startDate: new Date('2024-06-01'),
    schedule: [
      { timepoint: 'T0', date: new Date('2024-06-01'), status: 'completed' },
      { timepoint: 'T1M', date: new Date('2024-07-01'), status: 'completed' },
      { timepoint: 'T3M', date: new Date('2024-09-01'), status: 'completed' },
      { timepoint: 'T6M', date: new Date('2024-12-01'), status: 'pending' },
      { timepoint: 'T12M', date: new Date('2025-06-01'), status: 'pending' },
    ],
    results: [
      { id: 'r1', timepoint: 'T0', parameter: 'pH', value: 5.8, unit: '', spec: { min: 5.5, max: 6.5 }, status: 'pass', trend: 'stable' },
      { id: 'r2', timepoint: 'T1M', parameter: 'pH', value: 5.7, unit: '', spec: { min: 5.5, max: 6.5 }, status: 'pass', trend: 'stable' },
      { id: 'r3', timepoint: 'T3M', parameter: 'pH', value: 5.6, unit: '', spec: { min: 5.5, max: 6.5 }, status: 'pass', trend: 'decreasing' },
      { id: 'r4', timepoint: 'T0', parameter: 'Viscosity', value: 45000, unit: 'cPs', spec: { min: 40000, max: 55000 }, status: 'pass', trend: 'stable' },
      { id: 'r5', timepoint: 'T1M', parameter: 'Viscosity', value: 44500, unit: 'cPs', spec: { min: 40000, max: 55000 }, status: 'pass', trend: 'stable' },
      { id: 'r6', timepoint: 'T3M', parameter: 'Viscosity', value: 43800, unit: 'cPs', spec: { min: 40000, max: 55000 }, status: 'pass', trend: 'decreasing' },
      { id: 'r7', timepoint: 'T0', parameter: 'Color', value: 'White', unit: '', status: 'pass', trend: 'stable' },
      { id: 'r8', timepoint: 'T1M', parameter: 'Color', value: 'White', unit: '', status: 'pass', trend: 'stable' },
      { id: 'r9', timepoint: 'T3M', parameter: 'Color', value: 'Cream', unit: '', status: 'warning', trend: 'increasing' },
    ],
    predictions: [
      { timepoint: 'T6M', parameter: 'pH', predictedValue: 5.5, confidence: 0.88, trend: 'Slight decrease expected' },
      { timepoint: 'T6M', parameter: 'Viscosity', predictedValue: 42500, confidence: 0.82, trend: 'Gradual thinning' },
    ],
    photos: [
      { id: 'ph1', timepoint: 'T0', url: '/tests/t1-t0.jpg', thumbnail: '/tests/t1-t0-thumb.jpg', capturedAt: new Date('2024-06-01') },
      { id: 'ph2', timepoint: 'T1M', url: '/tests/t1-t1m.jpg', thumbnail: '/tests/t1-t1m-thumb.jpg', capturedAt: new Date('2024-07-01') },
      { id: 'ph3', timepoint: 'T3M', url: '/tests/t1-t3m.jpg', thumbnail: '/tests/t1-t3m-thumb.jpg', capturedAt: new Date('2024-09-01') },
    ],
  },
  {
    id: 't2',
    code: 'MIC-2024-001',
    type: 'microbiological',
    formula: mockFormulas[0],
    status: 'completed',
    startDate: new Date('2024-06-15'),
    schedule: [
      { timepoint: 'Initial', date: new Date('2024-06-15'), status: 'completed' },
    ],
    results: [
      { id: 'r10', timepoint: 'Initial', parameter: 'Total Count', value: '<10', unit: 'CFU/g', spec: { max: 100 }, status: 'pass' },
      { id: 'r11', timepoint: 'Initial', parameter: 'Yeast & Mold', value: '<10', unit: 'CFU/g', spec: { max: 10 }, status: 'pass' },
      { id: 'r12', timepoint: 'Initial', parameter: 'P. aeruginosa', value: 'Absent', unit: '', status: 'pass' },
      { id: 'r13', timepoint: 'Initial', parameter: 'S. aureus', value: 'Absent', unit: '', status: 'pass' },
    ],
  },
]

// ============================================================================
// BATCHES
// ============================================================================

export const mockBatches: Batch[] = [
  {
    id: 'b1',
    code: 'LAB-2024-0001',
    lotNumber: 'L2024-06-001',
    formula: mockFormulas[0],
    trial: mockTrials[0],
    type: 'lab',
    status: 'completed',
    quantity: 1,
    unit: 'kg',
    site: 'Main Lab',
    rawMaterialLots: [
      { id: 'rml1', rawMaterial: mockRawMaterials[0], lotNumber: 'W2024-001', quantity: 700, supplier: mockSuppliers[0], expiryDate: new Date('2025-12-31') },
      { id: 'rml2', rawMaterial: mockRawMaterials[1], lotNumber: 'G2024-015', quantity: 50, supplier: mockSuppliers[1], expiryDate: new Date('2025-06-30') },
      { id: 'rml3', rawMaterial: mockRawMaterials[2], lotNumber: 'CE2024-003', quantity: 80, supplier: mockSuppliers[0], expiryDate: new Date('2026-03-15') },
    ],
    manufacturingDate: new Date('2024-06-01'),
    expiryDate: new Date('2026-06-01'),
    qcStatus: 'passed',
  },
  {
    id: 'b2',
    code: 'PIL-2024-0001',
    lotNumber: 'P2024-10-001',
    formula: mockFormulas[0],
    trial: mockTrials[1],
    type: 'pilot',
    status: 'completed',
    quantity: 100,
    unit: 'kg',
    site: 'Pilot Plant',
    rawMaterialLots: [],
    manufacturingDate: new Date('2024-10-15'),
    expiryDate: new Date('2026-10-15'),
    qcStatus: 'passed',
  },
  {
    id: 'b3',
    code: 'PRD-2024-0001',
    lotNumber: 'PR2024-11-001',
    formula: mockFormulas[2],
    trial: mockTrials[0],
    type: 'production',
    status: 'in-progress',
    quantity: 5000,
    unit: 'kg',
    site: 'Production Site A',
    rawMaterialLots: [],
    manufacturingDate: new Date('2024-11-20'),
    expiryDate: new Date('2026-11-20'),
    qcStatus: 'pending',
  },
]

// ============================================================================
// SPECIFICATIONS
// ============================================================================

export const mockSpecifications: Specification[] = [
  {
    id: 'sp1',
    code: 'SPEC-ECN-001',
    name: 'Hydrating Day Cream Specification',
    formula: mockFormulas[0],
    version: '2.0',
    status: 'approved',
    parameters: [
      { id: 'p1', category: 'Physical', parameter: 'Appearance', unit: '', target: undefined, method: 'Visual' },
      { id: 'p2', category: 'Physical', parameter: 'Color', unit: '', target: undefined, method: 'Visual' },
      { id: 'p3', category: 'Physical', parameter: 'Odor', unit: '', target: undefined, method: 'Olfactory' },
      { id: 'p4', category: 'Chemical', parameter: 'pH', unit: '', min: 5.5, max: 6.5, target: 6.0, method: 'pH Meter' },
      { id: 'p5', category: 'Chemical', parameter: 'Viscosity', unit: 'cPs', min: 40000, max: 55000, target: 47500, method: 'Brookfield DV2T' },
      { id: 'p6', category: 'Chemical', parameter: 'Specific Gravity', unit: '', min: 0.98, max: 1.02, target: 1.00, method: 'Pycnometer' },
      { id: 'p7', category: 'Microbiological', parameter: 'Total Aerobic Count', unit: 'CFU/g', max: 100, method: 'ISO 21149' },
      { id: 'p8', category: 'Microbiological', parameter: 'Yeast & Mold', unit: 'CFU/g', max: 10, method: 'ISO 16212' },
    ],
    complianceStandards: [
      { id: 'cs1', name: 'Clean at Sephora', status: 'warning', details: 'Phenoxyethanol concentration at limit' },
      { id: 'cs2', name: 'EU Cosmetics Regulation', status: 'compliant' },
      { id: 'cs3', name: 'Credo Clean Standard', status: 'non-compliant', details: 'Contains Phenoxyethanol' },
    ],
    aiGenerated: false,
    similarProducts: ['Competitor A Day Cream', 'Competitor B Hydrating Moisturizer'],
  },
]

// ============================================================================
// DOSSIER
// ============================================================================

export const mockDossiers: Dossier[] = [
  {
    id: 'd1',
    code: 'PIF-ECN-2024-001',
    product: { id: 'prod1', name: 'Hydrating Day Cream', code: 'ECN-HDC-50', brand: mockBrands[0], formula: mockFormulas[0] },
    version: '1.0',
    status: 'under-review',
    completion: {
      overall: 72,
      bySection: [
        { section: 'Product Identity', completion: 100 },
        { section: 'CPSR', completion: 85 },
        { section: 'Manufacturing', completion: 90 },
        { section: 'Stability', completion: 75 },
        { section: 'Raw Materials', completion: 60 },
        { section: 'Claims', completion: 40 },
      ],
      missingDocuments: ['Efficacy Study Report', 'Claim Substantiation - Hydrating'],
      expiredDocuments: ['SDS - Phenoxyethanol (expired 2024-10-01)'],
    },
    sections: [
      {
        id: 's1',
        name: 'Product Identity',
        order: 1,
        required: true,
        status: 'complete',
        documents: [
          { id: 'doc1', name: 'Product Specification', type: 'spec', url: '/docs/spec.pdf', version: '2.0', status: 'valid', uploadedAt: new Date('2024-08-15'), uploadedBy: mockUsers[0] },
          { id: 'doc2', name: 'INCI List', type: 'other', url: '/docs/inci.pdf', version: '1.0', status: 'valid', uploadedAt: new Date('2024-08-15'), uploadedBy: mockUsers[0] },
        ],
      },
      {
        id: 's2',
        name: 'Safety Assessment',
        order: 2,
        required: true,
        status: 'complete',
        documents: [
          { id: 'doc3', name: 'CPSR Report', type: 'other', url: '/docs/cpsr.pdf', version: '1.0', status: 'valid', uploadedAt: new Date('2024-09-01'), uploadedBy: mockUsers[3] },
        ],
      },
      {
        id: 's3',
        name: 'Raw Material Documentation',
        order: 3,
        required: true,
        status: 'incomplete',
        documents: [],
      },
    ],
    lastCompiled: new Date('2024-11-15'),
    compiledBy: mockUsers[3],
  },
]

// ============================================================================
// REGULATORY
// ============================================================================

export const mockRegulatoryAnalysis: RegulatoryAnalysis[] = [
  {
    id: 'ra1',
    formula: mockFormulas[0],
    overallStatus: 'warning',
    lastAnalyzed: new Date('2024-11-25'),
    regions: [
      {
        region: { code: 'EU', name: 'European Union', flag: '🇪🇺' },
        status: 'compliant',
        issues: [],
        recommendations: [],
      },
      {
        region: { code: 'US', name: 'United States', flag: '🇺🇸' },
        status: 'compliant',
        issues: [],
        recommendations: [],
      },
      {
        region: { code: 'CN', name: 'China', flag: '🇨🇳' },
        status: 'non-compliant',
        issues: [
          { id: 'i1', ingredient: mockRawMaterials[3], regulation: 'NMPA Positive List', issue: 'Phenoxyethanol requires registration', severity: 'high' },
        ],
        recommendations: [
          { id: 'rec1', type: 'replace', ingredient: mockRawMaterials[3], suggestion: 'Consider potassium sorbate + sodium benzoate blend', alternatives: [] },
        ],
      },
      {
        region: { code: 'JP', name: 'Japan', flag: '🇯🇵' },
        status: 'compliant',
        issues: [],
        recommendations: [],
      },
      {
        region: { code: 'KR', name: 'South Korea', flag: '🇰🇷' },
        status: 'warning',
        issues: [
          { id: 'i2', ingredient: mockRawMaterials[4], regulation: 'MFDS Functional Claims', issue: 'Niacinamide claims require additional testing', severity: 'medium' },
        ],
        recommendations: [],
      },
    ],
  },
]

// ============================================================================
// LIBRARIES
// ============================================================================

export const mockLibraries: Library[] = [
  {
    id: 'lib1',
    type: 'general',
    name: 'Master Templates',
    description: 'Company-wide formula templates and base formulations',
    items: [
      { id: 'li1', type: 'base', name: 'O/W Emulsion Base', description: 'Standard oil-in-water emulsion base for creams and lotions', tags: ['emulsion', 'cream', 'lotion'] },
      { id: 'li2', type: 'base', name: 'W/O Emulsion Base', description: 'Water-in-oil emulsion base for rich creams', tags: ['emulsion', 'rich', 'cream'] },
      { id: 'li3', type: 'base', name: 'Serum Base', description: 'Lightweight aqueous serum base', tags: ['serum', 'light', 'aqueous'] },
      { id: 'li4', type: 'template', name: 'Preservative System A', description: 'Standard broad-spectrum preservative blend', tags: ['preservative', 'standard'] },
    ],
  },
  {
    id: 'lib2',
    type: 'brand',
    name: 'Éclat Naturel Library',
    description: 'Brand-specific formulations and concepts',
    owner: mockBrands[0],
    items: [
      { id: 'li5', type: 'formula', name: 'Signature Day Cream', description: 'Hero product base formula', tags: ['hero', 'day-cream'] },
      { id: 'li6', type: 'concept', name: 'Vitamin C Serum Concept', description: 'Conceptual formula for vitamin C serum', tags: ['vitamin-c', 'serum', 'concept'] },
    ],
  },
]

// ============================================================================
// SDS
// ============================================================================

export const mockSDS: SDS[] = [
  {
    id: 'sds1',
    rawMaterial: mockRawMaterials[1],
    supplier: mockSuppliers[1],
    version: '4.0',
    language: 'en',
    extractedData: {
      productName: 'Glycerin 99.5%',
      casNumber: '56-81-5',
      hazards: [],
      flashPoint: 160,
      boilingPoint: 290,
      density: 1.26,
      ph: 7.0,
      storageConditions: 'Store in cool, dry place',
      handlingPrecautions: ['Avoid contact with strong oxidizers'],
      ppeRequired: ['Safety glasses', 'Protective gloves'],
    },
    fileUrl: '/sds/glycerin-sds.pdf',
    uploadedAt: new Date('2024-01-15'),
    parsingConfidence: 0.95,
    parsingStatus: 'completed',
  },
  {
    id: 'sds2',
    rawMaterial: mockRawMaterials[3],
    supplier: mockSuppliers[2],
    version: '3.2',
    language: 'en',
    extractedData: {
      productName: 'Phenoxyethanol',
      casNumber: '122-99-6',
      hazards: [
        { code: 'H302', statement: 'Harmful if swallowed', category: 'Acute toxicity', pictogram: 'GHS07' },
        { code: 'H319', statement: 'Causes serious eye irritation', category: 'Eye irritation', pictogram: 'GHS07' },
      ],
      flashPoint: 121,
      boilingPoint: 245,
      density: 1.11,
      storageConditions: 'Store in tightly closed container',
      handlingPrecautions: ['Avoid breathing vapors', 'Use only in well-ventilated areas'],
      ppeRequired: ['Safety glasses', 'Protective gloves', 'Face shield'],
    },
    fileUrl: '/sds/phenoxyethanol-sds.pdf',
    uploadedAt: new Date('2024-03-20'),
    parsingConfidence: 0.92,
    parsingStatus: 'completed',
  },
]

// ============================================================================
// PLANNING
// ============================================================================

export const mockPlanningEvents: PlanningEvent[] = [
  // MONDAY NOV 24
  {
    id: 'ev1',
    title: 'New Formula Ideation',
    type: 'meeting',
    status: 'scheduled',
    startTime: new Date('2025-11-24T09:00:00'),
    endTime: new Date('2025-11-24T12:00:00'),
    duration: 180,
    lab: mockLabs[0],
    assignee: mockUsers[0],
    project: mockProjects[0],
  },
  {
    id: 'ev2',
    title: 'Raw Material Screening',
    type: 'experiment',
    status: 'completed',
    startTime: new Date('2025-11-24T14:00:00'),
    endTime: new Date('2025-11-24T16:00:00'),
    duration: 120,
    equipment: [mockEquipment[0]],
    lab: mockLabs[0],
    assignee: mockUsers[1],
    formula: mockFormulas[0],
  },

  // TUESDAY NOV 25
  {
    id: 'ev3',
    title: 'Viscosity Check - Batch A',
    type: 'testing',
    status: 'completed',
    startTime: new Date('2025-11-25T10:00:00'),
    endTime: new Date('2025-11-25T11:30:00'),
    duration: 90,
    equipment: [mockEquipment[3]],
    lab: mockLabs[1],
    assignee: mockUsers[2],
  },
  {
    id: 'ev4',
    title: 'Stability Setup T0',
    type: 'testing',
    status: 'completed',
    startTime: new Date('2025-11-25T13:00:00'),
    endTime: new Date('2025-11-25T15:00:00'),
    duration: 120,
    equipment: [mockEquipment[5]],
    lab: mockLabs[1],
    assignee: mockUsers[2],
  },

  // WEDNESDAY NOV 26
  {
    id: 'ev5',
    title: 'Pilot Batch Production',
    type: 'production',
    status: 'scheduled',
    startTime: new Date('2025-11-26T09:00:00'),
    endTime: new Date('2025-11-26T12:00:00'),
    duration: 180,
    equipment: [mockEquipment[0], mockEquipment[1]],
    lab: mockLabs[2],
    assignee: mockUsers[0],
    conflictAlerts: [{ type: 'equipment', message: 'Mixer maintenance due' }],
  },
  {
    id: 'ev6',
    title: 'Weekly Team Sync',
    type: 'meeting',
    status: 'scheduled',
    startTime: new Date('2025-11-26T14:00:00'),
    endTime: new Date('2025-11-26T15:00:00'),
    duration: 60,
    assignee: mockUsers[0],
  },

  // THURSDAY NOV 27 (TODAY)
  {
    id: 'ev7',
    title: 'Sensory Evaluation Panel',
    type: 'testing',
    status: 'in-progress',
    startTime: new Date('2025-11-27T09:00:00'),
    endTime: new Date('2025-11-27T11:00:00'),
    duration: 120,
    lab: mockLabs[0],
    assignee: mockUsers[3],
  },
  {
    id: 'ev8',
    title: 'Supplier Meeting - BASF',
    type: 'meeting',
    status: 'scheduled',
    startTime: new Date('2025-11-27T11:30:00'),
    endTime: new Date('2025-11-27T12:30:00'),
    duration: 60,
    assignee: mockUsers[0],
  },
  {
    id: 'ev9',
    title: 'Formulation Trial E-005',
    type: 'experiment',
    status: 'scheduled',
    startTime: new Date('2025-11-27T14:00:00'),
    endTime: new Date('2025-11-27T17:00:00'),
    duration: 180,
    equipment: [mockEquipment[0], mockEquipment[4]],
    lab: mockLabs[0],
    assignee: mockUsers[1],
    aiScheduled: true,
    formula: mockFormulas[1],
  },

  // FRIDAY NOV 28
  {
    id: 'ev10',
    title: 'Documentation Review',
    type: 'review',
    status: 'scheduled',
    startTime: new Date('2025-11-28T10:00:00'),
    endTime: new Date('2025-11-28T12:00:00'),
    duration: 120,
    assignee: mockUsers[3],
  },
  {
    id: 'ev11',
    title: 'Lab Maintenance & Cleaning',
    type: 'other',
    status: 'scheduled',
    startTime: new Date('2025-11-28T14:00:00'),
    endTime: new Date('2025-11-28T16:00:00'),
    duration: 120,
    lab: mockLabs[0],
    assignee: mockUsers[2],
  },
]


// ============================================================================
// MORNING BRIEFING
// ============================================================================

export const mockMorningBriefing: MorningBriefing = {
  date: new Date(),
  user: mockUsers[0],
  summary: "Good morning, Marie! You have 3 pending approvals and 2 formulas entering stability testing today. The Summer Collection project is at 78% health - SPF supplier delay is being monitored.",
  pendingApprovals: [
    { id: 'pa1', type: 'formula', item: 'ECN-2024-002 v2.1', requester: mockUsers[1], requestedAt: new Date('2024-11-25'), urgency: 'high' },
    { id: 'pa2', type: 'spec', item: 'SPEC-PBY-001', requester: mockUsers[2], requestedAt: new Date('2024-11-24'), urgency: 'medium' },
    { id: 'pa3', type: 'batch', item: 'PIL-2024-0002', requester: mockUsers[1], requestedAt: new Date('2024-11-26'), urgency: 'low' },
  ],
  upcomingDeadlines: [
    { id: 'dl1', type: 'project', item: 'Derma Pro Line Extension', deadline: new Date('2024-12-31'), daysRemaining: 34 },
    { id: 'dl2', type: 'test', item: 'STB-2024-001 T6M', deadline: new Date('2024-12-01'), daysRemaining: 4 },
    { id: 'dl3', type: 'dossier', item: 'PIF-ECN-2024-001', deadline: new Date('2025-01-15'), daysRemaining: 49 },
  ],
  stabilityAlerts: [
    { id: 'sa1', formula: mockFormulas[3], test: mockTests[0], parameter: 'pH', message: 'pH trending toward lower limit', severity: 'medium' },
  ],
  aiInsights: [
    { id: 'ins1', type: 'tip', message: 'Consider scheduling the E-004 trial for tomorrow morning when the Silverson mixer is available' },
    { id: 'ins2', type: 'warning', message: 'Phenoxyethanol SDS expires in 5 days - request updated document from supplier' },
    { id: 'ins3', type: 'opportunity', message: 'The new natural emulsifier from Evonik could improve stability in your Derma Pro formula' },
  ],
  stats: {
    formulasInDevelopment: 4,
    activeProjects: 3,
    pendingTests: 8,
    complianceIssues: 2,
  },
}
