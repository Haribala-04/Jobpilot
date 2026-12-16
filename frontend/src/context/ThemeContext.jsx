import { useCallback, useEffect, useMemo, useState } from 'react'
import { ThemeContext } from './themeContext'
import { THEME_KEY } from '@/utils/constants'

const VALID = ['light', 'dark', 'system']

function readStored() {
  try {
    const v = localStorage.getItem(THEME_KEY)
    return VALID.includes(v) ? v : 'system'
  } catch {
    return 'system'
  }
}

function systemPrefersDark() {
  return typeof window !== 'undefined' && window.matchMedia('(prefers-color-scheme: dark)').matches
}

function resolve(theme) {
  return theme === 'system' ? (systemPrefersDark() ? 'dark' : 'light') : theme
}

function applyTheme(resolved) {
  const root = document.documentElement
  root.classList.toggle('dark', resolved === 'dark')
  root.style.colorScheme = resolved
}

export function ThemeProvider({ children }) {
  const [theme, setThemeState] = useState(readStored)
  const [resolvedTheme, setResolvedTheme] = useState(() => resolve(readStored()))

  useEffect(() => {
    const next = resolve(theme)
    setResolvedTheme(next)
    applyTheme(next)
    if (theme !== 'system') return undefined
    const media = window.matchMedia('(prefers-color-scheme: dark)')
    const onChange = () => {
      const r = resolve('system')
      setResolvedTheme(r)
      applyTheme(r)
    }
    media.addEventListener('change', onChange)
    return () => media.removeEventListener('change', onChange)
  }, [theme])

  const setTheme = useCallback((value) => {
    if (!VALID.includes(value)) return
    try {
      localStorage.setItem(THEME_KEY, value)
    } catch {
      /* storage unavailable: theme still applies for this session */
    }
    setThemeState(value)
  }, [])

  const value = useMemo(() => ({ theme, resolvedTheme, setTheme }), [theme, resolvedTheme, setTheme])
  return <ThemeContext.Provider value={value}>{children}</ThemeContext.Provider>
}
