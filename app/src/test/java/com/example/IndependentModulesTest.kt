package com.example

import com.example.model.DebtItem
import com.example.model.DebtType
import com.example.model.StandaloneDebtsData
import com.example.model.StandaloneWillData
import com.example.model.WillItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IndependentModulesTest {

    @Test
    fun standaloneDebts_calculatesPayableReceivableAndNet() {
        val debts = StandaloneDebtsData(
            debts = listOf(
                DebtItem(type = DebtType.PAYABLE, personName = "A", amountPkr = 40_000.0),
                DebtItem(type = DebtType.PAYABLE, personName = "B", amountPkr = 10_000.0),
                DebtItem(type = DebtType.RECEIVABLE, personName = "C", amountPkr = 120_000.0)
            )
        )
        assertEquals(50_000.0, debts.totalPayablePkr, 0.01)
        assertEquals(120_000.0, debts.totalReceivablePkr, 0.01)
        assertEquals(70_000.0, debts.netDifferencePkr, 0.01)
    }

    @Test
    fun standaloneWill_validatesOptionalOneThirdLimit() {
        val withinLimit = StandaloneWillData(
            referenceEstatePkr = 900_000.0,
            wills = listOf(WillItem(purposeOrName = "مسجد", amountPkr = 300_000.0))
        )
        assertEquals(300_000.0, withinLimit.maxAllowedWillPkr, 0.01)
        assertFalse(withinLimit.isWillExceeded)

        val overLimit = withinLimit.copy(
            wills = listOf(WillItem(purposeOrName = "مدرسہ", amountPkr = 350_000.0))
        )
        assertTrue(overLimit.isWillExceeded)
    }
}
