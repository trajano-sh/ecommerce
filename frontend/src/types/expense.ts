export const CATEGORIAS = {
  EMBALAGEM: 'Embalagem',
  MARKENTING_ADS: 'Markenting e Ads',
  IMPOSTOS: 'Impostos',
  OPERACIONAL: 'Operacional',
  OUTROS: 'Outros',
} as const

export type ExpenseCategory = keyof typeof CATEGORIAS

export interface Expense {
  id: number
  descricao: string
  categoria: string
  valor: number
  dataGasto: string
}

export interface ExpensePayload {
  descricao: string
  categoria: ExpenseCategory
  valor: number
  dataGasto: string
}