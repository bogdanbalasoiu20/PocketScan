from fastapi import FastAPI, UploadFile, File
from paddleocr import PaddleOCR
from ocr.receipt_parser import parse_receipt_text

app = FastAPI()

ocr = PaddleOCR(use_angle_cls=True, lang='en')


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

    return parsed
