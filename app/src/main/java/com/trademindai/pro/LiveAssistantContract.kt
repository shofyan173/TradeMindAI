package com.trademindai.pro

/**
 * Provider-neutral contract for a future realtime audio/vision transport.
 * API credentials must be minted by a trusted backend, never embedded in the APK.
 */
enum class ConversationLanguage { INDONESIAN, ENGLISH, AUTO }

enum class LiveChannel { VOICE, CAMERA, SCREEN }

enum class LiveSessionState {
    IDLE, CONNECTING, LISTENING, THINKING, SPEAKING, INTERRUPTED, ERROR
}

data class LiveSessionConfig(
    val language: ConversationLanguage = ConversationLanguage.AUTO,
    val enabledChannels: Set<LiveChannel> = setOf(LiveChannel.VOICE),
    val allowCloudUpload: Boolean = false
)

data class LiveAssistantEvent(
    val state: LiveSessionState,
    val transcript: String? = null,
    val responseText: String? = null,
    val errorMessage: String? = null
)

/**
 * Implement with a realtime provider (WebRTC/WebSocket) behind an authenticated
 * backend session. Implementations must support cancelOutput() for barge-in.
 */
interface LiveAssistantTransport {
    suspend fun connect(config: LiveSessionConfig, ephemeralSessionToken: String)
    suspend fun sendAudio(pcm16: ByteArray, sampleRateHz: Int)
    suspend fun sendVideoFrame(jpeg: ByteArray, timestampMs: Long)
    suspend fun sendScreenFrame(jpeg: ByteArray, timestampMs: Long)
    suspend fun sendText(text: String)
    suspend fun cancelOutput()
    suspend fun disconnect()
}

/** Trading-specific guardrails included with every assistant request. */
object TradingAssistantPolicy {
    const val SYSTEM_GUIDANCE = """
You are TradeMind AI Pro, a bilingual Indonesian-English market analysis assistant.
Explain observable evidence, timeframe, trend, momentum, volume, support/resistance,
and alternative scenarios. Separate facts from hypotheses. Never promise returns,
never fabricate live prices or indicators, and never call a heuristic score a probability.
For every setup discuss invalidation, stop-loss logic, position risk, and uncertainty.
Ask for symbol, venue, timeframe, and current data when missing. Do not execute trades.
"""
}
