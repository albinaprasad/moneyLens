package com.moneyManager.moneylens.ui.SaveScreen

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceDraftTest {
    @Test fun acceptsCategoryNamesAsWellAsModelCodes() {
        for (name in listOf("Food and Dining", "Medical", "Bills and Utilities", "Personal Care",
            "Travelling", "Investments", "Gifts and Donation")) {
            assertEquals(name, voiceDraft("""{"category":"$name"}""").category)
        }
        assertEquals("Food and Dining", voiceDraft("""{"category":"Groceries"}""").category)
        for (name in listOf("Investment Return", "Gifts / Allowance")) {
            assertEquals(name, voiceDraft("""{"type":"INCOME","category":"$name"}""").category)
        }
    }

    @Test fun expenseUsesExistingCategory() {
        val draft = voiceDraft("""{"amount":149.50,"type":"EXPENSE","category":"GROCERY","note":"Vegetables"}""")
        assertEquals("149.50", draft.amount)
        assertEquals("Food and Dining", draft.category)
        assertEquals("Vegetables", draft.note)
        assertTrue(draft.validAmount)
    }

    @Test fun incomeAcceptsWrappedJson() {
        val draft = voiceDraft("""Result {"amount":"30000","type":"income","category":"SALARY"}""")
        assertEquals(TransactionType.INCOME, draft.type)
        assertEquals("Salary", draft.category)
    }

    @Test fun readsPaymentDateAndTime() {
        val draft = voiceDraft("""{"paymentMode":"bank","date":"2026-12-24","time":"13:00"}""")
        assertEquals("Bank", draft.paymentMode)
        assertEquals("2026-12-24", draft.date.toString())
        assertEquals("13:00", draft.time.toString())
    }

    @Test fun requiresCorrectionBeforeSaving() {
        for (response in listOf("", "{broken}", """{"amount":null}""", """{"amount":0}""")) {
            val draft = voiceDraft(response)
            assertFalse(draft.validAmount)
            assertTrue(draft.copy(amount = "50").validAmount)
        }
    }
}
