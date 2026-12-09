package com.masud.uniqueisland.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.WidthNormal
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.masud.uniqueisland.core.tr
import com.masud.uniqueisland.data.CompactTrackInfo
import com.masud.uniqueisland.data.NewFeature
import com.masud.uniqueisland.data.PlayerStyle
import com.masud.uniqueisland.data.SettingsRepo
import com.masud.uniqueisland.data.VinylStyle
import com.masud.uniqueisland.island.PreviewScene
import com.masud.uniqueisland.ui.ChoiceDialog
import com.masud.uniqueisland.ui.Group
import com.masud.uniqueisland.ui.GroupItem
import com.masud.uniqueisland.ui.GroupSlider
import com.masud.uniqueisland.ui.GroupToggle
import com.masud.uniqueisland.ui.Page
import com.masud.uniqueisland.ui.Pos
import com.masud.uniqueisland.ui.Tile
import kotlin.math.ceil

private enum class PlayerChoice { STYLE, ARTWORK, TRACK_INFO }

@Composable
fun PlayerAppearanceScreen(onBack: () -> Unit, initiallyExpanded: Boolean = true) {
    val s by SettingsRepo.state.collectAsState()
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
    var choice by rememberSaveable { mutableStateOf<PlayerChoice?>(null) }
    val styleTitle = tr("Стиль плеера", "Player style")
    val artworkTitle = tr("Обложка", "Artwork")
    val trackTitle = tr("Песня в капсуле", "Song in the capsule")
    val artwork = s.vinylStyle.takeIf { s.vinylArt }
    fun artworkLabel(style: VinylStyle?) = style?.title ?: tr("Обычная обложка", "Standard artwork")

    Page(tr("Плеер", "Player"), onBack, preview = {
        SettingsPreview(card = expanded, scene = PreviewScene.MUSIC, onCardChange = { expanded = it })
    }) {
        if (expanded) {
            Group {
                GroupItem(Pos.First, Icons.Rounded.LibraryMusic, styleTitle, s.playerStyle.title,
                    color = Tile.Purple, onClick = { choice = PlayerChoice.STYLE }) { Arrow() }
                GroupToggle(Pos.Middle, Icons.Rounded.Gradient, tr("Градиент плеера", "Player gradient"),
                    tr("Цвета обложки и свет, который следует за касанием", "Artwork colors with a glow that follows your touch"),
                    s.playerGradient, color = Tile.Purple, newFeature = NewFeature.PLAYER_GRADIENT) { enabled ->
                    SettingsRepo.update { copy(playerGradient = enabled) }
                }
                GroupItem(Pos.Last, Icons.Rounded.Album, artworkTitle, artworkLabel(artwork),
                    color = Tile.Pink, onClick = { choice = PlayerChoice.ARTWORK }) { Arrow() }
            }
        } else {
            val showInfo = s.compactTrackInfo != CompactTrackInfo.NONE
            val minimumWidth = maxOf(120, ceil(s.widthDp + s.activeWidth).toInt()).coerceAtMost(400)
            val limit = s.compactMediaMaxWidth > 0
            val showSlider = showInfo && limit && minimumWidth < 400
            Group {
                GroupItem(if (showInfo) Pos.First else Pos.Single, Icons.Rounded.LibraryMusic,
                    trackTitle, s.compactTrackInfo.title, color = Tile.Pink, onClick = { choice = PlayerChoice.TRACK_INFO }) { Arrow() }
                if (showInfo) GroupToggle(if (showSlider) Pos.Middle else Pos.Last, Icons.Rounded.WidthNormal,
                    tr("Ограничить ширину капсулы", "Limit capsule width"),
                    tr("Дополнительная ширина для названия песни", "Limit the extra width used for track information"),
                    limit, color = Tile.Pink) { enabled ->
                    SettingsRepo.update { copy(compactMediaMaxWidth = if (enabled) maxOf(180, minimumWidth) else 0) }
                }
                if (showSlider) {
                    val width = s.compactMediaMaxWidth.coerceIn(minimumWidth, 400)
                    GroupSlider(Pos.Last, Icons.Rounded.WidthNormal, tr("Ширина капсулы с песней", "Capsule width with song"),
                        width.toFloat(), minimumWidth.toFloat()..400f, "$width dp", color = Tile.Pink) { value ->
                        SettingsRepo.update { copy(compactMediaMaxWidth = value.toInt()) }
                    }
                }
            }
        }
    }

    when (choice) {
        PlayerChoice.STYLE -> ChoiceDialog(styleTitle, PlayerStyle.entries, s.playerStyle, { it.title },
            { value -> SettingsRepo.update { copy(playerStyle = value) } }) { choice = null }
        PlayerChoice.ARTWORK -> ChoiceDialog(artworkTitle, listOf(null) + VinylStyle.entries, artwork, ::artworkLabel,
            { value -> SettingsRepo.update { copy(vinylArt = value != null, vinylStyle = value ?: vinylStyle) } }) { choice = null }
        PlayerChoice.TRACK_INFO -> ChoiceDialog(trackTitle, CompactTrackInfo.entries, s.compactTrackInfo, { it.title },
            { value -> SettingsRepo.update { copy(compactTrackInfo = value) } }) { choice = null }
        null -> Unit
    }
}
