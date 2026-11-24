import { useState } from 'react'
import type { FormEvent } from 'react'
import { CATEGORIAS } from '../types/expense'
import type { Expense, ExpenseCategory, ExpensePayload } from '../types/expense'
import { parseDecimal, today } from '../lib/format'

interface ExpenseFormProps {
  expense: Expense | null
  saving: boolean
  onSubmit: (payload: ExpensePayload) => void
  onCancel: () => void
}

const inputClass =
  'w-full rounded-xl border border-line bg-black px-3 py-2.5 text-sm text-white outline-none transition placeholder:text-neutral-600 focus:border-white focus:ring-4 focus:ring-white/10'

const labelClass = 'mb-1.5 block text-sm font-medium text-ink-muted'

export default function ExpenseForm({ expense, saving, onSubmit, onCancel }: ExpenseFormProps) {
  const [descricao, setDescricao] = useState(expense?.descricao ?? '')
  const [categoria, setCategoria] = useState(expense?.categoria ?? '')
  const [valor, setValor] = useState(expense ? String(expense.valor) : '')
  const [dataGasto, setDataGasto] = useState(expense?.dataGasto?.slice(0, 10) ?? today())
  const [error, setError] = useState<string | null>(null)

  function handleSubmit(e: FormEvent) {
    e.preventDefault()

    const val = parseDecimal(valor)

    if (!descricao.trim()) return setError('Informe a descrição.')
    if (!(categoria in CATEGORIAS)) return setError('Selecione uma categoria.')
    if (val === null || val <= 0) return setError('Valor inválido.')
    if (!dataGasto) return setError('Informe a data do gasto.')

    setError(null)
    onSubmit({
      descricao: descricao.trim(),
      categoria: categoria as ExpenseCategory,
      valor: val,
      dataGasto,
    })
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <div>
        <label className={labelClass}>Descrição</label>
        <input
          className={inputClass}
          value={descricao}
          onChange={(e) => setDescricao(e.target.value)}
          placeholder="Ex.: Caixas de papelão"
          autoFocus
        />
      </div>

      <div>
        <label className={labelClass}>Categoria</label>
        <select className={inputClass} value={categoria} onChange={(e) => setCategoria(e.target.value)}>
          <option value="" disabled>
            Selecione…
          </option>
          {Object.entries(CATEGORIAS).map(([codigo, rotulo]) => (
            <option key={codigo} value={codigo}>
              {rotulo}
            </option>
          ))}
        </select>
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className={labelClass}>Valor</label>
          <input
            className={inputClass}
            inputMode="decimal"
            value={valor}
            onChange={(e) => setValor(e.target.value)}
            placeholder="0,00"
          />
        </div>
        <div>
          <label className={labelClass}>Data do gasto</label>
          <input className={inputClass} type="date" value={dataGasto} onChange={(e) => setDataGasto(e.target.value)} />
        </div>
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
          {saving ? 'Salvando…' : expense ? 'Salvar alterações' : 'Criar despesa'}
        </button>
      </div>
    </form>
  )
}