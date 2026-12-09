package com.masud.uniqueisland.island

import android.graphics.Bitmap
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.masud.uniqueisland.core.IslandBus
import com.masud.uniqueisland.data.ContactShortcut
import com.masud.uniqueisland.face.FacePhase
import com.masud.uniqueisland.face.FaceUnlockCard
import com.masud.uniqueisland.ui.MainActivity
import java.io.File
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class VisualRefinementDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun pinnedRowIsInsideTheSummaryWithoutAnExtraPopup() {
        val settings=com.masud.uniqueisland.data.SettingsRepo.current
        val extras=com.masud.uniqueisland.data.ExtrasRepo.state.value
        val expanded=IslandBus.expanded.value
        val locked=IslandBus.locked.value
        val notice=IslandBus.notice.value
        val bounds=java.util.concurrent.atomic.AtomicReference(androidx.compose.ui.geometry.Rect.Zero)
        try {
            compose.runOnUiThread {
                com.masud.uniqueisland.data.SettingsRepo.update { com.masud.uniqueisland.data.IslandSettings(
                    language=com.masud.uniqueisland.data.AppLanguage.EN,reduceEffects=true,autoUpdateCheck=false,
                    cardCharging=false,cardMedia=false,cardAlarm=false,cardLive=false,cardCall=false,
                    cardProgress=false,historyMinutes=0) }
                com.masud.uniqueisland.data.ExtrasRepo.update { com.masud.uniqueisland.data.ExtraSettings(
                    apps=listOf("com.masud.uniqueisland"),contacts=listOf(ContactShortcut("Example contact","content://com.android.contacts/contacts/991"))) }
                IslandBus.locked.value=false;IslandBus.expanded.value=true;IslandBus.notice.value=null
                compose.activity.setContent { Box(Modifier.fillMaxSize().background(Color(0xFF293344))) {
                    IslandOverlay(onBodyBounds={bounds.set(it)})
                } }
            }
            compose.onNodeWithTag("shortcut-row").assertIsDisplayed()
            compose.onNodeWithTag("app:com.masud.uniqueisland").assertIsDisplayed()
            compose.onNodeWithTag("contact:content://com.android.contacts/contacts/991").assertIsDisplayed()
            compose.onNodeWithContentDescription("Open summary").assertDoesNotExist()
            val image=compose.onRoot().captureToImage().asAndroidBitmap()
            File(compose.activity.getExternalFilesDir(null),"pinned-row-summary.png").outputStream().use {
                image.compress(Bitmap.CompressFormat.PNG,100,it)
            }
            val row=compose.onNodeWithTag("shortcut-row").fetchSemanticsNode().boundsInRoot
            assertTrue(row.height <= 60*compose.activity.resources.displayMetrics.density)
            val timer=compose.onNodeWithText("Timer").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            assertTrue("Shortcuts stay above the existing action buttons",row.bottom<=timer.top)
            assertTrue(IslandBus.expanded.value)
        } finally { compose.runOnUiThread {
            com.masud.uniqueisland.data.SettingsRepo.update{settings};com.masud.uniqueisland.data.ExtrasRepo.update{extras}
            IslandBus.expanded.value=expanded;IslandBus.locked.value=locked;IslandBus.notice.value=notice
        } }
    }

    @Test fun transferFieldsAppearImmediatelyWithoutInventingAnInitialZero() {
        compose.runOnUiThread { compose.activity.setContent {
            Box(Modifier.width(240.dp).background(Color.Black)) {
                TransferRateLines(null,null,waitingForNetwork=true)
            }
        } }
        compose.onNodeWithTag("network-incoming").assertTextEquals("↓ —")
        compose.onNodeWithTag("network-outgoing").assertTextEquals("↑ —")
    }

    @Test fun faceCardPreviewNeverChangesRealAuthenticationState() {
        val saved=com.masud.uniqueisland.face.FaceUnlockState.phase.value
        val notice=IslandBus.notice.value
        compose.runOnUiThread { compose.activity.setContent {
            Column(Modifier.fillMaxWidth().background(Color(0xFF293344)).padding(12.dp),
                verticalArrangement=Arrangement.spacedBy(12.dp)) {
                FaceUnlockCard(FacePhase.SCANNING,true)
                FaceUnlockCard(FacePhase.SUCCESS,true)
                FaceUnlockCard(FacePhase.FAILURE,true)
            }
        } }
        compose.onAllNodesWithText("Face ID").assertCountEquals(3)
        val screenshot=compose.onRoot().captureToImage().asAndroidBitmap()
        File(compose.activity.getExternalFilesDir(null),"face-cards-refined.png").outputStream().use {
            screenshot.compress(Bitmap.CompressFormat.PNG,100,it)
        }
        assertEquals(saved,com.masud.uniqueisland.face.FaceUnlockState.phase.value)
        assertEquals(notice,IslandBus.notice.value)
    }
}
