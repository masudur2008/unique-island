package com.masud.uniqueisland.island

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.masud.uniqueisland.core.ProgressInfo
import com.masud.uniqueisland.core.StopwatchState
import com.masud.uniqueisland.core.TimerState
import com.masud.uniqueisland.core.TransferDirection

internal val TimerState.statusIcon: ImageVector
    @Composable get() = when {
        ringing -> Ios.bell
        paused -> Ios.pause
        else -> Ios.timer
    }

internal val StopwatchState.statusIcon: ImageVector
    @Composable get() = if (running) Ios.stopwatch else Ios.pause

internal val ProgressInfo.transferIcon: ImageVector
    @Composable get() = if (transferDetails?.direction == TransferDirection.UP) Ios.arrowUp else Ios.download
