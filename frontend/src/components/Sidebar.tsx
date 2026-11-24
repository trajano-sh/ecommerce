import { NavLink } from 'react-router-dom'
import { useEffect, useRef, useState } from 'react'
import { LogOut, PanelLeftClose, PanelLeftOpen, X } from 'lucide-react'
import { cn } from '../lib/cn'
import { useAuth } from '../auth/AuthContext'
import { navigation } from './navigation'

interface SidebarProps {
  /** Em telas pequenas a sidebar vira uma gaveta sobreposta. */
  mobileOpen: boolean
  onClose: () => void
  recolhida: boolean
  onAlternar: () => void
}

const iconButton =
  'flex size-8 shrink-0 items-center justify-center rounded-md text-neutral-400 transition hover:bg-surface-hover hover:text-white'

export default function Sidebar({ mobileOpen, onClose, recolhida, onAlternar }: SidebarProps) {
  const { user, isAdmin, logout } = useAuth()
  const groups = navigation.filter((g) => !g.adminOnly || isAdmin)

  const [tooltip, setTooltip] = useState<{ label: string; top: number } | null>(null)
  const tooltipTimer = useRef<number | null>(null)

  function esconderTooltip() {
    if (tooltipTimer.current !== null) {
      window.clearTimeout(tooltipTimer.current)
      tooltipTimer.current = null
    }
    setTooltip(null)
  }

  function mostrarTooltip(label: string, target: HTMLElement) {
    if (!recolhida || window.innerWidth < 1024) return
    if (tooltipTimer.current !== null) window.clearTimeout(tooltipTimer.current)
    const retangulo = target.getBoundingClientRect()
    tooltipTimer.current = window.setTimeout(() => {
      setTooltip({ label, top: retangulo.top + retangulo.height / 2 })
      tooltipTimer.current = null
    }, 250)
  }

  useEffect(
    () => () => {
      if (tooltipTimer.current !== null) window.clearTimeout(tooltipTimer.current)
    },
    [],
  )

  const inicial = (user?.nome ?? '?').charAt(0).toUpperCase()
  const perfil = isAdmin ? 'Administrador' : 'Usuário'

  return (
    <>
      {mobileOpen ? (
        <div className="fixed inset-0 z-40 bg-black/70 lg:hidden" onClick={onClose} aria-hidden="true" />
      ) : null}

      <aside
        className={cn(
          'fixed inset-y-0 left-0 z-50 flex w-60 shrink-0 flex-col border-r border-line bg-black transition-[width,transform] duration-300 ease-[cubic-bezier(.2,.8,.2,1)]',
          'lg:sticky lg:top-0 lg:h-screen lg:self-start lg:translate-x-0',
          recolhida ? 'lg:w-[4.5rem]' : 'lg:w-60',
          mobileOpen ? 'translate-x-0' : '-translate-x-full',
        )}
      >
        {/* Cabeçalho mobile */}
        <div className="flex h-14 items-center justify-between border-b border-line px-4 lg:hidden">
          <span className="text-sm font-semibold tracking-tight text-white">Minha Loja</span>
          <button className={iconButton} onClick={onClose} aria-label="Fechar menu">
            <X size={18} />
          </button>
        </div>

        {/* Cabeçalho desktop: marca + botão de recolher */}
        <div
          className={cn(
            'hidden h-14 items-center border-b border-line px-3 lg:flex',
            recolhida ? 'justify-center' : 'justify-between pl-5',
          )}
        >
          <span
            className={cn(
              'max-w-32 overflow-hidden whitespace-nowrap text-sm font-semibold tracking-tight text-white opacity-100 transition-[max-width,opacity] duration-200 ease-out',
              recolhida && 'max-w-0 opacity-0',
            )}
          >
            Minha Loja
          </span>
          <button
            className={iconButton}
            onClick={onAlternar}
            aria-label={recolhida ? 'Expandir menu' : 'Recolher menu'}
            title={recolhida ? 'Expandir menu' : 'Recolher menu'}
          >
            {recolhida ? <PanelLeftOpen size={18} /> : <PanelLeftClose size={18} />}
          </button>
        </div>

        <nav
          className={cn(
            'flex-1 space-y-5 overflow-y-auto py-4 transition-[padding] duration-300 ease-[cubic-bezier(.2,.8,.2,1)]',
            recolhida ? 'px-3 lg:px-2' : 'px-3',
          )}
        >
          {groups.map((group) => (
            <div key={group.title} className="space-y-1">
              <p
                className={cn(
                  'eyebrow max-h-6 overflow-hidden px-2 pb-1 opacity-100 transition-[max-height,opacity,padding] duration-200 ease-out',
                  recolhida && 'lg:max-h-0 lg:pb-0 lg:opacity-0',
                )}
              >
                {group.title}
              </p>

              {group.items.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  onClick={onClose}
                  onMouseEnter={(event) => mostrarTooltip(item.label, event.currentTarget)}
                  onMouseLeave={esconderTooltip}
                  onFocus={(event) => mostrarTooltip(item.label, event.currentTarget)}
                  onBlur={esconderTooltip}
                  className={({ isActive }) =>
                    cn(
                      'group flex items-center gap-2.5 rounded-md px-2.5 py-2 text-sm transition-[background-color,color,gap,padding] duration-200',
                      recolhida && 'lg:justify-center lg:gap-0 lg:px-2',
                      isActive
                        ? 'bg-white font-medium text-black'
                        : 'text-neutral-400 hover:bg-surface-hover hover:text-white',
                    )
                  }
                >
                  <item.icon className="size-4 shrink-0" />
                  <span
                    className={cn(
                      'min-w-0 max-w-40 translate-x-0 overflow-hidden whitespace-nowrap opacity-100 transition-[max-width,opacity,transform] duration-200 ease-out',
                      recolhida && 'lg:max-w-0 lg:translate-x-1 lg:opacity-0',
                    )}
                  >
                    {item.label}
                  </span>
                </NavLink>
              ))}
            </div>
          ))}
        </nav>

        {/* Usuário logado + sair */}
        <div
          className={cn(
            'flex items-center gap-2.5 border-t border-line p-3',
            recolhida && 'lg:flex-col lg:gap-2 lg:px-2',
          )}
        >
          <div
            className={cn(
              'flex size-8 shrink-0 items-center justify-center rounded-full bg-white text-sm font-semibold text-black',
              recolhida && 'lg:hidden',
            )}
            aria-hidden="true"
          >
            {inicial}
          </div>

          <div className={cn('min-w-0 flex-1', recolhida && 'lg:hidden')}>
            <p className="truncate text-sm font-medium text-white" title={user?.email}>
              {user?.nome}
            </p>
            <p className="truncate text-xs text-neutral-500">{perfil}</p>
          </div>

          <button
            className={iconButton}
            onClick={logout}
            aria-label="Sair"
            title="Sair"
            onMouseEnter={(event) => mostrarTooltip('Sair', event.currentTarget)}
            onMouseLeave={esconderTooltip}
          >
            <LogOut size={17} />
          </button>
        </div>
      </aside>

      {tooltip ? (
        <div
          role="tooltip"
          className="pointer-events-none fixed left-[5.25rem] z-[60] -translate-y-1/2 rounded-md border border-line bg-surface px-2.5 py-1.5 text-xs font-medium text-white shadow-lg"
          style={{ top: tooltip.top }}
        >
          <span className="absolute -left-1 top-1/2 size-2 -translate-y-1/2 rotate-45 border-b border-l border-line bg-surface" />
          <span className="relative">{tooltip.label}</span>
        </div>
      ) : null}
    </>
  )
}