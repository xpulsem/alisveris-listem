package com.alisveris.listem

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class AppPalette(
    val id: String,
    val label: String,
    val primaryHex: String,
    val onPrimaryHex: String,
    val primaryContainerHex: String,
    val onPrimaryContainerHex: String,
    val secondaryHex: String,
    val secondaryContainerHex: String,
    val onSecondaryContainerHex: String,
    val headerStartHex: String,
    val headerEndHex: String,
    val headerBorderHex: String,
    val outlineHex: String
) {
    fun toColorScheme(): ColorScheme {
        return darkColorScheme(
            primary = Color(android.graphics.Color.parseColor(primaryHex)),
            onPrimary = Color(android.graphics.Color.parseColor(onPrimaryHex)),
            primaryContainer = Color(android.graphics.Color.parseColor(primaryContainerHex)),
            onPrimaryContainer = Color(android.graphics.Color.parseColor(onPrimaryContainerHex)),
            secondary = Color(android.graphics.Color.parseColor(secondaryHex)),
            onSecondary = Color(0xFF1F1400),
            secondaryContainer = Color(android.graphics.Color.parseColor(secondaryContainerHex)),
            onSecondaryContainer = Color(android.graphics.Color.parseColor(onSecondaryContainerHex)),
            background = Color(0xFF000000),
            onBackground = Color(0xFFF2F5F4),
            surface = Color(0xFF0B0D0E),
            onSurface = Color(0xFFF2F5F4),
            surfaceVariant = Color(0xFF15181A),
            onSurfaceVariant = Color(0xFF96A0A6),
            outline = Color(android.graphics.Color.parseColor(outlineHex)),
            error = Color(0xFFF87171),
            errorContainer = Color(0xFF351313),
            onErrorContainer = Color(0xFFFCA5A5)
        )
    }

    val previewColor: Color
        get() = Color(android.graphics.Color.parseColor(primaryHex))
}

object ThemePalettes {
    val all: List<AppPalette> = listOf(
        AppPalette(
            id = "teal",
            label = "Turkuaz",
            primaryHex = "#2DD4BF",
            onPrimaryHex = "#04221F",
            primaryContainerHex = "#0E3530",
            onPrimaryContainerHex = "#99F6E4",
            secondaryHex = "#FBBF24",
            secondaryContainerHex = "#332104",
            onSecondaryContainerHex = "#FDE68A",
            headerStartHex = "#0D3D38",
            headerEndHex = "#061E1C",
            headerBorderHex = "#1D5C55",
            outlineHex = "#232C2A"
        ),
        AppPalette(
            id = "ocean",
            label = "Okyanus",
            primaryHex = "#38BDF8",
            onPrimaryHex = "#041E2E",
            primaryContainerHex = "#0D2F45",
            onPrimaryContainerHex = "#BAE6FD",
            secondaryHex = "#FBBF24",
            secondaryContainerHex = "#332104",
            onSecondaryContainerHex = "#FDE68A",
            headerStartHex = "#0C3552",
            headerEndHex = "#051929",
            headerBorderHex = "#1D547A",
            outlineHex = "#222B33"
        ),
        AppPalette(
            id = "emerald",
            label = "Zümrüt",
            primaryHex = "#34D399",
            onPrimaryHex = "#042317",
            primaryContainerHex = "#0C3325",
            onPrimaryContainerHex = "#A7F3D0",
            secondaryHex = "#FBBF24",
            secondaryContainerHex = "#332104",
            onSecondaryContainerHex = "#FDE68A",
            headerStartHex = "#0B3D2A",
            headerEndHex = "#051E15",
            headerBorderHex = "#1B6348",
            outlineHex = "#212D27"
        ),
        AppPalette(
            id = "violet",
            label = "Mor Gece",
            primaryHex = "#C084FC",
            onPrimaryHex = "#24083B",
            primaryContainerHex = "#2E1547",
            onPrimaryContainerHex = "#E9D5FF",
            secondaryHex = "#FBBF24",
            secondaryContainerHex = "#332104",
            onSecondaryContainerHex = "#FDE68A",
            headerStartHex = "#371957",
            headerEndHex = "#1A0B2B",
            headerBorderHex = "#5A2C87",
            outlineHex = "#2C2435"
        ),
        AppPalette(
            id = "coral",
            label = "Mercan",
            primaryHex = "#FB7185",
            onPrimaryHex = "#330610",
            primaryContainerHex = "#3F121D",
            onPrimaryContainerHex = "#FECDD3",
            secondaryHex = "#FBBF24",
            secondaryContainerHex = "#332104",
            onSecondaryContainerHex = "#FDE68A",
            headerStartHex = "#4A1522",
            headerEndHex = "#22080F",
            headerBorderHex = "#7A2439",
            outlineHex = "#332327"
        ),
        AppPalette(
            id = "amber",
            label = "Kehribar",
            primaryHex = "#FBBF24",
            onPrimaryHex = "#2B1B00",
            primaryContainerHex = "#3A2704",
            onPrimaryContainerHex = "#FDE68A",
            secondaryHex = "#38BDF8",
            secondaryContainerHex = "#0D2F45",
            onSecondaryContainerHex = "#BAE6FD",
            headerStartHex = "#422C05",
            headerEndHex = "#1E1402",
            headerBorderHex = "#6E4A0B",
            outlineHex = "#322B1E"
        ),
        AppPalette(
            id = "nothing",
            label = "Nothing Kızıl",
            primaryHex = "#FF4D4F",
            onPrimaryHex = "#2E0304",
            primaryContainerHex = "#3D1011",
            onPrimaryContainerHex = "#FFD0D1",
            secondaryHex = "#E5E7EB",
            secondaryContainerHex = "#242629",
            onSecondaryContainerHex = "#F3F4F6",
            headerStartHex = "#3B0E10",
            headerEndHex = "#170506",
            headerBorderHex = "#6E1C1F",
            outlineHex = "#2E2223"
        )
    )

    private val byId = all.associateBy { it.id }

    fun find(id: String): AppPalette = byId[id] ?: all.first()
}
