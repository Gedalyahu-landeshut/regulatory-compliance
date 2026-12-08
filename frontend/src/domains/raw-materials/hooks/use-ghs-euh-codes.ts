import { useCallback, useEffect, useState } from "react"
import {
  getGhsEuhCodes,
  type GhsEuhCodeResponse,
} from "../api/ghs-reference-data"

export function useGhsEuhCodes() {
  const [euhCodes, setEuhCodes] = useState<GhsEuhCodeResponse[]>([])
  const [loading, setLoading] = useState(true)

  const fetch = useCallback(async () => {
    try {
      setLoading(true)
      const data = await getGhsEuhCodes()
      setEuhCodes(data.content.filter((c) => c.active))
    } catch {
      // reference data errors are non-critical; leave list empty
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetch()
  }, [fetch])

  return { euhCodes, loading }
}
