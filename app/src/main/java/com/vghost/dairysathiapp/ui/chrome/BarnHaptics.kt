package com.vghost.dairysathiapp.ui.chrome

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

enum class BarnHapticPattern(
    val durationMs: Long,
    val timings: LongArray = longArrayOf()
) {
    TAP(durationMs = 10L),
    SAVE_CONFIRM(durationMs = 30L),
    FAB_LONG_PRESS(durationMs = 50L),
    ERROR_LOCK(durationMs = 0L, timings = longArrayOf(0L, 20L, 40L, 20L))
}

object BarnHaptics {
    fun perform(
        context: Context,
        fallback: HapticFeedback?,
        pattern: BarnHapticPattern
    ) {
        val vibrator = resolveVibrator(context)
        if (vibrator?.hasVibrator() == true) {
            val played = runCatching {
                val effect = if (pattern.timings.isNotEmpty()) {
                    VibrationEffect.createWaveform(pattern.timings, -1)
                } else {
                    VibrationEffect.createOneShot(pattern.durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                }
                vibrator.vibrate(effect)
            }.isSuccess
            if (played) return
        }
        val feedbackType = when (pattern) {
            BarnHapticPattern.FAB_LONG_PRESS, BarnHapticPattern.ERROR_LOCK -> HapticFeedbackType.LongPress
            BarnHapticPattern.TAP, BarnHapticPattern.SAVE_CONFIRM -> HapticFeedbackType.TextHandleMove
        }
        fallback?.performHapticFeedback(feedbackType)
    }

    fun isReduceMotionEnabled(context: Context): Boolean = runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }.getOrDefault(false)

    private fun resolveVibrator(context: Context): Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()
}
