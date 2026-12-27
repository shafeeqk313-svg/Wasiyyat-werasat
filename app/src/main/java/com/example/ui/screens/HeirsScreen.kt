package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.model.DeceasedGender
import com.example.model.HeirResult
import com.example.model.HeirsInput
import com.example.model.InheritanceCaseType
import com.example.ui.WirasatUiState
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.HeirCounterRow
import com.example.ui.components.NumericText
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShariaDisclaimerCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.GoldAccent
import com.example.util.FormatUtils

@Composable
fun HeirsScreen(
    uiState: WirasatUiState,
    onUpdateHeirs: (HeirsInput) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val input = uiState.data.heirsInput
    val calc = uiState.calculation

    val hasFather = input.father > 0
    val hasMother = input.mother > 0
    val hasSon = input.sons > 0
    val hasActiveGrandfather = !hasFather && input.grandfather > 0
    val siblingsEnabled = !hasFather && !hasActiveGrandfather && !hasSon

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("heirs_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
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
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.netDistributableEstate,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFF5E6A8)
                            )
                            NumericText(
                                text = s.formatMoney(calc.netEstatePkr),
                                fontSize = 20.sp,
                                color = Color.White
                            )
                        }
                        if (calc.caseType != InheritanceCaseType.NO_HEIRS) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = GoldAccent.copy(alpha = 0.28f),
                                border = BorderStroke(1.dp, GoldAccent)
                            ) {
                                Text(
                                    text = s.caseTitle(calc.caseType),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFF5CC),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (calc.caseType != InheritanceCaseType.NO_HEIRS) {
                        Text(
                            text = s.caseDescription(calc.caseType),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = s.commonDenominatorLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF5E6A8)
                            )
                            NumericText(
                                text = calc.baseDenominator.toString(),
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = s.selectGenderTitle)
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
                            modifier = Modifier.testTag("gender_${gender.name.lowercase()}")
                        ) {
                            Text(s.genderLabel(gender))
                        }
                    }
                }
            }
        }

        item { SectionHeader(title = s.sectionSpouseParents) }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (input.gender == DeceasedGender.MALE) {
                    HeirCounterRow(
                        label = s.heirWives,
                        subtitle = s.heirWivesSub,
                        count = input.wives,
                        maxCount = 4,
                        onDecrement = { onUpdateHeirs(input.copy(wives = (input.wives - 1).coerceAtLeast(0))) },
                        onIncrement = { onUpdateHeirs(input.copy(wives = (input.wives + 1).coerceAtMost(4))) },
                        testTagPrefix = "heir_wives"
                    )
                } else {
                    HeirCounterRow(
                        label = s.heirHusband,
                        subtitle = s.heirZeroOrOne,
                        count = input.husband,
                        maxCount = 1,
                        onDecrement = { onUpdateHeirs(input.copy(husband = 0)) },
                        onIncrement = { onUpdateHeirs(input.copy(husband = 1)) },
                        testTagPrefix = "heir_husband"
                    )
                }

                HeirCounterRow(
                    label = s.heirFather,
                    subtitle = s.heirZeroOrOne,
                    count = input.father,
                    maxCount = 1,
                    onDecrement = { onUpdateHeirs(input.copy(father = 0)) },
                    onIncrement = { onUpdateHeirs(input.copy(father = 1)) },
                    testTagPrefix = "heir_father"
                )

                HeirCounterRow(
                    label = s.heirMother,
                    subtitle = s.heirZeroOrOne,
                    count = input.mother,
                    maxCount = 1,
                    onDecrement = { onUpdateHeirs(input.copy(mother = 0)) },
                    onIncrement = { onUpdateHeirs(input.copy(mother = 1)) },
                    testTagPrefix = "heir_mother"
                )
            }
        }

        item { SectionHeader(title = s.sectionChildren) }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HeirCounterRow(
                    label = s.heirSons,
                    subtitle = s.heirSonsSub,
                    count = input.sons,
                    maxCount = 20,
                    onDecrement = { onUpdateHeirs(input.copy(sons = (input.sons - 1).coerceAtLeast(0))) },
                    onIncrement = { onUpdateHeirs(input.copy(sons = input.sons + 1)) },
                    testTagPrefix = "heir_sons"
                )
                HeirCounterRow(
                    label = s.heirDaughters,
                    subtitle = if (hasSon) s.heirDaughtersWithSon else s.heirDaughtersNoSon,
                    count = input.daughters,
                    maxCount = 20,
                    onDecrement = { onUpdateHeirs(input.copy(daughters = (input.daughters - 1).coerceAtLeast(0))) },
                    onIncrement = { onUpdateHeirs(input.copy(daughters = input.daughters + 1)) },
                    testTagPrefix = "heir_daughters"
                )
            }
        }

        item {
            SectionHeader(
                title = s.sectionGrandparents,
                subtitle = s.heirGrandparentsSub
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HeirCounterRow(
                    label = s.heirGrandfather,
                    count = input.grandfather,
                    maxCount = 1,
                    enabled = !hasFather,
                    disabledNote = s.blockedByFather,
                    onDecrement = { onUpdateHeirs(input.copy(grandfather = 0)) },
                    onIncrement = { onUpdateHeirs(input.copy(grandfather = 1)) },
                    testTagPrefix = "heir_grandfather"
                )
                HeirCounterRow(
                    label = s.heirGrandmother,
                    count = input.grandmother,
                    maxCount = 1,
                    enabled = !hasMother && !hasFather,
                    disabledNote = if (hasMother) s.blockedByMother else s.blockedByFatherHanafi,
                    onDecrement = { onUpdateHeirs(input.copy(grandmother = 0)) },
                    onIncrement = { onUpdateHeirs(input.copy(grandmother = 1)) },
                    testTagPrefix = "heir_grandmother"
                )
            }
        }

        item {
            SectionHeader(
                title = s.sectionSiblings,
                subtitle = s.heirSiblingsSub
            )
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
                HeirCounterRow(
                    label = s.heirBrothers,
                    count = input.brothers,
                    maxCount = 20,
                    enabled = siblingsEnabled,
                    disabledNote = siblingBlockNote,
                    onDecrement = { onUpdateHeirs(input.copy(brothers = (input.brothers - 1).coerceAtLeast(0))) },
                    onIncrement = { onUpdateHeirs(input.copy(brothers = input.brothers + 1)) },
                    testTagPrefix = "heir_brothers"
                )
                HeirCounterRow(
                    label = s.heirSisters,
                    count = input.sisters,
                    maxCount = 20,
                    enabled = siblingsEnabled,
                    disabledNote = siblingBlockNote,
                    onDecrement = { onUpdateHeirs(input.copy(sisters = (input.sisters - 1).coerceAtLeast(0))) },
                    onIncrement = { onUpdateHeirs(input.copy(sisters = input.sisters + 1)) },
                    testTagPrefix = "heir_sisters"
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(
                title = s.sharesSectionTitle,
                subtitle = s.sharesSectionSubtitle
            )
        }

        if (calc.results.isEmpty()) {
            item {
                EmptyVaultState(
                    title = s.emptyHeirsTitle,
                    subtitle = s.emptyHeirsSubtitle
                )
            }
        } else {
            items(calc.results, key = { it.key }) { result ->
                HeirResultCard(result = result)
            }
        }

        if (s.language == AppLanguage.URDU && calc.notes.isNotEmpty()) {
            item {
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
                        calc.notes.forEach { note ->
                            Text(
                                text = "• $note",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }

        item {
            ShariaDisclaimerCard()
        }
    }
}

@Composable
private fun HeirResultCard(result: HeirResult) {
    val s = LocalAppStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("heir_result_${result.key}"),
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
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (result.isExcluded) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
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
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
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
