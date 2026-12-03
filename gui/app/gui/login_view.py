from tkinter import messagebox, ttk
from typing import Callable

from app.api import client
from app.gui.tasks import run_in_background


class LoginView(ttk.Frame):
    def __init__(self, parent, on_success: Callable) -> None:
        super().__init__(parent)
        self.on_success = on_success

        form = ttk.Frame(self)
        form.place(relx=0.5, rely=0.45, anchor="center")

        ttk.Label(form, text="Email").grid(row=0, column=0, sticky="w")
        self.email = ttk.Entry(form, width=35)
        self.email.grid(row=1, column=0, pady=(2, 10))

        ttk.Label(form, text="Senha").grid(row=2, column=0, sticky="w")
        self.password = ttk.Entry(form, width=35, show="*")
        self.password.grid(row=3, column=0, pady=(2, 14))

        self.button = ttk.Button(form, text="Entrar", command=self.submit)
        self.button.grid(row=4, column=0, sticky="ew")

        self.email.bind("<Return>", lambda _: self.submit())
        self.password.bind("<Return>", lambda _: self.submit())
        self.email.focus()

    def submit(self) -> None:
        if str(self.button["state"]) == "disabled":
            return
        email, password = self.email.get().strip(), self.password.get()
        if not email or not password:
            messagebox.showwarning("Login", "Preencha email e senha")
            return
        self.button.config(state="disabled", text="Entrando...")
        run_in_background(self, lambda: client.login(email, password), self._done, self._failed)

    def _done(self, success: bool) -> None:
        if success:
            self.on_success()
            return
        self._reset()
        messagebox.showerror("Login", "Email ou senha invalidos")

    def _failed(self, error: Exception) -> None:
        self._reset()
        messagebox.showerror("Erro", str(error))

    def _reset(self) -> None:
        self.button.config(state="normal", text="Entrar")
