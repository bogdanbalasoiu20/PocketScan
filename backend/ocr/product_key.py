import re
import unicodedata

_UNITS_RE = re.compile(r"\b\d+(?:[.,]\d+)?\s*(ml|l|g|kg|gr|mg|cl|dl)\b", re.IGNORECASE)
_PCS_RE = re.compile(r"\b(buc|buc\.|pet|st|st\.|x)\b", re.IGNORECASE)

def normalize_product_key(name: str) -> str:
    s = (name or "").strip().lower()
    if not s:
        return ""

    # diacritice off
    s = unicodedata.normalize("NFKD", s)
    s = "".join(ch for ch in s if not unicodedata.combining(ch))

    # fix frecvent OCR: "750mi" -> "750ml"
    s = re.sub(r"(\d)\s*mi\b", r"\1 ml", s)

    # elimină cantități + unități: 750ml, 0.5l, 500 g etc.
    s = _UNITS_RE.sub(" ", s)

    # elimină markeri comerciali: buc/pet/st
    s = _PCS_RE.sub(" ", s)

    # păstrează doar litere/cifre/spații
    s = re.sub(r"[^a-z0-9\s]", " ", s)
    s = re.sub(r"\s+", " ", s).strip()

    return s
