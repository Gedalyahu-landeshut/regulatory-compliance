import type {
    Trial,
    FormulaItem,
    Blacklist,
    BlacklistRule,
    BlacklistComplianceResult,
    BlacklistRuleResult,
    BlacklistRuleCategory,
} from "../types"

/**
 * Calculate compliance for a trial against a selected blacklist.
 * This is a client-side mock implementation of the compliance engine.
 */
export function calculateBlacklistCompliance(
    trial: Trial,
    blacklist: Blacklist
): BlacklistComplianceResult {
    const ruleResults: BlacklistRuleResult[] = blacklist.rules.map((rule) =>
        evaluateRule(trial, rule)
    )

    // Calculate category statistics
    const categories: BlacklistRuleCategory[] = ["substance", "impurity", "raw_material_warning", "origin", "regulatory"]
    const categoryStats = categories.map(category => {
        const categoryRules = ruleResults.filter(r => r.category === category)
        const total = categoryRules.length
        const passed = categoryRules.filter(r => r.status === "pass").length
        const failed = categoryRules.filter(r => r.status === "fail").length
        const incomplete = categoryRules.filter(r => r.status === "incomplete").length
        const score = total > 0 ? Math.round((passed / total) * 100) : 100

        return {
            category,
            total,
            passed,
            failed,
            incomplete,
            score,
        }
    }).filter(stat => stat.total > 0) // Only include categories with rules

    // Calculate overall score and status
    const totalRules = ruleResults.length
    const passedRules = ruleResults.filter((r) => r.status === "pass").length
    const score = totalRules > 0 ? Math.round((passedRules / totalRules) * 100) : 100

    let overallStatus: "pass" | "fail" | "warning" = "pass"
    if (ruleResults.some((r) => r.status === "fail")) {
        overallStatus = "fail"
    } else if (ruleResults.some((r) => r.status === "incomplete")) {
        overallStatus = "warning"
    }

    return {
        blacklistId: blacklist.id,
        timestamp: new Date().toISOString(),
        overallStatus,
        score,
        rules: ruleResults,
        categoryStats,
    }
}

/**
 * Evaluate a single rule against the trial.
 */
function evaluateRule(trial: Trial, rule: BlacklistRule): BlacklistRuleResult {
    const baseResult = {
        ruleId: rule.id,
        category: rule.category,
        severity: rule.severity,
    }

    // 1. Check Forbidden INCI
    if (rule.forbiddenInci && rule.forbiddenInci.length > 0) {
        const failingItems = trial.items.filter((item) => {
            const itemInci = item.inciName.toUpperCase()
            return rule.forbiddenInci?.some((forbidden) =>
                itemInci.includes(forbidden.toUpperCase())
            )
        })

        if (failingItems.length > 0) {
            return {
                ...baseResult,
                status: "fail",
                message: `Found ${failingItems.length} forbidden ingredient(s)`,
                affectedItemIds: failingItems.map((i) => i.id),
                failingItems: failingItems.map((i) => i.inciName),
            }
        }
    }

    // 2. Check Max Concentration
    if (rule.maxConcentration) {
        const { inciName, max } = rule.maxConcentration
        const targetItems = trial.items.filter((item) =>
            item.inciName.toUpperCase().includes(inciName.toUpperCase())
        )

        if (targetItems.length > 0) {
            const totalPercentage = targetItems.reduce(
                (sum, item) => sum + item.percentage,
                0
            )

            if (totalPercentage > max) {
                return {
                    ...baseResult,
                    status: "fail",
                    message: `Concentration ${totalPercentage.toFixed(2)}% exceeds limit of ${max}%`,
                    affectedItemIds: targetItems.map((i) => i.id),
                    failingItems: targetItems.map((i) => i.inciName),
                    currentValue: totalPercentage,
                    maxAllowed: max,
                }
            }
        }
    }

    // 3. Check Required Origin (Mock logic)
    if (rule.requiredOrigin) {
        // Simulate checking for origin data
        // In real implementation, this would check raw material origin certificates
        const itemsNeedingOriginCheck = trial.items.filter(item => {
            // Palm-derived ingredients pattern
            const palmRelated = ["PALM", "GLYCERIN", "STEARATE", "CETYL", "CETEARYL"].some(
                term => item.inciName.toUpperCase().includes(term)
            )
            return palmRelated && rule.requiredOrigin === "RSPO"
        })

        if (itemsNeedingOriginCheck.length > 0) {
            // Simulate that some items don't have origin data
            const missingOriginItems = itemsNeedingOriginCheck.filter(item =>
                !item.rawMaterialName.toUpperCase().includes("CERTIFIED") &&
                !item.rawMaterialName.toUpperCase().includes("ORGANIC")
            )

            if (missingOriginItems.length > 0) {
                return {
                    ...baseResult,
                    status: "incomplete",
                    message: `Missing ${rule.requiredOrigin} certification data for ${missingOriginItems.length} ingredient(s)`,
                    affectedItemIds: missingOriginItems.map((i) => i.id),
                    failingItems: missingOriginItems.map((i) => i.inciName),
                    missingData: true,
                }
            }
        }
    }

    // 4. Raw Material Warnings (documentation checks)
    if (rule.category === "raw_material_warning") {
        // Check if any fragrance or special ingredients need documentation
        const fragranceItems = trial.items.filter(item =>
            item.inciName.toUpperCase().includes("PARFUM") ||
            item.inciName.toUpperCase().includes("FRAGRANCE") ||
            item.inciName.toUpperCase().includes("AROMA")
        )

        if (fragranceItems.length > 0 && rule.name.toLowerCase().includes("fragrance")) {
            // Simulate incomplete documentation
            return {
                ...baseResult,
                status: "incomplete",
                message: `IFRA compliance documentation required for fragrance(s)`,
                affectedItemIds: fragranceItems.map((i) => i.id),
                failingItems: fragranceItems.map((i) => i.inciName),
                missingData: true,
            }
        }
    }

    // 5. Impurity checks (mock - check for known impurity concerns)
    if (rule.category === "impurity") {
        const impurityConcernItems = trial.items.filter(item => {
            // Items that may have impurity concerns
            const concernInci = ["TALC", "MICA", "KAOLIN", "BENTONITE"].some(
                term => item.inciName.toUpperCase().includes(term)
            )
            return concernInci
        })

        if (impurityConcernItems.length > 0 && rule.name.toLowerCase().includes("heavy metal")) {
            // Simulate that impurity testing is needed
            return {
                ...baseResult,
                status: "incomplete",
                message: `Heavy metal testing certificates required for ${impurityConcernItems.length} mineral ingredient(s)`,
                affectedItemIds: impurityConcernItems.map((i) => i.id),
                failingItems: impurityConcernItems.map((i) => i.inciName),
                missingData: true,
            }
        }
    }

    return {
        ...baseResult,
        status: "pass",
        message: "Compliant",
    }
}

/**
 * Generate a compliance report summary for PDF export
 */
export function generateComplianceReport(
    trial: Trial,
    blacklist: Blacklist,
    result: BlacklistComplianceResult
): ComplianceReport {
    const now = new Date()

    return {
        generatedAt: now.toISOString(),
        formattedDate: now.toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'long',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        }),
        trial: {
            code: trial.code,
            name: trial.name,
            site: trial.siteName,
        },
        blacklist: {
            name: blacklist.name,
            version: blacklist.version || 'N/A',
            market: blacklist.market || 'N/A',
        },
        summary: {
            overallStatus: result.overallStatus,
            score: result.score,
            totalRules: result.rules.length,
            passedRules: result.rules.filter(r => r.status === 'pass').length,
            failedRules: result.rules.filter(r => r.status === 'fail').length,
            incompleteRules: result.rules.filter(r => r.status === 'incomplete').length,
        },
        categoryBreakdown: result.categoryStats,
        failedRules: result.rules
            .filter(r => r.status === 'fail')
            .map(r => {
                const ruleDef = blacklist.rules.find(rule => rule.id === r.ruleId)
                return {
                    name: ruleDef?.name || r.ruleId,
                    category: r.category || 'unknown',
                    message: r.message,
                    failingItems: r.failingItems || [],
                    severity: r.severity || 'error',
                }
            }),
        incompleteRules: result.rules
            .filter(r => r.status === 'incomplete')
            .map(r => {
                const ruleDef = blacklist.rules.find(rule => rule.id === r.ruleId)
                return {
                    name: ruleDef?.name || r.ruleId,
                    category: r.category || 'unknown',
                    message: r.message,
                    missingData: r.missingData || false,
                }
            }),
    }
}

export interface ComplianceReport {
    generatedAt: string
    formattedDate: string
    trial: {
        code: string
        name: string
        site: string
    }
    blacklist: {
        name: string
        version: string
        market: string
    }
    summary: {
        overallStatus: "pass" | "fail" | "warning"
        score: number
        totalRules: number
        passedRules: number
        failedRules: number
        incompleteRules: number
    }
    categoryBreakdown: {
        category: BlacklistRuleCategory
        total: number
        passed: number
        failed: number
        incomplete: number
        score: number
    }[]
    failedRules: {
        name: string
        category: string
        message: string
        failingItems: string[]
        severity: string
    }[]
    incompleteRules: {
        name: string
        category: string
        message: string
        missingData: boolean
    }[]
}
