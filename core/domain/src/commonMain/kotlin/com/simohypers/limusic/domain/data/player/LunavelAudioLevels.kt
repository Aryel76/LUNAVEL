package com.simohypers.limusic.domain.data.player

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Actual PCM peak levels (0..1), not a simulated visualizer. */
data class LunavelStereoLevel(val left: Float = 0f, val right: Float = 0f, val available: Boolean = false)

object LunavelAudioLevels {
    private val mutable = MutableStateFlow(LunavelStereoLevel())
    val levels = mutable.asStateFlow()
    fun publish(left: Float, right: Float) {
        mutable.value = LunavelStereoLevel(left.coerceIn(0f, 1f), right.coerceIn(0f, 1f), true)
    }
    fun clear() { mutable.value = LunavelStereoLevel() }
}
