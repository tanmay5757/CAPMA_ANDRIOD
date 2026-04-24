package com.capma.detection

import com.capma.data.*

object CapmaEngine {

    fun analyze(snapshot: SignalSnapshot): DetectionResult {

        val severity = detect(snapshot)

        return DetectionResult(
            packageName = snapshot.packageName,
            severity = severity,
            score = when (severity) {
                DetectionSeverity.NORMAL -> 10
                DetectionSeverity.SUSPICIOUS -> 50
                DetectionSeverity.TRACKING -> 90
            },
            usedDomains = snapshot.domainsContacted,
            explanation = when (severity) {
                DetectionSeverity.NORMAL -> "Normal app behavior"
                DetectionSeverity.SUSPICIOUS -> "Background analytics or unusual activity"
                DetectionSeverity.TRACKING -> "High-frequency background tracking detected"
            }
        )
    }

    private fun detect(snapshot: SignalSnapshot): DetectionSeverity {

        val hasAds = snapshot.domainsContacted.contains("ads")
        val hasAnalytics = snapshot.domainsContacted.contains("analytics")

        val isBackground = snapshot.contextState == AppContext.BACKGROUND
        val highFreq = snapshot.eventsPerSecond > 2
        val moderateFreq = snapshot.eventsPerSecond > 1

        if (isBackground && (hasAds || hasAnalytics) && snapshot.isPeriodic && highFreq) {
            return DetectionSeverity.TRACKING
        }

        if (isBackground && (hasAnalytics || moderateFreq)) {
            return DetectionSeverity.SUSPICIOUS
        }

        if (isBackground && hasAds) {
            return DetectionSeverity.SUSPICIOUS
        }

        return DetectionSeverity.NORMAL
    }
}