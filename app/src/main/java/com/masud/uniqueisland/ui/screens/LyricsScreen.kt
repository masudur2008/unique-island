package com.masud.uniqueisland.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.masud.uniqueisland.core.tr
import com.masud.uniqueisland.data.SettingsRepo
import com.masud.uniqueisland.ui.Group
import com.masud.uniqueisland.ui.GroupToggle
import com.masud.uniqueisland.ui.Page
import com.masud.uniqueisland.ui.Pos
import com.masud.uniqueisland.ui.Tile

@Composable
fun LyricsScreen(onBack: () -> Unit) {
    val s by SettingsRepo.state.collectAsState()
    Page(tr("Текст песен", "Lyrics"), onBack) {
        Group {
            GroupToggle(if (s.lyricsEnabled) Pos.First else Pos.Single, Icons.Rounded.LibraryMusic, tr("Текст песен", "Lyrics"),
                tr("Строка песни в раскрытом плеере заливается белым по мере пения", "The current line in the expanded player fills with white as it's sung"),
                s.lyricsEnabled, color = Tile.Pink) { v -> SettingsRepo.update { copy(lyricsEnabled = v) } }
            if (s.lyricsEnabled) GroupToggle(Pos.Last, Icons.Rounded.LibraryMusic,
                tr("Прокрутка длинных строк", "Scroll long lines"),
                tr("Длинные строки караоке идут в одну строку", "Keep long karaoke lyrics on one scrolling line"),
                s.lyricsScroll, color = Tile.Pink) { value -> SettingsRepo.update { copy(lyricsScroll = value) } }
        }
        SettingsHint(
            tr(
                "Текст ищется на LRCLIB, затем на NetEase. Для поиска отправляются название, исполнитель, альбом и длительность трека. Караоке использует только настоящие метки времени; обычный текст можно читать и прокручивать без автоматического перелистывания. Во время инструментального вступления строка не подсвечивается. Нужен плеер с системной медиасессией и доступ к уведомлениям.",
                "Lyrics are searched on LRCLIB, then NetEase. The title, artist, album and track length are sent for the search. Karaoke uses real timestamps only; plain lyrics can be read and scrolled without automatic progression. No line is highlighted during an instrumental intro. A player with a system media session and notification access is required.",
            ),
        )
    }
}
