package com.moneyManager.moneylens.Ai_Handling

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import java.time.LocalTime

internal fun transactionFields(response: String): JsonObject? {
    val start = response.indexOf('{')
    val end = response.lastIndexOf('}')
    if (start < 0 || end <= start) return null
    return try {
        Json.parseToJsonElement(response.substring(start, end + 1)) as? JsonObject
    } catch (_: IllegalArgumentException) {
        null
    }
}

internal fun JsonObject?.field(key: String): String? =
    (this?.get(key) as? JsonPrimitive)?.contentOrNull?.trim()
        ?.takeUnless { it.isBlank() || it.equals("null", true) }

private val money = Regex(
    """(?<![\w.,])(?:₹\s*|(?:rs\.?|inr)\s*)?(\d+(?:,\d+)*(?:\.\d+)?)(?:\s*(hundred|thousand|k|lakhs?|crores?))?(?:\s*(?:rupees?|rs|inr))?\b"""
)
private val groupedNumber = Regex("""(?:\d+|\d{1,3}(?:,\d{3})+|\d{1,2}(?:,\d{2})+,\d{3})(?:\.\d{1,2})?""")
private val clock = Regex("""\b(?:at\s+)?(\d{1,2})(?::(\d{2}))?\s*([ap])\.?m\b\.?|\b(?:at\s+)?(\d{1,2}):(\d{2})\b""")
private val day = Regex("""\b(day before yesterday|yesterday|today)\b""")
private val todayTypo = Regex("""\btodaye\b""")
private val account = Regex("""\b(?:(?:using|in|by|via|from|with)\s+)?(?:my\s+)?(cash|savings|bank)(?: account)?\b""")
private val numericDate = Regex("""\b\d{1,4}[-/]\d{1,2}[-/]\d{1,4}\b""")

private fun MatchResult.amount(): String? {
    val digits = groupValues[1]
    if (!groupedNumber.matches(digits)) return null
    val shift = when (groupValues[2]) {
        "hundred" -> 2
        "k", "thousand" -> 3
        "lakh", "lakhs" -> 5
        "crore", "crores" -> 7
        else -> 0
    }
    return digits.replace(",", "").toBigDecimal().movePointRight(shift).toPlainString()
}

private fun MatchResult.time(): LocalTime? {
    val (hour, minutes, suffix, hour24, minutes24) = destructured
    val h = if (suffix.isEmpty()) hour24.toInt() else {
        if (hour.toInt() !in 1..12) return null
        hour.toInt() % 12 + if (suffix == "p") 12 else 0
    }
    val m = (minutes + minutes24).toIntOrNull() ?: 0
    return if (h in 0..23 && m in 0..59) LocalTime.of(h, m) else null
}

// Only bypass inference when the entire remaining description is a known purpose.
private val purposes = mapOf(
    "FOOD" to Regex("breakfast|lunch|dinner|tea|coffee|food|snacks?|groceries|grocery(?: shopping)?|vegetables"),
    "TRANSPORT" to Regex("bus|taxi|cab|uber|auto|train|petrol|diesel|fuel"),
    "BILLS" to Regex("(?:electricity|water|phone|internet) bill|mobile recharge"),
    "RENT" to Regex("(?:house )?rent"),
    "HEALTH" to Regex("medicines?|doctor|hospital"),
    "ENTERTAINMENT" to Regex("movies?|movie tickets"),
    "SHOPPING" to Regex("shopping|clothes|shoes"),
    "SALARY" to Regex("salary|paycheck"),
    "OTHER" to Regex("income")
)
// "Bought" can be transcribed as "boat". Keep literal uses such as "boat ride" intact.
private val misheardPurchase = Regex("""^(?:i )?boat(?= (?:some )?grocer(?:y|ies)\b)""")
private val groceryPurchase = Regex("""^(?:some )?grocer(?:y|ies)\b""")
private val explicitIncome = Regex("""^income\b(?! tax\b)""")
private val expense = Regex("""^(?:i )?(?:spent|paid|bought|purchased)\b""")
private val income = Regex("""^(?:i )?(?:received|earned)\b""")
private val moneyVerb = Regex("""\b(?:spent|paid|earned|cost|salary of)$""")
private val incomingFunds = Regex("""\b(?:received|got)$""")
private val currency = Regex("""₹|rupees?|rs|inr""")
private val quantity = Regex("""\b(?:bought|ordered|purchased)\s*$""")
private val got = Regex("""^(?:i )?got\s+""")
private val dateCue = Regex(
    """\b(?:last|ago|tomorrow|monday|tuesday|wednesday|thursday|friday|saturday|sunday|""" +
        """january|february|march|april|may|june|july|august|september|october|november|december)\b"""
)
private val timeCue = Regex("""\b(?:at|noon|midnight|morning|afternoon|evening|night)\b""")
private val filler = Regex("""\b(?:on|for|of|my|the|as|a)\b""")
private val spaces = Regex("""\s+""")

private fun selectAmount(sentence: String, numbers: List<MatchResult>, suggested: String?): String? {
    val prices = numbers.filter { match ->
        val prefix = sentence.substring(0, match.range.first).trimEnd()
        val suffix = sentence.substring(match.range.last + 1).trimStart()
        currency.containsMatchIn(match.value) || moneyVerb.containsMatchIn(prefix) ||
            (incomingFunds.containsMatchIn(prefix) && (suffix.isEmpty() || suffix.startsWith("from ")))
    }
    if (prices.isNotEmpty()) return prices.singleOrNull()?.amount()
    val last = numbers.lastOrNull() ?: return null
    if (last.range.last == sentence.lastIndex &&
        sentence.substring(0, last.range.first).trimEnd().endsWith(" for")) return last.amount()

    // Accept a model suggestion only if it matches a spoken number other than a purchase count.
    val expected = suggested?.let { money.matchEntire(it.lowercase())?.amount()?.toBigDecimal() }
        ?: return null
    return numbers.filterNot { quantity.containsMatchIn(sentence.substring(0, it.range.first)) }
        .mapNotNull { it.amount() }
        .singleOrNull { it.toBigDecimal().compareTo(expected) == 0 }
}

internal suspend fun extractTransaction(text: String, infer: suspend () -> String): String {
    val spoken = normalizeSpokenNumbers(text.lowercase().replace(spaces, " ").trim(' ', '.', ','))
        .replace(todayTypo, "today")
    val time = clock.find(spoken)?.time()
    val date = day.find(spoken)?.value ?: numericDate.find(spoken)?.value?.takeIf {
        it.length == 10 && it[4] == '-' && it[7] == '-'
    }
    val payment = account.find(spoken)?.groupValues?.get(1)
    val description = spoken.replace(clock, " ").replace(day, " ").replace(account, " ").trim()
        .replace(spaces, " ").replaceFirst(misheardPurchase, "bought")
    val withoutDates = description.replace(numericDate, " ").trim()
    val numbers = money.findAll(withoutDates).toList()
    val purpose = description.replace(money, " ").replace(got, "").replace(expense, "").replace(income, "")
        .replace(filler, " ").replace(spaces, " ").trim(' ', ',', '.')
    val category = purposes.entries.firstOrNull { it.value.matches(purpose) }?.key
    val groceries = groceryPurchase.containsMatchIn(purpose)
    val incomeLabel = explicitIncome.containsMatchIn(purpose)
    val incomePurpose = category == "SALARY" || incomeLabel
    val price = selectAmount(withoutDates, numbers, suggested = null)
    val gotMoney = numbers.singleOrNull()?.let { got.matches(withoutDates.substring(0, it.range.first)) } == true
    val direction = when {
        expense.containsMatchIn(description) -> "EXPENSE"
        income.containsMatchIn(description) || incomePurpose -> "INCOME"
        groceries -> "EXPENSE"
        price != null && gotMoney -> "INCOME"
        else -> null
    }
    val knownAmount = if (incomePurpose && direction == "INCOME") {
        numbers.singleOrNull()?.amount()
    } else {
        price
    }
    val simple = category != null && numbers.size == 1 && knownAmount != null &&
        ((direction == "EXPENSE" && !incomePurpose) || (direction == "INCOME" && incomePurpose))
    val model = if (simple) null else transactionFields(infer())
    val resolvedCategory = when {
        direction == "EXPENSE" && groceries -> "FOOD"
        else -> category ?: model.field("category")
    }
    val amount = knownAmount ?: model.field("amount")?.let { selectAmount(withoutDates, numbers, it) }
    val note = if (simple) purpose.replaceFirstChar { it.uppercase() } else model.field("note") ?: text.trim()
    return buildJsonObject {
        put("amount", amount)
        put("type", direction ?: model.field("type"))
        put("category", resolvedCategory)
        put("note", note)
        put("paymentMode", payment)
        put("date", date ?: model.field("date")?.takeIf {
            numericDate.containsMatchIn(spoken) || dateCue.containsMatchIn(spoken)
        })
        put("time", time?.toString() ?: model.field("time")?.takeIf { timeCue.containsMatchIn(spoken) })
    }.toString()
}
