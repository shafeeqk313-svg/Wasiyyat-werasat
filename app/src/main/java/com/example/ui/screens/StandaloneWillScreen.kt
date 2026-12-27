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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppLanguage
import com.example.model.StandaloneWillData
import com.example.model.WillItem
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.NumericText
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.WillGuideContent
import com.example.ui.theme.GoldAccent

/**
 * ونڈو 2: مستقل وصیت ماڈیول۔
 * سب سے اوپر «وصیت کے بارے میں اسلامی احکام» پن کیا گیا ہے، جس پر کلک کرنے سے
 * مختصر احکام اور نیچے «وصیت کے بارے میں تفصیل» کے عنوان کے تحت مفتی محمد نجیب قاسمی سنبھلی کا مکمل مضمون کھلتا ہے۔
 */
@Composable
fun StandaloneWillScreen(
    willData: StandaloneWillData,
    onUpdateReferenceEstate: (Double) -> Unit,
    onUpdateGeneralNote: (String) -> Unit,
    onUpsertWill: (WillItem) -> Unit,
    onDeleteWill: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val isUrdu = s.language == AppLanguage.URDU

    var showInfoReader by remember { mutableStateOf(false) }
    var editingWill by remember { mutableStateOf<WillItem?>(null) }
    var showWillDialog by remember { mutableStateOf(false) }

    var refEstateText by remember(willData.referenceEstatePkr) {
        mutableStateOf(
            if (willData.referenceEstatePkr > 0) willData.referenceEstatePkr.toLong().toString() else ""
        )
    }

    val ratio = if (willData.maxAllowedWillPkr > 0.0) {
        (willData.totalWillEnteredPkr / willData.maxAllowedWillPkr).toFloat().coerceIn(0f, 1f)
    } else 0f

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Pinned Islamic Rulings Banner (always accessible at the top)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("btn_will_info"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.2.dp, GoldAccent),
                onClick = { showInfoReader = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = WillGuideContent.pinnedCardTitle(s.language),
                            tint = Color(0xFFFFE590),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = WillGuideContent.pinnedCardTitle(s.language),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = WillGuideContent.pinnedCardSubtitle(s.language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("standalone_will_screen"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Optional standalone 1/3 limit checker card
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isUrdu) "کل درج شدہ وصیت" else "Total Will Entries",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFF5E6A8)
                                )
                                NumericText(
                                    text = s.formatMoney(willData.totalWillEnteredPkr),
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                            }

                            if (willData.referenceEstatePkr > 0.0) {
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = if (willData.isWillExceeded) Color(0xFFFF8A80) else GoldAccent,
                                    trackColor = Color.White.copy(alpha = 0.22f)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = s.maxWill33,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFF5E6A8)
                                    )
                                    NumericText(
                                        text = s.formatMoney(willData.maxAllowedWillPkr),
                                        fontSize = 14.5.sp,
                                        color = if (willData.isWillExceeded) Color(0xFFFFD8D4) else Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                if (willData.isWillExceeded) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.error)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WarningAmber,
                                    contentDescription = s.willExceededTitle,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = s.willExceededBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = refEstateText,
                        onValueChange = { raw ->
                            val clean = raw.filter { it.isDigit() || it == '.' }
                            refEstateText = clean
                            onUpdateReferenceEstate(clean.toDoubleOrNull() ?: 0.0)
                        },
                        label = {
                            Text(
                                if (isUrdu) "اختیاری: اندازاً کل مال (1/3 کی جانچ کے لیے)"
                                else "Optional: Estimated estate (to check 1/3 limit)"
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = willData.generalNote,
                        onValueChange = onUpdateGeneralNote,
                        label = {
                            Text(if (isUrdu) "وصیت کا عمومی متن / ہدایات" else "General will statement / notes")
                        },
                        minLines = 2,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    SectionHeader(
                        title = s.willListTitle,
                        subtitle = if (isUrdu) {
                            "مسجد، مدرسہ، صدقہ جاریہ یا غیر وارث کے لیے وصیت"
                        } else {
                            "Bequests for charity, mosque, or non-heirs"
                        }
                    )
                }

                if (willData.wills.isEmpty()) {
                    item {
                        EmptyVaultState(
                            title = s.emptyWillTitle,
                            subtitle = s.emptyWillSubtitle
                        )
                    }
                } else {
                    items(willData.wills, key = { it.id }) { item ->
                        StandaloneWillItemCard(
                            item = item,
                            onEdit = {
                                editingWill = item
                                showWillDialog = true
                            },
                            onDelete = { onDeleteWill(item.id) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingWill = null
                showWillDialog = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("fab_add_standalone_will")
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = s.addWillTitle)
        }
    }

    if (showInfoReader) {
        WillRulingsFullScreenReader(onDismiss = { showInfoReader = false })
    }

    if (showWillDialog) {
        StandaloneWillEditDialog(
            initial = editingWill,
            onDismiss = { showWillDialog = false },
            onSave = { saved ->
                onUpsertWill(saved)
                showWillDialog = false
            }
        )
    }
}

/**
 * فل اسکرین ریڈر ڈائیلاگ:
 * اوپر «وصیت کے مختصر احکام» اور نیچے «وصیت کے بارے میں تفصیل» کے عنوان کے تحت پورا مضمون۔
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WillRulingsFullScreenReader(onDismiss: () -> Unit) {
    val s = LocalAppStrings.current
    val briefList = WillGuideContent.briefSections(s.language)
    val articleSections = remember { WillGuideContent.detailedArticleSections() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("will_rulings_reader"),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = WillGuideContent.pinnedCardTitle(s.language),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("btn_close_will_reader")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = s.back,
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Part 1: Brief Rulings at top
                item {
                    SectionHeader(title = WillGuideContent.briefHeading(s.language))
                }

                items(briefList) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = item.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Gold Divider + Part 2: Detailed Article
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    SectionHeader(title = WillGuideContent.detailedHeading(s.language))
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = WillGuideContent.DETAILED_ARTICLE_TITLE,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = WillGuideContent.DETAILED_ARTICLE_AUTHOR,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFFFE590),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                items(articleSections) { sec ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = sec.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = sec.body,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun StandaloneWillItemCard(
    item: WillItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalAppStrings.current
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StandaloneWillEditDialog(
    initial: WillItem?,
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
                            id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                            purposeOrName = purpose.trim(),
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
