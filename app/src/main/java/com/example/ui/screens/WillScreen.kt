package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WillItem
import com.example.ui.WirasatUiState
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.NumericText
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.GoldAccent

@Composable
fun WillScreen(
    uiState: WirasatUiState,
    onUpsertWill: (WillItem) -> Unit,
    onDeleteWill: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val summary = uiState.summary
    var editingWill by remember { mutableStateOf<WillItem?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    val ratio = if (summary.maxAllowedWillPkr > 0.0) {
        (summary.totalWillEnteredPkr / summary.maxAllowedWillPkr).toFloat().coerceIn(0f, 1f)
    } else if (summary.totalWillEnteredPkr > 0.0) {
        1f
    } else {
        0f
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("will_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = s.willBannerTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFFE590)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = s.remainingAfterDebts,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                NumericText(
                                    text = s.formatMoney(summary.remainingAfterDebtsPkr),
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = s.maxWill33,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFFFE590)
                                )
                                NumericText(
                                    text = s.formatMoney(summary.maxAllowedWillPkr),
                                    fontSize = 17.sp,
                                    color = Color.White
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = if (summary.isWillExceeded) Color(0xFFFF8A80) else GoldAccent,
                            trackColor = Color.White.copy(alpha = 0.22f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = s.totalWillEntered,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            NumericText(
                                text = s.formatMoney(summary.totalWillEnteredPkr),
                                fontSize = 14.5.sp,
                                color = if (summary.isWillExceeded) Color(0xFFFFD8D4) else Color(0xFFFFE590)
                            )
                        }
                    }
                }
            }

            if (summary.isWillExceeded) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("will_exceeded_warning"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.error)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = s.willExceededTitle,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = s.willExceededTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "${s.willExceededBody} ${s.willAppliedPrefix} ${s.formatMoney(summary.validWillAppliedPkr)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = s.willRuleNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            item {
                SectionHeader(
                    title = s.willListTitle,
                    subtitle = s.willListSubtitle
                )
            }

            if (uiState.data.wills.isEmpty()) {
                item {
                    EmptyVaultState(
                        title = s.emptyWillTitle,
                        subtitle = s.emptyWillSubtitle
                    )
                }
            } else {
                items(uiState.data.wills, key = { it.id }) { item ->
                    WillItemCard(
                        item = item,
                        onEdit = {
                            editingWill = item
                            showDialog = true
                        },
                        onDelete = { onDeleteWill(item.id) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingWill = null
                showDialog = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("fab_add_will")
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = s.addWillTitle)
        }
    }

    if (showDialog) {
        WillEditDialog(
            initial = editingWill,
            maxAllowedRemaining = (summary.maxAllowedWillPkr -
                (summary.totalWillEnteredPkr - (editingWill?.amountPkr ?: 0.0))).coerceAtLeast(0.0),
            onDismiss = { showDialog = false },
            onSave = { saved ->
                onUpsertWill(saved)
                showDialog = false
            }
        )
    }
}

@Composable
private fun WillItemCard(
    item: WillItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalAppStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("will_card_${item.id}"),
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
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.VolunteerActivism,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.purposeOrName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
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
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Column {
                IconButton(onClick = onEdit, modifier = Modifier.testTag("btn_edit_will")) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = s.edit,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.testTag("btn_delete_will")) {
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WillEditDialog(
    initial: WillItem?,
    maxAllowedRemaining: Double,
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

    val entered = amountText.toDoubleOrNull() ?: 0.0
    val exceedsRemaining = entered > maxAllowedRemaining + 0.01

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
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${s.remainingWillCapacity} ${s.formatMoney(maxAllowedRemaining)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )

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
                        .testTag("input_will_purpose")
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it.filter { ch -> ch.isDigit() || ch == '.' }
                        errorText = null
                    },
                    label = { Text(s.amountLabel) },
                    singleLine = true,
                    isError = exceedsRemaining,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_will_amount")
                )

                if (exceedsRemaining) {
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_will_note")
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
                            id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                            purposeOrName = purpose.trim(),
                            amountPkr = amount,
                            note = note.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("btn_save_will")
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
