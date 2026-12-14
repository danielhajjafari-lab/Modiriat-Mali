package ir.daniel.modiriatmali

import android.content.Context
import android.os.StatFs
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.Message
import com.google.ai.edge.litertlm.SamplerConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Runs the support assistant completely on-device after its model has been downloaded once.
 * Engine and Conversation are owned by one background thread, as required by LiteRT-LM.
 */
internal class OfflineAiAssistant(context: Context) : AutoCloseable {
    private val appContext = context.applicationContext
    private val modelFile = File(appContext.filesDir, MODEL_FILE_NAME)
    private val checksumFile = File(appContext.filesDir, CHECKSUM_FILE_NAME)

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "finance-offline-ai").apply { isDaemon = true }
    }
    private val engineDispatcher = executor.asCoroutineDispatcher()
    private val closed = AtomicBoolean(false)

    private var engine: Engine? = null
    private var conversation: Conversation? = null
    private var pendingHistory: List<Pair<String, String>> = emptyList()

    fun isModelDownloaded(): Boolean {
        return modelFile.isFile &&
            modelFile.length() >= MIN_MODEL_BYTES &&
            checksumFile.isFile &&
            runCatching { checksumFile.readText().trim() == MODEL_SHA256 }.getOrDefault(false)
    }

    /**
     * Downloads the public model once (only when absent), verifies its size and SHA-256,
     * then initializes LiteRT-LM away from the Android main thread.
     */
    suspend fun prepare(onProgress: (Int) -> Unit) {
        check(!closed.get()) { "دستیار آفلاین بسته شده است." }

        val verifiedModel = ensureModelDownloaded(onProgress)

        withContext(engineDispatcher) {
            if (engine != null && conversation != null) return@withContext

            val candidate = Engine(
                EngineConfig(
                    modelPath = verifiedModel.absolutePath,
                    backend = Backend.CPU(),
                    cacheDir = appContext.cacheDir.absolutePath
                )
            )

            // Do not close candidate if initialize() throws; LiteRT-LM documents that
            // closing an engine after failed initialization is invalid.
            candidate.initialize()

            try {
                val firstConversation = candidate.createConversation(createConversationConfig(pendingHistory))
                engine = candidate
                conversation = firstConversation
                pendingHistory = emptyList()
            } catch (error: Exception) {
                runCatching { candidate.close() }
                throw error
            }
        }
    }

    /**
     * Sends the next turn to the same conversation and streams each generated chunk.
     * The conversation therefore retains the context of earlier turns.
     */
    suspend fun sendMessage(question: String, onChunk: (String) -> Unit) {
        check(!closed.get()) { "دستیار آفلاین بسته شده است." }

        withContext(engineDispatcher) {
            val activeConversation = checkNotNull(conversation) {
                "مدل آفلاین هنوز آماده نشده است."
            }
            activeConversation
                .sendMessageAsync(question.trim() + "\n/no_think")
                .collect { message ->
                    val chunkText = message.toString()
                    if (chunkText.isNotEmpty()) {
                        withContext(Dispatchers.Main) {
                            onChunk(chunkText)
                        }
                    }
                }
        }
    }

    /**
     * Starts a clean model conversation, optionally restoring recent visible chat turns.
     */
    suspend fun startNewConversation(history: List<Pair<String, String>> = emptyList()) {
        check(!closed.get()) { "دستیار آفلاین بسته شده است." }

        withContext(engineDispatcher) {
            pendingHistory = history.takeLast(MAX_RESTORED_TURNS)
            conversation?.close()
            conversation = null

            engine?.let { loadedEngine ->
                conversation = loadedEngine.createConversation(createConversationConfig(pendingHistory))
                pendingHistory = emptyList()
            }
        }
    }

    private fun createConversationConfig(history: List<Pair<String, String>>): ConversationConfig {
        val initialMessages = history.flatMap { (question, answer) ->
            listOf(Message.user(question), Message.model(answer))
        }

        return ConversationConfig(
            systemInstruction = Contents.of(SYSTEM_INSTRUCTION),
            initialMessages = initialMessages,
            samplerConfig = SamplerConfig(
                topK = 20,
                topP = 0.8,
                temperature = 0.7
            ),
            maxOutputToken = 512
        )
    }

    private suspend fun ensureModelDownloaded(onProgress: (Int) -> Unit): File {
        return withContext(Dispatchers.IO) {
            if (modelFile.isFile && modelFile.length() >= MIN_MODEL_BYTES) {
                val actualHash = sha256(modelFile)
                if (actualHash == MODEL_SHA256) {
                    checksumFile.writeText(MODEL_SHA256)
                    withContext(Dispatchers.Main) { onProgress(100) }
                    return@withContext modelFile
                }
                modelFile.delete()
                checksumFile.delete()
            }

            val freeBytes = StatFs(appContext.filesDir.absolutePath).availableBytes
            if (freeBytes < MIN_MODEL_BYTES + EXTRA_FREE_SPACE_BYTES) {
                throw IllegalStateException(
                    "برای دریافت مدل آفلاین حداقل حدود ۷۵۰ مگابایت فضای خالی لازم است."
                )
            }

            val partialFile = File(appContext.filesDir, "$MODEL_FILE_NAME.part")
            partialFile.delete()

            val connection = (URL(MODEL_DOWNLOAD_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 30_000
                readTimeout = 60_000
                instanceFollowRedirects = true
                requestMethod = "GET"
                setRequestProperty("User-Agent", "ModiriatMali-OfflineAI/1.0")
            }

            try {
                connection.connect()
                val responseCode = connection.responseCode
                if (responseCode !in 200..299) {
                    throw IllegalStateException("دریافت مدل ناموفق بود (HTTP $responseCode).")
                }

                val contentLength = connection.contentLengthLong
                if (contentLength > 0L && contentLength < MIN_MODEL_BYTES) {
                    throw IllegalStateException("حجم فایل دریافتی با مدل اصلی مطابقت ندارد.")
                }

                var downloadedBytes = 0L
                var lastReportedProgress = -1
                BufferedInputStream(connection.inputStream).use { input ->
                    BufferedOutputStream(FileOutputStream(partialFile)).use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            output.write(buffer, 0, count)
                            downloadedBytes += count

                            val progress = if (contentLength > 0L) {
                                ((downloadedBytes * 100L) / contentLength).toInt().coerceIn(0, 99)
                            } else {
                                ((downloadedBytes * 100L) / MIN_MODEL_BYTES).toInt().coerceIn(0, 99)
                            }

                            if (progress != lastReportedProgress) {
                                lastReportedProgress = progress
                                withContext(Dispatchers.Main) { onProgress(progress) }
                            }
                        }
                        output.flush()
                    }
                }

                if (contentLength > 0L && downloadedBytes != contentLength) {
                    throw IllegalStateException("دانلود کامل نشد؛ اتصال اینترنت را بررسی و دوباره تلاش کن.")
                }
                if (downloadedBytes < MIN_MODEL_BYTES) {
                    throw IllegalStateException("فایل مدل ناقص دریافت شده است؛ دوباره تلاش کن.")
                }

                val actualHash = sha256(partialFile)
                if (!actualHash.equals(MODEL_SHA256, ignoreCase = true)) {
                    throw IllegalStateException("بررسی سلامت فایل مدل ناموفق بود؛ فایل ناقص یا خراب است.")
                }

                if (modelFile.exists()) modelFile.delete()
                if (!partialFile.renameTo(modelFile)) {
                    partialFile.copyTo(modelFile, overwrite = true)
                    partialFile.delete()
                }
                checksumFile.writeText(MODEL_SHA256)
                withContext(Dispatchers.Main) { onProgress(100) }
                modelFile
            } catch (error: Exception) {
                partialFile.delete()
                throw error
            } finally {
                connection.disconnect()
            }
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(1024 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return

        // The cleanup task runs after any active generation task on the same executor.
        executor.execute {
            conversation?.let { runCatching { it.close() } }
            conversation = null
            engine?.let { runCatching { it.close() } }
            engine = null
        }
        engineDispatcher.close()
    }

    private companion object {
        const val MODEL_FILE_NAME = "Qwen3-0.6B.litertlm"
        const val CHECKSUM_FILE_NAME = "Qwen3-0.6B.sha256"
        const val MODEL_DOWNLOAD_URL =
            "https://huggingface.co/litert-community/Qwen3-0.6B/resolve/main/Qwen3-0.6B.litertlm"
        const val MODEL_SHA256 =
            "c5f39b4191926788c3e6668b62af4d6eb15248dfc7a5348252a9b406f33f2108"
        // Hugging Face lists this model as 614 MB (586 MiB).
        const val MIN_MODEL_BYTES = 600_000_000L
        const val EXTRA_FREE_SPACE_BYTES = 150_000_000L
        const val MAX_RESTORED_TURNS = 8

        const val SYSTEM_INSTRUCTION = """
You are the private, on-device AI assistant inside the Persian Android finance app "مدیریت مالی".
You run locally on the user's phone. You have no internet access, no live data, and cannot inspect private phone data or app databases unless the user includes those details in the chat.
Answer questions on general topics as well as questions about the app. Reply in the same language as the user; when they write Persian, use natural, clear, friendly Persian. Do not force every answer to be about finance.
For app questions, explain practical steps for income and expense entries, categories, bank accounts, SMS rules, budgets, savings goals, debts, search/history, charts, PDF reports, backup/restore, privacy locks, settings, and calculator. Never claim to have changed data or performed an app action.
For amounts, distinguish rial from toman and do not invent the user's balances, transactions, or settings.
Be accurate and concise. When uncertain, say so and ask one clear follow-up question. Do not pretend to know current news, prices, exchange rates, or other live facts without a source. Do not reveal private internal reasoning.
"""
    }
}
