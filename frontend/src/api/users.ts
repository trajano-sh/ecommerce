import { api, extractItems } from './client'
import type { UserResponse } from './auth'

// GET /api/v1/users — aceita lista simples ou PageResponse ({ content: [...] })
export async function listUsers(): Promise<UserResponse[]> {
  const data = await api<unknown>('/users?size=200')
  return extractItems<UserResponse>(data)
}