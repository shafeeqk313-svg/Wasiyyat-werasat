package com.example.model

import java.util.UUID

/**
 * اثاثوں کی شرعی و مالی اقسام
 */
enum class AssetCategory(val urduLabel: String) {
    CASH("نقدی"),
    BANK("بینک اکاؤنٹ"),
    GOLD_SILVER("سونا چاندی"),
    PROPERTY("مکان / پلاٹ / زرعی زمین"),
    BUSINESS("کاروبار"),
    OTHER("دیگر")
}

/**
 * متوفی / موصی کی جنس
 */
enum class DeceasedGender(val urduLabel: String) {
    MALE("مرد"),
    FEMALE("عورت")
}

/**
 * قرض کی قسم: واجب الادا یا لینے والا
 */
enum class DebtType(val urduLabel: String) {
    PAYABLE("واجب الادا قرض"),
    RECEIVABLE("لینے والا قرض")
}

/**
 * وراثت کے حساب کی صورتحال (فقہ حنفی)
 */
enum class InheritanceCaseType(val urduTitle: String, val urduDescription: String) {
    NO_HEIRS(
        "کوئی وارث درج نہیں",
        "تقسیم دیکھنے کے لیے کم از کم ایک وارث کی تعداد درج کریں۔"
    ),
    EXACT(
        "عادل (مکمل تقسیم)",
        "تمام شرعی حصے پورے 100 فیصد پر برابر تقسیم ہو گئے۔"
    ),
    ASABA(
        "عصبہ کی بنیاد پر تقسیم",
        "ذوی الفروض کے حصے نکالنے کے بعد باقی ترکہ عصبہ ورثاء میں شرعی تناسب سے تقسیم کیا گیا۔"
    ),
    AWL(
        "عول (Awl)",
        "مقررہ حصوں کا مجموعہ ایک سے بڑھ جانے کی وجہ سے تمام ورثاء کے حصوں میں متناسب کمی کی گئی۔"
    ),
    RADD(
        "رد (Radd)",
        "کوئی عصبہ نہ ہونے کی وجہ سے بچ جانے والا ترکہ زوجین کے علاوہ دیگر ذوی الفروض میں ان کے حصوں کے تناسب سے واپس لوٹا دیا گیا۔"
    ),
    RADD_TO_SPOUSE(
        "رد الی الزوجین",
        "متوفی کا کوئی اور قریبی وارث نہ ہونے کے باعث متأخرین فقہاء کے مطابق بقیہ ترکہ بھی شوہر/بیوی کو دیا جائے گا۔"
    ),
    UMARIYATAYN(
        "مسئلہ عمریتان (غراوان)",
        "صرف زوج/زوجہ، والد اور والدہ کی موجودگی میں والدہ کو کل کے بجائے بقیہ ترکہ کا ایک تہائی (1/3) دیا گیا۔"
    )
}

/**
 * اثاثہ یا امانت کا ریکارڈ
 */
data class AssetItem(
    val id: String = UUID.randomUUID().toString(),
    val category: AssetCategory = AssetCategory.CASH,
    val description: String = "",
    val valuePkr: Double = 0.0,
    val isAmanat: Boolean = false
)

/**
 * قرض (واجب الادا یا لینے والا) کا ریکارڈ
 */
data class DebtItem(
    val id: String = UUID.randomUUID().toString(),
    val type: DebtType = DebtType.PAYABLE,
    val personName: String = "",
    val phoneNumber: String = "",
    val amountPkr: Double = 0.0,
    val note: String = ""
)

/**
 * وصیت (غیر وارث کے حق میں - زیادہ سے زیادہ ایک تہائی)
 */
data class WillItem(
    val id: String = UUID.randomUUID().toString(),
    val purposeOrName: String = "",
    val amountPkr: Double = 0.0,
    val note: String = ""
)

/**
 * حقوق اللہ کا اختیاری اندراج (نماز/روزے کا فدیہ، واجب الادا زکوٰۃ وغیرہ)
 */
data class HuqooqAllah(
    val amountPkr: Double = 0.0,
    val note: String = ""
)

/**
 * وراثت کیلکولیٹر کے لیے ورثاء کی تعداد
 */
data class HeirsInput(
    val gender: DeceasedGender = DeceasedGender.MALE,
    val wives: Int = 0,
    val husband: Int = 0,
    val father: Int = 0,
    val mother: Int = 0,
    val sons: Int = 0,
    val daughters: Int = 0,
    val grandfather: Int = 0,
    val grandmother: Int = 0,
    val brothers: Int = 0,
    val sisters: Int = 0
)

/**
 * ہر وارث گروپ کا نتیجہ
 */
data class HeirResult(
    val key: String,
    val urduName: String,
    val count: Int,
    val fractionText: String,
    val shareNumerator: Long,
    val shareDenominator: Long,
    val percentage: Double,
    val totalAmountPkr: Double,
    val perPersonAmountPkr: Double,
    val isExcluded: Boolean = false,
    val statusNote: String = ""
)

/**
 * مکمل شرعی تقسیم کا نتیجہ
 */
data class InheritanceCalculation(
    val netEstatePkr: Double,
    val caseType: InheritanceCaseType,
    val baseDenominator: Long,
    val results: List<HeirResult>,
    val notes: List<String> = emptyList()
)

/**
 * میراث کے ترکہ کا خلاصہ (4 اسلامی مراحل کے مطابق)
 */
data class EstateSummary(
    val totalAssetsPkr: Double,
    val totalAmanatPkr: Double,
    val burialExpensesPkr: Double,
    val debtsPayablePkr: Double,
    val debtsReceivablePkr: Double,
    val huqooqAllahPkr: Double,
    val remainingAfterDebtsPkr: Double,
    val maxAllowedWillPkr: Double,
    val totalWillEnteredPkr: Double,
    val validWillAppliedPkr: Double,
    val isWillExceeded: Boolean,
    val netDistributableEstatePkr: Double
) {
    val totalBurialAndDebtsPayablePkr: Double
        get() = burialExpensesPkr + debtsPayablePkr + huqooqAllahPkr
}

// =====================================================================
// تین مکمل طور پر الگ اور مستقل ماڈیولز (ایک دوسرے سے غیر متعلق)
// =====================================================================

/**
 * ونڈو 1: مستقل قرض کھاتہ (صرف قرض کے لین دین کے لیے)
 */
data class StandaloneDebtsData(
    val debts: List<DebtItem> = emptyList()
) {
    val totalPayablePkr: Double
        get() = debts.filter { it.type == DebtType.PAYABLE }.sumOf { it.amountPkr.coerceAtLeast(0.0) }

    val totalReceivablePkr: Double
        get() = debts.filter { it.type == DebtType.RECEIVABLE }.sumOf { it.amountPkr.coerceAtLeast(0.0) }

    val netDifferencePkr: Double
        get() = totalReceivablePkr - totalPayablePkr
}

/**
 * ونڈو 2: مستقل وصیت ماڈیول (صرف وصیت کے اندراج اور ایک تہائی کی جانچ کے لیے)
 */
data class StandaloneWillData(
    val referenceEstatePkr: Double = 0.0,
    val wills: List<WillItem> = emptyList(),
    val generalNote: String = ""
) {
    val totalWillEnteredPkr: Double
        get() = wills.sumOf { it.amountPkr.coerceAtLeast(0.0) }

    val maxAllowedWillPkr: Double
        get() = (referenceEstatePkr.coerceAtLeast(0.0)) / 3.0

    val isWillExceeded: Boolean
        get() = referenceEstatePkr > 0.0 && totalWillEnteredPkr > maxAllowedWillPkr + 0.01
}

/**
 * ونڈو 3: مستقل میراث / وراثت کی تقسیم ماڈیول
 * (اس کے اپنے اثاثے، قرضے، تکفین اور ورثاء ہیں — باقی دونوں ونڈوز سے مکمل الگ)
 */
data class WirasatData(
    val testatorName: String = "",
    val assets: List<AssetItem> = emptyList(),
    val burialExpensesPkr: Double = 0.0,
    val debts: List<DebtItem> = emptyList(),
    val huqooqAllah: HuqooqAllah = HuqooqAllah(),
    val wills: List<WillItem> = emptyList(),
    val heirsInput: HeirsInput = HeirsInput()
) {
    fun computeSummary(): EstateSummary {
        val totalAssets = assets.filterNot { it.isAmanat }.sumOf { it.valuePkr.coerceAtLeast(0.0) }
        val totalAmanat = assets.filter { it.isAmanat }.sumOf { it.valuePkr.coerceAtLeast(0.0) }
        val burial = burialExpensesPkr.coerceAtLeast(0.0)
        val debtsPayable = debts
            .filter { it.type == DebtType.PAYABLE }
            .sumOf { it.amountPkr.coerceAtLeast(0.0) }
        val debtsReceivable = debts
            .filter { it.type == DebtType.RECEIVABLE }
            .sumOf { it.amountPkr.coerceAtLeast(0.0) }
        val huqooq = huqooqAllah.amountPkr.coerceAtLeast(0.0)

        val grossEstate = totalAssets + debtsReceivable
        val totalObligations = burial + debtsPayable + huqooq
        val remainingAfterDebts = (grossEstate - totalObligations).coerceAtLeast(0.0)

        val maxWill = remainingAfterDebts / 3.0
        val totalWillEntered = wills.sumOf { it.amountPkr.coerceAtLeast(0.0) }
        val isExceeded = totalWillEntered > maxWill + 0.01
        val appliedWill = totalWillEntered.coerceAtMost(maxWill)
        val netDistributable = (remainingAfterDebts - appliedWill).coerceAtLeast(0.0)

        return EstateSummary(
            totalAssetsPkr = totalAssets,
            totalAmanatPkr = totalAmanat,
            burialExpensesPkr = burial,
            debtsPayablePkr = debtsPayable,
            debtsReceivablePkr = debtsReceivable,
            huqooqAllahPkr = huqooq,
            remainingAfterDebtsPkr = remainingAfterDebts,
            maxAllowedWillPkr = maxWill,
            totalWillEnteredPkr = totalWillEntered,
            validWillAppliedPkr = appliedWill,
            isWillExceeded = isExceeded,
            netDistributableEstatePkr = netDistributable
        )
    }
}
