import { useState } from 'react'
import type { FormEvent } from 'react'
import { ROLES, ROLE_LABELS } from '../api/auth'
import type { RegisterPayload, Role } from '../api/auth'

interface UserFormProps {
  saving: boolean
  onSubmit: (payload: RegisterPayload) => void
  onCancel: () => void
}

const inputClass =
  'w-full rounded-xl border border-line bg-black px-3 py-2.5 text-sm text-white outline-none transition placeholder:text-neutral-600 focus:border-white focus:ring-4 focus:ring-white/10'

const labelClass = 'mb-1.5 block text-sm font-medium text-ink-muted'

export default function UserForm({ saving, onSubmit, onCancel }: UserFormProps) {
  const [nome, setNome] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirm, setConfirm] = useState('')
  const [userRole, setRole] = useState<Role>('USER')
  const [error, setError] = useState<string | null>(null)

  function handleSubmit(e: FormEvent) {
    e.preventDefault()

    if (!nome.trim()) return setError('Informe o nome.')
    if (!email.includes('@')) return setError('Informe um e-mail válido.')
    if (password.length < 6) return setError('A senha deve ter ao menos 6 caracteres.')
    if (password !== confirm) return setError('As senhas não conferem.')

    setError(null)
    onSubmit({ nome: nome.trim(), email: email.trim(), password, userRole })
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <div>
        <label className={labelClass}>Nome</label>
        <input className={inputClass} value={nome} onChange={(e) => setNome(e.target.value)} autoComplete="off" autoFocus />
      </div>

      <div>
        <label className={labelClass}>E-mail</label>
        <input
          type="email"
          className={inputClass}
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          autoComplete="off"
        />
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className={labelClass}>Senha</label>
          <input
            type="password"
            className={inputClass}
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            autoComplete="new-password"
          />
        </div>
        <div>
          <label className={labelClass}>Confirmar senha</label>
          <input
            type="password"
            className={inputClass}
            value={confirm}
            onChange={(e) => setConfirm(e.target.value)}
            autoComplete="new-password"
          />
        </div>
      </div>

      <div>
        <label className={labelClass}>Perfil</label>
        <select className={inputClass} value={userRole} onChange={(e) => setRole(e.target.value as Role)}>
          {ROLES.map((r) => (
            <option key={r} value={r}>
              {ROLE_LABELS[r]}
            </option>
          ))}
        </select>
      </div>

      {error && (
        <p className="rounded-xl border border-red-900 bg-red-950/40 px-3 py-2 text-sm text-red-300">{error}</p>
      )}

      <div className="flex justify-end gap-3 pt-2">
        <button
          type="button"
          onClick={onCancel}
          className="rounded-xl px-4 py-2.5 text-sm font-medium text-ink-muted transition hover:bg-surface-hover hover:text-white"
        >
          Cancelar
        </button>
        <button
          type="submit"
          disabled={saving}
          className="rounded-xl bg-white px-5 py-2.5 text-sm font-semibold text-black transition hover:bg-neutral-200 disabled:opacity-60"
        >
          {saving ? 'Cadastrando…' : 'Cadastrar usuário'}
        </button>
      </div>
    </form>
  )
}