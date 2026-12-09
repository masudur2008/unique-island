package com.masud.uniqueisland.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.masud.uniqueisland.R

/** Inter — свободный шрифт, близкий к SF Pro на iPhone (лицензия OFL, docs/licenses/Inter-OFL.txt). */
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

/**
 * Inter Display — the display cut of Inter, bundled with Aether Island (SIL OFL 1.1, docs/licenses/Inter-OFL.txt).
 * Used for page titles and headers so the app reads like Aether's studio screens.
 */
val InterDisplay = FontFamily(
    Font(R.font.inter_display_400, FontWeight.Normal),
    Font(R.font.inter_display_500, FontWeight.Medium),
    Font(R.font.inter_display_700, FontWeight.Bold),
    Font(R.font.inter_display_700, FontWeight.ExtraBold),
)

private fun TextStyle.inter() = copy(fontFamily = Inter)
private fun TextStyle.display() = copy(fontFamily = InterDisplay)

/** Shared type scale for lists, forms, navigation and dialogs across the app. */
val InterTypography: Typography = Typography().let { t ->
    t.copy(
        displayLarge = t.displayLarge.display(),
        displayMedium = t.displayMedium.display(),
        displaySmall = t.displaySmall.display(),
        headlineLarge = t.headlineLarge.display(),
        headlineMedium = t.headlineMedium.display(),
        headlineSmall = t.headlineSmall.display(),
        titleLarge = t.titleLarge.display(),
        titleMedium = t.titleMedium.inter().copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
        titleSmall = t.titleSmall.inter().copy(fontSize = 15.sp, lineHeight = 20.sp),
        bodyLarge = t.bodyLarge.inter().copy(fontSize = 17.sp, lineHeight = 24.sp),
        bodyMedium = t.bodyMedium.inter().copy(fontSize = 14.sp, lineHeight = 20.sp),
        bodySmall = t.bodySmall.inter().copy(fontSize = 14.sp, lineHeight = 19.sp),
        labelLarge = t.labelLarge.inter(),
        labelMedium = t.labelMedium.inter().copy(fontSize = 13.sp, lineHeight = 18.sp),
        labelSmall = t.labelSmall.inter().copy(fontSize = 12.sp, lineHeight = 16.sp),
    )
}
