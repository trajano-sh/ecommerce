import type { UserResponse } from '../api/auth'

export interface AuthUser {
  id: number
  nome: string
  email: string
  roles: string[]
}

// Aceita "ADMIN", "ROLE_ADMIN", ["ADMIN"] ou [{ authority: "ROLE_ADMIN" }]
export function toRoles(value: unknown): string[] {
  const list = Array.isArray(value) ? value : value ? [value] : []
  return list
    .map((v) => {
      if (typeof v === 'string') return v
      if (v && typeof v === 'object' && 'authority' in v) return String((v as { authority: unknown }).authority)
      return ''
    })
    .filter(Boolean)
    .map((r) => r.replace(/^ROLE_/, '').toUpperCase())
}

export function toAuthUser(res: UserResponse): AuthUser {
  return {
    id: res.id,
    nome: res.nome,
    email: res.email,
    roles: toRoles(res.userRole ?? res.role),
  }
}