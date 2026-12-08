// src/domains/formulation/features/variants/lib/suggest-variant-code.ts
import type { Variant } from "../types"

/**
 * Suggest `${projectCode}-${N}` where N is the next integer not used by any
 * existing variant under the same project (defaults to 1).
 */
export function suggestVariantCode(existing: readonly Variant[], projectCode: string): string {
  if (!projectCode) return ""
  const prefix = `${projectCode}-`
  const used = new Set<number>()
  for (const v of existing) {
    if (!v.code.startsWith(prefix)) continue
    const tail = v.code.slice(prefix.length)
    const n = Number.parseInt(tail, 10)
    if (Number.isFinite(n) && /^\d+$/.test(tail)) used.add(n)
  }
  let n = 1
  while (used.has(n)) n += 1
  return `${prefix}${n}`
}
