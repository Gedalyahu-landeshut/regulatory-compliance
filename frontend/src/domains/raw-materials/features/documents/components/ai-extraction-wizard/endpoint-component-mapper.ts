/**
 * Maps AI extraction endpoints to their corresponding UI components
 * This allows the wizard to display the appropriate form for each extraction
 */

import {
  AnimalTestingWrapper,
  NaturalIndexWrapper,
  DescriptionWrapper,
  UsageStorageWrapper,
  OriginTypesWrapper,
  CountryOriginsWrapper,
  SustainabilityComponentsWrapper,
  MicroplasticWrapper,
  WarningsWrapper
} from "./form-wrappers"

export interface EndpointMapping {
  pattern: RegExp
  component: React.ComponentType<any>
  title: string
  description: string
  getProps?: (extractedData: any, rawMaterialId: string) => any
}

/**
 * Endpoint to component mappings
 * Each extraction endpoint is mapped to a specific form component
 */
export const ENDPOINT_MAPPINGS: EndpointMapping[] = [
  {
    pattern: /^\/v1\/raw-materials\/\{rawMaterialId\}\/descriptions$/,
    component: DescriptionWrapper,
    title: "Descriptive Information",
    description: "Product type and description details",
    getProps: (extractedData, rawMaterialId) => ({
      extractedData,
      rawMaterialId,
    }),
  },
  {
    pattern: /^\/v1\/raw-materials\/\{rawMaterialId\}\/natural-index$/,
    component: NaturalIndexWrapper,
    title: "Natural Index (ISO 16128)",
    description: "Natural content and natural origin content",
    getProps: (extractedData, rawMaterialId) => ({
      extractedData,
      rawMaterialId,
    }),
  },
  {
    pattern: /^\/v1\/raw-materials\/\{rawmaterialId\}\/animal-testing-status$/,
    component: AnimalTestingWrapper,
    title: "Animal Testing Declaration",
    description: "Animal testing compliance information",
    getProps: (extractedData, rawMaterialId) => ({
      extractedData,
      rawMaterialId,
    }),
  },
  {
    pattern: /^\/v1\/raw-materials\/\{rawmaterialId\}\/usage-storage$/,
    component: UsageStorageWrapper,
    title: "Conditions of Use",
    description: "Storage conditions, shelf life, and physical properties",
    getProps: (extractedData, rawMaterialId) => ({
      extractedData,
      rawMaterialId,
    }),
  },
  {
    pattern: /^\/v1\/raw-materials\/\{rawMaterialId\}\/spm-status$/,
    component: MicroplasticWrapper,
    title: "Microplastic Assessment",
    description: "SPM (Synthetic Polymer Microparticles) status and regulatory compliance assessment",
    getProps: (extractedData, rawMaterialId) => ({
      extractedData,
      rawMaterialId,
    }),
  },
  // Origins, country origins, and sustainability components (table-based)
  {
    pattern: /^\/v1\/raw-materials\/\{rawMaterialId\}\/origins(\/\{originId\})?$/,
    component: OriginTypesWrapper,
    title: "Origin",
    description: "Material origin information",
    getProps: (extractedData, rawMaterialId) => ({
      extractedData,
      rawMaterialId,
    }),
  },
  {
    pattern: /^\/v1\/raw-materials\/\{rawMaterialId\}\/country-origins(\/\{countryOriginId\})?$/,
    component: CountryOriginsWrapper,
    title: "Country of Origin Breakdown",
    description: "Geographic origin information",
    getProps: (extractedData, rawMaterialId) => ({
      extractedData,
      rawMaterialId,
    }),
  },
  {
    pattern: /^\/v1\/raw-materials\/\{rawMaterialId\}\/sustainability-components(\/\{componentId\})?$/,
    component: SustainabilityComponentsWrapper,
    title: "Sustainability Details",
    description: "Sustainability and certification information",
    getProps: (extractedData, rawMaterialId) => ({
      extractedData,
      rawMaterialId,
    }),
  },
  {
    pattern: /^\/v1\/raw-materials\/\{rawMaterialId\}\/warnings$/,
    component: WarningsWrapper,
    title: "Warnings & Alerts",
    description: "Regulatory warnings and alert labels with pictogram status indicators",
    getProps: (extractedData, rawMaterialId) => ({
      extractedData,
      rawMaterialId,
    }),
  },
]

/**
 * Normalize endpoint path by replacing UUIDs and other IDs with placeholder patterns
 * e.g., "/v1/raw-materials/9a4552b4-f414-42a2-bd25-2ddf21fc5953/origin-types/d1459cb1-dd5d-4f21-9a55-83b5a0b18c2b"
 *       becomes "/v1/raw-materials/{rawMaterialId}/origin-types/{originTypeId}"
 */
function normalizeEndpointPath(path: string | undefined): string {
  // Handle undefined or empty paths
  if (!path) {
    return ""
  }

  // UUID pattern
  const uuidPattern = /[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}/gi

  let normalized = path
  const pathParts = path.split('/')

  // Find all UUIDs in the path
  const uuids = path.match(uuidPattern) || []

  // Check if path contains placeholders already (e.g., {originTypeId})
  const hasPlaceholders = path.includes('{') && path.includes('}')

  // Replace first UUID (raw material ID)
  if (uuids.length > 0 && uuids[0]) {
    const firstUuid = uuids[0]
    // Check if this is after /raw-materials/
    const rmIndex = pathParts.indexOf('raw-materials')
    if (rmIndex >= 0 && pathParts[rmIndex + 1] === firstUuid) {
      // Determine if we should use {id} or {rawMaterialId}
      // Use {rawMaterialId} if there are more path segments after it, or if there are placeholders
      const useRawMaterialId = pathParts.length > rmIndex + 2 || hasPlaceholders
      normalized = normalized.replace(firstUuid, useRawMaterialId ? '{rawMaterialId}' : '{id}')
    } else {
      normalized = normalized.replace(firstUuid, '{id}')
    }
  }

  // Replace second UUID (sub-resource ID)
  if (uuids.length > 1 && uuids[1]) {
    const secondUuid = uuids[1]
    const subResourceIndex = pathParts.findIndex(part => part === secondUuid)
    if (subResourceIndex > 0) {
      const subResourceName = pathParts[subResourceIndex - 1]
      // Remove trailing 's' for ID placeholder (e.g., origin-types -> originTypeId)
      const singularName = subResourceName.endsWith('s') ? subResourceName.slice(0, -1) : subResourceName
      const placeholderName = singularName.replace(/-([a-z])/g, (_, letter) => letter.toUpperCase()) + 'Id'
      normalized = normalized.replace(secondUuid, `{${placeholderName}}`)
    }
  }

  return normalized
}

/**
 * Find the appropriate component mapping for an endpoint
 */
export function findComponentMapping(endpointPath: string): EndpointMapping | null {
  const normalizedPath = normalizeEndpointPath(endpointPath)

  for (const mapping of ENDPOINT_MAPPINGS) {
    if (mapping.pattern.test(normalizedPath)) {
      return mapping
    }
  }
  return null
}

/**
 * Group extractions by their component type for better organization
 */
export function groupExtractionsByComponent(extractions: any[]): Map<string, any[]> {
  const grouped = new Map<string, any[]>()

  for (const extraction of extractions) {
    const mapping = findComponentMapping(extraction.endpoint_path)
    const key = mapping?.title || "Other"

    if (!grouped.has(key)) {
      grouped.set(key, [])
    }
    grouped.get(key)!.push({
      ...extraction,
      mapping,
    })
  }

  return grouped
}
