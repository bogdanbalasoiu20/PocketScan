import re
from typing import List, Dict, Any
from ocr.merchant_extractor import extract_merchant


EXCLUDED_KEYWORDS = [
    "tva", "cash", "rest", "bon", "fiscal",
    "casa", "card", "lei", "ron", "achitat", "plata", "cod", "oras",
    "client", "nume", "factura", "cui", "cif", "pos", "z:", "data",
    "nr.amef", "c.i.f", "id", "bf:", "bf.", "ejtrz", "cod identificare fiscala",
    "casier", "numar tranzactie", "valoare", "alte taxe", "c.u.i","srl","s.r.l.","s.r.l",
    "timbru verde","tvainclus","tva inclus","tva.inclus","tva.inclus",
    "multumim","va multumim","o zi buna","o zi buna!","va mai asteptam","discount",
    "reducere","redus","promo","promotie","oferta","lel","s.a." ,"romania","s.a",

    "bloc", "parter", "scara", "etaj", "str.","b-dul","bulevardul","aleea","nr.",
    "municipiul","orasul","judetul","sector","judet","mun","mun.","cladire","cladirea","sat",
    "comuna","localitatea","dn"
]

PRICE_REGEX = re.compile(r"\d+[.,]\d+")
STRUCTURED_LINE_REGEX = re.compile(
    r"(\d+)\s*(BUC|BUC\.|X)?\s*(?:X)?\s*([0-9.,]+)\s*=\s*([0-9.,]+)",
    re.IGNORECASE
)


def extract_numbers(line: str):
    nums = PRICE_REGEX.findall(line)
    return [float(n.replace(",", ".")) for n in nums]


def is_product_name(line: str):
    line_low = line.lower()
    if "buc" in line_low:      # ← sa nu detecteze "BUC" ca nume produs
        return False
    if any(k in line_low for k in EXCLUDED_KEYWORDS):
        return False

    letters = sum(c.isalpha() for c in line)
    digits = sum(c.isdigit() for c in line)
    return letters >= 3 and letters > digits


def parse_receipt_text(lines: List[str]) -> Dict[str, Any]:
    items = []
    pending_price = None
    prev_name = None
    stop_products = False
    
    merchant = extract_merchant(lines[:15])

    # data de pe bon
    date = None
    for line in lines:
        m = re.search(r"\d{2}[-/.]\d{2}[-/.]\d{2,4}", line)
        if m:
            date = m.group()
            break

    for i, line in enumerate(lines):
        clean = line.strip()
        lower = clean.lower()
        
        # ne oprim la total/subtotal
        if lower.startswith("total") or lower.startswith("subtotal"):
            stop_products = True
            break

        if stop_products:
            break

        # excluderi
        if any(k in lower for k in EXCLUDED_KEYWORDS):
            continue

        #regula speciala pentru BUC/X
        if re.search(r"\bbuc\b|\bbuc\.|\bbucx\b|\bbuc\s*x\b", lower):
            nums = extract_numbers(clean)
            if len(nums) == 1:
                pending_price = nums[0]
                continue

        #linie structurata: cantitate, pret unitar, pret total
        m = STRUCTURED_LINE_REGEX.search(clean)
        if m:
            qty = int(m.group(1))
            unit = float(m.group(3).replace(",", "."))
            tot = float(m.group(4).replace(",", "."))
            name = prev_name if prev_name else f"Produs {i}"
            items.append({
                "name": name,
                "qty": qty,
                "unit_price": unit,
                "total_price": tot
            })
            prev_name = None
            pending_price = None
            continue

        # extragem numerele din linie
        nums = extract_numbers(clean)

        #nume produs
        if is_product_name(clean):
            prev_name = clean

            if pending_price is not None:
                items.append({
                    "name": prev_name,
                    "qty": 1,
                    "unit_price": pending_price,
                    "total_price": pending_price
                })
                pending_price = None
                prev_name = None
            continue

        # situatia cand pretul e dupa numele produsului
        if len(nums) == 1 and prev_name:
            price = nums[0]
            items.append({
                "name": prev_name,
                "qty": 1,
                "unit_price": price,
                "total_price": price
            })
            prev_name = None
            continue

        # situatie cand pretul e inaintele numelui produsului
        if len(nums) == 1 and not prev_name:
            pending_price = nums[0]
            continue

    return {
        "items": items,
        "date": date,
        "raw_lines": lines,
        "merchant": merchant
    }
