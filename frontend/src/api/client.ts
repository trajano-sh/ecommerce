import { getToken } from '../auth/storage'

// Com o proxy do Vite, "/api" é encaminhado para http://localhost:8080
const BASE_URL = '/api/v1'

// Disparado quando o backend responde 401 numa rota protegida (token vencido/inválido)
export const UNAUTHORIZED_EVENT = 'auth:unauthorized'

export class ApiError extends Error {
  status: number

  constructor(message: string, status: number) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers)
  headers.set('Content-Type', 'application/json')

  const token = getToken()
  if (token) headers.set('Authorization', `Bearer ${token}`)

  const res = await fetch(`${BASE_URL}${path}`, { ...options, headers })
  const isAuthRoute = path.startsWith('/auth/')

  if (!res.ok) {
    let detail = ''
    try {
      const body = await res.json()
      detail = body?.message ?? body?.detail ?? body?.error ?? ''
    } catch {
      // corpo vazio ou não-JSON
    }

    if (res.status === 401 && !isAuthRoute) {
      window.dispatchEvent(new Event(UNAUTHORIZED_EVENT))
    }

    const fallback =
      res.status === 401
        ? isAuthRoute
          ? 'Usuário ou senha inválidos.'
          : 'Sessão expirada. Entre novamente.'
        : res.status === 403
          ? 'Você não tem permissão para esta ação.'
          : `Erro ${res.status}`

    throw new ApiError(detail || fallback, res.status)
  }

  if (res.status === 204) return undefined as T
  const text = await res.text()
  return (text ? JSON.parse(text) : undefined) as T
}

// Aceita tanto uma lista simples quanto a PageResponse do backend ({ content: [...] })
export function extractItems<T>(data: unknown): T[] {
  if (Array.isArray(data)) return data as T[]
  if (data && typeof data === 'object') {
    const obj = data as Record<string, unknown>
    if (Array.isArray(obj.content)) return obj.content as T[]
    if (Array.isArray(obj.items)) return obj.items as T[]
  }
  return []
}

export interface PageMeta {
  page: number
  totalPages: number
  totalElements: number
}

export function extractPagination(data: unknown, fallbackCount = 0): PageMeta {
  const fallback: PageMeta = { page: 0, totalPages: 1, totalElements: fallbackCount }
  if (!data || typeof data !== 'object' || Array.isArray(data)) return fallback

  const obj = data as Record<string, unknown>
  const src = (obj.page && typeof obj.page === 'object' ? obj.page : obj) as Record<string, unknown>
  const num = (v: unknown, d: number) => (typeof v === 'number' ? v : d)

  return {
    page: num(src.number, num(obj.page, 0)),
    totalPages: Math.max(1, num(src.totalPages, 1)),
    totalElements: num(src.total, num(src.totalElements, fallbackCount)),
  }
}