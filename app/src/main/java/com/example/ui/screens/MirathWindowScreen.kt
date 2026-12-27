package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.model.AssetItem
import com.example.model.DebtItem
import com.example.model.DebtType
import com.example.model.DeceasedGender
import com.example.model.HeirsInput
import com.example.model.HuqooqAllah
import com.example.model.WillItem
import com.example.ui.WirasatUiState
import com.example.ui.components.HeirCounterRow
import com.example.ui.components.NumericText
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.GoldAccent

/**
 * ونڈو 3: مکمل متحدہ میراث / وراثت کی تقسیم صفحہ۔
 * تمام مراحل بغیر کسی الگ ٹیب یا ذیلی ونڈو کے ایک ہی اسکرول ہونے والے صفحے پر بالترتیب:
 * 1. کل اثاثے (مع امانت الگ)
 * 2. تجہیز و تکفین اور قرضے (دینے والے اور لینے والے قرض)
 * 3. وصیت (زیادہ سے زیادہ 1/3 حد کی جانچ کے ساتھ)
 * 4. ورثاء کی تفصیل
 * 5. حتمی حل اور شرعی تقسیم (+ PDF رپورٹ)
 */
@Composable
fun MirathWindowScreen(
    uiState: WirasatUiState,
    onUpsertAsset: (AssetItem) -> Unit,
    onDeleteAsset: (String) -> Unit,
    onUpdateBurial: (Double) -> Unit,
    onUpdateHuqooqAllah: (HuqooqAllah) -> Unit,
    onUpsertMirathDebt: (DebtItem) -> Unit,
    onDeleteMirathDebt: (String) -> Unit,
    onUpsertMirathWill: (WillItem) -> Unit,
    onDeleteMirathWill: (String) -> Unit,
    onUpdateHeirs: (HeirsInput) -> Unit,
    onOpenPdfReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val isUrdu = s.language == AppLanguage.URDU
    val summary = uiState.summary
    val data = uiState.data
    val input = data.heirsInput

    var editingAsset by remember { mutableStateOf<AssetItem?>(null) }
    var showAssetDialog by remember { mutableStateOf(false) }

    var editingDebt by remember { mutableStateOf<DebtItem?>(null) }
    var newDebtDefaultType by remember { mutableStateOf(DebtType.PAYABLE) }
    var showDebtDialog by remember { mutableStateOf(false) }

    var editingWill by remember { mutableStateOf<WillItem?>(null) }
    var showWillDialog by remember { mutableStateOf(false) }

    var burialText by remember(data.burialExpensesPkr) {
        mutableStateOf(if (data.burialExpensesPkr > 0) data.burialExpensesPkr.toLong().toString() else "")
    }
    var huqooqText by remember(data.huqooqAllah.amountPkr) {
        mutableStateOf(if (data.huqooqAllah.amountPkr > 0) data.huqooqAllah.amountPkr.toLong().toString() else "")
    }

    val payableDebts = remember(data.debts) { data.debts.filter { it.type == DebtType.PAYABLE } }
    val receivableDebts = remember(data.debts) { data.debts.filter { it.type == DebtType.RECEIVABLE } }

    val willRatio = if (summary.maxAllowedWillPkr > 0.0) {
        (summary.totalWillEnteredPkr / summary.maxAllowedWillPkr).toFloat().coerceIn(0f, 1f)
    } else 0f

    val hasFather = input.father > 0
    val hasMother = input.mother > 0
    val hasSon = input.sons > 0
    val hasActiveGrandfather = !hasFather && input.grandfather > 0
    val siblingsEnabled = !hasFather && !hasActiveGrandfather && !hasSon

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("mirath_window_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Quick live overview strip
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isUrdu) "قابلِ تقسیم خالص ترکہ" else "Net Distributable Estate",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFF5E6A8)
                        )
                        NumericText(
                            text = s.formatMoney(summary.netDistributableEstatePkr),
                            fontSize = 19.sp,
                            color = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isUrdu) "نیچے مکمل حل دیکھیں" else "Solution below",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFF5CC)
                        )
                    }
                }
            }
        }

        // =====================================================================
        // 1. کل اثاثے (Total Assets)
        // =====================================================================
        item {
            SectionHeader(
                title = if (isUrdu) "1. کل اثاثے" else "1. Total Assets",
                subtitle = if (isUrdu) "نقدی، سونا چاندی، جائداد، بینک بیلنس (امانت الگ)" else "Cash, gold, property, bank balance",
                trailing = {
                    FilledTonalButton(
                        onClick = {
                            editingAsset = null
                            showAssetDialog = true
                        },
                        modifier = Modifier.testTag("mirath_btn_add_asset")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isUrdu) "شامل کریں" else "Add")
                    }
                }
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.totalDistributableAssets,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        NumericText(
                            text = s.formatMoney(summary.totalAssetsPkr),
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (summary.totalAmanatPkr > 0.0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = s.amanatsExcludedLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            NumericText(
                                text = s.formatMoney(summary.totalAmanatPkr),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (data.assets.isEmpty()) {
                        EmptyInlineHint(
                            if (isUrdu) "ابھی کوئی اثاثہ درج نہیں۔ اوپر 'شامل کریں' دبائیں۔"
                            else "No assets added yet. Tap 'Add' above."
                        )
                    } else {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        data.assets.forEachIndexed { idx, asset ->
                            CompactEntryRow(
                                title = asset.description,
                                subtitle = s.categoryLabel(asset.category),
                                badge = if (asset.isAmanat) s.amanatBadge else null,
                                amount = s.formatMoney(asset.valuePkr),
                                amountColor = if (asset.isAmanat) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                                onEdit = {
                                    editingAsset = asset
                                    showAssetDialog = true
                                },
                                onDelete = { onDeleteAsset(asset.id) }
                            )
                            if (idx < data.assets.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }
        }

        // =====================================================================
        // 2. قرضے اور تجہیز و تکفین (Burial + Payable + Receivable Debts)
        // =====================================================================
        item {
            SectionHeader(
                title = if (isUrdu) "2. تجہیز و تکفین اور قرضے" else "2. Burial & Debts",
                subtitle = if (isUrdu) "دینے والے قرض منہا ہوں گے، لینے والے قرض شامل ہوں گے" else "Payable deducted, receivable added"
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = burialText,
                        onValueChange = { raw ->
                            val clean = raw.filter { it.isDigit() || it == '.' }
                            burialText = clean
                            onUpdateBurial(clean.toDoubleOrNull() ?: 0.0)
                        },
                        label = { Text(s.burialTitle) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mirath_burial_input")
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Payable debts subsection
                    DebtSubsection(
                        title = if (isUrdu) "دینے والے قرض (واجب الادا)" else "Debts Payable",
                        totalText = s.formatMoney(summary.debtsPayablePkr),
                        totalColor = MaterialTheme.colorScheme.error,
                        items = payableDebts,
                        emptyText = if (isUrdu) "کوئی واجب الادا قرض درج نہیں" else "No payable debts",
                        addTag = "mirath_btn_add_payable",
                        onAdd = {
                            editingDebt = null
                            newDebtDefaultType = DebtType.PAYABLE
                            showDebtDialog = true
                        },
                        onEdit = {
                            editingDebt = it
                            newDebtDefaultType = DebtType.PAYABLE
                            showDebtDialog = true
                        },
                        onDelete = onDeleteMirathDebt
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Receivable debts subsection
                    DebtSubsection(
                        title = if (isUrdu) "لینے والے قرض (ترکہ میں شامل)" else "Debts Receivable",
                        totalText = s.formatMoney(summary.debtsReceivablePkr),
                        totalColor = MaterialTheme.colorScheme.primary,
                        items = receivableDebts,
                        emptyText = if (isUrdu) "کوئی لینے والا قرض درج نہیں" else "No receivable debts",
                        addTag = "mirath_btn_add_receivable",
                        onAdd = {
                            editingDebt = null
                            newDebtDefaultType = DebtType.RECEIVABLE
                            showDebtDialog = true
                        },
                        onEdit = {
                            editingDebt = it
                            newDebtDefaultType = DebtType.RECEIVABLE
                            showDebtDialog = true
                        },
                        onDelete = onDeleteMirathDebt
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    OutlinedTextField(
                        value = huqooqText,
                        onValueChange = { raw ->
                            val clean = raw.filter { it.isDigit() || it == '.' }
                            huqooqText = clean
                            onUpdateHuqooqAllah(data.huqooqAllah.copy(amountPkr = clean.toDoubleOrNull() ?: 0.0))
                        },
                        label = {
                            Text(if (isUrdu) "اختیاری: حقوق اللہ (زکوٰۃ / فدیہ)" else "Optional: Huqooq Allah (Zakat/Fidya)")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mirath_huqooq_input")
                    )
                }
            }
        }

        // =====================================================================
        // 3. وصیت (Will — max 1/3 limit)
        // =====================================================================
        item {
            SectionHeader(
                title = if (isUrdu) "3. وصیت (زیادہ سے زیادہ 1/3)" else "3. Will (Max 1/3 Limit)",
                subtitle = if (isUrdu) "تکفین و قرض کے بعد باقی ترکہ کا ایک تہائی" else "Up to one-third after burial & debts",
                trailing = {
                    FilledTonalButton(
                        onClick = {
                            editingWill = null
                            showWillDialog = true
                        },
                        modifier = Modifier.testTag("mirath_btn_add_will")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isUrdu) "شامل کریں" else "Add")
                    }
                }
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (summary.isWillExceeded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isUrdu) "جائز حد (1/3):" else "Max Allowed (1/3):",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        NumericText(
                            text = s.formatMoney(summary.maxAllowedWillPkr),
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = s.totalWillEntered,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        NumericText(
                            text = s.formatMoney(summary.totalWillEnteredPkr),
                            fontSize = 15.sp,
                            color = if (summary.isWillExceeded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }
                    if (summary.maxAllowedWillPkr > 0.0) {
                        LinearProgressIndicator(
                            progress = { willRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = if (summary.isWillExceeded) MaterialTheme.colorScheme.error else GoldAccent,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                    if (summary.isWillExceeded) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WarningAmber,
                                    contentDescription = s.willExceededTitle,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = s.willExceededBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    if (data.wills.isEmpty()) {
                        EmptyInlineHint(
                            if (isUrdu) "کوئی وصیت درج نہیں (اختیاری)"
                            else "No will entries (optional)"
                        )
                    } else {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        data.wills.forEachIndexed { idx, item ->
                            CompactEntryRow(
                                title = item.purposeOrName,
                                subtitle = item.note.ifBlank { null },
                                badge = null,
                                amount = s.formatMoney(item.amountPkr),
                                amountColor = MaterialTheme.colorScheme.primary,
                                onEdit = {
                                    editingWill = item
                                    showWillDialog = true
                                },
                                onDelete = { onDeleteMirathWill(item.id) }
                            )
                            if (idx < data.wills.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }
        }

        // =====================================================================
        // 4. ورثاء کی تفصیل (Heirs)
        // =====================================================================
        item {
            SectionHeader(
                title = if (isUrdu) "4. ورثاء کی تفصیل" else "4. Heirs",
                subtitle = if (isUrdu) "متوفی کی جنس اور تمام قریبی ورثاء منتخب کریں" else "Select gender and surviving heirs"
            )
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                DeceasedGender.entries.forEachIndexed { index, gender ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = DeceasedGender.entries.size
                        ),
                        selected = input.gender == gender,
                        onClick = {
                            val updated = if (gender == DeceasedGender.MALE) {
                                input.copy(gender = gender, husband = 0)
                            } else {
                                input.copy(gender = gender, wives = 0)
                            }
                            onUpdateHeirs(updated)
                        },
                        modifier = Modifier.testTag("mirath_gender_${gender.name.lowercase()}")
                    ) { Text(s.genderLabel(gender)) }
                }
            }
        }

        item {
            val siblingBlockNote = buildString {
                val reasons = mutableListOf<String>()
                if (hasSon) reasons.add(s.blockerSon)
                if (hasFather) reasons.add(s.blockerFather)
                if (hasActiveGrandfather) reasons.add(s.blockerGrandfather)
                append(reasons.joinToString(" / "))
                append(s.blockedBySuffix)
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (input.gender == DeceasedGender.MALE) {
                    HeirCounterRow(
                        label = s.heirWives,
                        subtitle = s.heirWivesSub,
                        count = input.wives,
                        maxCount = 4,
                        onDecrement = { onUpdateHeirs(input.copy(wives = (input.wives - 1).coerceAtLeast(0))) },
                        onIncrement = { onUpdateHeirs(input.copy(wives = (input.wives + 1).coerceAtMost(4))) },
                        testTagPrefix = "mirath_heir_wives"
                    )
                } else {
                    HeirCounterRow(
                        label = s.heirHusband,
                        subtitle = s.heirZeroOrOne,
                        count = input.husband,
                        maxCount = 1,
                        onDecrement = { onUpdateHeirs(input.copy(husband = 0)) },
                        onIncrement = { onUpdateHeirs(input.copy(husband = 1)) },
                        testTagPrefix = "mirath_heir_husband"
                    )
                }
                HeirCounterRow(
                    label = s.heirFather,
                    subtitle = s.heirZeroOrOne,
                    count = input.father,
                    maxCount = 1,
                    onDecrement = { onUpdateHeirs(input.copy(father = 0)) },
                    onIncrement = { onUpdateHeirs(input.copy(father = 1)) },
                    testTagPrefix = "mirath_heir_father"
                )
                HeirCounterRow(
                    label = s.heirMother,
                    subtitle = s.heirZeroOrOne,
                    count = input.mother,
                    maxCount = 1,
                    onDecrement = { onUpdateHeirs(input.copy(mother = 0)) },
                    onIncrement = { onUpdateHeirs(input.copy(mother = 1)) },
                    testTagPrefix = "mirath_heir_mother"
                )
                HeirCounterRow(
                    label = s.heirSons,
                    subtitle = s.heirSonsSub,
                    count = input.sons,
                    maxCount = 20,
                    onDecrement = { onUpdateHeirs(input.copy(sons = (input.sons - 1).coerceAtLeast(0))) },
                    onIncrement = { onUpdateHeirs(input.copy(sons = input.sons + 1)) },
                    testTagPrefix = "mirath_heir_sons"
                )
                HeirCounterRow(
                    label = s.heirDaughters,
                    subtitle = if (hasSon) s.heirDaughtersWithSon else s.heirDaughtersNoSon,
                    count = input.daughters,
                    maxCount = 20,
                    onDecrement = { onUpdateHeirs(input.copy(daughters = (input.daughters - 1).coerceAtLeast(0))) },
                    onIncrement = { onUpdateHeirs(input.copy(daughters = input.daughters + 1)) },
                    testTagPrefix = "mirath_heir_daughters"
                )
                HeirCounterRow(
                    label = s.heirGrandfather,
                    count = input.grandfather,
                    maxCount = 1,
                    enabled = !hasFather,
                    disabledNote = s.blockedByFather,
                    onDecrement = { onUpdateHeirs(input.copy(grandfather = 0)) },
                    onIncrement = { onUpdateHeirs(input.copy(grandfather = 1)) },
                    testTagPrefix = "mirath_heir_grandfather"
                )
                HeirCounterRow(
                    label = s.heirGrandmother,
                    count = input.grandmother,
                    maxCount = 1,
                    enabled = !hasMother && !hasFather,
                    disabledNote = if (hasMother) s.blockedByMother else s.blockedByFatherHanafi,
                    onDecrement = { onUpdateHeirs(input.copy(grandmother = 0)) },
                    onIncrement = { onUpdateHeirs(input.copy(grandmother = 1)) },
                    testTagPrefix = "mirath_heir_grandmother"
                )
                HeirCounterRow(
                    label = s.heirBrothers,
                    count = input.brothers,
                    maxCount = 20,
                    enabled = siblingsEnabled,
                    disabledNote = siblingBlockNote,
                    onDecrement = { onUpdateHeirs(input.copy(brothers = (input.brothers - 1).coerceAtLeast(0))) },
                    onIncrement = { onUpdateHeirs(input.copy(brothers = input.brothers + 1)) },
                    testTagPrefix = "mirath_heir_brothers"
                )
                HeirCounterRow(
                    label = s.heirSisters,
                    count = input.sisters,
                    maxCount = 20,
                    enabled = siblingsEnabled,
                    disabledNote = siblingBlockNote,
                    onDecrement = { onUpdateHeirs(input.copy(sisters = (input.sisters - 1).coerceAtLeast(0))) },
                    onIncrement = { onUpdateHeirs(input.copy(sisters = input.sisters + 1)) },
                    testTagPrefix = "mirath_heir_sisters"
                )
            }
        }

        // =====================================================================
        // 5. حتمی حل اور شرعی تقسیم (Result / Solution at the bottom)
        // =====================================================================
        item {
            Spacer(modifier = Modifier.height(6.dp))
            MirathResultSection(
                summary = summary,
                calculation = uiState.calculation,
                onOpenPdfReport = onOpenPdfReport
            )
        }
    }

    if (showAssetDialog) {
        MirathAssetDialog(
            initial = editingAsset,
            onDismiss = { showAssetDialog = false },
            onSave = {
                onUpsertAsset(it)
                showAssetDialog = false
            }
        )
    }

    if (showDebtDialog) {
        MirathDebtDialog(
            initial = editingDebt,
            defaultType = newDebtDefaultType,
            onDismiss = { showDebtDialog = false },
            onSave = {
                onUpsertMirathDebt(it)
                showDebtDialog = false
            }
        )
    }

    if (showWillDialog) {
        val currentEditingAmount = editingWill?.amountPkr ?: 0.0
        val remaining = (summary.maxAllowedWillPkr - (summary.totalWillEnteredPkr - currentEditingAmount)).coerceAtLeast(0.0)
        MirathWillDialog(
            initial = editingWill,
            maxRemainingWillPkr = remaining,
            onDismiss = { showWillDialog = false },
            onSave = {
                onUpsertMirathWill(it)
                showWillDialog = false
            }
        )
    }
}

@Composable
private fun DebtSubsection(
    title: String,
    totalText: String,
    totalColor: Color,
    items: List<DebtItem>,
    emptyText: String,
    addTag: String,
    onAdd: () -> Unit,
    onEdit: (DebtItem) -> Unit,
    onDelete: (String) -> Unit
) {
    val s = LocalAppStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                NumericText(
                    text = totalText,
                    fontSize = 14.5.sp,
                    color = totalColor
                )
            }
            FilledTonalButton(
                onClick = onAdd,
                modifier = Modifier.testTag(addTag)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (s.language == AppLanguage.URDU) "شامل" else "Add")
            }
        }
        if (items.isEmpty()) {
            EmptyInlineHint(emptyText)
        } else {
            items.forEachIndexed { idx, debt ->
                CompactEntryRow(
                    title = debt.personName,
                    subtitle = debt.note.ifBlank { debt.phoneNumber.ifBlank { null } },
                    badge = null,
                    amount = s.formatMoney(debt.amountPkr),
                    amountColor = totalColor,
                    onEdit = { onEdit(debt) },
                    onDelete = { onDelete(debt.id) }
                )
                if (idx < items.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
private fun CompactEntryRow(
    title: String,
    subtitle: String?,
    badge: String?,
    amount: String,
    amountColor: Color,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalAppStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (badge != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            NumericText(
                text = amount,
                fontSize = 14.sp,
                color = amountColor
            )
        }
        IconButton(onClick = onEdit) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = s.edit,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = s.delete,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun EmptyInlineHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}
