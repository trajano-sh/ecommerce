import tkinter as tk
from datetime import date
from tkinter import messagebox, ttk
from typing import Callable

from app.api import client
from app.auth.token_store import read_token
from app.config import CATEGORIES
from app.gui.formatting import format_date, parse_date, parse_money
from app.gui.tasks import run_in_background


class ExpenseForm(tk.Toplevel):
    """Dialogo de cadastro; com 'expense' preenchido, funciona como edicao."""

    def __init__(self, parent, on_saved: Callable, on_error: Callable, expense: dict | None = None) -> None:
        super().__init__(parent)
        self.on_saved = on_saved
        self.on_error = on_error
        self.expense = expense
        self.saving = False
        self.title("Editar despesa" if expense else "Nova despesa")
        self.resizable(False, False)
        self.transient(parent.winfo_toplevel())

        form = ttk.Frame(self, padding=16)
        form.pack(fill="both", expand=True)

        self.description = ttk.Entry(form, width=45)
        self.category = ttk.Combobox(form, values=list(CATEGORIES.values()), width=43,
                                     state="readonly")
        self.value = ttk.Entry(form, width=45)
        self.date = ttk.Entry(form, width=45)

        fields = (("Descricao", self.description), ("Categoria", self.category),
                  ("Valor (R$)", self.value), ("Data (dd/mm/aaaa)", self.date))
        for i, (title, widget) in enumerate(fields):
            ttk.Label(form, text=title).grid(row=i * 2, column=0, sticky="w")
            widget.grid(row=i * 2 + 1, column=0, pady=(2, 10))

        if expense:
            self.description.insert(0, expense["descricao"])
            self.category.set(CATEGORIES.get(expense["categoria"], ""))
            self.value.insert(0, str(expense["valor"]).replace(".", ","))
            self.date.insert(0, format_date(expense["dataGasto"]))
        else:
            self.date.insert(0, date.today().strftime("%d/%m/%Y"))

        self.button = ttk.Button(form, text="Salvar", command=self.save)
        self.button.grid(row=len(fields) * 2, column=0, sticky="ew")

        self.bind("<Return>", lambda _: self.save())
        self.bind("<Escape>", lambda _: self.close())
        self.protocol("WM_DELETE_WINDOW", self.close)
        self.description.focus()
        self.wait_visibility()
        self.grab_set()

    def close(self) -> None:
        if not self.saving:
            self.destroy()

    def _read(self) -> dict:
        description = self.description.get().strip()
        label = self.category.get()
        category = next((name for name, text in CATEGORIES.items() if text == label), None)
        if not description:
            raise ValueError("a descricao e obrigatoria")
        if len(description) > 150:
            raise ValueError("a descricao deve ter no maximo 150 caracteres")
        if not category:
            raise ValueError("a categoria e obrigatoria")
        expense_date = parse_date(self.date.get())
        if expense_date > date.today().isoformat():
            raise ValueError("a data nao pode ser no futuro")
        return {"descricao": description, "categoria": category,
                "valor": parse_money(self.value.get()), "dataGasto": expense_date}

    def save(self) -> None:
        if self.saving:
            return
        try:
            data = self._read()
        except ValueError as error:
            messagebox.showwarning("Dados invalidos", str(error), parent=self)
            return
        self.saving = True
        self.button.config(state="disabled", text="Salvando...")
        if self.expense:
            work = lambda: client.update_expense(self.expense["id"], data)
        else:
            work = lambda: client.create_expense(data)
        run_in_background(self, work, self._saved, self._failed)

    def _saved(self, _) -> None:
        self.destroy()
        self.on_saved()

    def _failed(self, error: Exception) -> None:
        self.saving = False
        if not read_token():
            self.destroy()
            self.on_error(error)
            return
        self.button.config(state="normal", text="Salvar")
        messagebox.showerror("Erro", str(error), parent=self)
