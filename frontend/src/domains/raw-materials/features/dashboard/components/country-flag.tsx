/**
 * Country Flag Component
 *
 * Displays country flags using OpenMoji for production sites.
 * Maps site codes to country flags automatically.
 *
 * @example
 * <CountryFlag siteCode="PAR" size={16} />
 */

import Image from "next/image"
import { cn } from "@/shared/lib/utils"

/**
 * Mapping of site codes to OpenMoji flag emoji codes
 *
 * Site codes are extracted from raw material codes (e.g., "PAR-2025-001" -> "PAR")
 * Maps to both country codes and city codes
 */
const COUNTRY_FLAG_MAP: Record<string, string> = {
  // France
  "FR": "1F1EB-1F1F7",
  "PAR": "1F1EB-1F1F7", // Paris
  "LYO": "1F1EB-1F1F7", // Lyon
  "MAR": "1F1EB-1F1F7", // Marseille

  // USA
  "US": "1F1FA-1F1F8",
  "NJ": "1F1FA-1F1F8", // New Jersey
  "CA": "1F1FA-1F1F8", // California
  "TX": "1F1FA-1F1F8", // Texas

  // Germany
  "DE": "1F1E9-1F1EA",
  "BER": "1F1E9-1F1EA", // Berlin
  "MUN": "1F1E9-1F1EA", // Munich

  // Italy
  "IT": "1F1EE-1F1F9",
  "MIL": "1F1EE-1F1F9", // Milan

  // Spain
  "ES": "1F1EA-1F1F8",
  "BCN": "1F1EA-1F1F8", // Barcelona

  // United Kingdom
  "UK": "1F1EC-1F1E7",
  "LON": "1F1EC-1F1E7", // London

  // China
  "CN": "1F1E8-1F1F3",
  "SHA": "1F1E8-1F1F3", // Shanghai
  "BEI": "1F1E8-1F1F3", // Beijing

  // Japan
  "JP": "1F1EF-1F1F5",
  "TOK": "1F1EF-1F1F5", // Tokyo

  // South Korea
  "KR": "1F1F0-1F1F7",
  "SEO": "1F1F0-1F1F7", // Seoul
}

interface CountryFlagProps {
  /**
   * Site code (e.g., "PAR", "NJ", "SHA")
   * Format: extractable from "PAR-2025-001" -> "PAR"
   * Optional: can be undefined for raw materials without sites assigned yet
   */
  siteCode?: string

  /**
   * Size in pixels for the flag image
   * @default 16
   */
  size?: number

  /**
   * Optional CSS class for styling
   */
  className?: string

  /**
   * Optional alt text
   * @default "Country flag"
   */
  alt?: string
}

/**
 * CountryFlag Component
 *
 * Renders a country flag emoji from OpenMoji CDN based on site code.
 * Falls back to globe emoji (🌐) for unknown site codes.
 *
 * Uses OpenMoji for consistent cross-platform flag display:
 * @see https://openmoji.org
 */
export function CountryFlag({
  siteCode,
  size = 16,
  className,
  alt = "Country flag",
}: CountryFlagProps) {
  // Return globe emoji fallback if no site code provided (e.g., new materials without sites)
  if (!siteCode) {
    // Render globe emoji (🌐) as fallback
    const flagUrl = `https://openmoji.org/data/color/svg/1F310.svg`
    return (
      <Image
        src={flagUrl}
        alt={alt}
        width={size}
        height={size}
        className={cn("inline-block opacity-40", className)}
        style={{
          minWidth: size,
          minHeight: size,
        }}
      />
    )
  }

  // Extract city code from site code (e.g., "PAR-2025-001" -> "PAR")
  const cityCode = siteCode.split("-")[0].toUpperCase()

  // Get flag code from mapping, default to globe emoji
  const flagCode = COUNTRY_FLAG_MAP[cityCode] || "1F310" // Globe emoji fallback

  // Construct OpenMoji CDN URL
  const flagUrl = `https://openmoji.org/data/color/svg/${flagCode}.svg`

  return (
    <Image
      src={flagUrl}
      alt={alt}
      width={size}
      height={size}
      className={cn("inline-block", className)}
      style={{
        minWidth: size,
        minHeight: size,
      }}
    />
  )
}

/**
 * Helper: Extract country code from site code
 */
export function extractCityCode(siteCode?: string): string {
  if (!siteCode) return ""
  return siteCode.split("-")[0].toUpperCase()
}

/**
 * Helper: Get flag code for a site code
 */
export function getFlagCode(siteCode?: string): string {
  if (!siteCode) return "1F310" // Globe emoji for undefined site code
  const cityCode = extractCityCode(siteCode)
  return COUNTRY_FLAG_MAP[cityCode] || "1F310"
}
