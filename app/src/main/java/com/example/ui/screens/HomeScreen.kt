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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.ui.AppScreen
import com.example.ui.WirasatUiState
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.GoldAccent

/**
 * سادہ، صاف اور مستقل 3-فولڈر ہوم اسکرین۔
 * اوپر کسی شخص کا نام یا ملا جلا حساب نہیں رکھا گیا؛
 * تینوں ونڈوز (قرض، وصیت، میراث) بالکل الگ اور خود مختار ہیں۔
 */
@Composable
fun HomeScreen(
    uiState: WirasatUiState,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val isUrdu = s.language == AppLanguage.URDU

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Folder 1: قرض (Debts - Independent)
        item {
            IndependentWindowCard(
                title = if (isUrdu) "قرض" else "Debts",
                subtitle = if (isUrdu) {
                    "لینے اور دینے والے قرضوں کا مستقل اور الگ کھاتہ"
                } else {
                    "Independent ledger for payable & receivable debts"
                },
                countText = if (isUrdu) {
                    "${uiState.standaloneDebts.debts.size} اندراج"
                } else {
                    "${uiState.standaloneDebts.debts.size} records"
                },
                icon = Icons.Default.AccountBalanceWallet,
                accentColor = MaterialTheme.colorScheme.primary,
                badgeColor = MaterialTheme.colorScheme.primaryContainer,
                onClick = { onNavigate(AppScreen.DEBTS_WINDOW) },
                testTag = "window_card_debts"
            )
        }

        // Folder 2: وصیت (Will / Wasiyyat - Independent)
        item {
            IndependentWindowCard(
                title = if (isUrdu) "وصیت" else "Will (Wasiyyat)",
                subtitle = if (isUrdu) {
                    "وصیت کا اندراج، ایک تہائی کی حد اور شرعی احکامات"
                } else {
                    "Independent will records, 1/3 limit & Islamic rulings"
                },
                countText = if (isUrdu) {
                    "${uiState.standaloneWill.wills.size} وصیت"
                } else {
                    "${uiState.standaloneWill.wills.size} entries"
                },
                icon = Icons.Default.Description,
                accentColor = GoldAccent,
                badgeColor = MaterialTheme.colorScheme.secondaryContainer,
                onClick = { onNavigate(AppScreen.WILL_WINDOW) },
                testTag = "window_card_will"
            )
        }

        // Folder 3: میراث (Inheritance / Mirath - Independent)
        item {
            IndependentWindowCard(
                title = if (isUrdu) "میراث" else "Inheritance (Mirath)",
                subtitle = if (isUrdu) {
                    "مکمل الگ تقسیمِ وراثت: اثاثے، قرضے اور ورثاء"
                } else {
                    "Independent estate division: assets, debts & heirs"
                },
                countText = if (isUrdu) {
                    "${uiState.data.assets.size} اثاثے"
                } else {
                    "${uiState.data.assets.size} assets"
                },
                icon = Icons.Default.Groups,
                accentColor = MaterialTheme.colorScheme.tertiary,
                badgeColor = MaterialTheme.colorScheme.tertiaryContainer,
                onClick = { onNavigate(AppScreen.MIRATH_WINDOW) },
                testTag = "window_card_mirath"
            )
        }
    }
}

@Composable
private fun IndependentWindowCard(
    title: String,
    subtitle: String,
    countText: String,
    icon: ImageVector,
    accentColor: Color,
    badgeColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.35f)),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(badgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeColor
                ) {
                    Text(
                        text = countText,
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
