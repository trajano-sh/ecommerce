import { useState } from 'react'
import type { FormEvent } from 'react'
import type { Product, ProductPayload } from '../types/product'
import { parseDecimal } from '../lib/format'

interface ProductFormProps {
  product: Product | null
  saving: boolean
  onSubmit: (payload: ProductPayload) => void
  onCancel: () => void
}

const inputClass =
  'w-full rounded-xl border border-line bg-black px-3 py-2.5 text-sm text-white outline-none transition placeholder:text-neutral-600 focus:border-white focus:ring-4 focus:ring-white/10'

const labelClass = 'mb-1.5 block text-sm font-medium text-ink-muted'

export default function ProductForm({ product, saving, onSubmit, onCancel }: ProductFormProps) {
  const [nome, setNome] = useState(product?.nome ?? '')
  const [sku, setSku] = useState(product?.sku ?? '')
  const [precoVenda, setPrecoVenda] = useState(product ? String(product.precoVenda) : '')
  const [custoMedio, setCustoMedio] = useState(product ? String(product.custoMedio) : '')
  const [estoque, setEstoque] = useState(product ? String(product.quantidadeEstoque) : '')
  const [error, setError] = useState<string | null>(null)

  function handleSubmit(e: FormEvent) {
    e.preventDefault()

    const preco = parseDecimal(precoVenda)
    const custo = parseDecimal(custoMedio)
    const qtd = parseDecimal(estoque)

    if (!nome.trim() || !sku.trim()) return setError('Preencha nome e SKU.')
    if (preco === null || preco < 0) return setError('Preço de venda inválido.')
    if (custo === null || custo < 0) return setError('Custo médio inválido.')
    if (qtd === null || !Number.isInteger(qtd) || qtd < 0) return setError('Estoque deve ser um número inteiro.')

    setError(null)
    onSubmit({
      nome: nome.trim(),
      sku: sku.trim(),
      precoVenda: preco,
      custoMedio: custo,
      quantidadeEstoque: qtd,
    })
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <div>
        <label className={labelClass}>Nome</label>
        <input className={inputClass} value={nome} onChange={(e) => setNome(e.target.value)} placeholder="Ex.: Caixa organizadora" autoFocus />
      </div>

      <div>
        <label className={labelClass}>SKU</label>
        <input className={inputClass} value={sku} onChange={(e) => setSku(e.target.value)} placeholder="Ex.: CX-ORG-001" />
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className={labelClass}>Preço de venda</label>
          <input className={inputClass} inputMode="decimal" value={precoVenda} onChange={(e) => setPrecoVenda(e.target.value)} placeholder="0,00" />
        </div>
        <div>
          <label className={labelClass}>Custo médio</label>
          <input className={inputClass} inputMode="decimal" value={custoMedio} onChange={(e) => setCustoMedio(e.target.value)} placeholder="0,00" />
        </div>
      </div>

      <div>
        <label className={labelClass}>Quantidade em estoque</label>
        <input className={inputClass} inputMode="numeric" value={estoque} onChange={(e) => setEstoque(e.target.value)} placeholder="0" />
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
          {saving ? 'Salvando…' : product ? 'Salvar alterações' : 'Criar produto'}
        </button>
      </div>
    </form>
  )
}