import { useCallback, useEffect, useState } from "react"
import {
  getGhsPpe,
  type GhsPpeResponse,
} from "../api/ghs-reference-data"

export function useGhsPpe() {
  const [ppe, setPpe] = useState<GhsPpeResponse[]>([])
  const [loading, setLoading] = useState(true)

  const fetch = useCallback(async () => {
    try {
      setLoading(true)
      const data = await getGhsPpe()
      setPpe(data.content.filter((p) => p.active))
    } catch {
      // reference data errors are non-critical; leave list empty
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetch()
  }, [fetch])

  return { ppe, loading }
}
