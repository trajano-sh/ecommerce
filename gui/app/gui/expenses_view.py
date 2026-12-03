from tkinter import messagebox, ttk
from typing import Callable

from app.api import client
from app.config import CATEGORIES
from app.gui.expense_form import ExpenseForm
from app.gui.formatting import format_date, format_money
from app.gui.tasks import run_in_background

COLUMNS = {
    "id": ("ID", 60),
    "descricao": ("Descricao", 280),
    "categoria": ("Categoria", 140),
    "valor": ("Valor", 100),
    "dataGasto": ("Data", 110),
}


class ExpensesView(ttk.Frame):
    def __init__(self, parent, on_error: Callable, on_changed: Callable) -> None:
        super().__init__(parent, padding=10)
        self.on_error = on_error
        self.on_changed = on_changed
        self.expenses: dict[str, dict] = {}
        self.request_id = 0
        self.page = 0
        self.total_pages = 1

        actions = ttk.Frame(self)
        actions.pack(side="top", fill="x", pady=(0, 8))
        ttk.Button(actions, text="Nova despesa", command=self.create).pack(side="left")
        ttk.Button(actions, text="Editar", command=self.edit).pack(side="left", padx=8)
        ttk.Button(actions, text="Excluir", command=self.delete).pack(side="left")

        bar = ttk.Frame(self)
        bar.pack(side="bottom", fill="x", pady=(8, 0))
        self.previous = ttk.Button(bar, text="Anterior", command=lambda: self.load(self.page - 1))
        self.previous.pack(side="left")
        self.status = ttk.Label(bar)
        self.status.pack(side="left", padx=10)
        self.next = ttk.Button(bar, text="Proxima", command=lambda: self.load(self.page + 1))
        self.next.pack(side="left")
        self.refresh = ttk.Button(bar, text="Atualizar", command=self.on_changed)
        self.refresh.pack(side="right")

        self.table = ttk.Treeview(self, columns=list(COLUMNS), show="headings", selectmode="browse")
        for key, (title, width) in COLUMNS.items():
            self.table.heading(key, text=title)
            self.table.column(key, width=width)
        scroll = ttk.Scrollbar(self, orient="vertical", command=self.table.yview)
        self.table.configure(yscrollcommand=scroll.set)
        scroll.pack(side="right", fill="y")
        self.table.pack(side="left", fill="both", expand=True)

        self.table.bind("<Double-1>", self._double_click)
        self.load(0)

    def reload(self) -> None:
        self.load(self.page)

    def load(self, page: int) -> None:
        for button in (self.previous, self.next, self.refresh):
            button.config(state="disabled")
        self.status.config(text="Carregando...")
        self.request_id += 1
        current = self.request_id

        def success(result) -> None:
            if current == self.request_id:  # ignora respostas antigas
                self._show(page, *result)

        def failure(error) -> None:
            if current == self.request_id:
                self._failed(error)

        run_in_background(self, lambda: client.get_expenses(page), success, failure)

    def _show(self, page: int, expenses: list[dict], total_pages: int) -> None:
        # a pagina deixou de existir (ex.: excluiu o ultimo item dela)
        if not expenses and page > 0:
            self.load(page - 1)
            return
        self.page, self.total_pages = page, total_pages
        self.table.delete(*self.table.get_children())
        self.expenses = {}
        for expense in expenses:
            values = [expense.get("id"), expense.get("descricao"), CATEGORIES.get(expense.get("categoria"), expense.get("categoria")),
                      format_money(expense.get("valor")), format_date(expense.get("dataGasto"))]
            self.expenses[self.table.insert("", "end", values=values)] = expense
        self._update_bar()

    def _failed(self, error: Exception) -> None:
        self._update_bar()
        self.on_error(error)

    def _update_bar(self) -> None:
        self.status.config(text=f"Pagina {self.page + 1} de {self.total_pages}")
        self.previous.config(state="normal" if self.page > 0 else "disabled")
        self.next.config(state="normal" if self.page + 1 < self.total_pages else "disabled")
        self.refresh.config(state="normal")

    def _selected(self) -> dict | None:
        selection = self.table.selection()
        if not selection:
            messagebox.showinfo("Despesas", "Selecione uma despesa", parent=self)
            return None
        return self.expenses[selection[0]]

    def _double_click(self, event) -> None:
        if self.table.identify_row(event.y):
            self.edit()

    def create(self) -> None:
        ExpenseForm(self, on_saved=self.on_changed, on_error=self.on_error)

    def edit(self) -> None:
        expense = self._selected()
        if expense:
            ExpenseForm(self, on_saved=self.on_changed, on_error=self.on_error, expense=expense)

    def delete(self) -> None:
        expense = self._selected()
        if not expense:
            return
        question = f"Excluir a despesa '{expense.get('descricao')}'?"
        if messagebox.askyesno("Excluir", question, parent=self):
            run_in_background(self, lambda: client.delete_expense(expense["id"]),
                              lambda _: self.on_changed(), self.on_error)
