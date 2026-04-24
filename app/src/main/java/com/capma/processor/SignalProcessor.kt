package com.capma.processor

import android.content.Context
import com.capma.bus.CapmaRuntimeBus
import com.capma.data.*
import com.capma.ui.CapmaViewModel
import kotlinx.coroutines.*
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.random.Random

class SignalProcessor(
    private val viewModel: CapmaViewModel,
    private val context: Context
) {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val buffer = ConcurrentHashMap<String, MutableList<Long>>()
    private val domainMap = loadDomainMap()

    private val appStates = ConcurrentHashMap<String, AppContext>()
    private val lastSwitch = ConcurrentHashMap<String, Long>()

    init {
        scope.launch {
            CapmaRuntimeBus.networkEvents.collect { processEvent(it) }
        }

        scope.launch {
            while (true) {
                delay(2000)
                flush()
            }
        }

        scope.launch {
            while (true) {
                delay(5000)
                val now = System.currentTimeMillis()

                appStates.keys.forEach { pkg ->
                    val last = lastSwitch[pkg] ?: 0L
                    if (now - last > 7000) {
                        appStates[pkg] =
                            if (appStates[pkg] == AppContext.FOREGROUND)
                                AppContext.BACKGROUND
                            else AppContext.FOREGROUND
                        lastSwitch[pkg] = now
                    }
                }
            }
        }
    }

    private fun processEvent(event: NetworkEvent) {
        buffer.getOrPut(event.packageName) { mutableListOf() }
            .add(event.timestamp)

        appStates.putIfAbsent(event.packageName, AppContext.FOREGROUND)
        lastSwitch.putIfAbsent(event.packageName, System.currentTimeMillis())
    }

    private fun flush() {
        val now = System.currentTimeMillis()

        buffer.forEach { (pkg, timestamps) ->
            if (timestamps.isEmpty()) return@forEach

            val eps = timestamps.size / 2.0
            val periodic = isPeriodic(timestamps)
            val domains = inferDomains(pkg)

            val snapshot = SignalSnapshot(
                packageName = pkg,
                eventsPerSecond = eps,
                isPeriodic = periodic,
                domainsContacted = domains,
                contextState = appStates[pkg] ?: AppContext.FOREGROUND,
                lastInteractionTime = now
            )

            viewModel.processSnapshot(snapshot)
        }

        buffer.clear()
    }

    private fun inferDomains(pkg: String): Set<String> {
        val matched = mutableSetOf<String>()

        domainMap.forEach { (domain, type) ->
            when {
                pkg.contains("instagram") && domain.contains("facebook") -> matched.add(type)
                pkg.contains("facebook") && domain.contains("facebook") -> matched.add(type)
                pkg.contains("whatsapp") && domain.contains("facebook") -> matched.add(type)
                pkg.contains("youtube") && domain.contains("google") -> matched.add(type)
                pkg.contains("google") && domain.contains("google") -> matched.add(type)
            }
        }

        return if (matched.isEmpty()) setOf("normal") else matched
    }

    private fun loadDomainMap(): Map<String, String> {
        return try {
            val input = context.assets.open("domain_map.json")
            val reader = BufferedReader(InputStreamReader(input))
            val json = JSONObject(reader.readText())

            json.keys().asSequence().associateWith { json.getString(it) }
        } catch (e: Exception) {
            emptyMap()
        }
    }

    private fun isPeriodic(timestamps: List<Long>): Boolean {
        if (timestamps.size < 3) return false

        val diffs = timestamps.zipWithNext { a, b -> b - a }
        val mean = diffs.average()
        if (mean == 0.0) return false

        val mad = diffs.map { abs(it - mean) }.average()
        return (mad / mean) < 0.35
    }
}