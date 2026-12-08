import type {
  NatureOriginsData,
  SpecificationVersion,
  ConditionsOfUse,
  GHSRiskData,
  GHSLabelingData,
  MicroplasticData,
  AnimalTestingData,
} from "@/shared/types"

// =============================================
// NATURE & ORIGINS
// =============================================

/**
 * Get nature & origins data
 */
export async function getNatureOriginsData(rawMaterialId: string): Promise<NatureOriginsData> {
  const response = await fetch(`/api/raw-materials/${rawMaterialId}/properties/nature-origins`, {
    method: "GET",
    headers: {
      "Content-Type": "application/json",
    },
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: "Unknown error" }))
    throw new Error(error.error || "Failed to fetch nature & origins data")
  }

  return response.json()
}

/**
 * Update nature & origins data
 */
export async function updateNatureOriginsData(
  rawMaterialId: string,
  data: Partial<NatureOriginsData>
): Promise<NatureOriginsData> {
  const response = await fetch(`/api/raw-materials/${rawMaterialId}/properties/nature-origins`, {
    method: "PATCH",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(data),
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: "Unknown error" }))
    throw new Error(error.error || "Failed to update nature & origins data")
  }

  return response.json()
}

// =============================================
// SPECIFICATIONS
// =============================================

/**
 * Get current specifications version
 */
export async function getCurrentSpecifications(
  rawMaterialId: string
): Promise<SpecificationVersion> {
  const response = await fetch(`/api/raw-materials/${rawMaterialId}/properties/specifications`, {
    method: "GET",
    headers: {
      "Content-Type": "application/json",
    },
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: "Unknown error" }))
    throw new Error(error.error || "Failed to fetch specifications")
  }

  return response.json()
}

/**
 * Get all specification versions
 */
export async function getSpecificationVersions(
  rawMaterialId: string
): Promise<SpecificationVersion[]> {
  const response = await fetch(
    `/api/raw-materials/${rawMaterialId}/properties/specifications/versions`,
    {
      method: "GET",
      headers: {
        "Content-Type": "application/json",
      },
    }
  )

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: "Unknown error" }))
    throw new Error(error.error || "Failed to fetch specification versions")
  }

  return response.json()
}

// =============================================
// CONDITIONS OF USE
// =============================================

/**
 * Get conditions of use data
 */
export async function getConditionsOfUse(rawMaterialId: string): Promise<ConditionsOfUse> {
  const response = await fetch(`/api/raw-materials/${rawMaterialId}/properties/conditions`, {
    method: "GET",
    headers: {
      "Content-Type": "application/json",
    },
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: "Unknown error" }))
    throw new Error(error.error || "Failed to fetch conditions of use")
  }

  return response.json()
}

/**
 * Update conditions of use
 */
export async function updateConditionsOfUse(
  rawMaterialId: string,
  data: Partial<ConditionsOfUse>
): Promise<ConditionsOfUse> {
  const response = await fetch(`/api/raw-materials/${rawMaterialId}/properties/conditions`, {
    method: "PATCH",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(data),
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: "Unknown error" }))
    throw new Error(error.error || "Failed to update conditions of use")
  }

  return response.json()
}

// =============================================
// GHS RISK
// =============================================

/**
 * Get GHS risk data
 */
export async function getGHSRiskData(rawMaterialId: string): Promise<GHSRiskData> {
  const response = await fetch(`/api/raw-materials/${rawMaterialId}/properties/ghs-risk`, {
    method: "GET",
    headers: {
      "Content-Type": "application/json",
    },
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: "Unknown error" }))
    throw new Error(error.error || "Failed to fetch GHS risk data")
  }

  return response.json()
}

/**
 * Update GHS risk data
 */
export async function updateGHSRiskData(
  rawMaterialId: string,
  data: Partial<GHSRiskData>
): Promise<GHSRiskData> {
  const response = await fetch(`/api/raw-materials/${rawMaterialId}/properties/ghs-risk`, {
    method: "PATCH",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(data),
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: "Unknown error" }))
    throw new Error(error.error || "Failed to update GHS risk data")
  }

  return response.json()
}

/**
 * Get GHS labeling data
 */
export async function getGHSLabelingData(rawMaterialId: string): Promise<GHSLabelingData> {
  const response = await fetch(`/api/raw-materials/${rawMaterialId}/properties/ghs-labeling`, {
    method: "GET",
    headers: {
      "Content-Type": "application/json",
    },
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: "Unknown error" }))
    throw new Error(error.error || "Failed to fetch GHS labeling data")
  }

  return response.json()
}

// =============================================
// MICROPLASTIC
// =============================================

/**
 * Get microplastic data
 */
export async function getMicroplasticData(rawMaterialId: string): Promise<MicroplasticData> {
  const response = await fetch(`/api/raw-materials/${rawMaterialId}/properties/microplastic`, {
    method: "GET",
    headers: {
      "Content-Type": "application/json",
    },
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: "Unknown error" }))
    throw new Error(error.error || "Failed to fetch microplastic data")
  }

  return response.json()
}

/**
 * Update microplastic data
 */
export async function updateMicroplasticData(
  rawMaterialId: string,
  data: Partial<MicroplasticData>
): Promise<MicroplasticData> {
  const response = await fetch(`/api/raw-materials/${rawMaterialId}/properties/microplastic`, {
    method: "PATCH",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(data),
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: "Unknown error" }))
    throw new Error(error.error || "Failed to update microplastic data")
  }

  return response.json()
}

// =============================================
// ANIMAL TESTING
// =============================================

/**
 * Get animal testing data
 */
export async function getAnimalTestingData(rawMaterialId: string): Promise<AnimalTestingData> {
  const response = await fetch(`/api/raw-materials/${rawMaterialId}/properties/animal-testing`, {
    method: "GET",
    headers: {
      "Content-Type": "application/json",
    },
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: "Unknown error" }))
    throw new Error(error.error || "Failed to fetch animal testing data")
  }

  return response.json()
}

/**
 * Update animal testing data
 */
export async function updateAnimalTestingData(
  rawMaterialId: string,
  data: Partial<AnimalTestingData>
): Promise<AnimalTestingData> {
  const response = await fetch(`/api/raw-materials/${rawMaterialId}/properties/animal-testing`, {
    method: "PATCH",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(data),
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: "Unknown error" }))
    throw new Error(error.error || "Failed to update animal testing data")
  }

  return response.json()
}
