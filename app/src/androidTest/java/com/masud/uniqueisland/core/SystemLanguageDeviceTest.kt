package com.masud.uniqueisland.core

import android.content.res.Configuration
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.masud.uniqueisland.data.AppLanguage
import com.masud.uniqueisland.data.SettingsRepo
import java.util.Locale
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SystemLanguageDeviceTest {
    @Test fun systemChoiceAlwaysResolvesToEnglish() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        SettingsRepo.init(context)
        val saved = SettingsRepo.current.language
        try {
            val config = Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag("ru-RU")) }
            Lang.init(context.createConfigurationContext(config))
            SettingsRepo.update { copy(language = AppLanguage.SYSTEM) }
            assertEquals("en", Lang.code)
            assertEquals("Color and border", tr("Цвет и рамка", "Color and border"))
            assertEquals("Search settings", tr("Поиск по настройкам", "Search settings"))
        } finally {
            Lang.init(context)
            SettingsRepo.update { copy(language = saved) }
        }
    }
}
