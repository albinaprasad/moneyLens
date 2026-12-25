
package com.moneyManager.moneylens.ui.SaveScreen

import com.moneyManager.moneylens.Ai_Handling.field
import com.moneyManager.moneylens.Ai_Handling.transactionFields
import java.time.LocalDate
import java.time.LocalTime

enum class TransactionType(val label: String) {
    EXPENSE("Expense"),
    INCOME("Income"),

}

data class AddTransactionState(
    val type: TransactionType = TransactionType.EXPENSE,
    val amount: String = "0",
    val category: String = "Others",
    val paymentMode: String = "Cash",
    val note: String = "",
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now()
) {
    val validAmount get() = amount.toDoubleOrNull()?.let { it.isFinite() && it > 0 } == true
}

val TransactionType.defaultCategory get() = if (this == TransactionType.INCOME) "Other Income" else "Others"

internal fun voiceDraft(response: String): AddTransactionState {
    val fields = transactionFields(response)
    fun field(key: String) = fields.field(key)
    val type = if (field("type").equals("INCOME", true)) TransactionType.INCOME else TransactionType.EXPENSE
    val category = field("category")?.uppercase()?.replace('_', ' ')
    val name = if (type == TransactionType.INCOME) {
        when (category) {
            "SALARY" -> "Salary"
            "BUSINESS" -> "Business"
            "GIFT", "GIFTS / ALLOWANCE" -> "Gifts / Allowance"
            "INVESTMENT", "INVESTMENT RETURN" -> "Investment Return"
            else -> type.defaultCategory
        }
    } else {
        when (category) {
            "FOOD", "GROCERY", "GROCERIES", "FOOD AND DINING" -> "Food and Dining"
            "TRAVEL", "TRANSPORT", "FUEL", "TRAVELLING" -> "Travelling"
            "SHOPPING" -> "Shopping"
            "BILLS", "BILLS AND UTILITIES" -> "Bills and Utilities"
            "HEALTH", "MEDICAL" -> "Medical"
            "INSURANCE" -> "Insurance"
            "TAX", "TAXES" -> "Taxes"
            "PERSONAL CARE" -> "Personal Care"
            "EDUCATION" -> "Education"
            "ENTERTAINMENT" -> "Entertainment"
            "RENT" -> "Rent"
            "INVESTMENT", "INVESTMENTS" -> "Investments"
            "GIFT", "GIFTS AND DONATION" -> "Gifts and Donation"
            else -> type.defaultCategory
        }
    }
    val date = when (val value = field("date")?.lowercase()) {
        "day before yesterday" -> LocalDate.now().minusDays(2)
        "yesterday" -> LocalDate.now().minusDays(1)
        null, "today" -> LocalDate.now()
        else -> runCatching { LocalDate.parse(value) }.getOrDefault(LocalDate.now())
    }
    return AddTransactionState(
        date = date,
        time = field("time")?.let { runCatching { LocalTime.parse(it) }.getOrNull() } ?: LocalTime.now(),
        paymentMode = when (field("paymentMode")?.lowercase()) {
            "bank" -> "Bank"
            "savings" -> "Savings"
            else -> "Cash"
        },
        type = type,
        amount = field("amount")?.takeIf { it.matches(Regex("[0-9]+(\\.[0-9]+)?")) }.orEmpty(),
        category = name,
        note = field("note").orEmpty()
    )
}
