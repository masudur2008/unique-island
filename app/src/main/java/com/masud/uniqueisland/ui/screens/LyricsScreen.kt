package com.masud.uniqueisland.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.masud.uniqueisland.core.tr
import com.masud.uniqueisland.data.SettingsRepo
import com.masud.uniqueisland.lyrics.LyricsRepo
import com.masud.uniqueisland.lyrics.LyricsSource
import com.masud.uniqueisland.ui.Group
import com.masud.uniqueisland.ui.GroupItem
import com.masud.uniqueisland.ui.GroupToggle
import com.masud.uniqueisland.ui.IslandSwitch
import com.masud.uniqueisland.ui.Page
import com.masud.uniqueisland.ui.Pos
import com.masud.uniqueisland.ui.SectionHeader
import com.masud.uniqueisland.ui.Tile
import com.masud.uniqueisland.ui.Ui
import com.masud.uniqueisland.ui.posOf

@Composable
fun LyricsScreen(onBack: () -> Unit) {
    val s by SettingsRepo.state.collectAsState()
    Page(tr("Текст песен", "Lyrics"), onBack) {
        Group {
            GroupToggle(if (s.lyricsEnabled) Pos.First else Pos.Single, Icons.Rounded.LibraryMusic, tr("Текст песен", "Lyrics"),
                tr("Строка песни в раскрытом плеере заливается белым по мере пения", "The current line in the expanded player fills with white as it's sung"),
                s.lyricsEnabled, color = Tile.Pink) { v -> SettingsRepo.update { copy(lyricsEnabled = v) } }
            if (s.lyricsEnabled) {
                GroupToggle(Pos.Middle, Icons.Rounded.LibraryMusic,
                    tr("Прокрутка длинных строк", "Scroll long lines"),
                    tr("Длинные строки караоке идут в одну строку", "Keep long karaoke lyrics on one scrolling line"),
                    s.lyricsScroll, color = Tile.Pink) { value -> SettingsRepo.update { copy(lyricsScroll = value) } }
                GroupToggle(Pos.Middle, Icons.Rounded.CloudDownload,
                    tr("Текст без интернета", "Offline lyrics"),
                    tr("Найденный текст сохраняется на телефоне и показывается снова без интернета",
                        "Lyrics that loaded once are saved on the phone and show again without internet"),
                    s.lyricsOffline, color = Tile.Teal) { value -> SettingsRepo.update { copy(lyricsOffline = value) } }
                GroupToggle(Pos.Last, Icons.Rounded.Share,
                    tr("Поделиться карточкой", "Lyrics share card"),
                    tr("Кнопка «Поделиться» под строкой делает картинку с текущими строками",
                        "A Share button under the lyrics makes a picture card of the current lines"),
                    s.lyricsShare, color = Tile.Indigo) { value -> SettingsRepo.update { copy(lyricsShare = value) } }
            }
        }

        if (s.lyricsEnabled) {
            SectionHeader(tr("Источники", "Sources"))
            val order = LyricsSource.ordered(s.lyricsSources)
            val enabledCount = order.count { it.id !in s.lyricsSourcesOff }
            Group {
                order.forEachIndexed { index, source ->
                    val on = source.id !in s.lyricsSourcesOff
                    // At least one source stays on, otherwise lyrics could never be found
                    val canToggle = !on || enabledCount > 1
                    fun toggle() {
                        if (!canToggle) return
                        SettingsRepo.update {
                            val off = lyricsSourcesOff.toMutableSet()
                            if (on) off += source.id else off -= source.id
                            copy(lyricsSourcesOff = LyricsSource.ordered(off.toList()).map { it.id }.filter { it in off })
                        }
                    }
                    GroupItem(
                        posOf(index, order.size), Icons.Rounded.TravelExplore,
                        "${index + 1}. ${source.title}", source.subtitle,
                        color = if (on) Tile.Blue else Tile.Gray,
                        onClick = { toggle() }, checked = on,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            MoveButton(Icons.Rounded.KeyboardArrowUp, tr("Выше", "Move up"), index > 0) {
                                SettingsRepo.update { copy(lyricsSources = moved(order, index, index - 1)) }
                            }
                            MoveButton(Icons.Rounded.KeyboardArrowDown, tr("Ниже", "Move down"), index < order.lastIndex) {
                                SettingsRepo.update { copy(lyricsSources = moved(order, index, index + 1)) }
                            }
                            IslandSwitch(on, enabled = canToggle)
                        }
                    }
                }
            }
            SettingsHint(
                tr(
                    "Источники опрашиваются сверху вниз, пока один не вернёт синхронный текст. KuGou хорошо находит хинди и болливуд, BiniLyrics (lrc.red) даёт тайминги Apple Music.",
                    "Sources are asked from top to bottom until one returns synced lyrics; each has a short timeout, so a source that is down only adds a few seconds. KuGou is strong for Hindi and Bollywood; BiniLyrics (lrc.red) brings Apple Music timings.",
                ),
            )

            var saved by remember { mutableIntStateOf(LyricsRepo.savedCount()) }
            Group {
                GroupItem(Pos.Single, Icons.Rounded.DeleteOutline,
                    tr("Удалить сохранённые тексты", "Clear saved lyrics"),
                    if (saved == 1) tr("1 песня на телефоне", "1 song saved on the phone")
                    else tr("Песен на телефоне: $saved", "$saved songs saved on the phone"),
                    color = Tile.Red, onClick = { LyricsRepo.clearSaved(); saved = LyricsRepo.savedCount() })
            }
        }
        SettingsHint(
            tr(
                "Для поиска отправляются название, исполнитель, альбом и длительность трека. Караоке использует только настоящие метки времени; обычный текст можно читать и прокручивать без автоматического перелистывания. Во время инструментального вступления строка не подсвечивается. Нужен плеер с системной медиасессией и доступ к уведомлениям.",
                "The title, artist, album and track length are sent to the sources you have switched on. Karaoke uses real timestamps only; plain lyrics can be read and scrolled without automatic progression. No line is highlighted during an instrumental intro. A player with a system media session and notification access is required.",
            ),
        )
    }
}

private fun moved(order: List<LyricsSource>, from: Int, to: Int): List<String> {
    val list = order.map { it.id }.toMutableList()
    if (from !in list.indices || to !in list.indices) return list
    val item = list.removeAt(from)
    list.add(to, item)
    return list
}

@Composable
private fun MoveButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(34.dp).clip(CircleShape).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .alpha(if (enabled) 1f else 0.3f),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, description, tint = Ui.Text, modifier = Modifier.size(22.dp))
    }
}
