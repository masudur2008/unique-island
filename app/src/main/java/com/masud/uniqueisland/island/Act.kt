package com.masud.uniqueisland.island

import com.masud.uniqueisland.core.AlarmInfo
import com.masud.uniqueisland.core.InboxItem
import com.masud.uniqueisland.core.BatteryInfo
import com.masud.uniqueisland.core.CallInfo
import com.masud.uniqueisland.core.ChronoInfo
import com.masud.uniqueisland.core.LiveInfo
import com.masud.uniqueisland.core.MediaInfo
import com.masud.uniqueisland.core.Notice
import com.masud.uniqueisland.core.PayReady
import com.masud.uniqueisland.core.ProgressInfo
import com.masud.uniqueisland.core.StopwatchState
import com.masud.uniqueisland.core.TimerState
import com.masud.uniqueisland.core.TorchState

/** То, что сейчас может показывать остров. Короткие (transient) не раскрываются и не уходят в пузырь. */
sealed class Act(val id: String, val transient: Boolean = false) {
    open val pkg: String? get() = null

    data object Idle : Act("idle")
    data class HotspotA(val status: com.masud.uniqueisland.service.HotspotStatus) : Act("hotspot")
    data class NoticeA(val n: Notice) : Act("notice", transient = true)
    data class TimerA(val t: TimerState) : Act("timer")
    data class StopwatchA(val w: StopwatchState) : Act("stopwatch")
    data class TorchA(val t: TorchState) : Act("torch")
    data class ChronoA(val c: ChronoInfo) : Act("chrono") {
        override val pkg: String get() = c.pkg
    }
    data class MediaA(val m: MediaInfo) : Act("media") {
        override val pkg: String get() = m.pkg
    }
    data class ProgressA(val p: ProgressInfo) : Act("progress") {
        override val pkg: String get() = p.pkg
    }
    data class CallA(val c: CallInfo) : Act("call") {
        override val pkg: String get() = c.pkg
    }
    data class LiveA(val l: LiveInfo) : Act("live") {
        override val pkg: String get() = l.pkg
    }
    data class ChargingA(
        val b: BatteryInfo,
        val waveStartedAt: Long? = null,
        val brief: Boolean = false,
    ) : Act("charging")
    /** Оплата телефоном: ждём терминал. Не раскрывается и не уходит в пузырь */
    data class PayA(val p: PayReady) : Act("pay", transient = true) {
        override val pkg: String get() = p.pkg
    }
    data class AlarmA(val a: AlarmInfo) : Act("alarm") {
        override val pkg: String? get() = a.pkg
    }
    /** «История уведомлений»: прочитать позже — значки приложений в капсуле, список при раскрытии */
    data class InboxA(val items: List<InboxItem>) : Act("inbox")
}
