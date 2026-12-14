package ir.daniel.modiriatmali

import android.content.Context

/**
 * Lightweight offline support-session holder.
 * Answers are selected by the app-specific local help engine in SmartSupportScreen.
 * No model, network access, or first-run download is used.
 */
internal class OfflineAiAssistant(context: Context) : AutoCloseable {
    fun isModelDownloaded(): Boolean = true

    suspend fun startNewConversation(history: List<Pair<String, String>> = emptyList()) {
        // Conversation history is persisted by SmartSupportScreen itself.
    }

    override fun close() = Unit
}
