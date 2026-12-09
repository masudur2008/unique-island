package com.masud.uniqueisland.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import com.masud.uniqueisland.R
import com.masud.uniqueisland.core.tr
import com.masud.uniqueisland.ui.Group
import com.masud.uniqueisland.ui.GroupItem
import com.masud.uniqueisland.ui.Page
import com.masud.uniqueisland.ui.Pos
import com.masud.uniqueisland.ui.Tile

/** Entry point kept separate from the existing About implementation. */
@Composable
fun SupportAuthorItem(onClick: () -> Unit) {
    GroupItem(
        Pos.Single, Icons.Rounded.Favorite,
        tr("Сообщество", "Community"),
        tr("Telegram: новости и общение", "Telegram: news and chat"),
        color = Tile.Purple, onClick = onClick,
    ) { Arrow() }
}

@Composable
fun SupportScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val openError = tr("Не удалось открыть ссылку", "Couldn't open the link")
    fun openLink(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, openError, Toast.LENGTH_SHORT).show()
        } catch (_: SecurityException) {
            Toast.makeText(context, openError, Toast.LENGTH_SHORT).show()
        }
    }

    Page(tr("Сообщество", "Community"), onBack) {
        InfoText(tr(
            "Спасибо, что пользуетесь Unique Island. Общение, новости и поддержка — в Telegram.",
            "Thank you for using Unique Island. News, help and the community live on Telegram.",
        ))
        Group {
            GroupItem(
                Pos.Single, ImageVector.vectorResource(R.drawable.ic_support_telegram), "Telegram",
                tr("Общение и новости проекта", "Community and project news"),
                color = Color(0xFF229ED9),
                onClick = { openLink("https://t.me/aether_family") },
            ) { Arrow() }
        }
    }
}
