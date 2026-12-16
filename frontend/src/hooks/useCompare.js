import { useCallback, useState } from 'react'

const KEY = 'jobpilot-compare'
const MAX = 4

function read() {
  try {
    const v = JSON.parse(sessionStorage.getItem(KEY) || '[]')
    return Array.isArray(v) ? v : []
  } catch {
    return []
  }
}

/** Keeps the list of job ids picked for comparison (max 4) for the browser session. */
export function useCompare() {
  const [ids, setIds] = useState(read)

  const write = (next) => {
    try {
      sessionStorage.setItem(KEY, JSON.stringify(next))
    } catch {
      /* ignore */
    }
    setIds(next)
  }

  const toggle = useCallback(
    (id) => {
      const current = read()
      if (current.includes(id)) return write(current.filter((x) => x !== id))
      if (current.length >= MAX) return false
      write([...current, id])
      return true
    },
    [],
  )

  const clear = useCallback(() => write([]), [])
  return { ids, toggle, clear, max: MAX }
}
