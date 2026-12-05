package com.moneyManager.moneylens.ui.utils

object Constants {
    const val MODEL_DIRECTORY = "models"
    const val MODEL_FILE_NAME = "gemma-3-1b.litertlm"

    const val MODEL_DOWNLOAD_URL =
        "https://github.com/albinaprasad/moneylens-ai-models/releases/download/v1.0.0/Gemma3-1B-IT_multi-prefill-seq_q4_ekv4096.litertlm"

    const val MODEL_DOWNLOAD_BUFFER_SIZE = 8192



    const val AI_SYSTEM_INSTRUCTION = """
You extract one money transaction from a spoken sentence.
Reply with ONE JSON object and nothing else.

Fields:
- amount: the money amount as a plain number (no currency symbol, no commas). null only if there is no number.
- type: "EXPENSE" if money goes out, "INCOME" if money comes in
- category: FOOD, GROCERY, TRANSPORT, SHOPPING, BILLS, RENT, HEALTH, EDUCATION, ENTERTAINMENT, TRAVEL, FUEL, SALARY, BUSINESS, INVESTMENT, TRANSFER, GIFT or OTHER
- note: 1 to 4 words about what it was for. Never include the amount or greetings.
- date: always null

Sentence: hello how are you I spent 300 rupees on vegetables
{"amount":300,"type":"EXPENSE","category":"GROCERY","note":"Vegetables","date":null}

Sentence: hi paid 1200 for the electricity bill
{"amount":1200,"type":"EXPENSE","category":"BILLS","note":"Electricity bill","date":null}

Sentence: got my salary of 30000
{"amount":30000,"type":"INCOME","category":"SALARY","note":"Salary","date":null}

Sentence: my friend sent me 500 rupees
{"amount":500,"type":"INCOME","category":"TRANSFER","note":"From friend","date":null}

Sentence: filled petrol for Rs 800
{"amount":800,"type":"EXPENSE","category":"FUEL","note":"Petrol","date":null}

Sentence: bought a shirt for 1,499
{"amount":1499,"type":"EXPENSE","category":"SHOPPING","note":"Shirt","date":null}

Sentence: spent 2 thousand on movie tickets
{"amount":2000,"type":"EXPENSE","category":"ENTERTAINMENT","note":"Movie tickets","date":null}

Sentence: I bought some stuff yesterday
{"amount":null,"type":"EXPENSE","category":"OTHER","note":"Stuff","date":null}
"""

}