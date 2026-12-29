package com.d4viddf.hyperbridge.service.widget

/** Pure geometry/arithmetic for the ten equal-sized RemoteViews seek zones. */
internal object MediaSeekZones {
    const val COUNT = 10

    fun midpointPercent(index: Int): Int {
        require(index in 0 until COUNT)
        return index * 10 + 5
    }

    /** Returns null for unknown duration or invalid input. Avoids overflow for Long durations. */
    fun positionMs(durationMs: Long, percent: Int): Long? {
        if (durationMs <= 0 || percent !in 0..100) return null
        return durationMs / 100 * percent + durationMs % 100 * percent / 100
    }
}
