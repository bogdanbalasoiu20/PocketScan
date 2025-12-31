from ocr.receipt_parser import parse_receipt_text

RAW_LINES = [
    "Carrefour<",
    "CARREFOUR ROMANIA S.A.",
    "DN21NR21.SAT VARSATURA",
    "JUDETUL BRAILA",
    "COD IDENTIFICARE FISCALA:R011588780",
    "Lei",
    "27.000BLCX0.50",
    "GARANTIE STICLA",
    "13.50D",
    "2.000BuCX0.50",
    "GARANTIE PET",
    "1.00D",
    "1.000BuCx26.49",
    "CAB SAUV ROZE O.75",
    "26.49A",
    "2.000BuCX 28.90",
    "VIN SABR.ROSESC 075",
    "57.80 A",
    "1000BuCX239",
    "BOTA AFUMATA 17G COS",
    "2.39B",
    "1.000BUCx6.99",
    "ROSII CHERRY LUNGI 2",
    "6.99B",
    "1,000BUCX7.72",
    "SACOSA REUTIL IZABILA",
    "7.72 A",
    "Valoare timbru verde :3.76"
]

result = parse_receipt_text(RAW_LINES)

print("MERCHANT:", result["merchant"])
print("DATE:", result["date"])
print("ITEMS:")
for item in result["items"]:
    print(item)
