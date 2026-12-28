package com.example.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.DebtType
import com.example.model.InheritanceCalculation
import com.example.model.WirasatData
import com.example.util.FormatUtils
import java.io.File
import java.io.FileOutputStream

/**
 * Android PdfDocument API کا استعمال کرتے ہوئے پرنٹ کے قابل اردو وصیت نامہ اور تقسیم نامہ PDF جنریٹر۔
 * StaticLayout + TextDirectionHeuristics.RTL استعمال کیا جاتا ہے تاکہ تمام اردو حروف درست انداز میں جڑیں۔
 */
class PdfGenerator(private val context: Context) {

    private val pageWidth = 595 // A4 width in PostScript points
    private val pageHeight = 842 // A4 height in PostScript points
    private val margin = 36f
    private val contentWidth = (pageWidth - margin * 2).toInt()

    private val emeraldColor = Color.rgb(0x1B, 0x5E, 0x20)
    private val emeraldDarkColor = Color.rgb(0x0E, 0x3B, 0x14)
    private val emeraldSoftColor = Color.rgb(0xE8, 0xF3, 0xE8)
    private val goldColor = Color.rgb(0xC9, 0xA2, 0x27)
    private val creamColor = Color.rgb(0xF9, 0xF8, 0xF3)
    private val textDark = Color.rgb(0x1A, 0x22, 0x1A)
    private val textMuted = Color.rgb(0x52, 0x60, 0x52)
    private val borderColor = Color.rgb(0xCC, 0xD4, 0xC8)
    private val warningRed = Color.rgb(0xB3, 0x26, 0x1E)

    private val urduTypeface: Typeface by lazy {
        ResourcesCompat.getFont(context, R.font.noto_naskh_arabic) ?: Typeface.DEFAULT
    }

    private val nastaliqTypeface: Typeface by lazy {
        ResourcesCompat.getFont(context, R.font.noto_nastaliq_urdu) ?: urduTypeface
    }

    fun generateWillPdf(
        data: WirasatData,
        calculation: InheritanceCalculation
    ): File {
        val pdfDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val file = File(pdfDir, "wasiyyat_wirasat_report.pdf")

        val document = PdfDocument()
        val summary = data.computeSummary()

        val writer = PageWriter(document)
        writer.startFirstPage()

        // Title Banner
        writer.drawBanner(
            title = "وصیت نامہ اور شرعی تقسیمِ وراثت",
            subtitle = buildString {
                if (data.testatorName.isNotBlank()) {
                    append("موصی / متوفی: ${data.testatorName.trim()}  •  ")
                }
                append("تاریخ: ${FormatUtils.formatCurrentDate()}")
            }
        )

        // Stage Summary Card
        writer.drawSectionHeader("مجموعی ترکہ کا خلاصہ (4 شرعی مراحل)")
        writer.drawKeyValueRow("1. کل اثاثے (امانتوں کے علاوہ)", FormatUtils.formatPkr(summary.totalAssetsPkr))
        if (summary.debtsReceivablePkr > 0) {
            writer.drawKeyValueRow("لینے والے قرضے (شاملِ ترکہ)", FormatUtils.formatPkr(summary.debtsReceivablePkr))
        }
        writer.drawKeyValueRow(
            "2. تجہیز و تکفین، قرضے اور حقوق اللہ",
            FormatUtils.formatPkr(summary.totalBurialAndDebtsPayablePkr)
        )
        writer.drawKeyValueRow("قرضوں کے بعد باقی ترکہ", FormatUtils.formatPkr(summary.remainingAfterDebtsPkr))
        writer.drawKeyValueRow(
            "3. جائز وصیت (زیادہ سے زیادہ 1/3 حد)",
            FormatUtils.formatPkr(summary.validWillAppliedPkr)
        )
        writer.drawKeyValueRow(
            "4. قابلِ تقسیم خالص ترکہ",
            FormatUtils.formatPkr(summary.netDistributableEstatePkr),
            highlight = true
        )

        // Assets section
        val regularAssets = data.assets.filterNot { it.isAmanat }
        val amanats = data.assets.filter { it.isAmanat }

        writer.drawSectionHeader("اثاثوں کی تفصیل")
        if (regularAssets.isEmpty()) {
            writer.drawBodyText("کوئی اثاثہ درج نہیں کیا گیا۔", muted = true)
        } else {
            regularAssets.forEachIndexed { index, asset ->
                val desc = if (asset.description.isBlank()) asset.category.urduLabel else "${asset.category.urduLabel} — ${asset.description}"
                writer.drawKeyValueRow("${index + 1}. $desc", FormatUtils.formatPkr(asset.valuePkr))
            }
        }

        if (amanats.isNotEmpty()) {
            writer.drawSectionHeader("امانتیں (ورثاء میں تقسیم سے خارج)")
            amanats.forEachIndexed { index, item ->
                val desc = if (item.description.isBlank()) item.category.urduLabel else "${item.category.urduLabel} — ${item.description}"
                writer.drawKeyValueRow("${index + 1}. $desc [امانت]", FormatUtils.formatPkr(item.valuePkr))
            }
        }

        // Burial & Debts
        writer.drawSectionHeader("تجہیز و تکفین اور قرضوں کی تفصیل")
        writer.drawKeyValueRow("تجہیز و تکفین کے اخراجات", FormatUtils.formatPkr(summary.burialExpensesPkr))
        if (data.huqooqAllah.amountPkr > 0 || data.huqooqAllah.note.isNotBlank()) {
            val hLabel = if (data.huqooqAllah.note.isNotBlank()) {
                "حقوق اللہ (${data.huqooqAllah.note})"
            } else {
                "حقوق اللہ (فدیہ / زکوٰۃ وغیرہ)"
            }
            writer.drawKeyValueRow(hLabel, FormatUtils.formatPkr(data.huqooqAllah.amountPkr))
        }

        val payable = data.debts.filter { it.type == DebtType.PAYABLE }
        val receivable = data.debts.filter { it.type == DebtType.RECEIVABLE }

        if (payable.isNotEmpty()) {
            writer.drawSubHeader("دینے والے قرضے (واجب الادا)")
            payable.forEachIndexed { index, d ->
                val extra = listOfNotNull(
                    d.phoneNumber.takeIf { it.isNotBlank() }?.let { "فون: $it" },
                    d.note.takeIf { it.isNotBlank() }
                ).joinToString(" | ")
                val label = if (extra.isNotBlank()) "${index + 1}. ${d.personName} ($extra)" else "${index + 1}. ${d.personName}"
                writer.drawKeyValueRow(label, FormatUtils.formatPkr(d.amountPkr))
            }
        }

        if (receivable.isNotEmpty()) {
            writer.drawSubHeader("لینے والے قرضے (قابلِ وصول)")
            receivable.forEachIndexed { index, d ->
                val extra = listOfNotNull(
                    d.phoneNumber.takeIf { it.isNotBlank() }?.let { "فون: $it" },
                    d.note.takeIf { it.isNotBlank() }
                ).joinToString(" | ")
                val label = if (extra.isNotBlank()) "${index + 1}. ${d.personName} ($extra)" else "${index + 1}. ${d.personName}"
                writer.drawKeyValueRow(label, FormatUtils.formatPkr(d.amountPkr))
            }
        }

        // Will / Wasiyyat
        writer.drawSectionHeader("وصیت (زیادہ سے زیادہ ایک تہائی کی شرعی حد)")
        writer.drawKeyValueRow("ایک تہائی (33.33%) کی زیادہ سے زیادہ حد", FormatUtils.formatPkr(summary.maxAllowedWillPkr))
        if (data.wills.isEmpty()) {
            writer.drawBodyText("کوئی وصیت درج نہیں کی گئی۔", muted = true)
        } else {
            data.wills.forEachIndexed { index, w ->
                val label = if (w.note.isNotBlank()) "${index + 1}. ${w.purposeOrName} (${w.note})" else "${index + 1}. ${w.purposeOrName}"
                writer.drawKeyValueRow(label, FormatUtils.formatPkr(w.amountPkr))
            }
            if (summary.isWillExceeded) {
                writer.drawBodyText(
                    "تنبیہ: درج شدہ کل وصیت (${FormatUtils.formatPkr(summary.totalWillEnteredPkr)}) شرعی ایک تہائی حد سے زیادہ ہے۔ حساب میں صرف جائز حد (${FormatUtils.formatPkr(summary.validWillAppliedPkr)}) شامل کی گئی ہے۔",
                    isWarning = true
                )
            }
        }

        // Heirs Breakdown Table
        writer.drawSectionHeader("شرعی تقسیمِ وراثت (فقہ حنفی) — ${calculation.caseType.urduTitle}")
        if (calculation.results.isEmpty()) {
            writer.drawBodyText("کوئی وارث درج نہیں کیا گیا۔", muted = true)
        } else {
            writer.drawHeirTableHeader()
            calculation.results.forEach { r ->
                writer.drawHeirTableRow(
                    name = r.urduName,
                    fraction = r.fractionText,
                    percent = if (r.isExcluded) "0%" else FormatUtils.formatPercent(r.percentage),
                    perPerson = if (r.isExcluded) "0" else FormatUtils.formatAmountPlain(r.perPersonAmountPkr),
                    total = if (r.isExcluded) "محجوب" else FormatUtils.formatAmountPlain(r.totalAmountPkr),
                    isExcluded = r.isExcluded
                )
            }
            if (calculation.notes.isNotEmpty()) {
                calculation.notes.forEach { note ->
                    writer.drawBodyText("نوٹ: $note", muted = true)
                }
            }
        }

        // Disclaimer
        writer.drawDisclaimer(
            "شرعی وضاحت: یہ حساب ابتدائی رہنمائی کے لیے ہے، پیچیدہ صورتوں میں مستند دارالافتاء سے تصدیق ضرور کروائیں۔"
        )

        // Signature section
        writer.ensureSpace(115f)
        writer.drawSignatureSection()

        writer.finishCurrentPage()

        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()

        return file
    }

    fun buildShareIntent(pdfFile: File): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "وصیت نامہ اور شرعی تقسیمِ وراثت")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun buildViewIntent(pdfFile: File): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private inner class PageWriter(private val document: PdfDocument) {
        private var pageNumber = 0
        private var currentPage: PdfDocument.Page? = null
        private var cursorY = margin
        private val bottomLimit = pageHeight - 48f

        fun startFirstPage() {
            newPage()
        }

        private fun newPage() {
            finishCurrentPage()
            pageNumber++
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            val page = document.startPage(pageInfo)
            currentPage = page
            val canvas = page.canvas

            // Soft off-white page background
            val bgPaint = Paint().apply { color = creamColor }
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)

            // Outer dignified thin border
            val borderPaint = Paint().apply {
                color = goldColor
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            canvas.drawRect(18f, 18f, pageWidth - 18f, pageHeight - 18f, borderPaint)

            cursorY = margin
        }

        fun finishCurrentPage() {
            val page = currentPage ?: return
            val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 9f
                typeface = urduTypeface
            }
            val footerText = "صفحہ $pageNumber  •  وراثت و وصیت (مکمل آف لائن)"
            val layout = buildRtlLayout(footerText, footerPaint, contentWidth, Layout.Alignment.ALIGN_CENTER)
            page.canvas.save()
            page.canvas.translate(margin, pageHeight - 36f)
            layout.draw(page.canvas)
            page.canvas.restore()

            document.finishPage(page)
            currentPage = null
        }

        fun ensureSpace(neededHeight: Float) {
            if (cursorY + neededHeight > bottomLimit) {
                newPage()
            }
        }

        fun drawBanner(title: String, subtitle: String) {
            val canvas = currentPage!!.canvas
            val bannerHeight = 82f
            val rect = RectF(margin, cursorY, margin + contentWidth, cursorY + bannerHeight)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = emeraldColor }
            canvas.drawRoundRect(rect, 10f, 10f, bgPaint)

            val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = goldColor }
            canvas.drawRect(margin + 12f, cursorY + bannerHeight - 4f, margin + contentWidth - 12f, cursorY + bannerHeight - 1f, accentPaint)

            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 18f
                typeface = nastaliqTypeface
            }
            val titleLayout = buildRtlLayout(title, titlePaint, contentWidth - 24, Layout.Alignment.ALIGN_CENTER)
            canvas.save()
            canvas.translate(margin + 12f, cursorY + 4f)
            titleLayout.draw(canvas)
            canvas.restore()

            val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(0xF5, 0xE6, 0xA8)
                textSize = 10.5f
                typeface = urduTypeface
            }
            val subLayout = buildRtlLayout(subtitle, subPaint, contentWidth - 24, Layout.Alignment.ALIGN_CENTER)
            canvas.save()
            canvas.translate(margin + 12f, cursorY + 50f)
            subLayout.draw(canvas)
            canvas.restore()

            cursorY += bannerHeight + 14f
        }

        fun drawSectionHeader(title: String) {
            val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = emeraldDarkColor
                textSize = 12.5f
                isFakeBoldText = true
                typeface = urduTypeface
            }
            val layout = buildRtlLayout(title, textPaint, contentWidth - 16, Layout.Alignment.ALIGN_NORMAL)
            val boxHeight = layout.height + 10f
            ensureSpace(boxHeight + 18f)

            val canvas = currentPage!!.canvas
            val rect = RectF(margin, cursorY, margin + contentWidth, cursorY + boxHeight)
            canvas.drawRoundRect(rect, 5f, 5f, Paint().apply { color = emeraldSoftColor })
            // Right gold accent strip for RTL
            canvas.drawRect(margin + contentWidth - 4f, cursorY, margin + contentWidth, cursorY + boxHeight, Paint().apply { color = goldColor })

            canvas.save()
            canvas.translate(margin + 8f, cursorY + 5f)
            layout.draw(canvas)
            canvas.restore()

            cursorY += boxHeight + 6f
        }

        fun drawSubHeader(title: String) {
            val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = emeraldColor
                textSize = 11f
                isFakeBoldText = true
                typeface = urduTypeface
            }
            val layout = buildRtlLayout(title, textPaint, contentWidth, Layout.Alignment.ALIGN_NORMAL)
            ensureSpace(layout.height + 8f)
            val canvas = currentPage!!.canvas
            canvas.save()
            canvas.translate(margin, cursorY + 2f)
            layout.draw(canvas)
            canvas.restore()
            cursorY += layout.height + 4f
        }

        fun drawKeyValueRow(label: String, value: String, highlight: Boolean = false) {
            val valueWidth = 135
            val labelWidth = contentWidth - valueWidth - 16

            val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (highlight) emeraldDarkColor else textDark
                textSize = if (highlight) 11f else 10f
                isFakeBoldText = highlight
                typeface = urduTypeface
            }
            val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (highlight) emeraldDarkColor else textDark
                textSize = if (highlight) 11f else 10f
                isFakeBoldText = highlight
                typeface = urduTypeface
            }

            val labelLayout = buildRtlLayout(label, labelPaint, labelWidth, Layout.Alignment.ALIGN_NORMAL)
            val valueLayout = buildRtlLayout(value, valuePaint, valueWidth, Layout.Alignment.ALIGN_OPPOSITE)
            val rowHeight = maxOf(labelLayout.height, valueLayout.height) + 8f

            ensureSpace(rowHeight + 4f)
            val canvas = currentPage!!.canvas

            if (highlight) {
                canvas.drawRoundRect(
                    RectF(margin, cursorY, margin + contentWidth, cursorY + rowHeight),
                    4f, 4f,
                    Paint().apply { color = Color.rgb(0xF6, 0xEE, 0xD3) }
                )
            }

            // RTL layout: Label on RIGHT, Value on LEFT
            canvas.save()
            canvas.translate(margin + valueWidth + 10f, cursorY + 4f)
            labelLayout.draw(canvas)
            canvas.restore()

            canvas.save()
            canvas.translate(margin + 6f, cursorY + 4f)
            valueLayout.draw(canvas)
            canvas.restore()

            val dividerPaint = Paint().apply {
                color = if (highlight) goldColor else borderColor
                strokeWidth = if (highlight) 1f else 0.5f
            }
            canvas.drawLine(margin, cursorY + rowHeight, margin + contentWidth, cursorY + rowHeight, dividerPaint)

            cursorY += rowHeight + 2f
        }

        fun drawBodyText(text: String, muted: Boolean = false, isWarning: Boolean = false) {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when {
                    isWarning -> warningRed
                    muted -> textMuted
                    else -> textDark
                }
                textSize = 9.5f
                typeface = urduTypeface
            }
            val layout = buildRtlLayout(text, paint, contentWidth - 12, Layout.Alignment.ALIGN_NORMAL)
            ensureSpace(layout.height + 10f)
            val canvas = currentPage!!.canvas
            canvas.save()
            canvas.translate(margin + 6f, cursorY + 3f)
            layout.draw(canvas)
            canvas.restore()
            cursorY += layout.height + 8f
        }

        fun drawHeirTableHeader() {
            ensureSpace(30f)
            val canvas = currentPage!!.canvas
            val h = 24f
            canvas.drawRect(margin, cursorY, margin + contentWidth, cursorY + h, Paint().apply { color = emeraldColor })

            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 9.5f
                isFakeBoldText = true
                typeface = urduTypeface
            }

            drawTableCells(
                canvas = canvas,
                y = cursorY + 4f,
                paint = paint,
                col1Total = "کل رقم (روپے)",
                col2Per = "فی کس (روپے)",
                col3Pct = "فیصد",
                col4Frac = "شرعی حصہ",
                col5Name = "وارث"
            )
            cursorY += h
        }

        fun drawHeirTableRow(
            name: String,
            fraction: String,
            percent: String,
            perPerson: String,
            total: String,
            isExcluded: Boolean
        ) {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isExcluded) textMuted else textDark
                textSize = 9.5f
                typeface = urduTypeface
            }

            val rowHeight = 24f
            ensureSpace(rowHeight + 4f)
            val canvas = currentPage!!.canvas

            if (isExcluded) {
                canvas.drawRect(margin, cursorY, margin + contentWidth, cursorY + rowHeight, Paint().apply {
                    color = Color.rgb(0xF1, 0xEF, 0xE8)
                })
            }

            drawTableCells(
                canvas = canvas,
                y = cursorY + 4f,
                paint = paint,
                col1Total = total,
                col2Per = perPerson,
                col3Pct = percent,
                col4Frac = fraction,
                col5Name = name
            )
            canvas.drawLine(margin, cursorY + rowHeight, margin + contentWidth, cursorY + rowHeight, Paint().apply {
                color = borderColor
                strokeWidth = 0.5f
            })
            cursorY += rowHeight
        }

        private fun drawTableCells(
            canvas: android.graphics.Canvas,
            y: Float,
            paint: TextPaint,
            col1Total: String,
            col2Per: String,
            col3Pct: String,
            col4Frac: String,
            col5Name: String
        ) {
            // RTL order from left to right: Total | PerPerson | % | Fraction | Name
            val w1 = 98
            val w2 = 98
            val w3 = 68
            val w4 = 80
            val w5 = contentWidth - (w1 + w2 + w3 + w4)

            val cols = listOf(
                Triple(margin, w1, col1Total),
                Triple(margin + w1, w2, col2Per),
                Triple(margin + w1 + w2, w3, col3Pct),
                Triple(margin + w1 + w2 + w3, w4, col4Frac),
                Triple(margin + w1 + w2 + w3 + w4, w5, col5Name)
            )
            cols.forEachIndexed { idx, (x, width, text) ->
                val align = if (idx == 4) Layout.Alignment.ALIGN_NORMAL else Layout.Alignment.ALIGN_CENTER
                val layout = buildRtlLayout(text, paint, width - 6, align)
                canvas.save()
                canvas.translate(x + 3f, y)
                layout.draw(canvas)
                canvas.restore()
            }
        }

        fun drawDisclaimer(text: String) {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = emeraldDarkColor
                textSize = 9.5f
                typeface = urduTypeface
            }
            val layout = buildRtlLayout(text, paint, contentWidth - 20, Layout.Alignment.ALIGN_CENTER)
            val boxHeight = layout.height + 14f
            ensureSpace(boxHeight + 16f)
            cursorY += 8f
            val canvas = currentPage!!.canvas
            val rect = RectF(margin, cursorY, margin + contentWidth, cursorY + boxHeight)
            canvas.drawRoundRect(rect, 6f, 6f, Paint().apply { color = Color.rgb(0xF6, 0xEE, 0xD3) })
            canvas.drawRoundRect(rect, 6f, 6f, Paint().apply {
                color = goldColor
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
            })
            canvas.save()
            canvas.translate(margin + 10f, cursorY + 7f)
            layout.draw(canvas)
            canvas.restore()
            cursorY += boxHeight + 14f
        }

        fun drawSignatureSection() {
            val canvas = currentPage!!.canvas
            val colWidth = contentWidth / 3f
            val lineY = cursorY + 58f
            val labels = listOf("گواہ نمبر 2 کے دستخط", "گواہ نمبر 1 کے دستخط", "موصی کے دستخط")

            val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = emeraldDarkColor
                textSize = 11f
                isFakeBoldText = true
                typeface = urduTypeface
            }
            val headerLayout = buildRtlLayout("دستخط اور تصدیق", headerPaint, contentWidth, Layout.Alignment.ALIGN_NORMAL)
            canvas.save()
            canvas.translate(margin, cursorY)
            headerLayout.draw(canvas)
            canvas.restore()

            val linePaint = Paint().apply {
                color = textDark
                strokeWidth = 1f
            }
            val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 9.5f
                typeface = urduTypeface
            }

            labels.forEachIndexed { idx, label ->
                val xStart = margin + idx * colWidth + 14f
                val xEnd = margin + (idx + 1) * colWidth - 14f
                canvas.drawLine(xStart, lineY, xEnd, lineY, linePaint)

                val lLayout = buildRtlLayout(label, labelPaint, (xEnd - xStart).toInt(), Layout.Alignment.ALIGN_CENTER)
                canvas.save()
                canvas.translate(xStart, lineY + 6f)
                lLayout.draw(canvas)
                canvas.restore()

                val nameLayout = buildRtlLayout("نام / شناختی کارڈ: ____________", labelPaint, (xEnd - xStart).toInt(), Layout.Alignment.ALIGN_CENTER)
                canvas.save()
                canvas.translate(xStart, lineY + 24f)
                nameLayout.draw(canvas)
                canvas.restore()
            }

            cursorY = lineY + 50f
        }

        private fun buildRtlLayout(
            text: String,
            paint: TextPaint,
            width: Int,
            alignment: Layout.Alignment
        ): StaticLayout {
            return StaticLayout.Builder
                .obtain(text, 0, text.length, paint, width.coerceAtLeast(1))
                .setAlignment(alignment)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(2f, 1.15f)
                .setIncludePad(true)
                .build()
        }
    }
}
