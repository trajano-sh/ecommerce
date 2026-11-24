interface ComingSoonPageProps {
  title: string
}

export default function ComingSoonPage({ title }: ComingSoonPageProps) {
  return (
    <div className="mx-auto max-w-6xl px-6 py-10">
      <h1 className="text-3xl font-bold tracking-tight text-white">{title}</h1>
      <div className="mt-8 rounded-2xl border border-dashed border-line bg-surface p-16 text-center">
        <p className="text-lg font-medium text-ink">Em construção</p>
        <p className="mt-1 text-sm text-ink-muted">Esta tela será a próxima a ser montada.</p>
      </div>
    </div>
  )
}