/**
 * Country Flag Utilities
 *
 * Provides helper functions for working with country flags and site codes.
 * Used by CountryFlag component and other flag-related features.
 */

/**
 * Mapping of site codes to OpenMoji flag emoji codes
 *
 * Site codes are extracted from raw material codes (e.g., "PAR-2025-001" -> "PAR")
 * Maps to both country codes (FR, US, etc.) and city codes (PAR, NJ, etc.)
 *
 * OpenMoji codes format: "XXXX-XXXX" (two Unicode code points for regional indicator pairs)
 * @see https://openmoji.org
 */
export const COUNTRY_FLAG_MAP: Record<string, string> = {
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

/**
 * Globe emoji fallback for unknown site codes
 */
export const FALLBACK_FLAG_CODE = "1F310"

/**
 * Extract city/country code from site code
 *
 * @param siteCode - Full site code (e.g., "PAR-2025-001")
 * @returns City code in uppercase (e.g., "PAR")
 *
 * @example
 * extractCityCode("PAR-2025-001") // → "PAR"
 * extractCityCode("NJ-2025-042") // → "NJ"
 */
export function extractCityCode(siteCode: string): string {
  return siteCode.split("-")[0].toUpperCase()
}

/**
 * Get OpenMoji flag code for a site code
 *
 * @param siteCode - Full site code (e.g., "PAR-2025-001")
 * @returns OpenMoji flag code or fallback globe emoji
 *
 * @example
 * getFlagCode("PAR-2025-001") // → "1F1EB-1F1F7" (France flag)
 * getFlagCode("UNKNOWN-2025-001") // → "1F310" (Globe emoji)
 */
export function getFlagCode(siteCode: string): string {
  const cityCode = extractCityCode(siteCode)
  return COUNTRY_FLAG_MAP[cityCode] || FALLBACK_FLAG_CODE
}

/**
 * Get OpenMoji CDN URL for a flag code
 *
 * @param flagCode - OpenMoji flag code (e.g., "1F1EB-1F1F7")
 * @returns Full URL to OpenMoji CDN SVG
 *
 * @example
 * getFlagUrl("1F1EB-1F1F7") // → "https://openmoji.org/data/color/svg/1F1EB-1F1F7.svg"
 */
export function getFlagUrl(flagCode: string): string {
  return `https://openmoji.org/data/color/svg/${flagCode}.svg`
}

/**
 * Get OpenMoji CDN URL for a site code (convenience function)
 *
 * @param siteCode - Full site code (e.g., "PAR-2025-001")
 * @returns Full URL to OpenMoji CDN SVG
 *
 * @example
 * getFlagUrlForSite("PAR-2025-001") // → "https://openmoji.org/data/color/svg/1F1EB-1F1F7.svg"
 */
export function getFlagUrlForSite(siteCode: string): string {
  const flagCode = getFlagCode(siteCode)
  return getFlagUrl(flagCode)
}

/**
 * Get human-readable country name for a site code
 *
 * Note: This is a simplified mapping. For production, consider using a library
 * like iso-3166-1 or similar for complete country data.
 *
 * @param siteCode - Full site code (e.g., "PAR-2025-001")
 * @returns Country name or "Unknown"
 *
 * @example
 * getCountryName("PAR-2025-001") // → "France"
 * getCountryName("NJ-2025-001") // → "United States"
 */
export function getCountryName(siteCode: string): string {
  const countryNames: Record<string, string> = {
    // France
    "FR": "France",
    "PAR": "France",
    "LYO": "France",
    "MAR": "France",

    // USA
    "US": "United States",
    "NJ": "United States",
    "CA": "United States",
    "TX": "United States",

    // Germany
    "DE": "Germany",
    "BER": "Germany",
    "MUN": "Germany",

    // Italy
    "IT": "Italy",
    "MIL": "Italy",

    // Spain
    "ES": "Spain",
    "BCN": "Spain",

    // United Kingdom
    "UK": "United Kingdom",
    "LON": "United Kingdom",

    // China
    "CN": "China",
    "SHA": "China",
    "BEI": "China",

    // Japan
    "JP": "Japan",
    "TOK": "Japan",

    // South Korea
    "KR": "South Korea",
    "SEO": "South Korea",
  }

  const cityCode = extractCityCode(siteCode)
  return countryNames[cityCode] || "Unknown"
}
