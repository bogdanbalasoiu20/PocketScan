import re
from typing import List

PRICE_REGEX = re.compile(r"\d+[.,]\d+")

MERCHANT_BLACKLIST = {
    "bon", "fiscal", "total", "subtotal", "tva",
    "casa", "nr", "data", "ora", "lei", "ron",
    "multumim", "client", "factura", "cui", "cif"
}

LEGAL_KEYWORDS = [
    "SRL", "S.R.L", "SA", "S.A", "S.A.","ROMANIA"
]

KNOWN_MERCHANTS = [
    "LIDL", "KAUFLAND", "CARREFOUR",
    "MEGA IMAGE", "PROFI", "AUCHAN", "PENNY",
    "DECHATLON", "DM", "OMV", "ROMPETROL"
]


def score_merchant_line(line: str) -> int:
    clean = line.strip()
    lower = clean.lower()

    if len(clean) < 3:
        return 0

    if any(k in lower for k in MERCHANT_BLACKLIST):
        return 0

    # prea multe cifre → nu e merchant
    if sum(c.isdigit() for c in clean) > 2:
        return 0

    score = 0

    # majuscule predominant
    letters = [c for c in clean if c.isalpha()]
    if letters:
        upper_ratio = sum(c.isupper() for c in letters) / len(letters)
        if upper_ratio > 0.6:
            score += 2

    # SRL / SA / ROMANIA → boost
    for kw in LEGAL_KEYWORDS:
        if kw in clean.upper():
            score += 3

    # magazin cunoscut → boost
    for known in KNOWN_MERCHANTS:
        if known in clean.upper():
            score += 3

    # seamănă cu preț → penalizare
    if PRICE_REGEX.search(clean):
        score -= 2

    return score


def extract_merchant(lines: List[str]) -> str | None:
    candidates = []

    for line in lines[:7]:  # header only
        score = score_merchant_line(line)
        if score > 0:
            candidates.append((score, line.strip()))

    if not candidates:
        return None

    candidates.sort(reverse=True)
    return candidates[0][1]
