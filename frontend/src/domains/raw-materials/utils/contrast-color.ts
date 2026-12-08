/**
 * Calculate contrasting text color based on background brightness
 * Uses WCAG 2.0 luminance formula for accessibility
 *
 * @param hexColor - Hex color code (e.g., "#FFFF00" or "FFFF00")
 * @returns Either "#000000" (black) or "#FFFFFF" (white) for best contrast
 *
 * @example
 * getContrastColor("#FFFF00") // Returns "#000000" (black for yellow)
 * getContrastColor("#10b981") // Returns "#FFFFFF" (white for green)
 */
export function getContrastColor(hexColor: string): string {
  // Remove '#' if present
  let hex = hexColor.replace("#", "")

  // Handle shorthand hex colors (e.g., #FFF)
  if (hex.length === 3) {
    hex = hex
      .split("")
      .map((char) => char + char)
      .join("")
  }

  // Parse RGB values
  const r = parseInt(hex.substring(0, 2), 16)
  const g = parseInt(hex.substring(2, 4), 16)
  const b = parseInt(hex.substring(4, 6), 16)

  // Calculate relative luminance using WCAG formula
  // https://www.w3.org/TR/WCAG20/#relativeluminancedef
  const luminance = calculateLuminance(r, g, b)

  // If brightness is greater than 0.5 (light background), use dark text
  // Otherwise use light text
  return luminance > 0.5 ? "#000000" : "#FFFFFF"
}

/**
 * Calculate relative luminance of an RGB color
 * Formula from WCAG 2.0 specification
 *
 * @param r - Red value (0-255)
 * @param g - Green value (0-255)
 * @param b - Blue value (0-255)
 * @returns Luminance value (0-1)
 */
function calculateLuminance(r: number, g: number, b: number): number {
  // Convert to 0-1 range
  const [rs, gs, bs] = [r, g, b].map((val) => {
    const normalized = val / 255
    return normalized <= 0.03928 ? normalized / 12.92 : Math.pow((normalized + 0.055) / 1.055, 2.4)
  })

  // WCAG luminance formula
  return 0.2126 * rs + 0.7152 * gs + 0.0722 * bs
}

/**
 * Alternative: Calculate contrast ratio between two colors (for testing)
 * Returns contrast ratio from 1 to 21 (WCAG AA requires 4.5:1 for normal text)
 */
export function getContrastRatio(foreground: string, background: string): number {
  const fgHex = foreground.replace("#", "")
  const bgHex = background.replace("#", "")

  const fgR = parseInt(fgHex.substring(0, 2), 16)
  const fgG = parseInt(fgHex.substring(2, 4), 16)
  const fgB = parseInt(fgHex.substring(4, 6), 16)

  const bgR = parseInt(bgHex.substring(0, 2), 16)
  const bgG = parseInt(bgHex.substring(2, 4), 16)
  const bgB = parseInt(bgHex.substring(4, 6), 16)

  const fgLum = calculateLuminance(fgR, fgG, fgB)
  const bgLum = calculateLuminance(bgR, bgG, bgB)

  const lighter = Math.max(fgLum, bgLum)
  const darker = Math.min(fgLum, bgLum)

  return (lighter + 0.05) / (darker + 0.05)
}
