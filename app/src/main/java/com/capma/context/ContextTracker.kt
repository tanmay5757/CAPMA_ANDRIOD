package com.capma.context

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import com.capma.data.AppContext

class ContextTracker(private val context: Context) {

    fun getAppContext(packageName: String): AppContext {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val end = System.currentTimeMillis()
        val start = end - 10_000

        val events = usm.queryEvents(start, end)
        val event = UsageEvents.Event()

        var isForeground = false

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.packageName == packageName) {
                if (event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    isForeground = true
                } else if (event.eventType == UsageEvents.Event.MOVE_TO_BACKGROUND) {
                    isForeground = false
                }
            }
        }

        return if (isForeground) AppContext.FOREGROUND else AppContext.BACKGROUND
    }
}