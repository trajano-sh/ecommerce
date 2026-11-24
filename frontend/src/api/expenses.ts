import { api, extractItems, extractPagination } from './client'
import type { PageMeta } from './client'
import type { Expense, ExpensePayload } from '../types/expense'

export interface ListExpensesParams {
  page: number
  size: number
  sortField: string
  sortDir: 'asc' | 'desc'
}

export interface ExpensePage extends PageMeta {
  items: Expense[]
}

export async function listExpenses({ page, size, sortField, sortDir }: ListExpensesParams): Promise<ExpensePage> {
  const qs = new URLSearchParams({
    page: String(page),
    size: String(size),
    sort: `${sortField},${sortDir}`,
  })
  const data = await api<unknown>(`/expenses?${qs.toString()}`)
  const items = extractItems<Expense>(data)
  return { items, ...extractPagination(data, items.length) }
}

export function createExpense(payload: ExpensePayload) {
  return api<Expense>('/expenses', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateExpense(id: number, payload: ExpensePayload) {
  return api<Expense>(`/expenses/${id}`, {
    method: 'PUT',
    body: JSON.stringify(payload),
  })
}

export function deleteExpense(id: number) {
  return api<void>(`/expenses/${id}`, { method: 'DELETE' })
}