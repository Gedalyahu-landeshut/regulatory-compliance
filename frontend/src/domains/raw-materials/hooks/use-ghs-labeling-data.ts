import {
  type GHSLabelingDataResponse,
  type CreateGHSLabelingDataRequest,
  type UpdateGHSLabelingDataRequest,
  getGHSLabelingData,
  createGHSLabelingData,
  updateGHSLabelingData,
  deleteGHSLabelingData,
} from "../api/ghs-risk"
import { createGHSHook } from "./use-ghs-data-factory"

const useGHSLabelingHook = createGHSHook<
  GHSLabelingDataResponse,
  CreateGHSLabelingDataRequest,
  UpdateGHSLabelingDataRequest
>({
  getFn: getGHSLabelingData,
  createFn: createGHSLabelingData,
  updateFn: updateGHSLabelingData,
  deleteFn: deleteGHSLabelingData,
  errorMessage: "Failed to fetch GHS labeling data",
})

export function useGHSLabelingData(rawMaterialId: string) {
  const { data, loading, error, exists, refetch, createOrUpdate, remove } =
    useGHSLabelingHook(rawMaterialId)

  return {
    labelingData: data,
    loading,
    error,
    exists,
    refetch,
    createOrUpdateLabelingData: createOrUpdate,
    removeLabelingData: remove,
  }
}
