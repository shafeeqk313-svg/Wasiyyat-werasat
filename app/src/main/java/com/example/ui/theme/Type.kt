package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * اردو نستعلیق فونٹ فیملی۔
 * نوٹ: فی الحال Google Fonts کا مستند Noto Nastaliq Urdu مقامی طور پر شامل کیا گیا ہے۔
 * اگر آپ کے پاس Jameel Noori Nastaleeq کی لائسنس یافتہ .ttf فائل موجود ہو تو اسے
 * res/font/jameel_noori_nastaleeq.ttf پر رکھ کر صرف نیچے کی لائن تبدیل کر دیں۔
 */
val UrduNastaliqFontFamily = FontFamily(
    Font(R.font.noto_nastaliq_urdu, FontWeight.Normal),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Medium),
    Font(R.font.noto_nastaliq_urdu, FontWeight.SemiBold),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Bold)
)

/**
 * اعداد، فیصد، کسر اور ٹیبل کی واضح پڑھائی کے لیے Noto Naskh Arabic فونٹ۔
 */
val UrduNumericFontFamily = FontFamily(
    Font(R.font.noto_naskh_arabic, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic, FontWeight.Medium),
    Font(R.font.noto_naskh_arabic, FontWeight.SemiBold),
    Font(R.font.noto_naskh_arabic, FontWeight.Bold)
)

/**
 * نستعلیق کے لیے فراخ line-height مقرر کی گئی ہے تاکہ کوئی اردو حرف یا اعراب نہ کٹے۔
 */
val Typography = Typography(
    displaySmall = TextStyle(
        fontFamily = UrduNastaliqFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 52.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = UrduNastaliqFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 44.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = UrduNastaliqFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 38.sp
    ),
    titleLarge = TextStyle(
        fontFamily = UrduNastaliqFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 36.sp
    ),
    titleMedium = TextStyle(
        fontFamily = UrduNastaliqFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 32.sp
    ),
    titleSmall = TextStyle(
        fontFamily = UrduNastaliqFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.5.sp,
        lineHeight = 29.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = UrduNastaliqFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.5.sp,
        lineHeight = 31.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = UrduNastaliqFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 28.sp
    ),
    bodySmall = TextStyle(
        fontFamily = UrduNastaliqFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        lineHeight = 24.sp
    ),
    labelLarge = TextStyle(
        fontFamily = UrduNastaliqFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 28.sp
    ),
    labelMedium = TextStyle(
        fontFamily = UrduNastaliqFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 25.sp
    ),
    labelSmall = TextStyle(
        fontFamily = UrduNastaliqFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 22.sp
    )
)

val EnglishTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 34.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.5.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )
)
