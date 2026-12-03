from tkinter import messagebox, ttk
from typing import Callable

from app.api import client
from app.gui.formatting import format_date, format_money, format_percent, parse_date
from app.gui.tasks import run_in_background

FIELDS = (
    ("investido", "Investido", format_money),
    ("percentualGasto", "Percentual gasto", format_percent),
    ("quantidadeLancamentos", "Lancamentos", str),
    ("mediaPorLancamento", "Media por lancamento", format_money),
    ("maiorDespesa", "Maior despesa", format_money),
    ("ultimoLancamento", "Ultimo lancamento", format_date),
)


class PartnersView(ttk.Frame):
    def __init__(self, parent, on_error: Callable) -> None:
        super().__init__(parent, padding=10)
        self.on_error = on_error
        self.request_id = 0

        filters = ttk.Frame(self)
        filters.pack(side="top", fill="x")
        ttk.Label(filters, text="Inicio").pack(side="left")
        self.start = ttk.Entry(filters, width=12)
        self.start.pack(side="left", padx=(4, 12))
        ttk.Label(filters, text="Fim").pack(side="left")
        self.end = ttk.Entry(filters, width=12)
        self.end.pack(side="left", padx=(4, 12))
        ttk.Button(filters, text="Filtrar", command=self.reload).pack(side="left")
        ttk.Button(filters, text="Limpar", command=self.clear_filter).pack(side="left", padx=8)

        self.summary = ttk.Label(self, wraplength=820)
        self.summary.pack(side="bottom", fill="x", pady=(8, 0))

        self.cards = ttk.Frame(self)
        self.cards.pack(fill="both", expand=True, pady=(8, 0))
        self.cards.columnconfigure((0, 1), weight=1, uniform="cards")
        self.reload()

    def clear_filter(self) -> None:
        self.start.delete(0, "end")
        self.end.delete(0, "end")
        self.reload()

    def reload(self) -> None:
        try:
            start = parse_date(self.start.get()) if self.start.get().strip() else None
            end = parse_date(self.end.get()) if self.end.get().strip() else None
        except ValueError as error:
            messagebox.showwarning("Filtro", str(error), parent=self)
            return
        if start and end and start > end:
            messagebox.showwarning("Filtro", "o inicio deve ser antes do fim", parent=self)
            return
        self.request_id += 1
        current = self.request_id
        self.summary.config(text="Carregando...")

        def success(report) -> None:
            if current == self.request_id:
                self._show(report)

        def failure(error) -> None:
            if current == self.request_id:
                self.summary.config(text="Falha ao carregar")
                self.on_error(error)

        run_in_background(self, lambda: client.get_partner_report(start, end), success, failure)

    def _show(self, report: dict) -> None:
        for child in self.cards.winfo_children():
            child.destroy()
        for i, partner in enumerate(report.get("socios") or []):
            card = ttk.LabelFrame(self.cards, text=partner.get("socio", ""), padding=10)
            card.grid(row=i // 2, column=i % 2, sticky="nsew", padx=5, pady=5)
            card.columnconfigure(1, weight=1)
            rows = [(title, "-" if partner.get(key) is None else fmt(partner[key]))
                    for key, title, fmt in FIELDS]
            settlement = partner.get("acerto") or {}
            rows += [("Cota igualitaria", format_money(settlement.get("cotaIgualitaria"))),
                     ("Diferenca", format_money(settlement.get("diferenca"))),
                     ("Situacao", settlement.get("situacao") or "-")]
            for row, (title, text) in enumerate(rows):
                ttk.Label(card, text=f"{title}:").grid(row=row, column=0, sticky="nw")
                ttk.Label(card, text=text, wraplength=220).grid(row=row, column=1, sticky="w", padx=(8, 0))
        summary = report.get("resumo") or {}
        self.summary.config(text=(
            f"Total investido: {format_money(summary.get('totalInvestido'))}   |   "
            f"Socios: {summary.get('quantidadeSocios', '-')}   |   "
            f"Lancamentos: {summary.get('totalLancamentos', '-')}\n"
            f"Media por socio: {format_money(summary.get('mediaPorSocio'))}   |   "
            f"Media por lancamento: {format_money(summary.get('mediaGeralLancamento'))}"))
