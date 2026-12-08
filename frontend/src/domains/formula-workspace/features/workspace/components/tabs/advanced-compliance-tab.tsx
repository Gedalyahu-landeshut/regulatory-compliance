"use client"

import { useState, useMemo } from "react"
import { useWorkspace } from "../../../../contexts/workspace-context"
import { MOCK_BLACKLISTS } from "../../../../lib/mock-data"
import { calculateBlacklistCompliance } from "../../../../lib/compliance-service"
import {
    ShieldCheck,
    Globe,
    FlaskConical,
    ArrowRightLeft,
    FileText,
    Activity,
    AlertTriangle,
    CheckCircle2,
    XCircle,
    RefreshCw,
    Sparkles,
    Zap,
    Clock,
    TrendingDown,
    Package,
    Factory,
    ChevronRight,
    ExternalLink,
    Boxes,
    DollarSign,
    Calendar,
    Building2,
    FlaskRound,
    Truck,
    Shield,
    Play,
    Check
} from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from "@/shared/ui/card"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { Progress } from "@/shared/ui/progress"
import { Slider } from "@/shared/ui/slider"
import { cn } from "@/shared/lib/utils"

// ============================================================================
// REGULATORY CASCADE INTELLIGENCE - THE KILLER FEATURE
// ============================================================================

interface RegulatoryAlert {
    id: string
    type: 'ban' | 'restriction' | 'review' | 'labeling'
    severity: 'critical' | 'high' | 'medium'
    ingredient: string
    casNumber: string
    regulation: string
    market: string
    effectiveDate: string
    daysRemaining: number
    source: string
    sourceUrl: string
    affectedFormulas: {
        id: string
        code: string
        name: string
        brand: string
        concentration: number
        annualRevenue: number
        status: 'in-development' | 'production' | 'best-seller'
    }[]
    totalRevenueAtRisk: number
    alternativeIngredients: {
        name: string
        casNumber: string
        functionalEquivalence: number // 0-100%
        costDelta: number // €/kg difference
        inStock: boolean
        stockQuantity: number
        leadTime: string
        suppliers: string[]
        worksForAllFormulas: boolean
        complianceScore: number
    }[]
    portfolioFixAvailable: boolean
}

const MOCK_REGULATORY_ALERTS: RegulatoryAlert[] = [
    {
        id: 'alert-1',
        type: 'ban',
        severity: 'critical',
        ingredient: 'Lilial (Butylphenyl Methylpropional)',
        casNumber: '80-54-6',
        regulation: 'EU Cosmetics Regulation (EC) No 1223/2009 - Annex II',
        market: 'European Union',
        effectiveDate: '2025-03-01',
        daysRemaining: 47,
        source: 'Official Journal of the European Union',
        sourceUrl: 'https://eur-lex.europa.eu',
        affectedFormulas: [
            { id: 'f1', code: 'HDC-2024-001', name: 'Hydrating Day Cream', brand: 'EcoLuxe', concentration: 0.12, annualRevenue: 2400000, status: 'best-seller' },
            { id: 'f2', code: 'AAS-2024-003', name: 'Anti-Age Serum Premium', brand: 'EcoLuxe', concentration: 0.08, annualRevenue: 1800000, status: 'production' },
            { id: 'f3', code: 'BLS-2024-007', name: 'Body Lotion Silk', brand: 'DermaPure', concentration: 0.15, annualRevenue: 950000, status: 'production' },
            { id: 'f4', code: 'PFM-2024-012', name: 'Parfum Élégance', brand: 'LuxeScent', concentration: 0.45, annualRevenue: 3200000, status: 'best-seller' },
            { id: 'f5', code: 'SHW-2024-019', name: 'Shower Gel Fresh', brand: 'DermaPure', concentration: 0.05, annualRevenue: 420000, status: 'production' },
        ],
        totalRevenueAtRisk: 8770000,
        alternativeIngredients: [
            {
                name: 'Lyral-Free Fragrance Complex LX-47',
                casNumber: 'Proprietary',
                functionalEquivalence: 94,
                costDelta: 2.40,
                inStock: true,
                stockQuantity: 850,
                leadTime: '2-3 days',
                suppliers: ['Givaudan', 'Firmenich'],
                worksForAllFormulas: true,
                complianceScore: 100
            },
            {
                name: 'Hydroxycitronellal',
                casNumber: '107-75-5',
                functionalEquivalence: 78,
                costDelta: -0.80,
                inStock: true,
                stockQuantity: 1200,
                leadTime: '1-2 days',
                suppliers: ['BASF', 'Symrise'],
                worksForAllFormulas: false,
                complianceScore: 100
            },
            {
                name: 'Iso E Super',
                casNumber: '54464-57-2',
                functionalEquivalence: 71,
                costDelta: 1.20,
                inStock: false,
                stockQuantity: 0,
                leadTime: '2-3 weeks',
                suppliers: ['IFF'],
                worksForAllFormulas: false,
                complianceScore: 100
            }
        ],
        portfolioFixAvailable: true
    },
    {
        id: 'alert-2',
        type: 'restriction',
        severity: 'high',
        ingredient: 'Methylisothiazolinone (MIT)',
        casNumber: '2682-20-4',
        regulation: 'China NMPA Cosmetics Ingredient Safety Technical Standard',
        market: 'China',
        effectiveDate: '2025-06-01',
        daysRemaining: 139,
        source: 'NMPA Official Announcement',
        sourceUrl: 'https://www.nmpa.gov.cn',
        affectedFormulas: [
            { id: 'f6', code: 'RCL-2024-045', name: 'Rinse-Off Cleanser', brand: 'DermaPure', concentration: 0.0015, annualRevenue: 680000, status: 'production' },
            { id: 'f7', code: 'SHP-2024-051', name: 'Volumizing Shampoo', brand: 'HairPro', concentration: 0.0010, annualRevenue: 520000, status: 'production' },
        ],
        totalRevenueAtRisk: 1200000,
        alternativeIngredients: [
            {
                name: 'Phenoxyethanol + Ethylhexylglycerin',
                casNumber: '122-99-6 / 70445-33-9',
                functionalEquivalence: 92,
                costDelta: 0.90,
                inStock: true,
                stockQuantity: 2400,
                leadTime: '1-2 days',
                suppliers: ['Ashland', 'Clariant'],
                worksForAllFormulas: true,
                complianceScore: 100
            }
        ],
        portfolioFixAvailable: true
    },
    {
        id: 'alert-3',
        type: 'review',
        severity: 'medium',
        ingredient: 'Titanium Dioxide (CI 77891)',
        casNumber: '13463-67-7',
        regulation: 'EU SCCS Opinion Review - Nano form in spray products',
        market: 'European Union',
        effectiveDate: '2025-12-31',
        daysRemaining: 352,
        source: 'Scientific Committee on Consumer Safety (SCCS)',
        sourceUrl: 'https://ec.europa.eu/health/scientific_committees',
        affectedFormulas: [
            { id: 'f8', code: 'SPF-2024-088', name: 'Sunscreen Spray SPF50', brand: 'SunShield', concentration: 4.50, annualRevenue: 1950000, status: 'best-seller' },
            { id: 'f9', code: 'SPF-2024-089', name: 'Sport Mist SPF30', brand: 'SunShield', concentration: 3.20, annualRevenue: 890000, status: 'production' },
        ],
        totalRevenueAtRisk: 2840000,
        alternativeIngredients: [
            {
                name: 'Zinc Oxide (Non-nano)',
                casNumber: '1314-13-2',
                functionalEquivalence: 85,
                costDelta: 3.50,
                inStock: true,
                stockQuantity: 600,
                leadTime: '3-5 days',
                suppliers: ['BASF', 'Evonik'],
                worksForAllFormulas: true,
                complianceScore: 100
            }
        ],
        portfolioFixAvailable: true
    }
]

function RegulatoryCascadeIntelligence() {
    const [selectedAlert, setSelectedAlert] = useState<RegulatoryAlert | null>(MOCK_REGULATORY_ALERTS[0])
    const [isApplyingFix, setIsApplyingFix] = useState(false)
    const [fixApplied, setFixApplied] = useState<string[]>([])
    const [selectedAlternative, setSelectedAlternative] = useState<string | null>(null)

    const totalRevenueAtRisk = MOCK_REGULATORY_ALERTS.reduce((sum, alert) => sum + alert.totalRevenueAtRisk, 0)
    const totalAffectedFormulas = MOCK_REGULATORY_ALERTS.reduce((sum, alert) => sum + alert.affectedFormulas.length, 0)
    const criticalAlerts = MOCK_REGULATORY_ALERTS.filter(a => a.severity === 'critical').length

    const handleApplyPortfolioFix = (alertId: string, alternativeName: string) => {
        setIsApplyingFix(true)
        setSelectedAlternative(alternativeName)

        // Simulate applying the fix
        setTimeout(() => {
            setFixApplied(prev => [...prev, alertId])
            setIsApplyingFix(false)
            setSelectedAlternative(null)
        }, 2500)
    }

    const getSeverityColor = (severity: string) => {
        switch (severity) {
            case 'critical': return 'bg-red-500'
            case 'high': return 'bg-orange-500'
            case 'medium': return 'bg-yellow-500'
            default: return 'bg-zinc-500'
        }
    }

    const getTypeLabel = (type: string) => {
        switch (type) {
            case 'ban': return { label: 'BAN', color: 'bg-red-100 text-red-700 border-red-200' }
            case 'restriction': return { label: 'RESTRICTION', color: 'bg-orange-100 text-orange-700 border-orange-200' }
            case 'review': return { label: 'UNDER REVIEW', color: 'bg-yellow-100 text-yellow-700 border-yellow-200' }
            case 'labeling': return { label: 'LABELING', color: 'bg-blue-100 text-blue-700 border-blue-200' }
            default: return { label: type.toUpperCase(), color: 'bg-zinc-100 text-zinc-700 border-zinc-200' }
        }
    }

    return (
        <section className="mb-10">
            <div className="flex items-center justify-between mb-6">
                <div className="flex items-center gap-3">
                    <div className="p-2 bg-gradient-to-br from-red-500 to-orange-500 rounded-xl">
                        <Zap className="h-6 w-6 text-white" />
                    </div>
                    <div>
                        <h3 className="text-xl font-bold text-zinc-900">Regulatory Cascade Intelligence</h3>
                        <p className="text-sm text-zinc-500">Real-time regulatory watch with portfolio-wide impact analysis</p>
                    </div>
                </div>
                <div className="flex items-center gap-4">
                    <div className="text-right">
                        <p className="text-xs text-zinc-500 uppercase tracking-wide">Total Revenue at Risk</p>
                        <p className="text-2xl font-bold text-red-600">€{(totalRevenueAtRisk / 1000000).toFixed(1)}M</p>
                    </div>
                    <div className="h-10 w-px bg-zinc-200" />
                    <div className="text-right">
                        <p className="text-xs text-zinc-500 uppercase tracking-wide">Formulas Affected</p>
                        <p className="text-2xl font-bold text-zinc-900">{totalAffectedFormulas}</p>
                    </div>
                    <div className="h-10 w-px bg-zinc-200" />
                    <div className="text-right">
                        <p className="text-xs text-zinc-500 uppercase tracking-wide">Critical Alerts</p>
                        <p className="text-2xl font-bold text-red-600">{criticalAlerts}</p>
                    </div>
                </div>
            </div>

            <div className="grid grid-cols-12 gap-6">
                {/* Alert List - Left Panel */}
                <div className="col-span-4 space-y-3">
                    {MOCK_REGULATORY_ALERTS.map(alert => {
                        const isFixed = fixApplied.includes(alert.id)
                        const typeInfo = getTypeLabel(alert.type)

                        return (
                            <Card
                                key={alert.id}
                                className={cn(
                                    "cursor-pointer transition-all hover:shadow-md",
                                    selectedAlert?.id === alert.id && "ring-2 ring-violet-500 shadow-md",
                                    isFixed && "opacity-60"
                                )}
                                onClick={() => !isFixed && setSelectedAlert(alert)}
                            >
                                <CardContent className="p-4">
                                    <div className="flex items-start justify-between mb-3">
                                        <div className="flex items-center gap-2">
                                            <div className={cn("w-2 h-2 rounded-full", getSeverityColor(alert.severity))} />
                                            <Badge variant="outline" className={cn("text-[10px] font-bold", typeInfo.color)}>
                                                {typeInfo.label}
                                            </Badge>
                                        </div>
                                        {isFixed ? (
                                            <Badge className="bg-green-100 text-green-700 border-green-200">
                                                <Check className="h-3 w-3 mr-1" />
                                                FIXED
                                            </Badge>
                                        ) : (
                                            <div className={cn(
                                                "flex items-center gap-1 px-2 py-1 rounded text-xs font-bold",
                                                alert.daysRemaining <= 60 ? "bg-red-100 text-red-700" :
                                                    alert.daysRemaining <= 180 ? "bg-orange-100 text-orange-700" : "bg-zinc-100 text-zinc-700"
                                            )}>
                                                <Clock className="h-3 w-3" />
                                                {alert.daysRemaining}d
                                            </div>
                                        )}
                                    </div>

                                    <h4 className="font-semibold text-zinc-900 text-sm mb-1 line-clamp-1">{alert.ingredient}</h4>
                                    <p className="text-xs text-zinc-500 mb-3">{alert.market}</p>

                                    <div className="flex items-center justify-between text-xs">
                                        <span className="text-zinc-500">
                                            <span className="font-semibold text-zinc-900">{alert.affectedFormulas.length}</span> formulas
                                        </span>
                                        <span className="font-semibold text-red-600">
                                            €{(alert.totalRevenueAtRisk / 1000000).toFixed(2)}M at risk
                                        </span>
                                    </div>
                                </CardContent>
                            </Card>
                        )
                    })}
                </div>

                {/* Alert Detail - Right Panel */}
                {selectedAlert && !fixApplied.includes(selectedAlert.id) && (
                    <div className="col-span-8">
                        <Card className="border-2 border-zinc-200">
                            <CardHeader className="border-b bg-zinc-50/50">
                                <div className="flex items-start justify-between">
                                    <div>
                                        <div className="flex items-center gap-2 mb-2">
                                            <Badge variant="outline" className={cn("font-bold", getTypeLabel(selectedAlert.type).color)}>
                                                {getTypeLabel(selectedAlert.type).label}
                                            </Badge>
                                            <Badge variant="outline" className="text-zinc-600">
                                                CAS: {selectedAlert.casNumber}
                                            </Badge>
                                        </div>
                                        <CardTitle className="text-xl">{selectedAlert.ingredient}</CardTitle>
                                        <CardDescription className="mt-1">
                                            {selectedAlert.regulation}
                                        </CardDescription>
                                    </div>
                                    <div className="text-right">
                                        <div className={cn(
                                            "inline-flex items-center gap-2 px-4 py-2 rounded-lg font-bold",
                                            selectedAlert.daysRemaining <= 60 ? "bg-red-100 text-red-700" :
                                                selectedAlert.daysRemaining <= 180 ? "bg-orange-100 text-orange-700" : "bg-zinc-100 text-zinc-700"
                                        )}>
                                            <Calendar className="h-4 w-4" />
                                            {selectedAlert.daysRemaining} days remaining
                                        </div>
                                        <p className="text-xs text-zinc-500 mt-1">
                                            Effective: {new Date(selectedAlert.effectiveDate).toLocaleDateString('en-US', { month: 'long', day: 'numeric', year: 'numeric' })}
                                        </p>
                                    </div>
                                </div>
                            </CardHeader>

                            <CardContent className="p-6 space-y-6">
                                {/* Business Impact Summary */}
                                <div className="grid grid-cols-4 gap-4">
                                    <div className="p-4 rounded-xl bg-red-50 border border-red-100">
                                        <div className="flex items-center gap-2 mb-2">
                                            <DollarSign className="h-4 w-4 text-red-500" />
                                            <span className="text-xs text-red-600 font-medium">Revenue at Risk</span>
                                        </div>
                                        <p className="text-2xl font-bold text-red-700">€{(selectedAlert.totalRevenueAtRisk / 1000000).toFixed(2)}M</p>
                                    </div>
                                    <div className="p-4 rounded-xl bg-orange-50 border border-orange-100">
                                        <div className="flex items-center gap-2 mb-2">
                                            <FlaskRound className="h-4 w-4 text-orange-500" />
                                            <span className="text-xs text-orange-600 font-medium">Formulas Affected</span>
                                        </div>
                                        <p className="text-2xl font-bold text-orange-700">{selectedAlert.affectedFormulas.length}</p>
                                    </div>
                                    <div className="p-4 rounded-xl bg-violet-50 border border-violet-100">
                                        <div className="flex items-center gap-2 mb-2">
                                            <Building2 className="h-4 w-4 text-violet-500" />
                                            <span className="text-xs text-violet-600 font-medium">Brands Impacted</span>
                                        </div>
                                        <p className="text-2xl font-bold text-violet-700">
                                            {new Set(selectedAlert.affectedFormulas.map(f => f.brand)).size}
                                        </p>
                                    </div>
                                    <div className="p-4 rounded-xl bg-zinc-100 border border-zinc-200">
                                        <div className="flex items-center gap-2 mb-2">
                                            <Globe className="h-4 w-4 text-zinc-500" />
                                            <span className="text-xs text-zinc-600 font-medium">Market</span>
                                        </div>
                                        <p className="text-lg font-bold text-zinc-700">{selectedAlert.market}</p>
                                    </div>
                                </div>

                                {/* Affected Formulas Table */}
                                <div>
                                    <h4 className="font-semibold text-zinc-900 mb-3 flex items-center gap-2">
                                        <Boxes className="h-4 w-4 text-zinc-500" />
                                        Affected Formulas in Your Portfolio
                                    </h4>
                                    <div className="border rounded-lg overflow-hidden">
                                        <table className="w-full text-sm">
                                            <thead className="bg-zinc-50 border-b">
                                                <tr>
                                                    <th className="px-4 py-2 text-left text-xs font-semibold text-zinc-500 uppercase">Formula</th>
                                                    <th className="px-4 py-2 text-left text-xs font-semibold text-zinc-500 uppercase">Brand</th>
                                                    <th className="px-4 py-2 text-right text-xs font-semibold text-zinc-500 uppercase">Concentration</th>
                                                    <th className="px-4 py-2 text-right text-xs font-semibold text-zinc-500 uppercase">Annual Revenue</th>
                                                    <th className="px-4 py-2 text-center text-xs font-semibold text-zinc-500 uppercase">Status</th>
                                                </tr>
                                            </thead>
                                            <tbody className="divide-y">
                                                {selectedAlert.affectedFormulas.map(formula => (
                                                    <tr key={formula.id} className="hover:bg-zinc-50">
                                                        <td className="px-4 py-3">
                                                            <div>
                                                                <p className="font-medium text-zinc-900">{formula.name}</p>
                                                                <p className="text-xs text-zinc-500 font-mono">{formula.code}</p>
                                                            </div>
                                                        </td>
                                                        <td className="px-4 py-3 text-zinc-600">{formula.brand}</td>
                                                        <td className="px-4 py-3 text-right font-mono text-zinc-900">{formula.concentration}%</td>
                                                        <td className="px-4 py-3 text-right font-semibold text-zinc-900">
                                                            €{(formula.annualRevenue / 1000).toFixed(0)}K
                                                        </td>
                                                        <td className="px-4 py-3 text-center">
                                                            <Badge variant="outline" className={cn(
                                                                "text-[10px]",
                                                                formula.status === 'best-seller' && "bg-violet-100 text-violet-700 border-violet-200",
                                                                formula.status === 'production' && "bg-green-100 text-green-700 border-green-200",
                                                                formula.status === 'in-development' && "bg-zinc-100 text-zinc-700 border-zinc-200"
                                                            )}>
                                                                {formula.status === 'best-seller' && '★ '}{formula.status.replace('-', ' ')}
                                                            </Badge>
                                                        </td>
                                                    </tr>
                                                ))}
                                            </tbody>
                                        </table>
                                    </div>
                                </div>

                                {/* Smart Alternatives - THE KILLER PART */}
                                <div className="bg-gradient-to-br from-violet-50 to-purple-50 rounded-xl p-6 border border-violet-200">
                                    <div className="flex items-center justify-between mb-4">
                                        <h4 className="font-bold text-violet-900 flex items-center gap-2">
                                            <Sparkles className="h-5 w-5 text-violet-600" />
                                            Smart Portfolio-Wide Alternatives
                                        </h4>
                                        <Badge className="bg-violet-600 text-white">
                                            AI-Optimized
                                        </Badge>
                                    </div>

                                    <div className="space-y-3">
                                        {selectedAlert.alternativeIngredients.map((alt, idx) => (
                                            <div
                                                key={idx}
                                                className={cn(
                                                    "bg-white rounded-lg border p-4 transition-all",
                                                    alt.worksForAllFormulas ? "border-violet-300 shadow-sm" : "border-zinc-200",
                                                    idx === 0 && "ring-2 ring-violet-500 ring-offset-2"
                                                )}
                                            >
                                                <div className="flex items-start justify-between mb-3">
                                                    <div>
                                                        <div className="flex items-center gap-2 mb-1">
                                                            <h5 className="font-semibold text-zinc-900">{alt.name}</h5>
                                                            {idx === 0 && (
                                                                <Badge className="bg-violet-100 text-violet-700 text-[10px]">
                                                                    RECOMMENDED
                                                                </Badge>
                                                            )}
                                                            {alt.worksForAllFormulas && (
                                                                <Badge className="bg-green-100 text-green-700 text-[10px]">
                                                                    WORKS FOR ALL {selectedAlert.affectedFormulas.length} FORMULAS
                                                                </Badge>
                                                            )}
                                                        </div>
                                                        <p className="text-xs text-zinc-500">CAS: {alt.casNumber}</p>
                                                    </div>
                                                    {alt.worksForAllFormulas && selectedAlert.portfolioFixAvailable && (
                                                        <Button
                                                            size="sm"
                                                            className="bg-violet-600 hover:bg-violet-700 text-white"
                                                            disabled={isApplyingFix}
                                                            onClick={() => handleApplyPortfolioFix(selectedAlert.id, alt.name)}
                                                        >
                                                            {isApplyingFix && selectedAlternative === alt.name ? (
                                                                <>
                                                                    <RefreshCw className="h-3 w-3 mr-2 animate-spin" />
                                                                    Applying to {selectedAlert.affectedFormulas.length} formulas...
                                                                </>
                                                            ) : (
                                                                <>
                                                                    <Play className="h-3 w-3 mr-2" />
                                                                    Apply to Entire Portfolio
                                                                </>
                                                            )}
                                                        </Button>
                                                    )}
                                                </div>

                                                <div className="grid grid-cols-6 gap-4 text-sm">
                                                    <div>
                                                        <p className="text-xs text-zinc-500 mb-1">Equivalence</p>
                                                        <div className="flex items-center gap-2">
                                                            <div className="flex-1 h-2 bg-zinc-200 rounded-full overflow-hidden">
                                                                <div
                                                                    className={cn(
                                                                        "h-full rounded-full",
                                                                        alt.functionalEquivalence >= 90 ? "bg-green-500" :
                                                                            alt.functionalEquivalence >= 75 ? "bg-yellow-500" : "bg-orange-500"
                                                                    )}
                                                                    style={{ width: `${alt.functionalEquivalence}%` }}
                                                                />
                                                            </div>
                                                            <span className="font-semibold text-zinc-900">{alt.functionalEquivalence}%</span>
                                                        </div>
                                                    </div>
                                                    <div>
                                                        <p className="text-xs text-zinc-500 mb-1">Cost Delta</p>
                                                        <p className={cn(
                                                            "font-semibold",
                                                            alt.costDelta > 0 ? "text-orange-600" : "text-green-600"
                                                        )}>
                                                            {alt.costDelta > 0 ? '+' : ''}{alt.costDelta.toFixed(2)} €/kg
                                                        </p>
                                                    </div>
                                                    <div>
                                                        <p className="text-xs text-zinc-500 mb-1">In Stock</p>
                                                        <div className="flex items-center gap-1">
                                                            {alt.inStock ? (
                                                                <>
                                                                    <CheckCircle2 className="h-4 w-4 text-green-500" />
                                                                    <span className="font-medium text-green-700">{alt.stockQuantity} kg</span>
                                                                </>
                                                            ) : (
                                                                <>
                                                                    <XCircle className="h-4 w-4 text-red-500" />
                                                                    <span className="text-red-700">Out of stock</span>
                                                                </>
                                                            )}
                                                        </div>
                                                    </div>
                                                    <div>
                                                        <p className="text-xs text-zinc-500 mb-1">Lead Time</p>
                                                        <div className="flex items-center gap-1">
                                                            <Truck className="h-3 w-3 text-zinc-400" />
                                                            <span className="font-medium text-zinc-700">{alt.leadTime}</span>
                                                        </div>
                                                    </div>
                                                    <div>
                                                        <p className="text-xs text-zinc-500 mb-1">Compliance</p>
                                                        <div className="flex items-center gap-1">
                                                            <Shield className="h-4 w-4 text-green-500" />
                                                            <span className="font-semibold text-green-700">{alt.complianceScore}%</span>
                                                        </div>
                                                    </div>
                                                    <div>
                                                        <p className="text-xs text-zinc-500 mb-1">Suppliers</p>
                                                        <p className="text-zinc-700 text-xs">{alt.suppliers.join(', ')}</p>
                                                    </div>
                                                </div>
                                            </div>
                                        ))}
                                    </div>

                                    <div className="mt-4 p-3 bg-white/60 rounded-lg border border-violet-200">
                                        <p className="text-xs text-violet-700 flex items-center gap-2">
                                            <Sparkles className="h-4 w-4" />
                                            <strong>One-Click Portfolio Fix:</strong> Apply the recommended alternative to all {selectedAlert.affectedFormulas.length} affected formulas instantly.
                                            Estimated time saved: <strong>{selectedAlert.affectedFormulas.length * 2} hours</strong> of manual reformulation work.
                                        </p>
                                    </div>
                                </div>

                                {/* Source & Legal */}
                                <div className="flex items-center justify-between pt-4 border-t text-xs text-zinc-500">
                                    <div className="flex items-center gap-1">
                                        <FileText className="h-3 w-3" />
                                        Source: {selectedAlert.source}
                                    </div>
                                    <a
                                        href={selectedAlert.sourceUrl}
                                        target="_blank"
                                        rel="noopener noreferrer"
                                        className="flex items-center gap-1 text-violet-600 hover:text-violet-800"
                                    >
                                        View Official Document
                                        <ExternalLink className="h-3 w-3" />
                                    </a>
                                </div>
                            </CardContent>
                        </Card>
                    </div>
                )}

                {/* Success State */}
                {selectedAlert && fixApplied.includes(selectedAlert.id) && (
                    <div className="col-span-8 flex items-center justify-center">
                        <Card className="border-2 border-green-200 bg-green-50 max-w-lg">
                            <CardContent className="p-8 text-center">
                                <div className="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
                                    <CheckCircle2 className="h-8 w-8 text-green-600" />
                                </div>
                                <h3 className="text-xl font-bold text-green-900 mb-2">Portfolio Fix Applied!</h3>
                                <p className="text-green-700 mb-4">
                                    Successfully updated {selectedAlert.affectedFormulas.length} formulas with the compliant alternative.
                                    All affected products are now ready for the {selectedAlert.market} market.
                                </p>
                                <div className="flex items-center justify-center gap-2 text-sm text-green-600">
                                    <Clock className="h-4 w-4" />
                                    Estimated {selectedAlert.affectedFormulas.length * 2} hours of work saved
                                </div>
                            </CardContent>
                        </Card>
                    </div>
                )}
            </div>
        </section>
    )
}

// ============================================================================
// MAIN COMPONENT
// ============================================================================

export function AdvancedComplianceTab() {
    const { state: { trial } } = useWorkspace()
    const [isReformulating, setIsReformulating] = useState(false)
    const [simulationMode, setSimulationMode] = useState(false)
    const [simulatedTrial, setSimulatedTrial] = useState(trial)
    const [dossierOpen, setDossierOpen] = useState(false)
    const [reformulationProposal, setReformulationProposal] = useState<{
        changes: { type: 'replace' | 'adjust'; item: string; description: string; impact: string }[]
        scoreImprovement: number
        costImpact: number
    } | null>(null)

    // Compute global compliance matrix
    const globalMatrix = useMemo(() => {
        const currentTrial = simulationMode ? simulatedTrial : trial
        if (!currentTrial) return []
        return MOCK_BLACKLISTS.map(blacklist => ({
            blacklist,
            result: calculateBlacklistCompliance(currentTrial, blacklist)
        }))
    }, [trial, simulatedTrial, simulationMode])

    // Find risk items (items with alerts)
    const riskItems = useMemo(() => {
        const currentTrial = simulationMode ? simulatedTrial : trial
        if (!currentTrial) return []
        return currentTrial.items.filter(item => item.alerts && item.alerts.length > 0)
    }, [trial, simulatedTrial, simulationMode])

    // Handle simulation slider changes
    const handleSimulationChange = (itemId: string, newPercentage: number) => {
        if (!simulatedTrial) return
        setSimulatedTrial({
            ...simulatedTrial,
            items: simulatedTrial.items.map(item =>
                item.id === itemId ? { ...item, percentage: newPercentage } : item
            )
        })
    }

    const handleAutoReformulate = () => {
        setIsReformulating(true)
        // Simulate AI calculation
        setTimeout(() => {
            setReformulationProposal({
                changes: [
                    {
                        type: 'replace',
                        item: 'Methylparaben',
                        description: 'Replace Methylparaben (0.4%) with Geogard 221 (0.8%)',
                        impact: 'Eliminates forbidden substance'
                    },
                    {
                        type: 'adjust',
                        item: 'Glycerin',
                        description: 'Reduce Glycerin from 5.0% to 4.6% to balance formula',
                        impact: 'Maintains 100% total'
                    }
                ],
                scoreImprovement: 25, // +25%
                costImpact: 0.12 // +0.12€/kg
            })
            setIsReformulating(false)
        }, 1500)
    }

    const applyReformulation = () => {
        if (!simulatedTrial || !reformulationProposal) return

        // Mock application of changes
        const updatedItems = simulatedTrial.items.map(item => {
            if (item.inciName.includes("Methylparaben")) {
                return {
                    ...item,
                    rawMaterialName: "Geogard 221",
                    inciName: "Dehydroacetic Acid, Benzyl Alcohol",
                    percentage: 0.8,
                    alerts: [] // Clear alerts
                }
            }
            if (item.inciName.includes("Glycerin")) {
                return { ...item, percentage: 4.6 }
            }
            return item
        })

        setSimulatedTrial({
            ...simulatedTrial,
            items: updatedItems
        })
        setReformulationProposal(null)
        setSimulationMode(true) // Ensure we are in simulation mode to see results
    }

    return (
        <div className="flex flex-col h-full bg-muted/10 animate-in fade-in duration-500">
            {/* Header */}
            <div className="flex items-center justify-between px-8 py-6 bg-background border-b">
                <div className="flex items-center gap-4">
                    <div className="p-3 bg-purple-100 rounded-xl">
                        <Sparkles className="h-8 w-8 text-purple-600" />
                    </div>
                    <div>
                        <h2 className="text-2xl font-bold tracking-tight">Advanced Compliance 360°</h2>
                        <p className="text-muted-foreground">
                            Expert-level regulatory analysis, simulation, and global market strategy
                        </p>
                    </div>
                </div>
                <div className="flex gap-2">
                    <Button
                        variant="default"
                        className="bg-gradient-to-r from-indigo-500 to-purple-600 hover:from-indigo-600 hover:to-purple-700 text-white shadow-md"
                        onClick={handleAutoReformulate}
                        disabled={isReformulating || globalMatrix.every(m => m.result.score === 100)}
                    >
                        {isReformulating ? (
                            <>
                                <RefreshCw className="mr-2 h-4 w-4 animate-spin" />
                                Solving Formula...
                            </>
                        ) : (
                            <>
                                <Sparkles className="mr-2 h-4 w-4" />
                                Auto-Reformulate
                            </>
                        )}
                    </Button>
                    <Button
                        variant={simulationMode ? "secondary" : "outline"}
                        onClick={() => {
                            setSimulationMode(!simulationMode)
                            if (simulationMode) setSimulatedTrial(trial) // Reset on exit
                        }}
                        className={cn(simulationMode && "bg-purple-100 text-purple-900 hover:bg-purple-200")}
                    >
                        <FlaskConical className="mr-2 h-4 w-4" />
                        {simulationMode ? "Exit Simulation" : "What-If Simulation"}
                    </Button>
                    <Button variant="outline" onClick={() => setDossierOpen(true)}>
                        <FileText className="mr-2 h-4 w-4" />
                        Generate Dossier
                    </Button>
                </div>
            </div>

            <div className="flex-1 overflow-y-auto p-8">
                <div className="max-w-7xl mx-auto space-y-8">

                    {/* Feature 6: Auto-Reformulation Proposal */}
                    {reformulationProposal && (
                        <div className="animate-in slide-in-from-top-4 fade-in duration-500 mb-8">
                            <Card className="border-2 border-purple-500/20 bg-purple-50/50 shadow-lg">
                                <CardHeader>
                                    <div className="flex items-center justify-between">
                                        <div className="space-y-1">
                                            <CardTitle className="text-xl text-purple-900 flex items-center gap-2">
                                                <Sparkles className="h-5 w-5 text-purple-600" />
                                                Optimized Formula Solution Found
                                            </CardTitle>
                                            <CardDescription>
                                                Our engine found a path to 100% compliance across all selected markets.
                                            </CardDescription>
                                        </div>
                                        <div className="flex items-center gap-4">
                                            <div className="text-right">
                                                <div className="text-sm text-muted-foreground">Compliance Gain</div>
                                                <div className="text-xl font-bold text-green-600">+{reformulationProposal.scoreImprovement}%</div>
                                            </div>
                                            <div className="text-right border-l pl-4">
                                                <div className="text-sm text-muted-foreground">Cost Impact</div>
                                                <div className="text-xl font-bold text-orange-600">+{reformulationProposal.costImpact}€/kg</div>
                                            </div>
                                        </div>
                                    </div>
                                </CardHeader>
                                <CardContent>
                                    <div className="bg-white rounded-lg border p-4 mb-6">
                                        <h4 className="font-medium mb-3 text-sm text-muted-foreground uppercase tracking-wider">Proposed Changes</h4>
                                        <div className="space-y-3">
                                            {reformulationProposal.changes.map((change, idx) => (
                                                <div key={idx} className="flex items-start gap-3 p-2 hover:bg-slate-50 rounded transition-colors">
                                                    {change.type === 'replace' ? (
                                                        <ArrowRightLeft className="h-5 w-5 text-blue-500 mt-0.5" />
                                                    ) : (
                                                        <Activity className="h-5 w-5 text-orange-500 mt-0.5" />
                                                    )}
                                                    <div>
                                                        <div className="font-medium text-slate-900">{change.description}</div>
                                                        <div className="text-sm text-slate-500">{change.impact}</div>
                                                    </div>
                                                </div>
                                            ))}
                                        </div>
                                    </div>
                                    <div className="flex justify-end gap-3">
                                        <Button variant="ghost" onClick={() => setReformulationProposal(null)}>Dismiss</Button>
                                        <Button onClick={applyReformulation} className="bg-purple-600 hover:bg-purple-700">
                                            Apply Changes to Simulation
                                        </Button>
                                    </div>
                                </CardContent>
                            </Card>
                        </div>
                    )}

                    {/* KILLER FEATURE: Regulatory Cascade Intelligence */}
                    <RegulatoryCascadeIntelligence />

                    {/* Feature 1: Global Market Matrix */}
                    <section>
                        <h3 className="text-lg font-semibold mb-4 flex items-center gap-2">
                            <Globe className="h-5 w-5 text-blue-500" />
                            Global Market Matrix
                        </h3>
                        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                            {globalMatrix.map(({ blacklist, result }) => (
                                <Card key={blacklist.id} className="hover:shadow-md transition-shadow">
                                    <CardHeader className="pb-2">
                                        <div className="flex justify-between items-start">
                                            <CardTitle className="text-base">{blacklist.name}</CardTitle>
                                            {result.overallStatus === 'pass' && <CheckCircle2 className="h-5 w-5 text-green-500" />}
                                            {result.overallStatus === 'fail' && <XCircle className="h-5 w-5 text-red-500" />}
                                            {result.overallStatus === 'warning' && <AlertTriangle className="h-5 w-5 text-orange-500" />}
                                        </div>
                                        <CardDescription>{blacklist.description}</CardDescription>
                                    </CardHeader>
                                    <CardContent>
                                        <div className="flex items-end gap-2 mb-2">
                                            <span className="text-2xl font-bold">{result.score}%</span>
                                            <span className="text-xs text-muted-foreground mb-1">compliance score</span>
                                        </div>
                                        <Progress value={result.score} className={cn("h-2",
                                            result.score === 100 ? "bg-green-100 [&>div]:bg-green-500" :
                                                result.score >= 80 ? "bg-orange-100 [&>div]:bg-orange-500" : "bg-red-100 [&>div]:bg-red-500"
                                        )} />
                                    </CardContent>
                                </Card>
                            ))}
                        </div>
                    </section>

                    <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                        {/* Feature 2 & 3: Simulation & Smart Suggestions */}
                        <div className="lg:col-span-2 space-y-8">
                            <section>
                                <h3 className="text-lg font-semibold mb-4 flex items-center gap-2">
                                    <FlaskConical className="h-5 w-5 text-purple-500" />
                                    {simulationMode ? "Active Simulation Playground" : "Risk Analysis & Suggestions"}
                                </h3>
                                <Card className={cn(simulationMode && "border-purple-500 ring-1 ring-purple-500")}>
                                    <CardContent className="p-0">
                                        <div className="divide-y">
                                            {riskItems.map(item => (
                                                <div key={item.id} className="p-4 flex items-start gap-4">
                                                    <div className="p-2 bg-red-50 rounded-lg">
                                                        <AlertTriangle className="h-5 w-5 text-red-500" />
                                                    </div>
                                                    <div className="flex-1">
                                                        <div className="flex justify-between items-start mb-2">
                                                            <div>
                                                                <h4 className="font-medium">{item.rawMaterialName}</h4>
                                                                <p className="text-sm text-muted-foreground">{item.inciName}</p>
                                                            </div>
                                                            <Badge variant="outline" className="bg-red-50 text-red-700 border-red-200">
                                                                High Risk
                                                            </Badge>
                                                        </div>

                                                        {/* Feature 2: Simulation Sliders */}
                                                        {simulationMode && (
                                                            <div className="mt-4 p-4 bg-muted/30 rounded-lg border animate-in fade-in slide-in-from-top-2">
                                                                <div className="flex justify-between text-sm mb-2">
                                                                    <span>Concentration</span>
                                                                    <span className="font-mono font-bold text-purple-600">{item.percentage.toFixed(2)}%</span>
                                                                </div>
                                                                <Slider
                                                                    value={[item.percentage]}
                                                                    onValueChange={([val]: number[]) => handleSimulationChange(item.id, val)}
                                                                    max={20}
                                                                    step={0.1}
                                                                    className="py-2"
                                                                />
                                                                <p className="text-xs text-muted-foreground mt-2 flex items-center gap-1">
                                                                    <Activity className="h-3 w-3" />
                                                                    Adjusting this value will instantly update the Global Market Matrix
                                                                </p>
                                                            </div>
                                                        )}

                                                        {/* Feature 3: Smart Suggestions */}
                                                        {!simulationMode && (
                                                            <div className="mt-3 flex items-center gap-3 text-sm">
                                                                <span className="text-muted-foreground">Suggestion:</span>
                                                                <div className="flex items-center gap-2 px-3 py-1.5 bg-green-50 text-green-700 rounded-md border border-green-200 cursor-pointer hover:bg-green-100 transition-colors">
                                                                    <ArrowRightLeft className="h-3 w-3" />
                                                                    Replace with <strong>Geogard 221</strong>
                                                                </div>
                                                            </div>
                                                        )}
                                                    </div>
                                                </div>
                                            ))}
                                        </div>
                                    </CardContent>
                                </Card>
                            </section>
                        </div>

                        {/* Feature 4 & 5: Heatmap & Dossier */}
                        <div className="space-y-8">
                            {/* Feature 4: Risk Heatmap */}
                            <section>
                                <h3 className="text-lg font-semibold mb-4 flex items-center gap-2">
                                    <Activity className="h-5 w-5 text-orange-500" />
                                    Risk Heatmap
                                </h3>
                                <Card>
                                    <CardContent className="p-4">
                                        <div className="grid grid-cols-2 gap-2 h-48">
                                            {riskItems.slice(0, 4).map((item, i) => (
                                                <div
                                                    key={item.id}
                                                    className={cn(
                                                        "rounded-lg p-3 flex flex-col justify-between transition-all hover:scale-[1.02] cursor-pointer",
                                                        i === 0 ? "bg-red-100 text-red-900 col-span-2 row-span-2" :
                                                            i === 1 ? "bg-orange-100 text-orange-900" :
                                                                "bg-yellow-100 text-yellow-900"
                                                    )}
                                                >
                                                    <span className="font-medium truncate">{item.rawMaterialName}</span>
                                                    <span className="text-xs opacity-70">{item.percentage.toFixed(2)}%</span>
                                                </div>
                                            ))}
                                        </div>
                                        <p className="text-xs text-muted-foreground mt-4 text-center">
                                            Visual representation of regulatory risk contribution
                                        </p>
                                    </CardContent>
                                </Card>
                            </section>

                            {/* Feature 5: Dossier Preview */}
                            <section>
                                <h3 className="text-lg font-semibold mb-4 flex items-center gap-2">
                                    <FileText className="h-5 w-5 text-blue-500" />
                                    Dossier Readiness
                                </h3>
                                <Card className="bg-slate-50">
                                    <CardContent className="p-4 space-y-3">
                                        <div className="flex items-center justify-between text-sm">
                                            <span>Safety Data Sheet (SDS)</span>
                                            <Badge variant="outline" className="bg-green-50 text-green-700 border-green-200">Ready</Badge>
                                        </div>
                                        <div className="flex items-center justify-between text-sm">
                                            <span>Allergen Declaration</span>
                                            <Badge variant="outline" className="bg-orange-50 text-orange-700 border-orange-200">Review</Badge>
                                        </div>
                                        <div className="flex items-center justify-between text-sm">
                                            <span>IFRA Certificate</span>
                                            <Badge variant="outline" className="bg-green-50 text-green-700 border-green-200">Ready</Badge>
                                        </div>
                                        <Button className="w-full mt-2" variant="outline" onClick={() => setDossierOpen(true)}>
                                            Preview Full Dossier
                                        </Button>
                                    </CardContent>
                                </Card>
                            </section>
                        </div>
                    </div>
                </div>
            </div>

            {/* Dossier Preview Dialog */}
            {dossierOpen && (
                <div className="fixed inset-0 z-50 flex items-center justify-center bg-background/80 backdrop-blur-sm animate-in fade-in duration-200">
                    <div className="w-full max-w-4xl h-[85vh] bg-background border rounded-lg shadow-lg flex flex-col animate-in zoom-in-95 duration-200">
                        <div className="flex items-center justify-between px-6 py-4 border-b">
                            <div className="flex items-center gap-3">
                                <FileText className="h-6 w-6 text-blue-600" />
                                <div>
                                    <h3 className="text-lg font-semibold">Product Information File (PIF) Preview</h3>
                                    <p className="text-sm text-muted-foreground">Generated on {new Date().toLocaleDateString()}</p>
                                </div>
                            </div>
                            <Button variant="ghost" size="icon" onClick={() => setDossierOpen(false)}>
                                <XCircle className="h-6 w-6" />
                            </Button>
                        </div>
                        <div className="flex-1 overflow-auto bg-slate-50 p-8">
                            <div className="max-w-3xl mx-auto bg-white shadow-sm border p-12 min-h-full">
                                <div className="flex justify-between items-start mb-12">
                                    <div>
                                        <h1 className="text-3xl font-bold text-slate-900">Product Dossier</h1>
                                        <p className="text-lg text-slate-500 mt-2">Confidential Technical Documentation</p>
                                    </div>
                                    <div className="text-right">
                                        <div className="font-mono text-sm text-slate-400">REF: {simulatedTrial?.code}</div>
                                        <div className="font-mono text-sm text-slate-400">VER: 1.0.4</div>
                                    </div>
                                </div>

                                <div className="space-y-8">
                                    <section>
                                        <h4 className="text-sm font-bold uppercase tracking-wider text-slate-400 mb-4 border-b pb-2">1. Product Identity</h4>
                                        <div className="grid grid-cols-2 gap-4 text-sm">
                                            <div>
                                                <span className="text-slate-500 block">Commercial Name</span>
                                                <span className="font-medium">{simulatedTrial?.projectCode} - {simulatedTrial?.name}</span>
                                            </div>
                                            <div>
                                                <span className="text-slate-500 block">Formula Code</span>
                                                <span className="font-medium">{simulatedTrial?.code}</span>
                                            </div>
                                        </div>
                                    </section>

                                    <section>
                                        <h4 className="text-sm font-bold uppercase tracking-wider text-slate-400 mb-4 border-b pb-2">2. Regulatory Status</h4>
                                        <div className="space-y-2">
                                            {globalMatrix.map(({ blacklist, result }) => (
                                                <div key={blacklist.id} className="flex items-center justify-between p-3 bg-slate-50 rounded border border-slate-100">
                                                    <span className="font-medium text-slate-700">{blacklist.name}</span>
                                                    <div className="flex items-center gap-2">
                                                        <span className="text-sm text-slate-500">{result.score}% Compliant</span>
                                                        {result.overallStatus === 'pass' && <Badge className="bg-green-100 text-green-700 hover:bg-green-100">PASS</Badge>}
                                                        {result.overallStatus === 'fail' && <Badge className="bg-red-100 text-red-700 hover:bg-red-100">FAIL</Badge>}
                                                        {result.overallStatus === 'warning' && <Badge className="bg-orange-100 text-orange-700 hover:bg-orange-100">WARN</Badge>}
                                                    </div>
                                                </div>
                                            ))}
                                        </div>
                                    </section>

                                    <section>
                                        <h4 className="text-sm font-bold uppercase tracking-wider text-slate-400 mb-4 border-b pb-2">3. Quantitative Composition</h4>
                                        <table className="w-full text-sm text-left">
                                            <thead className="text-xs text-slate-500 uppercase bg-slate-50">
                                                <tr>
                                                    <th className="px-4 py-2">INCI Name</th>
                                                    <th className="px-4 py-2">Trade Name</th>
                                                    <th className="px-4 py-2 text-right">% w/w</th>
                                                </tr>
                                            </thead>
                                            <tbody className="divide-y">
                                                {simulatedTrial?.items.map(item => (
                                                    <tr key={item.id}>
                                                        <td className="px-4 py-2 font-medium">{item.inciName}</td>
                                                        <td className="px-4 py-2 text-slate-500">{item.rawMaterialName}</td>
                                                        <td className="px-4 py-2 text-right font-mono">{item.percentage.toFixed(2)}</td>
                                                    </tr>
                                                ))}
                                            </tbody>
                                        </table>
                                    </section>
                                </div>
                            </div>
                        </div>
                        <div className="flex items-center justify-end gap-2 px-6 py-4 border-t bg-muted/10">
                            <Button variant="outline" onClick={() => setDossierOpen(false)}>Close Preview</Button>
                            <Button className="gap-2">
                                <FileText className="h-4 w-4" />
                                Download PDF
                            </Button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    )
}
