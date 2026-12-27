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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AssetCategory
import com.example.model.AssetItem
import com.example.ui.WirasatUiState
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.NumericText
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings

@Composable
fun AssetsScreen(
    uiState: WirasatUiState,
    onUpsertAsset: (AssetItem) -> Unit,
    onDeleteAsset: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    var filterIndex by remember { mutableIntStateOf(0) }
    var editingAsset by remember { mutableStateOf<AssetItem?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    val filteredAssets = remember(uiState.data.assets, filterIndex) {
        when (filterIndex) {
            1 -> uiState.data.assets.filterNot { it.isAmanat }
            2 -> uiState.data.assets.filter { it.isAmanat }
            else -> uiState.data.assets
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("assets_screen"),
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
                                text = s.totalDistributableAssets,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFF5E6A8)
                            )
                            NumericText(
                                text = s.formatMoney(uiState.summary.totalAssetsPkr),
                                fontSize = 19.sp,
                                color = Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(40.dp)
                                .background(Color.White.copy(alpha = 0.25f))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = s.amanatsExcludedLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFFD8D4)
                            )
                            NumericText(
                                text = s.formatMoney(uiState.summary.totalAmanatPkr),
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(s.filterAll, s.filterAssets, s.filterAmanat).forEachIndexed { idx, label ->
                        FilterChip(
                            selected = filterIndex == idx,
                            onClick = { filterIndex = idx },
                            label = { Text(label) },
                            modifier = Modifier.testTag("assets_filter_$idx")
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = s.assetsListTitle,
                    subtitle = s.assetsListSubtitle
                )
            }

            if (filteredAssets.isEmpty()) {
                item {
                    EmptyVaultState(
                        title = s.emptyAssetsTitle,
                        subtitle = s.emptyAssetsSubtitle
                    )
                }
            } else {
                items(filteredAssets, key = { it.id }) { item ->
                    AssetItemCard(
                        item = item,
                        onEdit = {
                            editingAsset = item
                            showDialog = true
                        },
                        onDelete = { onDeleteAsset(item.id) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingAsset = null
                showDialog = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("fab_add_asset")
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = s.addAssetTitle)
        }
    }

    if (showDialog) {
        AssetEditDialog(
            initial = editingAsset,
            onDismiss = { showDialog = false },
            onSave = { saved ->
                onUpsertAsset(saved)
                showDialog = false
            }
        )
    }
}

@Composable
private fun AssetItemCard(
    item: AssetItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalAppStrings.current
    val icon = categoryIcon(item.category)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("asset_card_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isAmanat) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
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
                    .background(
                        if (item.isAmanat) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = s.categoryLabel(item.category),
                    tint = if (item.isAmanat) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = s.categoryLabel(item.category),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (item.isAmanat) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = s.amanatBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (item.description.isNotBlank()) {
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                NumericText(
                    text = s.formatMoney(item.valuePkr),
                    fontSize = 15.sp,
                    color = if (item.isAmanat) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            }
            Column {
                IconButton(onClick = onEdit, modifier = Modifier.testTag("btn_edit_asset")) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = s.edit,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.testTag("btn_delete_asset")) {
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
private fun AssetEditDialog(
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
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = s.selectCategory,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_asset_desc")
                )

                OutlinedTextField(
                    value = valueText,
                    onValueChange = {
                        valueText = it.filter { ch -> ch.isDigit() || ch == '.' }
                        errorText = null
                    },
                    label = { Text(s.estimatedValueLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_asset_value")
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.amanatToggleTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = s.amanatToggleSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Switch(
                            checked = isAmanat,
                            onCheckedChange = { isAmanat = it },
                            modifier = Modifier.testTag("switch_asset_amanat")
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
                            id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                            category = category,
                            description = description.trim(),
                            valuePkr = value,
                            isAmanat = isAmanat
                        )
                    )
                },
                modifier = Modifier.testTag("btn_save_asset")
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

private fun categoryIcon(category: AssetCategory): ImageVector = when (category) {
    AssetCategory.CASH -> Icons.Default.Payments
    AssetCategory.BANK -> Icons.Default.AccountBalance
    AssetCategory.GOLD_SILVER -> Icons.Default.WorkspacePremium
    AssetCategory.PROPERTY -> Icons.Default.HomeWork
    AssetCategory.BUSINESS -> Icons.Default.BusinessCenter
    AssetCategory.OTHER -> Icons.Default.Inventory2
}
