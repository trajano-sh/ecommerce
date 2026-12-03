from app.config import TOKEN_FILE


def read_token() -> str | None:
    if not TOKEN_FILE.exists():
        return None
    return TOKEN_FILE.read_text(encoding="utf-8").strip() or None


def save_token(token: str) -> None:
    TOKEN_FILE.write_text(token, encoding="utf-8")


def delete_token() -> None:
    TOKEN_FILE.unlink(missing_ok=True)
