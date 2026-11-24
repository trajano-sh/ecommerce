import { Package, Receipt, ShoppingCart, Users } from 'lucide-react'
import type { LucideIcon } from 'lucide-react'

export interface NavItem {
  to: string
  label: string
  icon: LucideIcon
}

export interface NavGroup {
  title: string
  items: NavItem[]
  /** Grupo visível só para administradores */
  adminOnly?: boolean
}

export const navigation: NavGroup[] = [
  {
    title: 'Catálogo',
    items: [{ to: '/produtos', label: 'Produtos', icon: Package }],
  },
  {
    title: 'Movimentações',
    items: [
      { to: '/vendas', label: 'Vendas', icon: ShoppingCart },
      { to: '/despesas', label: 'Despesas', icon: Receipt },
    ],
  },
  {
    title: 'Administração',
    adminOnly: true,
    items: [{ to: '/usuarios', label: 'Usuários', icon: Users }],
  },
]