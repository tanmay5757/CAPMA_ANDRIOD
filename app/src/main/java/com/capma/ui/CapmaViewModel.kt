package com.capma.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.capma.data.*
import com.capma.detection.CapmaEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CapmaViewModel : ViewModel() {

    private val _results = MutableStateFlow<Map<String, DetectionResult>>(emptyMap())
    val results: StateFlow<Map<String, DetectionResult>> = _results

    private val history = mutableMapOf<String, MutableList<DetectionSeverity>>()

    fun processSnapshot(snapshot: SignalSnapshot) {
        val result = CapmaEngine.analyze(snapshot)
        val smooth = smooth(snapshot.packageName, result.severity)

        viewModelScope.launch {
            val updated = _results.value.toMutableMap()
            updated[snapshot.packageName] = result.copy(severity = smooth)
            _results.emit(updated)
        }
    }

    private fun smooth(pkg: String, new: DetectionSeverity): DetectionSeverity {
        val list = history.getOrPut(pkg) { mutableListOf() }

        list.add(new)
        if (list.size > 5) list.removeAt(0)

        val normal = list.count { it == DetectionSeverity.NORMAL }
        val suspicious = list.count { it == DetectionSeverity.SUSPICIOUS }
        val tracking = list.count { it == DetectionSeverity.TRACKING }

        return when {
            tracking >= 2 -> DetectionSeverity.TRACKING
            suspicious >= 3 -> DetectionSeverity.SUSPICIOUS
            else -> DetectionSeverity.NORMAL
        }
    }
}