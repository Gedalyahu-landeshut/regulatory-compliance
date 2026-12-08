import {
  type GHSRiskDataResponse,
  type CreateGHSRiskDataRequest,
  type UpdateGHSRiskDataRequest,
  getGHSRiskData,
  createGHSRiskData,
  updateGHSRiskData,
  deleteGHSRiskData,
} from "../api/ghs-risk"
import { createGHSHook } from "./use-ghs-data-factory"

const useGHSRiskHook = createGHSHook<
  GHSRiskDataResponse,
  CreateGHSRiskDataRequest,
  UpdateGHSRiskDataRequest
>({
  getFn: getGHSRiskData,
  createFn: createGHSRiskData,
  updateFn: updateGHSRiskData,
  deleteFn: deleteGHSRiskData,
  errorMessage: "Failed to fetch GHS risk data",
})

export function useGHSRiskData(rawMaterialId: string) {
  const { data, loading, error, exists, refetch, createOrUpdate, remove } =
    useGHSRiskHook(rawMaterialId)

  return {
    riskData: data,
    loading,
    error,
    exists,
    refetch,
    createOrUpdateRiskData: createOrUpdate,
    removeRiskData: remove,
  }
}
