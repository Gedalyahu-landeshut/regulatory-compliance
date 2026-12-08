import { useCallback, useEffect, useState } from "react"
import {
  getGhsClassifications,
  type GhsClassificationResponse,
} from "../api/ghs-reference-data"

export function useGhsClassifications() {
  const [classifications, setClassifications] = useState<GhsClassificationResponse[]>([])
  const [loading, setLoading] = useState(true)

  const fetch = useCallback(async () => {
    try {
      setLoading(true)
      const data = await getGhsClassifications()
      setClassifications(data.content.filter((c) => c.active))
    } catch {
      // reference data errors are non-critical; leave list empty
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetch()
  }, [fetch])

  return { classifications, loading }
}
