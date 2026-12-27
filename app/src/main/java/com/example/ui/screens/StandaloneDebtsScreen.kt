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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.model.DebtItem
import com.example.model.DebtType
import com.example.model.StandaloneDebtsData
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.NumericText
import com.example.ui.i18n.LocalAppStrings

/**
 * ونڈو 1: مستقل قرض کھاتہ (صرف قرض کے لینے اور دینے کے معاملات کے لیے)۔
 * اس کا وصیت یا میراث کی تقسیم کے ساتھ کوئی تعلق نہیں ہے۔
 */
@Composable
fun StandaloneDebtsScreen(
    debtsData: StandaloneDebtsData,
    onUpsertDebt: (DebtItem) -> Unit,
    onDeleteDebt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val isUrdu = s.language == AppLanguage.URDU

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Payable, 1 = Receivable
    var editingDebt by remember { mutableStateOf<DebtItem?>(null) }
    var showDebtDialog by remember { mutableStateOf(false) }

    val currentType = if (selectedTab == 0) DebtType.PAYABLE else DebtType.RECEIVABLE
    val displayedDebts = remember(debtsData.debts, currentType) {
        debtsData.debts.filter { it.type == currentType }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("standalone_debts_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Summary Totals (ONLY for standalone debts)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isUrdu) "دینے والے قرض (ذمہ)" else "Total Payable",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFFFD8D4)
                                )
                                NumericText(
                                    text = s.formatMoney(debtsData.totalPayablePkr),
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(38.dp)
                                    .background(Color.White.copy(alpha = 0.25f))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isUrdu) "لینے والے قرض (وصول)" else "Total Receivable",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFCFF3D2)
                                )
                                NumericText(
                                    text = s.formatMoney(debtsData.totalReceivablePkr),
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.22f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isUrdu) "خالص فرق (لینے − دینے)" else "Net Balance",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFF5E6A8)
                                )
                                NumericText(
                                    text = s.formatMoney(debtsData.netDifferencePkr),
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Tabs
            item {
                SecondaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(s.tabPayable) },
                        modifier = Modifier.testTag("standalone_tab_payable")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text(s.tabReceivable) },
                        modifier = Modifier.testTag("standalone_tab_receivable")
                    )
                }
            }

            if (displayedDebts.isEmpty()) {
                item {
                    EmptyVaultState(
                        title = if (selectedTab == 0) s.emptyPayableTitle else s.emptyReceivableTitle,
                        subtitle = if (isUrdu) {
                            "قرض کا مستقل ریکارڈ ہمیشہ کے لیے محفوظ رکھنے کے لیے نیچے (+) بٹن دبائیں۔"
                        } else {
                            "Tap (+) below to save a permanent debt record."
                        }
                    )
                }
            } else {
                items(displayedDebts, key = { it.id }) { debt ->
                    StandaloneDebtCard(
                        item = debt,
                        onEdit = {
                            editingDebt = debt
                            showDebtDialog = true
                        },
                        onDelete = { onDeleteDebt(debt.id) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingDebt = null
                showDebtDialog = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("fab_add_standalone_debt")
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null)
        }
    }

    if (showDebtDialog) {
        StandaloneDebtDialog(
            defaultType = currentType,
            initial = editingDebt,
            onDismiss = { showDebtDialog = false },
            onSave = { saved ->
                onUpsertDebt(saved)
                showDebtDialog = false
            }
        )
    }
}

@Composable
private fun StandaloneDebtCard(
    item: DebtItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalAppStrings.current
    val isPayable = item.type == DebtType.PAYABLE
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.personName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (item.phoneNumber.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        NumericText(
                            text = item.phoneNumber,
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (item.note.isNotBlank()) {
                    Text(
                        text = item.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                NumericText(
                    text = s.formatMoney(item.amountPkr),
                    fontSize = 15.5.sp,
                    color = if (isPayable) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
                )
            }
            Column {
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
    }
}

@Composable
private fun StandaloneDebtDialog(
    defaultType: DebtType,
    initial: DebtItem?,
    onDismiss: () -> Unit,
    onSave: (DebtItem) -> Unit
) {
    val s = LocalAppStrings.current
    var personName by remember { mutableStateOf(initial?.personName ?: "") }
    var phone by remember { mutableStateOf(initial?.phoneNumber ?: "") }
    var amountText by remember {
        mutableStateOf(
            if (initial != null && initial.amountPkr > 0) initial.amountPkr.toLong().toString() else ""
        )
    }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }
    val type = initial?.type ?: defaultType

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (type == DebtType.PAYABLE) s.tabPayable else s.tabReceivable,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = personName,
                    onValueChange = {
                        personName = it
                        errorText = null
                    },
                    label = { Text(if (type == DebtType.PAYABLE) s.creditorNameLabel else s.debtorNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(s.phoneOptionalLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it.filter { ch -> ch.isDigit() || ch == '.' }
                        errorText = null
                    },
                    label = { Text(s.amountLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(s.debtNoteLabel) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    if (personName.isBlank()) {
                        errorText = s.errorRequiredName
                        return@Button
                    }
                    if (amount == null || amount <= 0.0) {
                        errorText = s.errorInvalidAmount
                        return@Button
                    }
                    onSave(
                        DebtItem(
                            id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                            type = type,
                            personName = personName.trim(),
                            phoneNumber = phone.trim(),
                            amountPkr = amount,
                            note = note.trim()
                        )
                    )
                }
            ) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}
