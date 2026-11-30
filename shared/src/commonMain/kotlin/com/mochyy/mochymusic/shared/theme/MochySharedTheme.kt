package com.mochyy.mochymusic.shared.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import mewsy.shared.generated.resources.Res
import mewsy.shared.generated.resources.bbh_bartle_regular
import mewsy.shared.generated.resources.inter_bold
import mewsy.shared.generated.resources.inter_extrabold
import mewsy.shared.generated.resources.inter_light
import mewsy.shared.generated.resources.inter_medium
import mewsy.shared.generated.resources.inter_regular
import mewsy.shared.generated.resources.inter_semibold
import mewsy.shared.generated.resources.inter_thin
import org.jetbrains.compose.resources.Font

private val MochyDarkColorScheme = darkColorScheme(
    primary = Color(0xFFE5E5E5),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF333333),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFB0B0B0),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF2C2C2C),
    onSecondaryContainer = Color.White,
    background = Color(0xFF101010),
    onBackground = Color.White,
    surface = Color(0xFF151515),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1A1A1A),
    onSurfaceVariant = Color(0xFFA0A0A0),
    surfaceTint = Color.Black,
)

@Composable
fun rememberMochyInterFontFamily(): FontFamily {
    val thin = Font(Res.font.inter_thin, FontWeight.Thin)
    val light = Font(Res.font.inter_light, FontWeight.Light)
    val regular = Font(Res.font.inter_regular, FontWeight.Normal)
    val medium = Font(Res.font.inter_medium, FontWeight.Medium)
    val semibold = Font(Res.font.inter_semibold, FontWeight.SemiBold)
    val bold = Font(Res.font.inter_bold, FontWeight.Bold)
    val extrabold = Font(Res.font.inter_extrabold, FontWeight.ExtraBold)
    return remember(thin, light, regular, medium, semibold, bold, extrabold) {
        FontFamily(thin, light, regular, medium, semibold, bold, extrabold)
    }
}

@Composable
fun MochySharedTheme(
    content: @Composable () -> Unit,
) {
    val inter = rememberMochyInterFontFamily()
    val displayFace = Font(Res.font.bbh_bartle_regular)
    val display = remember(displayFace) { FontFamily(displayFace) }
    val tracking = (-0.015).em
    val typography = remember(inter, display) {
        Typography(
            displayLarge = TextStyle(fontFamily = display, fontSize = 44.sp, lineHeight = 54.sp),
            displayMedium = TextStyle(fontFamily = display, fontSize = 36.sp, lineHeight = 46.sp),
            displaySmall = TextStyle(fontFamily = inter, fontWeight = FontWeight.SemiBold, fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = (-0.03).em),
            headlineLarge = TextStyle(fontFamily = inter, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = (-0.025).em),
            headlineMedium = TextStyle(fontFamily = inter, fontWeight = FontWeight.SemiBold, fontSize = 25.sp, lineHeight = 32.sp, letterSpacing = (-0.025).em),
            headlineSmall = TextStyle(fontFamily = inter, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 28.sp, letterSpacing = (-0.02).em),
            titleLarge = TextStyle(fontFamily = inter, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 22.sp, letterSpacing = tracking),
            titleMedium = TextStyle(fontFamily = inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp, letterSpacing = (-0.03).em),
            bodyLarge = TextStyle(fontFamily = inter, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 23.sp, letterSpacing = 0.em),
            bodyMedium = TextStyle(fontFamily = inter, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp, letterSpacing = 0.em),
            bodySmall = TextStyle(fontFamily = inter, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.em),
            titleSmall = TextStyle(fontFamily = inter, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
            labelLarge = TextStyle(fontFamily = inter, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp),
            labelMedium = TextStyle(fontFamily = inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 14.sp, letterSpacing = (-0.01).em),
            labelSmall = TextStyle(fontFamily = inter, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 13.sp),
        )
    }

    MaterialTheme(
        colorScheme = MochyDarkColorScheme,
        typography = typography,
        content = content,
    )
}
