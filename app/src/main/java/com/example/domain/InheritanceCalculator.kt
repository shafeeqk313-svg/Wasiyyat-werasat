package com.example.domain

import com.example.model.DeceasedGender
import com.example.model.HeirResult
import com.example.model.HeirsInput
import com.example.model.InheritanceCalculation
import com.example.model.InheritanceCaseType
import java.math.BigInteger

/**
 * فقہ حنفی (Hanafi Fiqh) کے بنیادی اصولوں پر مبنی شرعی وراثت کیلکولیٹر۔
 *
 * تمام حسابات قطعی کسر (Exact Rational Arithmetic via BigInteger) میں کیے جاتے ہیں
 * تاکہ عشاریہ (Floating-Point) کی کوئی بھی غلطی باقی نہ رہے۔
 *
 * نافذ کردہ قواعد:
 * 1. حجب (Exclusion): بیٹے کی موجودگی میں بھائی/بہن محجوب؛ والد کی موجودگی میں دادا، دادی اور بھائی/بہن محجوب؛
 *    دادا (امام ابو حنیفہ رحمہ اللہ کے مفتیٰ بہ قول کے مطابق) حقیقی بھائی/بہن کو محجوب کرتا ہے؛
 *    والدہ دادی کو محجوب کرتی ہے۔
 * 2. ذوی الفروض (Fixed Shares): شوہر، بیوی، والد، والدہ، دادا، دادی، بیٹی/بیٹیاں، حقیقی بہن/بہنیں۔
 * 3. مسئلہ عمریتان (غراوان): زوجین + والد + والدہ (بغیر اولاد اور بغیر دو یا زائد بہن بھائیوں کے)۔
 * 4. عصبہ (Residuary): بیٹا (اور بیٹی 2:1)، والد، دادا، حقیقی بھائی (اور بہن 2:1)، حقیقی بہن مع الغیر۔
 * 5. عول (Awl): مقررہ حصوں کا مجموعہ 1 سے بڑھنے پر متناسب کمی۔
 * 6. رد (Radd): عصبہ نہ ہونے پر بقیہ ترکہ زوجین کے علاوہ دیگر ذوی الفروض میں متناسب واپسی؛
 *    اگر صرف زوج یا زوجہ ہوں تو متأخرین فقہاء کے مطابق بقیہ ان کو واپس۔
 */
class InheritanceCalculator {

    private data class Rational(val num: BigInteger, val den: BigInteger) : Comparable<Rational> {
        init {
            require(den != BigInteger.ZERO) { "Denominator cannot be zero" }
        }

        operator fun plus(other: Rational): Rational =
            of(num * other.den + other.num * den, den * other.den)

        operator fun minus(other: Rational): Rational =
            of(num * other.den - other.num * den, den * other.den)

        operator fun times(other: Rational): Rational =
            of(num * other.num, den * other.den)

        operator fun div(other: Rational): Rational =
            of(num * other.den, den * other.num)

        fun isPositive(): Boolean = num > BigInteger.ZERO
        fun isZero(): Boolean = num == BigInteger.ZERO

        fun toDouble(): Double {
            if (isZero()) return 0.0
            val scale = BigInteger.valueOf(1_000_000_000L)
            return (num * scale / den).toDouble() / 1_000_000_000.0
        }

        override fun compareTo(other: Rational): Int =
            (num * other.den).compareTo(other.num * den)

        companion object {
            val ZERO = Rational(BigInteger.ZERO, BigInteger.ONE)
            val ONE = Rational(BigInteger.ONE, BigInteger.ONE)
            val HALF = of(1, 2)
            val THIRD = of(1, 3)
            val QUARTER = of(1, 4)
            val SIXTH = of(1, 6)
            val EIGHTH = of(1, 8)
            val TWO_THIRDS = of(2, 3)

            fun of(n: Long, d: Long): Rational = of(BigInteger.valueOf(n), BigInteger.valueOf(d))

            fun of(n: BigInteger, d: BigInteger): Rational {
                if (n == BigInteger.ZERO) return ZERO
                var num = n
                var den = d
                if (den < BigInteger.ZERO) {
                    num = num.negate()
                    den = den.negate()
                }
                val gcd = num.abs().gcd(den)
                return Rational(num / gcd, den / gcd)
            }
        }
    }

    private data class DraftHeir(
        val key: String,
        val urduName: String,
        val count: Int,
        val isSpouse: Boolean = false,
        var fixedShare: Rational = Rational.ZERO,
        var residuaryShare: Rational = Rational.ZERO,
        var baseLabel: String = "",
        var isExcluded: Boolean = false,
        var statusNote: String = ""
    ) {
        val totalShare: Rational get() = fixedShare + residuaryShare
    }

    fun calculate(input: HeirsInput, netEstatePkr: Double): InheritanceCalculation {
        val safeEstate = netEstatePkr.coerceAtLeast(0.0)
        val wives = if (input.gender == DeceasedGender.MALE) input.wives.coerceIn(0, 4) else 0
        val husband = if (input.gender == DeceasedGender.FEMALE) input.husband.coerceIn(0, 1) else 0
        val father = input.father.coerceIn(0, 1)
        val mother = input.mother.coerceIn(0, 1)
        val sons = input.sons.coerceAtLeast(0)
        val daughters = input.daughters.coerceAtLeast(0)
        val grandfather = input.grandfather.coerceIn(0, 1)
        val grandmother = input.grandmother.coerceIn(0, 1)
        val brothers = input.brothers.coerceAtLeast(0)
        val sisters = input.sisters.coerceAtLeast(0)

        val totalHeirsCount = wives + husband + father + mother + sons + daughters +
            grandfather + grandmother + brothers + sisters

        if (totalHeirsCount == 0) {
            return InheritanceCalculation(
                netEstatePkr = safeEstate,
                caseType = InheritanceCaseType.NO_HEIRS,
                baseDenominator = 1L,
                results = emptyList()
            )
        }

        val hasChild = sons > 0 || daughters > 0
        val hasSon = sons > 0
        val hasFather = father > 0
        val hasMother = mother > 0
        val hasGrandfather = !hasFather && grandfather > 0
        val hasGrandmother = !hasMother && !hasFather && grandmother > 0
        val hasMultipleSiblings = (brothers + sisters) >= 2
        val siblingsExcluded = hasSon || hasFather || hasGrandfather
        val activeBrothers = if (siblingsExcluded) 0 else brothers
        val activeSisters = if (siblingsExcluded) 0 else sisters

        val drafts = mutableListOf<DraftHeir>()
        val excluded = mutableListOf<DraftHeir>()
        val notes = mutableListOf<String>()

        // 1. زوجین (Spouse)
        var spouseDraft: DraftHeir? = null
        if (husband > 0) {
            val share = if (hasChild) Rational.QUARTER else Rational.HALF
            val d = DraftHeir(
                key = "husband",
                urduName = "شوہر",
                count = 1,
                isSpouse = true,
                fixedShare = share,
                baseLabel = if (hasChild) "1/4" else "1/2",
                statusNote = if (hasChild) "اولاد کی موجودگی میں 1/4" else "اولاد نہ ہونے پر 1/2"
            )
            drafts.add(d)
            spouseDraft = d
        } else if (wives > 0) {
            val share = if (hasChild) Rational.EIGHTH else Rational.QUARTER
            val label = if (wives == 1) "بیوی" else "بیویاں ($wives)"
            val d = DraftHeir(
                key = "wives",
                urduName = label,
                count = wives,
                isSpouse = true,
                fixedShare = share,
                baseLabel = if (hasChild) "1/8" else "1/4",
                statusNote = when {
                    hasChild && wives > 1 -> "اولاد کی موجودگی میں کل 1/8 (مساوی تقسیم)"
                    hasChild -> "اولاد کی موجودگی میں 1/8"
                    wives > 1 -> "اولاد نہ ہونے پر کل 1/4 (مساوی تقسیم)"
                    else -> "اولاد نہ ہونے پر 1/4"
                }
            )
            drafts.add(d)
            spouseDraft = d
        }

        // چیک: مسئلہ عمریتان (غراوان) - زوجین + والد + والدہ، بغیر اولاد اور بغیر 2+ بہن بھائی
        val isUmariyatayn = spouseDraft != null && hasFather && hasMother &&
            !hasChild && !hasMultipleSiblings

        // 2. والد (Father)
        var fatherDraft: DraftHeir? = null
        if (hasFather) {
            fatherDraft = when {
                hasSon -> DraftHeir(
                    key = "father",
                    urduName = "والد",
                    count = 1,
                    fixedShare = Rational.SIXTH,
                    baseLabel = "1/6",
                    statusNote = "بیٹے کی موجودگی میں فرضاً 1/6"
                )
                daughters > 0 -> DraftHeir(
                    key = "father",
                    urduName = "والد",
                    count = 1,
                    fixedShare = Rational.SIXTH,
                    baseLabel = "1/6 + عصبہ",
                    statusNote = "صرف بیٹی/بیٹیوں کی موجودگی میں 1/6 اور بقیہ بطور عصبہ"
                )
                else -> DraftHeir(
                    key = "father",
                    urduName = "والد",
                    count = 1,
                    fixedShare = Rational.ZERO,
                    baseLabel = "عصبہ",
                    statusNote = "اولاد نہ ہونے پر بقیہ ترکہ بطور عصبہ"
                )
            }
            drafts.add(fatherDraft)
        }

        // 3. والدہ (Mother)
        if (hasMother) {
            val motherDraft = when {
                hasChild || hasMultipleSiblings -> DraftHeir(
                    key = "mother",
                    urduName = "والدہ",
                    count = 1,
                    fixedShare = Rational.SIXTH,
                    baseLabel = "1/6",
                    statusNote = if (hasChild) {
                        "اولاد کی موجودگی میں 1/6"
                    } else {
                        "دو یا زائد بہن بھائیوں کی موجودگی میں 1/6"
                    }
                )
                isUmariyatayn -> {
                    val remainder = Rational.ONE - spouseDraft!!.fixedShare
                    val mShare = remainder * Rational.THIRD
                    notes.add(
                        "مسئلہ عمریتان کے مطابق والدہ کو کل مال کا 1/3 نہیں بلکہ زوج/زوجہ کا حصہ نکالنے کے بعد باقی مال کا 1/3 دیا گیا ہے۔"
                    )
                    DraftHeir(
                        key = "mother",
                        urduName = "والدہ",
                        count = 1,
                        fixedShare = mShare,
                        baseLabel = "بقیہ کا 1/3",
                        statusNote = "مسئلہ عمریتان: زوج/زوجہ کے بعد بقیہ کا 1/3"
                    )
                }
                else -> DraftHeir(
                    key = "mother",
                    urduName = "والدہ",
                    count = 1,
                    fixedShare = Rational.THIRD,
                    baseLabel = "1/3",
                    statusNote = "اولاد اور دو بہن بھائی نہ ہونے پر 1/3"
                )
            }
            drafts.add(motherDraft)
        }

        // 4. دادا (Paternal Grandfather)
        var grandfatherDraft: DraftHeir? = null
        if (grandfather > 0) {
            if (hasFather) {
                excluded.add(
                    DraftHeir(
                        key = "grandfather",
                        urduName = "دادا",
                        count = 1,
                        isExcluded = true,
                        baseLabel = "محجوب",
                        statusNote = "والد کی موجودگی کی وجہ سے محجوب"
                    )
                )
            } else {
                grandfatherDraft = when {
                    hasSon -> DraftHeir(
                        key = "grandfather",
                        urduName = "دادا",
                        count = 1,
                        fixedShare = Rational.SIXTH,
                        baseLabel = "1/6",
                        statusNote = "بیٹے کی موجودگی میں فرضاً 1/6"
                    )
                    daughters > 0 -> DraftHeir(
                        key = "grandfather",
                        urduName = "دادا",
                        count = 1,
                        fixedShare = Rational.SIXTH,
                        baseLabel = "1/6 + عصبہ",
                        statusNote = "صرف بیٹیوں کی موجودگی میں 1/6 اور بقیہ بطور عصبہ"
                    )
                    else -> DraftHeir(
                        key = "grandfather",
                        urduName = "دادا",
                        count = 1,
                        fixedShare = Rational.ZERO,
                        baseLabel = "عصبہ",
                        statusNote = "والد اور اولاد نہ ہونے پر بطور عصبہ"
                    )
                }
                drafts.add(grandfatherDraft)
            }
        }

        // 5. دادی (Paternal Grandmother)
        if (grandmother > 0) {
            if (hasMother || hasFather) {
                val reason = if (hasMother && hasFather) {
                    "والد اور والدہ کی موجودگی کی وجہ سے محجوب"
                } else if (hasMother) {
                    "والدہ کی موجودگی کی وجہ سے محجوب"
                } else {
                    "والد کی موجودگی کی وجہ سے محجوب (فقہ حنفی)"
                }
                excluded.add(
                    DraftHeir(
                        key = "grandmother",
                        urduName = "دادی",
                        count = 1,
                        isExcluded = true,
                        baseLabel = "محجوب",
                        statusNote = reason
                    )
                )
            } else if (hasGrandmother) {
                drafts.add(
                    DraftHeir(
                        key = "grandmother",
                        urduName = "دادی",
                        count = 1,
                        fixedShare = Rational.SIXTH,
                        baseLabel = "1/6",
                        statusNote = "والدین نہ ہونے پر فرضاً 1/6"
                    )
                )
            }
        }

        // 6. بیٹے اور بیٹیاں (Sons & Daughters)
        var sonsDraft: DraftHeir? = null
        var daughtersAsabaDraft: DraftHeir? = null
        if (sons > 0) {
            sonsDraft = DraftHeir(
                key = "sons",
                urduName = if (sons == 1) "بیٹا" else "بیٹے ($sons)",
                count = sons,
                fixedShare = Rational.ZERO,
                baseLabel = "عصبہ",
                statusNote = if (daughters > 0) {
                    "بیٹی کے مقابلے میں دوگنا حصہ (2:1 عصبہ)"
                } else {
                    "بقیہ ترکہ بطور عصبہ بنفسہ"
                }
            )
            drafts.add(sonsDraft)
            if (daughters > 0) {
                daughtersAsabaDraft = DraftHeir(
                    key = "daughters",
                    urduName = if (daughters == 1) "بیٹی" else "بیٹیاں ($daughters)",
                    count = daughters,
                    fixedShare = Rational.ZERO,
                    baseLabel = "عصبہ بالغیر",
                    statusNote = "بیٹے کے ساتھ 2:1 کے شرعی تناسب سے عصبہ"
                )
                drafts.add(daughtersAsabaDraft)
            }
        } else if (daughters > 0) {
            val dShare = if (daughters == 1) Rational.HALF else Rational.TWO_THIRDS
            val dLabel = if (daughters == 1) "1/2" else "2/3"
            drafts.add(
                DraftHeir(
                    key = "daughters",
                    urduName = if (daughters == 1) "بیٹی" else "بیٹیاں ($daughters)",
                    count = daughters,
                    fixedShare = dShare,
                    baseLabel = dLabel,
                    statusNote = if (daughters == 1) {
                        "اکیلی بیٹی (بغیر بیٹے) کو 1/2"
                    } else {
                        "دو یا زائد بیٹیاں (بغیر بیٹے) کل 2/3 مساوی تقسیم"
                    }
                )
            )
        }

        // 7. حقیقی بھائی اور بہنیں (Full Siblings)
        var brothersDraft: DraftHeir? = null
        var sistersAsabaDraft: DraftHeir? = null

        if (brothers > 0 || sisters > 0) {
            if (siblingsExcluded) {
                val reason = buildString {
                    val blockers = mutableListOf<String>()
                    if (hasSon) blockers.add("بیٹے")
                    if (hasFather) blockers.add("والد")
                    if (hasGrandfather) blockers.add("دادا (حنفی مفتیٰ بہ قول)")
                    append(blockers.joinToString(" / "))
                    append(" کی موجودگی کی وجہ سے محجوب")
                }
                if (brothers > 0) {
                    excluded.add(
                        DraftHeir(
                            key = "brothers",
                            urduName = if (brothers == 1) "حقیقی بھائی" else "حقیقی بھائی ($brothers)",
                            count = brothers,
                            isExcluded = true,
                            baseLabel = "محجوب",
                            statusNote = reason
                        )
                    )
                }
                if (sisters > 0) {
                    excluded.add(
                        DraftHeir(
                            key = "sisters",
                            urduName = if (sisters == 1) "حقیقی بہن" else "حقیقی بہنیں ($sisters)",
                            count = sisters,
                            isExcluded = true,
                            baseLabel = "محجوب",
                            statusNote = reason
                        )
                    )
                }
            } else {
                if (activeBrothers > 0) {
                    brothersDraft = DraftHeir(
                        key = "brothers",
                        urduName = if (activeBrothers == 1) "حقیقی بھائی" else "حقیقی بھائی ($activeBrothers)",
                        count = activeBrothers,
                        fixedShare = Rational.ZERO,
                        baseLabel = "عصبہ",
                        statusNote = if (activeSisters > 0) {
                            "بہن کے مقابلے میں دوگنا حصہ (2:1 عصبہ)"
                        } else {
                            "بقیہ ترکہ بطور عصبہ بنفسہ"
                        }
                    )
                    drafts.add(brothersDraft)
                    if (activeSisters > 0) {
                        sistersAsabaDraft = DraftHeir(
                            key = "sisters",
                            urduName = if (activeSisters == 1) "حقیقی بہن" else "حقیقی بہنیں ($activeSisters)",
                            count = activeSisters,
                            fixedShare = Rational.ZERO,
                            baseLabel = "عصبہ بالغیر",
                            statusNote = "حقیقی بھائی کے ساتھ 2:1 کے تناسب سے عصبہ"
                        )
                        drafts.add(sistersAsabaDraft)
                    }
                } else if (activeSisters > 0) {
                    if (daughters > 0) {
                        // عصبہ مع الغیر (Asaba ma'al Ghair)
                        sistersAsabaDraft = DraftHeir(
                            key = "sisters",
                            urduName = if (activeSisters == 1) "حقیقی بہن" else "حقیقی بہنیں ($activeSisters)",
                            count = activeSisters,
                            fixedShare = Rational.ZERO,
                            baseLabel = "عصبہ مع الغیر",
                            statusNote = "بیٹی/بیٹیوں کے ساتھ بقیہ ترکہ بطور عصبہ مع الغیر"
                        )
                        drafts.add(sistersAsabaDraft)
                    } else {
                        val sShare = if (activeSisters == 1) Rational.HALF else Rational.TWO_THIRDS
                        val sLabel = if (activeSisters == 1) "1/2" else "2/3"
                        drafts.add(
                            DraftHeir(
                                key = "sisters",
                                urduName = if (activeSisters == 1) "حقیقی بہن" else "حقیقی بہنیں ($activeSisters)",
                                count = activeSisters,
                                fixedShare = sShare,
                                baseLabel = sLabel,
                                statusNote = if (activeSisters == 1) {
                                    "اکیلی حقیقی بہن کو فرضاً 1/2"
                                } else {
                                    "دو یا زائد حقیقی بہنوں کو کل 2/3 مساوی تقسیم"
                                }
                            )
                        )
                    }
                }
            }
        }

        // 8. مقررہ حصوں (ذوی الفروض) کا مجموعہ
        var sumFixed = Rational.ZERO
        drafts.forEach { sumFixed += it.fixedShare }

        val caseType: InheritanceCaseType

        when {
            // صورت الف: عول (Awl)
            sumFixed > Rational.ONE -> {
                caseType = InheritanceCaseType.AWL
                drafts.forEach { d ->
                    if (d.fixedShare.isPositive()) {
                        d.fixedShare = d.fixedShare / sumFixed
                    }
                    d.statusNote = "${d.statusNote} (عول کے تحت متناسب کمی)"
                }
                notes.add(
                    "مسئلہ عول: ذوی الفروض کے حصوں کا مجموعہ 1 سے زیادہ ہو گیا، لہٰذا تمام حصوں میں مساوی تناسب سے کمی کی گئی۔"
                )
            }

            // صورت ب: عادل (Exact = 1)
            sumFixed == Rational.ONE -> {
                caseType = if (isUmariyatayn) InheritanceCaseType.UMARIYATAYN else InheritanceCaseType.EXACT
            }

            // صورت ج: بقیہ ترکہ موجود ہے (sumFixed < 1)
            else -> {
                val remainder = Rational.ONE - sumFixed
                when {
                    // ترجیح 1: بیٹا (اور بیٹی 2:1)
                    sonsDraft != null -> {
                        val totalParts = BigInteger.valueOf(sons.toLong() * 2L + daughters.toLong())
                        val unit = remainder / Rational.of(totalParts, BigInteger.ONE)
                        sonsDraft.residuaryShare = unit * Rational.of(sons.toLong() * 2L, 1L)
                        daughtersAsabaDraft?.let {
                            it.residuaryShare = unit * Rational.of(daughters.toLong(), 1L)
                        }
                        caseType = InheritanceCaseType.ASABA
                    }

                    // ترجیح 2: والد
                    fatherDraft != null -> {
                        fatherDraft.residuaryShare = remainder
                        caseType = if (isUmariyatayn) {
                            InheritanceCaseType.UMARIYATAYN
                        } else {
                            InheritanceCaseType.ASABA
                        }
                    }

                    // ترجیح 3: دادا
                    grandfatherDraft != null -> {
                        grandfatherDraft.residuaryShare = remainder
                        caseType = InheritanceCaseType.ASABA
                    }

                    // ترجیح 4: حقیقی بھائی (اور بہن 2:1)
                    brothersDraft != null -> {
                        val totalParts = BigInteger.valueOf(activeBrothers.toLong() * 2L + activeSisters.toLong())
                        val unit = remainder / Rational.of(totalParts, BigInteger.ONE)
                        brothersDraft.residuaryShare = unit * Rational.of(activeBrothers.toLong() * 2L, 1L)
                        sistersAsabaDraft?.let {
                            it.residuaryShare = unit * Rational.of(activeSisters.toLong(), 1L)
                        }
                        caseType = InheritanceCaseType.ASABA
                    }

                    // ترجیح 5: حقیقی بہن عصبہ مع الغیر (بیٹیوں کے ساتھ)
                    sistersAsabaDraft != null -> {
                        sistersAsabaDraft.residuaryShare = remainder
                        caseType = InheritanceCaseType.ASABA
                    }

                    // صورت د: کوئی عصبہ نہیں -> رد (Radd)
                    else -> {
                        val nonSpouseFixed = drafts.filter { !it.isSpouse && it.fixedShare.isPositive() }
                        if (nonSpouseFixed.isNotEmpty()) {
                            caseType = InheritanceCaseType.RADD
                            val spouseShare = spouseDraft?.fixedShare ?: Rational.ZERO
                            val poolForNonSpouse = Rational.ONE - spouseShare
                            var sumNonSpouse = Rational.ZERO
                            nonSpouseFixed.forEach { sumNonSpouse += it.fixedShare }

                            nonSpouseFixed.forEach { d ->
                                d.fixedShare = (d.fixedShare / sumNonSpouse) * poolForNonSpouse
                                d.statusNote = "${d.statusNote} (رد کے تحت اضافی حصہ شامل)"
                            }
                            if (spouseDraft != null) {
                                notes.add(
                                    "فقہ حنفی کے مطابق شوہر یا بیوی کو رد (Radd) میں حصہ نہیں ملتا؛ ان کے فرض حصہ کے بعد بقیہ ترکہ دیگر ذوی الفروض میں متناسب تقسیم کر دیا گیا۔"
                                )
                            } else {
                                notes.add(
                                    "کوئی عصبہ نہ ہونے کے باعث پورا ترکہ موجودہ ذوی الفروض میں ان کے حصوں کے تناسب سے رد کیا گیا۔"
                                )
                            }
                        } else if (spouseDraft != null) {
                            caseType = InheritanceCaseType.RADD_TO_SPOUSE
                            spouseDraft.residuaryShare = remainder
                            spouseDraft.statusNote = "کوئی دیگر وارث نہ ہونے کے باعث بقیہ ترکہ بھی واپس (رد الی الزوجین)"
                            notes.add(
                                "کوئی دیگر قریبی وارث نہ ہونے کی صورت میں متأخرین فقہاء کے قول کے مطابق بقیہ مال بھی زوج/زوجہ کو دیا جاتا ہے۔"
                            )
                        } else {
                            caseType = InheritanceCaseType.NO_HEIRS
                        }
                    }
                }
            }
        }

        // اصل مسئلہ / مشترکہ مخرج (LCM)
        var commonDen = BigInteger.ONE
        drafts.forEach { d ->
            val share = d.totalShare
            if (share.isPositive()) {
                val gcd = commonDen.gcd(share.den)
                commonDen = (commonDen / gcd) * share.den
            }
        }

        val finalResults = mutableListOf<HeirResult>()
        drafts.forEach { d ->
            val share = d.totalShare
            val num = share.num.toLong()
            val den = share.den.toLong()
            val percentage = share.toDouble() * 100.0
            val totalPkr = share.toDouble() * safeEstate
            val perPersonPkr = if (d.count > 0) totalPkr / d.count else 0.0

            val formattedFraction = if (share.isZero()) {
                "0"
            } else {
                "${share.num}/${share.den}"
            }

            finalResults.add(
                HeirResult(
                    key = d.key,
                    urduName = d.urduName,
                    count = d.count,
                    fractionText = formattedFraction,
                    shareNumerator = num,
                    shareDenominator = den,
                    percentage = percentage,
                    totalAmountPkr = totalPkr,
                    perPersonAmountPkr = perPersonPkr,
                    isExcluded = false,
                    statusNote = d.statusNote
                )
            )
        }

        excluded.forEach { e ->
            finalResults.add(
                HeirResult(
                    key = e.key,
                    urduName = e.urduName,
                    count = e.count,
                    fractionText = "محجوب",
                    shareNumerator = 0L,
                    shareDenominator = 1L,
                    percentage = 0.0,
                    totalAmountPkr = 0.0,
                    perPersonAmountPkr = 0.0,
                    isExcluded = true,
                    statusNote = e.statusNote
                )
            )
        }

        return InheritanceCalculation(
            netEstatePkr = safeEstate,
            caseType = caseType,
            baseDenominator = commonDen.toLong().coerceAtLeast(1L),
            results = finalResults,
            notes = notes
        )
    }
}
