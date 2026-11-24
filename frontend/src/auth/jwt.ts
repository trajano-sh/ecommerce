export interface AuthUser {
  name: string
  roles: string[]
}

function decodePayload(token: string): Record<string, unknown> {
  const part = token.split('.')[1]
  if (!part) return {}
  const base64 = part.replace(/-/g, '+').replace(/_/g, '/')
  const padded = base64.padEnd(Math.ceil(base64.length / 4) * 4, '=')
  const bytes = Uint8Array.from(atob(padded), (c) => c.charCodeAt(0))
  return JSON.parse(new TextDecoder().decode(bytes)) as Record<string, unknown>
}

// Aceita "ADMIN", "ROLE_ADMIN", ["ADMIN"] ou [{ authority: "ROLE_ADMIN" }]
function toRoles(value: unknown): string[] {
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

// Lê o usuário direto do JWT (o AuthResponse não traz dados do usuário).
// A assinatura NÃO é verificada aqui: quem valida o token é o backend.
export function decodeUser(token: string): AuthUser {
  try {
    const claims = decodePayload(token)
    const name = String(claims.sub ?? claims.username ?? claims.name ?? 'usuário')
    const roles = toRoles(claims.role ?? claims.roles ?? claims.authorities)
    return { name, roles }
  } catch {
    return { name: 'usuário', roles: [] }
  }
}