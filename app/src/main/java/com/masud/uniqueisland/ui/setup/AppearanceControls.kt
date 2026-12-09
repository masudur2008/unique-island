package com.masud.uniqueisland.ui.setup

import com.masud.uniqueisland.data.IslandMaterial
import com.masud.uniqueisland.data.withCalibrationHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.masud.uniqueisland.core.tr
import com.masud.uniqueisland.data.IslandSettings
import com.masud.uniqueisland.data.NewFeature
import com.masud.uniqueisland.data.SettingsRepo
import com.masud.uniqueisland.ui.Group
import com.masud.uniqueisland.ui.GroupStepSlider
import com.masud.uniqueisland.ui.Pos
import com.masud.uniqueisland.ui.SectionHeader
import com.masud.uniqueisland.ui.Tile
import com.masud.uniqueisland.ui.screens.ChoiceStrip
import com.masud.uniqueisland.ui.screens.Swatches

@Composable
internal fun MaterialPicker(s: IslandSettings) {
    SectionHeader(tr("Материал острова", "Island material"))
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        IslandMaterial.entries.forEachIndexed { index, material ->
            SegmentedButton(
                selected = s.material == material,
                onClick = { SettingsRepo.update { withMaterial(material) } },
                shape = SegmentedButtonDefaults.itemShape(index, count = IslandMaterial.entries.size),
                label = { Text(when (material) {
                    IslandMaterial.PLAIN -> tr("Обычный", "Solid")
                    IslandMaterial.FROSTED -> tr("Матовое", "Frosted")
                    IslandMaterial.GLASS -> tr("Стекло", "Glass")
                }) },
            )
        }
    }
}

@Composable
internal fun CapsuleSizeControls(s: IslandSettings) {
    Group {
        GroupStepSlider(Pos.First, Icons.Rounded.Straighten, tr("Ширина капсулы", "Capsule width"),
            s.fineWidth ?: s.width * 10, 500..4000, color = Tile.Purple, newFeature = NewFeature.FINE_SIZE) { value ->
            SettingsRepo.update { copy(width = value / 10, fineWidth = value) }
        }
        GroupStepSlider(Pos.Last, Icons.Rounded.Height, tr("Высота капсулы", "Capsule height"),
            s.fineHeight ?: s.height * 10, 180..900, color = Tile.Pink, newFeature = NewFeature.FINE_SIZE) { value ->
            SettingsRepo.update { withCalibrationHeight(value) }
        }
    }
}

@Composable
internal fun SetupStyleDetails(s: IslandSettings) {
    SectionHeader(tr("Форма", "Shape"))
    ChoiceStrip(listOf(true, false), s.cornerRadius < 0, { round ->
        if (round) tr("Капсула", "Capsule") else tr("Скруглённая", "Rounded rectangle")
    }) { round -> SettingsRepo.update { copy(cornerRadius = if (round) -1 else (height / 3).coerceAtLeast(4)) } }
    SectionHeader(tr("Цвет капсулы", "Capsule color"))
    Swatches(listOf(0xFF000000, 0xFF302451, 0xFF163B35, 0xFF4A3020), s.color) { color ->
        SettingsRepo.update { copy(color = color) }
    }
}
