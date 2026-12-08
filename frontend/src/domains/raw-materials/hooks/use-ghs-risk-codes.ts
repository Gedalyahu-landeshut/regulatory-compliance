import { useCallback, useEffect, useState } from "react"
import {
  getGhsRiskCodes,
  type GhsRiskCodeResponse,
} from "../api/ghs-reference-data"

export function useGhsRiskCodes() {
  const [riskCodes, setRiskCodes] = useState<GhsRiskCodeResponse[]>([])
  const [loading, setLoading] = useState(true)

  const fetch = useCallback(async () => {
    try {
      setLoading(true)
      const data = await getGhsRiskCodes()
      setRiskCodes(data.content.filter((c) => c.active))
    } catch {
      // reference data errors are non-critical; leave list empty
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetch()
  }, [fetch])

  return { riskCodes, loading }
}
