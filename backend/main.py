from fastapi import FastAPI, UploadFile, File
from paddleocr import PaddleOCR
from pydantic import BaseModel
from typing import List, Optional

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
async def ocr_receipt(file: UploadFile = File(...)):
    content = await file.read()

    # Run OCR
    result = ocr.ocr(content, cls=True)

    # Extract raw text lines
    lines = []
    for block in result:
        for line in block:
            lines.append(line[1][0])

    parsed = parse_receipt_text(lines)
    parsed = add_categories_to_parsed_receipt(parsed)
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
async def submit_category_feedback(payload: FeedbackPayload):
    """
    Endpoint prin care frontend-ul trimite corecțiile userului.
    Momentan doar logăm; ulterior vom salva în PostgreSQL.
    """
    for item in payload.items:
        print(
            f"[FEEDBACK] product='{item.product_name}' "
            f"chosen_category='{item.chosen_category}' "
            f"ocr_category='{item.ocr_category}' "
            f"confidence={item.confidence}"
        )

    # TODO: aici, în viitor, salvăm în baza de date
    return {"status": "ok", "items_received": len(payload.items)}
