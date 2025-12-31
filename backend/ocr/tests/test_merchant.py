from backend.ocr.merchant_extractor import extract_merchant

lines = [
    "SC MEGA IMAGE SRL",
    "Str. Libertatii 12",
    "CUI RO123456",
    "PAINE ALBA",
    "2.50"
]

print("Merchant:", extract_merchant(lines))
