from tkinter import ttk
from typing import Callable

from app.api import client
from app.gui.formatting import format_money
from app.gui.tasks import run_in_background

FIELDS = {"sum": "Total", "avg": "Media", "min": "Menor", "max": "Maior"}


class StatisticsView(ttk.Frame):
    def __init__(self, parent, on_error: Callable) -> None:
        super().__init__(parent, padding=10)
        self.on_error = on_error
        self.request_id = 0
        self.columnconfigure((0, 1), weight=1, uniform="cards")
        self.labels = {}
        for i, (key, title) in enumerate(FIELDS.items()):
            card = ttk.LabelFrame(self, text=title, padding=20)
            card.grid(row=i // 2, column=i % 2, sticky="nsew", padx=5, pady=5)
            self.labels[key] = ttk.Label(card, text="...", font=("TkDefaultFont", 18))
            self.labels[key].pack()
        self.reload()

    def reload(self) -> None:
        self.request_id += 1
        current = self.request_id

        def success(data) -> None:
            if current == self.request_id:
                for key, label in self.labels.items():
                    label.config(text=format_money(data.get(key)))

        def failure(error) -> None:
            if current == self.request_id:
                self.on_error(error)

        run_in_background(self, client.get_statistics, success, failure)
