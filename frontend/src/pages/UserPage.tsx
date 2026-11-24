import { useCallback, useEffect, useMemo, useState } from 'react'
import { register, ROLE_LABELS } from '../api/auth'
import type { RegisterPayload, Role, UserResponse } from '../api/auth'
import { listUsers } from '../api/users'
import { useAuth } from '../auth/AuthContext'
import { toRoles } from '../auth/user'
import Modal from '../components/Modal'
import UserForm from '../components/UserForm'
import { formatDate } from '../lib/format'

function StatCard({ label, value }: { label: string; value: string }) {
  return (
    <div className="rounded-2xl border border-line bg-surface p-5">
      <p className="text-sm text-ink-muted">{label}</p>
      <p className="mt-1 text-2xl font-semibold tracking-tight text-white">{value}</p>
    </div>
  )
}

function roleLabel(u: UserResponse): string {
  const role = toRoles(u.userRole ?? u.role)[0]
  if (!role) return '—'
  return ROLE_LABELS[role as Role] ?? role
}

function isAdminUser(u: UserResponse): boolean {
  return toRoles(u.userRole ?? u.role).includes('ADMIN')
}

export default function UsersPage() {
  const { user: me } = useAuth()

  const [users, setUsers] = useState<UserResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const [formOpen, setFormOpen] = useState(false)
  const [saving, setSaving] = useState(false)
  const [formError, setFormError] = useState<string | null>(null)
  const [toast, setToast] = useState<string | null>(null)

  const load = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      setUsers(await listUsers())
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Falha ao carregar usuários.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    load()
  }, [load])

  useEffect(() => {
    if (!toast) return
    const t = setTimeout(() => setToast(null), 3000)
    return () => clearTimeout(t)
  }, [toast])

  const admins = useMemo(() => users.filter(isAdminUser).length, [users])

  function openCreate() {
    setFormError(null)
    setFormOpen(true)
  }

  async function handleSubmit(payload: RegisterPayload) {
    setSaving(true)
    setFormError(null)
    try {
      await register(payload)
      setToast(`Usuário "${payload.nome}" criado.`)
      setFormOpen(false)
      await load()
    } catch (e) {
      // mantém o modal aberto para o admin corrigir (ex.: e-mail já cadastrado)
      setFormError(e instanceof Error ? e.message : 'Erro ao cadastrar usuário.')
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="w-full px-4 py-8 sm:px-5 lg:px-6">
      <header className="mb-8 flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold tracking-tight text-white">Usuários</h1>
          <p className="mt-1 text-ink-muted">Quem tem acesso ao sistema. Disponível só para administradores.</p>
        </div>
        <button
          onClick={openCreate}
          className="rounded-xl bg-white px-5 py-2.5 text-sm font-semibold text-black transition hover:bg-neutral-200"
        >
          + Novo usuário
        </button>
      </header>

      <section className="mb-8 grid gap-4 sm:grid-cols-2">
        <StatCard label="Usuários cadastrados" value={String(users.length)} />
        <StatCard label="Administradores" value={String(admins)} />
      </section>

      <div className="overflow-hidden rounded-2xl border border-line bg-surface">
        <div className="flex items-center justify-end border-b border-line p-4">
          <button
            onClick={load}
            className="rounded-xl px-3 py-2 text-sm font-medium text-ink-muted transition hover:bg-surface-hover hover:text-white"
          >
            Atualizar
          </button>
        </div>

        {error ? (
          <div className="p-10 text-center">
            <p className="font-medium text-red-400">{error}</p>
            <p className="mt-1 text-sm text-ink-muted">Confira se o backend está rodando em localhost:8080.</p>
          </div>
        ) : loading && users.length === 0 ? (
          <p className="p-10 text-center text-neutral-500">Carregando…</p>
        ) : users.length === 0 ? (
          <p className="p-10 text-center text-neutral-500">Nenhum usuário cadastrado.</p>
        ) : (
          <div className={`overflow-x-auto transition-opacity ${loading ? 'opacity-60' : ''}`}>
            <table className="w-full text-left text-sm">
              <thead className="bg-surface-hover/60 text-xs uppercase tracking-wide text-ink-muted">
                <tr>
                  <th className="px-5 py-3 font-semibold">Usuário</th>
                  <th className="px-5 py-3 font-semibold">Perfil</th>
                  <th className="px-5 py-3 font-semibold">Criado em</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-line">
                {users.map((u) => (
                  <tr key={u.id} className="transition hover:bg-surface-hover/50">
                    <td className="px-5 py-4">
                      <div className="flex items-center gap-3">
                        <div
                          className="flex size-9 shrink-0 items-center justify-center rounded-full bg-white text-sm font-semibold text-black"
                          aria-hidden="true"
                        >
                          {(u.nome ?? '?').charAt(0).toUpperCase()}
                        </div>
                        <div className="min-w-0">
                          <p className="flex items-center gap-2 font-medium text-white">
                            {u.nome}
                            {me?.id === u.id && (
                              <span className="rounded-full border border-line px-2 py-0.5 text-[10px] font-semibold uppercase tracking-wide text-ink-muted">
                                você
                              </span>
                            )}
                          </p>
                          <p className="truncate text-xs text-neutral-500">{u.email}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-5 py-4">
                      <span
                        className={
                          isAdminUser(u)
                            ? 'rounded-full bg-white px-2.5 py-1 text-xs font-semibold text-black'
                            : 'rounded-full border border-line bg-surface-hover px-2.5 py-1 text-xs font-semibold text-white'
                        }
                      >
                        {roleLabel(u)}
                      </span>
                    </td>
                    <td className="px-5 py-4 text-ink-muted">{formatDate(u.criadoEm)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {formOpen && (
        <Modal title="Novo usuário" onClose={() => setFormOpen(false)}>
          {formError && (
            <p className="mb-4 rounded-xl border border-red-900 bg-red-950/40 px-3 py-2 text-sm text-red-300">
              {formError}
            </p>
          )}
          <UserForm saving={saving} onSubmit={handleSubmit} onCancel={() => setFormOpen(false)} />
        </Modal>
      )}

      {toast && (
        <div className="fixed bottom-6 right-6 z-[80] rounded-xl bg-white px-4 py-3 text-sm font-medium text-black shadow-lg">
          {toast}
        </div>
      )}
    </div>
  )
}