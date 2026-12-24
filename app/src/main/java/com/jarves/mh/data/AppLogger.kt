package com.jarves.mh.data

import android.content.Context
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Small app-wide diagnostic logger. It is deliberately private to the app sandbox and never
 * records prompts, command output, credentials, or raw URLs. Callers should log event summaries.
 */
object AppLogger {
    private const val TAG = "PocketIDE"
    private const val LOG_DIRECTORY = "logs/pocket-ide"
    private const val CURRENT_FILE = "app.log"
    private const val PREVIOUS_FILE = "app.log.1"
    private const val MAX_BYTES = 512L * 1024L
    private const val RETAINED_BYTES = MAX_BYTES / 2
    private val lock = Any()
    private val timestampFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.US)
    @Volatile private var file: File? = null

    fun initialize(context: Context) {
        synchronized(lock) {
            file = File(context.applicationContext.filesDir, "$LOG_DIRECTORY/$CURRENT_FILE").apply {
                parentFile?.mkdirs()
            }
        }
        info("app", "logger_initialized")
    }

    fun debug(category: String, message: String) = write(Log.DEBUG, "D", category, message, null)
    fun info(category: String, message: String) = write(Log.INFO, "I", category, message, null)
    fun warn(category: String, message: String, error: Throwable? = null) =
        write(Log.WARN, "W", category, message, error)
    fun error(category: String, message: String, error: Throwable? = null) =
        write(Log.ERROR, "E", category, message, error)

    fun currentLogFile(context: Context): File = File(context.filesDir, "$LOG_DIRECTORY/$CURRENT_FILE")

    /** Stable within a process, non-reversible identifier for a workspace path. */
    fun pathKey(path: String): String = Integer.toUnsignedString(path.hashCode(), 16)

    fun clear(context: Context) {
        synchronized(lock) {
            currentLogFile(context).delete()
            File(context.filesDir, "$LOG_DIRECTORY/$PREVIOUS_FILE").delete()
        }
        info("diagnostics", "app_log_cleared")
    }

    /** Returns the redacted form used both for Logcat and the persisted file. */
    internal fun redact(value: String): String = value
        .replace(Regex("(?i)(bearer\\s+)[^\\s,;]+"), "$1[redacted]")
        .replace(Regex("(?i)((?:api[_ -]?key|access[_ -]?token|refresh[_ -]?token|client[_ -]?secret|authorization\\s+code|verification\\s+code)\\s*[:=]\\s*)[^\\s,;]+"), "$1[redacted]")
        .replace(Regex("https?://[^\\s\\\"'<>]+"), "[url-redacted]")
        .replace(Regex("(?i)\\b[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}\\b"), "[email-redacted]")
        .replace(Regex("[\\p{Cntrl}&&[^\\r\\n\\t]]"), "?")
        .replace(Regex("\\s+"), " ")
        .trim()
        .take(2_000)

    internal fun formatLine(timestamp: String, level: String, category: String, message: String): String =
        "[$timestamp] [${Thread.currentThread().name}] [$level] [$category] ${redact(message)}\n"

    private fun write(level: Int, shortLevel: String, category: String, message: String, error: Throwable?) {
        val safeCategory = category.replace(Regex("[^A-Za-z0-9_.-]"), "_").take(48).ifBlank { "app" }
        val detail = buildString {
            append(message)
            error?.let {
                append(" exception=")
                append(it::class.java.simpleName)
                it.message?.takeIf(String::isNotBlank)?.let { text -> append(": ").append(text) }
            }
        }
        val line = synchronized(lock) {
            val rendered = formatLine(timestampFormat.format(Date()), shortLevel, safeCategory, detail)
            file?.let { target ->
                runCatching {
                    target.parentFile?.mkdirs()
                    rotateIfNeeded(target)
                    target.appendText(rendered)
                }
            }
            rendered
        }
        runCatching { Log.println(level, TAG, line.trimEnd()) }
    }

    private fun rotateIfNeeded(target: File) {
        if (target.length() <= MAX_BYTES) return
        val retained = runCatching {
            target.readBytes().takeLast(RETAINED_BYTES.toInt()).toByteArray()
        }.getOrDefault(ByteArray(0))
        val previous = File(target.parentFile, PREVIOUS_FILE)
        previous.delete()
        target.renameTo(previous)
        target.writeBytes("[log rotated]\n".toByteArray() + retained)
    }
}
