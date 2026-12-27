package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.model.EstateSummary
import com.example.model.HeirResult
import com.example.model.InheritanceCalculation
import com.example.model.InheritanceCaseType
import com.example.ui.components.NumericText
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShariaDisclaimerCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.GoldAccent
import com.example.util.FormatUtils

/**
 * میراث کے متحدہ صفحے کا آخری حصہ:
 * مکمل حساب کا خلاصہ (کل اثاثے ← قرض/تکفین ← وصیت ← خالص ترکہ) اور ہر وارث کا شرعی حصہ۔
 */
@Composable
internal fun MirathResultSection(
    summary: EstateSummary,
    calculation: InheritanceCalculation,
    onOpenPdfReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val isUrdu = s.language == AppLanguage.URDU

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mirath_result_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            title = if (isUrdu) "5. حتمی حل اور شرعی تقسیم" else "5. Final Solution & Shares",
            subtitle = if (isUrdu) {
                "مکمل ترکہ کی ترتیب اور تمام ورثاء کے حصے"
            } else {
                "Step-by-step estate deduction and legal shares"
            }
        )

        // Complete step-by-step ledger breakdown card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BreakdownLine(
                    label = if (isUrdu) "کل اثاثے (بلا امانت)" else "Total Assets (excl. trusts)",
                    value = s.formatMoney(summary.totalAssetsPkr),
                    valueColor = Color.White
                )
                BreakdownLine(
                    label = if (isUrdu) "جمع: لینے والے قرض" else "Plus: Receivable Debts",
                    value = "+ ${s.formatMoney(summary.debtsReceivablePkr)}",
                    valueColor = Color(0xFFB9F6CA)
                )
                BreakdownLine(
                    label = if (isUrdu) "منہا: تجہیز و تکفین" else "Less: Burial Expenses",
                    value = "- ${s.formatMoney(summary.burialExpensesPkr)}",
                    valueColor = Color(0xFFFFD8D4)
                )
                BreakdownLine(
                    label = if (isUrdu) "منہا: دینے والے قرض" else "Less: Payable Debts",
                    value = "- ${s.formatMoney(summary.debtsPayablePkr)}",
                    valueColor = Color(0xFFFFD8D4)
                )
                if (summary.huqooqAllahPkr > 0.0) {
                    BreakdownLine(
                        label = if (isUrdu) "منہا: حقوق اللہ (زکوٰۃ/فدیہ)" else "Less: Huqooq Allah",
                        value = "- ${s.formatMoney(summary.huqooqAllahPkr)}",
                        valueColor = Color(0xFFFFD8D4)
                    )
                }
                BreakdownLine(
                    label = if (summary.isWillExceeded) {
                        if (isUrdu) "منہا: جائز وصیت (زیادہ سے زیادہ 1/3)" else "Less: Valid Will (capped 1/3)"
                    } else {
                        if (isUrdu) "منہا: وصیت" else "Less: Valid Will"
                    },
                    value = "- ${s.formatMoney(summary.validWillAppliedPkr)}",
                    valueColor = Color(0xFFFFE590)
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.25f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.netDistributableEstate,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFFF5CC)
                        )
                        if (calculation.caseType != InheritanceCaseType.NO_HEIRS) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = GoldAccent.copy(alpha = 0.28f),
                                    border = BorderStroke(1.dp, GoldAccent)
                                ) {
                                    Text(
                                        text = s.caseTitle(calculation.caseType),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFFF5CC),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "${s.commonDenominatorLabel} ${calculation.baseDenominator}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                    NumericText(
                        text = s.formatMoney(calculation.netEstatePkr),
                        fontSize = 20.sp,
                        color = Color.White
                    )
                }

                if (calculation.caseType != InheritanceCaseType.NO_HEIRS) {
                    Text(
                        text = s.caseDescription(calculation.caseType),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        // Heirs results list
        if (calculation.results.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text(
                    text = if (isUrdu) {
                        "حل دیکھنے کے لیے اوپر کم از کم ایک وارث کی تعداد درج کریں۔"
                    } else {
                        "Add at least one heir above to calculate shares."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(18.dp)
                )
            }
        } else {
            calculation.results.forEach { result ->
                MirathHeirResultCard(result = result)
            }
        }

        if (isUrdu && calculation.notes.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = s.fiqhNoteTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    calculation.notes.forEach { note ->
                        Text(
                            text = "• $note",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        Button(
            onClick = onOpenPdfReport,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("mirath_btn_export_pdf"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        ) {
            Icon(
                imageVector = Icons.Default.PictureAsPdf,
                contentDescription = s.titlePdf,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isUrdu) "PDF تقسیم نامہ تیار / شیئر کریں" else "Generate / Share PDF Report",
                style = MaterialTheme.typography.titleSmall
            )
        }

        ShariaDisclaimerCard()
    }
}

@Composable
private fun BreakdownLine(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.weight(1f)
        )
        NumericText(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
private fun MirathHeirResultCard(result: HeirResult) {
    val s = LocalAppStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mirath_result_${result.key}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (result.isExcluded) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (result.isExcluded) {
                MaterialTheme.colorScheme.outlineVariant
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.heirNameByKey(result.key, result.count, result.urduName),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (result.isExcluded) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (result.isExcluded) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    NumericText(
                        text = if (result.isExcluded && s.language == AppLanguage.ENGLISH) {
                            "Excluded"
                        } else {
                            result.fractionText
                        },
                        fontSize = 13.5.sp,
                        color = if (result.isExcluded) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                }
            }

            if (s.language == AppLanguage.URDU && result.statusNote.isNotBlank()) {
                Text(
                    text = result.statusNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!result.isExcluded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = s.percentLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        NumericText(
                            text = FormatUtils.formatPercent(result.percentage),
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = s.perPersonLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        NumericText(
                            text = s.formatMoney(result.perPersonAmountPkr),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = s.totalLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        NumericText(
                            text = s.formatMoney(result.totalAmountPkr),
                            fontSize = 14.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
