import { api, extractItems} from './client'
import type { Product, ProductPayload } from '../types/product'

export async function listProducts(): Promise<Product[]> {
  const data = await api<unknown>('/products?size=200')
  return extractItems<Product>(data)
}

export function createProduct(payload: ProductPayload) {
  return api<Product>('/products', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateProduct(id: number, payload: Partial<ProductPayload>) {
  return api<Product>(`/products/${id}`, {
    method: 'PUT',
    body: JSON.stringify(payload),
  })
}

export function deleteProduct(id: number) {
  return api<void>(`/products/${id}`, { method: 'DELETE' })
}