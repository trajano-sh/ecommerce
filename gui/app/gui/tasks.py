import threading
import tkinter as tk
from queue import Empty, Queue
from typing import Callable


def run_in_background(widget: tk.Misc, work: Callable, on_success: Callable, on_error: Callable) -> None:
    results: Queue = Queue()

    def worker() -> None:
        try:
            results.put((True, work()))
        except Exception as error:
            results.put((False, error))

    def check() -> None:
        if not widget.winfo_exists():
            return
        try:
            success, value = results.get_nowait()
        except Empty:
            widget.after(100, check)
            return
        (on_success if success else on_error)(value)

    threading.Thread(target=worker, daemon=True).start()
    widget.after(100, check)
