from pathlib import Path

BASE_URL = "http://localhost:8080/api/v1"
TOKEN_FILE = Path(__file__).resolve().parent.parent / "token.key"
TIMEOUT = 10

CATEGORIES: dict[str, str] = {"EMBALAGEM": "Embalagem", "MARKENTING_ADS": "Marketing e Ads", "IMPOSTOS": "Impostos",
    "OPERACIONAL": "Operacional", "OUTROS": "Outros", "MERCADORIA": "Mercadoria", }
