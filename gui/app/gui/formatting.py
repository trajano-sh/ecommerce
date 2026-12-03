import re
from datetime import date, datetime
from decimal import Decimal, InvalidOperation


def format_money(value) -> str:
    if value is None:
        return "-"
    text = f"{Decimal(str(value)):,.2f}"
    return "R$ " + text.translate(str.maketrans(",.", ".,"))


def format_percent(value) -> str:
    if value is None:
        return "-"
    return f"{Decimal(str(value)):.2f}%".replace(".", ",")


def format_date(value: str | None) -> str:
    if not value:
        return "-"
    return date.fromisoformat(value).strftime("%d/%m/%Y")


def parse_date(text: str) -> str:
    """Converte dd/mm/aaaa para o formato ISO esperado pelo LocalDate."""
    try:
        return datetime.strptime(text.strip(), "%d/%m/%Y").date().isoformat()
    except ValueError:
        raise ValueError("data invalida, use dd/mm/aaaa") from None


def parse_money(text: str) -> str:
    """Aceita 1234,56 / 1.234,56 / 1234.56 e devolve 1234.56."""
    clean = text.replace("R$", "").strip()
    if "," in clean:
        clean = clean.replace(".", "").replace(",", ".")
    elif re.fullmatch(r"\d{1,3}(\.\d{3})+", clean):
        clean = clean.replace(".", "")
    try:
        value = Decimal(clean)
    except InvalidOperation:
        raise ValueError("valor invalido") from None
    if not value.is_finite() or value < Decimal("0.01"):
        raise ValueError("o valor deve ser maior que zero")
    return str(value)
