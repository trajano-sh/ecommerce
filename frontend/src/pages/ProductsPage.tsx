import { useCallback, useEffect, useMemo, useState } from 'react'
import { createProduct, deleteProduct, listProducts, updateProduct } from '../api/products'
import type { Product, ProductPayload } from '../types/product'
import Modal from '../components/Modal'
import ProductForm from '../components/ProductForm'
import { formatBRL, formatPercent } from '../lib/format'

function StatCard({ label, value, hint }: { label: string; value: string; hint?: string }) {
  return (
    <div className="rounded-2xl border border-line bg-surface p-5">
      <p className="text-sm text-ink-muted">{label}</p>
      <p className="mt-1 text-2xl font-semibold tracking-tight text-white">{value}</p>
      {hint && <p className="mt-1 text-xs text-neutral-500">{hint}</p>}
    </div>
  )
}

export default function ProductsPage() {
  const [products, setProducts] = useState<Product[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [search, setSearch] = useState('')

  const [formOpen, setFormOpen] = useState(false)
  const [editing, setEditing] = useState<Product | null>(null)
  const [saving, setSaving] = useState(false)
  const [toDelete, setToDelete] = useState<Product | null>(null)
  const [toast, setToast] = useState<string | null>(null)

  const load = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      setProducts(await listProducts())
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Falha ao carregar produtos.')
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

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase()
    if (!q) return products
    return products.filter((p) => p.nome.toLowerCase().includes(q) || p.sku.toLowerCase().includes(q))
  }, [products, search])

  const stats = useMemo(() => {
    const valorEstoque = products.reduce((acc, p) => acc + p.precoVenda * p.quantidadeEstoque, 0)
    const margens = products.map((p) => p.margemPercentual).filter((m): m is number => typeof m === 'number')
    const margemMedia = margens.length ? margens.reduce((a, b) => a + b, 0) / margens.length : null
    return { total: products.length, valorEstoque, margemMedia }
  }, [products])

  function openCreate() {
    setEditing(null)
    setFormOpen(true)
  }

  function openEdit(p: Product) {
    setEditing(p)
    setFormOpen(true)
  }

  async function handleSubmit(payload: ProductPayload) {
    setSaving(true)
    try {
      if (editing) {
        await updateProduct(editing.id, payload)
        setToast('Produto atualizado.')
      } else {
        await createProduct(payload)
        setToast('Produto criado.')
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
      await deleteProduct(toDelete.id)
      setToast('Produto excluído.')
      setToDelete(null)
      await load()
    } catch (e) {
      setToast(e instanceof Error ? e.message : 'Erro ao excluir.')
      setToDelete(null)
    }
  }

  return (
    <div className="w-full px-4 py-8 sm:px-5 lg:px-6">
      <header className="mb-8 flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold tracking-tight text-white">Produtos</h1>
        </div>
        <button
          onClick={openCreate}
          className="rounded-xl bg-white px-5 py-2.5 text-sm font-semibold text-black transition hover:bg-neutral-200"
        >
          + Novo produto
        </button>
      </header>

      <section className="mb-8 grid gap-4 sm:grid-cols-3">
        <StatCard label="Produtos" value={String(stats.total)} />
        <StatCard label="Valor em estoque" value={formatBRL(stats.valorEstoque)}/>
        <StatCard label="Margem média" value={formatPercent(stats.margemMedia)} />
      </section>

      <div className="overflow-hidden rounded-2xl border border-line bg-surface">
        <div className="flex items-center justify-between gap-4 border-b border-line p-4">
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Buscar por nome ou SKU…"
            className="w-full max-w-sm rounded-xl border border-line bg-black px-4 py-2.5 text-sm text-white outline-none transition placeholder:text-neutral-600 focus:border-white focus:ring-4 focus:ring-white/10"
          />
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
        ) : loading ? (
          <p className="p-10 text-center text-neutral-500">Carregando…</p>
        ) : filtered.length === 0 ? (
          <p className="p-10 text-center text-neutral-500">Nenhum produto encontrado.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-surface-hover/60 text-xs uppercase tracking-wide text-ink-muted">
                <tr>
                  <th className="px-5 py-3 font-semibold">Produto</th>
                  <th className="px-5 py-3 font-semibold">Preço</th>
                  <th className="px-5 py-3 font-semibold">Custo</th>
                  <th className="px-5 py-3 font-semibold">Margem</th>
                  <th className="px-5 py-3 text-right font-semibold">Estoque</th>
                  <th className="px-5 py-3" />
                </tr>
              </thead>
              <tbody className="divide-y divide-line">
                {filtered.map((p) => (
                  <tr key={p.id} className="transition hover:bg-surface-hover/50">
                    <td className="px-5 py-4">
                      <p className="font-medium text-white">{p.nome}</p>
                      <p className="text-xs text-neutral-500">{p.sku}</p>
                    </td>
                    <td className="px-5 py-4 text-ink">{formatBRL(p.precoVenda)}</td>
                    <td className="px-5 py-4 text-ink-muted">{formatBRL(p.custoMedio)}</td>
                    <td className="px-5 py-4">
                      <span className="rounded-full border border-line bg-surface-hover px-2.5 py-1 text-xs font-semibold text-white">
                        {formatPercent(p.margemPercentual)}
                      </span>
                    </td>
                    <td className="px-5 py-4 text-right">
                      <span className={p.quantidadeEstoque <= 5 ? 'font-semibold text-amber-400' : 'text-ink'}>
                        {p.quantidadeEstoque}
                      </span>
                    </td>
                    <td className="px-5 py-4 text-right">
                      <div className="flex justify-end gap-1">
                        <button
                          onClick={() => openEdit(p)}
                          className="rounded-lg px-3 py-1.5 text-xs font-medium text-white transition hover:bg-surface-hover"
                        >
                          Editar
                        </button>
                        <button
                          onClick={() => setToDelete(p)}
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
      </div>

      {formOpen && (
        <Modal title={editing ? 'Editar produto' : 'Novo produto'} onClose={() => setFormOpen(false)}>
          <ProductForm
            product={editing}
            saving={saving}
            onSubmit={handleSubmit}
            onCancel={() => setFormOpen(false)}
          />
        </Modal>
      )}

      {toDelete && (
        <Modal title="Excluir produto" onClose={() => setToDelete(null)}>
          <p className="text-sm text-ink-muted">
            Deseja realmente excluir <strong className="text-white">{toDelete.nome}</strong> ({toDelete.sku})?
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