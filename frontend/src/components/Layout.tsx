import { useState } from 'react'
import { Outlet } from 'react-router-dom'
import { Menu } from 'lucide-react'
import Sidebar from './Sidebar'

const STORAGE_KEY = 'sidebar-recolhida'

function lerRecolhida(): boolean {
  try {
    return localStorage.getItem(STORAGE_KEY) === '1'
  } catch {
    return false
  }
}

export default function Layout() {
  const [mobileOpen, setMobileOpen] = useState(false)
  const [recolhida, setRecolhida] = useState(lerRecolhida)

  function alternar() {
    setRecolhida((atual) => {
      const proximo = !atual
      try {
        localStorage.setItem(STORAGE_KEY, proximo ? '1' : '0')
      } catch {
        // sem localStorage, apenas não persiste
      }
      return proximo
    })
  }

  return (
    <div className="flex min-h-screen bg-bg">
      <Sidebar
        mobileOpen={mobileOpen}
        onClose={() => setMobileOpen(false)}
        recolhida={recolhida}
        onAlternar={alternar}
      />

      <div className="flex min-w-0 flex-1 flex-col">
        {/* Barra superior só em telas pequenas */}
        <header className="sticky top-0 z-30 flex h-14 items-center gap-3 border-b border-line bg-black/80 px-4 backdrop-blur lg:hidden">
          <button
            onClick={() => setMobileOpen(true)}
            aria-label="Abrir menu"
            className="flex size-8 items-center justify-center rounded-md text-neutral-300 transition hover:bg-surface-hover hover:text-white"
          >
            <Menu size={18} />
          </button>
          <span className="text-sm font-semibold tracking-tight text-white">Minha Loja</span>
        </header>

        <main className="flex-1">
          <Outlet />
        </main>
      </div>
    </div>
  )
}