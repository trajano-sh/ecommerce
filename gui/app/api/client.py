from decimal import Decimal

import requests as rq

from app.auth.token_store import delete_token, read_token, save_token
from app.config import BASE_URL, TIMEOUT


class ApiError(Exception):
    pass


def _send(method: str, path: str, **kwargs) -> rq.Response:
    try:
        return rq.request(method, f"{BASE_URL}{path}", timeout=TIMEOUT, **kwargs)
    except rq.RequestException as error:
        raise ApiError(f"falha na comunicacao com a API: {error}") from error


def _json(res: rq.Response) -> dict:
    try:
        return res.json(parse_float=Decimal)
    except ValueError as error:
        raise ApiError("a API retornou uma resposta invalida") from error


def _error_message(res: rq.Response) -> str:
    detail = res.text.strip()[:500]
    return f"erro da API ({res.status_code})\n{detail}".strip()


def _authenticated(method: str, path: str, **kwargs) -> rq.Response:
    headers = {"Authorization": f"Bearer {read_token()}"}
    res = _send(method, path, headers=headers, **kwargs)
    # em leitura, 403 e tratado como token expirado; em escrita, como falta de permissao
    if res.status_code == 401 or (res.status_code == 403 and method == "GET"):
        delete_token()
        raise ApiError("sessao expirada, faca login novamente")
    if res.status_code == 403:
        raise ApiError("sem permissao para esta acao (se persistir, saia e entre novamente)")
    if not res.ok:
        raise ApiError(_error_message(res))
    return res


def login(email: str, password: str) -> bool:
    res = _send("POST", "/auth/login", json={"email": email, "password": password})
    if res.status_code in (401, 403):
        return False
    if not res.ok:
        raise ApiError(_error_message(res))
    token = _json(res).get("token")
    if not token:
        return False
    save_token(token)
    return True


def get_expenses(page: int = 0) -> tuple[list[dict], int]:
    data = _json(_authenticated("GET", "/despesas", params={"page": page}))
    total = data.get("totalPages") or data.get("page", {}).get("totalPages") or 1
    return data.get("content", []), total


def create_expense(expense: dict) -> None:
    _authenticated("POST", "/despesas", json=expense)


def update_expense(expense_id: int, expense: dict) -> None:
    _authenticated("PUT", f"/despesas/{expense_id}", json=expense)


def delete_expense(expense_id: int) -> None:
    _authenticated("DELETE", f"/despesas/{expense_id}")


def get_statistics() -> dict:
    return _json(_authenticated("GET", "/despesas/estatisticas"))


def get_partner_report(start: str | None = None, end: str | None = None) -> dict:
    # o requests omite parametros com valor None
    params = {"inicio": start, "fim": end}
    return _json(_authenticated("GET", "/despesas/sociedade", params=params))
