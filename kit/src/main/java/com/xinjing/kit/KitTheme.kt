package com.xinjing.kit

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/* 奶白 + 紫：克制的柔光底，卡片纯白，强调色紫 */

val BgTop = Color(0xFFFFFDF6)
val BgMid = Color(0xFFFDFBF3)
val BgBottom = Color(0xFFF8F6EE)
val Card = Color(0xCCFFFFFF)
val CardEdge = Color(0x66FFFFFF)
val Chip = Color(0x66FFFFFF)

val Ink = Color(0xFF1A1A1A)
val Ink2 = Color(0xFF6E6E6E)
val Ink3 = Color(0xFFA6A6A6)

val Peach = Color(0xFF7C5CFF)
val PeachSoft = Color(0xFFB9A6FF)
val Rose = Color(0xFFE05C7E)
val Mint = Color(0xFF22A559)
val Gold = Color(0xFFE0A85C)
val Lilac = Color(0xFFA78BFA)

val WarmDeep = Color(0xFF1A1A1A)

// 练习页专用渐变
val PracticeTop = Color(0xFFF7F3FF)
val PracticeBottom = Color(0xFFFFFDF6)

@Composable
fun KitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Peach,
            onPrimary = Color.White,
            secondary = Lilac,
            background = BgTop,
            onBackground = Ink,
            surface = Card,
            onSurface = Ink,
            surfaceVariant = Chip,
            onSurfaceVariant = Ink2,
            outline = CardEdge
        ),
        typography = Typography(),
        content = content
    )
}
