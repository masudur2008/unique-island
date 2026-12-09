package com.masud.uniqueisland.core

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.platform.LocalConfiguration
import com.masud.uniqueisland.data.SettingsRepo
import java.util.Locale

/**
 * The app and the island speak English only.
 *
 * [tr] keeps its historical "Russian, English" pair of arguments so every existing call site stays
 * valid, but only the English text is ever shown. No translation tables are loaded.
 */
object Lang {
    /** Languages the app can display. */
    val codes = listOf("en")

    /** Called once on start-up from the Application class. Nothing to load any more. */
    fun init(@Suppress("UNUSED_PARAMETER") context: Context) = Unit

    /** Code of the current language. */
    val code: String get() = "en"

    /** Never Russian: units and formats follow English. */
    val en: Boolean get() = true

    /** Locale used for dates and numbers. */
    val locale: Locale get() = Locale.ENGLISH

    /** The string to show for a pair of arguments. */
    fun pick(ru: String, en: String): String = en
}

/** String in the current language. */
fun tr(ru: String, en: String): String = Lang.pick(ru, en)

/**
 * String with placeholders in the current language: tr("Через {0} минут", "In {0} minutes", n).
 */
fun trf(ru: String, en: String, vararg args: Any?): String {
    var s = Lang.pick(ru, en)
    args.forEachIndexed { i, a -> s = s.replace("{$i}", a.toString()) }
    return s
}

/**
 * Language changes still rebuild everything inside, so a system configuration change cannot leave
 * stale text behind. State outside (the open tab and screen) is preserved.
 */
@Composable
fun LangScope(content: @Composable () -> Unit) {
    val language by remember { SettingsRepo.state.map { it.language }.distinctUntilChanged() }.collectAsState(initial = SettingsRepo.current.language)
    // The system language changes with the configuration — reading it subscribes to that change
    LocalConfiguration.current
    key(language, Lang.code) { content() }
}
