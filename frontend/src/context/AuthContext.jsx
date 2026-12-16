import { useCallback, useEffect, useMemo, useState } from 'react'
import { AuthContext } from './authContext'
import { TOKEN_KEY, USER_KEY } from '@/utils/constants'
import { UNAUTHORIZED_EVENT } from '@/services/api'
import * as authService from '@/services/authService'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch {
    return null
  }
}

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem(TOKEN_KEY))
  const [user, setUser] = useState(readUser)
  const [loading, setLoading] = useState(() => Boolean(localStorage.getItem(TOKEN_KEY)))

  const persist = useCallback((auth) => {
    localStorage.setItem(TOKEN_KEY, auth.token)
    localStorage.setItem(USER_KEY, JSON.stringify(auth.user))
    setToken(auth.token)
    setUser(auth.user)
  }, [])

  const logout = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
    setToken(null)
    setUser(null)
  }, [])

  // Validate the stored token once on load.
  useEffect(() => {
    if (!localStorage.getItem(TOKEN_KEY)) {
      setLoading(false)
      return undefined
    }
    let cancelled = false
    authService
      .getMe()
      .then((me) => {
        if (cancelled) return
        localStorage.setItem(USER_KEY, JSON.stringify(me))
        setUser(me)
      })
      .catch(() => {
        /* a 401 is handled by the interceptor event; other errors keep the cached user */
      })
      .finally(() => !cancelled && setLoading(false))
    return () => {
      cancelled = true
    }
  }, [])

  // The Axios interceptor fires this when any request returns 401.
  useEffect(() => {
    const onUnauthorized = () => {
      setToken(null)
      setUser(null)
    }
    window.addEventListener(UNAUTHORIZED_EVENT, onUnauthorized)
    return () => window.removeEventListener(UNAUTHORIZED_EVENT, onUnauthorized)
  }, [])

  const login = useCallback(async (credentials) => {
    const auth = await authService.login(credentials)
    persist(auth)
    return auth.user
  }, [persist])

  const register = useCallback(async (payload) => {
    const auth = await authService.register(payload)
    persist(auth)
    return auth.user
  }, [persist])

  const value = useMemo(
    () => ({ user, token, loading, isAuthenticated: Boolean(token && user), login, register, logout }),
    [user, token, loading, login, register, logout],
  )
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
