# backend/ocr/category_model.py

from functools import lru_cache
from typing import Dict, Tuple, List
from sqlalchemy.orm import Session
from sqlalchemy import text
from ocr.product_key import normalize_product_key

from sentence_transformers import SentenceTransformer, util


# Exemple reprezentative pe categorii.
# Modelul compară numele produsului cu aceste exemple și alege
# categoria exemplei cu care seamănă cel mai mult.
CATEGORY_EXAMPLES: Dict[str, List[str]] = {
    "apa": [
        "apa plata",
        "apa minerala",
        "apa de izvor",
        "sticla apa",
    ],
    "bauturi_racoritoare": [
        "cola",
        "pepsi",
        "fanta",
        "sprite",
        "suc natural",
        "bautura racoritoare",
        "ice tea",
    ],
    "alcool": [
        "vin alb",
        "vin rosu",
        "vin demisec",
        "bere",
        "whisky",
        "vodka",
        "palinca",
        "sampanie",
    ],
    "dulciuri": [
        "ciocolata",
        "napolitane",
        "biscuiti dulci",
        "bomboane",
        "prajituri",
        "desert",
        "inghetata",
    ],
    "snacks": [
        "chips",
        "pufuleti",
        "sticks",
        "snack sarat",
        "galete de orez",
        "crackers",
        "sandwich cu sunca",
        "sandwich rece",
        "gustare calda",
        "luca traditional",
    ],
    "carne": [
        "carne de pui",
        "carne de porc",
        "carne de vita",
        "piept de pui",
        "salam",
        "carnati",
        "mezeluri",
    ],
    "lactate": [
        "lapte",
        "iaurt",
        "sana",
        "kefir",
        "branza",
        "cascaval",
        "telemea",
        "smantana",
        "unt",
    ],
    "legume_fructe": [
        "mere",
        "banane",
        "rosii",
        "castraveti",
        "cartofi",
        "ceapa",
        "ardei",
        "salata verde",
        "fructe",
        "legume",
    ],
    "panificatie": [
        "paine",
        "bagheta",
        "chifle",
        "covrigi",
        "cornuri",
        "foietaj",
    ],
    "sosuri_condimente": [
        "maioneza",
        "ketchup",
        "mustar",
        "sos de rosii",
        "sos barbeque",
        "condimente",
        "sare",
        "piper",
    ],
    "igiena_cosmetice": [
        "sapun",
        "sampon",
        "gel de dus",
        "pasta de dinti",
        "deodorant",
        "servetele umede",
    ],
    "curatenie": [
        "detergent rufe",
        "balsam rufe",
        "detergent vase",
        "solutie curatare",
        "solutie geamuri",
        "bureti de vase",
        "saci menajeri",
    ],
    "haine": [
        "tricou",
        "pantaloni",
        "cardigan",
        "bluza",
        "geaca",
        "rochie",
        "fusta",
        "hanorac",
        "camasa",
        "sosete",
    ],
    "alta": [
        "garantie ambalaj",
        "taxa pungi",
        "taxa transport",
        "alte produse diverse",
        "serviciu plata",
    ],
}


# Override-uri pentru texte foarte clare/critice.
OVERRIDE_EXACT: Dict[str, str] = {
    "garantie ambalaj": "alta",
    "garanție ambalaj": "alta",
    "vin alb sec 750ml": "alcool",
    "vin alb sec": "alcool",
}


# Sub acest scor considerăm că produsul are nevoie de confirmare de la user.
REVIEW_THRESHOLD = 0.55


@lru_cache(maxsize=1)
def get_model_and_example_embeddings() -> Tuple[SentenceTransformer, Dict[str, List[object]]]:
    """
    Încarcă modelul SentenceTransformer o singură dată și calculează
    embedding-urile pentru toate exemplele de categorie.
    """
    model = SentenceTransformer("sentence-transformers/paraphrase-multilingual-MiniLM-L12-v2")

    category_example_embeddings: Dict[str, List[object]] = {}

    for category, examples in CATEGORY_EXAMPLES.items():
        embeddings_for_category: List[object] = []
        for phrase in examples:
            emb = model.encode(phrase, convert_to_tensor=True)
            embeddings_for_category.append(emb)
        category_example_embeddings[category] = embeddings_for_category

    return model, category_example_embeddings


def categorize_name(name: str) -> Tuple[str, float]:
    """
    Primește numele unui produs și întoarce:
      - numele categoriei
      - scorul de similaritate (~0..1)

    Pași:
      1. verificăm dacă există un override exact;
      2. dacă nu, folosim embeddings + exemple;
      3. dacă scorul e prea mic, returnăm 'alta'.
    """
    model, category_example_embeddings = get_model_and_example_embeddings()

    text = (name or "").strip()
    if not text:
        return "alta", 0.0

    text_lower = text.lower()

    # 1. Override pentru texte foarte clare
    if text_lower in OVERRIDE_EXACT:
        return OVERRIDE_EXACT[text_lower], 1.0

    # 2. Clasificare pe baza embeddings + exemple
    item_embedding = model.encode(text, convert_to_tensor=True)

    best_category = "alta"
    best_score = -1.0

    for category, emb_list in category_example_embeddings.items():
        for example_emb in emb_list:
            score = util.cos_sim(item_embedding, example_emb).item()
            if score > best_score:
                best_score = score
                best_category = category

    # 3. Prag de siguranță pentru categorie
    if best_score < 0.30:
        return "alta", float(best_score)

    return best_category, float(best_score)


def get_available_categories() -> Dict[str, str]:
    """
    Întoarce {id: label_umană} pentru UI (dropdown în frontend).
    """
    mapping: Dict[str, str] = {}
    for key in CATEGORY_EXAMPLES.keys():
        label = key.replace("_", " ").capitalize()
        mapping[key] = label
    return mapping


def add_categories_to_parsed_receipt(parsed: dict, db: Session | None = None) -> dict:
    items = parsed.get("items") or []

    overrides = {}
    if db is not None and items:
        keys = []
        for item in items:
            name = str(item.get("name", "") or "")
            key = normalize_product_key(name)
            item["_product_key"] = key
            if key:
                keys.append(key)

        if keys:
            rows = db.execute(
                text("""
                    select product_key, chosen_category
                    from product_category_overrides
                    where product_key = any(:keys)
                """),
                {"keys": keys},
            ).fetchall()
            overrides = {r[0]: r[1] for r in rows}

    for item in items:
        name = str(item.get("name", "") or "")
        key = item.get("_product_key") if db is not None else normalize_product_key(name)

        if key and key in overrides:
            item["category"] = overrides[key]
            item["category_confidence"] = 1.0
            item["needs_review"] = False
            continue

        category, score = categorize_name(name)
        item["category"] = category
        item["category_confidence"] = score
        item["needs_review"] = bool(score < REVIEW_THRESHOLD)

    return parsed

