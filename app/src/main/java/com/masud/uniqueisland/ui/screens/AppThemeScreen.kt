/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 *
 * Adapted for Unique Island from Aether Island's AppThemeOptions (github.com/masudur0411/AetherIsland), 2026.
 * Modified: wired to Unique Island's own components and its separate app-theme preferences.
 */

package com.masud.uniqueisland.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.masud.uniqueisland.core.tr
import com.masud.uniqueisland.ui.AppThemePrefs
import com.masud.uniqueisland.ui.AppThemeSettings
import com.masud.uniqueisland.ui.Group
import com.masud.uniqueisland.ui.GroupToggle
import com.masud.uniqueisland.ui.Page
import com.masud.uniqueisland.ui.Pos
import com.masud.uniqueisland.ui.SectionHeader
import com.masud.uniqueisland.ui.SettingsTabs
import com.masud.uniqueisland.ui.Tile
import com.masud.uniqueisland.ui.Ui
import com.masud.uniqueisland.ui.aetherCard

private val MaterialAccentSwatches = listOf(
    0xFFF44336L to "Red",
    0xFFE91E63L to "Pink",
    0xFF9C27B0L to "Purple",
    0xFF673AB7L to "Deep purple",
    0xFF3F51B5L to "Indigo",
    0xFF2196F3L to "Blue",
    0xFF03A9F4L to "Light blue",
    0xFF00BCD4L to "Cyan",
    0xFF009688L to "Teal",
    0xFF4CAF50L to "Green",
    0xFF8BC34AL to "Light green",
    0xFFCDDC39L to "Lime",
    0xFFFFC107L to "Amber",
    0xFFFF9800L to "Orange",
    0xFFFF5722L to "Deep orange",
    0xFF795548L to "Brown",
    0xFF607D8BL to "Blue grey",
    AppThemeSettings.DEFAULT_ACCENT to "Azure (default)",
)

private const val SWATCHES_PER_ROW = 6

private fun Color.toArgbLong(): Long = this.toArgb().toLong() and 0xFFFFFFFFL

private fun hueOf(argb: Long): Float {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(argb.toInt(), hsv)
    return hsv[0]
}

/** One line for the «App theme» row in Appearance. */
@Composable
internal fun appThemeSummary(): String {
    val t by AppThemePrefs.state.collectAsState()
    val mode = when (t.themeMode) {
        AppThemeSettings.MODE_LIGHT -> tr("Светлая", "Light")
        AppThemeSettings.MODE_DARK -> tr("Тёмная", "Dark")
        else -> tr("Как в системе", "System")
    }
    val look = if (t.liquidGlass) tr("стекло", "liquid glass") else tr("плоская", "flat")
    return "$mode · $look"
}

/** The app's own look (not the island's): light / dark, liquid glass, Material You and the accent colour. */
@Composable
fun AppThemeScreen(onBack: () -> Unit) {
    val t by AppThemePrefs.state.collectAsState()
    val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val usingDynamic = t.materialYou && dynamicAvailable

    Page(tr("Тема приложения", "App theme"), onBack,
        subtitle = tr("Только экраны настроек. Остров выглядит как прежде.", "Settings screens only. The island itself is unchanged.")) {
        SectionHeader(tr("Режим", "Mode"), topSpace = 4.dp)
        val modes = listOf(AppThemeSettings.MODE_SYSTEM, AppThemeSettings.MODE_LIGHT, AppThemeSettings.MODE_DARK)
        SettingsTabs(modes, t.themeMode, {
            when (it) {
                AppThemeSettings.MODE_LIGHT -> tr("Светлая", "Light")
                AppThemeSettings.MODE_DARK -> tr("Тёмная", "Dark")
                else -> tr("Система", "System")
            }
        }) { mode -> AppThemePrefs.update { copy(themeMode = mode) } }

        SectionHeader(tr("Вид", "Look"))
        Group {
            GroupToggle(
                if (dynamicAvailable) Pos.First else Pos.Single, Icons.Rounded.AutoAwesome,
                tr("Жидкое стекло", "Liquid glass"),
                tr("Полупрозрачные панели со светлой кромкой на мягком цветном фоне. Выкл. — плоский Material.",
                    "Translucent panels with a lit rim over a soft colour backdrop. Off gives the flat Material look."),
                t.liquidGlass, color = Tile.Indigo,
            ) { v -> AppThemePrefs.update { copy(liquidGlass = v) } }
            if (dynamicAvailable) {
                GroupToggle(
                    Pos.Last, Icons.Rounded.Wallpaper, tr("Цвета Material You", "Material You colours"),
                    tr("Брать цвета из обоев вместо акцентного цвета ниже.",
                        "Take the colours from your wallpaper instead of the accent colour below."),
                    t.materialYou, color = Tile.Teal,
                ) { v -> AppThemePrefs.update { copy(materialYou = v) } }
            }
        }

        SectionHeader(tr("Акцентный цвет", "Accent colour"))
        Column(
            Modifier.fillMaxWidth().aetherCard().padding(horizontal = 16.dp, vertical = 14.dp)
                .alpha(if (usingDynamic) 0.40f else 1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                if (usingDynamic) tr("Не используется, пока включён Material You.", "Not used while Material You is on.")
                else tr("Из него строится вся палитра приложения.", "The whole app palette is built from it."),
                color = Ui.Sub, style = MaterialTheme.typography.bodySmall,
            )
            MaterialAccentSwatches.chunked(SWATCHES_PER_ROW).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    row.forEach { (argb, name) ->
                        AccentSwatch(Color(argb.toInt()), name, t.accentColor == argb, enabled = !usingDynamic) {
                            AppThemePrefs.update { copy(accentColor = argb) }
                        }
                    }
                }
            }
            CustomHueSlider(t.accentColor, enabled = !usingDynamic) { argb ->
                AppThemePrefs.update { copy(accentColor = argb) }
            }
        }
    }
}

@Composable
private fun AccentSwatch(color: Color, name: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val ring = Ui.Text
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .then(if (selected) Modifier.border(2.5.dp, ring, CircleShape) else Modifier)
            .padding(4.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        if (selected) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun CustomHueSlider(accent: Long, enabled: Boolean, onAccentChange: (Long) -> Unit) {
    var hue by remember(accent) { mutableFloatStateOf(hueOf(accent)) }
    val rainbow = remember { (0..12).map { Color.hsv(it * 30f, 0.80f, 0.95f) } }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(tr("Свой оттенок", "Custom hue"), style = MaterialTheme.typography.labelMedium, color = Ui.Sub,
            fontWeight = FontWeight.Medium)
        Box(Modifier.fillMaxWidth().height(36.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(Brush.horizontalGradient(rainbow)))
            Slider(
                value = hue,
                onValueChange = { hue = it },
                onValueChangeFinished = { onAccentChange(Color.hsv(hue, 0.72f, 0.95f).toArgbLong()) },
                valueRange = 0f..360f,
                enabled = enabled,
                modifier = Modifier.semantics { contentDescription = "Custom hue" },
                colors = SliderDefaults.colors(
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent,
                    disabledActiveTrackColor = Color.Transparent,
                    disabledInactiveTrackColor = Color.Transparent,
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent,
                    thumbColor = Color.White,
                    disabledThumbColor = Color.White,
                ),
            )
        }
    }
}
