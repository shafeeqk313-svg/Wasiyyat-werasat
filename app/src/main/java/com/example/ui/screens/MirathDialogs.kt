package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.model.AssetCategory
import com.example.model.AssetItem
import com.example.model.DebtItem
import com.example.model.DebtType
import com.example.model.WillItem
import com.example.ui.i18n.LocalAppStrings
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MirathAssetDialog(
    initial: AssetItem?,
    onDismiss: () -> Unit,
    onSave: (AssetItem) -> Unit
) {
    val s = LocalAppStrings.current
    var category by remember { mutableStateOf(initial?.category ?: AssetCategory.CASH) }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var valueText by remember {
        mutableStateOf(
            if (initial != null && initial.valuePkr > 0) initial.valuePkr.toLong().toString() else ""
        )
    }
    var isAmanat by remember { mutableStateOf(initial?.isAmanat ?: false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) s.addAssetTitle else s.editAssetTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = s.selectCategory,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    AssetCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(s.categoryLabel(cat), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(s.assetDescLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mirath_asset_desc_input")
                )
                OutlinedTextField(
                    value = valueText,
                    onValueChange = {
                        valueText = it.filter { ch -> ch.isDigit() || ch == '.' }
                        errorText = null
                    },
                    label = { Text(s.estimatedValueLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mirath_asset_value_input")
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.amanatToggleTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = s.amanatToggleSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Switch(
                            checked = isAmanat,
                            onCheckedChange = { isAmanat = it },
                            modifier = Modifier.testTag("mirath_asset_amanat_switch")
                        )
                    }
                }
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
                    val value = valueText.toDoubleOrNull()
                    if (value == null || value <= 0.0) {
                        errorText = s.errorInvalidAmount
                        return@Button
                    }
                    onSave(
                        AssetItem(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            category = category,
                            description = description.trim().ifBlank { s.categoryLabel(category) },
                            valuePkr = value,
                            isAmanat = isAmanat
                        )
                    )
                },
                modifier = Modifier.testTag("mirath_asset_save_btn")
            ) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@Composable
internal fun MirathDebtDialog(
    initial: DebtItem?,
    defaultType: DebtType,
    onDismiss: () -> Unit,
    onSave: (DebtItem) -> Unit
) {
    val s = LocalAppStrings.current
    val isUrdu = s.language == AppLanguage.URDU
    val debtType = initial?.type ?: defaultType
    var personName by remember { mutableStateOf(initial?.personName ?: "") }
    var phone by remember { mutableStateOf(initial?.phoneNumber ?: "") }
    var amountText by remember {
        mutableStateOf(
            if (initial != null && initial.amountPkr > 0) initial.amountPkr.toLong().toString() else ""
        )
    }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val titleText = when {
        initial == null && debtType == DebtType.PAYABLE -> if (isUrdu) "دینے والا قرض شامل کریں" else "Add Payable Debt"
        initial == null && debtType == DebtType.RECEIVABLE -> if (isUrdu) "لینے والا قرض شامل کریں" else "Add Receivable Debt"
        debtType == DebtType.PAYABLE -> if (isUrdu) "دینے والے قرض میں ترمیم" else "Edit Payable Debt"
        else -> if (isUrdu) "لینے والے قرض میں ترمیم" else "Edit Receivable Debt"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = personName,
                    onValueChange = {
                        personName = it
                        errorText = null
                    },
                    label = {
                        Text(if (debtType == DebtType.PAYABLE) s.creditorNameLabel else s.debtorNameLabel)
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mirath_debt_name_input")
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
                        .testTag("mirath_debt_amount_input")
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
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            type = debtType,
                            personName = personName.trim(),
                            phoneNumber = phone.trim(),
                            amountPkr = amount,
                            note = note.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("mirath_debt_save_btn")
            ) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MirathWillDialog(
    initial: WillItem?,
    maxRemainingWillPkr: Double,
    onDismiss: () -> Unit,
    onSave: (WillItem) -> Unit
) {
    val s = LocalAppStrings.current
    var purpose by remember { mutableStateOf(initial?.purposeOrName ?: "") }
    var amountText by remember {
        mutableStateOf(
            if (initial != null && initial.amountPkr > 0) initial.amountPkr.toLong().toString() else ""
        )
    }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val willExceed = maxRemainingWillPkr >= 0.0 && parsedAmount > maxRemainingWillPkr + 0.01

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) s.addWillTitle else s.editWillTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (maxRemainingWillPkr > 0.0) {
                    Text(
                        text = "${s.remainingWillCapacity}: ${s.formatMoney(maxRemainingWillPkr)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    s.willSuggestions.forEach { suggestion ->
                        SuggestionChip(
                            onClick = { purpose = suggestion },
                            label = { Text(suggestion, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = purpose,
                    onValueChange = {
                        purpose = it
                        errorText = null
                    },
                    label = { Text(s.willPurposeLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mirath_will_purpose_input")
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
                        .testTag("mirath_will_amount_input")
                )
                if (willExceed && parsedAmount > 0.0 && maxRemainingWillPkr > 0.0) {
                    Text(
                        text = s.willWarningInline,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(s.noteOptionalLabel) },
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
                    if (purpose.isBlank()) {
                        errorText = s.errorRequiredPurpose
                        return@Button
                    }
                    if (amount == null || amount <= 0.0) {
                        errorText = s.errorInvalidAmount
                        return@Button
                    }
                    onSave(
                        WillItem(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            purposeOrName = purpose.trim(),
                            amountPkr = amount,
                            note = note.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("mirath_will_save_btn")
            ) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}
