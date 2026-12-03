import tkinter as tk
from tkinter import messagebox, ttk

from app.auth.token_store import delete_token, read_token
from app.gui.expenses_view import ExpensesView
from app.gui.login_view import LoginView
from app.gui.partners_view import PartnersView
from app.gui.statistics_view import StatisticsView


class App(tk.Tk):
    def __init__(self) -> None:
        super().__init__()
        self.title("Despesas")
        self.geometry("960x640")
        self.minsize(820, 560)
        style = ttk.Style(self)
        if "clam" in style.theme_names():
            style.theme_use("clam")
        self.content: ttk.Frame | None = None
        if read_token():
            self.show_main()
        else:
            self.show_login()

    def _replace(self, frame: ttk.Frame) -> None:
        if self.content:
            self.content.destroy()
        self.content = frame
        frame.pack(fill="both", expand=True)

    def show_login(self) -> None:
        self._replace(LoginView(self, on_success=self.show_main))

    def show_main(self) -> None:
        frame = ttk.Frame(self, padding=10)
        ttk.Button(frame, text="Sair", command=self.logout).pack(anchor="e")
        tabs = ttk.Notebook(frame)
        tabs.pack(fill="both", expand=True, pady=(8, 0))
        partners = PartnersView(tabs, on_error=self.handle_error)
        statistics = StatisticsView(tabs, on_error=self.handle_error)

        def refresh_all() -> None:
            expenses.reload()
            partners.reload()
            statistics.reload()

        expenses = ExpensesView(tabs, on_error=self.handle_error, on_changed=refresh_all)
        tabs.add(expenses, text="Despesas")
        tabs.add(partners, text="Sociedade")
        tabs.add(statistics, text="Estatisticas")
        self._replace(frame)

    def logout(self) -> None:
        delete_token()
        self.show_login()

    def handle_error(self, error: Exception) -> None:
        # as duas abas podem falhar juntas: apos voltar ao login, ignora a segunda
        if isinstance(self.content, LoginView):
            return
        expired = not read_token()
        if expired:
            self.show_login()
        messagebox.showerror("Erro", str(error), parent=self)
