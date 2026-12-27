package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import com.example.data.AppLanguage
import com.example.model.AssetItem
import com.example.model.DebtItem
import com.example.model.HeirsInput
import com.example.model.HuqooqAllah
import com.example.ui.WirasatUiState
import com.example.ui.i18n.LocalAppStrings

/**
 * ونڈو 3: مستقل میراث / وراثت کی تقسیم ماڈیول۔
 * اس کے اندر تینوں ضروری حصے ایک ساتھ مگر باقی دونوں ونڈوز سے مکمل الگ رکھے گئے ہیں:
 * 1. اثاثے و امانتیں
 * 2. تکفین اور قرضے (لینے اور دینے والے)
 * 3. ورثاء اور شرعی تقسیم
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
    onUpdateHeirs: (HeirsInput) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val isUrdu = s.language == AppLanguage.URDU
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabTitles = if (isUrdu) {
        listOf("اثاثے", "قرض و تکفین", "ورثاء و تقسیم")
    } else {
        listOf("Assets", "Debts & Burial", "Heirs & Shares")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("mirath_window_screen")
    ) {
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        ) {
            tabTitles.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("mirath_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> AssetsScreen(
                uiState = uiState,
                onUpsertAsset = onUpsertAsset,
                onDeleteAsset = onDeleteAsset,
                modifier = Modifier.weight(1f)
            )
            1 -> DebtsScreen(
                uiState = uiState,
                onUpdateBurial = onUpdateBurial,
                onUpdateHuqooqAllah = onUpdateHuqooqAllah,
                onUpsertDebt = onUpsertMirathDebt,
                onDeleteDebt = onDeleteMirathDebt,
                modifier = Modifier.weight(1f)
            )
            else -> HeirsScreen(
                uiState = uiState,
                onUpdateHeirs = onUpdateHeirs,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
