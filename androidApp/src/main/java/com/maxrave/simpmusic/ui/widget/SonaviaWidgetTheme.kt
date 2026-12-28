package com.maxrave.simpmusic.ui.widget

import androidx.compose.ui.graphics.Color

/** Widget-only semantic palette. The main app's champagne-gold theme is intentionally untouched. */
data class SonaviaWidgetPalette(
    val canvas: Color,
    val surface: Color,
    val elevated: Color,
    val border: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accent: Color,
    val chartBar: Color = Color(0xFF34464F),
)

object SonaviaWidgetTheme {
    /** Graphite — dark widget surfaces from the approved Sonavia Widget System. */
    val graphite = SonaviaWidgetPalette(
        canvas = Color(0xFF0B1216),
        surface = Color(0xFF121C22),
        elevated = Color(0xFF182830),
        border = Color(0xFF223038),
        primaryText = Color(0xFFE8EEF1),
        secondaryText = Color(0xFF8FA0AA),
        accent = Color(0xFFFF6A45),
    )

    /** Porcelain — light widget surfaces from the approved Sonavia Widget System. */
    val porcelain = SonaviaWidgetPalette(
        canvas = Color(0xFFEDF0F2),
        surface = Color(0xFFFFFFFF),
        elevated = Color(0xFFF3F5F6),
        border = Color(0xFFD9E0E4),
        primaryText = Color(0xFF162229),
        secondaryText = Color(0xFF50636D),
        accent = Color(0xFFE4502A),
        chartBar = Color(0xFFD3DADF),
    )

    /** Select from the host's current system appearance; no independent app theme override. */
    fun forSystemDarkMode(isSystemDark: Boolean): SonaviaWidgetPalette =
        if (isSystemDark) graphite else porcelain
}
