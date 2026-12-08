import { useCallback, useEffect, useState } from "react"
import {
  getGhsSignalWords,
  type GhsSignalWordResponse,
} from "../api/ghs-reference-data"

export function useGhsSignalWords() {
  const [signalWords, setSignalWords] = useState<GhsSignalWordResponse[]>([])
  const [loading, setLoading] = useState(true)

  const fetch = useCallback(async () => {
    try {
      setLoading(true)
      const data = await getGhsSignalWords()
      setSignalWords(data.content.filter((w) => w.active))
    } catch {
      // reference data errors are non-critical; leave list empty
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetch()
  }, [fetch])

  return { signalWords, loading }
}
