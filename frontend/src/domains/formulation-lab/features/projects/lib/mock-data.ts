// ============================================================================
// SHARED PROJECT MOCK DATA
// ============================================================================

export interface Brand {
  id: string
  name: string
  logo: string
  color: string
  projectCount: number
  activeFormulas: number
}

export interface ProjectKPI {
  trialsToApproval: number
  avgTrialsIndustry: number
  stabilityPassRate: number
  timeToMarket: number
  targetTimeToMarket: number
  costPerFormula: number
  budgetVariance: number
  naturalIndex: number
  veganCompliant: number
  cleanBeautyScore: number
}

export interface ProjectRisk {
  id: string
  title: string
  severity: "low" | "medium" | "high" | "critical"
  mitigation: string
}

export interface TeamMember {
  id: string
  name: string
  role: string
  avatar?: string
  workload: number
}

export interface Formula {
  id: string
  code: string
  name: string
  version: string
  status: "development" | "stability" | "approved" | "scale-up" | "rejected"
  lead: boolean
  trials: number
  stabilityStatus: string | null
  naturalIndex: number
  lastModified: string
}

export interface Milestone {
  id: string
  title: string
  date: string
  status: "completed" | "in-progress" | "pending"
}

export interface Activity {
  id: string
  user: string
  action: string
  target: string
  time: string
  type: "formula" | "test" | "document" | "trial" | "comment"
}

export interface Project {
  id: string
  code: string
  name: string
  description: string
  brandId: string
  brand: { id: string; name: string; logo: string }
  client: { name: string; contact: string }
  type: "new-product" | "reformulation" | "line-extension" | "cost-optimization"
  status: "briefing" | "development" | "stability" | "scale-up" | "launch-ready" | "on-hold"
  priority: "low" | "medium" | "high" | "critical"
  launchDate: string
  startDate: string
  budget: number
  spent: number
  formulas: {
    total: number
    leads: number
    inStability: number
    approved: number
  }
  trials: {
    total: number
    thisWeek: number
    successRate: number
  }
  team: TeamMember[]
  kpis: ProjectKPI
  risks: ProjectRisk[]
  lastActivity: string
}

// ============================================================================
// BRANDS
// ============================================================================

export const brands: Brand[] = [
  { id: "b1", name: "EcoLuxe", logo: "EL", color: "#18181b", projectCount: 4, activeFormulas: 18 },
  { id: "b2", name: "DermaPure", logo: "DP", color: "#18181b", projectCount: 3, activeFormulas: 12 },
  { id: "b3", name: "SunShield Pro", logo: "SS", color: "#18181b", projectCount: 2, activeFormulas: 8 },
  { id: "b4", name: "BabyGlow", logo: "BG", color: "#18181b", projectCount: 2, activeFormulas: 6 },
]

// ============================================================================
// PROJECTS
// ============================================================================

export const projects: Project[] = [
  {
    id: "p1",
    code: "ECL-2025-001",
    name: "Summer Glow Collection",
    description: "A new line of lightweight, hydrating products for the summer season featuring innovative textures and natural actives.",
    brandId: "b1",
    brand: { id: "b1", name: "EcoLuxe", logo: "EL" },
    client: { name: "L'Oréal", contact: "Marie Dupont" },
    type: "new-product",
    status: "development",
    priority: "high",
    launchDate: "2025-06-15",
    startDate: "2024-11-01",
    budget: 150000,
    spent: 98500,
    formulas: { total: 6, leads: 2, inStability: 3, approved: 1 },
    trials: { total: 24, thisWeek: 4, successRate: 75 },
    team: [
      { id: "t1", name: "Marie Curie", role: "Lead Formulator", workload: 85 },
      { id: "t2", name: "Jean Dupont", role: "Stability Expert", workload: 60 },
      { id: "t3", name: "Sophie Martin", role: "Regulatory Affairs", workload: 45 },
      { id: "t4", name: "Pierre Bernard", role: "Process Engineer", workload: 30 },
    ],
    kpis: {
      trialsToApproval: 4.2,
      avgTrialsIndustry: 6.5,
      stabilityPassRate: 83,
      timeToMarket: 145,
      targetTimeToMarket: 180,
      costPerFormula: 12500,
      budgetVariance: -8,
      naturalIndex: 94,
      veganCompliant: 100,
      cleanBeautyScore: 92,
    },
    risks: [
      { id: "r1", title: "Packaging delay risk", severity: "medium", mitigation: "Alternative supplier identified" },
      { id: "r2", title: "Active ingredient supply", severity: "high", mitigation: "Negotiating increased allocation" },
    ],
    lastActivity: "2 hours ago"
  },
  {
    id: "p2",
    code: "ECL-2025-002",
    name: "Anti-Aging Reformulation",
    description: "Complete reformulation of the best-selling anti-aging line to meet new EU regulations and improve efficacy.",
    brandId: "b1",
    brand: { id: "b1", name: "EcoLuxe", logo: "EL" },
    client: { name: "L'Oréal", contact: "Marie Dupont" },
    type: "reformulation",
    status: "stability",
    priority: "critical",
    launchDate: "2025-04-01",
    startDate: "2024-09-15",
    budget: 200000,
    spent: 156000,
    formulas: { total: 3, leads: 1, inStability: 2, approved: 0 },
    trials: { total: 18, thisWeek: 2, successRate: 67 },
    team: [
      { id: "t1", name: "Marie Curie", role: "Lead Formulator", workload: 90 },
      { id: "t5", name: "Pierre Martin", role: "Process Engineer", workload: 70 },
    ],
    kpis: {
      trialsToApproval: 6.0,
      avgTrialsIndustry: 6.5,
      stabilityPassRate: 67,
      timeToMarket: 89,
      targetTimeToMarket: 90,
      costPerFormula: 18200,
      budgetVariance: 12,
      naturalIndex: 87,
      veganCompliant: 100,
      cleanBeautyScore: 85,
    },
    risks: [
      { id: "r3", title: "Stability T3M pending", severity: "high", mitigation: "Accelerated testing protocol" },
      { id: "r4", title: "Retinol stability concern", severity: "critical", mitigation: "New encapsulation technology being tested" },
    ],
    lastActivity: "30 min ago"
  },
  {
    id: "p3",
    code: "DPR-2025-001",
    name: "Sensitive Skin Line",
    description: "New dermatologist-approved line for sensitive and reactive skin types with hypoallergenic formulations.",
    brandId: "b2",
    brand: { id: "b2", name: "DermaPure", logo: "DP" },
    client: { name: "Beiersdorf", contact: "Hans Mueller" },
    type: "new-product",
    status: "development",
    priority: "high",
    launchDate: "2025-08-01",
    startDate: "2024-10-01",
    budget: 180000,
    spent: 72000,
    formulas: { total: 8, leads: 3, inStability: 2, approved: 2 },
    trials: { total: 32, thisWeek: 6, successRate: 81 },
    team: [
      { id: "t6", name: "Emma Laurent", role: "Lead Formulator", workload: 75 },
      { id: "t2", name: "Jean Dupont", role: "Stability Expert", workload: 50 },
      { id: "t7", name: "Clara Schmidt", role: "Dermatology Advisor", workload: 40 },
    ],
    kpis: {
      trialsToApproval: 4.0,
      avgTrialsIndustry: 6.5,
      stabilityPassRate: 88,
      timeToMarket: 210,
      targetTimeToMarket: 240,
      costPerFormula: 9800,
      budgetVariance: -15,
      naturalIndex: 91,
      veganCompliant: 100,
      cleanBeautyScore: 95,
    },
    risks: [],
    lastActivity: "1 hour ago"
  },
  {
    id: "p4",
    code: "SSP-2025-001",
    name: "SPF 50+ Reformulation",
    description: "Reformulation of flagship sunscreen to comply with new UV filter regulations and improve reef-safe credentials.",
    brandId: "b3",
    brand: { id: "b3", name: "SunShield Pro", logo: "SS" },
    client: { name: "Johnson & Johnson", contact: "Sarah Williams" },
    type: "reformulation",
    status: "scale-up",
    priority: "medium",
    launchDate: "2025-03-15",
    startDate: "2024-08-01",
    budget: 250000,
    spent: 210000,
    formulas: { total: 2, leads: 1, inStability: 0, approved: 1 },
    trials: { total: 15, thisWeek: 0, successRate: 93 },
    team: [
      { id: "t8", name: "Lucas Bernard", role: "Lead Formulator", workload: 65 },
      { id: "t9", name: "Anna Martinez", role: "Sun Care Specialist", workload: 80 },
    ],
    kpis: {
      trialsToApproval: 3.8,
      avgTrialsIndustry: 6.5,
      stabilityPassRate: 100,
      timeToMarket: 120,
      targetTimeToMarket: 150,
      costPerFormula: 22000,
      budgetVariance: 5,
      naturalIndex: 72,
      veganCompliant: 100,
      cleanBeautyScore: 78,
    },
    risks: [
      { id: "r5", title: "UV filter regulation change", severity: "medium", mitigation: "Monitoring EU SCCS reviews" },
    ],
    lastActivity: "3 days ago"
  },
  {
    id: "p5",
    code: "DPR-2025-002",
    name: "Acne Treatment Range",
    description: "Clinical-grade acne treatment products targeting teenagers and young adults with proven efficacy claims.",
    brandId: "b2",
    brand: { id: "b2", name: "DermaPure", logo: "DP" },
    client: { name: "Beiersdorf", contact: "Hans Mueller" },
    type: "new-product",
    status: "briefing",
    priority: "medium",
    launchDate: "2025-10-01",
    startDate: "2025-01-15",
    budget: 120000,
    spent: 8500,
    formulas: { total: 4, leads: 0, inStability: 0, approved: 0 },
    trials: { total: 3, thisWeek: 2, successRate: 100 },
    team: [
      { id: "t6", name: "Emma Laurent", role: "Lead Formulator", workload: 25 },
    ],
    kpis: {
      trialsToApproval: 0,
      avgTrialsIndustry: 6.5,
      stabilityPassRate: 0,
      timeToMarket: 0,
      targetTimeToMarket: 270,
      costPerFormula: 0,
      budgetVariance: 0,
      naturalIndex: 0,
      veganCompliant: 100,
      cleanBeautyScore: 0,
    },
    risks: [],
    lastActivity: "1 day ago"
  },
  {
    id: "p6",
    code: "BGW-2025-001",
    name: "Baby Care Essentials",
    description: "Ultra-gentle baby care products with certified organic ingredients and pediatrician-tested formulas.",
    brandId: "b4",
    brand: { id: "b4", name: "BabyGlow", logo: "BG" },
    client: { name: "Kimberly-Clark", contact: "Jennifer Adams" },
    type: "new-product",
    status: "stability",
    priority: "high",
    launchDate: "2025-05-01",
    startDate: "2024-07-01",
    budget: 95000,
    spent: 78000,
    formulas: { total: 5, leads: 2, inStability: 3, approved: 0 },
    trials: { total: 28, thisWeek: 3, successRate: 89 },
    team: [
      { id: "t10", name: "Isabelle Moreau", role: "Lead Formulator", workload: 95 },
      { id: "t11", name: "Thomas Petit", role: "Quality Assurance", workload: 70 },
      { id: "t3", name: "Sophie Martin", role: "Regulatory Affairs", workload: 35 },
    ],
    kpis: {
      trialsToApproval: 5.6,
      avgTrialsIndustry: 6.5,
      stabilityPassRate: 92,
      timeToMarket: 280,
      targetTimeToMarket: 300,
      costPerFormula: 8500,
      budgetVariance: -5,
      naturalIndex: 98,
      veganCompliant: 100,
      cleanBeautyScore: 99,
    },
    risks: [
      { id: "r6", title: "Organic certification pending", severity: "medium", mitigation: "Audit scheduled for next month" },
    ],
    lastActivity: "5 hours ago"
  },
]

// ============================================================================
// PROJECT-SPECIFIC DATA (Formulas, Milestones, Activities)
// ============================================================================

export const projectFormulas: Record<string, Formula[]> = {
  "p1": [
    { id: "f1", code: "SGC-HDC-001", name: "Hydrating Day Cream", version: "v3.2", status: "stability", lead: true, trials: 8, stabilityStatus: "T2M", naturalIndex: 95, lastModified: "2 hours ago" },
    { id: "f2", code: "SGC-AAS-002", name: "Vitamin C Serum", version: "v2.1", status: "development", lead: true, trials: 5, stabilityStatus: null, naturalIndex: 92, lastModified: "1 day ago" },
    { id: "f3", code: "SGC-EYE-003", name: "Eye Contour Gel", version: "v1.4", status: "approved", lead: false, trials: 12, stabilityStatus: "T3M Pass", naturalIndex: 97, lastModified: "1 week ago" },
    { id: "f4", code: "SGC-MSK-004", name: "Hydrating Mask", version: "v2.0", status: "stability", lead: false, trials: 6, stabilityStatus: "T1M", naturalIndex: 94, lastModified: "3 days ago" },
    { id: "f5", code: "SGC-TON-005", name: "Brightening Toner", version: "v1.2", status: "development", lead: false, trials: 3, stabilityStatus: null, naturalIndex: 98, lastModified: "5 hours ago" },
    { id: "f6", code: "SGC-SPF-006", name: "Daily SPF Moisturizer", version: "v4.1", status: "scale-up", lead: false, trials: 15, stabilityStatus: "T3M Pass", naturalIndex: 88, lastModified: "2 weeks ago" },
  ],
  "p2": [
    { id: "f7", code: "AAR-SRM-001", name: "Retinol Night Serum", version: "v5.3", status: "stability", lead: true, trials: 12, stabilityStatus: "T2M", naturalIndex: 85, lastModified: "30 min ago" },
    { id: "f8", code: "AAR-EYE-002", name: "Peptide Eye Cream", version: "v3.1", status: "stability", lead: false, trials: 8, stabilityStatus: "T1M", naturalIndex: 88, lastModified: "2 hours ago" },
    { id: "f9", code: "AAR-DAY-003", name: "Age Defense Day Cream", version: "v2.4", status: "development", lead: false, trials: 6, stabilityStatus: null, naturalIndex: 82, lastModified: "1 day ago" },
  ],
  "p3": [
    { id: "f10", code: "SSL-CLN-001", name: "Gentle Cleansing Milk", version: "v2.0", status: "approved", lead: true, trials: 10, stabilityStatus: "T3M Pass", naturalIndex: 94, lastModified: "3 days ago" },
    { id: "f11", code: "SSL-TON-002", name: "Calming Toner", version: "v1.8", status: "approved", lead: false, trials: 9, stabilityStatus: "T3M Pass", naturalIndex: 96, lastModified: "1 week ago" },
    { id: "f12", code: "SSL-CRM-003", name: "Barrier Repair Cream", version: "v3.2", status: "stability", lead: true, trials: 7, stabilityStatus: "T2M", naturalIndex: 92, lastModified: "1 hour ago" },
    { id: "f13", code: "SSL-SRM-004", name: "Soothing Serum", version: "v2.1", status: "stability", lead: true, trials: 6, stabilityStatus: "T1M", naturalIndex: 93, lastModified: "4 hours ago" },
    { id: "f14", code: "SSL-MSK-005", name: "Recovery Mask", version: "v1.3", status: "development", lead: false, trials: 4, stabilityStatus: null, naturalIndex: 91, lastModified: "2 days ago" },
    { id: "f15", code: "SSL-SPT-006", name: "SOS Spot Treatment", version: "v1.1", status: "development", lead: false, trials: 3, stabilityStatus: null, naturalIndex: 89, lastModified: "6 hours ago" },
    { id: "f16", code: "SSL-EYE-007", name: "Sensitive Eye Gel", version: "v1.5", status: "development", lead: false, trials: 2, stabilityStatus: null, naturalIndex: 95, lastModified: "1 day ago" },
    { id: "f17", code: "SSL-LIP-008", name: "Lip Barrier Balm", version: "v1.0", status: "development", lead: false, trials: 1, stabilityStatus: null, naturalIndex: 97, lastModified: "5 days ago" },
  ],
  "p4": [
    { id: "f18", code: "SPF-LOT-001", name: "Sport Lotion SPF50+", version: "v6.2", status: "approved", lead: true, trials: 18, stabilityStatus: "T3M Pass", naturalIndex: 72, lastModified: "3 days ago" },
    { id: "f19", code: "SPF-SPR-002", name: "Invisible Spray SPF50", version: "v4.5", status: "scale-up", lead: false, trials: 14, stabilityStatus: "T3M Pass", naturalIndex: 68, lastModified: "1 week ago" },
  ],
  "p5": [
    { id: "f20", code: "ACN-CLN-001", name: "Purifying Cleanser", version: "v0.3", status: "development", lead: false, trials: 1, stabilityStatus: null, naturalIndex: 78, lastModified: "1 day ago" },
    { id: "f21", code: "ACN-TRT-002", name: "Spot Treatment Gel", version: "v0.2", status: "development", lead: false, trials: 1, stabilityStatus: null, naturalIndex: 75, lastModified: "2 days ago" },
    { id: "f22", code: "ACN-SRM-003", name: "Clarifying Serum", version: "v0.1", status: "development", lead: false, trials: 1, stabilityStatus: null, naturalIndex: 80, lastModified: "3 days ago" },
    { id: "f23", code: "ACN-MST-004", name: "Oil-Free Moisturizer", version: "v0.1", status: "development", lead: false, trials: 0, stabilityStatus: null, naturalIndex: 82, lastModified: "3 days ago" },
  ],
  "p6": [
    { id: "f24", code: "BBY-WSH-001", name: "Gentle Body Wash", version: "v2.4", status: "stability", lead: true, trials: 9, stabilityStatus: "T2M", naturalIndex: 99, lastModified: "5 hours ago" },
    { id: "f25", code: "BBY-LOT-002", name: "Nourishing Body Lotion", version: "v2.2", status: "stability", lead: true, trials: 8, stabilityStatus: "T2M", naturalIndex: 98, lastModified: "8 hours ago" },
    { id: "f26", code: "BBY-OIL-003", name: "Massage Oil", version: "v1.8", status: "stability", lead: false, trials: 7, stabilityStatus: "T1M", naturalIndex: 100, lastModified: "1 day ago" },
    { id: "f27", code: "BBY-CRM-004", name: "Diaper Cream", version: "v3.1", status: "development", lead: false, trials: 5, stabilityStatus: null, naturalIndex: 97, lastModified: "2 days ago" },
    { id: "f28", code: "BBY-SHP-005", name: "Tear-Free Shampoo", version: "v1.5", status: "development", lead: false, trials: 4, stabilityStatus: null, naturalIndex: 98, lastModified: "4 days ago" },
  ],
}

export const projectMilestones: Record<string, Milestone[]> = {
  "p1": [
    { id: "m1", title: "Project Kick-off", date: "2024-11-01", status: "completed" },
    { id: "m2", title: "Concept Validation", date: "2024-12-15", status: "completed" },
    { id: "m3", title: "Lead Formula Selection", date: "2025-01-31", status: "completed" },
    { id: "m4", title: "Stability T0-T1M", date: "2025-02-28", status: "in-progress" },
    { id: "m5", title: "Stability T3M Complete", date: "2025-04-30", status: "pending" },
    { id: "m6", title: "Scale-Up Trials", date: "2025-05-15", status: "pending" },
    { id: "m7", title: "Production Release", date: "2025-06-01", status: "pending" },
    { id: "m8", title: "Market Launch", date: "2025-06-15", status: "pending" },
  ],
  "p2": [
    { id: "m9", title: "Reformulation Brief", date: "2024-09-15", status: "completed" },
    { id: "m10", title: "Regulatory Gap Analysis", date: "2024-10-01", status: "completed" },
    { id: "m11", title: "New Formula Development", date: "2024-11-30", status: "completed" },
    { id: "m12", title: "Stability T0-T1M", date: "2025-01-15", status: "completed" },
    { id: "m13", title: "Stability T3M Complete", date: "2025-03-01", status: "in-progress" },
    { id: "m14", title: "Regulatory Approval", date: "2025-03-15", status: "pending" },
    { id: "m15", title: "Market Launch", date: "2025-04-01", status: "pending" },
  ],
  "p3": [
    { id: "m16", title: "Project Initiation", date: "2024-10-01", status: "completed" },
    { id: "m17", title: "Dermatology Consultation", date: "2024-10-15", status: "completed" },
    { id: "m18", title: "Initial Formulations", date: "2024-12-01", status: "completed" },
    { id: "m19", title: "Lead Selection", date: "2025-02-01", status: "in-progress" },
    { id: "m20", title: "Clinical Testing", date: "2025-04-01", status: "pending" },
    { id: "m21", title: "Stability Complete", date: "2025-06-01", status: "pending" },
    { id: "m22", title: "Market Launch", date: "2025-08-01", status: "pending" },
  ],
  "p4": [
    { id: "m23", title: "Regulation Analysis", date: "2024-08-01", status: "completed" },
    { id: "m24", title: "UV Filter Reformulation", date: "2024-09-30", status: "completed" },
    { id: "m25", title: "SPF Testing", date: "2024-11-15", status: "completed" },
    { id: "m26", title: "Stability Complete", date: "2025-01-31", status: "completed" },
    { id: "m27", title: "Scale-Up Production", date: "2025-02-28", status: "in-progress" },
    { id: "m28", title: "Market Launch", date: "2025-03-15", status: "pending" },
  ],
  "p5": [
    { id: "m29", title: "Project Brief", date: "2025-01-15", status: "completed" },
    { id: "m30", title: "Concept Development", date: "2025-02-28", status: "in-progress" },
    { id: "m31", title: "Lead Selection", date: "2025-05-01", status: "pending" },
    { id: "m32", title: "Clinical Testing", date: "2025-07-01", status: "pending" },
    { id: "m33", title: "Market Launch", date: "2025-10-01", status: "pending" },
  ],
  "p6": [
    { id: "m34", title: "Project Kick-off", date: "2024-07-01", status: "completed" },
    { id: "m35", title: "Pediatric Safety Review", date: "2024-08-15", status: "completed" },
    { id: "m36", title: "Organic Ingredient Sourcing", date: "2024-09-30", status: "completed" },
    { id: "m37", title: "Formula Development", date: "2024-11-30", status: "completed" },
    { id: "m38", title: "Stability Testing", date: "2025-03-01", status: "in-progress" },
    { id: "m39", title: "Organic Certification", date: "2025-04-01", status: "pending" },
    { id: "m40", title: "Market Launch", date: "2025-05-01", status: "pending" },
  ],
}

export const projectActivities: Record<string, Activity[]> = {
  "p1": [
    { id: "a1", user: "Marie Curie", action: "updated formula", target: "Hydrating Day Cream v3.2", time: "2 hours ago", type: "formula" },
    { id: "a2", user: "Jean Dupont", action: "completed test", target: "T2M pH Stability", time: "4 hours ago", type: "test" },
    { id: "a3", user: "Sophie Martin", action: "uploaded document", target: "EU Compliance Report", time: "1 day ago", type: "document" },
    { id: "a4", user: "Marie Curie", action: "created trial", target: "HDC Trial #8", time: "1 day ago", type: "trial" },
    { id: "a5", user: "Pierre Bernard", action: "commented on", target: "Scale-up requirements", time: "2 days ago", type: "comment" },
  ],
  "p2": [
    { id: "a6", user: "Marie Curie", action: "updated formula", target: "Retinol Night Serum v5.3", time: "30 min ago", type: "formula" },
    { id: "a7", user: "Pierre Martin", action: "completed test", target: "Encapsulation stability", time: "2 hours ago", type: "test" },
    { id: "a8", user: "Marie Curie", action: "flagged risk", target: "Retinol degradation concern", time: "1 day ago", type: "comment" },
  ],
  "p3": [
    { id: "a9", user: "Emma Laurent", action: "updated formula", target: "Barrier Repair Cream v3.2", time: "1 hour ago", type: "formula" },
    { id: "a10", user: "Jean Dupont", action: "completed test", target: "T2M Microbial test", time: "3 hours ago", type: "test" },
    { id: "a11", user: "Clara Schmidt", action: "approved", target: "Dermatology test protocol", time: "1 day ago", type: "document" },
  ],
  "p4": [
    { id: "a12", user: "Lucas Bernard", action: "started", target: "Scale-up batch #1", time: "3 days ago", type: "trial" },
    { id: "a13", user: "Anna Martinez", action: "completed", target: "Final SPF verification", time: "1 week ago", type: "test" },
  ],
  "p5": [
    { id: "a14", user: "Emma Laurent", action: "created formula", target: "Purifying Cleanser v0.3", time: "1 day ago", type: "formula" },
    { id: "a15", user: "Emma Laurent", action: "uploaded", target: "Acne efficacy research", time: "2 days ago", type: "document" },
  ],
  "p6": [
    { id: "a16", user: "Isabelle Moreau", action: "updated formula", target: "Gentle Body Wash v2.4", time: "5 hours ago", type: "formula" },
    { id: "a17", user: "Thomas Petit", action: "completed test", target: "Pediatric safety panel", time: "1 day ago", type: "test" },
    { id: "a18", user: "Sophie Martin", action: "submitted", target: "Organic certification application", time: "3 days ago", type: "document" },
  ],
}

// ============================================================================
// HELPER FUNCTIONS
// ============================================================================

export function getProjectById(id: string): Project | undefined {
  return projects.find(p => p.id === id)
}

export function getProjectFormulas(projectId: string): Formula[] {
  return projectFormulas[projectId] || []
}

export function getProjectMilestones(projectId: string): Milestone[] {
  return projectMilestones[projectId] || []
}

export function getProjectActivities(projectId: string): Activity[] {
  return projectActivities[projectId] || []
}

export function getBrandById(id: string): Brand | undefined {
  return brands.find(b => b.id === id)
}

export function getProjectsByBrand(brandId: string): Project[] {
  return projects.filter(p => p.brandId === brandId)
}
