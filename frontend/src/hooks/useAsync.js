import { useCallback, useEffect, useRef, useState } from 'react'
import { errorMessage } from '@/utils/errors'

/**
 * Runs an async loader on mount and whenever `deps` change (compared by value).
 * Returns { data, loading, error, reload, setData }. Previous data stays visible while reloading.
 */
export function useAsync(loader, deps = []) {
  const [state, setState] = useState({ data: null, loading: true, error: null })
  const [tick, setTick] = useState(0)
  const loaderRef = useRef(loader)

  // Declared before the load effect so the ref always holds the latest loader when it runs.
  useEffect(() => {
    loaderRef.current = loader
  })

  const key = JSON.stringify(deps)

  useEffect(() => {
    let cancelled = false
    setState((s) => ({ ...s, loading: true, error: null }))
    Promise.resolve()
      .then(() => loaderRef.current())
      .then((data) => {
        if (!cancelled) setState({ data, loading: false, error: null })
      })
      .catch((err) => {
        if (!cancelled) setState((s) => ({ ...s, loading: false, error: errorMessage(err) }))
      })
    return () => {
      cancelled = true
    }
  }, [key, tick])

  const reload = useCallback(() => setTick((t) => t + 1), [])

  const setData = useCallback((updater) => {
    setState((s) => ({ ...s, data: typeof updater === 'function' ? updater(s.data) : updater }))
  }, [])

  return { ...state, reload, setData }
}
