const KEY = 'auth-session'

export interface Session {
  token: string
  expiraEm: string
}

function isExpired(expiraEm: string): boolean {
  const t = Date.parse(expiraEm)
  return !Number.isNaN(t) && t <= Date.now()
}

export function loadSession(): Session | null {
  try {
    const raw = localStorage.getItem(KEY)
    if (!raw) return null
    const s = JSON.parse(raw) as Partial<Session>
    if (!s.token || typeof s.expiraEm !== 'string') return null
    if (isExpired(s.expiraEm)) {
      localStorage.removeItem(KEY)
      return null
    }
    return { token: s.token, expiraEm: s.expiraEm }
  } catch {
    return null
  }
}

export function saveSession(session: Session): void {
  try {
    localStorage.setItem(KEY, JSON.stringify(session))
  } catch {
    // sem localStorage: a sessão vale só até recarregar a página
  }
}

export function clearSession(): void {
  try {
    localStorage.removeItem(KEY)
  } catch {
    // ignora
  }
}

export function getToken(): string | null {
  return loadSession()?.token ?? null
}