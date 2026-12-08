import { useCallback, useEffect, useState } from "react"
import {
  getGhsHCodes,
  type GhsHCodeResponse,
} from "../api/ghs-reference-data"

export function useGhsHCodes() {
  const [hCodes, setHCodes] = useState<GhsHCodeResponse[]>([])
  const [loading, setLoading] = useState(true)

  const fetch = useCallback(async () => {
    try {
      setLoading(true)
      const data = await getGhsHCodes()
      setHCodes(data.content.filter((c) => c.active))
    } catch {
      // reference data errors are non-critical; leave list empty
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetch()
  }, [fetch])

  return { hCodes, loading }
}
