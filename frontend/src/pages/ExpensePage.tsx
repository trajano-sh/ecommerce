import { useCallback, useEffect, useMemo, useState } from 'react'
import { ArrowDown, ArrowUp, ChevronLeft, ChevronRight } from 'lucide-react'
import { createExpense, deleteExpense, listExpenses, updateExpense } from '../api/expenses'
import { CATEGORIAS } from '../types/expense'
import type { Expense, ExpensePayload } from '../types/expense'
import Modal from '../components/Modal'
import ExpenseForm from '../components/ExpenseForm'
import { formatBRL, formatDate } from '../lib/format'

const PAGE_SIZES = [10, 20, 50, 100]

function StatCard({ label, value, hint }: { label: string; value: string; hint?: string }) {
  return (
    <div className="rounded-2xl border border-line bg-surface p-5">
      <p className="text-sm text-ink-muted">{label}</p>
      <p className="mt-1 text-2xl font-semibold tracking-tight text-white">{value}</p>
      {hint && <p className="mt-1 text-xs text-neutral-500">{hint}</p>}
    </div>
  )
}

interface SortableThProps {
  label: string
  field: string
  sortField: string
  sortDir: 'asc' | 'desc'
  onSort: (field: string) => void
  align?: 'left' | 'right'
}

function SortableTh({ label, field, sortField, sortDir, onSort, align = 'left' }: SortableThProps) {
  const active = sortField === field
  const Icon = sortDir === 'asc' ? ArrowUp : ArrowDown
  return (
    <th className={`px-5 py-3 font-semibold ${align === 'right' ? 'text-right' : ''}`}>
      <button
        onClick={() => onSort(field)}
        className={`inline-flex items-center gap-1 uppercase tracking-wide transition hover:text-white ${
          active ? 'text-white' : ''
        }`}
      >
        {label}
        {active && <Icon size={13} />}
      </button>
    </th>
  )
}

export default function ExpensesPage() {
  const [items, setItems] = useState<Expense[]>([])
  const [totalPages, setTotalPages] = useState(1)
  const [totalElements, setTotalElements] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const [page, setPage] = useState(0)
  const [size, setSize] = useState(10)
  const [sortField, setSortField] = useState('id')
  const [sortDir, setSortDir] = useState<'asc' | 'desc'>('asc')

  const [formOpen, setFormOpen] = useState(false)
  const [editing, setEditing] = useState<Expense | null>(null)
  const [saving, setSaving] = useState(false)
  const [toDelete, setToDelete] = useState<Expense | null>(null)
  const [toast, setToast] = useState<string | null>(null)

  const load = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const result = await listExpenses({ page, size, sortField, sortDir })
      setItems(result.items)
      setTotalPages(result.totalPages)
      setTotalElements(result.totalElements)
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Falha ao carregar despesas.')
    } finally {
      setLoading(false)
    }
  }, [page, size, sortField, sortDir])

  useEffect(() => {
    load()
  }, [load])

  useEffect(() => {
    if (!toast) return
    const t = setTimeout(() => setToast(null), 3000)
    return () => clearTimeout(t)
  }, [toast])

  const somaPagina = useMemo(() => items.reduce((acc, e) => acc + e.valor, 0), [items])

  function handleSort(field: string) {
    if (field === sortField) {
      setSortDir((d) => (d === 'asc' ? 'desc' : 'asc'))
    } else {
      setSortField(field)
      setSortDir('asc')
    }
    setPage(0)
  }

  function handleSizeChange(next: number) {
    setSize(next)
    setPage(0)
  }

  function openCreate() {
    setEditing(null)
    setFormOpen(true)
  }

  function openEdit(e: Expense) {
    setEditing(e)
    setFormOpen(true)
  }

  async function handleSubmit(payload: ExpensePayload) {
    setSaving(true)
    try {
      if (editing) {
        await updateExpense(editing.id, payload)
        setToast('Despesa atualizada.')
      } else {
        await createExpense(payload)
        setToast('Despesa criada.')
      }
      setFormOpen(false)
      await load()
    } catch (e) {
      setToast(e instanceof Error ? e.message : 'Erro ao salvar.')
    } finally {
      setSaving(false)
    }
  }

  async function handleDelete() {
    if (!toDelete) return
    try {
      await deleteExpense(toDelete.id)
      setToast('Despesa excluída.')
      setToDelete(null)
      // se esvaziou a última página, volta uma; senão apenas recarrega
      if (items.length === 1 && page > 0) setPage(page - 1)
      else await load()
    } catch (e) {
      setToast(e instanceof Error ? e.message : 'Erro ao excluir.')
      setToDelete(null)
    }
  }

  const thProps = { sortField, sortDir, onSort: handleSort }

  return (
    <div className="w-full px-4 py-8 sm:px-5 lg:px-6">
      <header className="mb-8 flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold tracking-tight text-white">Despesas</h1>
          <p className="mt-1 text-ink-muted">Gastos da operação, por categoria e recorrência.</p>
        </div>
        <button
          onClick={openCreate}
          className="rounded-xl bg-white px-5 py-2.5 text-sm font-semibold text-black transition hover:bg-neutral-200"
        >
          + Nova despesa
        </button>
      </header>

      <section className="mb-8 grid gap-4 sm:grid-cols-2">
        <StatCard label="Total de registros" value={String(totalElements)} />
        <StatCard label="Soma desta página" value={formatBRL(somaPagina)} hint="apenas os itens exibidos" />
      </section>

      <div className="overflow-hidden rounded-2xl border border-line bg-surface">
        {error ? (
          <div className="p-10 text-center">
            <p className="font-medium text-red-400">{error}</p>
            <p className="mt-1 text-sm text-ink-muted">Confira se o backend está rodando em localhost:8080.</p>
            <button
              onClick={load}
              className="mt-4 rounded-xl border border-line px-4 py-2 text-sm font-medium text-white transition hover:bg-surface-hover"
            >
              Tentar de novo
            </button>
          </div>
        ) : loading && items.length === 0 ? (
          <p className="p-10 text-center text-neutral-500">Carregando…</p>
        ) : items.length === 0 ? (
          <p className="p-10 text-center text-neutral-500">Nenhuma despesa cadastrada.</p>
        ) : (
          <div className={`overflow-x-auto transition-opacity ${loading ? 'opacity-60' : ''}`}>
            <table className="w-full text-left text-sm">
              <thead className="bg-surface-hover/60 text-xs text-ink-muted">
                <tr>
                  <SortableTh label="Descrição" field="descricao" {...thProps} />
                  <SortableTh label="Categoria" field="categoria" {...thProps} />
                  <SortableTh label="Valor" field="valor" {...thProps} />
                  <SortableTh label="Data" field="dataGasto" {...thProps} />
                  <th className="px-5 py-3" />
                </tr>
              </thead>
              <tbody className="divide-y divide-line">
                {items.map((e) => (
                  <tr key={e.id} className="transition hover:bg-surface-hover/50">
                    <td className="px-5 py-4">
                      <p className="font-medium text-white">{e.descricao}</p>
                      <p className="text-xs text-neutral-500">#{e.id}</p>
                    </td>
                    <td className="px-5 py-4">
                      <span className="rounded-full border border-line bg-surface-hover px-2.5 py-1 text-xs font-semibold text-white">
                        {CATEGORIAS[e.categoria as keyof typeof CATEGORIAS] ?? e.categoria}
                      </span>
                    </td>
                    <td className="px-5 py-4 font-medium text-ink">{formatBRL(e.valor)}</td>
                    <td className="px-5 py-4 text-ink-muted">{formatDate(e.dataGasto)}</td>
                    <td className="px-5 py-4 text-right">
                      <div className="flex justify-end gap-1">
                        <button
                          onClick={() => openEdit(e)}
                          className="rounded-lg px-3 py-1.5 text-xs font-medium text-white transition hover:bg-surface-hover"
                        >
                          Editar
                        </button>
                        <button
                          onClick={() => setToDelete(e)}
                          className="rounded-lg px-3 py-1.5 text-xs font-medium text-red-400 transition hover:bg-red-950/40"
                        >
                          Excluir
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {/* Paginação */}
        <div className="flex flex-wrap items-center justify-between gap-3 border-t border-line px-4 py-3 text-sm">
          <div className="flex items-center gap-2 text-ink-muted">
            <label htmlFor="page-size">Itens por página</label>
            <select
              id="page-size"
              value={size}
              onChange={(e) => handleSizeChange(Number(e.target.value))}
              className="rounded-lg border border-line bg-black px-2 py-1.5 text-white outline-none focus:border-white"
            >
              {PAGE_SIZES.map((n) => (
                <option key={n} value={n}>
                  {n}
                </option>
              ))}
            </select>
          </div>

          <div className="flex items-center gap-2">
            <span className="text-ink-muted">
              Página {page + 1} de {totalPages}
            </span>
            <button
              onClick={() => setPage((p) => Math.max(0, p - 1))}
              disabled={page === 0 || loading}
              aria-label="Página anterior"
              className="flex size-8 items-center justify-center rounded-lg border border-line text-white transition hover:bg-surface-hover disabled:cursor-not-allowed disabled:opacity-40"
            >
              <ChevronLeft size={16} />
            </button>
            <button
              onClick={() => setPage((p) => p + 1)}
              disabled={page + 1 >= totalPages || loading}
              aria-label="Próxima página"
              className="flex size-8 items-center justify-center rounded-lg border border-line text-white transition hover:bg-surface-hover disabled:cursor-not-allowed disabled:opacity-40"
            >
              <ChevronRight size={16} />
            </button>
          </div>
        </div>
      </div>

      {formOpen && (
        <Modal title={editing ? 'Editar despesa' : 'Nova despesa'} onClose={() => setFormOpen(false)}>
          <ExpenseForm
            expense={editing}
            saving={saving}
            onSubmit={handleSubmit}
            onCancel={() => setFormOpen(false)}
          />
        </Modal>
      )}

      {toDelete && (
        <Modal title="Excluir despesa" onClose={() => setToDelete(null)}>
          <p className="text-sm text-ink-muted">
            Deseja realmente excluir <strong className="text-white">{toDelete.descricao}</strong> (
            {formatBRL(toDelete.valor)})?
          </p>
          <div className="mt-6 flex justify-end gap-3">
            <button
              onClick={() => setToDelete(null)}
              className="rounded-xl px-4 py-2.5 text-sm font-medium text-ink-muted transition hover:bg-surface-hover hover:text-white"
            >
              Cancelar
            </button>
            <button
              onClick={handleDelete}
              className="rounded-xl bg-red-600 px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-red-500"
            >
              Excluir
            </button>
          </div>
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