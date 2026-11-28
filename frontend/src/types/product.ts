export interface Product {
  id: number
  nome: string
  sku: string
  precoVenda: number
  custoMedio: number
  quantidadeEstoque: number
  ativo?: boolean
  lucroUnitario?: number
  margemPercentual?: number
}

export interface ProductPayload {
  nome: string
  sku: string
  precoVenda: number
  custoUnitario: number
  quantidadeEstoque: number
}