package com.example.ui.screens

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.ui.AppScreen
import com.example.ui.WirasatUiState
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.GoldAccent

/**
 * سادہ، صاف اور مستقل 3-فولڈر ہوم اسکرین۔
 * ہر کارڈ کے اوپر اس کے موضوع کے مطابق تصویر ہے اور نیچے اس کا عنوان (قرض، وصیت، میراث) لکھا ہے۔
 * تینوں ونڈوز بالکل الگ اور خود مختار ہیں۔
 */
@Composable
fun HomeScreen(
    uiState: WirasatUiState,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val isUrdu = s.language == AppLanguage.URDU

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .testTag("home_screen"),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Folder 1: تقسیم میراث (Inheritance Division - Independent)
            item {
                IndependentWindowCard(
                    title = if (isUrdu) "تقسیم میراث" else "Inheritance Division",
                    subtitle = if (isUrdu) {
                        "ایک ہی صفحے پر اثاثے، قرضے، وصیت، ورثاء اور مکمل حل"
                    } else {
                        "All-in-one estate division: assets, debts, will & heirs"
                    },
                    countText = if (isUrdu) {
                        "${uiState.data.assets.size} اثاثے"
                    } else {
                        "${uiState.data.assets.size} assets"
                    },
                    imageRes = R.drawable.img_card_mirath,
                    accentColor = MaterialTheme.colorScheme.primary,
                    badgeColor = MaterialTheme.colorScheme.primaryContainer,
                    onClick = { onNavigate(AppScreen.MIRATH_WINDOW) },
                    testTag = "window_card_mirath"
                )
            }

            // Folder 2: قرض (Debts - Independent)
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
                    imageRes = R.drawable.img_card_debts,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    badgeColor = MaterialTheme.colorScheme.tertiaryContainer,
                    onClick = { onNavigate(AppScreen.DEBTS_WINDOW) },
                    testTag = "window_card_debts"
                )
            }

            // Folder 3: وصیت (Will / Wasiyyat - Independent)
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
                    imageRes = R.drawable.img_card_will,
                    accentColor = GoldAccent,
                    badgeColor = MaterialTheme.colorScheme.secondaryContainer,
                    onClick = { onNavigate(AppScreen.WILL_WINDOW) },
                    testTag = "window_card_will"
                )
            }
        }
    }
}

@Composable
private fun IndependentWindowCard(
    title: String,
    subtitle: String,
    countText: String,
    @DrawableRes imageRes: Int,
    accentColor: Color,
    badgeColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(imageRes)
    } else {
        null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.35f)),
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top matching artwork image inside the card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                AsyncImage(
                    model = imageRes,
                    contentDescription = title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.16f)
                                )
                            )
                        )
                )
                // Thin gold/emerald accent hairline right beneath the image
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(accentColor)
                )
            }

            // Title, short description, record count pill & arrow below the image
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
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

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
