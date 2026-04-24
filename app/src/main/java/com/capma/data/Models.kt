package com.capma.data

data class NetworkEvent(
    val uid: Int,
    val packageName: String,
    val destIp: String,
    val destDomain: String?,
    val timestamp: Long
)

data class SignalSnapshot(
    val packageName: String,
    val eventsPerSecond: Double,
    val isPeriodic: Boolean,
    val domainsContacted: Set<String>,
    val contextState: AppContext,
    val lastInteractionTime: Long
)

enum class AppContext {
    FOREGROUND,
    BACKGROUND
}

enum class DomainType {
    ADS,
    ANALYTICS,
    NORMAL,
    UNKNOWN
}

enum class DetectionSeverity {
    NORMAL,
    SUSPICIOUS,
    TRACKING
}

data class DetectionResult(
    val packageName: String,
    val severity: DetectionSeverity,
    val score: Int,
    val usedDomains: Set<String>,
    val explanation: String
)