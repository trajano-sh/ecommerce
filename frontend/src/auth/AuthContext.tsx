import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import { getMe, login as loginRequest } from '../api/auth'
import { UNAUTHORIZED_EVENT } from '../api/client'
import { clearSession, loadSession, saveSession } from './storage'
import type { Session } from './storage'
import { toAuthUser } from './user'
import type { AuthUser } from './user'

interface AuthContextValue {
  user: AuthUser | null
  isAdmin: boolean
  /** true enquanto o /users/me está sendo consultado ao abrir o app */
  loading: boolean
  login: (email: string, password: string) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | null>(null)

const MAX_TIMEOUT = 2_147_483_647 // maior atraso aceito pelo setTimeout

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(loadSession)
  const [user, setUser] = useState<AuthUser | null>(null)
  const [loading, setLoading] = useState<boolean>(() => loadSession() !== null)

  const logout = useCallback(() => {
    clearSession()
    setSession(null)
    setUser(null)
  }, [])

  const login = useCallback(async (email: string, password: string) => {
    const res = await loginRequest({ email, password })
    const next: Session = { token: res.token, expiraEm: res.expiraEm }

    // salva antes para o client já enviar o Authorization no /users/me
    saveSession(next)
    try {
      const me = await getMe()
      setSession(next)
      setUser(toAuthUser(me))
    } catch (err) {
      clearSession()
      throw err
    }
  }, [])

  // Ao abrir o app com uma sessão salva, busca quem é o usuário
  useEffect(() => {
    if (!loadSession()) return
    let cancelled = false

    getMe()
      .then((me) => {
        if (!cancelled) setUser(toAuthUser(me))
      })
      .catch(() => {
        if (!cancelled) logout()
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })

    return () => {
      cancelled = true
    }
  }, [logout])

  // 401 vindo de qualquer chamada protegida derruba a sessão
  useEffect(() => {
    window.addEventListener(UNAUTHORIZED_EVENT, logout)
    return () => window.removeEventListener(UNAUTHORIZED_EVENT, logout)
  }, [logout])

  // Sai sozinho quando o token vence
  useEffect(() => {
    if (!session) return
    const expiresAt = Date.parse(session.expiraEm)
    if (Number.isNaN(expiresAt)) return
    const delay = Math.max(0, Math.min(expiresAt - Date.now(), MAX_TIMEOUT))
    const timer = window.setTimeout(logout, delay)
    return () => window.clearTimeout(timer)
  }, [session, logout])

  const isAdmin = user?.roles.includes('ADMIN') ?? false

  const value = useMemo(() => ({ user, isAdmin, loading, login, logout }), [user, isAdmin, loading, login, logout])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth deve ser usado dentro de <AuthProvider>')
  return ctx
}