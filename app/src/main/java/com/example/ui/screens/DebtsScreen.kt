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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.model.DebtItem
import com.example.model.DebtType
import com.example.model.HuqooqAllah
import com.example.ui.WirasatUiState
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.NumericText
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings

@Composable
fun DebtsScreen(
    uiState: WirasatUiState,
    onUpdateBurial: (Double) -> Unit,
    onUpdateHuqooqAllah: (HuqooqAllah) -> Unit,
    onUpsertDebt: (DebtItem) -> Unit,
    onDeleteDebt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingDebt by remember { mutableStateOf<DebtItem?>(null) }
    var showDebtDialog by remember { mutableStateOf(false) }

    var burialInput by remember {
        mutableStateOf(
            if (uiState.data.burialExpensesPkr > 0) uiState.data.burialExpensesPkr.toLong().toString() else ""
        )
    }
    var huqooqAmountInput by remember {
        mutableStateOf(
            if (uiState.data.huqooqAllah.amountPkr > 0) uiState.data.huqooqAllah.amountPkr.toLong().toString() else ""
        )
    }
    var huqooqNoteInput by remember { mutableStateOf(uiState.data.huqooqAllah.note) }

    LaunchedEffect(uiState.data.burialExpensesPkr) {
        val formatted = if (uiState.data.burialExpensesPkr > 0) uiState.data.burialExpensesPkr.toLong().toString() else ""
        if (burialInput != formatted && burialInput.toDoubleOrNull() != uiState.data.burialExpensesPkr) {
            burialInput = formatted
        }
    }

    val currentType = if (selectedTab == 0) DebtType.PAYABLE else DebtType.RECEIVABLE
    val displayedDebts = remember(uiState.data.debts, currentType) {
        uiState.data.debts.filter { it.type == currentType }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("debts_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.totalPayableBanner,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFFE590)
                            )
                            NumericText(
                                text = s.formatMoney(uiState.summary.totalBurialAndDebtsPayablePkr),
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
                                text = s.receivableDebts,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFCFF3D2)
                            )
                            NumericText(
                                text = s.formatMoney(uiState.summary.debtsReceivablePkr),
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }
                    }
                }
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SectionHeader(
                            title = s.burialTitle,
                            subtitle = s.burialSubtitle
                        )
                        OutlinedTextField(
                            value = burialInput,
                            onValueChange = { raw ->
                                val clean = raw.filter { it.isDigit() || it == '.' }
                                burialInput = clean
                                onUpdateBurial(clean.toDoubleOrNull() ?: 0.0)
                            },
                            label = { Text(s.estimatedAmountLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_burial_expense")
                        )
                    }
                }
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SectionHeader(
                            title = s.huqooqTitle,
                            subtitle = s.huqooqSubtitle
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = huqooqAmountInput,
                                onValueChange = { raw ->
                                    val clean = raw.filter { it.isDigit() || it == '.' }
                                    huqooqAmountInput = clean
                                    onUpdateHuqooqAllah(
                                        HuqooqAllah(
                                            amountPkr = clean.toDoubleOrNull() ?: 0.0,
                                            note = huqooqNoteInput
                                        )
                                    )
                                },
                                label = { Text(s.amountLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .testTag("input_huqooq_amount")
                            )
                            OutlinedTextField(
                                value = huqooqNoteInput,
                                onValueChange = { note ->
                                    huqooqNoteInput = note
                                    onUpdateHuqooqAllah(
                                        HuqooqAllah(
                                            amountPkr = huqooqAmountInput.toDoubleOrNull() ?: 0.0,
                                            note = note
                                        )
                                    )
                                },
                                label = { Text(s.detailsLabel) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1.1f)
                                    .testTag("input_huqooq_note")
                            )
                        }
                    }
                }
            }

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
                        modifier = Modifier.testTag("tab_payable_debts")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text(s.tabReceivable) },
                        modifier = Modifier.testTag("tab_receivable_debts")
                    )
                }
            }

            if (displayedDebts.isEmpty()) {
                item {
                    EmptyVaultState(
                        title = if (selectedTab == 0) s.emptyPayableTitle else s.emptyReceivableTitle,
                        subtitle = if (selectedTab == 0) s.emptyPayableSubtitle else s.emptyReceivableSubtitle
                    )
                }
            } else {
                items(displayedDebts, key = { it.id }) { debt ->
                    DebtItemCard(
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
                .testTag("fab_add_debt")
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null)
        }
    }

    if (showDebtDialog) {
        DebtEditDialog(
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
private fun DebtItemCard(
    item: DebtItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalAppStrings.current
    val isPayable = item.type == DebtType.PAYABLE
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("debt_card_${item.id}"),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.personName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isPayable) Color(0xFFFCE8E6) else MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = if (isPayable) s.badgeDeducted else s.badgeAdded,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isPayable) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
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
                IconButton(onClick = onEdit, modifier = Modifier.testTag("btn_edit_debt")) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = s.edit,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.testTag("btn_delete_debt")) {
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
private fun DebtEditDialog(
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
                    label = {
                        Text(if (type == DebtType.PAYABLE) s.creditorNameLabel else s.debtorNameLabel)
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_debt_name")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(s.phoneOptionalLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_debt_phone")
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_debt_amount")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(s.debtNoteLabel) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_debt_note")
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
                },
                modifier = Modifier.testTag("btn_save_debt")
            ) {
                Text(s.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel)
            }
        }
    )
}
