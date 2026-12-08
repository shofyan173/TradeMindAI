package com.trademindai.pro

import kotlin.math.abs

data class MarketSnapshot(
    val symbol: String,
    val price: Double,
    val timestampMs: Long,
    val timeframe: String
)

data class RiskPlan(
    val accountBalance: Double,
    val riskPercent: Double,
    val entry: Double,
    val stopLoss: Double,
    val takeProfit: Double
) {
    fun evaluate(): RiskAssessment {
        val riskCash = accountBalance * riskPercent / 100.0
        val distance = abs(entry - stopLoss)
        val reward = abs(takeProfit - entry)
        if (accountBalance <= 0 || riskPercent <= 0 || riskPercent > 100 ||
            entry <= 0 || stopLoss <= 0 || takeProfit <= 0 || distance == 0.0
        ) return RiskAssessment(false, 0.0, 0.0, 0.0, "Periksa saldo, persentase risiko, entry, SL, dan TP.")

        val units = riskCash / distance
        val rr = reward / distance
        return RiskAssessment(true, riskCash, units, rr,
            if (rr < 1.0) "Risk/reward di bawah 1:1; tinjau ulang setup."
            else "Estimasi ukuran posisi berdasarkan jarak entry ke stop-loss.")
    }
}

data class RiskAssessment(
    val valid: Boolean,
    val maxLossCash: Double,
    val positionUnits: Double,
    val rewardRiskRatio: Double,
    val note: String
)

enum class AlertDirection { ABOVE, BELOW }

data class PriceAlertRule(
    val id: String,
    val symbol: String,
    val level: Double,
    val direction: AlertDirection,
    val enabled: Boolean = true
)

/**
 * Evaluates alerts only against a fresh snapshot. Caller is responsible for
 * obtaining exchange data and persisting/debouncing fired rule IDs.
 */
object PriceAlertEngine {
    fun evaluate(
        rules: List<PriceAlertRule>,
        snapshot: MarketSnapshot,
        nowMs: Long,
        maxAgeMs: Long = 30_000L
    ): List<PriceAlertRule> {
        if (snapshot.price <= 0 || snapshot.timestampMs > nowMs ||
            nowMs - snapshot.timestampMs > maxAgeMs
        ) return emptyList()

        return rules.filter { rule ->
            if (!rule.enabled || !rule.symbol.equals(snapshot.symbol, ignoreCase = true) ||
                rule.level <= 0
            ) false else when (rule.direction) {
                AlertDirection.ABOVE -> snapshot.price >= rule.level
                AlertDirection.BELOW -> snapshot.price <= rule.level
            }
        }
    }
}
