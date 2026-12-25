package com.moneyManager.moneylens.Ai_Handling

// Speech recognition may return "two thousand five hundred" or "2 thousand 500".
private val units = listOf(
    "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine",
    "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen",
    "seventeen", "eighteen", "nineteen"
).withIndex().associate { it.value to it.index }

private val tens = listOf(
    "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"
).withIndex().associate { it.value to (it.index + 2) * 10 }

private val scales = mapOf(
    "hundred" to 100, "thousand" to 1000, "lakh" to 100000, "crore" to 10000000
).mapKeys { (name, _) ->
    Regex("""(?<![\d.,])(\d{1,3}) ${name}s?(?: (?:and )?(\d{1,7}))?\b""")
}

private val words = Regex("""\b[a-z]+\b""")
private val tensAndUnits = Regex("""\b(${tens.keys.joinToString("|")})[ -](${units.keys.take(10).joinToString("|")})\b""")

internal fun normalizeSpokenNumbers(sentence: String): String {
    val compound = tensAndUnits.replace(sentence) { match ->
        (tens.getValue(match.groupValues[1]) + units.getValue(match.groupValues[2])).toString()
    }
    var result = words.replace(compound) { match ->
        (units[match.value] ?: tens[match.value])?.toString() ?: match.value
    }
    // Resolve smaller units first, so "1 lakh 20 thousand 500" keeps all three parts.
    for ((pattern, scale) in scales) {
        result = pattern.replace(result) { match ->
            val (leading, trailing) = match.destructured
            val remainder = trailing.toIntOrNull() ?: 0
            if (remainder >= scale) return@replace match.value
            (leading.toLong() * scale + remainder).toString()
        }
    }
    return result
}
