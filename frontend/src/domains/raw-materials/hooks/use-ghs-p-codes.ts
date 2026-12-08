import { useCallback, useEffect, useState } from "react"
import {
  getGhsPCodes,
  type GhsPCodeResponse,
} from "../api/ghs-reference-data"

export function useGhsPCodes() {
  const [pCodes, setPCodes] = useState<GhsPCodeResponse[]>([])
  const [loading, setLoading] = useState(true)

  const fetch = useCallback(async () => {
    try {
      setLoading(true)
      const data = await getGhsPCodes()
      setPCodes(data.content.filter((c) => c.active))
    } catch {
      // reference data errors are non-critical; leave list empty
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetch()
  }, [fetch])

  return { pCodes, loading }
}
