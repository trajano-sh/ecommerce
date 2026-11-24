import { api } from './client'

export interface AuthResponse {
  token: string
  type: string
  expiraEm: string
}

// Espelha o UserResponse do backend. O papel é lido de "userRole" (ou "role", por garantia).
export interface UserResponse {
  id: number
  nome: string
  email: string
  userRole?: unknown
  role?: unknown
  criadoEm?: string
  atualizadoEm?: string
}

export const ROLES = ['USER', 'ADMIN'] as const
export type Role = (typeof ROLES)[number]

export const ROLE_LABELS: Record<Role, string> = {
  USER: 'Usuário',
  ADMIN: 'Administrador',
}

export interface LoginPayload {
  email: string
  password: string
}

export interface RegisterPayload {
  nome: string
  email: string
  password: string
  userRole: Role
}

// ─────────────────────────────────────────────────────────────────────
// ATENÇÃO: os nomes dos campos enviados abaixo são SUPOSIÇÃO (não vi os
// DTOs de request do backend). Se forem diferentes (ex.: "senha" em vez
// de "password", "userRole" em vez de "role"), ajuste só nestas duas
// funções.
// ─────────────────────────────────────────────────────────────────────
export function login({ email, password }: LoginPayload) {
  return api<AuthResponse>('/auth/login', {
    method: 'POST',
    body: JSON.stringify({ email, password }),
  })
}

// Só ADMIN consegue chamar. A resposta é ignorada de propósito: o token do
// novo usuário NÃO deve substituir a sessão de quem está logado.
export function register({ nome, email, password, userRole }: RegisterPayload) {
  return api<unknown>('/auth/register', {
    method: 'POST',
    body: JSON.stringify({ nome, email, password, userRole }),
  })
}

// Dados do usuário logado (nome, e-mail e papel)
export function getMe() {
  return api<UserResponse>('/users/me')
}