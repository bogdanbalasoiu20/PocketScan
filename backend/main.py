from fastapi import FastAPI, UploadFile, File, Depends
from paddleocr import PaddleOCR
from pydantic import BaseModel
from typing import List, Optional
from sqlalchemy.orm import Session
from sqlalchemy import text
from sqlalchemy.orm import Session
from sqlalchemy import text
from ocr.product_key import normalize_product_key
from db import get_db


from db import get_db
from ocr.product_key import normalize_product_key


from ocr.receipt_parser import parse_receipt_text
from ocr.category_model import (
    add_categories_to_parsed_receipt,
    get_available_categories,
)

app = FastAPI()

ocr = PaddleOCR(use_angle_cls=True, lang='en')


# ----- MODELE PENTRU FEEDBACK DE LA USER -----

class ItemCategoryFeedback(BaseModel):
    product_name: str          # numele produsului (exact cum îl vede userul)
    chosen_category: str       # id-ul categoriei alese de user (ex: "alcool")
    ocr_category: Optional[str] = None   # categoria propusă de AI (opțional)
    confidence: Optional[float] = None   # scorul AI (opțional)


class FeedbackPayload(BaseModel):
    items: List[ItemCategoryFeedback]


# ----- ENDPOINT EXISTENT: OCR + PARSARE + CATEGORII -----

@app.post("/ocr/receipt")
async def ocr_receipt(file: UploadFile = File(...), db: Session = Depends(get_db)):
    content = await file.read()

    # Run OCR
    result = ocr.ocr(content, cls=True)

    # Extract raw text lines
    lines = []
    for block in result:
        for line in block:
            lines.append(line[1][0])

    parsed = parse_receipt_text(lines)
    parsed = add_categories_to_parsed_receipt(parsed, db=db)
    return parsed


# ----- ENDPOINT NOU: LISTA DE CATEGORII PENTRU FRONTEND -----

@app.get("/categories")
async def list_categories():
    """
    Returnează lista de categorii disponibile pentru UI.

    Format:
    {
      "categories": [
        {"id": "alcool", "label": "Alcool"},
        {"id": "snacks", "label": "Snacks"},
        ...
      ]
    }
    """
    mapping = get_available_categories()
    return {
        "categories": [
            {"id": cid, "label": label}
            for cid, label in mapping.items()
        ]
    }


# ----- ENDPOINT NOU: FEEDBACK DE LA USER (CORECTĂRI DE CATEGORII) -----

@app.post("/categories/feedback")
async def submit_category_feedback(payload: FeedbackPayload, db: Session = Depends(get_db)):
    stmt = text("""
        insert into product_category_overrides (product_key, chosen_category, confirmations, updated_at)
        values (:key, :cat, 1, now())
        on conflict (product_key)
        do update set
            chosen_category = excluded.chosen_category,
            confirmations = product_category_overrides.confirmations + 1,
            updated_at = now()
    """)

    saved = 0
    for item in payload.items:
        key = normalize_product_key(item.product_name)
        if not key:
            continue

        db.execute(stmt, {"key": key, "cat": item.chosen_category})
        saved += 1

        print(f"[FEEDBACK->DB] key='{key}' chosen_category='{item.chosen_category}'")

    db.commit()
    return {"status": "ok", "saved": saved}


@app.get("/debug/override")
def debug_override(name: str, db: Session = Depends(get_db)):
    key = normalize_product_key(name)
    row = db.execute(
        text("""
            select chosen_category, confirmations
            from product_category_overrides
            where product_key = :k
        """),
        {"k": key},
    ).fetchone()

    return {
        "name": name,
        "product_key": key,
        "override": dict(row._mapping) if row else None
    }
