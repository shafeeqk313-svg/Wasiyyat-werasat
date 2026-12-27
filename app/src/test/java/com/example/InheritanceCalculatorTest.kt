package com.example

import com.example.domain.InheritanceCalculator
import com.example.model.AssetCategory
import com.example.model.AssetItem
import com.example.model.DebtItem
import com.example.model.DebtType
import com.example.model.DeceasedGender
import com.example.model.HeirsInput
import com.example.model.HuqooqAllah
import com.example.model.InheritanceCaseType
import com.example.model.WillItem
import com.example.model.WirasatData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InheritanceCalculatorTest {

    private val calculator = InheritanceCalculator()

    @Test
    fun wifeFatherMotherSonDaughter_exactShares() {
        val result = calculator.calculate(
            HeirsInput(
                gender = DeceasedGender.MALE,
                wives = 1,
                father = 1,
                mother = 1,
                sons = 1,
                daughters = 1
            ),
            netEstatePkr = 2_400_000.0
        )
        assertEquals(InheritanceCaseType.ASABA, result.caseType)
        val byKey = result.results.associateBy { it.key }
        assertEquals("1/8", byKey["wives"]?.fractionText)
        assertEquals("1/6", byKey["father"]?.fractionText)
        assertEquals("1/6", byKey["mother"]?.fractionText)
        // Remainder = 1 - (3 + 4 + 4)/24 = 13/24; 2:1 => son = 26/72 = 13/36, daughter = 13/72
        assertEquals("13/36", byKey["sons"]?.fractionText)
        assertEquals("13/72", byKey["daughters"]?.fractionText)
        val total = result.results.sumOf { it.totalAmountPkr }
        assertEquals(2_400_000.0, total, 0.01)
    }

    @Test
    fun awl_minbariyya_case() {
        // Wife (1/8) + 2 Daughters (2/3) + Father (1/6) + Mother (1/6) => 27/24 -> Awl to 27
        val result = calculator.calculate(
            HeirsInput(
                gender = DeceasedGender.MALE,
                wives = 1,
                daughters = 2,
                father = 1,
                mother = 1
            ),
            netEstatePkr = 270_000.0
        )
        assertEquals(InheritanceCaseType.AWL, result.caseType)
        assertEquals(27L, result.baseDenominator)
        val byKey = result.results.associateBy { it.key }
        assertEquals("1/9", byKey["wives"]?.fractionText) // 3/27
        assertEquals("16/27", byKey["daughters"]?.fractionText)
        assertEquals("4/27", byKey["father"]?.fractionText)
        assertEquals("4/27", byKey["mother"]?.fractionText)
        assertEquals(30_000.0, byKey["wives"]!!.totalAmountPkr, 0.01)
        assertEquals(160_000.0, byKey["daughters"]!!.totalAmountPkr, 0.01)
        assertEquals(80_000.0, byKey["daughters"]!!.perPersonAmountPkr, 0.01)
    }

    @Test
    fun radd_excludesSpouse_hanafi() {
        // Wife (1/8) + Daughter (1/2) + Mother (1/6) => Radd only to Daughter & Mother (3:1 of 7/8)
        val result = calculator.calculate(
            HeirsInput(
                gender = DeceasedGender.MALE,
                wives = 1,
                daughters = 1,
                mother = 1
            ),
            netEstatePkr = 320_000.0
        )
        assertEquals(InheritanceCaseType.RADD, result.caseType)
        val byKey = result.results.associateBy { it.key }
        assertEquals("1/8", byKey["wives"]?.fractionText)
        assertEquals("21/32", byKey["daughters"]?.fractionText)
        assertEquals("7/32", byKey["mother"]?.fractionText)
        assertEquals(40_000.0, byKey["wives"]!!.totalAmountPkr, 0.01)
        assertEquals(210_000.0, byKey["daughters"]!!.totalAmountPkr, 0.01)
        assertEquals(70_000.0, byKey["mother"]!!.totalAmountPkr, 0.01)
    }

    @Test
    fun umariyatayn_husbandFatherMother() {
        // Husband 1/2, Mother 1/3 of remainder = 1/6, Father = 1/3
        val result = calculator.calculate(
            HeirsInput(
                gender = DeceasedGender.FEMALE,
                husband = 1,
                father = 1,
                mother = 1
            ),
            netEstatePkr = 600_000.0
        )
        assertEquals(InheritanceCaseType.UMARIYATAYN, result.caseType)
        val byKey = result.results.associateBy { it.key }
        assertEquals("1/2", byKey["husband"]?.fractionText)
        assertEquals("1/6", byKey["mother"]?.fractionText)
        assertEquals("1/3", byKey["father"]?.fractionText)
    }

    @Test
    fun hijab_fatherBlocksGrandfatherAndSiblings() {
        val result = calculator.calculate(
            HeirsInput(
                gender = DeceasedGender.MALE,
                father = 1,
                grandfather = 1,
                grandmother = 1,
                brothers = 2,
                sisters = 1
            ),
            netEstatePkr = 500_000.0
        )
        val byKey = result.results.associateBy { it.key }
        assertTrue(byKey["grandfather"]!!.isExcluded)
        assertTrue(byKey["grandmother"]!!.isExcluded)
        assertTrue(byKey["brothers"]!!.isExcluded)
        assertTrue(byKey["sisters"]!!.isExcluded)
        assertFalse(byKey["father"]!!.isExcluded)
        assertEquals("1/1", byKey["father"]?.fractionText)
    }

    @Test
    fun asabaMaalGhair_sisterWithDaughter() {
        // 1 Daughter (1/2) + 1 Full Sister (Asaba ma'al Ghair => 1/2)
        val result = calculator.calculate(
            HeirsInput(
                gender = DeceasedGender.MALE,
                daughters = 1,
                sisters = 1
            ),
            netEstatePkr = 400_000.0
        )
        assertEquals(InheritanceCaseType.ASABA, result.caseType)
        val byKey = result.results.associateBy { it.key }
        assertEquals("1/2", byKey["daughters"]?.fractionText)
        assertEquals("1/2", byKey["sisters"]?.fractionText)
    }

    @Test
    fun fourStagesSummary_excludesAmanatAndCapsWill() {
        val data = WirasatData(
            assets = listOf(
                AssetItem(category = AssetCategory.CASH, valuePkr = 1_000_000.0, isAmanat = false),
                AssetItem(category = AssetCategory.GOLD_SILVER, valuePkr = 500_000.0, isAmanat = true)
            ),
            burialExpensesPkr = 50_000.0,
            debts = listOf(
                DebtItem(type = DebtType.PAYABLE, personName = "دکاندار", amountPkr = 100_000.0),
                DebtItem(type = DebtType.RECEIVABLE, personName = "دوست", amountPkr = 200_000.0)
            ),
            huqooqAllah = HuqooqAllah(amountPkr = 50_000.0),
            wills = listOf(
                WillItem(purposeOrName = "مسجد", amountPkr = 400_000.0) // > 1/3 of 1,000,000
            )
        )
        val s = data.computeSummary()
        // Assets (1,000,000) + Receivable (200,000) = 1,200,000
        // Obligations: Burial (50k) + Payable (100k) + Huqooq (50k) = 200,000
        // Remaining = 1,000,000; Max Will = 333,333.33; Exceeded = true
        assertEquals(1_000_000.0, s.totalAssetsPkr, 0.01)
        assertEquals(500_000.0, s.totalAmanatPkr, 0.01)
        assertEquals(1_000_000.0, s.remainingAfterDebtsPkr, 0.01)
        assertTrue(s.isWillExceeded)
        assertEquals(1_000_000.0 / 3.0, s.validWillAppliedPkr, 0.01)
        assertEquals(2_000_000.0 / 3.0, s.netDistributableEstatePkr, 0.01)
    }
}
