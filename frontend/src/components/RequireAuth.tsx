import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

// Bloqueia as rotas filhas para quem não está logado
export function RequireAuth() {
  const { user, loading } = useAuth()
  const location = useLocation()

  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-bg text-sm text-neutral-500">Carregando…</div>
    )
  }

  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />
  return <Outlet />
}

// Bloqueia as rotas filhas para quem não é ADMIN
export function RequireAdmin() {
  const { isAdmin } = useAuth()

  if (!isAdmin) return <Navigate to="/produtos" replace />
  return <Outlet />
}